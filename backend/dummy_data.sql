-- SmartPaintAI Professional Dummy Data

USE smartpaintai_db;

-- Clear existing data (Optional, but helps for a clean start)
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE inventory;
TRUNCATE TABLE customers;
TRUNCATE TABLE sales;
TRUNCATE TABLE employees;
TRUNCATE TABLE suppliers;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Professional Inventory (Paint Products)
INSERT INTO inventory (name, color, price, quantity) VALUES
('Luxury Emulsion', 'Royal Blue', 450.00, 25),
('Weather Shield', 'Cloud Grey', 850.00, 15),
('Gloss Finish Enamel', 'Pure White', 320.00, 40),
('Satin Sheen', 'Sunset Orange', 550.00, 10),
('Matte Interior', 'Sage Green', 480.00, 20),
('Primer Coat', 'Neutral Grey', 250.00, 50),
('Metallic Finish', 'Sparkling Gold', 1200.00, 5);

-- 2. Sample Customers
INSERT INTO customers (name, phone, points) VALUES
('John Doe', '9876543210', 150),
('Alice Smith', '9123456789', 50),
('Robert Brown', '8887776665', 300),
('Sarah Wilson', '7776665554', 0);

-- 3. Employees (Staff)
INSERT INTO employees (name, role, status) VALUES
('Michael Scott', 'Manager', 'Active'),
('Pam Beesly', 'Sales Representative', 'Active'),
('Jim Halpert', 'Sales Representative', 'Active'),
('Dwight Schrute', 'Inventory Head', 'Active'),
('Stanley Hudson', 'Accountant', 'Away');

-- 4. Suppliers (Paint Manufacturers & Logistics)
INSERT INTO suppliers (name, contact, category) VALUES
('Asian Paints Ltd', '022-123456', 'Manufacturer'),
('Berger Paints', '033-654321', 'Manufacturer'),
('Global Logistics', '9998887776', 'Shipping'),
('Color World Supplies', '5554443332', 'Accessories');

-- 5. Recent Sales (To populate Dashboard)
-- Sales from today
INSERT INTO sales (item_name, quantity, total_price, sale_date) VALUES
('Luxury Emulsion', 2, 900.00, NOW()),
('Primer Coat', 5, 1250.00, NOW()),
-- Sales from yesterday
INSERT INTO sales (item_name, quantity, total_price, sale_date) VALUES
('Weather Shield', 1, 850.00, DATE_SUB(NOW(), INTERVAL 1 DAY)),
('Gloss Finish Enamel', 3, 960.00, DATE_SUB(NOW(), INTERVAL 1 DAY)),
('Satin Sheen', 2, 1100.00, DATE_SUB(NOW(), INTERVAL 2 DAY));
