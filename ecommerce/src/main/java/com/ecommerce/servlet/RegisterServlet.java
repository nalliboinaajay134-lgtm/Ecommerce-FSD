package com.ecommerce.servlet;

import com.ecommerce.data.DataStore;
import com.ecommerce.model.User;
import com.ecommerce.util.HtmlBuilder;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        out.println(HtmlBuilder.pageStart("Register", request));
        String cp = request.getContextPath();
        out.println("<div class='form-box'>");
        out.println("<h2 style='margin-bottom:20px;text-align:center;'>Create Account</h2>");
        out.println("<form action='" + cp + "/register' method='post'>");
        out.println("<div class='form-group'><label>Full Name</label><input type='text' name='fullName' required></div>");
        out.println("<div class='form-group'><label>Email</label><input type='email' name='email' required></div>");
        out.println("<div class='form-group'><label>Username</label><input type='text' name='username' required></div>");
        out.println("<div class='form-group'><label>Password</label><input type='password' name='password' required minlength='4'></div>");
        out.println("<button type='submit' class='btn' style='width:100%;'>Register</button>");
        out.println("</form>");
        out.println("<p style='margin-top:14px;text-align:center;'>Already have an account? <a href='" + cp + "/login'>Login here</a></p>");
        out.println("</div>");
        out.println(HtmlBuilder.pageEnd());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String cp = request.getContextPath();

        if (fullName != null) fullName = fullName.trim();
        if (email != null) email = email.trim();
        if (username != null) username = username.trim();

        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            renderForm(request, response, cp, fullName, email, "Please fill in all required fields.");
            return;
        }

        if (DataStore.getUserByUsername(username) != null) {
            renderForm(request, response, cp, fullName, email, "Username already exists. Please choose another.");
            return;
        }

        User user = DataStore.registerUser(username, password, email, fullName);

        if (user != null) {
            response.sendRedirect(cp + "/login?msg=registered");
        } else {
            renderForm(request, response, cp, fullName, email, "Registration failed. Please try again.");
        }
    }

    private void renderForm(HttpServletRequest request, HttpServletResponse response, String cp,
                            String fullName, String email, String errorMessage) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println(HtmlBuilder.pageStart("Register", request));
        out.println("<div class='form-box'>");
        out.println("<h2 style='margin-bottom:20px;text-align:center;'>Create Account</h2>");
        out.println(HtmlBuilder.message(errorMessage, true));
        out.println("<form action='" + cp + "/register' method='post'>");
        out.println("<div class='form-group'><label>Full Name</label><input type='text' name='fullName' value='" + HtmlBuilder.escapeHtml(fullName) + "' required></div>");
        out.println("<div class='form-group'><label>Email</label><input type='email' name='email' value='" + HtmlBuilder.escapeHtml(email) + "' required></div>");
        out.println("<div class='form-group'><label>Username</label><input type='text' name='username' required></div>");
        out.println("<div class='form-group'><label>Password</label><input type='password' name='password' required minlength='4'></div>");
        out.println("<button type='submit' class='btn' style='width:100%;'>Register</button>");
        out.println("</form>");
        out.println("<p style='margin-top:14px;text-align:center;'>Already have an account? <a href='" + cp + "/login'>Login here</a></p>");
        out.println("</div>");
        out.println(HtmlBuilder.pageEnd());
    }
}
