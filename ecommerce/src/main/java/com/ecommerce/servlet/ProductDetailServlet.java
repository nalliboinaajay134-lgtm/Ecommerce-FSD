package com.ecommerce.servlet;

import com.ecommerce.data.DataStore;
import com.ecommerce.model.Product;
import com.ecommerce.util.HtmlBuilder;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/product")
public class ProductDetailServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String idParam = request.getParameter("id");
        String cp = request.getContextPath();
        if (idParam == null) {
            response.sendRedirect(cp + "/products");
            return;
        }

        Product p;
        try {
            p = DataStore.getProduct(Integer.parseInt(idParam));
        } catch (NumberFormatException e) {
            p = null;
        }

        out.println(HtmlBuilder.pageStart(p != null ? p.getName() : "Not Found", request));

        if (p == null) {
            out.println(HtmlBuilder.message("Product not found.", true));
            out.println("<a href='" + cp + "/products' class='btn'>Back to Products</a>");
        } else {
            out.println("<div class='detail-layout'>");
            out.println("<img src='" + HtmlBuilder.escapeHtml(p.getImageUrl()) + "' alt='" + HtmlBuilder.escapeHtml(p.getName()) + "'>");
            out.println("<div class='detail-info'>");
            out.println("<span class='cat'>" + HtmlBuilder.escapeHtml(p.getCategory()) + "</span>");
            out.println("<h2>" + HtmlBuilder.escapeHtml(p.getName()) + "</h2>");
            out.println("<div class='price'>$" + String.format("%.2f", p.getPrice()) + "</div>");
            out.println("<p style='margin:14px 0;line-height:1.6;'>" + HtmlBuilder.escapeHtml(p.getDescription()) + "</p>");
            out.println("<p style='color:" + (p.getStock() > 0 ? "#16a34a" : "#dc2626") + ";font-weight:bold;'>"
                    + (p.getStock() > 0 ? "In Stock (" + p.getStock() + " available)" : "Out of Stock") + "</p>");

            if (p.getStock() > 0) {
                out.println("<form action='" + cp + "/cart' method='post' style='margin-top:16px;display:flex;gap:10px;align-items:center;'>");
                out.println("<input type='hidden' name='action' value='add'>");
                out.println("<input type='hidden' name='productId' value='" + p.getId() + "'>");
                out.println("<label>Qty: <input type='number' name='quantity' value='1' min='1' max='" + p.getStock() + "' style='width:60px;padding:6px;border:1px solid #ccc;border-radius:4px;'></label>");
                out.println("<button type='submit' class='btn btn-green'>Add to Cart</button>");
                out.println("</form>");
            }

            out.println("<a href='" + cp + "/products' style='display:inline-block;margin-top:16px;'>&#8592; Back to Products</a>");
            out.println("</div></div>");
        }

        out.println(HtmlBuilder.pageEnd());
    }
}
