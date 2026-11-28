-- Run this ONCE in phpMyAdmin for a database created from the older project schema.
-- It preserves existing users and expenses. Existing demo profiles have no password hash;
-- those users can set a password using Forgot password after SMTP is configured.
USE personal_expense_tracker;
ALTER TABLE users ADD COLUMN password_hash VARCHAR(100) NULL;
ALTER TABLE expenses ADD COLUMN payment_method VARCHAR(20) NOT NULL DEFAULT 'Other';
CREATE TABLE IF NOT EXISTS password_reset_tokens (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  token_hash VARCHAR(64) NOT NULL,
  expires_at DATETIME(6) NOT NULL,
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_password_reset_token_hash (token_hash),
  UNIQUE KEY uk_password_reset_user (user_id),
  CONSTRAINT fk_password_reset_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;
