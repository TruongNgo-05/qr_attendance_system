# Coffee Shift — bản đầy đủ Backend / Frontend / MySQL

Hai vai trò: **ADMIN quản trị quán** và **EMPLOYEE chấm công**. Giao diện nhân viên dành cho điện thoại, nút Quét QR lớn ở giữa thanh dưới như mini app. Đây là web React, chưa phát hành trên nền tảng Zalo Mini App.

## Cập nhật 18/11/2026 — chủ quán và báo cáo tháng

- Chủ quán (ADMIN) chỉ quản trị: không phân ca cho chủ quán, không chấm công, không nhận thưởng hoặc tính lương. Hồ sơ chủ quán không có ô nhập lương; API lưu đơn giá bằng 0 và loại ADMIN khỏi báo cáo, kể cả khi có công cũ.
- Giao diện báo cáo thích ứng màn hình web và điện thoại: bộ lọc xếp dọc trên màn hình nhỏ, nút xuất lớn, bảng cuộn ngang trong vùng riêng.
- Vào **Báo cáo chấm công → Theo tháng**, chọn tháng và tất cả hoặc một nhân viên, bấm **Xuất Excel chi tiết tháng**. File gồm bảng tổng hợp, một sheet NV_<id> cho mỗi nhân viên và sổ thưởng. Mỗi sheet nhân viên có đủ 28/29/30/31 ngày thực tế của tháng, kể cả ngày không có công.
- Một ngày nhiều ca được hiển thị cùng dòng; công chưa ra ca không tính lương. Lương theo đơn giá/hệ số đã chốt của ca; CASH đã chi từ két không cộng lại vào lương. PAYROLL cộng theo tháng đã chọn.
- Nhân viên đã lưu trữ vẫn có báo cáo lịch sử. Bản cập nhật này không thay cấu trúc DB: giữ nguyên dữ liệu và application-local.yml, không import lại SQL khi nâng cấp từ bản V8 đang chạy.

## 1. Chạy trên Windows

Cần JDK 17/21, Node.js 22, MySQL 8.x và MySQL Workbench. Không cần Docker hoặc cài Maven riêng; backend có Maven Wrapper. Lần đầu cần Internet tải thư viện.

1. Giải nén toàn bộ ZIP vào thư mục riêng.
2. Chọn SQL theo tình trạng bên dưới.
3. Nhấp `01_SETUP_LOCAL.cmd`, nhập tài khoản MySQL. Script sinh ba secret riêng, bật OTP thử nghiệm và tạo cấu hình local.
4. Nhấp `START_ALL.cmd`. Đợi backend báo Started, mở http://localhost:5173.
5. Đăng nhập Admin, vào **Cài đặt quán** và lưu tâm GPS trước khi nhân viên chấm công.

Có thể chạy riêng `02_START_BACKEND.cmd` và `03_START_FRONTEND.cmd`.

### Chọn đúng database

| Tình trạng | Cách thực hiện |
|---|---|
| Cài mới, database chưa tồn tại hoặc trống | Chạy toàn bộ `coffee_shop_db.sql`, sau đó chạy backend. Flyway tự hoàn tất các migration V3–V8. |
| DB đã có V2/V3/V4 hoặc bản mới hơn chạy thành công | Giữ DB, cập nhật source rồi chạy backend; Flyway tự chạy các version còn thiếu. Không import lại SQL tạo mới. |
| DB rất cũ hoặc V2 đang báo failed | Backup, dừng backend, chạy `database/upgrade_existing_database.sql`. Chỉ khi UPGRADE_OK mới chạy backend mới. Script sửa V1/V2 sẽ dừng nếu DB đã có version mới hơn. |

Giữ `backend/src/main/resources/application-local.yml` hiện có khi cập nhật. Giữ nguyên QR_SECRET để mã QR đã in không đổi khi khởi động lại. Không sửa/xóa migration V1–V8 đã áp dụng. `database/verify_database.sql` giúp kiểm tra phiên bản và cấu trúc.

### IntelliJ / terminal

