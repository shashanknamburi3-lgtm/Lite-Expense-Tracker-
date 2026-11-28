-- Import this yourself in phpMyAdmin with XAMPP MySQL running.
-- The app authoring process does not connect to your database.
CREATE DATABASE IF NOT EXISTS personal_expense_tracker CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE personal_expense_tracker;
CREATE TABLE IF NOT EXISTS users (id BIGINT NOT NULL AUTO_INCREMENT, full_name VARCHAR(100) NOT NULL, email VARCHAR(160) NOT NULL, password_hash VARCHAR(100) NULL, PRIMARY KEY(id), UNIQUE KEY uk_users_email(email)) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS categories (id BIGINT NOT NULL AUTO_INCREMENT, name VARCHAR(50) NOT NULL, PRIMARY KEY(id), UNIQUE KEY uk_categories_name(name)) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS expenses (id BIGINT NOT NULL AUTO_INCREMENT, user_id BIGINT NOT NULL, category_id BIGINT NOT NULL, amount DECIMAL(12,2) NOT NULL, expense_date DATE NOT NULL, note VARCHAR(240) NULL, payment_method VARCHAR(20) NOT NULL DEFAULT 'Other', PRIMARY KEY(id), KEY idx_expenses_user_date(user_id,expense_date), CONSTRAINT fk_expenses_user FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE, CONSTRAINT fk_expenses_category FOREIGN KEY(category_id) REFERENCES categories(id)) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS password_reset_tokens (id BIGINT NOT NULL AUTO_INCREMENT, user_id BIGINT NOT NULL, token_hash VARCHAR(64) NOT NULL, expires_at DATETIME(6) NOT NULL, created_at DATETIME(6) NOT NULL, PRIMARY KEY(id), UNIQUE KEY uk_password_reset_token_hash(token_hash), UNIQUE KEY uk_password_reset_user(user_id), CONSTRAINT fk_password_reset_user FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE) ENGINE=InnoDB;
INSERT IGNORE INTO categories(name) VALUES ('Food'),('Travel'),('Study'),('Bills'),('Shopping'),('Health'),('Other');
