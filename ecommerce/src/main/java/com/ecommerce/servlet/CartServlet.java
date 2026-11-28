package com.ecommerce.servlet;

import com.ecommerce.data.DataStore;
import com.ecommerce.model.CartItem;
import com.ecommerce.model.Product;
import com.ecommerce.util.HtmlBuilder;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    @SuppressWarnings("unchecked")
    private List<CartItem> getCart(HttpServletRequest request) {
        HttpSession session = request.getSession();
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        List<CartItem> cart = getCart(request);

        out.println(HtmlBuilder.pageStart("Shopping Cart", request));
        String cp = request.getContextPath();
        out.println("<h2 style='margin-bottom:16px;'>Shopping Cart</h2>");

        String msg = request.getParameter("msg");
        if ("added".equals(msg)) out.println(HtmlBuilder.message("Item added to cart!", false));
        if ("removed".equals(msg)) out.println(HtmlBuilder.message("Item removed from cart.", false));
        if ("updated".equals(msg)) out.println(HtmlBuilder.message("Cart updated.", false));

        if (cart.isEmpty()) {
            out.println("<p>Your cart is empty.</p>");
            out.println("<a href='" + cp + "/products' class='btn' style='margin-top:12px;'>Continue Shopping</a>");
        } else {
            out.println("<table>");
            out.println("<tr><th>Product</th><th>Price</th><th>Quantity</th><th>Subtotal</th><th>Action</th></tr>");

            double total = 0;
            for (int i = 0; i < cart.size(); i++) {
                CartItem item = cart.get(i);
                total += item.getSubtotal();
                out.println("<tr>");
                out.println("<td><a href='" + cp + "/product?id=" + item.getProduct().getId() + "'>" + HtmlBuilder.escapeHtml(item.getProduct().getName()) + "</a></td>");
                out.println("<td>$" + String.format("%.2f", item.getProduct().getPrice()) + "</td>");
                out.println("<td>");
                out.println("<form action='" + cp + "/cart' method='post' style='display:flex;gap:4px;align-items:center;'>");
                out.println("<input type='hidden' name='action' value='update'>");
                out.println("<input type='hidden' name='index' value='" + i + "'>");
                out.println("<input type='number' name='quantity' value='" + item.getQuantity() + "' min='1' max='99' style='width:50px;padding:4px;border:1px solid #ccc;border-radius:4px;'>");
                out.println("<button type='submit' class='btn' style='padding:4px 8px;font-size:12px;'>Update</button>");
                out.println("</form>");
                out.println("</td>");
                out.println("<td>$" + String.format("%.2f", item.getSubtotal()) + "</td>");
                out.println("<td>");
                out.println("<form action='" + cp + "/cart' method='post' class='inline'>");
                out.println("<input type='hidden' name='action' value='remove'>");
                out.println("<input type='hidden' name='index' value='" + i + "'>");
                out.println("<button type='submit' class='btn btn-danger' style='padding:4px 10px;font-size:12px;'>Remove</button>");
                out.println("</form>");
                out.println("</td>");
                out.println("</tr>");
            }

            out.println("<tr><td colspan='3' style='text-align:right;font-weight:bold;'>Total:</td>");
            out.println("<td style='font-weight:bold;color:#16a34a;font-size:18px;'>$" + String.format("%.2f", total) + "</td><td></td></tr>");
            out.println("</table>");

            out.println("<div style='margin-top:16px;display:flex;gap:10px;'>");
            out.println("<a href='" + cp + "/products' class='btn' style='background:#475569;'>Continue Shopping</a>");
            out.println("<a href='" + cp + "/checkout' class='btn btn-green'>Proceed to Checkout</a>");
            out.println("</div>");
        }

        out.println(HtmlBuilder.pageEnd());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<CartItem> cart = getCart(request);
        String action = request.getParameter("action");
        String cp = request.getContextPath();

        if ("add".equals(action)) {
            int productId = Integer.parseInt(request.getParameter("productId"));
            int qty = 1;
            String qtyParam = request.getParameter("quantity");
            if (qtyParam != null) {
                try { qty = Integer.parseInt(qtyParam); } catch (NumberFormatException ignored) {}
            }
            Product product = DataStore.getProduct(productId);
            if (product != null) {
                boolean found = false;
                for (CartItem item : cart) {
                    if (item.getProduct().getId() == productId) {
                        item.setQuantity(item.getQuantity() + qty);
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    cart.add(new CartItem(product, qty));
                }
            }
            response.sendRedirect(cp + "/cart?msg=added");

        } else if ("remove".equals(action)) {
            int index = Integer.parseInt(request.getParameter("index"));
            if (index >= 0 && index < cart.size()) {
                cart.remove(index);
            }
            response.sendRedirect(cp + "/cart?msg=removed");

        } else if ("update".equals(action)) {
            int index = Integer.parseInt(request.getParameter("index"));
            int qty = Integer.parseInt(request.getParameter("quantity"));
            if (index >= 0 && index < cart.size() && qty > 0) {
                cart.get(index).setQuantity(qty);
            }
            response.sendRedirect(cp + "/cart?msg=updated");

        } else {
            response.sendRedirect(cp + "/cart");
        }
    }
}
