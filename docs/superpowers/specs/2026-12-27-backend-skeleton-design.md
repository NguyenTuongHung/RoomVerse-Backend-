# Backend Skeleton Design Spec

- **Ngày:** 2026-12-27
- **Trạng thái:** Đã phê duyệt & triển khai

## Mục đích & Phạm vi
- Xây dựng bộ khung REST API Spring Boot tối giản, sạch, dễ bảo trì và mở rộng theo cấu trúc **package-by-feature** (`common/` + `features/`).
- Không triển khai nghiệp vụ, authentication hay entity mẫu trong giai đoạn khung.
- Chỉ cung cấp một endpoint smoke-check `GET /api/v1/health` và cấu trúc lỗi/response thống nhất.

## Ràng buộc
- Git repository độc lập tại `D:\Projects\my-project\backend` (nhánh `main`). Không tạo `.git` tại thư mục cha `D:\Projects\my-project`.
- Java 17 LTS (`C:\Program Files\Java\jdk-17`), Maven Wrapper (`apache-maven-3.9.16`).
- Spring Boot `4.1.1` (cùng nhánh 4.x ổn định hỗ trợ Java 17, dùng starter mô-đun `spring-boot-starter-webmvc`, `spring-boot-starter-webmvc-test`). *Ghi chú: kế hoạch ban đầu ghi 4.2.1; chọn 4.1.1 vì toàn bộ starter đã cache sẵn local để build/test offline ổn định.*
- MySQL `8.0.46`, `spring.jpa.open-in-view: false`, `ddl-auto: validate`, không chứa secret trong Git.

## Kiến trúc & Hợp đồng API
- `ApiResponse<T>(boolean success, T data, ApiError error, Instant timestamp)` với `ApiError(String code, String message)`.
- `GET /api/v1/health` → HTTP `200`, `data: { status: "UP", service: "backend" }`.
- `AppException` & `GlobalExceptionHandler` chuẩn hóa lỗi `AppException`, `MethodArgumentNotValidException` (`VALIDATION_ERROR`, `400`), và lỗi không mong đợi (`INTERNAL_ERROR`, `500`, không lộ chi tiết nội bộ).
- `CorsConfig` đọc `app.cors.allowed-origins` (`CORS_ALLOWED_ORIGINS`).
- `application-test.yml` tách khỏi MySQL local bằng cách exclude autoconfigure DataSource/JPA khi chưa có DB test thực (sẽ thay bằng Testcontainers hoặc H2 khi thêm repository test).
