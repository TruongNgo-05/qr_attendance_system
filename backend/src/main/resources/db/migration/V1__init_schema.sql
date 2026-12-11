-- ==============================================================================
-- Flyway Migration: V1__init_schema.sql
-- Hệ Thống Quản Lý Chấm Công Quán Nước (Phong cách Zalo Mini App)
-- Database Engine: MySQL 8.0+ | Character Set: utf8mb4 | Collation: utf8mb4_unicode_ci
-- ==============================================================================

-- 1. Bảng Users (Nhân viên & Quản trị viên)
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    phone_number VARCHAR(15) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL DEFAULT '$2b$10$y.zkJoMZSRiDk0tCHL/sz.g5NbitcILKYUUdOHx/kOV1v87GrlkkO', -- Default: 123456
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'EMPLOYEE', -- 'ADMIN', 'EMPLOYEE'
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    avatar_url VARCHAR(255) NULL,
    hourly_rate DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_phone (phone_number),
    INDEX idx_users_role_active (role, is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Bảng Xác Thực OTP (One-Time Password)
CREATE TABLE IF NOT EXISTS otp_verifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    phone_number VARCHAR(15) NOT NULL,
    otp_hash VARCHAR(255) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    is_used BOOLEAN NOT NULL DEFAULT FALSE,
    attempts INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_otp_phone_expires (phone_number, expires_at, is_used)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Bảng Quản Lý Phiên Refresh Token
CREATE TABLE IF NOT EXISTS refresh_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    INDEX idx_refresh_token_lookup (token_hash, revoked)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Bảng Loại Ca Làm (Shift Templates)
CREATE TABLE IF NOT EXISTS shift_templates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL, -- 'Ca Sáng', 'Ca Chiều', 'Ca Tối'
    code VARCHAR(20) NOT NULL UNIQUE, -- 'MORNING', 'AFTERNOON', 'NIGHT'
    start_time TIME NOT NULL, -- 08:00:00, 12:00:00, 18:00:00
    planned_end_time TIME NULL, -- 12:00:00, 18:00:00, NULL nếu linh hoạt
    is_flexible_end BOOLEAN NOT NULL DEFAULT FALSE,
    default_employees_required INT NOT NULL DEFAULT 1,
    color_code VARCHAR(10) NOT NULL DEFAULT '#3B82F6',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Bảng Phân Công Lịch Làm Việc (Shift Assignments)
CREATE TABLE IF NOT EXISTS shift_assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    shift_date DATE NOT NULL,
    shift_template_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED', -- 'SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'
    note VARCHAR(255) NULL,
    assigned_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_assignments_template FOREIGN KEY (shift_template_id) REFERENCES shift_templates (id) ON DELETE RESTRICT,
    CONSTRAINT fk_assignments_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_assignments_assigned_by FOREIGN KEY (assigned_by) REFERENCES users (id) ON DELETE RESTRICT,
    UNIQUE KEY uq_user_shift_date (user_id, shift_date, shift_template_id),
    INDEX idx_assignments_date (shift_date),
    INDEX idx_assignments_user_date (user_id, shift_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Bảng Dữ Liệu Chấm Công Thực Tế (Attendances)
CREATE TABLE IF NOT EXISTS attendances (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    shift_assignment_id BIGINT NULL, -- Có thể NULL nếu làm ngoài lịch hoặc làm thay khẩn cấp
    shift_template_id BIGINT NOT NULL,
    work_date DATE NOT NULL,
    check_in_time DATETIME NOT NULL,
    check_out_time DATETIME NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'CHECKED_IN', -- 'CHECKED_IN', 'COMPLETED', 'CANCELLED'
    late_minutes INT NOT NULL DEFAULT 0,
    early_minutes INT NOT NULL DEFAULT 0,
    total_work_hours DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
    overtime_hours DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
    is_adjusted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_attendance_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_attendance_assignment FOREIGN KEY (shift_assignment_id) REFERENCES shift_assignments (id) ON DELETE SET NULL,
    CONSTRAINT fk_attendance_template FOREIGN KEY (shift_template_id) REFERENCES shift_templates (id) ON DELETE RESTRICT,
    INDEX idx_attendance_user_date (user_id, work_date),
    INDEX idx_attendance_status (status),
    INDEX idx_attendance_work_date (work_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. Bảng Lịch Sử Điều Chỉnh Chấm Công (Attendance Adjustments Audit)
CREATE TABLE IF NOT EXISTS attendance_adjustments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    attendance_id BIGINT NOT NULL,
    adjusted_by BIGINT NOT NULL,
    original_check_in DATETIME NOT NULL,
    original_check_out DATETIME NULL,
    new_check_in DATETIME NOT NULL,
    new_check_out DATETIME NOT NULL,
    original_total_hours DECIMAL(5, 2) NOT NULL,
    new_total_hours DECIMAL(5, 2) NOT NULL,
    reason TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_adjustments_attendance FOREIGN KEY (attendance_id) REFERENCES attendances (id) ON DELETE CASCADE,
    CONSTRAINT fk_adjustments_by_user FOREIGN KEY (adjusted_by) REFERENCES users (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. Bảng Yêu Cầu Đổi Ca (Shift Exchange Requests)
CREATE TABLE IF NOT EXISTS shift_exchange_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    requester_id BIGINT NOT NULL, -- Nhân viên A khởi tạo
    requester_assignment_id BIGINT NOT NULL,
    target_employee_id BIGINT NOT NULL, -- Nhân viên B
    target_assignment_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING_PARTNER', -- 'PENDING_PARTNER', 'REJECTED_PARTNER', 'PENDING_ADMIN', 'APPROVED', 'REJECTED_ADMIN', 'CANCELLED'
    requester_reason VARCHAR(255) NULL,
    partner_response_reason VARCHAR(255) NULL,
    admin_reviewed_by BIGINT NULL,
    admin_note VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_exchange_requester FOREIGN KEY (requester_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_exchange_requester_assign FOREIGN KEY (requester_assignment_id) REFERENCES shift_assignments (id) ON DELETE RESTRICT,
    CONSTRAINT fk_exchange_target FOREIGN KEY (target_employee_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_exchange_target_assign FOREIGN KEY (target_assignment_id) REFERENCES shift_assignments (id) ON DELETE RESTRICT,
    CONSTRAINT fk_exchange_admin FOREIGN KEY (admin_reviewed_by) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_exchange_requester (requester_id),
    INDEX idx_exchange_target (target_employee_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. Bảng Yêu Cầu Làm Thay Theo Khoảng Thời Gian (Shift Replacement Requests)
CREATE TABLE IF NOT EXISTS shift_replacement_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    requester_id BIGINT NOT NULL, -- Nhân viên A cần nhờ
    assignment_id BIGINT NOT NULL, -- Ca của A
    replacement_user_id BIGINT NOT NULL, -- Nhân viên B làm thay
    replacement_date DATE NOT NULL,
    start_time TIME NOT NULL, -- Giờ bắt đầu làm thay (VD: 09:00:00)
    end_time TIME NOT NULL,   -- Giờ kết thúc làm thay (VD: 11:00:00)
    reason VARCHAR(255) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING_PARTNER', -- 'PENDING_PARTNER', 'REJECTED_PARTNER', 'PENDING_ADMIN', 'APPROVED', 'REJECTED_ADMIN', 'CANCELLED'
    partner_response_reason VARCHAR(255) NULL,
    admin_reviewed_by BIGINT NULL,
    admin_note VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_replacement_requester FOREIGN KEY (requester_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_replacement_assign FOREIGN KEY (assignment_id) REFERENCES shift_assignments (id) ON DELETE RESTRICT,
    CONSTRAINT fk_replacement_target FOREIGN KEY (replacement_user_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_replacement_admin FOREIGN KEY (admin_reviewed_by) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_replacement_requester (requester_id),
    INDEX idx_replacement_target (replacement_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. Bảng Cấu Hình Quán Nước (Shop Settings)
CREATE TABLE IF NOT EXISTS shop_settings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    setting_key VARCHAR(50) NOT NULL UNIQUE,
    setting_value TEXT NOT NULL,
    data_type VARCHAR(20) NOT NULL DEFAULT 'STRING', -- 'STRING', 'NUMBER', 'BOOLEAN', 'JSON'
    description VARCHAR(255) NULL,
    updated_by BIGINT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_settings_updated_by FOREIGN KEY (updated_by) REFERENCES users (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 11. Bảng Thông Báo Hệ Thống (Notifications)
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    content TEXT NOT NULL,
    type VARCHAR(30) NOT NULL, -- 'SCHEDULE_UPDATE', 'EXCHANGE_REQUEST', 'REPLACEMENT_REQUEST', 'ATTENDANCE_ALERT', 'SYSTEM'
    reference_id BIGINT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    INDEX idx_notifications_user_read (user_id, is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 12. Bảng Nhật Ký Hoạt Động (Audit Logs)
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    action VARCHAR(50) NOT NULL, -- 'LOGIN', 'CHECK_IN', 'CHECK_OUT', 'ADJUST_ATTENDANCE', 'UPDATE_SCHEDULE', 'APPROVE_EXCHANGE'
    entity_name VARCHAR(50) NOT NULL, -- 'Attendance', 'ShiftAssignment', 'User'
    entity_id BIGINT NULL,
    old_data JSON NULL,
    new_data JSON NULL,
    ip_address VARCHAR(45) NULL,
    user_agent VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_audit_logs_action (action),
    INDEX idx_audit_logs_user (user_id),
    INDEX idx_audit_logs_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==============================================================================
-- Dữ liệu khởi tạo mặc định (Initial Seed Data)
-- ==============================================================================

-- 1. Tài khoản quản trị và nhân viên ban đầu (Mật khẩu mặc định: 123456)
INSERT INTO users (id, phone_number, password, full_name, role, is_active, hourly_rate)
VALUES 
(1, '0901234567', '$2b$10$y.zkJoMZSRiDk0tCHL/sz.g5NbitcILKYUUdOHx/kOV1v87GrlkkO', 'Chủ Quán (Admin)', 'ADMIN', TRUE, 0.00),
(2, '0912345678', '$2b$10$y.zkJoMZSRiDk0tCHL/sz.g5NbitcILKYUUdOHx/kOV1v87GrlkkO', 'Nguyễn Văn An', 'EMPLOYEE', TRUE, 25000.00),
(3, '0923456789', '$2b$10$y.zkJoMZSRiDk0tCHL/sz.g5NbitcILKYUUdOHx/kOV1v87GrlkkO', 'Trần Thị Bình', 'EMPLOYEE', TRUE, 25000.00),
(4, '0934567890', '$2b$10$y.zkJoMZSRiDk0tCHL/sz.g5NbitcILKYUUdOHx/kOV1v87GrlkkO', 'Lê Hoàng Cường', 'EMPLOYEE', TRUE, 25000.00),
(5, '0945678901', '$2b$10$y.zkJoMZSRiDk0tCHL/sz.g5NbitcILKYUUdOHx/kOV1v87GrlkkO', 'Phạm Thùy Dung', 'EMPLOYEE', TRUE, 25000.00)
ON DUPLICATE KEY UPDATE full_name = VALUES(full_name), password = VALUES(password);

-- 2. Khởi tạo 3 loại ca làm tiêu chuẩn của quán nước
INSERT INTO shift_templates (id, name, code, start_time, planned_end_time, is_flexible_end, default_employees_required, color_code, is_active)
VALUES 
(1, 'Ca Sáng', 'MORNING', '08:00:00', '12:00:00', FALSE, 1, '#10B981', TRUE),
(2, 'Ca Chiều', 'AFTERNOON', '12:00:00', '18:00:00', FALSE, 1, '#F59E0B', TRUE),
(3, 'Ca Tối', 'NIGHT', '18:00:00', NULL, TRUE, 2, '#6366F1', TRUE)
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- 3. Cấu hình mặc định cho Quán Nước (Shop Settings)
INSERT INTO shop_settings (setting_key, setting_value, data_type, description)
VALUES 
('shop_name', 'Tiệm Trà & Cafe Phố', 'STRING', 'Tên hiển thị của quán'),
('shop_address', '123 Đường Hoa Hồng, Phường 1, Quận 1, TP. Hồ Chí Minh', 'STRING', 'Địa chỉ đặt mã QR chấm công'),
('qr_fixed_url', '/attendance/qr-checkin', 'STRING', 'Đường dẫn tĩnh mã QR quét tại quầy thu ngân'),
('grace_period_late_minutes', '10', 'NUMBER', 'Số phút cho phép đi trễ không bị ghi nhận phạt'),
('grace_period_early_minutes', '5', 'NUMBER', 'Số phút cho phép về sớm không bị ghi nhận vi phạm'),
('allow_auto_approve_exchange', 'false', 'BOOLEAN', 'Tự động duyệt đổi ca nếu cả 2 nhân viên đã đồng ý (không cần admin duyệt)'),
('allow_auto_approve_replacement', 'false', 'BOOLEAN', 'Tự động duyệt làm thay nếu đối tác đã xác nhận'),
('night_shift_default_close_hour', '23:00', 'STRING', 'Giờ kết thúc dự kiến tham chiếu cho ca tối')
ON DUPLICATE KEY UPDATE setting_value = VALUES(setting_value);
