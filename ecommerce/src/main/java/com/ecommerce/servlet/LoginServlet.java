package com.ecommerce.servlet;

import com.ecommerce.data.DataStore;
import com.ecommerce.model.User;
import com.ecommerce.util.HtmlBuilder;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        out.println(HtmlBuilder.pageStart("Login", request));
        String cp = request.getContextPath();

        String msg = request.getParameter("msg");
        if ("registered".equals(msg)) out.println(HtmlBuilder.message("Registration successful! Please login.", false));
        if ("loginrequired".equals(msg)) out.println(HtmlBuilder.message("Please login to continue.", true));

        out.println("<div class='form-box'>");
        out.println("<h2 style='margin-bottom:20px;text-align:center;'>Login</h2>");
        out.println("<p style='font-size:12px;color:#666;text-align:center;margin-bottom:14px;'>Demo account: <b>john</b> / password: <b>password123</b></p>");
        out.println("<form action='" + cp + "/login' method='post'>");
        out.println("<div class='form-group'><label>Username</label><input type='text' name='username' required></div>");
        out.println("<div class='form-group'><label>Password</label><input type='password' name='password' required></div>");
        out.println("<button type='submit' class='btn' style='width:100%;'>Login</button>");
        out.println("</form>");
        out.println("<p style='margin-top:14px;text-align:center;'>Don't have an account? <a href='" + cp + "/register'>Register here</a></p>");
        out.println("</div>");

        out.println(HtmlBuilder.pageEnd());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String cp = request.getContextPath();

        User user = DataStore.authenticateUser(username, password);

        if (user != null) {
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            String redirect = (String) session.getAttribute("redirectAfterLogin");
            session.removeAttribute("redirectAfterLogin");
            response.sendRedirect(redirect != null ? redirect : (cp + "/home"));
        } else {
            response.setContentType("text/html;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.println(HtmlBuilder.pageStart("Login", request));
            out.println("<div class='form-box'>");
            out.println("<h2 style='margin-bottom:20px;text-align:center;'>Login</h2>");
            out.println(HtmlBuilder.message("Invalid username or password.", true));
            out.println("<form action='" + cp + "/login' method='post'>");
            out.println("<div class='form-group'><label>Username</label><input type='text' name='username' value='" + HtmlBuilder.escapeHtml(username) + "' required></div>");
            out.println("<div class='form-group'><label>Password</label><input type='password' name='password' required></div>");
            out.println("<button type='submit' class='btn' style='width:100%;'>Login</button>");
            out.println("</form>");
            out.println("<p style='margin-top:14px;text-align:center;'>Don't have an account? <a href='" + cp + "/register'>Register here</a></p>");
            out.println("</div>");
            out.println(HtmlBuilder.pageEnd());
        }
    }
}
