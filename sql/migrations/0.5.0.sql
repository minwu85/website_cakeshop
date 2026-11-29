-- Upgrade a 0.1.1-0.4.0 database to 0.5.0 (keep your data).
-- A new database created from schema.sql already has this.
USE cakeshop;
ALTER TABLE comment ADD UNIQUE KEY uk_comment_user_cake (user_id, cake_id);
