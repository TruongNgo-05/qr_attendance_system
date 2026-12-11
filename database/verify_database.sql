USE coffee_shift_db;
SELECT installed_rank,version,description,type,checksum,success FROM flyway_schema_history ORDER BY installed_rank;
SELECT table_name,column_name,column_type,is_nullable FROM information_schema.columns WHERE table_schema='coffee_shift_db' AND table_name IN('users','otp_verifications','shift_templates','shift_assignments','attendances','leave_requests','payroll_adjustments','shift_registrations','shift_replacement_requests','attendance_bonuses','shop_settings') ORDER BY table_name,ordinal_position;
SELECT COUNT(*) AS accounts FROM users;
SELECT COUNT(*) AS schedules FROM shift_assignments;
SELECT COUNT(*) AS attendance_records FROM attendances;

SELECT setting_key,CASE WHEN setting_value='' THEN 'CHUA_CAU_HINH' ELSE 'DA_CAU_HINH' END AS gps_status FROM shop_settings WHERE setting_key='attendance_geo_center';
SELECT payment_mode,COUNT(*) AS bonus_count,SUM(amount) AS total_bonus FROM attendance_bonuses GROUP BY payment_mode;
SELECT COUNT(*) AS archived_accounts FROM users WHERE deleted_at IS NOT NULL;
