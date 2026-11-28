package com.ecommerce.util;

import com.ecommerce.model.CartItem;
import com.ecommerce.model.User;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.List;

public class HtmlBuilder {

    private static final String CSS = ""
            + "* { margin:0; padding:0; box-sizing:border-box; }"
            + "body { font-family: Arial, sans-serif; background:#f5f5f5; color:#333; }"
            + "a { color:#2563eb; text-decoration:none; }"
            + "a:hover { text-decoration:underline; }"
            + ".nav { background:#1e293b; color:#fff; padding:12px 24px; display:flex; align-items:center; justify-content:space-between; }"
            + ".nav a { color:#fff; margin-left:16px; }"
            + ".nav .brand { font-size:20px; font-weight:bold; }"
            + ".nav .links { display:flex; align-items:center; gap:12px; }"
            + ".container { max-width:1100px; margin:24px auto; padding:0 16px; }"
            + ".grid { display:grid; grid-template-columns:repeat(auto-fill,minmax(240px,1fr)); gap:20px; }"
            + ".card { background:#fff; border:1px solid #ddd; border-radius:6px; padding:16px; }"
            + ".card img { width:100%; height:180px; object-fit:cover; border-radius:4px; }"
            + ".card h3 { margin:10px 0 6px; font-size:16px; }"
            + ".card .price { color:#16a34a; font-weight:bold; font-size:18px; }"
            + ".card .cat { font-size:12px; color:#888; }"
            + "table { width:100%; border-collapse:collapse; background:#fff; }"
            + "th,td { padding:10px 14px; text-align:left; border-bottom:1px solid #eee; }"
            + "th { background:#f8f8f8; }"
            + ".btn { display:inline-block; padding:8px 18px; background:#2563eb; color:#fff; border:none; border-radius:4px; cursor:pointer; font-size:14px; }"
            + ".btn:hover { background:#1d4ed8; text-decoration:none; }"
            + ".btn-danger { background:#dc2626; }"
            + ".btn-danger:hover { background:#b91c1c; }"
            + ".btn-green { background:#16a34a; }"
            + ".btn-green:hover { background:#15803d; }"
            + "form.inline { display:inline; }"
            + ".form-group { margin-bottom:14px; }"
            + ".form-group label { display:block; margin-bottom:4px; font-weight:bold; font-size:14px; }"
            + ".form-group input, .form-group textarea, .form-group select { width:100%; padding:8px; border:1px solid #ccc; border-radius:4px; font-size:14px; }"
            + ".form-box { max-width:420px; margin:40px auto; background:#fff; padding:30px; border-radius:6px; border:1px solid #ddd; }"
            + ".msg { padding:10px 16px; border-radius:4px; margin-bottom:16px; }"
            + ".msg-error { background:#fee2e2; color:#991b1b; }"
            + ".msg-success { background:#dcfce7; color:#166534; }"
            + ".detail-layout { display:flex; gap:30px; background:#fff; padding:24px; border-radius:6px; border:1px solid #ddd; }"
            + ".detail-layout img { width:320px; height:300px; object-fit:cover; border-radius:4px; }"
            + ".detail-info { flex:1; }"
            + ".detail-info h2 { margin-bottom:10px; }"
            + ".detail-info .price { font-size:24px; color:#16a34a; font-weight:bold; margin:10px 0; }"
            + ".search-bar { display:flex; gap:8px; margin-bottom:20px; }"
            + ".search-bar input { flex:1; padding:8px 12px; border:1px solid #ccc; border-radius:4px; }"
            + ".hero { text-align:center; padding:40px 20px; background:#fff; border-radius:6px; margin-bottom:24px; border:1px solid #ddd; }"
            + ".hero h1 { font-size:28px; margin-bottom:10px; }"
            + ".hero p { color:#666; margin-bottom:16px; }"
            + ".footer { text-align:center; padding:20px; color:#888; font-size:13px; margin-top:40px; }";

    public static String pageStart(String title, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        int cartCount = 0;
        if (session != null) {
            @SuppressWarnings("unchecked")
            List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
            if (cart != null) cartCount = cart.size();
        }

        String cp = request.getContextPath();

        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head>");
        sb.append("<meta charset='UTF-8'>");
        sb.append("<meta name='viewport' content='width=device-width,initial-scale=1'>");
        sb.append("<title>").append(title).append(" - ShopEasy</title>");
        sb.append("<style>").append(CSS).append("</style>");
        sb.append("</head><body>");

        // Navigation bar
        sb.append("<div class='nav'>");
        sb.append("<a href='").append(cp).append("/home' class='brand' style='margin-left:0;color:#fff;'>&#128722; ShopEasy</a>");
        sb.append("<div class='links'>");
        sb.append("<a href='").append(cp).append("/home'>Home</a>");
        sb.append("<a href='").append(cp).append("/products'>Products</a>");
        sb.append("<a href='").append(cp).append("/cart'>Cart (").append(cartCount).append(")</a>");

        if (user != null) {
            sb.append("<a href='").append(cp).append("/orders'>My Orders</a>");
            sb.append("<span style='color:#93c5fd;'>Hi, ").append(escapeHtml(user.getFullName())).append("</span>");
            sb.append("<a href='").append(cp).append("/logout'>Logout</a>");
        } else {
            sb.append("<a href='").append(cp).append("/login'>Login</a>");
            sb.append("<a href='").append(cp).append("/register'>Register</a>");
        }

        sb.append("</div></div>");
        sb.append("<div class='container'>");
        return sb.toString();
    }

    public static String pageEnd() {
        return "</div><div class='footer'>&copy; 2026 ShopEasy. All rights reserved.</div></body></html>";
    }

    public static String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }

    public static String message(String text, boolean isError) {
        String cls = isError ? "msg msg-error" : "msg msg-success";
        return "<div class='" + cls + "'>" + escapeHtml(text) + "</div>";
    }
}
