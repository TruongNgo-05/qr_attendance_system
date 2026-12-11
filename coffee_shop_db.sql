-- CHI DUNG TREN DATABASE MOI/TRONG; khong import len DB dang su dung.
-- ==============================================================================
-- DATABASE CREATION & INITIAL SEED SCRIPT (MYSQL RIÊNG - KHÔNG DÙNG DOCKER)
-- Tên Cơ Sở Dữ Liệu: coffee_shift_db
-- Hệ quản trị CSDL: MySQL 8.0+ / MariaDB 10.5+ / XAMPP / Laragon / WampServer
-- Bảng mã: utf8mb4 | Đối chiếu: utf8mb4_unicode_ci
-- ==============================================================================
--
-- HƯỚNG DẪN CHẠY SCRIPT NÀY TRÊN MÁY TÍNH CỦA BẠN (CHỌN 1 TRONG CÁC CÁCH):
--
-- [CÁCH 1: Dùng dòng lệnh MySQL CLI Command Prompt / Terminal]
--   mysql -u root -p < coffee_shop_db.sql
--   (Nhập mật khẩu MySQL của bạn khi được hỏi)
--
-- [CÁCH 2: Dùng MySQL Workbench]
--   1. Mở MySQL Workbench -> Kết nối tới Local Instance (root).
--   2. Vào File -> Open SQL Script... -> Chọn file "coffee_shop_db.sql".
--   3. Bấm biểu tượng tia sét (Execute) để chạy toàn bộ file.
--
-- [CÁCH 3: Dùng phpMyAdmin (XAMPP / Laragon / WampServer)]
--   1. Truy cập http://localhost/phpmyadmin/ trên trình duyệt.
--   2. Chọn tab "Import" (Nhập) -> Chọn file "coffee_shop_db.sql" -> Bấm "Go" (Thực hiện).
--
-- [CÁCH 4: Dùng DBeaver / Navicat / DataGrip]
--   1. Kết nối tới MySQL Server localhost:3306.
--   2. Mở file "coffee_shop_db.sql" trong SQL Editor và nhấn "Execute Script" (Ctrl+Alt+X).
--
-- ==============================================================================

-- 1. TẠO CƠ SỞ DỮ LIỆU NẾU CHƯA CÓ
CREATE DATABASE IF NOT EXISTS `coffee_shift_db`
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE `coffee_shift_db`;

-- Tắt kiểm tra khóa ngoại tạm thời để khởi tạo/reset trơn tru nếu cần
SET FOREIGN_KEY_CHECKS = 0;

-- 2. BẢNG USERS (Tài khoản Nhân viên & Quản trị viên)
CREATE TABLE IF NOT EXISTS `users` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `phone_number` VARCHAR(15) NOT NULL UNIQUE,
    `email` VARCHAR(100) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL, -- BCrypt hash (Mật khẩu mặc định: 123456)
    `full_name` VARCHAR(100) NOT NULL,
    `role` VARCHAR(20) NOT NULL DEFAULT 'EMPLOYEE', -- 'ADMIN', 'EMPLOYEE'
    `is_active` BOOLEAN NOT NULL DEFAULT TRUE,
    `avatar_url` VARCHAR(255) NULL,
    `hourly_rate` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_users_phone` (`phone_number`),
    INDEX `idx_users_email` (`email`),
    INDEX `idx_users_role_active` (`role`, `is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. BẢNG OTP VERIFICATIONS (Xác thực mã OTP gửi qua Email hoặc SMS)
CREATE TABLE IF NOT EXISTS `otp_verifications` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `identifier` VARCHAR(100) NOT NULL, -- SĐT hoặc Email
    `email` VARCHAR(100) NULL,
    `otp_code` VARCHAR(10) NOT NULL,
    `expires_at` TIMESTAMP NOT NULL,
    `is_used` BOOLEAN NOT NULL DEFAULT FALSE,
    `attempts` INT NOT NULL DEFAULT 0,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_otp_identifier_expires` (`identifier`, `expires_at`, `is_used`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. BẢNG REFRESH TOKENS (Quản lý phiên đăng nhập JWT)
CREATE TABLE IF NOT EXISTS `refresh_tokens` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `token_hash` VARCHAR(255) NOT NULL UNIQUE,
    `expires_at` TIMESTAMP NOT NULL,
    `revoked` BOOLEAN NOT NULL DEFAULT FALSE,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_refresh_tokens_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
    INDEX `idx_refresh_token_lookup` (`token_hash`, `revoked`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. BẢNG SHIFT TEMPLATES (Loại ca làm việc mẫu của quán)
CREATE TABLE IF NOT EXISTS `shift_templates` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(50) NOT NULL, -- 'Ca Sáng', 'Ca Chiều', 'Ca Tối'
    `code` VARCHAR(20) NOT NULL UNIQUE, -- 'MORNING', 'AFTERNOON', 'NIGHT'
    `start_time` TIME NOT NULL, -- 08:00:00, 12:00:00, 18:00:00
    `planned_end_time` TIME NULL, -- 12:00:00, 18:00:00, NULL nếu ca linh hoạt
    `is_flexible_end` BOOLEAN NOT NULL DEFAULT FALSE,
    `default_employees_required` INT NOT NULL DEFAULT 1,
    `color_code` VARCHAR(10) NOT NULL DEFAULT '#3B82F6',
    `is_active` BOOLEAN NOT NULL DEFAULT TRUE,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. BẢNG SHIFT ASSIGNMENTS (Lịch phân ca làm việc)
CREATE TABLE IF NOT EXISTS `shift_assignments` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `shift_date` DATE NOT NULL,
    `shift_template_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED', -- 'SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'
    `note` VARCHAR(255) NULL,
    `assigned_by` BIGINT NOT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT `fk_assignments_template` FOREIGN KEY (`shift_template_id`) REFERENCES `shift_templates` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_assignments_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_assignments_assigned_by` FOREIGN KEY (`assigned_by`) REFERENCES `users` (`id`) ON DELETE RESTRICT,
    UNIQUE KEY `uq_user_shift_date` (`user_id`, `shift_date`, `shift_template_id`),
    INDEX `idx_assignments_date` (`shift_date`),
    INDEX `idx_assignments_user_date` (`user_id`, `shift_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. BẢNG ATTENDANCES (Dữ liệu chấm công thực tế theo ca)
