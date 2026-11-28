package com.ecommerce.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Central Database Connection Utility.
 * Configure your MySQL connection details here: URL, USER, and PASSWORD.
 */
public class DBUtil {

    // =========================================================================
    //  CHANGE YOUR SQL CONNECTION DETAILS HERE
    // =========================================================================
    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/ecommerce_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&connectTimeout=1000&socketTimeout=2000";

    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Munna@3307"; // <-- Put your MySQL password here
    // =========================================================================

    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";
    private static volatile boolean schemaInitialized = false;
    private static volatile long lastCheckTime = 0;
    private static volatile boolean lastConnectionStatus = false;
    private static final long CHECK_INTERVAL_MS = 5000;

    static {
        try {
            Class.forName(DRIVER_CLASS);
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found: " + e.getMessage());
        }
    }

    /**
     * Obtains a connection to the MySQL database.
     * Ensures required tables are initialized on first connection.
     * @return active java.sql.Connection
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        if (!schemaInitialized) {
            ensureSchemaInitialized();
        }
        return conn;
    }

    /**
     * Ensures all required database tables exist in MySQL Workbench / ecommerce_db.
     */
    public static void ensureSchemaInitialized() {
        if (schemaInitialized) return;
        synchronized (DBUtil.class) {
            if (schemaInitialized) return;
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                 Statement st = conn.createStatement()) {
                st.execute("CREATE TABLE IF NOT EXISTS users ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY,"
                        + "username VARCHAR(50) NOT NULL UNIQUE,"
                        + "password VARCHAR(255) NOT NULL,"
                        + "email VARCHAR(100) NOT NULL,"
                        + "full_name VARCHAR(100) NOT NULL,"
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                        + ")");

                st.execute("CREATE TABLE IF NOT EXISTS products ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY,"
                        + "name VARCHAR(150) NOT NULL,"
                        + "description TEXT,"
                        + "price DECIMAL(10,2) NOT NULL,"
                        + "category VARCHAR(50) NOT NULL,"
                        + "image_url VARCHAR(500),"
                        + "stock INT NOT NULL DEFAULT 0,"
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                        + ")");

                st.execute("CREATE TABLE IF NOT EXISTS orders ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY,"
                        + "user_id INT NOT NULL,"
                        + "total_amount DECIMAL(10,2) NOT NULL,"
                        + "status VARCHAR(50) NOT NULL DEFAULT 'Pending',"
                        + "shipping_address TEXT NOT NULL,"
                        + "order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                        + "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE"
                        + ")");

                st.execute("CREATE TABLE IF NOT EXISTS order_items ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY,"
                        + "order_id INT NOT NULL,"
                        + "product_id INT NOT NULL,"
                        + "quantity INT NOT NULL,"
                        + "unit_price DECIMAL(10,2) NOT NULL,"
                        + "FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,"
                        + "FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE"
                        + ")");

                schemaInitialized = true;
            } catch (Exception e) {
                System.err.println("Database auto-initialization note: " + e.getMessage());
            }
        }
    }

    /**
     * Checks if the MySQL database is reachable.
     * @return true if connection succeeds, false otherwise
     */
    public static boolean isConnected() {
        long now = System.currentTimeMillis();
        if (now - lastCheckTime < CHECK_INTERVAL_MS) {
            return lastConnectionStatus;
        }
        synchronized (DBUtil.class) {
            if (now - lastCheckTime < CHECK_INTERVAL_MS) {
                return lastConnectionStatus;
            }
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                lastConnectionStatus = (conn != null && !conn.isClosed());
            } catch (Exception e) {
                lastConnectionStatus = false;
            }
            lastCheckTime = System.currentTimeMillis();
            return lastConnectionStatus;
        }
    }

    public static String getDbUrl() {
        return DB_URL;
    }

    public static String getDbUser() {
        return DB_USER;
    }
}

