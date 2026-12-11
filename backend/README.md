# Backend Spring Boot

Làm theo README.md ở thư mục gốc để import đúng SQL và tạo cấu hình local.

- JDK 17 hoặc 21, MySQL 8.x; port 8080.
- Entry point: com.example.project_back.ProjectBackApplication.
- Chạy: `mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local`.
- Kiểm tra: `mvnw.cmd verify` (tests dùng H2).
- Swagger: http://localhost:8080/swagger-ui/index.html.

V1/V2 trong src/main/resources/db/migration là các migration cần thiết để Flyway kiểm tra database. Giữ nguyên nội dung hai file này.
