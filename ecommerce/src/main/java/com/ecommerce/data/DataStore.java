package com.ecommerce.data;

import com.ecommerce.model.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * DataStore layer.
 * Automatically uses MySQL via DBUtil if available.
 * Falls back safely to in-memory store if the database is not configured/offline.
 */
public class DataStore {

    // In-memory fallback stores
    private static final Map<Integer, Product> memoryProducts = new ConcurrentHashMap<>();
    private static final Map<Integer, User> memoryUsers = new ConcurrentHashMap<>();
    private static final Map<Integer, List<Order>> memoryOrders = new ConcurrentHashMap<>();
    private static final AtomicInteger productIdCounter = new AtomicInteger(100);
    private static final AtomicInteger userIdCounter = new AtomicInteger(1);
    private static final AtomicInteger orderIdCounter = new AtomicInteger(1000);

    static {
        seedMemoryData();
    }

    private static void seedMemoryData() {
        addProduct(new Product(productIdCounter.getAndIncrement(), "Wireless Bluetooth Headphones",
                "High-quality over-ear headphones with noise cancellation and 30-hour battery life.",
                79.99, "Electronics", "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&q=80", 50));
        addProduct(new Product(productIdCounter.getAndIncrement(), "Running Shoes",
                "Lightweight breathable running shoes with cushioned sole for maximum comfort.",
                59.99, "Footwear", "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400&q=80", 100));
        addProduct(new Product(productIdCounter.getAndIncrement(), "Smartphone Stand",
                "Adjustable aluminum phone stand compatible with all smartphones and tablets.",
                19.99, "Accessories", "https://images.unsplash.com/photo-1586105251261-72a756497a11?w=400&q=80", 200));
        addProduct(new Product(productIdCounter.getAndIncrement(), "Cotton T-Shirt",
                "Premium 100% cotton crew-neck t-shirt available in multiple colors.",
                24.99, "Clothing", "https://images.unsplash.com/photo-1521572267360-ee0c2909d518?w=400&q=80", 150));
        addProduct(new Product(productIdCounter.getAndIncrement(), "Backpack",
                "Water-resistant 25L backpack with laptop compartment and multiple pockets.",
                49.99, "Bags", "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=400&q=80", 75));
        addProduct(new Product(productIdCounter.getAndIncrement(), "Stainless Steel Water Bottle",
                "Double-walled insulated bottle that keeps drinks cold 24h or hot 12h. 750ml.",
                14.99, "Kitchen", "https://images.unsplash.com/photo-1602143407151-7111542de6e8?w=400&q=80", 300));
        addProduct(new Product(productIdCounter.getAndIncrement(), "Wireless Mouse",
                "Ergonomic wireless mouse with adjustable DPI and silent click buttons.",
                29.99, "Electronics", "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?w=400&q=80", 120));
        addProduct(new Product(productIdCounter.getAndIncrement(), "Desk Lamp",
                "LED desk lamp with 3 brightness levels, touch control and USB charging port.",
                34.99, "Home", "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=400&q=80", 80));
        addProduct(new Product(productIdCounter.getAndIncrement(), "Sunglasses",
                "Polarized UV400 protection sunglasses with lightweight metal frame.",
                39.99, "Accessories", "https://images.unsplash.com/photo-1511499767150-a48a237f0083?w=400&q=80", 90));
        addProduct(new Product(productIdCounter.getAndIncrement(), "Yoga Mat",
                "Non-slip 6mm thick exercise mat with carrying strap. Eco-friendly TPE material.",
                22.99, "Fitness", "https://images.unsplash.com/photo-1601925260368-ae2f83cf8b7f?w=400&q=80", 60));
        addProduct(new Product(productIdCounter.getAndIncrement(), "Mechanical Keyboard",
                "RGB backlit mechanical keyboard with blue switches and detachable wrist rest.",
                69.99, "Electronics", "https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=400&q=80", 45));
        addProduct(new Product(productIdCounter.getAndIncrement(), "Leather Wallet",
                "Genuine leather bi-fold wallet with RFID blocking and 8 card slots.",
                29.99, "Accessories", "https://images.unsplash.com/photo-1627123424574-724758594e93?w=400&q=80", 110));

        // Pre-populate demo user if not already present
        User demo = getUserByUsername("john");
        if (demo == null) {
            demo = registerUser("john", "password123", "john@example.com", "John Doe");
        }
        if (demo != null) {
            List<CartItem> sample = new ArrayList<>();
            sample.add(new CartItem(getProduct(100), 1));
            sample.add(new CartItem(getProduct(105), 2));
            placeOrder(demo.getId(), sample, "123 Elm Street, Springfield, IL 62701");
        }
    }

