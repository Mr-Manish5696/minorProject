package controllers;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import utils.Validator;

@WebServlet("/verify_otp.do")
public class VerifyOTPServlet extends HttpServlet {

    private static final long OTP_VALID_MS = 10 * 60_000;
    private static final int MAX_ATTEMPTS = 5;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        response.setContentType("text/plain");

        HttpSession session = request.getSession(false);
        String email = Validator.normalizeEmail(request.getParameter("signInEmail"));
        String code = request.getParameter("otp");
        code = code == null ? "" : code.trim();

        if (session == null || !check(session, email, code)) {
            response.getWriter().print(false);
            return;
        }

        session.setAttribute("verifiedEmail", email);
        session.setAttribute("verifiedAt", System.currentTimeMillis());
        response.getWriter().print(true);
    }

    private static boolean check(HttpSession session, String email, String code) {
        String otp = (String) session.getAttribute("otp");
        String otpEmail = (String) session.getAttribute("otpEmail");
        Long createdAt = (Long) session.getAttribute("otpCreatedAt");

        if (otp == null || otpEmail == null || createdAt == null || !otpEmail.equals(email)) {
            return false;
        }
        if (System.currentTimeMillis() - createdAt > OTP_VALID_MS) {
            clearOtp(session);
            return false;
        }

        Integer attempts = (Integer) session.getAttribute("otpAttempts");
        attempts = attempts == null ? 1 : attempts + 1;
        if (attempts > MAX_ATTEMPTS) {
            clearOtp(session);
            return false;
        }
        session.setAttribute("otpAttempts", attempts);

        boolean match = MessageDigest.isEqual(
                otp.getBytes(StandardCharsets.UTF_8), code.getBytes(StandardCharsets.UTF_8));
        if (match) {
            clearOtp(session); // ek OTP = ek baar
        }
        return match;
    }

    private static void clearOtp(HttpSession session) {
        session.removeAttribute("otp");
        session.removeAttribute("otpEmail");
        session.removeAttribute("otpCreatedAt");
        session.removeAttribute("otpAttempts");
    }
}