Mở `backend/pom.xml`, chọn JDK 17/21, Active profiles = `local`, chạy `com.example.project_back.ProjectBackApplication`. Hoặc thêm program argument `--spring.profiles.active=local`.

```powershell
cd backend
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local
```

Terminal khác:

```powershell
cd frontend
npm ci
npm run dev
```

Mặc định: MySQL localhost:3306, database coffee_shift_db, backend 8080, frontend 5173. Nếu đã có biến môi trường DB_URL/SPRING_DATASOURCE_*, kiểm tra chúng khi cấu hình local không được áp dụng.

## 2. Tài khoản thử nghiệm

| Vai trò | SĐT | Email |
|---|---|---|
| Admin | 0901234567 | admin@coffeeshop.vn |
| Nhân viên | 0912345678 | an.nguyen@coffeeshop.vn |

Nhập SĐT hoặc email → Gửi OTP → nhập mã hiện trên màn hình khi coffee.dev-otp=true. Không có mật khẩu hoặc OTP cố định. Khi dùng thật, đặt dev-otp=false, cấu hình SMTP và thay email mẫu bằng email nhân viên nhận được thư.

Migration V4 chuyển tài khoản MANAGER cũ sang EMPLOYEE, giữ tài khoản/lịch/công. Không còn lựa chọn vai trò Quản lý hoặc vị trí/nhiệm vụ Pha chế/Thu ngân/Phục vụ trong form hay hồ sơ. Nhân viên tự phân việc trong ca.

## 3. QR cố định và GPS 5m

- Một QR cố định tại quán cho mọi ca; admin được **Thay mã QR mới**, **In QR** A4 hoặc tải SVG. Thay QR làm mã cũ hết hiệu lực.
- Nhân viên đăng nhập rồi bấm **Quét QR ở giữa thanh dưới** để mở camera. SĐT điền theo tài khoản hiện tại.
- Vào ca, ra ca và nhận bàn giao đều kiểm tra tọa độ tại backend. Ngoài bán kính 5m: **Bạn đang ngoài vùng chấm công**, không ghi công.
- Nếu GPS báo sai số lớn hơn 5m, hệ thống báo chưa đủ chính xác và yêu cầu thử lại. Không nới bán kính khi GPS kém.
- Admin phải lưu tâm quán trước. Chưa cấu hình tâm thì hệ thống không cho chấm công.

### Lấy tâm quán từ Google Maps

Vào **Admin → Cài đặt quán → Địa điểm quán trên Google Maps**:

1. Nhập tên/địa chỉ rồi bấm Mở Google Maps.
2. Chọn đúng điểm nhân viên đứng quét, sao chép tọa độ hoặc link đầy đủ có tọa độ, dán vào ô Link hoặc tọa độ → Chọn điểm.
3. Kiểm tra bản đồ xem trước, bấm Lưu địa điểm quán.

Chấp nhận tọa độ dạng `21.0285, 105.8542` và link Google Maps đầy đủ chứa `!3d...!4d...`, `@lat,lng` hoặc query tọa độ. Link rút gọn maps.app.goo.gl cần mở ra trên Google Maps rồi lấy tọa độ/link đầy đủ. Có nút Lấy GPS tại vị trí đang đứng, nhưng cần kiểm tra sai số trước khi dùng làm tâm.

Muốn bấm trực tiếp trên bản đồ tương tác trong ứng dụng: thêm `VITE_GOOGLE_MAPS_API_KEY` vào `frontend/.env.local`, bật Google Maps JavaScript API cho key và giới hạn HTTP referrer theo tên miền. Không có key vẫn dùng được luồng Google Maps → dán tọa độ/link → xem trước → lưu tâm. Khóa Maps phía trình duyệt khác với khóa Gemini phía backend.

### Điện thoại và độ chính xác

Camera/GPS cần HTTPS hoặc localhost, quyền vị trí chính xác và thiết bị lấy được sai số ≤5m. HTTP qua IP LAN thường không đủ điều kiện cấp quyền. Khi dùng tên miền HTTPS, cấu hình CORS_ORIGINS của backend và URL API/proxy phù hợp; xem docs/PHONE_TESTING.md.

