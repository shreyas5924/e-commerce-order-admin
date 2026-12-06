-- Purpose: Creates the order_admin_db database and its five InnoDB tables (category, product, customer, sales_order, order_item).
-- Works with: database/sample-data.sql (seeds initial rows) and backend Spring Data JPA entities in backend/src/main/java/com/example/orderadmin/entity/.

CREATE DATABASE IF NOT EXISTS order_admin_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE order_admin_db;

-- 1. Product categories
CREATE TABLE IF NOT EXISTS category (
    category_id BIGINT NOT NULL AUTO_INCREMENT,
    category_name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_category PRIMARY KEY (category_id),
    CONSTRAINT uq_category_name UNIQUE (category_name)
) ENGINE=InnoDB;

-- 2. Products belonging to a category
CREATE TABLE IF NOT EXISTS product (
    product_id BIGINT NOT NULL AUTO_INCREMENT,
    sku VARCHAR(30) NOT NULL,
    product_name VARCHAR(150) NOT NULL,
    category_id BIGINT NOT NULL,
    unit_price DECIMAL(12, 2) NOT NULL,
    stock_quantity INT NOT NULL,
    description VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_product PRIMARY KEY (product_id),
    CONSTRAINT uq_product_sku UNIQUE (sku),
    CONSTRAINT fk_product_category FOREIGN KEY (category_id)
        REFERENCES category (category_id)
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 3. Customers placing orders
CREATE TABLE IF NOT EXISTS customer (
    customer_id BIGINT NOT NULL AUTO_INCREMENT,
    customer_code VARCHAR(20) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL,
    phone VARCHAR(10) NOT NULL,
    billing_address VARCHAR(255) NOT NULL,
    shipping_address VARCHAR(255) NOT NULL,
    CONSTRAINT pk_customer PRIMARY KEY (customer_id),
    CONSTRAINT uq_customer_code UNIQUE (customer_code),
    CONSTRAINT uq_customer_email UNIQUE (email)
) ENGINE=InnoDB;

-- 4. Sales orders (status history timestamps stored on the order row)
CREATE TABLE IF NOT EXISTS sales_order (
    order_id BIGINT NOT NULL AUTO_INCREMENT,
    order_number VARCHAR(30) NOT NULL,
    customer_id BIGINT NOT NULL,
    order_date DATETIME NOT NULL,
    order_status VARCHAR(20) NOT NULL,
    subtotal DECIMAL(12, 2) NOT NULL,
    tax_amount DECIMAL(12, 2) NOT NULL,
    grand_total DECIMAL(12, 2) NOT NULL,
    confirmed_at DATETIME,
    fulfilled_at DATETIME,
    cancelled_at DATETIME,
    CONSTRAINT pk_sales_order PRIMARY KEY (order_id),
    CONSTRAINT uq_sales_order_number UNIQUE (order_number),
    CONSTRAINT fk_sales_order_customer FOREIGN KEY (customer_id)
        REFERENCES customer (customer_id)
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 5. Individual line items inside a sales order
CREATE TABLE IF NOT EXISTS order_item (
    order_item_id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(12, 2) NOT NULL,
    line_total DECIMAL(12, 2) NOT NULL,
    CONSTRAINT pk_order_item PRIMARY KEY (order_item_id),
    CONSTRAINT uq_order_item_order_product UNIQUE (order_id, product_id),
    CONSTRAINT fk_order_item_order FOREIGN KEY (order_id)
        REFERENCES sales_order (order_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_order_item_product FOREIGN KEY (product_id)
        REFERENCES product (product_id)
        ON DELETE RESTRICT
) ENGINE=InnoDB;
