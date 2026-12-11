# Kết quả kiểm tra — 18/11/2026

| Kiểm tra | Kết quả |
|---|---|
| Backend JDK 17 | 64 tests PASS, 0 failures/errors/skipped; package Spring Boot JAR PASS. Lần verify offline dừng ở dependency đóng gói chưa có cache; package online sau đó thành công |
| npm test | PASS; 17 tests, gồm 12 luồng UI trong JSDOM và 5 hợp đồng DTO |
| Vite production build | PASS |
| Rà soát binding JS/JSX | PASS; không còn component/biến chưa khai báo |
| MySQL 8.0.46 SQL nền + V3–V8 | PASS trong initialize/init-file, không mở cổng mạng |
| Gemini thật | Chưa gọi, không có API key người dùng; test dùng Gemini mock |
| GPS/camera/Google Maps API/máy in thật | Chưa kiểm tra thiết bị hoặc dịch vụ thật |
| Windows scripts / MySQL 9.4 | Chưa thực thi trực tiếp trên máy người dùng |

## Backend

H2/MockMvc kiểm tra OTP/JWT/phân quyền, khóa/xóa tài khoản và token cũ, hai vai trò, đăng ký chỉ tuần sau, chống giả userId/đọc đăng ký người khác, dọn tuần nhưng giữ công, ca trùng/qua đêm, QR cố định/đổi QR, GPS trong/ngoài 5m và độ chính xác, GPS khi ra ca/bàn giao, peer đổi/làm thay không qua admin, người nhận đúng quyền, chặn xung đột lúc nhận, chốt A/mở B cùng thời điểm, đơn giá riêng, gửi lại không trùng công, bàn giao qua đêm, chi thưởng CASH không cộng lương, thưởng PAYROLL đúng tháng, chống gửi lặp và không cộng thưởng hai lần khi điều chỉnh phụ cấp, xếp ngẫu nhiên chỉ nhóm đã chọn và cân bằng khi có cùng khả năng đi làm, không reset nhóm khác, AI thiếu key/ID lạ/ngày sai và preview không tự ghi lịch.

## Frontend

JSDOM + API/camera mock: nút QR trung tâm → gửi GPS; nhận bàn giao từ đồng nghiệp → QR, không gọi admin approve; thưởng CASH/PAYROLL đúng payload; chọn nhóm xếp ngẫu nhiên; đọc điểm Google Maps từ link và lưu tọa độ; xóa tài khoản có xác nhận và cập nhật danh sách; AI yêu cầu đối chiếu dòng chưa rõ trước khi lưu; màn hình đăng nhập hiển thị đúng.

Các kiểm tra UI không phải chạy trình duyệt/máy ảnh/GPS thật. Chromium không khởi động được trong môi trường này; không suy diễn kết quả JSDOM thành đã nghiệm thu camera/định vị trên điện thoại.

## MySQL

Thực thi SQL tạo nền/seed rồi chạy nguyên văn V3–V8 trên MySQL Community 8.0.46. Assertions xác nhận giữ 6 users/6 lịch/2 công mẫu, không còn MANAGER, không còn yêu cầu chờ admin, đủ ba FK bàn giao, có deleted_at, tâm GPS ban đầu trống để không tự chấm công, và ledger tách 50.000 CASH/100.000 PAYROLL. Không chạy Spring Boot qua JDBC tới MySQL trong bài kiểm tra init-file này. Xem DATABASE_VALIDATION.md về recovery V1/V2 đã kiểm tra trước đó.

Không gửi email thật, không gọi Gemini thật, không thay dữ liệu trên máy người dùng. Cần nghiệm thu ở quán bằng điện thoại HTTPS trước khi dùng chấm công thực tế.

## Bản chủ quán / Excel tháng

Backend kiểm tra đủ 28/29/30/31 ngày, chọn riêng nhân viên, text bắt đầu bằng dấu = và SĐT giữ số 0; lương nhiều ca theo đơn giá/hệ số thực tế; công mở không trả lương; CASH không cộng lại; PAYROLL và phụ cấp/khấu trừ đúng tổng. Kiểm tra owner có công lịch sử vẫn không vào báo cáo, không có sheet, không được điều chỉnh lương/nhận thưởng/phân ca/chấm công; tạo ADMIN luôn lưu đơn giá 0. API xuất yêu cầu ADMIN.

Frontend kiểm tra đổi tháng làm tải đúng kỳ, chọn nhân viên và payload xuất đúng, chủ quán không có trong bộ lọc, ADMIN không vào màn nhân viên và form chủ quán không nhập lương. Giao diện báo cáo dùng bố cục responsive; chưa nghiệm thu trên thiết bị di động thật.

MySQL DDL nói trên là kết quả kiểm tra của bản trước. Bản này giữ nguyên byte các migration V1–V8, không chạy thêm kiểm tra JDBC MySQL. Bộ kiểm thử backend dùng H2/MockMvc.
