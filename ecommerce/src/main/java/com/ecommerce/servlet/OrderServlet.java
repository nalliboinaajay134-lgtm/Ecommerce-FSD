package com.ecommerce.servlet;

import com.ecommerce.data.DataStore;
import com.ecommerce.model.*;
import com.ecommerce.util.HtmlBuilder;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet(urlPatterns = {"/orders", "/order-confirmation"})
public class OrderServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        String cp = request.getContextPath();

        if (user == null) {
            session.setAttribute("redirectAfterLogin", request.getRequestURI());
            response.sendRedirect(cp + "/login?msg=loginrequired");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String path = request.getServletPath();

        if ("/order-confirmation".equals(path)) {
            showOrderConfirmation(request, out, user);
        } else {
            showOrderHistory(out, request, user);
        }
    }

    private void showOrderConfirmation(HttpServletRequest request, PrintWriter out, User user) {
        out.println(HtmlBuilder.pageStart("Order Confirmed", request));
        String cp = request.getContextPath();

        String orderIdParam = request.getParameter("orderId");
        out.println("<div class='form-box' style='max-width:600px;text-align:center;'>");
        out.println("<h2 style='color:#16a34a;'>&#10004; Order Placed Successfully!</h2>");
        out.println("<p style='margin:16px 0;'>Thank you, " + HtmlBuilder.escapeHtml(user.getFullName()) + "!</p>");
        if (orderIdParam != null) {
            out.println("<p>Order ID: <strong>#" + HtmlBuilder.escapeHtml(orderIdParam) + "</strong></p>");
        }
        out.println("<p style='color:#666;margin:10px 0;'>Your order is being processed. You will receive updates via email.</p>");
        out.println("<div style='margin-top:20px;display:flex;gap:10px;justify-content:center;'>");
        out.println("<a href='" + cp + "/orders' class='btn'>View My Orders</a>");
        out.println("<a href='" + cp + "/products' class='btn' style='background:#475569;'>Continue Shopping</a>");
        out.println("</div>");
        out.println("</div>");

        out.println(HtmlBuilder.pageEnd());
    }

    private void showOrderHistory(PrintWriter out, HttpServletRequest request, User user) {
        out.println(HtmlBuilder.pageStart("My Orders", request));
        String cp = request.getContextPath();
        out.println("<h2 style='margin-bottom:16px;'>My Orders</h2>");

        List<Order> orders = DataStore.getUserOrders(user.getId());

        if (orders.isEmpty()) {
            out.println("<p>You have no orders yet.</p>");
            out.println("<a href='" + cp + "/products' class='btn' style='margin-top:12px;'>Start Shopping</a>");
        } else {
            for (int i = orders.size() - 1; i >= 0; i--) {
                Order order = orders.get(i);
                out.println("<div class='card' style='margin-bottom:16px;'>");
                out.println("<div style='display:flex;justify-content:space-between;align-items:center;margin-bottom:10px;'>");
                out.println("<h3>Order #" + order.getId() + "</h3>");
                out.println("<span style='background:#fef9c3;color:#854d0e;padding:4px 10px;border-radius:12px;font-size:12px;'>" + HtmlBuilder.escapeHtml(order.getStatus()) + "</span>");
                out.println("</div>");
                out.println("<p style='color:#666;font-size:13px;margin-bottom:8px;'>Date: " + order.getFormattedDate() + "</p>");
                out.println("<p style='color:#666;font-size:13px;margin-bottom:8px;'>Ship to: " + HtmlBuilder.escapeHtml(order.getShippingAddress()) + "</p>");

                out.println("<table>");
                out.println("<tr><th>Product</th><th>Qty</th><th>Subtotal</th></tr>");
                for (CartItem item : order.getItems()) {
                    out.println("<tr>");
                    out.println("<td>" + HtmlBuilder.escapeHtml(item.getProduct().getName()) + "</td>");
                    out.println("<td>" + item.getQuantity() + "</td>");
                    out.println("<td>$" + String.format("%.2f", item.getSubtotal()) + "</td>");
                    out.println("</tr>");
                }
                out.println("</table>");

                out.println("<p style='text-align:right;font-weight:bold;margin-top:8px;'>Total: <span style='color:#16a34a;font-size:18px;'>$" + String.format("%.2f", order.getTotalAmount()) + "</span></p>");
                out.println("</div>");
            }
        }

        out.println(HtmlBuilder.pageEnd());
    }
}
