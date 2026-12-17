-- Upgrade a 1.x database to 1.8.0 (keeps your data): shop replies to reviews.
USE cakeshop;
ALTER TABLE comment
    ADD COLUMN reply_text     VARCHAR(500) NULL COMMENT 'answer from the shop (1.8.0)' AFTER status,
    ADD COLUMN reply_time     DATETIME     NULL AFTER reply_text,
    ADD COLUMN reply_admin_id INT          NULL AFTER reply_time;
