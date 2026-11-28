package com.ecommerce.server;

import com.ecommerce.servlet.*;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import jakarta.servlet.http.*;
import java.io.*;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

/**
 * Built-in zero-dependency development server.
 * Enables running and testing the entire e-commerce servlet application
 * instantly on any machine with JDK, without requiring external Tomcat setup.
 */
public class DevServer {

    private static final int PORT = 8081;
    private static final String CONTEXT_PATH = "/ecommerce";

    // In-memory sessions: sessionId -> (attributeName -> value)
    private static final Map<String, Map<String, Object>> SESSIONS = new ConcurrentHashMap<>();

    // Map route -> Servlet instance
    private static final Map<String, HttpServlet> SERVLET_MAP = new HashMap<>();

    public static void main(String[] args) throws Exception {
        // Initialize all servlets
        HomeServlet homeServlet = new HomeServlet();
        homeServlet.init();

        ProductListServlet productListServlet = new ProductListServlet();
        productListServlet.init();

        ProductDetailServlet productDetailServlet = new ProductDetailServlet();
        productDetailServlet.init();

        CartServlet cartServlet = new CartServlet();
        cartServlet.init();

        LoginServlet loginServlet = new LoginServlet();
        loginServlet.init();

        RegisterServlet registerServlet = new RegisterServlet();
        registerServlet.init();

        LogoutServlet logoutServlet = new LogoutServlet();
        logoutServlet.init();

        CheckoutServlet checkoutServlet = new CheckoutServlet();
        checkoutServlet.init();

        OrderServlet orderServlet = new OrderServlet();
        orderServlet.init();

        // Route mappings
        SERVLET_MAP.put("/", homeServlet);
        SERVLET_MAP.put("/home", homeServlet);
        SERVLET_MAP.put("/index.html", homeServlet);
        SERVLET_MAP.put("/products", productListServlet);
        SERVLET_MAP.put("/product", productDetailServlet);
        SERVLET_MAP.put("/cart", cartServlet);
        SERVLET_MAP.put("/login", loginServlet);
        SERVLET_MAP.put("/register", registerServlet);
        SERVLET_MAP.put("/logout", logoutServlet);
        SERVLET_MAP.put("/checkout", checkoutServlet);
        SERVLET_MAP.put("/orders", orderServlet);
        SERVLET_MAP.put("/order-confirmation", orderServlet);

        int port = PORT;
        if (args != null && args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {}
        }
        String sysPort = System.getProperty("server.port");
        if (sysPort != null && !sysPort.isEmpty()) {
            try {
                port = Integer.parseInt(sysPort);
            } catch (NumberFormatException ignored) {}
        }

        HttpServer server = null;
        for (int p : new int[]{port, 8081, 8080, 8082, 8083, 8084, 8085}) {
            try {
                server = HttpServer.create(new InetSocketAddress(p), 0);
                port = p;
                break;
            } catch (IOException ignored) {}
        }
        if (server == null) {
            server = HttpServer.create(new InetSocketAddress(0), 0);
            port = server.getAddress().getPort();
        }

        server.createContext("/", new RootHandler());
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();

        System.out.println("==================================================================");
        System.out.println("   ShopEasy E-Commerce Server (Pure Java Servlets) Started!");
        System.out.println("   Access URL: http://localhost:" + port + CONTEXT_PATH + "/home");
        System.out.println("==================================================================");
        System.out.println("Press Ctrl+C to stop the server anytime.\n");
    }

    static class RootHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String fullPath = exchange.getRequestURI().getPath();

            // Redirect root "/" to "/ecommerce/home"
            if (fullPath.equals("/") || fullPath.equals(CONTEXT_PATH) || fullPath.equals(CONTEXT_PATH + "/")) {
                exchange.getResponseHeaders().set("Location", CONTEXT_PATH + "/home");
                exchange.sendResponseHeaders(302, -1);
                exchange.close();
                return;
            }

            if (!fullPath.startsWith(CONTEXT_PATH)) {
                exchange.sendResponseHeaders(404, 0);
                exchange.getResponseBody().write("404 Not Found".getBytes());
                exchange.close();
                return;
            }

            String servletPath = fullPath.substring(CONTEXT_PATH.length());
            if (servletPath.isEmpty()) servletPath = "/";

