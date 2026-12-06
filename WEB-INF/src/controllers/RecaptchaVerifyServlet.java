package controllers;

import java.io.IOException;
import java.util.logging.Logger;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import utils.CaptchaManager;

@WebServlet("/recaptcha_verify.do")
public class RecaptchaVerifyServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(RecaptchaVerifyServlet.class.getName());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        boolean verified = CaptchaManager.verifyCaptcha(request.getParameter("g-recaptcha-response"));
        System.out.println(request.getParameter("g-recaptcha-response"));

        System.out.println(verified);

        if (verified) {
            request.getSession().setAttribute("recaptchaVerifiedAt", System.currentTimeMillis());
        } else {
            request.getSession().removeAttribute("recaptchaVerifiedAt");
            LOG.info("reCAPTCHA verification failed");
        }

        response.setContentType("text/plain");
        response.getWriter().print(verified);
    }
}