    public static void addProduct(Product p) {
        if (DBUtil.isConnected()) {
            String sql = "INSERT INTO products (id, name, description, price, category, image_url, stock) VALUES (?, ?, ?, ?, ?, ?, ?) "
                       + "ON DUPLICATE KEY UPDATE name=VALUES(name), description=VALUES(description), price=VALUES(price), stock=VALUES(stock)";
            try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, p.getId());
                ps.setString(2, p.getName());
                ps.setString(3, p.getDescription());
                ps.setDouble(4, p.getPrice());
                ps.setString(5, p.getCategory());
                ps.setString(6, p.getImageUrl());
                ps.setInt(7, p.getStock());
                ps.executeUpdate();
                return;
            } catch (SQLException e) {
                System.err.println("SQL addProduct fallback: " + e.getMessage());
            }
        }
        memoryProducts.put(p.getId(), p);
    }

    public static Product getProduct(int id) {
        if (DBUtil.isConnected()) {
            String sql = "SELECT * FROM products WHERE id = ?";
            try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return mapProduct(rs);
                }
            } catch (SQLException e) {
                System.err.println("SQL getProduct fallback: " + e.getMessage());
            }
        }
        return memoryProducts.get(id);
    }

    public static List<Product> getAllProducts() {
        if (DBUtil.isConnected()) {
            List<Product> list = new ArrayList<>();
            String sql = "SELECT * FROM products ORDER BY id";
            try (Connection c = DBUtil.getConnection(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
                while (rs.next()) list.add(mapProduct(rs));
                if (!list.isEmpty()) return list;
            } catch (SQLException e) {
                System.err.println("SQL getAllProducts fallback: " + e.getMessage());
            }
        }
        return new ArrayList<>(memoryProducts.values());
    }

    public static List<Product> searchProducts(String query) {
        if (DBUtil.isConnected()) {
            List<Product> list = new ArrayList<>();
            String sql = "SELECT * FROM products WHERE LOWER(name) LIKE ? OR LOWER(category) LIKE ? OR LOWER(description) LIKE ?";
            try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
                String q = "%" + query.toLowerCase() + "%";
                ps.setString(1, q);
                ps.setString(2, q);
                ps.setString(3, q);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) list.add(mapProduct(rs));
                    return list;
                }
            } catch (SQLException e) {
                System.err.println("SQL searchProducts fallback: " + e.getMessage());
            }
        }
        String q = query.toLowerCase();
        return memoryProducts.values().stream()
                .filter(p -> p.getName().toLowerCase().contains(q)
                        || p.getCategory().toLowerCase().contains(q)
                        || p.getDescription().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public static List<Product> getProductsByCategory(String category) {
        if (DBUtil.isConnected()) {
            List<Product> list = new ArrayList<>();
            String sql = "SELECT * FROM products WHERE LOWER(category) = ?";
            try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, category.toLowerCase());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) list.add(mapProduct(rs));
                    return list;
                }
            } catch (SQLException e) {
                System.err.println("SQL getProductsByCategory fallback: " + e.getMessage());
            }
        }
        return memoryProducts.values().stream()
                .filter(p -> p.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    public static List<String> getAllCategories() {
        if (DBUtil.isConnected()) {
            List<String> list = new ArrayList<>();
            String sql = "SELECT DISTINCT category FROM products ORDER BY category";
            try (Connection c = DBUtil.getConnection(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
                while (rs.next()) list.add(rs.getString("category"));
                if (!list.isEmpty()) return list;
            } catch (SQLException e) {
                System.err.println("SQL getAllCategories fallback: " + e.getMessage());
            }
        }
        return memoryProducts.values().stream()
                .map(Product::getCategory)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public static User getUserByUsername(String username) {
        if (username == null || username.trim().isEmpty()) return null;
        if (DBUtil.isConnected()) {
            String sql = "SELECT * FROM users WHERE username = ?";
            try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new User(rs.getInt("id"), rs.getString("username"),
                                rs.getString("password"), rs.getString("email"), rs.getString("full_name"));
                    }
                }
            } catch (SQLException e) {
                System.err.println("SQL getUserByUsername fallback: " + e.getMessage());
            }
        }
        return memoryUsers.values().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst()
                .orElse(null);
    }

    public static User registerUser(String username, String password, String email, String fullName) {
        if (DBUtil.isConnected()) {
            String insertSql = "INSERT INTO users (username, password, email, full_name) VALUES (?, ?, ?, ?)";
            try (Connection c = DBUtil.getConnection();
                 PreparedStatement ps = c.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, username);
                ps.setString(2, password);
                ps.setString(3, email);
                ps.setString(4, fullName);

                if (ps.executeUpdate() == 1) {
                    try (ResultSet gk = ps.getGeneratedKeys()) {
                        if (gk.next()) {
                            User user = new User(gk.getInt(1), username, password, email, fullName);
                            memoryUsers.put(user.getId(), user);
                            return user;
                        }
                    }
                }
            } catch (SQLException e) {
                System.err.println("SQL registerUser fallback: " + e.getMessage());
            }
        }
        // In-memory registration fallback
        User user = new User(userIdCounter.getAndIncrement(), username, password, email, fullName);
        memoryUsers.put(user.getId(), user);
        return user;
    }

    public static User authenticateUser(String username, String password) {
        if (DBUtil.isConnected()) {
            String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
            try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, password);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new User(rs.getInt("id"), rs.getString("username"),
                                rs.getString("password"), rs.getString("email"), rs.getString("full_name"));
                    }
                }
            } catch (SQLException e) {
                System.err.println("SQL authenticateUser fallback: " + e.getMessage());
            }
        }
        return memoryUsers.values().stream()
                .filter(u -> u.getUsername().equals(username) && u.getPassword().equals(password))
                .findFirst()
                .orElse(null);
    }

    public static Order placeOrder(int userId, List<CartItem> items, String address) {
        double total = items.stream().mapToDouble(CartItem::getSubtotal).sum();
        if (DBUtil.isConnected()) {
            String orderSql = "INSERT INTO orders (user_id, total_amount, status, shipping_address) VALUES (?, ?, 'Pending', ?)";
            String itemSql = "INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
            try (Connection c = DBUtil.getConnection()) {
                c.setAutoCommit(false);
                int orderId;
                try (PreparedStatement psOrder = c.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                    psOrder.setInt(1, userId);
                    psOrder.setDouble(2, total);
                    psOrder.setString(3, address);
                    psOrder.executeUpdate();
                    try (ResultSet gk = psOrder.getGeneratedKeys()) {
                        if (gk.next()) {
                            orderId = gk.getInt(1);
                        } else {
                            throw new SQLException("Failed to get order ID");
                        }
                    }
                }

                try (PreparedStatement psItem = c.prepareStatement(itemSql)) {
                    for (CartItem item : items) {
                        psItem.setInt(1, orderId);
                        psItem.setInt(2, item.getProduct().getId());
                        psItem.setInt(3, item.getQuantity());
                        psItem.setDouble(4, item.getProduct().getPrice());
                        psItem.addBatch();
                    }
                    psItem.executeBatch();
                }

                c.commit();
                Order order = new Order(orderId, userId, new ArrayList<>(items), total, address);
                return order;
            } catch (SQLException e) {
                System.err.println("SQL placeOrder fallback: " + e.getMessage());
            }
        }
        Order order = new Order(orderIdCounter.getAndIncrement(), userId, new ArrayList<>(items), total, address);
        memoryOrders.computeIfAbsent(userId, k -> new ArrayList<>()).add(order);
        return order;
    }

    public static List<Order> getUserOrders(int userId) {
        if (DBUtil.isConnected()) {
            List<Order> list = new ArrayList<>();
            String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY id DESC";
            try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int orderId = rs.getInt("id");
                        double total = rs.getDouble("total_amount");
                        String status = rs.getString("status");
                        String addr = rs.getString("shipping_address");
                        Timestamp ts = rs.getTimestamp("order_date");
                        LocalDateTime ldt = (ts != null) ? ts.toLocalDateTime() : LocalDateTime.now();

                        List<CartItem> items = getOrderItems(c, orderId);
                        Order o = new Order(orderId, userId, items, total, addr);
                        o.setStatus(status);
                        o.setOrderDate(ldt);
                        list.add(o);
                    }
                    if (!list.isEmpty()) return list;
                }
            } catch (SQLException e) {
                System.err.println("SQL getUserOrders fallback: " + e.getMessage());
            }
        }
        return memoryOrders.getOrDefault(userId, new ArrayList<>());
    }

    private static List<CartItem> getOrderItems(Connection c, int orderId) throws SQLException {
        List<CartItem> items = new ArrayList<>();
        String sql = "SELECT oi.quantity, oi.unit_price, p.* FROM order_items oi JOIN products p ON oi.product_id = p.id WHERE oi.order_id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int qty = rs.getInt("quantity");
                    Product p = mapProduct(rs);
                    items.add(new CartItem(p, qty));
                }
            }
        }
        return items;
    }

    private static Product mapProduct(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getDouble("price"),
                rs.getString("category"),
                rs.getString("image_url"),
                rs.getInt("stock")
        );
    }
}
