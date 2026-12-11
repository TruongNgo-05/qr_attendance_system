-- The application has exactly two roles: ADMIN and EMPLOYEE.
-- Preserve users and all attendance/schedule references; remove old management privileges.
UPDATE users SET role='EMPLOYEE' WHERE role='MANAGER';
