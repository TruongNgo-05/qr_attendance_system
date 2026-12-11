# REST API theo source hiện tại

Base URL `/api`. JWT: `Authorization: Bearer <accessToken>`. Response `{success,message,data,timestamp}`; Axios frontend tự lấy data. Hai role ADMIN/EMPLOYEE. Các API ghi quản trị yêu cầu ADMIN.

| Chức năng | Endpoint | Ghi chú |
|---|---|---|
| OTP | POST /auth/request-otp `{identifier}` | SĐT hoặc email |
| Xác nhận OTP | POST /auth/verify-otp `{identifier,otpCode}` | Trả JWT và user |
| Phiên | GET /auth/me | Kiểm tra tài khoản hiện tại, không giữ quyền cũ từ JWT |
| Nhân viên | GET /users; GET /users/{id} | Không xuất position; ẩn lương/email người khác đối với nhân viên |
| Quản trị hồ sơ | POST /users; PUT /users/{id}; DELETE /users/{id} | ADMIN; xóa lưu trữ bằng deleted_at, giữ lịch sử, không xóa công đang mở |
| Mẫu ca | GET /shifts; POST /shifts; PUT /shifts/{id}; DELETE /shifts/{id} | Đọc JWT; ghi ADMIN |
| Lịch | GET /schedules?fromDate=...&toDate=...&userId=... | YYYY-MM-DD |
| Phân ca | POST /schedules `{userId,shiftTemplateId,workDate,note}` | ADMIN; kiểm tra trùng, gồm ca đêm |
| Xếp ngẫu nhiên | POST /schedules/auto-assign `{weekDates,employeeIds,registeredOnly,resetExisting}` | ADMIN; chỉ nhóm được chọn; số ca → số giờ → ngẫu nhiên khi bằng nhau |
| Import bulk | POST /schedules/bulk-apply `{weekDates,schedulesToSave,clearExisting}` | ADMIN; mỗi dòng `{userId,shiftDate,shiftTemplateId,note}` |
| Tuần đăng ký | GET /shift-registrations/window | Trả weekStart/weekEnd tuần sau, timezone/serverToday/closesAt |
| Đăng ký | GET/POST /shift-registrations; POST /shift-registrations/toggle; DELETE /shift-registrations/{id} | Nhân viên chỉ xem/đăng ký/hủy của mình trong tuần sau |
| QR quán | GET /attendances/qr | ADMIN; token cố định, expiresAt=null |
| Thay QR | POST /attendances/qr/rotate | ADMIN; mã cũ bị vô hiệu |
| GPS quán | GET /attendance-location; PUT /attendance-location `{latitude,longitude}` | Ghi ADMIN, bán kính cố định 5m |
| Chấm công | POST /attendances/check-in | `{shiftAssignmentId,qrCode,latitude,longitude,accuracyMeters,note?}` |
| Ra ca | POST /attendances/check-out | `{attendanceId,qrCode,latitude,longitude,accuracyMeters,note?}` |
| Công | GET /attendances; GET /attendances/active | Nhân viên chỉ xem công của mình |
| Chỉnh công | POST /attendances/{id}/adjustments | ADMIN, có lý do |
| Đổi ca | POST /shift-exchanges | `{requesterShiftId,targetUserId,targetShiftId,reason}` |
| Phản hồi đổi | PUT /shift-exchanges/{id}/respond `{accept,responseNote}` | Chỉ người nhận; đồng ý thực thi hoán đổi nếu hợp lệ |
| Làm thay toàn ca | POST /shift-exchanges/replacements | `{shiftAssignmentId,replacementUserId,reason}` |
| Phản hồi làm thay | PUT /shift-exchanges/replacements/{id}/respond | Chỉ người nhận; không qua admin |
| Yêu cầu của tôi | GET /shift-exchanges/my; GET /shift-exchanges/my-replacements | Gửi và nhận |
| Bàn giao giữa ca | POST /handovers `{replacementUserId,reason}` | Người nhờ phải đang trong ca |
| Bàn giao của tôi | GET /handovers | Subset yêu cầu làm thay có handover=true |
| Nhận phần còn lại | POST /handovers/{id}/finish `{qrCode,latitude,longitude,accuracyMeters}` | Chỉ người nhận đã đồng ý; chốt A/mở B cùng thời điểm, chống gửi lặp |
| Thưởng | GET/POST /attendance-bonuses | POST ADMIN; GET nhân viên chỉ thấy của mình |
| Lương | GET /payroll?from=...&to=...; GET /payroll/export | Theo quyền; thưởng lương tính ở kỳ trọn tháng |
| Điều chỉnh lương | PUT /payroll/adjustment | ADMIN; allowance là phụ cấp thủ công, không gửi lại tổng đã gồm thưởng |
| Chi thưởng ngày | GET /reports/daily?date=... | ADMIN, có cashBonusExpense |
| Thông báo | GET /notifications; PATCH /notifications/{id}/read | Chủ tài khoản; frontend poll 15s |
| AI cấu hình | GET /ai-schedules/config | ADMIN, chỉ configured/model, không trả API key |
| AI nhận diện | POST /ai-schedules/parse `{imageBase64,weekStart}` | ADMIN, ảnh data URI PNG/JPEG/WEBP ≤5MB; không ghi lịch |
| AI áp dụng | POST /ai-schedules/apply | ADMIN, dùng DTO bulk sau khi đối chiếu |

