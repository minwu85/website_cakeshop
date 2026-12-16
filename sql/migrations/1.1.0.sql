-- Upgrade a 0.x-1.0.x database to 1.1.0 (keeps your data).
-- 1) product tag column, 2) run sql/demo-cakes.sql to add the 8 types and 18 demo cakes with pictures.
USE cakeshop;
ALTER TABLE cake ADD COLUMN tag VARCHAR(20) NULL COMMENT 'BESTSELLER | NEW | SEASONAL' AFTER status;
