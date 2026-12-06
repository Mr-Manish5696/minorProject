package controllers;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import utils.EmailManager;
import utils.Validator;

@WebServlet("/send_otp.do")
public class SendOTPServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(SendOTPServlet.class.getName());
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final long RESEND_COOLDOWN_MS = 60_000;
    private static final Map<String, Long> LAST_SENT_BY_EMAIL = new ConcurrentHashMap<>();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        response.setContentType("text/plain");

        String email = Validator.normalizeEmail(request.getParameter("signInEmail"));
        if (!Validator.isValidEmail(email)) {
            response.getWriter().print("false");
            System.out.println(">>>>>>>>>>> false_1 <<<<<<<<<<<<<<");
            return;
        }

        HttpSession session = request.getSession();
        long now = System.currentTimeMillis();

        Long sessionLast = (Long) session.getAttribute("otpSentAt");
        Long emailLast = LAST_SENT_BY_EMAIL.get(email);
        if ((sessionLast != null && now - sessionLast < RESEND_COOLDOWN_MS)
                || (emailLast != null && now - emailLast < RESEND_COOLDOWN_MS)) {
            response.getWriter().print("cooldown");
            System.out.println(">>>>>>>>>>> false_2 <<<<<<<<<<<<<<");
            return;
        }

        if (LAST_SENT_BY_EMAIL.size() > 10_000) {
            System.out.println(">>>>>>>>>>> false_3 <<<<<<<<<<<<<<");
            LAST_SENT_BY_EMAIL.clear();
        }
        session.setAttribute("otpSentAt", now);
        LAST_SENT_BY_EMAIL.put(email, now);

        String otp = String.valueOf(100000 + RANDOM.nextInt(900000));
        boolean sent = EmailManager.sendEmail(email, otp);

        System.out.println(">>>>>>>>>>>>>>>>>" + sent + "<<<<<<<<<<<<<<<<<<");

        if (sent) {
            session.setAttribute("otp", otp);
            session.setAttribute("otpEmail", email);
            session.setAttribute("otpCreatedAt", now);
            session.removeAttribute("otpAttempts");
            LOG.info("OTP sent successfully");
        } else {
            session.removeAttribute("otpSentAt");
            LAST_SENT_BY_EMAIL.remove(email);
            LOG.warning("OTP email could not be sent");
        }

        response.getWriter().print(sent);
    }
}