package controllers;

import java.io.IOException;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/signout.do")
public class SignoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute("verifiedEmail");
            session.removeAttribute("verifiedAt");
            session.removeAttribute("otp");
            session.removeAttribute("otpEmail");
            session.removeAttribute("otpCreatedAt");
            session.removeAttribute("otpAttempts");
            session.invalidate();
        }
        response.setContentType("text/plain");
        response.getWriter().print(true);
    }
}
