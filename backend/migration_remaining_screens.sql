-- Run this file ONLY if you already imported the old schema.sql into smartpaintai_db.
-- If setting up a fresh database, just import schema.sql instead.
USE smartpaintai_db;

-- Add profile columns to existing users table (skip any that already exist)
ALTER TABLE users
    ADD COLUMN shop_name VARCHAR(255) DEFAULT '',
    ADD COLUMN contact_no VARCHAR(30) DEFAULT '',
    ADD COLUMN gst_no VARCHAR(50) DEFAULT '',
    ADD COLUMN location VARCHAR(255) DEFAULT '';

-- Expenses Table
CREATE TABLE IF NOT EXISTS expenses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    category VARCHAR(100) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    date DATE NOT NULL
);

-- Purchase Orders Table
CREATE TABLE IF NOT EXISTS purchase_orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    supplier_name VARCHAR(255) NOT NULL,
    item_name VARCHAR(255) NOT NULL,
    quantity INT NOT NULL,
    total_cost DECIMAL(10, 2) NOT NULL,
    order_date DATE NOT NULL,
    status VARCHAR(50) DEFAULT 'Pending'
);

-- Help & Support Feedback Table
CREATE TABLE IF NOT EXISTS feedback (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT DEFAULT NULL,
    message TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
