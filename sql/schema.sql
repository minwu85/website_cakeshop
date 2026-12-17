-- Cake Shop schema v0.1.1  (MySQL 8)
CREATE DATABASE IF NOT EXISTS cakeshop DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cakeshop;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS payment, comment, order_item, orders, cart_item, cart, address,
    cake, cake_type, blog, team_member, `user`, admin, audit_log;
SET FOREIGN_KEY_CHECKS = 1;

-- Who did what in the admin area (0.9.0). No foreign keys on purpose: history must survive deleted admins.
CREATE TABLE audit_log (
    log_id      BIGINT PRIMARY KEY AUTO_INCREMENT,
    admin_id    INT          NULL,
    admin_name  VARCHAR(50)  NULL,
    action      VARCHAR(60)  NOT NULL,
    target_id   VARCHAR(20)  NULL,
    detail      VARCHAR(255) NULL,
    outcome     VARCHAR(10)  NOT NULL COMMENT 'OK | FAILED | ERROR',
    ip          VARCHAR(45)  NULL,
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_audit_time (create_time),
    INDEX idx_audit_action (action)
) ENGINE=InnoDB;

CREATE TABLE admin (
    admin_id    INT PRIMARY KEY AUTO_INCREMENT,
    admin_name  VARCHAR(50)  NOT NULL UNIQUE,
    admin_pwd   VARCHAR(255) NOT NULL COMMENT 'BCrypt hash',
    real_name   VARCHAR(100),
    sex         VARCHAR(10),
    birthday    DATE,
    telephone   VARCHAR(20),
    email       VARCHAR(100),
    pic         VARCHAR(255),
    remark      VARCHAR(255),
    role        VARCHAR(20)  NOT NULL DEFAULT 'STAFF' COMMENT 'SUPER | MANAGER | STAFF',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1 active, 0 disabled',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE `user` (
    user_id     INT PRIMARY KEY AUTO_INCREMENT,
    user_name   VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL COMMENT 'BCrypt hash',
    sex         VARCHAR(10),
    birthday    DATE,
    telephone   VARCHAR(20),
    email       VARCHAR(100),
    address     VARCHAR(255),
    pic         VARCHAR(255),
    status      TINYINT      NOT NULL DEFAULT 1,
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE address (
    address_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id    INT          NOT NULL,
    receiver   VARCHAR(50)  NOT NULL,
    phone      VARCHAR(20)  NOT NULL,
    detail     VARCHAR(255) NOT NULL,
    is_default TINYINT      NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES `user`(user_id)
) ENGINE=InnoDB;

CREATE TABLE cake_type (
    type_id     INT PRIMARY KEY AUTO_INCREMENT,
    type_name   VARCHAR(100) NOT NULL,
    description TEXT,
    status      TINYINT      NOT NULL DEFAULT 1
) ENGINE=InnoDB;

CREATE TABLE cake (
    cake_id       INT PRIMARY KEY AUTO_INCREMENT,
    cake_code     VARCHAR(20)   NOT NULL UNIQUE COMMENT 'display code e.g. C001',
    cake_name     VARCHAR(100)  NOT NULL,
    type_id       INT,
    price         DECIMAL(10,2) NOT NULL,
    size          VARCHAR(50),
    ingredients   TEXT,
    allergens     TEXT,
    description   TEXT,
    make_hours    INT           NOT NULL DEFAULT 24 COMMENT 'time needed to make',
    storage_days  INT           NOT NULL DEFAULT 3  COMMENT 'how long it keeps',
    storage_tip   VARCHAR(255),
    image         VARCHAR(255),
    stock         INT           NOT NULL DEFAULT 0,
    status        TINYINT       NOT NULL DEFAULT 1 COMMENT '1 available, 0 unavailable',
    tag           VARCHAR(20)   NULL COMMENT 'BESTSELLER | NEW | SEASONAL (shown as a badge)',
    create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (type_id) REFERENCES cake_type(type_id)
) ENGINE=InnoDB;

CREATE TABLE cart (
    cart_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL UNIQUE,
    FOREIGN KEY (user_id) REFERENCES `user`(user_id)
) ENGINE=InnoDB;

CREATE TABLE cart_item (
    item_id  INT PRIMARY KEY AUTO_INCREMENT,
    cart_id  INT NOT NULL,
    cake_id  INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    UNIQUE KEY uk_cart_cake (cart_id, cake_id),
    FOREIGN KEY (cart_id) REFERENCES cart(cart_id),
    FOREIGN KEY (cake_id) REFERENCES cake(cake_id)
) ENGINE=InnoDB;

CREATE TABLE orders (
    order_id         INT PRIMARY KEY AUTO_INCREMENT,
    order_no         VARCHAR(32)   NOT NULL UNIQUE,
    user_id          INT           NOT NULL,
    total_price      DECIMAL(10,2) NOT NULL,
    discount         DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT 'coupon discount (1.9.0)',
    coupon_code      VARCHAR(20)   NULL,
    points_used      INT           NOT NULL DEFAULT 0 COMMENT '10 points =     total_price      DECIMAL(10,2) NOT NULL,
',
    order_status     VARCHAR(20)   NOT NULL DEFAULT 'PENDING'
        COMMENT 'PENDING|ACCEPTED|PREPARING|READY|COMPLETED|REJECTED|CANCELLED',
    delivery_method  VARCHAR(20)   NOT NULL COMMENT 'DELIVERY | PICKUP',
    delivery_address VARCHAR(255),
    pickup_time      DATETIME,
    remark           TEXT,
    create_time      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_orders_user (user_id),
    INDEX idx_orders_status (order_status),
    FOREIGN KEY (user_id) REFERENCES `user`(user_id)
) ENGINE=InnoDB;

CREATE TABLE order_item (
    item_id    INT PRIMARY KEY AUTO_INCREMENT,
    order_id   INT           NOT NULL,
    cake_id    INT           NOT NULL,
    cake_name  VARCHAR(100)  NOT NULL COMMENT 'snapshot',
    unit_price DECIMAL(10,2) NOT NULL COMMENT 'snapshot',
    quantity   INT           NOT NULL,
    subtotal   DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id),
    FOREIGN KEY (cake_id)  REFERENCES cake(cake_id)
) ENGINE=InnoDB;

