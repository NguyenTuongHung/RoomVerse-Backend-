# RoomVerse Backend

Backend API cho dự án **RoomVerse** (nền tảng thương mại điện tử nội thất kết hợp thiết kế phòng 3D), xây dựng bằng **Spring Boot 4.1.1**, Java 17 LTS, Maven Wrapper, Spring Data JPA, Hibernate và MySQL 8.0, tổ chức theo mô hình **package-by-feature** (`common/` + `features/`).

> Repository này độc lập hoàn toàn với `../frontend`.

## 1. Công cụ & Môi trường

- **JDK 17 LTS** (ví dụ: `C:\Program Files\Java\jdk-17`).
- **MySQL Server 8.0** (bắt buộc khi chạy profile `dev`; unit/slice test chạy với profile `test` không cần MySQL).
- **Maven**: Dùng sẵn **Maven Wrapper (`.\mvnw.cmd`)** (`apache-maven-3.9.16`), không bắt buộc cài Maven global.
- **Công nghệ chính**: Spring Boot 4.1.1, Spring Data JPA, Hibernate, Spring Security / JWT.

Thiết lập `JAVA_HOME` tạm thời cho phiên PowerShell hiện tại:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
.\mvnw.cmd -version
```

*(Khuyến nghị đặt biến môi trường `JAVA_HOME` cố định trong Windows Environment Variables.)*

## 2. Cấu trúc thư mục hiện tại

```text
backend/
├── .mvn/wrapper/                # Cấu hình Maven Wrapper (apache-maven-3.9.16)
├── docs/superpowers/specs/      # Tài liệu thiết kế ERD, Auth, Catalog, 3D
├── src/
│   ├── main/
│   │   ├── java/com/example/app/
│   │   │   ├── Application.java
│   │   │   ├── common/
│   │   │   │   ├── config/      # CorsConfig
│   │   │   │   ├── exception/   # AppException, GlobalExceptionHandler
│   │   │   │   ├── health/      # HealthController (GET /api/v1/health)
│   │   │   │   └── response/    # ApiResponse, ApiError
│   │   │   └── features/
│   │   │       ├── auth/        # Đăng nhập, đăng ký, JWT, phân quyền
│   │   │       ├── catalog/     # Danh mục, sản phẩm, biến thể, tồn kho
│   │   │       └── blueprint/   # Bản vẽ phòng 3D & tọa độ vật phẩm
│   │   └── resources/
│   │       ├── application.yml        # Cấu hình chung (open-in-view: false, ddl-auto: validate)
│   │       ├── application-dev.yml    # Cấu hình dev local (tự nạp .env nếu có)
│   │       ├── application-test.yml   # Cấu hình test tách biệt khỏi MySQL local
│   │       └── db/                    # SQL seed dữ liệu mẫu (seed_products.sql, update_real_images.sql)
│   └── test/java/com/example/app/     # Unit/slice test
├── .env.example                 # Mẫu biến môi trường (copy thành .env)
├── mvnw / mvnw.cmd
└── pom.xml
```

## 3. Biến môi trường & Cách chạy

Copy `.env.example` thành `.env` (file `.env` đã nằm trong `.gitignore`, **không** commit mật khẩu hay secret lên Git):

| Biến | Giá trị mẫu (`dev`) | Ý nghĩa |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | `dev` | Profile đang chạy (`dev`, `test`, `prod`). |
| `SERVER_PORT` | `8080` | Cổng HTTP của server. |
| `DB_URL` | `jdbc:mysql://localhost:3306/roomverse?...` | JDBC URL kết nối MySQL (UTF-8, `Asia/Ho_Chi_Minh`). |
| `DB_USERNAME` | `root` | Tên đăng nhập MySQL. |
| `DB_PASSWORD` | *(mật khẩu local)* | Mật khẩu MySQL local. |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Danh sách origin Frontend được phép gọi API (cách nhau dấu phẩy). |
| `JWT_SECRET` | *(chuỗi ngẫu nhiên >= 32 ký tự)* | Khóa ký JWT (chỉ đặt trong `.env`). |
| `JWT_EXPIRATION_MS` | `86400000` | Thời hạn hiệu lực JWT (ms, mặc định 24 giờ). |

> Lưu ý: giá trị fallback trong `application-dev.yml` và `.env.example` hiện còn ghi `my_project_dev`; trong file `.env` local nên trỏ `DB_URL` về database **`roomverse`**.

Tạo database local trước khi chạy profile `dev`:

```sql
CREATE DATABASE IF NOT EXISTS roomverse
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

Các lệnh thường dùng trên PowerShell:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"

# Biên dịch kiểm tra
.\mvnw.cmd test-compile

# Chạy kiểm thử (không cần MySQL)
.\mvnw.cmd test

# Đóng gói file JAR
.\mvnw.cmd clean test package

# Chạy server ở chế độ dev (cần MySQL đang bật và DB roomverse)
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

## 4. Task thiết kế (Design Docs)

| Chủ đề | Tài liệu |
| --- | --- |
| ERD v2 (25 bảng, chia theo phân hệ) | [`docs/superpowers/specs/2026-12-30-roomverse-erd-v2-design.md`](docs/superpowers/specs/2026-12-30-roomverse-erd-v2-design.md) |
| ERD v1 (tham chiếu ban đầu) | [`docs/superpowers/specs/2026-12-29-furniture-erd-design.md`](docs/superpowers/specs/2026-12-29-furniture-erd-design.md) |
| Xác thực & phân quyền (Auth / RBAC) | [`docs/superpowers/specs/2026-12-29-auth-rbac-design.md`](docs/superpowers/specs/2026-12-29-auth-rbac-design.md) |
| Validation & quên mật khẩu | [`docs/superpowers/specs/2026-12-30-auth-validation-forgot-password-design.md`](docs/superpowers/specs/2026-12-30-auth-validation-forgot-password-design.md) |
| Sản phẩm & tồn kho | [`docs/superpowers/specs/2026-12-29-products-inventory-design.md`](docs/superpowers/specs/2026-12-29-products-inventory-design.md) |

## 5. Thử nghiệm 3D (liên kết Backend)

- Module **`features/blueprint`** lưu trữ và trả về dữ liệu bản vẽ phòng 3D (`room_blueprints`) cùng danh sách nội thất đặt trong phòng (`blueprint_items`: vị trí XYZ, góc xoay Y, tỉ lệ scale).
- Đề xuất nâng cấp đồ họa phòng 3D: [`docs/superpowers/specs/2026-12-30-photorealistic-3d-room-proposal.md`](docs/superpowers/specs/2026-12-30-photorealistic-3d-room-proposal.md).

## 6. Quy tắc đặt tên & Lưu ý Spring Boot 4

- **Spring Boot 4.x modular starters**: dùng `spring-boot-starter-webmvc` và `spring-boot-starter-webmvc-test`, `@WebMvcTest` nằm ở `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`, Jackson 3 dùng package `tools.jackson.*`.
- **Package**: chữ thường (`com.example.app.features.<feature>`).
- **Class / Record**: `PascalCase` (`BlueprintController`, `BlueprintService`, `SaveBlueprintRequest`).
- **REST Endpoint**: danh từ số nhiều, `kebab-case`, có prefix `/api/v1/...`.
- **Commit message**: `loại(chức năng): nội dung` (ví dụ: `docs(erd): ...`, `feat(blueprint): ...`).
