-- Execute uma vez em bases existentes antes de implantar a versao com regras de taxa.
USE FinancialSystem;

ALTER TABLE `product`
    ADD COLUMN weight_grams INT NULL;

CREATE TABLE ecommerce_fee_rule (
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
