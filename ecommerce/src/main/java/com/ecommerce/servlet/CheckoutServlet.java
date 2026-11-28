package com.ecommerce.servlet;

import com.ecommerce.data.DataStore;
import com.ecommerce.model.*;
import com.ecommerce.util.HtmlBuilder;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    @SuppressWarnings("unchecked")
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        String cp = request.getContextPath();

        if (user == null) {
            session.setAttribute("redirectAfterLogin", cp + "/checkout");
            response.sendRedirect(cp + "/login?msg=loginrequired");
            return;
        }

        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            response.sendRedirect(cp + "/cart");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println(HtmlBuilder.pageStart("Checkout", request));

        double total = cart.stream().mapToDouble(CartItem::getSubtotal).sum();

        out.println("<h2 style='margin-bottom:16px;'>Checkout</h2>");
        out.println("<div style='display:flex;gap:24px;flex-wrap:wrap;'>");

        // Order summary
        out.println("<div style='flex:1;min-width:300px;'>");
        out.println("<h3 style='margin-bottom:10px;'>Order Summary</h3>");
        out.println("<table>");
        out.println("<tr><th>Product</th><th>Qty</th><th>Subtotal</th></tr>");
        for (CartItem item : cart) {
            out.println("<tr>");
            out.println("<td>" + HtmlBuilder.escapeHtml(item.getProduct().getName()) + "</td>");
            out.println("<td>" + item.getQuantity() + "</td>");
            out.println("<td>$" + String.format("%.2f", item.getSubtotal()) + "</td>");
            out.println("</tr>");
        }
        out.println("<tr><td colspan='2' style='text-align:right;font-weight:bold;'>Total:</td>");
        out.println("<td style='font-weight:bold;color:#16a34a;font-size:18px;'>$" + String.format("%.2f", total) + "</td></tr>");
        out.println("</table>");
        out.println("</div>");

        // Shipping form
        out.println("<div style='flex:1;min-width:300px;'>");
        out.println("<div class='form-box' style='margin:0;'>");
        out.println("<h3 style='margin-bottom:14px;'>Shipping Details</h3>");
        out.println("<form action='" + cp + "/checkout' method='post'>");
        out.println("<div class='form-group'><label>Full Name</label><input type='text' name='name' value='" + HtmlBuilder.escapeHtml(user.getFullName()) + "' required></div>");
        out.println("<div class='form-group'><label>Email</label><input type='email' name='email' value='" + HtmlBuilder.escapeHtml(user.getEmail()) + "' required></div>");
        out.println("<div class='form-group'><label>Shipping Address</label><textarea name='address' rows='3' required placeholder='Street, City, State, ZIP'></textarea></div>");
        out.println("<div class='form-group'><label>Phone</label><input type='tel' name='phone' required></div>");
        out.println("<button type='submit' class='btn btn-green' style='width:100%;'>Place Order ($" + String.format("%.2f", total) + ")</button>");
        out.println("</form>");
        out.println("</div>");
        out.println("</div>");

        out.println("</div>");
        out.println(HtmlBuilder.pageEnd());
    }

    @SuppressWarnings("unchecked")
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        String cp = request.getContextPath();

        if (user == null) {
            response.sendRedirect(cp + "/login?msg=loginrequired");
            return;
        }

        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            response.sendRedirect(cp + "/cart");
            return;
        }

        String address = request.getParameter("address");
        Order order = DataStore.placeOrder(user.getId(), cart, address);

        // Clear cart
        session.setAttribute("cart", new ArrayList<>());

        response.sendRedirect(cp + "/order-confirmation?orderId=" + order.getId());
    }
}
