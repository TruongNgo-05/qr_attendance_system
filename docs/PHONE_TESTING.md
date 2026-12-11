# Kiểm tra trên điện thoại

1. Backend và frontend chạy bình thường, DB đã nâng cấp, admin đã lưu tâm quán.
2. Dùng địa chỉ HTTPS để mở frontend trên điện thoại. Có thể triển khai frontend HTTPS hoặc dùng đường hầm HTTPS tới máy phát triển. Localhost chỉ áp dụng cho chính thiết bị đang chạy ứng dụng; localhost trên điện thoại không phải máy tính của bạn.
3. Nếu dùng frontend HTTPS với backend riêng: đặt VITE_API_URL trỏ API HTTPS và đặt CORS_ORIGINS của backend gồm origin frontend, rồi khởi động lại. Không dùng mixed content HTTPS → HTTP.
4. Nếu dùng Vite proxy qua tên miền đường hầm: thêm hostname cụ thể vào VITE_ALLOWED_HOSTS trong frontend/.env.local; không đặt URL có https:// ở biến này. CORS_ORIGINS ở backend phải chứa origin HTTPS đó. Giữ VITE_API_URL=/api.
5. Cho phép Camera và Vị trí chính xác. Đứng tại quán, gần tâm đã lưu, bấm nút QR giữa thanh dưới. Xác nhận sau khi quét sẽ lấy GPS mới; sai số >5m sẽ bị từ chối.
6. Kiểm tra trong/ngoài vùng, từ chối quyền GPS, ca qua đêm, bàn giao giữa ca và QR đã bị admin thay. Không coi kết quả định vị của máy tính là bằng chứng về GPS điện thoại.

Google Maps xem trước/link lấy tọa độ không cần key. Chọn điểm bằng cách bấm trực tiếp bản đồ trong ứng dụng cần VITE_GOOGLE_MAPS_API_KEY hợp lệ với Maps JavaScript API. Key trình duyệt phải được giới hạn referrer; key Gemini chỉ đặt ở backend.
