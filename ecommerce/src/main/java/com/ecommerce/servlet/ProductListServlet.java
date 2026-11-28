package com.ecommerce.servlet;

import com.ecommerce.data.DataStore;
import com.ecommerce.model.Product;
import com.ecommerce.util.HtmlBuilder;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/products")
public class ProductListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String search = request.getParameter("search");
        String category = request.getParameter("category");

        List<Product> products;
        String heading = "All Products";

        if (search != null && !search.trim().isEmpty()) {
            products = DataStore.searchProducts(search.trim());
            heading = "Search Results for '" + HtmlBuilder.escapeHtml(search) + "'";
        } else if (category != null && !category.trim().isEmpty()) {
            products = DataStore.getProductsByCategory(category.trim());
            heading = "Category: " + HtmlBuilder.escapeHtml(category);
        } else {
            products = DataStore.getAllProducts();
        }

        out.println(HtmlBuilder.pageStart("Products", request));
        String cp = request.getContextPath();

        // Search bar
        out.println("<form action='" + cp + "/products' method='get' class='search-bar'>");
        out.println("<input type='text' name='search' placeholder='Search products...' value='" + HtmlBuilder.escapeHtml(search != null ? search : "") + "'>");
        out.println("<button type='submit' class='btn'>Search</button>");
        out.println("</form>");

        // Category filter
        out.println("<div style='margin-bottom:16px;display:flex;flex-wrap:wrap;gap:8px;align-items:center;'>");
        out.println("<strong>Categories:</strong>");
        out.println("<a href='" + cp + "/products' class='btn' style='padding:4px 12px;font-size:12px;background:#475569;'>All</a>");
        for (String cat : DataStore.getAllCategories()) {
            String bg = cat.equals(category) ? "background:#2563eb;" : "background:#475569;";
            out.println("<a href='" + cp + "/products?category=" + HtmlBuilder.escapeHtml(cat) + "' class='btn' style='padding:4px 12px;font-size:12px;" + bg + "'>" + HtmlBuilder.escapeHtml(cat) + "</a>");
        }
        out.println("</div>");

        out.println("<h2 style='margin-bottom:16px;'>" + heading + " (" + products.size() + ")</h2>");

        if (products.isEmpty()) {
            out.println("<p>No products found.</p>");
        } else {
            out.println("<div class='grid'>");
            for (Product p : products) {
                out.println("<div class='card'>");
                out.println("<img src='" + HtmlBuilder.escapeHtml(p.getImageUrl()) + "' alt='" + HtmlBuilder.escapeHtml(p.getName()) + "'>");
                out.println("<span class='cat'>" + HtmlBuilder.escapeHtml(p.getCategory()) + "</span>");
                out.println("<h3><a href='" + cp + "/product?id=" + p.getId() + "'>" + HtmlBuilder.escapeHtml(p.getName()) + "</a></h3>");
                out.println("<p style='font-size:13px;color:#666;margin:4px 0;'>" + HtmlBuilder.escapeHtml(p.getDescription().length() > 60 ? p.getDescription().substring(0, 60) + "..." : p.getDescription()) + "</p>");
                out.println("<div class='price'>$" + String.format("%.2f", p.getPrice()) + "</div>");
                out.println("<div style='margin-top:8px;display:flex;gap:6px;'>");
                out.println("<a href='" + cp + "/product?id=" + p.getId() + "' class='btn' style='background:#475569;font-size:12px;'>View</a>");
                out.println("<form action='" + cp + "/cart' method='post' class='inline'>");
                out.println("<input type='hidden' name='action' value='add'>");
                out.println("<input type='hidden' name='productId' value='" + p.getId() + "'>");
                out.println("<button type='submit' class='btn' style='font-size:12px;'>Add to Cart</button>");
                out.println("</form>");
                out.println("</div>");
                out.println("</div>");
            }
            out.println("</div>");
        }

        out.println(HtmlBuilder.pageEnd());
    }
}
