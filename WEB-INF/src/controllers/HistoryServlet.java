package controllers;

import java.io.IOException;
import java.util.List;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import models.Resume;

@WebServlet("/history.do")
public class HistoryServlet extends HttpServlet {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final long VERIFIED_VALID_MS = 30 * 60_000;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        HttpSession session = request.getSession(false);
        String email = session == null ? null : (String) session.getAttribute("verifiedEmail");
        Long verifiedAt = session == null ? null : (Long) session.getAttribute("verifiedAt");

        if (email == null || verifiedAt == null || System.currentTimeMillis() - verifiedAt > VERIFIED_VALID_MS) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Email not verified");
            return;
        }

        List<Resume> resumes = Resume.fetchByEmail(email);
        ArrayNode out = MAPPER.createArrayNode();

        for (Resume r : resumes) {
            ObjectNode item = out.addObject();
            item.put("id", r.getResumeId());
            item.put("company_name", r.getCompanyName());
            item.put("job_title", r.getJobTitle());
            item.put("score", r.getScore());
            item.put("parsed_at", r.getParsedAt() == null ? "" : r.getParsedAt().toString());
            try {
                item.set("result", MAPPER.readTree(r.getResultJson()));
            } catch (JsonProcessingException | NullPointerException e) {
                item.putObject("result"); // kharab row crash na kare
            }
        }

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(MAPPER.writeValueAsString(out));
    }
}
