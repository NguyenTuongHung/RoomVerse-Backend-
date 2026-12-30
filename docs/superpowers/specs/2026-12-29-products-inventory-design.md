# Thiết kế Chức năng — Sản phẩm & Tồn kho (Sprint 2)

- **Phạm vi:** Danh mục, sản phẩm, ảnh, kích thước thật (`cm`), mô hình 3D, số lượng tồn kho, tìm kiếm & lọc.
- **Tiêu chí nghiệm thu:** Có **ít nhất 20 sản phẩm** trong MySQL, trong đó **ít nhất 10 sản phẩm có mô hình 3D** (`model_assets`).
- **Trạng thái:** Bản thiết kế chờ duyệt — **chưa viết code, chưa sửa database, chưa tạo nhánh Git**.

---

## 1. Tận dụng ERD có sẵn (không phải đổi cấu trúc bảng)

Toàn bộ 5 bảng cần dùng **đã tồn tại sẵn** trong `schema.sql` (`roomverse`):
- `categories` — 4 danh mục (*Ghế & Sofa*, *Bàn ăn & Bàn trà*, *Giường & Tủ*, *Kệ & Đèn*).
- `products` — tên, mô tả, giá gốc, **kích thước thật** (`width_cm`, `depth_cm`, `height_cm`).
- `product_variants` — SKU, màu sắc, chất liệu, giá bán, **`image_url`** (ảnh thật).
- `inventories` — quan hệ 1-1 với `product_variants`: `quantity_on_hand`, `quantity_reserved` → **tồn khả dụng = `on_hand - reserved`**.
- `model_assets` — file `.glb`/`.gltf`, `file_url`, `default_scale`, `license_type` (`CC0`), `source_url`.

---

## 2. Dữ liệu mẫu (Seed) đạt chuẩn nghiệm thu

Tạo file `backend/src/main/resources/db/seed_products.sql` (an toàn chạy lại bằng `INSERT IGNORE`):
- **4 danh mục** trong `categories`.
- **20 sản phẩm** nội thất thực tế trong `products` (ID `1`..`20`), mỗi sản phẩm có đủ:
  - Kích thước thật (`width_cm`, `depth_cm`, `height_cm`).
  - Ít nhất 1 biến thể trong `product_variants` có ảnh chụp thật (`image_url` từ Unsplash).
  - 1 dòng tồn kho trong `inventories` (có đủ trường hợp: còn nhiều, sắp hết `≤ 4`, và hết hàng `0` để test UI).
- **10 bản ghi `model_assets`** (gắn cho sản phẩm ID `1`..`10`) có đầy đủ `format = 'GLB'`, `default_scale`, `license_type = 'CC0'`, `source_url` (lấy từ danh sách nguồn miễn phí đã tổng hợp).

---

## 3. Hợp đồng API Backend (`com.example.app.features.catalog`)

### 3.1. Public API (mở trong `SecurityConfig`)
- **`GET /api/categories`** — lấy danh sách danh mục đang hoạt động.
- **`GET /api/products`** — tìm kiếm & lọc động:
  - Query params: `q`, `categoryId`, `minPrice`, `maxPrice`, `hasModel3d` (`true`/`false`), `inStock` (`true`/`false`), `sort` (`popular` | `price_asc` | `price_desc` | `newest`).
  - Trả về danh sách `ProductSummaryResponse` (kèm `availableStock`, `hasModel3d`, `imageUrl`, `dimensions`, `modelUrl`).
- **`GET /api/products/{id}`** — chi tiết sản phẩm đầy đủ: mô tả, kích thước thật, danh sách `variants` + tồn kho từng SKU, danh sách `modelAssets`.

### 3.2. Admin API (`@PreAuthorize("hasRole('ADMIN')")`)
- **`POST /api/admin/products`** — tạo mới sản phẩm + biến thể mặc định + tồn kho ban đầu.
- **`PUT /api/admin/products/{id}`** — cập nhật thông tin & kích thước sản phẩm.
- **`PATCH /api/admin/inventories/{variantId}`** — cập nhật `quantityOnHand` (kiểm tra `>= quantityReserved`).

---

## 4. Tích hợp Frontend

1. **Tạo `frontend/src/features/storefront/catalogApi.ts`:** gọi `GET /api/categories`, `GET /api/products`, `GET /api/products/{id}`, `PATCH /api/admin/inventories/{variantId}`.
2. **Trang chủ (`HomePage.tsx`):**
   - Nạp **20 sản phẩm thật** từ Backend (fallback dữ liệu mẫu nếu Backend chưa chạy).
   - Thêm bộ lọc **`Chỉ sản phẩm có mô hình 3D`** để demo nhanh **≥ 10 SP có 3D**.
   - Hiển thị **số lượng tồn kho thật** (`Còn 20 sp`, `Sắp hết: 3 sp`, `Hết hàng`) và **kích thước thật (`cm`)** trên thẻ & modal chi tiết sản phẩm (`PDP`).
3. **Trang Quản trị (`AdminDashboardPage.tsx` → mục `Sản phẩm & Kho`):**
   - Đọc trực tiếp từ API Backend (20 sản phẩm, tổng số SP có 3D).
   - Cho phép `ADMIN` **sửa số lượng tồn kho** trực tiếp và lưu xuống MySQL.

---

## 5. Thứ tự triển khai (mỗi bước dừng lại demo & chờ duyệt)

1. **Bước 1:** Tạo `seed_products.sql` (20 sản phẩm, 20+ tồn kho, 10 `model_assets`) và import vào `roomverse`.
2. **Bước 2:** Backend `catalog` (Entities, Repositories, DTOs, Services, Controllers, mở public `GET /api/products/**` & `GET /api/categories` trong `SecurityConfig`) + verify `mvnw.cmd test-compile`.
3. **Bước 3:** Frontend nối API thật (`catalogApi.ts`, cập nhật `HomePage.tsx` và `AdminDashboardPage.tsx`) + verify `npm.cmd run build`.
4. **Bước 4:** Demo kiểm chứng `20 sản phẩm` + `10 sản phẩm có 3D` + cập nhật tồn kho lưu MySQL.
