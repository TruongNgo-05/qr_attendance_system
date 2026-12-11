# Kết quả kiểm tra

Ngày kiểm tra: 17/11/2026.
Engine: MySQL Community Server 8.0.46, Linux; thực thi SQL bằng `mysqld --initialize-insecure --init-file` trong các thư mục dữ liệu tách biệt. Không kết nối database của người dùng.

| Trường hợp | Kết quả |
|---|---|
| File 02: schema + seed SQL cũ + nâng cấp | PASS: MySQL kết thúc mã 0, không lỗi SQL; có các bảng mới |
| DB cũ + OTP dạng rõ + baseline V1 + V2 thất bại | PASS: nâng cấp và chạy lại file 01 hai lần |
| V2 thực hiện dở: position, description, hourly_rate đã tồn tại | PASS: bổ sung phần còn thiếu, chạy lại thành công |
| Checksum V2 khác source | PASS: chủ động dừng với lỗi 1644, không tiếp tục thay đổi bảng nghiệp vụ |

Các bài kiểm tra DB cũ và nâng cấp dở có assertion chạy trong MySQL để kiểm tra:

- Giữ 6 lịch phân ca và 2 bản ghi công ban đầu.
- Có 6 tài khoản sau khi thêm quản lý, không tạo trùng khi chạy lại.
- V2 hoàn tất đúng checksum 998611841, chỉ có một bản ghi V2.
- Lịch sử V2 thất bại ban đầu được lưu trong bảng backup.
- OTP cũ được vô hiệu và ánh xạ về số điện thoại.
- Insert OTP theo các trường backend mới, bỏ qua identifier/email/otp_code, thành công.
- Hai lần nâng cấp được ghi nhận; đơn giá công đã có không bị ghi đè khi chạy lại.
- Đơn giá phân ca có sẵn trong trường hợp nâng cấp dở được giữ nguyên.

Giới hạn: chưa chạy ứng dụng Spring Boot cùng MySQL trong bài kiểm tra này; chưa kiểm tra trên MySQL 9.4, SMTP hay quét QR bằng thiết bị thực. Các kết quả trên xác nhận script với schema/seed được cung cấp, không khẳng định trạng thái live database chưa được truy cập.

## Bổ sung kiểm tra bản hiện tại

Đã thực thi SQL nền/seed + nguyên văn V3–V8 trên MySQL 8.0.46 bằng init-file. PASS các cột/FK bàn giao, chuyển yêu cầu cũ sang peer, cột lưu trữ tài khoản, tâm GPS chưa cấu hình và bảng thưởng CASH/PAYROLL. Giữ đủ users/lịch/công mẫu. Không đồng nghĩa đã kiểm tra Spring Boot JDBC cùng MySQL hoặc MySQL 9.4 của người dùng. Chi tiết RELEASE_VALIDATION.md.
