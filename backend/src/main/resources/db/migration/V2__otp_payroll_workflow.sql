-- Upgrade the exact original V1 schema without deleting existing records.
ALTER TABLE users ADD COLUMN email VARCHAR(100) NULL, ADD COLUMN position VARCHAR(50) NULL;
UPDATE users SET email=CASE WHEN phone_number='0901234567' THEN 'admin@coffeeshop.vn' WHEN phone_number='0912345678' THEN 'an.nguyen@coffeeshop.vn' ELSE CONCAT('employee',id,'@coffeeshop.vn') END WHERE email IS NULL;
UPDATE users SET position='Phục vụ' WHERE position IS NULL;
ALTER TABLE users MODIFY email VARCHAR(100) NOT NULL, ADD UNIQUE KEY uq_users_email(email);
ALTER TABLE shift_templates ADD COLUMN description VARCHAR(255), ADD COLUMN salary_multiplier DECIMAL(8,2) NOT NULL DEFAULT 1;
ALTER TABLE shift_assignments DROP INDEX uq_user_shift_date;
ALTER TABLE shift_assignments ADD COLUMN hourly_rate DECIMAL(10,2), ADD COLUMN salary_multiplier DECIMAL(8,2), ADD COLUMN start_time TIME, ADD COLUMN end_time TIME;
UPDATE shift_assignments a JOIN users u ON u.id=a.user_id JOIN shift_templates t ON t.id=a.shift_template_id SET a.hourly_rate=u.hourly_rate,a.salary_multiplier=t.salary_multiplier,a.start_time=t.start_time,a.end_time=COALESCE(t.planned_end_time,'23:00:00');
ALTER TABLE attendances ADD COLUMN hourly_rate DECIMAL(10,2), ADD COLUMN salary_multiplier DECIMAL(8,2), ADD COLUMN notes VARCHAR(1000);
UPDATE attendances a JOIN users u ON u.id=a.user_id JOIN shift_templates t ON t.id=a.shift_template_id SET a.hourly_rate=u.hourly_rate,a.salary_multiplier=t.salary_multiplier,a.notes='Công cũ: đơn giá được backfill tại thời điểm nâng cấp; cần đối soát';
ALTER TABLE attendances MODIFY total_work_hours DECIMAL(12,4) NOT NULL DEFAULT 0;
ALTER TABLE shift_exchange_requests ADD COLUMN responded_at DATETIME;
ALTER TABLE shift_replacement_requests ADD COLUMN responded_at DATETIME;
CREATE TABLE leave_requests(id BIGINT PRIMARY KEY AUTO_INCREMENT,user_id BIGINT NOT NULL,assignment_id BIGINT NOT NULL,reason VARCHAR(1000) NOT NULL,status VARCHAR(20) NOT NULL DEFAULT 'PENDING',created_at DATETIME NOT NULL,reviewed_by BIGINT,FOREIGN KEY(user_id) REFERENCES users(id),FOREIGN KEY(assignment_id) REFERENCES shift_assignments(id));
CREATE TABLE payroll_adjustments(id BIGINT PRIMARY KEY AUTO_INCREMENT,user_id BIGINT NOT NULL,payroll_month DATE NOT NULL,allowance DECIMAL(14,2) NOT NULL DEFAULT 0,deduction DECIMAL(14,2) NOT NULL DEFAULT 0,notes VARCHAR(1000),UNIQUE(user_id,payroll_month),FOREIGN KEY(user_id) REFERENCES users(id));
CREATE TABLE shift_registrations(id BIGINT PRIMARY KEY AUTO_INCREMENT,user_id BIGINT NOT NULL,shift_template_id BIGINT NOT NULL,shift_date DATE NOT NULL,note VARCHAR(255),created_at DATETIME NOT NULL,UNIQUE(user_id,shift_date,shift_template_id),FOREIGN KEY(user_id) REFERENCES users(id),FOREIGN KEY(shift_template_id) REFERENCES shift_templates(id));
INSERT INTO shop_settings(setting_key,setting_value,data_type,description)VALUES('early_check_in_minutes','30','NUMBER','Cho phép vào ca sớm (phút)');
INSERT INTO users(phone_number,password,full_name,role,is_active,hourly_rate,email,position)SELECT '0909876543','OTP_ONLY','Quản lý quán','MANAGER',TRUE,45000,'manager@coffeeshop.vn','Quản lý' WHERE NOT EXISTS(SELECT 1 FROM users WHERE phone_number='0909876543');