CREATE TABLE payment (
    payment_id INT PRIMARY KEY AUTO_INCREMENT,
    order_id   INT           NOT NULL UNIQUE,
    method     VARCHAR(30)   NOT NULL,
    amount     DECIMAL(10,2) NOT NULL,
    pay_status VARCHAR(20)   NOT NULL DEFAULT 'UNPAID' COMMENT 'UNPAID|PAID|REFUNDED',
    pay_time   DATETIME,
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
) ENGINE=InnoDB;

CREATE TABLE comment (
    comment_id  INT PRIMARY KEY AUTO_INCREMENT,
    user_id     INT      NOT NULL,
    cake_id     INT      NOT NULL,
    order_id    INT,
    rating      TINYINT  NOT NULL DEFAULT 5,
    content     TEXT,
    status      TINYINT  NOT NULL DEFAULT 1,
    reply_text     VARCHAR(500) NULL COMMENT 'answer from the shop (1.8.0)',
    reply_time     DATETIME     NULL,
    reply_admin_id INT          NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_comment_cake (cake_id),
    UNIQUE KEY uk_comment_user_cake (user_id, cake_id), -- one review per customer per cake (0.5.0)
    FOREIGN KEY (user_id)  REFERENCES `user`(user_id),
    FOREIGN KEY (cake_id)  REFERENCES cake(cake_id),
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
) ENGINE=InnoDB;

CREATE TABLE blog (
    blog_id     INT PRIMARY KEY AUTO_INCREMENT,
    admin_id    INT,
    title       VARCHAR(200) NOT NULL,
    content     MEDIUMTEXT,
    cover       VARCHAR(255),
    category    VARCHAR(20)  NOT NULL DEFAULT 'KNOWLEDGE' COMMENT 'KNOWLEDGE | TEAM',
    status      TINYINT      NOT NULL DEFAULT 1,
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (admin_id) REFERENCES admin(admin_id)
) ENGINE=InnoDB;

CREATE TABLE team_member (
    member_id INT PRIMARY KEY AUTO_INCREMENT,
    name      VARCHAR(100) NOT NULL,
    role      VARCHAR(100),
    bio       TEXT,
    photo     VARCHAR(255),
    sort_no   INT NOT NULL DEFAULT 0
) ENGINE=InnoDB;

-- 1.4.0: custom cake requests (customer asks -> shop quotes -> customer accepts -> normal order)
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

-- 1.7.0: favourites (the heart on cake cards)
CREATE TABLE favourite (
    user_id     INT      NOT NULL,
    cake_id     INT      NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, cake_id),
    FOREIGN KEY (user_id) REFERENCES `user`(user_id),
    FOREIGN KEY (cake_id) REFERENCES cake(cake_id)
) ENGINE=InnoDB;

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
