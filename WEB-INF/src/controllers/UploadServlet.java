package controllers;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;

import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import models.Resume;
import utils.AnalyseResumeAIManager;
import utils.ResumeTextExtractor;
import utils.Validator;

@WebServlet("/resume_analyse.do")
@MultipartConfig(maxFileSize = 5L * 1024 * 1024)
public class UploadServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(UploadServlet.class.getName());
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final long CAPTCHA_VALID_MS = 5 * 60_000;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        request.setCharacterEncoding("UTF-8");

        String email, companyName, jobTitle, jobDescription, timeZone;
        Part resumePart;
        try {
            email = param(request, "email").toLowerCase();
            companyName = param(request, "companyName");
            jobTitle = param(request, "jobTitle");
            jobDescription = param(request, "description");
            timeZone = param(request, "timeZone");
            resumePart = request.getPart("resume");
        } catch (IllegalStateException | ServletException e) {
            // multipart nahi hai, ya file 5 MB se badi hai
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid upload or file larger than 5 MB");
            return;
        }

        HttpSession session = request.getSession();
        String verifiedEmail = (String) session.getAttribute("verifiedEmail");
        Long verifiedAt = (Long) session.getAttribute("verifiedAt");
        if (verifiedEmail != null && verifiedAt != null
                && System.currentTimeMillis() - verifiedAt < 30 * 60_000) {
            email = verifiedEmail; // disabled input submit nahi hota, isliye session se
            session.setAttribute("verifiedAt", System.currentTimeMillis()); // 30 min dobara shuru
        }

        // ---- validation ----
        String fileName = resumePart == null ? null : resumePart.getSubmittedFileName();
        if (fileName == null || !fileName.toLowerCase().endsWith(".pdf")) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "A PDF resume is required");
            return;
        }

        String missing = companyName.isEmpty() ? "Company name"
                : jobTitle.isEmpty() ? "Job title"
                        : jobDescription.isEmpty() ? "Job description"
                                : null;
        if (missing != null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, missing + " is required");
            return;
        }

        boolean saveToDb = !email.isEmpty();
        if (saveToDb && !Validator.isValidEmail(email)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid email address");
            return;
        }

        // ---- captcha: ek captcha = ek analysis ----
        Long captchaAt = (Long) session.getAttribute("recaptchaVerifiedAt");
        if (captchaAt == null || System.currentTimeMillis() - captchaAt > CAPTCHA_VALID_MS) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Captcha verification required");
            return;
        }
        session.removeAttribute("recaptchaVerifiedAt");

        try {
            byte[] pdfBytes = resumePart.getInputStream().readAllBytes();
            if (pdfBytes.length == 0) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Uploaded file is empty");
                return;
            }

            String resumeText = ResumeTextExtractor.extractText(pdfBytes);
            String json = AnalyseResumeAIManager.analyze(resumeText, jobDescription);

            JsonNode result;
            try {
                result = MAPPER.readTree(json);
            } catch (JsonProcessingException e) {
                LOG.log(Level.WARNING, "AI returned invalid JSON", e);
                response.sendError(HttpServletResponse.SC_BAD_GATEWAY, "Analysis returned an invalid response");
                return;
            }

            if (saveToDb) {
                saveResume(email, companyName, jobTitle, timeZone, fileName, pdfBytes, json,
                        result.path("score").asInt(0));
            }

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(json);

        } catch (InvalidPasswordException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "PDF is password protected");
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            LOG.log(Level.SEVERE, "Analysis failed", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Analysis failed");
        }
    }

    private void saveResume(String email, String companyName, String jobTitle, String timeZone,
            String originalFileName, byte[] pdfBytes, String json, int score) throws IOException {

        String safeFolder = email.replaceAll("[^a-z0-9]", "_");
        File folder = new File(getServletContext().getRealPath("/WEB-INF/Uploads/" + safeFolder));
        Files.createDirectories(folder.toPath());

        String safeName = new File(originalFileName).getName().replaceAll("[^A-Za-z0-9._-]", "_");
        File file = new File(folder, UUID.randomUUID() + "_" + safeName);
        Files.write(file.toPath(), pdfBytes);

        Resume resume = new Resume();
        resume.setEmail(email);
        resume.setCompanyName(companyName);
        resume.setJobTitle(jobTitle);
        resume.setScore(score);
        resume.setResultJson(json);
        resume.setFilePath("Uploads/" + safeFolder + "/" + file.getName());
        resume.setParsedAt(nowIn(timeZone));

        if (!resume.saveResumeData()) {
            LOG.warning("Resume save failed for " + email);
        }
    }

    private static LocalDateTime nowIn(String timeZone) {
        try {
            return LocalDateTime.now(ZoneId.of(timeZone));
        } catch (DateTimeException e) {
            return LocalDateTime.now(ZoneOffset.UTC);
        }
    }

    private static String param(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }
}
