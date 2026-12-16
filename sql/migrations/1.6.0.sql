-- Upgrade a 1.x database to 1.6.0 (keeps your data).
USE cakeshop;

-- 1.6.0: customer <-> shop messages (a thread per question, unread flags for both sides)
CREATE TABLE message_thread (
    thread_id       INT PRIMARY KEY AUTO_INCREMENT,
    user_id         INT          NOT NULL,
    subject         VARCHAR(80)  NOT NULL,
    order_id        INT          NULL,
    status          VARCHAR(8)   NOT NULL DEFAULT 'OPEN' COMMENT 'OPEN | CLOSED',
    customer_unread TINYINT      NOT NULL DEFAULT 0,
    shop_unread     TINYINT      NOT NULL DEFAULT 1,
    message_count   INT          NOT NULL DEFAULT 0,
    last_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_thread_user (user_id),
    INDEX idx_thread_last (last_time),
    FOREIGN KEY (user_id) REFERENCES `user`(user_id),
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
) ENGINE=InnoDB;

CREATE TABLE message (
    message_id  INT PRIMARY KEY AUTO_INCREMENT,
    thread_id   INT          NOT NULL,
    sender      VARCHAR(8)   NOT NULL COMMENT 'CUSTOMER | SHOP',
    admin_id    INT          NULL,
    body        VARCHAR(1000) NOT NULL,
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_message_thread (thread_id),
    FOREIGN KEY (thread_id) REFERENCES message_thread(thread_id),
    FOREIGN KEY (admin_id) REFERENCES admin(admin_id)
) ENGINE=InnoDB;