Tọa độ và accuracy do trình duyệt cung cấp. Bán kính 5m không có nghĩa mọi điện thoại sẽ đo chính xác 5m trong nhà và không phải giải pháp chống giả lập GPS. Cần kiểm tra thực tế tại vị trí quầy.

## 4. Đăng ký ca tuần sau

Nhân viên chọn Đăng ký tuần, đánh dấu ca rảnh từ Thứ Hai đến Chủ Nhật của tuần sau; chọn lại để hủy. API chặn đăng ký tuần hiện tại hoặc xa hơn, không cho đăng ký hộ người khác.

00:00 Thứ Hai theo Asia/Ho_Chi_Minh: dọn đăng ký của các tuần đã kết thúc, mở tuần đăng ký tiếp theo. Có dọn khi backend khởi động lại và trước khi đọc danh sách. Lịch đã phân, chấm công và lương được giữ để đối soát; chỉ xóa đăng ký rảnh cũ.

Admin mở Phân ca theo tuần, chuyển tới tuần sau, xem danh sách đăng ký rồi bấm Xếp ca để điền sẵn thông tin.

## 5. Xếp ca ngẫu nhiên cân bằng

Nút Xếp ca ngẫu nhiên nằm cạnh Xếp ca nhanh:

- Chọn nhóm nhân viên, mặc định tôn trọng ca đã đăng ký rảnh.
- Lấp ca có ít người rảnh trước; chọn người đang có ít ca nhất trong tuần, nếu bằng nhau chọn người ít giờ hơn, vẫn bằng nhau mới bốc ngẫu nhiên.
- Kiểm tra trùng giờ, gồm ca qua đêm. Tính cả số ca/giờ đã xếp để cân bằng.
- Có thể bỏ chọn chỉ xếp ca đã đăng ký nếu admin muốn chủ động phân ca ngoài đăng ký.
- Mặc định giữ lịch đang có. Nếu chọn xếp lại, chỉ hủy ca tương lai chưa bắt đầu của nhóm đã chọn; không đụng ca của nhóm khác hoặc ca đã làm.
- Trả bảng số ca/giờ từng người và các ca thiếu nhân sự. Khi mọi người rảnh khác nhau, không thể bảo đảm số ca bằng tuyệt đối.

## 6. Đổi ca, làm thay và nửa ca còn lại

Nhân viên vào Đổi/Làm thay để gửi yêu cầu cho đồng nghiệp; người nhận đồng ý/từ chối, **không qua admin**.

- Đổi hai ca tương lai: cập nhật hai lịch ngay khi người nhận đồng ý, nếu không trùng giờ.
- Làm thay toàn ca tương lai: chuyển ca sang người nhận sau khi đồng ý.
- Đang làm nhưng bận: chọn Nhờ làm tiếp phần ca đang làm. Sau khi đồng nghiệp đồng ý, người nhờ tiếp tục được tính công cho tới khi người nhận **quét QR + GPS tại quán và xác nhận nhận bàn giao**.

Lúc bàn giao, backend dùng cùng một thời điểm để chốt công A và mở công B; tạo phần lịch mới cho B, giữ công/đơn giá của A và dùng đơn giá của B cho phần còn lại. Không phạt về sớm cho phần bàn giao hợp lệ. Chặn người nhận đang trong ca khác, trùng giờ, ca đã kết thúc hoặc A đã ra ca. Gửi lại cùng lượt nhận ca không tạo trùng công.

Những yêu cầu cũ đang chờ admin được V6 trả về chờ người nhận xác nhận lại để kiểm tra xung đột theo quy trình mới. Thông báo nội bộ cập nhật khi mở ứng dụng và mỗi 15 giây; không gửi tin Zalo/SMS ngoài hệ thống.

## 7. Thưởng tiền trong Giám sát chấm công

Admin bấm Thưởng tiền tại dòng công của nhân viên, nhập số tiền/lý do (ví dụ Đông khách), chọn:

