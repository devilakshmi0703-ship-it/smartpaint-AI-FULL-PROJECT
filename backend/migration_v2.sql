-- SmartPaint AI v2 Complete Schema Migration (safe for MySQL / MariaDB)
USE smartpaintai_db;

CREATE TABLE IF NOT EXISTS bills (
    id INT AUTO_INCREMENT PRIMARY KEY,
    invoice_no VARCHAR(64) NOT NULL UNIQUE,
    customer_id INT DEFAULT NULL,
    customer_name VARCHAR(255) DEFAULT 'Walk-in',
    subtotal DECIMAL(12, 2) DEFAULT 0,
    discount DECIMAL(12, 2) DEFAULT 0,
    gst_amount DECIMAL(12, 2) DEFAULT 0,
    grand_total DECIMAL(12, 2) DEFAULT 0,
    payment_method VARCHAR(50) DEFAULT 'Cash',
    bill_date DATETIME NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS bill_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    bill_id INT NOT NULL,
    item_id INT DEFAULT NULL,
    item_name VARCHAR(255) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    line_total DECIMAL(12, 2) NOT NULL,
    FOREIGN KEY (bill_id) REFERENCES bills(id) ON DELETE CASCADE,
    FOREIGN KEY (item_id) REFERENCES inventory(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    bill_id INT NOT NULL,
    method VARCHAR(50) NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    paid_at DATETIME NOT NULL,
    FOREIGN KEY (bill_id) REFERENCES bills(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS color_recommendations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    room_type VARCHAR(100),
    base_hex VARCHAR(16),
    palette_title VARCHAR(120),
    harmony_type VARCHAR(80),
    hex1 VARCHAR(16),
    hex2 VARCHAR(16),
    color_names VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS visualizer_history (
    id INT AUTO_INCREMENT PRIMARY KEY,
    color_hex VARCHAR(16),
    color_name VARCHAR(120),
    image_path VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ai_predictions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    summary TEXT,
    forecast_30d DECIMAL(12, 2),
    confidence DECIMAL(5, 2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS staff (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'Sales Staff',
    phone VARCHAR(30) DEFAULT '',
    email VARCHAR(255) DEFAULT '',
    status VARCHAR(50) DEFAULT 'Active',
    active TINYINT(1) DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Optional column upgrades (ignore duplicate column errors if already applied)
ALTER TABLE inventory ADD COLUMN IF NOT EXISTS brand VARCHAR(120) DEFAULT '';
ALTER TABLE inventory ADD COLUMN IF NOT EXISTS category VARCHAR(100) DEFAULT 'Interior';
ALTER TABLE inventory ADD COLUMN IF NOT EXISTS color_code VARCHAR(20) DEFAULT '#1A237E';
ALTER TABLE inventory ADD COLUMN IF NOT EXISTS paint_size VARCHAR(30) DEFAULT '1L';
ALTER TABLE inventory ADD COLUMN IF NOT EXISTS purchase_price DECIMAL(10,2) DEFAULT 0;
ALTER TABLE inventory ADD COLUMN IF NOT EXISTS min_stock INT DEFAULT 5;

ALTER TABLE customers ADD COLUMN IF NOT EXISTS email VARCHAR(255) DEFAULT '';
ALTER TABLE customers ADD COLUMN IF NOT EXISTS address TEXT;

ALTER TABLE suppliers ADD COLUMN IF NOT EXISTS email VARCHAR(255) DEFAULT '';
ALTER TABLE suppliers ADD COLUMN IF NOT EXISTS address TEXT;
ALTER TABLE suppliers ADD COLUMN IF NOT EXISTS company VARCHAR(255) DEFAULT '';

ALTER TABLE expenses ADD COLUMN IF NOT EXISTS payment_method VARCHAR(50) DEFAULT 'Cash';
ALTER TABLE expenses ADD COLUMN IF NOT EXISTS description TEXT;

ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS unit_cost DECIMAL(10,2) DEFAULT 0;
ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS stock_updated TINYINT(1) DEFAULT 0;
