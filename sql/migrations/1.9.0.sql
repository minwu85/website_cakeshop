-- Upgrade a 1.x database to 1.9.0 (keeps your data): coupons and loyalty points.
USE cakeshop;
ALTER TABLE orders
    ADD COLUMN discount     DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT 'coupon discount (1.9.0)' AFTER total_price,
    ADD COLUMN coupon_code  VARCHAR(20)   NULL AFTER discount,
    ADD COLUMN points_used  INT           NOT NULL DEFAULT 0 COMMENT '10 points = $1' AFTER coupon_code;

-- 1.9.0: coupons and loyalty points
CREATE TABLE coupon (
    coupon_id    INT PRIMARY KEY AUTO_INCREMENT,
    code         VARCHAR(20)   NOT NULL UNIQUE COMMENT 'upper case, typed by the customer',
    kind         VARCHAR(8)    NOT NULL COMMENT 'PERCENT | AMOUNT',
    value        DECIMAL(10,2) NOT NULL COMMENT 'percent (1-90) or dollars',
    min_order    DECIMAL(10,2) NOT NULL DEFAULT 0,
    max_uses     INT           NULL COMMENT 'NULL = unlimited',
    used_count   INT           NOT NULL DEFAULT 0,
    starts_at    DATETIME      NULL,
    expires_at   DATETIME      NULL,
    active       TINYINT       NOT NULL DEFAULT 1,
    create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- one use per customer and coupon; the row goes away when the order is cancelled or rejected
CREATE TABLE coupon_use (
    coupon_id   INT           NOT NULL,
    user_id     INT           NOT NULL,
    order_id    INT           NOT NULL,
    discount    DECIMAL(10,2) NOT NULL,
    create_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (coupon_id, user_id),
    UNIQUE KEY uk_coupon_use_order (order_id),
    FOREIGN KEY (coupon_id) REFERENCES coupon(coupon_id),
    FOREIGN KEY (user_id)   REFERENCES `user`(user_id),
    FOREIGN KEY (order_id)  REFERENCES orders(order_id)
) ENGINE=InnoDB;

-- balance = SUM(delta); one EARN, one REDEEM and one REFUND row per order at most
CREATE TABLE points_ledger (
    entry_id    INT PRIMARY KEY AUTO_INCREMENT,
    user_id     INT         NOT NULL,
    order_id    INT         NULL,
    reason      VARCHAR(10) NOT NULL COMMENT 'EARN | REDEEM | REFUND',
    delta       INT         NOT NULL,
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_points_order_reason (order_id, reason),
    INDEX idx_points_user (user_id),
    FOREIGN KEY (user_id)  REFERENCES `user`(user_id),
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
) ENGINE=InnoDB;
