-- One persistent QR identity per shop. Rotation is ADMIN-only through the QR API.
INSERT INTO shop_settings(setting_key,setting_value,data_type,description)
SELECT 'fixed_attendance_qr_nonce',UUID(),'STRING','Mã nội bộ QR cố định; chỉ thay qua chức năng QR của admin'
WHERE NOT EXISTS(SELECT 1 FROM shop_settings WHERE setting_key='fixed_attendance_qr_nonce');
