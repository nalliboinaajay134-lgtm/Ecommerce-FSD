-- =========================================================
-- E-Commerce Database Schema (MySQL)
-- Run this script in MySQL Workbench or mysql command-line
-- =========================================================

CREATE DATABASE IF NOT EXISTS ecommerce_db;
USE ecommerce_db;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Products Table
CREATE TABLE IF NOT EXISTS products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    category VARCHAR(50) NOT NULL,
    image_url VARCHAR(500),
    stock INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Orders Table
CREATE TABLE IF NOT EXISTS orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'Pending',
    shipping_address TEXT NOT NULL,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 4. Order Items Table
CREATE TABLE IF NOT EXISTS order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- =========================================================
-- Initial Seed Data
-- =========================================================

-- Demo User (Password: password123)
INSERT INTO users (username, password, email, full_name)
VALUES ('john', 'password123', 'john@example.com', 'John Doe')
ON DUPLICATE KEY UPDATE username=username;

-- Products
INSERT INTO products (id, name, description, price, category, image_url, stock) VALUES
(100, 'Wireless Bluetooth Headphones', 'High-quality over-ear headphones with noise cancellation and 30-hour battery life.', 79.99, 'Electronics', 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&q=80', 50),
(101, 'Running Shoes', 'Lightweight breathable running shoes with cushioned sole for maximum comfort.', 59.99, 'Footwear', 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400&q=80', 100),
(102, 'Smartphone Stand', 'Adjustable aluminum phone stand compatible with all smartphones and tablets.', 19.99, 'Accessories', 'https://images.unsplash.com/photo-1586105251261-72a756497a11?w=400&q=80', 200),
(103, 'Cotton T-Shirt', 'Premium 100% cotton crew-neck t-shirt available in multiple colors.', 24.99, 'Clothing', 'https://images.unsplash.com/photo-1521572267360-ee0c2909d518?w=400&q=80', 150),
(104, 'Backpack', 'Water-resistant 25L backpack with laptop compartment and multiple pockets.', 49.99, 'Bags', 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=400&q=80', 75),
(105, 'Stainless Steel Water Bottle', 'Double-walled insulated bottle that keeps drinks cold 24h or hot 12h. 750ml.', 14.99, 'Kitchen', 'https://images.unsplash.com/photo-1602143407151-7111542de6e8?w=400&q=80', 300),
(106, 'Wireless Mouse', 'Ergonomic wireless mouse with adjustable DPI and silent click buttons.', 29.99, 'Electronics', 'https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?w=400&q=80', 120),
(107, 'Desk Lamp', 'LED desk lamp with 3 brightness levels, touch control and USB charging port.', 34.99, 'Home', 'https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=400&q=80', 80),
(108, 'Sunglasses', 'Polarized UV400 protection sunglasses with lightweight metal frame.', 39.99, 'Accessories', 'https://images.unsplash.com/photo-1511499767150-a48a237f0083?w=400&q=80', 90),
(109, 'Yoga Mat', 'Non-slip 6mm thick exercise mat with carrying strap. Eco-friendly TPE material.', 22.99, 'Fitness', 'https://images.unsplash.com/photo-1601925260368-ae2f83cf8b7f?w=400&q=80', 60),
(110, 'Mechanical Keyboard', 'RGB backlit mechanical keyboard with blue switches and detachable wrist rest.', 69.99, 'Electronics', 'https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=400&q=80', 45),
(111, 'Leather Wallet', 'Genuine leather bi-fold wallet with RFID blocking and 8 card slots.', 29.99, 'Accessories', 'https://images.unsplash.com/photo-1627123424574-724758594e93?w=400&q=80', 110)
ON DUPLICATE KEY UPDATE name=VALUES(name);

