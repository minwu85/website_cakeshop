-- Upgrade a 1.1-1.3 database to 1.4.0 (keeps your data). The hidden "CUSTOM" cake row is created by the app when first needed.
USE cakeshop;
CREATE TABLE custom_request (
    request_id    INT PRIMARY KEY AUTO_INCREMENT,
    request_no    VARCHAR(24)   NOT NULL UNIQUE,
    user_id       INT           NOT NULL,
    occasion      VARCHAR(20)   NOT NULL,
    servings      INT           NOT NULL,
    flavour       VARCHAR(20)   NOT NULL,
    cake_message  VARCHAR(60),
    needed_time   DATETIME      NOT NULL,
    budget        DECIMAL(10,2) NULL,
    notes         TEXT,
    status        VARCHAR(12)   NOT NULL DEFAULT 'REQUESTED'
        COMMENT 'REQUESTED|QUOTED|ACCEPTED|DECLINED|CANCELLED',
    quote_price   DECIMAL(10,2) NULL,
    shop_note     VARCHAR(500),
    order_id      INT           NULL,
    create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_custom_user (user_id),
    INDEX idx_custom_status (status),
    FOREIGN KEY (user_id) REFERENCES `user`(user_id),
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
) ENGINE=InnoDB;
