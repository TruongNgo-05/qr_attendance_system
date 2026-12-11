ALTER TABLE users ADD COLUMN deleted_at DATETIME NULL;
INSERT INTO shop_settings(setting_key,setting_value,data_type,description)
SELECT 'attendance_geo_center','','STRING','Tâm GPS của quán, bán kính chấm công cố định 5m'
WHERE NOT EXISTS(SELECT 1 FROM shop_settings WHERE setting_key='attendance_geo_center');
