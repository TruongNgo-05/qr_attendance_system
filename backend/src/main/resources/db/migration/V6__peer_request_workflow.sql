-- Older accepted requests were waiting for an administrator. Ask the recipient
-- to confirm again so current ownership/conflicts are checked by the peer workflow.
UPDATE shift_exchange_requests SET status='PENDING_PARTNER',responded_at=NULL,
 partner_response_reason='Quy trình mới: vui lòng xác nhận lại để cập nhật lịch.' WHERE status='PENDING_ADMIN';
UPDATE shift_replacement_requests SET status='PENDING_PARTNER',responded_at=NULL,
 partner_response_reason='Quy trình mới: vui lòng xác nhận lại để cập nhật lịch.' WHERE status='PENDING_ADMIN';
