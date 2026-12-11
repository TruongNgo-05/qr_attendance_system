CREATE TABLE attendance_bonuses (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 attendance_id BIGINT NOT NULL,
 user_id BIGINT NOT NULL,
 amount DECIMAL(14,2) NOT NULL,
 payment_mode VARCHAR(20) NOT NULL,
 payroll_month DATE NULL,
 reason VARCHAR(500) NOT NULL,
 granted_by BIGINT NOT NULL,
 created_at DATETIME NOT NULL,
 request_key VARCHAR(64) NOT NULL UNIQUE,
 FOREIGN KEY(attendance_id) REFERENCES attendances(id),
 FOREIGN KEY(user_id) REFERENCES users(id),
 FOREIGN KEY(granted_by) REFERENCES users(id),
 INDEX idx_bonus_user_month(user_id,payroll_month),
 INDEX idx_bonus_cash_date(payment_mode,created_at)
);
