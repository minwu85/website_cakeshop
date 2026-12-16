-- Upgrade a 1.x database to 1.5.0 (keeps your data).
-- Roles are now SUPER | MANAGER | STAFF. The old NORMAL admins become MANAGER (same access as before).
USE cakeshop;
UPDATE admin SET role = 'MANAGER' WHERE role = 'NORMAL';
ALTER TABLE admin MODIFY role VARCHAR(20) NOT NULL DEFAULT 'STAFF' COMMENT 'SUPER | MANAGER | STAFF';
