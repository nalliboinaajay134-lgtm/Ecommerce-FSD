package com.ecommerce.servlet;

import com.ecommerce.data.DataStore;
import com.ecommerce.model.Product;
import com.ecommerce.util.HtmlBuilder;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        String cp = request.getContextPath();

        out.println(HtmlBuilder.pageStart("Home", request));

        // Hero section
        out.println("<div class='hero'>");
        out.println("<h1>Welcome to ShopEasy</h1>");
        out.println("<p>Discover amazing products at great prices. Shop with confidence!</p>");
        out.println("<a href='" + cp + "/products' class='btn'>Browse All Products</a>");
        out.println("</div>");

        // Featured products
        out.println("<h2 style='margin-bottom:16px;'>Featured Products</h2>");
        out.println("<div class='grid'>");

        List<Product> products = DataStore.getAllProducts();
        int count = Math.min(products.size(), 8);
        for (int i = 0; i < count; i++) {
            Product p = products.get(i);
            out.println("<div class='card'>");
            out.println("<img src='" + HtmlBuilder.escapeHtml(p.getImageUrl()) + "' alt='" + HtmlBuilder.escapeHtml(p.getName()) + "'>");
            out.println("<span class='cat'>" + HtmlBuilder.escapeHtml(p.getCategory()) + "</span>");
            out.println("<h3><a href='" + cp + "/product?id=" + p.getId() + "'>" + HtmlBuilder.escapeHtml(p.getName()) + "</a></h3>");
            out.println("<div class='price'>$" + String.format("%.2f", p.getPrice()) + "</div>");
            out.println("<form action='" + cp + "/cart' method='post' style='margin-top:8px;'>");
            out.println("<input type='hidden' name='action' value='add'>");
            out.println("<input type='hidden' name='productId' value='" + p.getId() + "'>");
            out.println("<button type='submit' class='btn'>Add to Cart</button>");
            out.println("</form>");
            out.println("</div>");
        }

        out.println("</div>");

        // Categories
        out.println("<h2 style='margin:30px 0 16px;'>Shop by Category</h2>");
        out.println("<div style='display:flex;flex-wrap:wrap;gap:10px;'>");
        for (String cat : DataStore.getAllCategories()) {
            out.println("<a href='" + cp + "/products?category=" + HtmlBuilder.escapeHtml(cat) + "' class='btn' style='background:#475569;'>" + HtmlBuilder.escapeHtml(cat) + "</a>");
        }
        out.println("</div>");

        out.println(HtmlBuilder.pageEnd());
    }
}
