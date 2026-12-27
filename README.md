# Backend — Spring Boot Skeleton

Bộ khung khởi tạo **Spring Boot 4.1.1** (Java 17 LTS, Maven Wrapper, Spring Data JPA, MySQL 8.0), tổ chức theo mô hình **package-by-feature** (`common/` + `features/`).

> Repository này độc lập hoàn toàn với `../frontend`. Thư mục cha `D:\Projects\my-project` không chứa `.git`.

## 1. Yêu cầu môi trường

- **JDK 17 LTS** (ví dụ: `C:\Program Files\Java\jdk-17`).
- **MySQL Server 8.0** (chỉ bắt buộc khi chạy profile `dev`; các unit/slice test chạy bằng profile `test` không cần MySQL).
- **Maven**: Không bắt buộc cài global — dùng sẵn **Maven Wrapper (`.\mvnw.cmd`)** với `apache-maven-3.9.16`.

Thiết lập `JAVA_HOME` tạm thời cho phiên PowerShell hiện tại:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
.\mvnw.cmd -version
```

*(Khuyến nghị đặt biến môi trường `JAVA_HOME` cố định trong Windows Environment Variables để không phải nhập lại.)*

## 2. Cấu trúc thư mục

```text
backend/
├── .mvn/wrapper/                # Cấu hình Maven Wrapper (apache-maven-3.9.16)
├── docs/superpowers/            # Tài liệu thiết kế (specs) và kế hoạch (plans)
├── src/
│   ├── main/
│   │   ├── java/com/example/app/
│   │   │   ├── Application.java
│   │   │   ├── common/
│   │   │   │   ├── config/      # CorsConfig
│   │   │   │   ├── exception/   # AppException, GlobalExceptionHandler
│   │   │   │   ├── health/      # HealthController (GET /api/v1/health)
│   │   │   │   └── response/    # ApiResponse, ApiError
│   │   │   └── features/        # Thêm package mới theo từng tính năng nghiệp vụ
│   │   └── resources/
│   │       ├── application.yml       # Cấu hình chung (open-in-view: false, ddl-auto: validate)
│   │       ├── application-dev.yml   # Cấu hình dev local (tự nạp .env nếu có)
│   │       └── application-test.yml  # Cấu hình test tách biệt khỏi MySQL local
│   └── test/java/com/example/app/    # Unit/slice test (@WebMvcTest)
├── .env.example                 # Mẫu biến môi trường (copy thành .env)
├── mvnw / mvnw.cmd
└── pom.xml
```

## 3. Biến môi trường

Copy `.env.example` thành `.env` (file `.env` đã nằm trong `.gitignore`, **không** commit mật khẩu lên Git):

| Biến | Mặc định (`dev`) | Ý nghĩa |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | `dev` | Profile đang chạy (`dev`, `test`, `prod`). |
| `SERVER_PORT` | `8080` | Cổng HTTP của server. |
| `DB_URL` | `jdbc:mysql://localhost:3306/my_project_dev?...` | JDBC URL kết nối MySQL (UTF-8, `Asia/Ho_Chi_Minh`). |
| `DB_USERNAME` | `root` | Tên đăng nhập MySQL. |
| `DB_PASSWORD` | *(rỗng)* | Mật khẩu MySQL local. |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Danh sách origin Frontend được phép gọi API (cách nhau dấu phẩy). |

Tạo database local trước khi chạy profile `dev`:

```sql
CREATE DATABASE IF NOT EXISTS my_project_dev
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

## 4. Lệnh thường dùng (PowerShell)

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"

# Chạy kiểm thử (không cần MySQL)
.\mvnw.cmd test

# Đóng gói file JAR
.\mvnw.cmd clean test package

# Chạy server ở chế độ dev (cần MySQL đang bật và DB my_project_dev)
.\mvnw.cmd spring-boot:run
```

Endpoint smoke-check: `GET http://localhost:8080/api/v1/health`

```json
{
  "success": true,
  "data": { "status": "UP", "service": "backend" },
  "error": null,
  "timestamp": "2026-12-27T17:00:00Z"
}
```

## 5. Quy tắc đặt tên & Lưu ý Spring Boot 4

- **Spring Boot 4.x modular starters**: dùng `spring-boot-starter-webmvc` và `spring-boot-starter-webmvc-test` (thay cho `spring-boot-starter-web` cũ), `@WebMvcTest` nằm ở `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`, Jackson 3 dùng package `tools.jackson.*`.
- **Package**: chữ thường (`com.example.app.features.<feature>`).
- **Class / Record**: `PascalCase` (`OrderController`, `OrderService`, `CreateOrderRequest`).
- **REST Endpoint**: danh từ số nhiều, `kebab-case`, có prefix `/api/v1/...`.
- **Commit message**: Conventional Commits (`feat:`, `fix:`, `chore:`, `docs:`, `test:`).