CREATE TABLE IF NOT EXISTS `attendances` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `shift_assignment_id` BIGINT NULL,
    `shift_template_id` BIGINT NOT NULL,
    `work_date` DATE NOT NULL,
    `check_in_time` DATETIME NOT NULL,
    `check_out_time` DATETIME NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'CHECKED_IN', -- 'CHECKED_IN', 'COMPLETED', 'CANCELLED'
    `late_minutes` INT NOT NULL DEFAULT 0,
    `early_minutes` INT NOT NULL DEFAULT 0,
    `total_work_hours` DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
    `overtime_hours` DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
    `is_adjusted` BOOLEAN NOT NULL DEFAULT FALSE,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT `fk_attendance_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_attendance_assignment` FOREIGN KEY (`shift_assignment_id`) REFERENCES `shift_assignments` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_attendance_template` FOREIGN KEY (`shift_template_id`) REFERENCES `shift_templates` (`id`) ON DELETE RESTRICT,
    INDEX `idx_attendance_user_date` (`user_id`, `work_date`),
    INDEX `idx_attendance_status` (`status`),
    INDEX `idx_attendance_work_date` (`work_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. BẢNG ATTENDANCE ADJUSTMENTS (Nhật ký điều chỉnh giờ chấm công)
CREATE TABLE IF NOT EXISTS `attendance_adjustments` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `attendance_id` BIGINT NOT NULL,
    `adjusted_by` BIGINT NOT NULL,
    `original_check_in` DATETIME NOT NULL,
    `original_check_out` DATETIME NULL,
    `new_check_in` DATETIME NOT NULL,
    `new_check_out` DATETIME NOT NULL,
    `original_total_hours` DECIMAL(5, 2) NOT NULL,
    `new_total_hours` DECIMAL(5, 2) NOT NULL,
    `reason` TEXT NOT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_adjustments_attendance` FOREIGN KEY (`attendance_id`) REFERENCES `attendances` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_adjustments_by_user` FOREIGN KEY (`adjusted_by`) REFERENCES `users` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. BẢNG SHIFT EXCHANGE REQUESTS (Yêu cầu nhân viên đổi ca với nhau)
