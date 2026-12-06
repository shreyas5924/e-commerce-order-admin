-- Purpose: Inserts dummy starter rows into order_admin_db for categories, products, customers, sales orders, and order items.
-- Works with: database/schema.sql (run schema.sql first) and is used during API and UI testing in Tasks 4 through 17.
-- Note: Does not create a 'Stationery' category (Task 4 tests creating that). Uses dummy customer data only.

USE order_admin_db;

-- 1. Categories (3 starter categories)
INSERT INTO category (category_name, description, active) VALUES
    ('Electronics', 'Computers, peripherals, and electronic accessories', TRUE),
    ('Home Appliances', 'Small appliances and desk lighting for home and office', TRUE),
    ('Accessories', 'Cases, sleeves, and everyday carry gear', TRUE);

-- 2. Products (5 starter products; ELEC-001 and ELEC-002 are first for IDs 1 and 2)
INSERT INTO product (sku, product_name, category_id, unit_price, stock_quantity, description, active) VALUES
    ('ELEC-001', 'Wireless Mouse', 1, 500.00, 50, '2.4 GHz ergonomic wireless mouse', TRUE),
    ('ELEC-002', 'USB-C Multiport Hub', 1, 250.00, 100, '4-port USB-C adapter with HDMI', TRUE),
    ('ELEC-003', 'Mechanical Keyboard', 1, 1800.00, 25, 'Compact tactile mechanical keyboard', TRUE),
    ('HOME-001', 'LED Desk Lamp', 2, 750.00, 30, 'Adjustable brightness LED study lamp', TRUE),
    ('ACC-001', 'Laptop Sleeve 14-inch', 3, 600.00, 40, 'Water-resistant padded laptop sleeve', TRUE);

-- 3. Customers (3 dummy customers; CUST-003 has no orders for delete testing)
INSERT INTO customer (customer_code, full_name, email, phone, billing_address, shipping_address) VALUES
    ('CUST-001', 'Aarav Sharma', 'aarav.sharma@example.com', '9800000001', '12 MG Road, Bengaluru', '12 MG Road, Bengaluru'),
    ('CUST-002', 'Priya Menon', 'priya.menon@example.com', '9800000002', '45 Park Street, Kolkata', '45 Park Street, Kolkata'),
    ('CUST-003', 'Rohan Verma', 'rohan.verma@example.com', '9800000003', '78 Link Road, Pune', '78 Link Road, Pune');

-- 4. Sample sales orders (totals use 18% tax; ELEC-001 and ELEC-002 stock remain 50 and 100)
INSERT INTO sales_order (order_number, customer_id, order_date, order_status, subtotal, tax_amount, grand_total, confirmed_at, fulfilled_at, cancelled_at) VALUES
    ('ORD-20261201100000001', 1, '2026-12-01 10:00:00', 'FULFILLED', 1800.00, 324.00, 2124.00, '2026-12-01 10:15:00', '2026-12-02 15:00:00', NULL),
    ('ORD-20261203143000001', 2, '2026-12-03 14:30:00', 'CONFIRMED', 1500.00, 270.00, 1770.00, '2026-12-03 14:45:00', NULL, NULL);

-- 5. Sample order items
INSERT INTO order_item (order_id, product_id, quantity, unit_price, line_total) VALUES
    (1, 3, 1, 1800.00, 1800.00),
    (2, 4, 2, 750.00, 1500.00);