## Nhân viên

Create `{fullName,phone,email,role,hourlyRate}`. Role chỉ ADMIN/EMPLOYEE. Không có vị trí/nhiệm vụ. Nhân viên trong ca không được xóa; chốt công trước. SĐT/email của hồ sơ lưu trữ vẫn giữ unique.

## GPS và bàn giao

Tọa độ decimal degree; accuracyMeters >0 và ≤5. Backend tính khoảng cách Haversine đến tâm đã lưu; >5m báo đúng `Bạn đang ngoài vùng chấm công`. Chưa cấu hình tâm hoặc không có GPS hợp lệ đều không ghi công.

Yêu cầu đổi/làm thay đi PENDING_PARTNER → APPROVED hoặc REJECTED_PARTNER; không cần PENDING_ADMIN. Endpoint admin approve cũ trả 403 để không thể đồng ý hộ đồng nghiệp. Với bàn giao giữa ca, APPROVED là đồng nghiệp đã đồng ý, chưa có công mới; completedAt chỉ có sau khi nhận QR thành công.

## Thưởng hai hình thức

POST `/attendance-bonuses`:

- attendanceId: ca được thưởng; amount: số nguyên VNĐ >0, tối đa 100 triệu.
- paymentMode: CASH hoặc PAYROLL.
- payrollMonth: YYYY-MM-01 cho PAYROLL; null cho CASH.
- reason: lý do 1–500 ký tự.
- requestKey: chuỗi duy nhất ≤64 ký tự, giữ nguyên khi gửi lại cùng khoản thưởng.

CASH đã chi từ két, không cộng lương. PAYROLL cộng vào tháng đã chọn. Response lương có manualAllowance, monthlyBonus, cashBonusPaid; allowance = manualAllowance + monthlyBonus. totalSalary không cộng cashBonusPaid.

## Dọn tuần

Chỉ xóa shift_registrations có shift_date trước Thứ Hai của tuần hiện tại; chạy 00:00 Thứ Hai Asia/Ho_Chi_Minh, startup và khi đọc danh sách. Không xóa shift_assignments/attendances.

## AI

GEMINI_API_KEY/GEMINI_MODEL chỉ đặt ở backend. Parse trả rows `{shiftDate,userId,shiftTemplateId,sourceText}` và warnings; ID không khớp được trả null, admin phải chọn lại. Apply kiểm tra ca đã bắt đầu, trùng giờ, người/ca đã khóa và chạy transaction. Không tự dùng lịch mẫu khi Gemini lỗi.

## Báo cáo tháng Excel và chủ quán (18/11/2026)

`GET /api/reports/monthly/export?month=2026-11` xuất tất cả nhân viên; thêm `&userId=3` để xuất riêng. Chỉ ADMIN, xác thực Bearer JWT. Response XLSX với Content-Disposition tải file; month bắt buộc định dạng YYYY-MM. Sheet nhân viên đủ số ngày thực tế của tháng. Chọn userId là chủ quán hoặc ID không tồn tại trả 400; EMPLOYEE gọi API này trả 403.

Chỉ EMPLOYEE được phân ca, check-in/check-out, đổi ca/bàn giao và nhận thưởng. ADMIN không có lương; tạo/sửa ADMIN tự đặt hourlyRate=0. Payroll và workbook luôn lọc role EMPLOYEE, kể cả dữ liệu công cũ của ADMIN. Không cần migration mới.
