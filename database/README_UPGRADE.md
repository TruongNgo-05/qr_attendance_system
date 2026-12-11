# Nâng cấp database hiện có

- Nếu DB đã chạy V2 hoặc mới hơn thành công: giữ DB và cấu hình local, dùng backend mới để Flyway tự áp dụng các version còn thiếu đến V8. Không import lại coffee_shop_db.sql.
- Nếu đang lỗi V2 hoặc dùng schema cũ trong SQL đã gửi: dừng backend, backup cả cấu trúc/dữ liệu, chạy TOÀN BỘ upgrade_existing_database.sql. Chờ UPGRADE_OK rồi chạy backend mới.
- Script recovery chỉ dành cho V1/V2 đã đối chiếu checksum. Khi DB có V3 trở lên, script chủ động dừng, không tự sửa lịch sử version mới.
- Không sửa/xóa V1–V8 đã áp dụng, không tắt Flyway để bỏ qua lỗi.

Các version mới:

| Version | Thay đổi |
|---|---|
| V3 | Danh tính QR cố định trong shop_settings |
| V4 | MANAGER → EMPLOYEE, giữ lịch sử |
| V5 | Theo dõi bàn giao nửa ca, nguồn công và kết quả công mới |
| V6 | Yêu cầu cũ chờ admin → chờ đồng nghiệp xác nhận lại |
| V7 | Lưu trữ tài khoản đã xóa, cấu hình tâm GPS ban đầu trống |
| V8 | Sổ thưởng CASH/PAYROLL, tháng lương và mã chống gửi lặp |

Sau nâng cấp, admin cần lưu tâm quán trong Cài đặt quán để nhân viên chấm công GPS. Không xóa lịch đã phân/công khi hết tuần: chỉ dọn đăng ký rảnh cũ. Khoản thưởng CASH đã chi không cộng lại vào lương.

SQL recovery không xóa tài khoản/lịch/công; giữ giá trị snapshot có sẵn. Công cũ thiếu đơn giá được bổ sung từ mức hiện tại và ghi chú cần đối soát trước khi chốt lương. OTP dạng rõ cũ bị vô hiệu; yêu cầu mã mới.

MySQL DDL tự commit. Nếu migration thất bại, dừng backend, giữ backup và gửi lỗi cùng SELECT * FROM coffee_shift_db.flyway_schema_history; không tự đặt success=1. Bản V1/V2 recovery chỉ hoàn tất history sau khi đã kiểm tra cấu trúc/dữ liệu; lịch sử gốc được lưu vào coffee_recovery_history_20261117.
