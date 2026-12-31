# Thiết kế Sprint 2 — Tài khoản và Phân quyền (RoomVerse)

- **Phạm vi:** Đăng ký, đăng nhập, xem/cập nhật hồ sơ cá nhân, phân quyền 3 vai trò (`CUSTOMER`, `STAFF`, `ADMIN`).
- **Tiêu chí nghiệm thu:** Nhân viên (`STAFF`) **không đổi được quyền** của người khác (Backend trả `403 Forbidden`).
- **Trạng thái:** Bản thiết kế chờ duyệt — **chưa viết code, chưa tạo nhánh Git**.

---

## 1. Bảng vai trò & ma trận phân quyền (RBAC)

Dùng sẵn cột `users.role` trong `schema.sql` với 3 giá trị:

| Endpoint | Public | `CUSTOMER` | `STAFF` | `ADMIN` |
|---|:---:|:---:|:---:|:---:|
| `POST /api/auth/register` | ✅ | ✅ | ✅ | ✅ |
| `POST /api/auth/login` | ✅ | ✅ | ✅ | ✅ |
| `GET /api/users/me` | ❌ (401) | ✅ | ✅ | ✅ |
| `PUT /api/users/me` *(chỉ `fullName`)* | ❌ (401) | ✅ | ✅ | ✅ |
| `GET /api/admin/users` *(xem danh sách)* | ❌ (401) | ❌ (403) | ✅ | ✅ |
| `PATCH /api/admin/users/{id}/role` | ❌ (401) | ❌ (403) | ❌ (**403**) | ✅ |
| `GET/PUT /api/blueprints/**` *(POC Sprint 1)* | ✅ | ✅ | ✅ | ✅ |

> **Ghi chú:** Kiểm tra quyền được thực thi ở **Backend** bằng Spring Security (`@PreAuthorize("hasRole('ADMIN')")`). Ẩn/khóa nút ở Frontend chỉ để tăng trải nghiệm, không thay thế kiểm tra Backend.

---

## 2. Xác thực & bảo mật (Spring Security + JWT)

- **Mã hóa mật khẩu:** `BCryptPasswordEncoder` (chỉ lưu hash vào `users.password_hash`, **không bao giờ** trả `password_hash` ra API).
- **Cơ chế phiên:** Stateless JWT (`HS256`), truyền qua header:
  ```http
  Authorization: Bearer <accessToken>
  ```
- **Cấu hình bí mật:** đọc từ biến môi trường `JWT_SECRET` và `JWT_EXPIRATION_MS` trong `backend/.env` (thêm mẫu giả vào `backend/.env.example`, **không commit** giá trị thật lên Git).
- **Chống tự nâng quyền:**
  - `POST /api/auth/register` luôn gán cứng `Role.CUSTOMER`, bỏ qua mọi trường `role` nếu client gửi lên.
  - `PUT /api/users/me` chỉ nhận `{ "fullName": "..." }`, không nhận `role` hay `email`.

---

## 3. Hợp đồng API chi tiết (dùng chung `ApiResponse<T>`)

### 3.1. `POST /api/auth/register`
- **Request:**
  ```json
  { "fullName": "Nguyen Van A", "email": "a@example.com", "password": "Password123" }
  ```
- **Validation:** `fullName` bắt buộc; `email` đúng định dạng, chưa tồn tại (`409 EMAIL_ALREADY_EXISTS`); `password` tối thiểu 6 ký tự.
- **Response (`201 Created`):**
  ```json
  {
    "success": true,
    "data": {
      "accessToken": "eyJ...",
      "user": { "id": 2, "email": "a@example.com", "fullName": "Nguyen Van A", "role": "CUSTOMER" }
    }
  }
  ```

### 3.2. `POST /api/auth/login`
- **Request:**
  ```json
  { "email": "a@example.com", "password": "Password123" }
  ```
- **Response (`200 OK`):** giống `/register`. Sai email/mật khẩu trả `401 INVALID_CREDENTIALS`.

### 3.3. `GET /api/users/me`
- **Response (`200 OK`):**
  ```json
  {
    "success": true,
    "data": { "id": 2, "email": "a@example.com", "fullName": "Nguyen Van A", "role": "CUSTOMER" }
  }
  ```

### 3.4. `PUT /api/users/me`
- **Request:** `{ "fullName": "Nguyen Van A (Updated)" }`
- **Response (`200 OK`):** trả lại thông tin user đã cập nhật.

### 3.5. `GET /api/admin/users` *(chỉ `STAFF` hoặc `ADMIN`)*
- **Response (`200 OK`):** danh sách `{ id, email, fullName, role, createdAt }`.

### 3.6. `PATCH /api/admin/users/{id}/role` *(chỉ `ADMIN`)*
- **Request:** `{ "role": "STAFF" }` *(giá trị hợp lệ: `CUSTOMER`, `STAFF`, `ADMIN`)*
- **Khi `ADMIN` gọi:** `200 OK`, trả user với role mới.
- **Khi `STAFF` hoặc `CUSTOMER` gọi:** `403 Forbidden`.
- **An toàn thêm:** không cho `ADMIN` tự hạ quyền chính mình (tránh mất tài khoản quản trị duy nhất).

---

## 4. Dữ liệu mẫu (Seed) phục vụ Demo & Nghiệm thu

3 tài khoản test (chỉ dùng local dev):
- **Khách hàng:** `customer@roomverse.local` / `Customer123!` (`CUSTOMER`)
- **Nhân viên:** `staff@roomverse.local` / `Staff123!` (`STAFF`)
- **Quản trị:** `admin@roomverse.local` / `Admin123!` (`ADMIN`)

---

## 5. Thiết kế giao diện Frontend (React + Tailwind)

Thanh điều hướng trên cùng:
- **`Phòng 3D`** (giữ nguyên POC Sprint 1)
- **`Đăng nhập`** / **`Đăng ký`** (khi chưa đăng nhập)
- **`Hồ sơ`** (khi đã đăng nhập — xem email, vai trò, sửa `fullName`, nút Đăng xuất)
- **`Quản lý người dùng`** (chỉ hiện khi role là `STAFF` hoặc `ADMIN`):
  - `ADMIN`: thấy dropdown đổi vai trò + nút **Lưu quyền**.
  - `STAFF`: xem được bảng danh sách nhưng **khóa/ẩn** đổi quyền (và có thể test gọi thẳng API bằng Postman/curl để chứng minh backend trả `403`).

---

## 6. Thứ tự triển khai (mỗi bước dừng lại demo & chờ duyệt)

1. **Bước 1 — Backend dependencies & cấu hình JWT** (`pom.xml`, `application.yml`, `.env.example`, `.env` local) — *demo biên dịch pass*.
2. **Bước 2 — Backend Auth & RBAC code** (`Role`, `User`, `UserRepository`, `JwtService`, `JwtAuthenticationFilter`, `SecurityConfig`, DTOs, Services, Controllers, seed 3 tài khoản) — *demo test API (bao gồm `STAFF` gọi đổi quyền bị `403`)*.
3. **Bước 3 — Frontend Auth & Profile UI** (đăng ký, đăng nhập, hồ sơ, quản lý người dùng, gắn Bearer token vào `api-client.ts`) — *demo end-to-end trên trình duyệt*.
4. **Bước 4 — Duyệt code & thao tác Git** (chỉ khi bạn yêu cầu mới tạo nhánh `feature/tai-khoan-phan-quyen`, commit, push).
