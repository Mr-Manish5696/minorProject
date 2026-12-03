package controllers;

import java.io.IOException;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import models.Resume;
import utils.Validator;

@WebServlet("/email_exist.do")
public class EmailExistServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        String email = Validator.normalizeEmail(request.getParameter("signInEmail"));
        boolean exist = Validator.isValidEmail(email) &&
                Resume.checkEmailExists(email);
        System.out.println(email);
        System.out.println(exist);
        response.setContentType("text/plain");
        response.getWriter().print(exist);
    }
}