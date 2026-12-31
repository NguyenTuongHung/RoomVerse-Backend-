# Thiết kế Chi tiết — Đăng nhập, Đăng ký & Quên mật khẩu

- **Mục tiêu:** Nâng cấp xác thực tài khoản **THANH NỘI THẤT** chặt chẽ, rõ ràng và đầy đủ luồng nghiệp vụ thực tế.
- **Trạng thái:** Bản thiết kế chờ duyệt — **chưa sửa code**.

---

## 1. Quy tắc kiểm tra dữ liệu (Validation — cả Frontend & Backend)

### 1.1. Email bắt buộc đuôi `@gmail.com`
- **Khi đăng ký (`POST /api/auth/register`):** bắt buộc khớp regex `^[A-Za-z0-9._%+-]+@gmail\.com$`. Báo lỗi rõ: *"Vui lòng sử dụng địa chỉ email có đuôi @gmail.com"*.
- **Khi đăng nhập (`POST /api/auth/login`):**
  - **Phương án đề xuất:** Bắt buộc `@gmail.com` cho tài khoản người dùng thường, **nhưng cho phép ngoại lệ `@roomverse.local`** (hoặc đổi email tài khoản admin seed sang `@gmail.com` nếu bạn muốn chặn 100% đuôi khác) để không bị khóa tài khoản quản trị mặc định.

### 1.2. Mật khẩu mạnh (bắt buộc khi Đăng ký & Đặt lại mật khẩu)
- Tối thiểu **8 ký tự**.
- Có ít nhất **1 chữ HOA** (`A–Z`).
- Có ít nhất **1 chữ thường** (`a–z`).
- Có ít nhất **1 chữ số** (`0–9`).
- Có ít nhất **1 ký tự đặc biệt** (`!@#$%^&*()_+-=[]{}|;':",./<>?`).
- Trên **Frontend:** hiển thị **checklist trực quan từng điều kiện** (tự chuyển dấu `✓` xanh rêu `#6B7559` khi người dùng gõ đạt từng tiêu chí) + **thanh độ mạnh mật khẩu** (*Yếu / Trung bình / Mạnh*) + nút **hiện/ẩn mật khẩu (con mắt)**.

### 1.3. Xác nhận mật khẩu & Họ tên
- **Họ và tên:** tối thiểu 2 ký tự, không để toàn khoảng trắng.
- **Xác nhận mật khẩu:** phải khớp chính xác với ô mật khẩu.
- **Checkbox đồng ý điều khoản sử dụng** trước khi tạo tài khoản.

---

## 2. Luồng Quên mật khẩu & Đặt lại mật khẩu (3 bước)

```text
Bước 1: Nhập email @gmail.com  →  Gửi mã OTP 6 số (hiệu lực 10 phút)
Bước 2: Nhập mã OTP 6 số       →  Xác thực hợp lệ
Bước 3: Nhập mật khẩu mới (đủ chữ hoa, thường, số, ký tự đặc biệt)  →  Đặt lại thành công
```

- **Backend API (mới, public trong `SecurityConfig`):**
  - `POST /api/auth/forgot-password` (`{ email }`) → sinh mã OTP 6 số (lưu vào bảng `otp_verifications` hoặc bộ nhớ dev nếu chưa chạy migration), hết hạn sau 10 phút. *(Trong môi trường dev chưa cấu hình SMTP, log/trả mã OTP demo để bạn test ngay được!)*
  - `POST /api/auth/reset-password` (`{ email, otp, newPassword }`) → kiểm tra OTP + mật khẩu mạnh + cập nhật `password_hash` bằng `BCrypt`.
- **Frontend:**
  - Nút **`Quên mật khẩu?`** ngay dưới ô mật khẩu ở form **Đăng nhập**.
  - Form 3 bước đồng bộ phong cách **THANH NỘI THẤT** (có đếm ngược gửi lại OTP, checklist mật khẩu mạnh).

---

## 3. Kế hoạch triển khai sau khi duyệt

1. **Backend:**
   - Thêm validator mật khẩu mạnh & đuôi `@gmail.com` vào `RegisterRequest`, `LoginRequest`.
   - Thêm `ForgotPasswordRequest`, `ResetPasswordRequest`, logic OTP 6 số (hạn 10 phút) và 2 endpoint `/api/auth/forgot-password`, `/api/auth/reset-password`.
   - Kiểm tra `.\mvnw.cmd test-compile`.
2. **Frontend (`AuthPages.tsx` & `authApi.ts`):**
   - Nút **hiện/ẩn mật khẩu**, **checklist mật khẩu mạnh live**, **thanh độ mạnh**, **ô xác nhận mật khẩu**, **checkbox điều khoản**, kiểm tra **`@gmail.com`**.
   - Thêm màn hình **`Quên mật khẩu`** (3 bước OTP → Đặt lại mật khẩu).
   - Chuyển sang nút link qua lại mượt mà giữa *Đăng nhập ↔ Đăng ký ↔ Quên mật khẩu*.
   - Kiểm tra `npm.cmd run build`.