| Cách thưởng | Ghi nhận |
|---|---|
| Lấy trong két | Xác nhận đã trả ngay; ghi chi thưởng từ doanh thu/két; không cộng lại vào lương. |
| Cộng vào lương tháng | Ghi thưởng vào kỳ lương đã chọn, chưa ghi chi từ két. |

Sổ thưởng lưu người được thưởng, ca, số tiền, loại, tháng, lý do và admin thực hiện. Có mã chống gửi lặp để tránh cộng hai lần khi bấm lại sau lỗi mạng. Nhân viên nhận thông báo trong ứng dụng.

Bảng lương/CSV tách phụ cấp, thưởng vào lương và thưởng đã chi từ két. Thưởng lương chỉ cộng vào kỳ trọn tháng đã chọn, không nhân lại theo giờ. Khoản CASH không cộng vào thực nhận cuối tháng. Hệ thống ghi sổ chi thưởng; chưa kết nối doanh thu bán hàng/POS bên ngoài để tự trừ số dư két thực tế.

## 8. Xóa tài khoản

Admin có nút Xóa trong quản lý nhân viên. Tài khoản bị loại khỏi danh sách và không đăng nhập được, token cũ cũng bị chặn. Không tự xóa mình hoặc xóa nhân viên đang có công mở; cần chốt công trước.

Xóa tài khoản là lưu trữ hồ sơ bằng deleted_at để giữ liên kết công/lương. SĐT/email của hồ sơ lưu trữ vẫn được giữ, chưa cho tạo tài khoản khác dùng lại cùng định danh.

## 9. Import ảnh bằng Gemini thật

Bản này gọi Gemini từ **backend**, không còn nút OCR giả hoặc tự dùng lịch mẫu.

1. Tạo API key tại [Google AI Studio](https://aistudio.google.com/apikey).
2. Đặt biến môi trường backend trong IntelliJ/terminal: `GEMINI_API_KEY=khóa_của_bạn`. Có thể đặt thêm `GEMINI_MODEL`, mặc định `gemini-3.8-flash`.
3. Khởi động lại backend. Mở Import lịch bằng AI, tải ảnh PNG/JPEG/WEBP ≤5MB từ Google Sheets/Excel/ảnh chụp.
4. Nhận diện → kiểm tra/sửa nhân viên, ca, ngày hoặc bỏ dòng sai → Xác nhận lưu.

Nếu tên mờ hoặc không khớp danh sách, ID để trống bắt buộc admin chọn lại. Bước đọc ảnh không ghi lịch. Bước lưu dùng cùng kiểm tra trùng/ca quá khứ như phân ca thủ công, chạy trong transaction.

Không đặt GEMINI_API_KEY vào React/VITE_*, Git hoặc chia sẻ trong chat. Không có key thì giao diện báo chưa cấu hình và không gọi Gemini. API key/quota/model khả dụng phụ thuộc tài khoản Google của bạn. Nhận file ảnh bảng tính, không đọc trực tiếp file .xlsx hoặc quyền riêng tư Google Sheets.

Đã kiểm tra luồng API và UI bằng Gemini mô phỏng; chưa gọi Gemini thật vì không có API key của bạn. Tài liệu: [Image understanding](https://ai.google.dev/gemini-api/docs/image-understanding), [Structured outputs](https://ai.google.dev/gemini-api/docs/generate-content/structured-output).

## Kiểm tra và thư mục

- backend/: Spring Boot, Maven Wrapper, tests, migration V1–V8.
- frontend/: React/Vite, package-lock, tests giao diện.
- database/: SQL nâng cấp DB rất cũ, kiểm tra DB, checksum migration.
- docs/API.md, docs/RELEASE_VALIDATION.md, docs/DATABASE_VALIDATION.md: API, kết quả kiểm tra và giới hạn.

Không đóng gói node_modules, target, dist hay cấu hình chứa mật khẩu/secret local. Xem RELEASE_VALIDATION.md để phân biệt kiểm thử H2/JSDOM/MySQL DDL với thử GPS/camera/Gemini thực tế.
