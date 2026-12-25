package controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import utils.EmailManager;
import utils.Validator;

@WebServlet("/contact.do")
public class ContactServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String subject = req.getParameter("subject");
        String message = req.getParameter("message");

        boolean ok = !isEmpty(name) && !isEmpty(subject) && !isEmpty(message)
                && !isEmpty(email) && Validator.isValidEmail(email.trim())
                && EmailManager.sendContactMail(
                        name.trim(), email.trim(), subject.trim(), message.trim());

        res.sendRedirect(req.getContextPath()
                + "/index.jsp?contact=" + (ok ? "success" : "failed"));
    }

    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}