CREATE TABLE IF NOT EXISTS `shift_exchange_requests` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `requester_id` BIGINT NOT NULL,
    `requester_assignment_id` BIGINT NOT NULL,
    `target_employee_id` BIGINT NOT NULL,
    `target_assignment_id` BIGINT NOT NULL,
    `status` VARCHAR(30) NOT NULL DEFAULT 'PENDING_PARTNER', -- 'PENDING_PARTNER', 'REJECTED_PARTNER', 'PENDING_ADMIN', 'APPROVED', 'REJECTED_ADMIN', 'CANCELLED'
    `requester_reason` VARCHAR(255) NULL,
    `partner_response_reason` VARCHAR(255) NULL,
    `admin_reviewed_by` BIGINT NULL,
    `admin_note` VARCHAR(255) NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT `fk_exchange_requester` FOREIGN KEY (`requester_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_exchange_requester_assign` FOREIGN KEY (`requester_assignment_id`) REFERENCES `shift_assignments` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_exchange_target` FOREIGN KEY (`target_employee_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_exchange_target_assign` FOREIGN KEY (`target_assignment_id`) REFERENCES `shift_assignments` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_exchange_admin` FOREIGN KEY (`admin_reviewed_by`) REFERENCES `users` (`id`) ON DELETE SET NULL,
    INDEX `idx_exchange_requester` (`requester_id`),
    INDEX `idx_exchange_target` (`target_employee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. BẢNG SHIFT REPLACEMENT REQUESTS (Yêu cầu làm thay theo khoảng thời gian)
CREATE TABLE IF NOT EXISTS `shift_replacement_requests` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `requester_id` BIGINT NOT NULL,
    `assignment_id` BIGINT NOT NULL,
    `replacement_user_id` BIGINT NOT NULL,
    `replacement_date` DATE NOT NULL,
    `start_time` TIME NOT NULL,
    `end_time` TIME NOT NULL,
    `reason` VARCHAR(255) NULL,
    `status` VARCHAR(30) NOT NULL DEFAULT 'PENDING_PARTNER', -- 'PENDING_PARTNER', 'REJECTED_PARTNER', 'PENDING_ADMIN', 'APPROVED', 'REJECTED_ADMIN', 'CANCELLED'
    `partner_response_reason` VARCHAR(255) NULL,
    `admin_reviewed_by` BIGINT NULL,
    `admin_note` VARCHAR(255) NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT `fk_replacement_requester` FOREIGN KEY (`requester_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_replacement_assign` FOREIGN KEY (`assignment_id`) REFERENCES `shift_assignments` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_replacement_target` FOREIGN KEY (`replacement_user_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_replacement_admin` FOREIGN KEY (`admin_reviewed_by`) REFERENCES `users` (`id`) ON DELETE SET NULL,
    INDEX `idx_replacement_requester` (`requester_id`),
    INDEX `idx_replacement_target` (`replacement_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 11. BẢNG SHOP SETTINGS (Cấu hình quán nước)
CREATE TABLE IF NOT EXISTS `shop_settings` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `setting_key` VARCHAR(50) NOT NULL UNIQUE,
    `setting_value` TEXT NOT NULL,
    `data_type` VARCHAR(20) NOT NULL DEFAULT 'STRING', -- 'STRING', 'NUMBER', 'BOOLEAN', 'JSON'
    `description` VARCHAR(255) NULL,
    `updated_by` BIGINT NULL,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT `fk_settings_updated_by` FOREIGN KEY (`updated_by`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 12. BẢNG NOTIFICATIONS (Thông báo hệ thống)
CREATE TABLE IF NOT EXISTS `notifications` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `title` VARCHAR(150) NOT NULL,
    `content` TEXT NOT NULL,
    `type` VARCHAR(30) NOT NULL, -- 'SCHEDULE_UPDATE', 'EXCHANGE_REQUEST', 'REPLACEMENT_REQUEST', 'ATTENDANCE_ALERT', 'SYSTEM'
    `reference_id` BIGINT NULL,
    `is_read` BOOLEAN NOT NULL DEFAULT FALSE,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_notifications_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
    INDEX `idx_notifications_user_read` (`user_id`, `is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 13. BẢNG AUDIT LOGS (Nhật ký truy vết)
CREATE TABLE IF NOT EXISTS `audit_logs` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NULL,
    `action` VARCHAR(50) NOT NULL,
    `entity_name` VARCHAR(50) NOT NULL,
    `entity_id` BIGINT NULL,
    `old_data` JSON NULL,
    `new_data` JSON NULL,
    `ip_address` VARCHAR(45) NULL,
    `user_agent` VARCHAR(255) NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_audit_logs_action` (`action`),
    INDEX `idx_audit_logs_user` (`user_id`),
    INDEX `idx_audit_logs_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Bật lại kiểm tra khóa ngoại
SET FOREIGN_KEY_CHECKS = 1;

-- ==============================================================================
-- DỮ LIỆU MẪU KHỞI TẠO (SEED DATA)
-- ==============================================================================

-- 1. TÀI KHOẢN NGƯỜI DÙNG (Mật khẩu mặc định cho tất cả tài khoản: 123456)
-- Hash BCrypt chuẩn: $2b$10$y.zkJoMZSRiDk0tCHL/sz.g5NbitcILKYUUdOHx/kOV1v87GrlkkO
INSERT INTO `users` (`id`, `phone_number`, `email`, `password`, `full_name`, `role`, `is_active`, `hourly_rate`)
VALUES 
(1, '0901234567', 'admin@coffeeshop.vn', '$2b$10$y.zkJoMZSRiDk0tCHL/sz.g5NbitcILKYUUdOHx/kOV1v87GrlkkO', 'Chủ Quán (Admin)', 'ADMIN', TRUE, 0.00),
(2, '0912345678', 'an.nguyen@coffeeshop.vn', '$2b$10$y.zkJoMZSRiDk0tCHL/sz.g5NbitcILKYUUdOHx/kOV1v87GrlkkO', 'Nguyễn Văn An', 'EMPLOYEE', TRUE, 25000.00),
(3, '0923456789', 'binh.tran@coffeeshop.vn', '$2b$10$y.zkJoMZSRiDk0tCHL/sz.g5NbitcILKYUUdOHx/kOV1v87GrlkkO', 'Trần Thị Bình', 'EMPLOYEE', TRUE, 25000.00),
(4, '0934567890', 'cuong.le@coffeeshop.vn', '$2b$10$y.zkJoMZSRiDk0tCHL/sz.g5NbitcILKYUUdOHx/kOV1v87GrlkkO', 'Lê Hoàng Cường', 'EMPLOYEE', TRUE, 25000.00),
(5, '0945678901', 'dung.pham@coffeeshop.vn', '$2b$10$y.zkJoMZSRiDk0tCHL/sz.g5NbitcILKYUUdOHx/kOV1v87GrlkkO', 'Phạm Thùy Dung', 'EMPLOYEE', TRUE, 25000.00)
ON DUPLICATE KEY UPDATE `full_name` = VALUES(`full_name`), `email` = VALUES(`email`), `password` = VALUES(`password`);

-- 2. LOẠI CA LÀM TIÊU CHUẨN CỦA QUÁN
INSERT INTO `shift_templates` (`id`, `name`, `code`, `start_time`, `planned_end_time`, `is_flexible_end`, `default_employees_required`, `color_code`, `is_active`)
VALUES 
(1, 'Ca Sáng', 'MORNING', '08:00:00', '12:00:00', FALSE, 1, '#10B981', TRUE),
(2, 'Ca Chiều', 'AFTERNOON', '12:00:00', '18:00:00', FALSE, 1, '#F59E0B', TRUE),
(3, 'Ca Tối', 'NIGHT', '18:00:00', NULL, TRUE, 2, '#6366F1', TRUE)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 3. CẤU HÌNH THÔNG SỐ QUÁN NƯỚC (SHOP SETTINGS)
INSERT INTO `shop_settings` (`setting_key`, `setting_value`, `data_type`, `description`)
VALUES 
('shop_name', 'Tiệm Trà & Cafe Phố', 'STRING', 'Tên thương hiệu quán nước'),
('shop_address', '123 Đường Hoa Hồng, Phường 1, Quận 1, TP. Hồ Chí Minh', 'STRING', 'Địa chỉ đặt quầy và mã QR check-in'),
('qr_fixed_url', '/attendance/qr-checkin', 'STRING', 'URL tĩnh in trên biển mica mã QR tại quầy'),
('grace_period_late_minutes', '10', 'NUMBER', 'Số phút cho phép check-in trễ không bị tính đi muộn'),
('grace_period_early_minutes', '5', 'NUMBER', 'Số phút cho phép check-out sớm không bị tính về sớm'),
('allow_auto_approve_exchange', 'false', 'BOOLEAN', 'Tự động duyệt đổi ca nếu 2 nhân viên đã đồng thuận'),
('allow_auto_approve_replacement', 'false', 'BOOLEAN', 'Tự động duyệt nhờ làm thay sau khi đối tác đồng ý'),
('night_shift_default_close_hour', '23:00', 'STRING', 'Giờ đóng quán dự kiến cho ca tối linh hoạt')
ON DUPLICATE KEY UPDATE `setting_value` = VALUES(`setting_value`);

-- 4. DỮ LIỆU PHÂN CA MẪU (HÔM NAY VÀ NGÀY MAI)
INSERT INTO `shift_assignments` (`id`, `shift_date`, `shift_template_id`, `user_id`, `status`, `note`, `assigned_by`)
VALUES
(1, CURRENT_DATE(), 1, 2, 'COMPLETED', 'Ca sáng hôm nay', 1),
(2, CURRENT_DATE(), 2, 3, 'IN_PROGRESS', 'Ca chiều hôm nay', 1),
(3, CURRENT_DATE(), 3, 4, 'SCHEDULED', 'Ca tối đóng cửa', 1),
(4, CURRENT_DATE(), 3, 5, 'SCHEDULED', 'Ca tối phụ trách pha chế', 1),
(5, DATE_ADD(CURRENT_DATE(), INTERVAL 1 DAY), 1, 3, 'SCHEDULED', 'Ca sáng ngày mai', 1),
(6, DATE_ADD(CURRENT_DATE(), INTERVAL 1 DAY), 2, 2, 'SCHEDULED', 'Ca chiều ngày mai', 1)
ON DUPLICATE KEY UPDATE `status` = VALUES(`status`);

-- 5. DỮ LIỆU CHẤM CÔNG THỰC TẾ MẪU
INSERT INTO `attendances` (`id`, `user_id`, `shift_assignment_id`, `shift_template_id`, `work_date`, `check_in_time`, `check_out_time`, `status`, `late_minutes`, `early_minutes`, `total_work_hours`, `overtime_hours`, `is_adjusted`)
VALUES
(1, 2, 1, 1, CURRENT_DATE(), CONCAT(CURRENT_DATE(), ' 07:58:00'), CONCAT(CURRENT_DATE(), ' 12:05:00'), 'COMPLETED', 0, 0, 4.12, 0.08, FALSE),
(2, 3, 2, 2, CURRENT_DATE(), CONCAT(CURRENT_DATE(), ' 12:02:00'), NULL, 'CHECKED_IN', 0, 0, 0.00, 0.00, FALSE)
ON DUPLICATE KEY UPDATE `status` = VALUES(`status`);

-- ==============================================================================
-- HOÀN TẤT KHỞI TẠO DATABASE
-- Kiểm tra: SELECT * FROM users;
-- ==============================================================================


-- NANG CAP TAI CHO: coffee_shift_db. MySQL 8.x / 9.4.
-- Dung backend truoc, backup database truoc khi chay.
-- Khong DROP/TRUNCATE bang, khong DELETE tai khoan/lich/cong.
-- Giu V1/V2 trong source nguyen ven. Chay TOAN BO file trong MySQL Workbench.
USE `coffee_shift_db`;
SET NAMES utf8mb4;

DELIMITER $$
DROP PROCEDURE IF EXISTS `coffee_recovery_add_column_20261117`$$
CREATE PROCEDURE `coffee_recovery_add_column_20261117`(IN p_table VARCHAR(64), IN p_column VARCHAR(64), IN p_definition TEXT)
SQL SECURITY INVOKER
BEGIN
 IF NOT EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=p_table AND COLUMN_NAME=p_column) THEN
  SET @coffee_recovery_ddl=CONCAT('ALTER TABLE `',p_table,'` ADD COLUMN `',p_column,'` ',p_definition);
  PREPARE coffee_recovery_stmt FROM @coffee_recovery_ddl;
  EXECUTE coffee_recovery_stmt;
  DEALLOCATE PREPARE coffee_recovery_stmt;
 END IF;
END$$
DROP PROCEDURE IF EXISTS `coffee_recovery_assert_column_20261117`$$
CREATE PROCEDURE `coffee_recovery_assert_column_20261117`(IN p_table VARCHAR(64), IN p_column VARCHAR(64))
SQL SECURITY INVOKER
BEGIN
 DECLARE v_message VARCHAR(128);
 IF NOT EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=p_table AND COLUMN_NAME=p_column) THEN
  SET v_message=CONCAT('Thieu cot ',p_table,'.',p_column,'. Dung lai va gui log.');
  SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT=v_message;
 END IF;
END$$
DROP PROCEDURE IF EXISTS `coffee_recovery_run_20261117`$$
CREATE PROCEDURE `coffee_recovery_run_20261117`()
SQL SECURITY INVOKER
BEGIN
 DECLARE v_lock INT DEFAULT 0;
 DECLARE v_expected_v1 INT DEFAULT -579443747;
 DECLARE v_expected_v2 INT DEFAULT 998611841;
 DECLARE v_invalidated BIGINT DEFAULT 0;
 DECLARE v_backfilled BIGINT DEFAULT 0;
 DECLARE v_before_users BIGINT DEFAULT 0;
 DECLARE v_before_assignments BIGINT DEFAULT 0;
 DECLARE v_before_attendances BIGINT DEFAULT 0;
 DECLARE EXIT HANDLER FOR SQLEXCEPTION
 BEGIN
  IF v_lock=1 THEN DO RELEASE_LOCK('coffee_shift_db_schema_recovery'); END IF;
  RESIGNAL;
 END;
 IF DATABASE()<>'coffee_shift_db' THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Chi chay tren coffee_shift_db.'; END IF;
 SELECT GET_LOCK('coffee_shift_db_schema_recovery',10) INTO v_lock;
 IF v_lock IS NULL OR v_lock<>1 THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Co tien trinh nang cap khac. Dung lai.'; END IF;

 -- Kiem tra schema nen truoc khi ALTER bat ky bang nghiep vu nao.
 CALL coffee_recovery_assert_column_20261117('users','id');
 CALL coffee_recovery_assert_column_20261117('users','phone_number');
 CALL coffee_recovery_assert_column_20261117('users','full_name');
 CALL coffee_recovery_assert_column_20261117('users','password');
 CALL coffee_recovery_assert_column_20261117('users','role');
 CALL coffee_recovery_assert_column_20261117('users','is_active');
 CALL coffee_recovery_assert_column_20261117('users','hourly_rate');
 CALL coffee_recovery_assert_column_20261117('otp_verifications','id');
 CALL coffee_recovery_assert_column_20261117('otp_verifications','expires_at');
 CALL coffee_recovery_assert_column_20261117('otp_verifications','is_used');
 CALL coffee_recovery_assert_column_20261117('otp_verifications','attempts');
 CALL coffee_recovery_assert_column_20261117('otp_verifications','created_at');
 CALL coffee_recovery_assert_column_20261117('shift_templates','id');
 CALL coffee_recovery_assert_column_20261117('shift_templates','name');
 CALL coffee_recovery_assert_column_20261117('shift_templates','code');
 CALL coffee_recovery_assert_column_20261117('shift_templates','start_time');
 CALL coffee_recovery_assert_column_20261117('shift_templates','planned_end_time');
 CALL coffee_recovery_assert_column_20261117('shift_templates','is_active');
 CALL coffee_recovery_assert_column_20261117('shift_assignments','id');
 CALL coffee_recovery_assert_column_20261117('shift_assignments','user_id');
 CALL coffee_recovery_assert_column_20261117('shift_assignments','shift_template_id');
 CALL coffee_recovery_assert_column_20261117('shift_assignments','shift_date');
 CALL coffee_recovery_assert_column_20261117('shift_assignments','status');
 CALL coffee_recovery_assert_column_20261117('shift_assignments','assigned_by');
 CALL coffee_recovery_assert_column_20261117('attendances','id');
 CALL coffee_recovery_assert_column_20261117('attendances','user_id');
 CALL coffee_recovery_assert_column_20261117('attendances','shift_assignment_id');
 CALL coffee_recovery_assert_column_20261117('attendances','shift_template_id');
 CALL coffee_recovery_assert_column_20261117('attendances','work_date');
 CALL coffee_recovery_assert_column_20261117('attendances','check_in_time');
 CALL coffee_recovery_assert_column_20261117('attendances','check_out_time');
 CALL coffee_recovery_assert_column_20261117('attendances','status');
 CALL coffee_recovery_assert_column_20261117('attendances','late_minutes');
 CALL coffee_recovery_assert_column_20261117('attendances','early_minutes');
 CALL coffee_recovery_assert_column_20261117('attendances','total_work_hours');
 CALL coffee_recovery_assert_column_20261117('shift_exchange_requests','id');
 CALL coffee_recovery_assert_column_20261117('shift_exchange_requests','admin_reviewed_by');
 CALL coffee_recovery_assert_column_20261117('shift_replacement_requests','id');
 CALL coffee_recovery_assert_column_20261117('shift_replacement_requests','admin_reviewed_by');
 CALL coffee_recovery_assert_column_20261117('shop_settings','setting_key');
 CALL coffee_recovery_assert_column_20261117('shop_settings','setting_value');
 SELECT COUNT(*) INTO v_before_users FROM users;
 SELECT COUNT(*) INTO v_before_assignments FROM shift_assignments;
 SELECT COUNT(*) INTO v_before_attendances FROM attendances;
 CREATE TABLE IF NOT EXISTS flyway_schema_history(
 installed_rank INT NOT NULL PRIMARY KEY,version VARCHAR(50),description VARCHAR(200) NOT NULL,type VARCHAR(20) NOT NULL,script VARCHAR(1000) NOT NULL,checksum INT,installed_by VARCHAR(100) NOT NULL,installed_on TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,execution_time INT NOT NULL,success BOOLEAN NOT NULL);
 IF EXISTS(SELECT 1 FROM flyway_schema_history WHERE version NOT IN('1','2') AND version IS NOT NULL) THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='DB co version khac V1/V2. Khong sua history tu dong.'; END IF;
 IF (SELECT COUNT(*) FROM flyway_schema_history WHERE version='2')>1 THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Co nhieu ban ghi V2. Can doi soat history truoc.'; END IF;
 IF EXISTS(SELECT 1 FROM flyway_schema_history WHERE version='1' AND type='SQL' AND (checksum IS NULL OR checksum<>v_expected_v1)) THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Checksum V1 khac source da doi chieu. Khong sua history.'; END IF;
 IF EXISTS(SELECT 1 FROM flyway_schema_history WHERE version='2' AND type='SQL' AND (checksum IS NULL OR checksum<>v_expected_v2)) THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Checksum V2 khac source da doi chieu. Gui history va file V2.'; END IF;
 IF EXISTS(SELECT 1 FROM flyway_schema_history WHERE version='2' AND type NOT IN('SQL','BASELINE')) THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Kieu migration V2 khong duoc ho tro.'; END IF;
 IF EXISTS(SELECT 1 FROM flyway_schema_history WHERE version='1' AND success=0) THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='V1 cung dang loi. Can xu ly V1 truoc.'; END IF;
 CREATE TABLE IF NOT EXISTS coffee_recovery_history_20261117 LIKE flyway_schema_history;
 INSERT IGNORE INTO coffee_recovery_history_20261117 SELECT * FROM flyway_schema_history;

 -- Users: khong ghi de email, role hay don gia da co.
 CALL coffee_recovery_add_column_20261117('users','email','VARCHAR(100) NULL');
 CALL coffee_recovery_add_column_20261117('users','position','VARCHAR(50) NULL');
 UPDATE users SET email=CASE WHEN phone_number='0901234567' THEN 'admin@coffeeshop.vn' WHEN phone_number='0912345678' THEN 'an.nguyen@coffeeshop.vn' ELSE CONCAT('legacy-',id,'@coffeeshop.invalid') END WHERE email IS NULL OR TRIM(email)='';
 IF EXISTS(SELECT 1 FROM users GROUP BY LOWER(email) HAVING COUNT(*)>1) THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Email trung lap. Giu du lieu va doi soat email truoc.'; END IF;
 UPDATE users SET position=CASE role WHEN 'ADMIN' THEN 'Chủ quán' WHEN 'MANAGER' THEN 'Quản lý' ELSE 'Phục vụ' END WHERE position IS NULL OR TRIM(position)='';
 ALTER TABLE users MODIFY COLUMN email VARCHAR(100) NOT NULL;
 IF NOT EXISTS(SELECT 1 FROM (SELECT INDEX_NAME FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='users' AND NON_UNIQUE=0 GROUP BY INDEX_NAME HAVING COUNT(*)=1 AND MAX(COLUMN_NAME)='email') AS coffee_email_unique) THEN ALTER TABLE users ADD UNIQUE KEY uq_users_email(email); END IF;

 -- OTP: bao luu cot cu, bo rang buoc bat buoc cua cot backend khong con ghi.
 CALL coffee_recovery_add_column_20261117('otp_verifications','phone_number','VARCHAR(15) NULL');
 CALL coffee_recovery_add_column_20261117('otp_verifications','otp_hash','VARCHAR(255) NULL');
 CALL coffee_recovery_add_column_20261117('otp_verifications','identifier','VARCHAR(100) NULL');
 CALL coffee_recovery_add_column_20261117('otp_verifications','email','VARCHAR(100) NULL');
 CALL coffee_recovery_add_column_20261117('otp_verifications','otp_code','VARCHAR(10) NULL');
 ALTER TABLE otp_verifications MODIFY COLUMN identifier VARCHAR(100) NULL, MODIFY COLUMN otp_code VARCHAR(10) NULL;
 SELECT COUNT(*) INTO v_invalidated FROM otp_verifications WHERE phone_number IS NULL OR otp_hash IS NULL;
 UPDATE otp_verifications SET is_used=TRUE WHERE phone_number IS NULL OR otp_hash IS NULL;
 UPDATE otp_verifications o LEFT JOIN users u ON (o.identifier=u.phone_number OR LOWER(o.identifier)=LOWER(u.email)) LEFT JOIN users m ON LOWER(o.email)=LOWER(m.email)
 SET o.phone_number=COALESCE(o.phone_number,u.phone_number,m.phone_number,CONCAT('OLD',o.id)),o.otp_hash=COALESCE(o.otp_hash,'legacy-invalidated');
 IF EXISTS(SELECT 1 FROM otp_verifications WHERE CHAR_LENGTH(phone_number)>15) THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Sdt OTP cu dai hon 15 ky tu. Can doi soat truoc.'; END IF;
 ALTER TABLE otp_verifications MODIFY COLUMN phone_number VARCHAR(15) NOT NULL, MODIFY COLUMN otp_hash VARCHAR(255) NOT NULL;
 IF NOT EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='otp_verifications' AND INDEX_NAME='idx_otp_phone_expires') THEN CREATE INDEX idx_otp_phone_expires ON otp_verifications(phone_number,expires_at,is_used); END IF;

 CALL coffee_recovery_add_column_20261117('shift_templates','description','VARCHAR(255) NULL');
 CALL coffee_recovery_add_column_20261117('shift_templates','salary_multiplier','DECIMAL(8,2) NOT NULL DEFAULT 1');
 CALL coffee_recovery_add_column_20261117('shift_assignments','hourly_rate','DECIMAL(10,2) NULL');
 CALL coffee_recovery_add_column_20261117('shift_assignments','salary_multiplier','DECIMAL(8,2) NULL');
 CALL coffee_recovery_add_column_20261117('shift_assignments','start_time','TIME NULL');
 CALL coffee_recovery_add_column_20261117('shift_assignments','end_time','TIME NULL');
 -- Co index thay the truoc khi bo unique cu, giu FK va lich su ca da huy.
 IF NOT EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='shift_assignments' AND INDEX_NAME='idx_assignments_user_date') THEN CREATE INDEX idx_assignments_user_date ON shift_assignments(user_id,shift_date); END IF;
 IF EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='shift_assignments' AND INDEX_NAME='uq_user_shift_date') THEN ALTER TABLE shift_assignments DROP INDEX uq_user_shift_date; END IF;
 UPDATE shift_assignments a JOIN users u ON u.id=a.user_id JOIN shift_templates t ON t.id=a.shift_template_id SET a.hourly_rate=COALESCE(a.hourly_rate,u.hourly_rate),a.salary_multiplier=COALESCE(a.salary_multiplier,t.salary_multiplier),a.start_time=COALESCE(a.start_time,t.start_time),a.end_time=COALESCE(a.end_time,t.planned_end_time,'23:00:00');

 CALL coffee_recovery_add_column_20261117('attendances','hourly_rate','DECIMAL(10,2) NULL');
 CALL coffee_recovery_add_column_20261117('attendances','salary_multiplier','DECIMAL(8,2) NULL');
 CALL coffee_recovery_add_column_20261117('attendances','notes','VARCHAR(1000) NULL');
 SELECT COUNT(*) INTO v_backfilled FROM attendances WHERE hourly_rate IS NULL OR salary_multiplier IS NULL;
 UPDATE attendances SET notes=COALESCE(notes,'Công cũ: đơn giá backfill khi nâng cấp; cần đối soát.') WHERE hourly_rate IS NULL OR salary_multiplier IS NULL;
 UPDATE attendances a JOIN users u ON u.id=a.user_id JOIN shift_templates t ON t.id=a.shift_template_id SET a.hourly_rate=COALESCE(a.hourly_rate,u.hourly_rate),a.salary_multiplier=COALESCE(a.salary_multiplier,t.salary_multiplier);
 ALTER TABLE attendances MODIFY COLUMN total_work_hours DECIMAL(12,4) NOT NULL DEFAULT 0;
 CALL coffee_recovery_add_column_20261117('shift_exchange_requests','responded_at','DATETIME NULL');
 CALL coffee_recovery_add_column_20261117('shift_replacement_requests','responded_at','DATETIME NULL');
 CREATE TABLE IF NOT EXISTS leave_requests(id BIGINT PRIMARY KEY AUTO_INCREMENT,user_id BIGINT NOT NULL,assignment_id BIGINT NOT NULL,reason VARCHAR(1000) NOT NULL,status VARCHAR(20) NOT NULL DEFAULT 'PENDING',created_at DATETIME NOT NULL,reviewed_by BIGINT,FOREIGN KEY(user_id) REFERENCES users(id),FOREIGN KEY(assignment_id) REFERENCES shift_assignments(id));
 CREATE TABLE IF NOT EXISTS payroll_adjustments(id BIGINT PRIMARY KEY AUTO_INCREMENT,user_id BIGINT NOT NULL,payroll_month DATE NOT NULL,allowance DECIMAL(14,2) NOT NULL DEFAULT 0,deduction DECIMAL(14,2) NOT NULL DEFAULT 0,notes VARCHAR(1000),UNIQUE(user_id,payroll_month),FOREIGN KEY(user_id) REFERENCES users(id));
 CREATE TABLE IF NOT EXISTS shift_registrations(id BIGINT PRIMARY KEY AUTO_INCREMENT,user_id BIGINT NOT NULL,shift_template_id BIGINT NOT NULL,shift_date DATE NOT NULL,note VARCHAR(255),created_at DATETIME NOT NULL,UNIQUE(user_id,shift_date,shift_template_id),FOREIGN KEY(user_id) REFERENCES users(id),FOREIGN KEY(shift_template_id) REFERENCES shift_templates(id));
 INSERT INTO shop_settings(setting_key,setting_value,data_type,description) SELECT 'early_check_in_minutes','30','NUMBER','Cho phép vào ca sớm (phút)' WHERE NOT EXISTS(SELECT 1 FROM shop_settings WHERE setting_key='early_check_in_minutes');
 INSERT INTO users(phone_number,password,full_name,role,is_active,hourly_rate,email,position) SELECT '0909876543','OTP_ONLY','Quản lý quán','MANAGER',TRUE,45000,'manager@coffeeshop.vn','Quản lý' WHERE NOT EXISTS(SELECT 1 FROM users WHERE phone_number='0909876543' OR LOWER(email)='manager@coffeeshop.vn');

 -- Kiem tra DIEU KIEN SAU NANG CAP. Chi sau cac kiem tra nay moi hoan tat V2.
 CALL coffee_recovery_assert_column_20261117('users','id');
 CALL coffee_recovery_assert_column_20261117('users','phone_number');
 CALL coffee_recovery_assert_column_20261117('users','email');
 CALL coffee_recovery_assert_column_20261117('users','password');
 CALL coffee_recovery_assert_column_20261117('users','full_name');
 CALL coffee_recovery_assert_column_20261117('users','role');
 CALL coffee_recovery_assert_column_20261117('users','is_active');
 CALL coffee_recovery_assert_column_20261117('users','avatar_url');
 CALL coffee_recovery_assert_column_20261117('users','hourly_rate');
 CALL coffee_recovery_assert_column_20261117('users','position');
 CALL coffee_recovery_assert_column_20261117('users','created_at');
 CALL coffee_recovery_assert_column_20261117('users','updated_at');
 CALL coffee_recovery_assert_column_20261117('otp_verifications','id');
 CALL coffee_recovery_assert_column_20261117('otp_verifications','phone_number');
 CALL coffee_recovery_assert_column_20261117('otp_verifications','otp_hash');
 CALL coffee_recovery_assert_column_20261117('otp_verifications','expires_at');
 CALL coffee_recovery_assert_column_20261117('otp_verifications','is_used');
 CALL coffee_recovery_assert_column_20261117('otp_verifications','attempts');
 CALL coffee_recovery_assert_column_20261117('otp_verifications','created_at');
 CALL coffee_recovery_assert_column_20261117('shift_templates','id');
 CALL coffee_recovery_assert_column_20261117('shift_templates','name');
 CALL coffee_recovery_assert_column_20261117('shift_templates','code');
 CALL coffee_recovery_assert_column_20261117('shift_templates','start_time');
 CALL coffee_recovery_assert_column_20261117('shift_templates','planned_end_time');
 CALL coffee_recovery_assert_column_20261117('shift_templates','is_flexible_end');
 CALL coffee_recovery_assert_column_20261117('shift_templates','default_employees_required');
 CALL coffee_recovery_assert_column_20261117('shift_templates','color_code');
 CALL coffee_recovery_assert_column_20261117('shift_templates','is_active');
 CALL coffee_recovery_assert_column_20261117('shift_templates','description');
 CALL coffee_recovery_assert_column_20261117('shift_templates','salary_multiplier');
 CALL coffee_recovery_assert_column_20261117('shift_templates','created_at');
 CALL coffee_recovery_assert_column_20261117('shift_templates','updated_at');
 CALL coffee_recovery_assert_column_20261117('shift_assignments','id');
 CALL coffee_recovery_assert_column_20261117('shift_assignments','shift_date');
 CALL coffee_recovery_assert_column_20261117('shift_assignments','shift_template_id');
 CALL coffee_recovery_assert_column_20261117('shift_assignments','user_id');
 CALL coffee_recovery_assert_column_20261117('shift_assignments','status');
 CALL coffee_recovery_assert_column_20261117('shift_assignments','note');
 CALL coffee_recovery_assert_column_20261117('shift_assignments','assigned_by');
 CALL coffee_recovery_assert_column_20261117('shift_assignments','hourly_rate');
 CALL coffee_recovery_assert_column_20261117('shift_assignments','salary_multiplier');
 CALL coffee_recovery_assert_column_20261117('shift_assignments','start_time');
 CALL coffee_recovery_assert_column_20261117('shift_assignments','end_time');
 CALL coffee_recovery_assert_column_20261117('shift_assignments','created_at');
 CALL coffee_recovery_assert_column_20261117('shift_assignments','updated_at');
 CALL coffee_recovery_assert_column_20261117('attendances','id');
 CALL coffee_recovery_assert_column_20261117('attendances','user_id');
 CALL coffee_recovery_assert_column_20261117('attendances','shift_assignment_id');
 CALL coffee_recovery_assert_column_20261117('attendances','shift_template_id');
 CALL coffee_recovery_assert_column_20261117('attendances','work_date');
 CALL coffee_recovery_assert_column_20261117('attendances','check_in_time');
 CALL coffee_recovery_assert_column_20261117('attendances','check_out_time');
 CALL coffee_recovery_assert_column_20261117('attendances','status');
 CALL coffee_recovery_assert_column_20261117('attendances','late_minutes');
 CALL coffee_recovery_assert_column_20261117('attendances','early_minutes');
 CALL coffee_recovery_assert_column_20261117('attendances','total_work_hours');
 CALL coffee_recovery_assert_column_20261117('attendances','overtime_hours');
 CALL coffee_recovery_assert_column_20261117('attendances','is_adjusted');
 CALL coffee_recovery_assert_column_20261117('attendances','hourly_rate');
 CALL coffee_recovery_assert_column_20261117('attendances','salary_multiplier');
 CALL coffee_recovery_assert_column_20261117('attendances','notes');
 CALL coffee_recovery_assert_column_20261117('attendances','created_at');
 CALL coffee_recovery_assert_column_20261117('attendances','updated_at');
 CALL coffee_recovery_assert_column_20261117('shift_exchange_requests','id');
 CALL coffee_recovery_assert_column_20261117('shift_exchange_requests','requester_id');
 CALL coffee_recovery_assert_column_20261117('shift_exchange_requests','requester_assignment_id');
 CALL coffee_recovery_assert_column_20261117('shift_exchange_requests','target_employee_id');
 CALL coffee_recovery_assert_column_20261117('shift_exchange_requests','target_assignment_id');
 CALL coffee_recovery_assert_column_20261117('shift_exchange_requests','status');
 CALL coffee_recovery_assert_column_20261117('shift_exchange_requests','requester_reason');
 CALL coffee_recovery_assert_column_20261117('shift_exchange_requests','partner_response_reason');
 CALL coffee_recovery_assert_column_20261117('shift_exchange_requests','admin_reviewed_by');
 CALL coffee_recovery_assert_column_20261117('shift_exchange_requests','responded_at');
 CALL coffee_recovery_assert_column_20261117('shift_exchange_requests','created_at');
 CALL coffee_recovery_assert_column_20261117('shift_exchange_requests','updated_at');
 CALL coffee_recovery_assert_column_20261117('shift_replacement_requests','id');
 CALL coffee_recovery_assert_column_20261117('shift_replacement_requests','requester_id');
 CALL coffee_recovery_assert_column_20261117('shift_replacement_requests','assignment_id');
 CALL coffee_recovery_assert_column_20261117('shift_replacement_requests','replacement_user_id');
 CALL coffee_recovery_assert_column_20261117('shift_replacement_requests','replacement_date');
 CALL coffee_recovery_assert_column_20261117('shift_replacement_requests','start_time');
 CALL coffee_recovery_assert_column_20261117('shift_replacement_requests','end_time');
 CALL coffee_recovery_assert_column_20261117('shift_replacement_requests','reason');
 CALL coffee_recovery_assert_column_20261117('shift_replacement_requests','status');
 CALL coffee_recovery_assert_column_20261117('shift_replacement_requests','partner_response_reason');
 CALL coffee_recovery_assert_column_20261117('shift_replacement_requests','admin_reviewed_by');
 CALL coffee_recovery_assert_column_20261117('shift_replacement_requests','responded_at');
 CALL coffee_recovery_assert_column_20261117('shift_replacement_requests','created_at');
 CALL coffee_recovery_assert_column_20261117('shift_replacement_requests','updated_at');
 CALL coffee_recovery_assert_column_20261117('shop_settings','id');
 CALL coffee_recovery_assert_column_20261117('shop_settings','setting_key');
 CALL coffee_recovery_assert_column_20261117('shop_settings','setting_value');
 CALL coffee_recovery_assert_column_20261117('shop_settings','data_type');
 CALL coffee_recovery_assert_column_20261117('shop_settings','description');
 CALL coffee_recovery_assert_column_20261117('shop_settings','updated_at');
 CALL coffee_recovery_assert_column_20261117('notifications','id');
 CALL coffee_recovery_assert_column_20261117('notifications','user_id');
 CALL coffee_recovery_assert_column_20261117('notifications','title');
 CALL coffee_recovery_assert_column_20261117('notifications','content');
 CALL coffee_recovery_assert_column_20261117('notifications','type');
 CALL coffee_recovery_assert_column_20261117('notifications','reference_id');
 CALL coffee_recovery_assert_column_20261117('notifications','is_read');
 CALL coffee_recovery_assert_column_20261117('notifications','created_at');
 CALL coffee_recovery_assert_column_20261117('audit_logs','id');
 CALL coffee_recovery_assert_column_20261117('audit_logs','user_id');
 CALL coffee_recovery_assert_column_20261117('audit_logs','action');
 CALL coffee_recovery_assert_column_20261117('audit_logs','entity_name');
 CALL coffee_recovery_assert_column_20261117('audit_logs','entity_id');
 CALL coffee_recovery_assert_column_20261117('audit_logs','created_at');
 CALL coffee_recovery_assert_column_20261117('attendance_adjustments','id');
 CALL coffee_recovery_assert_column_20261117('attendance_adjustments','attendance_id');
 CALL coffee_recovery_assert_column_20261117('attendance_adjustments','adjusted_by');
 CALL coffee_recovery_assert_column_20261117('attendance_adjustments','original_check_in');
 CALL coffee_recovery_assert_column_20261117('attendance_adjustments','original_check_out');
 CALL coffee_recovery_assert_column_20261117('attendance_adjustments','new_check_in');
 CALL coffee_recovery_assert_column_20261117('attendance_adjustments','new_check_out');
 CALL coffee_recovery_assert_column_20261117('attendance_adjustments','original_total_hours');
 CALL coffee_recovery_assert_column_20261117('attendance_adjustments','new_total_hours');
 CALL coffee_recovery_assert_column_20261117('attendance_adjustments','reason');
 CALL coffee_recovery_assert_column_20261117('attendance_adjustments','created_at');
 CALL coffee_recovery_assert_column_20261117('leave_requests','id');
 CALL coffee_recovery_assert_column_20261117('leave_requests','user_id');
 CALL coffee_recovery_assert_column_20261117('leave_requests','assignment_id');
 CALL coffee_recovery_assert_column_20261117('leave_requests','reason');
 CALL coffee_recovery_assert_column_20261117('leave_requests','status');
 CALL coffee_recovery_assert_column_20261117('leave_requests','created_at');
 CALL coffee_recovery_assert_column_20261117('leave_requests','reviewed_by');
 CALL coffee_recovery_assert_column_20261117('payroll_adjustments','id');
 CALL coffee_recovery_assert_column_20261117('payroll_adjustments','user_id');
 CALL coffee_recovery_assert_column_20261117('payroll_adjustments','payroll_month');
 CALL coffee_recovery_assert_column_20261117('payroll_adjustments','allowance');
 CALL coffee_recovery_assert_column_20261117('payroll_adjustments','deduction');
 CALL coffee_recovery_assert_column_20261117('payroll_adjustments','notes');
 CALL coffee_recovery_assert_column_20261117('shift_registrations','id');
 CALL coffee_recovery_assert_column_20261117('shift_registrations','user_id');
 CALL coffee_recovery_assert_column_20261117('shift_registrations','shift_template_id');
 CALL coffee_recovery_assert_column_20261117('shift_registrations','shift_date');
 CALL coffee_recovery_assert_column_20261117('shift_registrations','note');
 CALL coffee_recovery_assert_column_20261117('shift_registrations','created_at');
 IF EXISTS(SELECT 1 FROM shift_assignments WHERE hourly_rate IS NULL OR salary_multiplier IS NULL OR start_time IS NULL OR end_time IS NULL) THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Lich cu thieu user/template hoac du lieu snapshot. Chua sua history.'; END IF;
 IF EXISTS(SELECT 1 FROM attendances WHERE hourly_rate IS NULL OR salary_multiplier IS NULL) THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Cong cu thieu user/template. Chua sua history.'; END IF;
 IF (SELECT COUNT(*) FROM users)<v_before_users OR (SELECT COUNT(*) FROM shift_assignments)<>v_before_assignments OR (SELECT COUNT(*) FROM attendances)<>v_before_attendances THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='So luong du lieu nghiep vu thay doi bat thuong. Chua sua history.'; END IF;

 -- Ghi nhan thu cong V2 da HOAN THANH, khong bo qua cau lenh loi.
 -- Khong thay checksum cua migration khac, khong DELETE schema history.
 IF NOT EXISTS(SELECT 1 FROM flyway_schema_history) THEN
  INSERT INTO flyway_schema_history(installed_rank,version,description,type,script,checksum,installed_by,execution_time,success)
  VALUES(1,'1','Legacy schema before recovery','BASELINE','<< Flyway Baseline >>',NULL,SUBSTRING_INDEX(CURRENT_USER(),'@',1),0,TRUE);
 END IF;
 IF EXISTS(SELECT 1 FROM flyway_schema_history WHERE version='2' AND type='SQL' AND success=0 AND checksum=v_expected_v2) THEN
  UPDATE flyway_schema_history SET success=TRUE,installed_on=CURRENT_TIMESTAMP,execution_time=0 WHERE version='2' AND type='SQL' AND success=0 AND checksum=v_expected_v2;
 ELSEIF NOT EXISTS(SELECT 1 FROM flyway_schema_history WHERE version='2') THEN
  INSERT INTO flyway_schema_history(installed_rank,version,description,type,script,checksum,installed_by,execution_time,success)
  SELECT COALESCE(MAX(installed_rank),0)+1,'2','otp payroll workflow','SQL','V2__otp_payroll_workflow.sql',v_expected_v2,SUBSTRING_INDEX(CURRENT_USER(),'@',1),0,TRUE FROM (SELECT installed_rank FROM flyway_schema_history) AS coffee_history_ranks;
 END IF;
 IF EXISTS(SELECT 1 FROM flyway_schema_history WHERE version='2' AND success=0) THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='History V2 chua hoan tat. Dung va gui log.'; END IF;
 CREATE TABLE IF NOT EXISTS coffee_schema_recovery_runs(id BIGINT PRIMARY KEY AUTO_INCREMENT,executed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,executed_by VARCHAR(100) NOT NULL,target_v2_checksum INT NOT NULL,legacy_otps_invalidated BIGINT NOT NULL,attendance_rates_backfilled BIGINT NOT NULL);
 INSERT INTO coffee_schema_recovery_runs(executed_by,target_v2_checksum,legacy_otps_invalidated,attendance_rates_backfilled)VALUES(SUBSTRING_INDEX(CURRENT_USER(),'@',1),v_expected_v2,v_invalidated,v_backfilled);
 DO RELEASE_LOCK('coffee_shift_db_schema_recovery');
 SET v_lock=0;
 SELECT 'UPGRADE_OK' AS recovery_status,v_expected_v2 AS expected_v2_checksum,v_invalidated AS old_otps_invalidated,v_backfilled AS old_attendances_to_reconcile,(SELECT COUNT(*) FROM users) AS users_count,(SELECT COUNT(*) FROM shift_assignments) AS assignments_count,(SELECT COUNT(*) FROM attendances) AS attendances_count;
END$$
CALL coffee_recovery_run_20261117()$$
DROP PROCEDURE coffee_recovery_run_20261117$$
DROP PROCEDURE coffee_recovery_assert_column_20261117$$
DROP PROCEDURE coffee_recovery_add_column_20261117$$
DELIMITER ;

SELECT installed_rank,version,description,type,script,checksum,success FROM flyway_schema_history ORDER BY installed_rank;

-- Chuan hoa hai vai tro cho bo source hien tai.
UPDATE users SET role='EMPLOYEE' WHERE role='MANAGER';