            HttpServlet servlet = SERVLET_MAP.get(servletPath);
            if (servlet == null) {
                exchange.sendResponseHeaders(404, 0);
                exchange.getResponseBody().write("404 Not Found".getBytes());
                exchange.close();
                return;
            }

            // Session ID handling via Cookie
            String cookieHeader = exchange.getRequestHeaders().getFirst("Cookie");
            String sessionId = extractSessionId(cookieHeader);
            boolean newSession = false;
            if (sessionId == null || !SESSIONS.containsKey(sessionId)) {
                sessionId = UUID.randomUUID().toString();
                SESSIONS.put(sessionId, new ConcurrentHashMap<>());
                newSession = true;
            }
            final String currentSessionId = sessionId;
            final Map<String, Object> sessionAttributes = SESSIONS.get(sessionId);

            // Parse Parameters (Query String + Form POST body)
            Map<String, String> params = new LinkedHashMap<>();
            parseQuery(exchange.getRequestURI().getRawQuery(), params);

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                InputStream is = exchange.getRequestBody();
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                byte[] buf = new byte[1024];
                int n;
                while ((n = is.read(buf)) != -1) {
                    baos.write(buf, 0, n);
                }
                String body = new String(baos.toByteArray(), StandardCharsets.UTF_8);
                parseQuery(body, params);
            }

            // Prepare Response capturing structures
            ByteArrayOutputStream respBodyStream = new ByteArrayOutputStream();
            PrintWriter respWriter = new PrintWriter(new OutputStreamWriter(respBodyStream, StandardCharsets.UTF_8), true);
            int[] statusCode = new int[]{200};
            String[] redirectUrl = new String[]{null};
            Map<String, String> respHeaders = new HashMap<>();

            // Dynamic Proxy for HttpSession
            HttpSession sessionProxy = (HttpSession) Proxy.newProxyInstance(
                    HttpSession.class.getClassLoader(),
                    new Class<?>[]{HttpSession.class},
                    (proxy, method, mArgs) -> {
                        String name = method.getName();
                        if ("getAttribute".equals(name)) {
                            return sessionAttributes.get((String) mArgs[0]);
                        } else if ("setAttribute".equals(name)) {
                            sessionAttributes.put((String) mArgs[0], mArgs[1]);
                            return null;
                        } else if ("removeAttribute".equals(name)) {
                            sessionAttributes.remove((String) mArgs[0]);
                            return null;
                        } else if ("getId".equals(name)) {
                            return currentSessionId;
                        } else if ("invalidate".equals(name)) {
                            SESSIONS.remove(currentSessionId);
                            return null;
                        }
                        return defaultValue(method.getReturnType());
                    }
            );

            // Dynamic Proxy for HttpServletRequest
            final String finalServletPath = servletPath;
            HttpServletRequest requestProxy = (HttpServletRequest) Proxy.newProxyInstance(
                    HttpServletRequest.class.getClassLoader(),
                    new Class<?>[]{HttpServletRequest.class},
                    (proxy, method, mArgs) -> {
                        String name = method.getName();
                        if ("getMethod".equals(name)) {
                            return exchange.getRequestMethod();
                        } else if ("getContextPath".equals(name)) {
                            return CONTEXT_PATH;
                        } else if ("getServletPath".equals(name)) {
                            return finalServletPath;
                        } else if ("getRequestURI".equals(name)) {
                            return exchange.getRequestURI().getPath();
                        } else if ("getParameter".equals(name)) {
                            return params.get((String) mArgs[0]);
                        } else if ("getParameterNames".equals(name)) {
                            return Collections.enumeration(params.keySet());
                        } else if ("getParameterMap".equals(name)) {
                            Map<String, String[]> map = new HashMap<>();
                            for (Map.Entry<String, String> e : params.entrySet()) {
                                map.put(e.getKey(), new String[]{e.getValue()});
                            }
                            return map;
                        } else if ("getParameterValues".equals(name)) {
                            String val = params.get((String) mArgs[0]);
                            return val != null ? new String[]{val} : null;
                        } else if ("getSession".equals(name)) {
                            if (mArgs == null || mArgs.length == 0 || Boolean.TRUE.equals(mArgs[0])) {
                                return sessionProxy;
                            } else {
                                return SESSIONS.containsKey(currentSessionId) ? sessionProxy : null;
                            }
                        } else if ("getDateHeader".equals(name)) {
                            return -1L;
                        } else if ("getHeader".equals(name)) {
                            return exchange.getRequestHeaders().getFirst((String) mArgs[0]);
                        } else if ("getCookies".equals(name)) {
                            return new Cookie[]{new Cookie("JSESSIONID", currentSessionId)};
                        } else if ("getCharacterEncoding".equals(name)) {
                            return "UTF-8";
                        }
                        return defaultValue(method.getReturnType());
                    }
            );

            // Dynamic Proxy for HttpServletResponse
            HttpServletResponse responseProxy = (HttpServletResponse) Proxy.newProxyInstance(
                    HttpServletResponse.class.getClassLoader(),
                    new Class<?>[]{HttpServletResponse.class},
                    (proxy, method, mArgs) -> {
                        String name = method.getName();
                        if ("setContentType".equals(name)) {
                            respHeaders.put("Content-Type", (String) mArgs[0]);
                            return null;
                        } else if ("getWriter".equals(name)) {
                            return respWriter;
                        } else if ("setStatus".equals(name)) {
                            statusCode[0] = (Integer) mArgs[0];
                            return null;
                        } else if ("sendRedirect".equals(name)) {
                            statusCode[0] = 302;
                            redirectUrl[0] = (String) mArgs[0];
                            return null;
                        } else if ("setHeader".equals(name)) {
                            respHeaders.put((String) mArgs[0], (String) mArgs[1]);
                            return null;
                        }
                        return defaultValue(method.getReturnType());
                    }
            );

            try {
                // Execute Servlet service
                servlet.service(requestProxy, responseProxy);
                respWriter.flush();

                // Send session cookie if new
                if (newSession) {
                    exchange.getResponseHeaders().add("Set-Cookie", "JSESSIONID=" + currentSessionId + "; Path=/; HttpOnly");
                }

                // Copy response headers
                for (Map.Entry<String, String> entry : respHeaders.entrySet()) {
                    exchange.getResponseHeaders().set(entry.getKey(), entry.getValue());
                }

                if (statusCode[0] == 302 && redirectUrl[0] != null) {
                    exchange.getResponseHeaders().set("Location", redirectUrl[0]);
                    exchange.sendResponseHeaders(302, -1);
                } else {
                    byte[] responseBytes = respBodyStream.toByteArray();
                    if (!exchange.getResponseHeaders().containsKey("Content-Type")) {
                        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                    }
                    exchange.sendResponseHeaders(statusCode[0], responseBytes.length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(responseBytes);
                    os.flush();
                }
            } catch (Exception e) {
                e.printStackTrace();
                byte[] err = ("500 Internal Server Error: " + e.getMessage()).getBytes();
                exchange.sendResponseHeaders(500, err.length);
                exchange.getResponseBody().write(err);
            } finally {
                exchange.close();
            }
        }

        private static void parseQuery(String query, Map<String, String> params) {
            if (query == null || query.isEmpty()) return;
            String[] pairs = query.split("&");
            for (String pair : pairs) {
                int idx = pair.indexOf("=");
                try {
                    if (idx > 0) {
                        String key = URLDecoder.decode(pair.substring(0, idx), "UTF-8");
                        String value = URLDecoder.decode(pair.substring(idx + 1), "UTF-8");
                        params.put(key, value);
                    } else if (!pair.isEmpty()) {
                        String key = URLDecoder.decode(pair, "UTF-8");
                        params.put(key, "");
                    }
                } catch (UnsupportedEncodingException ignored) {}
            }
        }

        private static String extractSessionId(String cookieHeader) {
            if (cookieHeader == null) return null;
            String[] cookies = cookieHeader.split(";");
            for (String cookie : cookies) {
                String[] parts = cookie.trim().split("=");
                if (parts.length == 2 && "JSESSIONID".equalsIgnoreCase(parts[0].trim())) {
                    return parts[1].trim();
                }
            }
            return null;
        }

        private static Object defaultValue(Class<?> returnType) {
            if (returnType == boolean.class) return false;
            if (returnType == int.class) return 0;
            if (returnType == long.class) return 0L;
            if (returnType == double.class) return 0.0;
            if (returnType == float.class) return 0.0f;
            return null;
        }
    }
}

