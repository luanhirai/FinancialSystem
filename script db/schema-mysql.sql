-- Schema inicial do FinancialSystem (MySQL 8.0+)
-- Execute em uma base vazia; este arquivo não apaga tabelas existentes.

CREATE DATABASE IF NOT EXISTS FinancialSystem
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE FinancialSystem;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    phone VARCHAR(255) NOT NULL,
    client_id VARCHAR(255) NULL,
    client_secret VARCHAR(1024) NULL,
    olist_access_token TEXT NULL,
    olist_refresh_token TEXT NULL,
    olist_token_expires_at BIGINT NULL,
    password VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ecommerce (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    rate FLOAT NOT NULL,
    fixed_rate FLOAT NOT NULL,
    user_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    KEY idx_ecommerce_user_id (user_id),
    CONSTRAINT fk_ecommerce_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ecommerce_fee_rule (
    id BIGINT NOT NULL AUTO_INCREMENT,
    ecommerce_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    min_price DECIMAL(12,2) NULL,
    max_price DECIMAL(12,2) NULL,
    min_weight_grams INT NULL,
    max_weight_grams INT NULL,
    rate DECIMAL(7,4) NOT NULL,
    fixed_rate DECIMAL(12,2) NOT NULL,
    priority INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_ecommerce_fee_rule_ecommerce_priority (ecommerce_id, priority),
    CONSTRAINT fk_ecommerce_fee_rule_ecommerce FOREIGN KEY (ecommerce_id) REFERENCES ecommerce (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `product` (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NULL,
    original_price FLOAT NULL,
    id_olist VARCHAR(255) NULL,
    cost FLOAT NULL,
    quantity INT NULL,
    weight_grams INT NULL,
    ecommerce_id BIGINT NULL,
    PRIMARY KEY (id),
    KEY idx_product_ecommerce_id (ecommerce_id),
    CONSTRAINT fk_product_ecommerce FOREIGN KEY (ecommerce_id) REFERENCES ecommerce (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `PolicySetting` (
    id BIGINT NOT NULL AUTO_INCREMENT,
    rate FLOAT NULL,
    user_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    KEY idx_policy_setting_user_id (user_id),
    CONSTRAINT fk_policy_setting_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS password_reset_tokens (
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(64) NULL,
    account_email VARCHAR(255) NULL,
    expires_at DATETIME(6) NULL,
    requested_at DATETIME(6) NULL,
    PRIMARY KEY (user_id),
    CONSTRAINT uk_password_reset_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_password_reset_token_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS olist_authorizations (
    user_id BIGINT NOT NULL,
    state_hash VARCHAR(64) NULL,
    expires_at DATETIME(6) NULL,
    PRIMARY KEY (user_id),
    CONSTRAINT uk_olist_authorization_state_hash UNIQUE (state_hash),
    CONSTRAINT fk_olist_authorization_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS revoked_tokens (
    token_hash VARCHAR(64) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    PRIMARY KEY (token_hash)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS olist_sales_orders (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    olist_order_id BIGINT NOT NULL,
    number BIGINT NOT NULL,
    account_document VARCHAR(20) NOT NULL,
    event_type VARCHAR(30) NOT NULL,
    webhook_version VARCHAR(20) NOT NULL,
    order_date DATE NOT NULL,
    ecommerce_order_id VARCHAR(255) NULL,
    status_code VARCHAR(255) NULL,
    status_description VARCHAR(255) NULL,
    contact_id BIGINT NULL,
    invoice_id BIGINT NULL,
    ecommerce_name VARCHAR(255) NULL,
    shipping_method_id VARCHAR(255) NULL,
    shipping_method_description VARCHAR(255) NULL,
    customer_name VARCHAR(255) NULL,
    customer_document VARCHAR(255) NULL,
    order_details LONGTEXT NULL,
    real_value DECIMAL(19,2) NULL,
    financial_details TEXT NULL,
    raw_payload TEXT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    last_webhook_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_olist_order_user UNIQUE (user_id, olist_order_id),
    KEY idx_olist_sales_orders_user_id (user_id),
    CONSTRAINT fk_olist_sales_order_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;
