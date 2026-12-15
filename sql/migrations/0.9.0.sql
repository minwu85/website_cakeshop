-- Upgrade a 0.5.0-0.8.x database to 0.9.0 (keeps your data). A new database from schema.sql already has this.
USE cakeshop;
CREATE TABLE IF NOT EXISTS audit_log (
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
