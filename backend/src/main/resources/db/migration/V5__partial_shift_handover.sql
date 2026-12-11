-- Track an approved handover without rewriting the owner of historical attendance.
ALTER TABLE shift_replacement_requests
 ADD COLUMN handover_attendance_id BIGINT NULL,
 ADD COLUMN handover_assignment_id BIGINT NULL,
 ADD COLUMN handover_result_attendance_id BIGINT NULL,
 ADD COLUMN completed_at DATETIME NULL,
 ADD CONSTRAINT fk_handover_source_attendance FOREIGN KEY(handover_attendance_id) REFERENCES attendances(id),
 ADD CONSTRAINT fk_handover_result_assignment FOREIGN KEY(handover_assignment_id) REFERENCES shift_assignments(id),
 ADD CONSTRAINT fk_handover_result_attendance FOREIGN KEY(handover_result_attendance_id) REFERENCES attendances(id);
