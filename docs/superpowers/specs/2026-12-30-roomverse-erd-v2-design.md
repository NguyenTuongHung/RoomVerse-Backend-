# So sánh & Thiết kế lại ERD v2 — RoomVerse (theo Project Baseline V1.0)

- **Nguồn đối chiếu:** Tài liệu `ROOMVERSE / PROJECT BASELINE • V1.0` (7 trang).
- **Trạng thái:** Bản thiết kế v2 chờ duyệt — **chưa sửa `schema.sql`, chưa sửa code Backend/Frontend**.

---

## 1. Bảng so sánh: Hiện tại vs Project Baseline V1.0

| Phân hệ (PDF) | ERD v1 hiện tại (12 bảng) | Điểm còn thiếu so với Baseline V1.0 | Đề xuất bổ sung ở ERD v2 | Ưu tiên |
|---|---|---|---|---|
| **2.1. Authentication** | Chỉ có `users` + Access JWT | Thiếu Refresh Token, OTP xác thực email, quên mật khẩu, Google OAuth | Thêm `refresh_tokens`, `otp_verifications`; thêm `email_verified`, `auth_provider`, `provider_id` vào `users` | P0 / P1 / P2 |
| **2.2. User Management** | Chưa có bảng địa chỉ & yêu thích | Thiếu **quản lý nhiều địa chỉ giao hàng (P0)**, **sản phẩm yêu thích (P1)** | Thêm `user_addresses`, `wishlists` | P0 / P1 |
| **2.3. Product Management** | `categories`, `products`, `product_variants`, `model_assets` | Thiếu **nhiều ảnh sản phẩm (P0)**, **xóa mềm sản phẩm (P0)**, **thương hiệu (P1)** | Thêm `product_images`, `brands`; thêm `deleted_at` vào `products` | P0 / P1 |
| **2.4. Shopping Cart** | `carts`, `cart_items` | Chưa lưu mã giảm giá áp dụng vào giỏ | Thêm `promotion_id` vào `carts` | P1 |
| **2.5. Order Management** | `orders`, `order_items` | Thiếu lịch sử chuyển trạng thái & lý do hủy đơn | Thêm `order_status_history`, cột `cancel_reason`, `discount_amount`, `promotion_id` vào `orders` | P0 |
| **2.6. Payment** | **Chưa có bảng** | Thiếu toàn bộ **COD / VNPay Sandbox / IPN / chống xử lý trùng (P0)** | Thêm `payments` (có `idempotency_key` UK, `txn_ref` UK, `signature_valid`, `raw_payload`) | **P0** |
| **2.7. Inventory** | `inventories` | Thiếu **khóa đồng thời chống bán vượt tồn (P0)** & **lịch sử biến động kho (P1)** | Thêm cột `version` (Optimistic Lock) vào `inventories`; thêm `inventory_transactions` | P0 / P1 |
| **2.8–2.10. 3D Viewer & Planner** | `model_assets`, `room_blueprints`, `blueprint_items` | Đã đủ lõi P0; thiếu `share_token` cho chia sẻ URL (P2) | Thêm `share_token` UK vào `room_blueprints` | P2 |
| **2.11. Review & Rating** | **Chưa có bảng** | Thiếu đánh giá 1–5 sao, kiểm duyệt, đính kèm ảnh | Thêm `reviews`, `review_images` | P1 / P2 |
| **2.12. Promotion** | **Chưa có bảng** | Thiếu mã giảm giá, thời hạn, giới hạn lượt dùng | Thêm `promotions`, `promotion_usages` | P1 |

> **Lưu ý về vai trò `STAFF`:** Trong PDF mục `2.1` ghi 4 vai trò (`Guest, Customer, Staff, Admin`), còn trước đó bạn đã quyết định **bỏ `STAFF` (chỉ giữ `CUSTOMER` và `ADMIN`)**. Trong ERD v2 này cột `users.role` vẫn dùng kiểu `VARCHAR(50)` nên hỗ trợ linh hoạt cả hai — bạn vui lòng xác nhận muốn giữ `CUSTOMER / ADMIN` hay bật lại `STAFF`.

---

## 2. Sơ đồ ERD v2 (25 bảng — Bao phủ đủ P0, P1, P2)

```mermaid
erDiagram
    users ||--o{ refresh_tokens : "owns"
    users ||--o{ otp_verifications : "requests"
    users ||--o{ user_addresses : "saves"
    users ||--o{ wishlists : "favorites"
    users ||--o{ carts : "has"
    users ||--o{ orders : "places"
    users ||--o{ room_blueprints : "creates"
    users ||--o{ reviews : "writes"
    users ||--o{ promotion_usages : "uses"

    categories ||--o{ categories : "parent_of"
    categories ||--o{ products : "contains"
    brands ||--o{ products : "manufactures"

    products ||--o{ product_variants : "has"
    products ||--o{ product_images : "shows"
    products ||--o{ model_assets : "uses_3d"
    products ||--o{ wishlists : "liked_in"
    products ||--o{ reviews : "reviewed_in"

    product_variants ||--o| model_assets : "overrides_3d"
    product_variants ||--|| inventories : "tracks"
    inventories ||--o{ inventory_transactions : "logs"

    carts ||--o{ cart_items : "contains"
    product_variants ||--o{ cart_items : "added_to"
    promotions ||--o{ carts : "applied_to"

    orders ||--o{ order_items : "contains"
    orders ||--o{ order_status_history : "tracks_status"
    orders ||--o{ payments : "paid_by"
    product_variants ||--o{ order_items : "ordered_in"
    promotions ||--o{ orders : "discounts"
    promotions ||--o{ promotion_usages : "tracked_in"
    orders ||--o| promotion_usages : "consumes"

    reviews ||--o{ review_images : "attaches"

    room_blueprints ||--o{ blueprint_items : "places"
    product_variants ||--o{ blueprint_items : "referenced_by"

    users {
        bigint id PK
        varchar email UK
        varchar full_name
        varchar password_hash
        varchar role
        varchar auth_provider
        varchar provider_id
        boolean email_verified
        datetime deleted_at
        datetime created_at
        datetime updated_at
    }

    refresh_tokens {
        bigint id PK
        bigint user_id FK
        varchar token_hash UK
        datetime expires_at
        boolean is_revoked
        datetime created_at
    }

    otp_verifications {
        bigint id PK
        bigint user_id FK
        varchar email
        varchar purpose
        varchar otp_hash
        datetime expires_at
        boolean is_used
        datetime created_at
    }

    user_addresses {
        bigint id PK
        bigint user_id FK
        varchar receiver_name
        varchar receiver_phone
        varchar province
        varchar district
        varchar ward
        varchar street_address
        boolean is_default
        datetime created_at
    }

    wishlists {
        bigint id PK
        bigint user_id FK
        bigint product_id FK
        datetime created_at
    }

    categories {
        bigint id PK
        bigint parent_id FK
        varchar name
        varchar slug UK
        int sort_order
        boolean is_active
    }

    brands {
        bigint id PK
        varchar name
        varchar slug UK
        varchar logo_url
        boolean is_active
    }

    products {
        bigint id PK
        bigint category_id FK
        bigint brand_id FK
        varchar name
        varchar slug UK
        text description
        decimal base_price
        decimal width_cm
        decimal depth_cm
        decimal height_cm
        varchar style
        varchar status
        datetime deleted_at
        datetime created_at
        datetime updated_at
    }

    product_images {
        bigint id PK
        bigint product_id FK
        varchar image_url
        varchar alt_text
        varchar image_type
        int sort_order
        boolean is_primary
    }

    product_variants {
        bigint id PK
        bigint product_id FK
        varchar sku UK
        varchar name
        varchar color_name
        varchar color_hex
        varchar material
        decimal price
        varchar image_url
        boolean is_active
        datetime created_at
        datetime updated_at
    }

    inventories {
        bigint id PK
        bigint product_variant_id FK,UK
        int quantity_on_hand
        int quantity_reserved
        int reorder_threshold
        bigint version
        datetime updated_at
    }

    inventory_transactions {
        bigint id PK
        bigint inventory_id FK
        bigint created_by FK
        varchar change_type
        int quantity_delta
        varchar reference_type
        bigint reference_id
        varchar note
        datetime created_at
    }

    model_assets {
        bigint id PK
        bigint product_id FK
        bigint product_variant_id FK
        varchar format
        varchar file_url
        varchar thumbnail_url
        decimal default_scale
        bigint file_size_bytes
        varchar license_type
        varchar source_url
        boolean is_default
        datetime created_at
    }

    promotions {
        bigint id PK
        varchar code UK
        varchar discount_type
        decimal discount_value
        decimal min_order_amount
        decimal max_discount_amount
        int usage_limit
        int used_count
        datetime start_at
        datetime end_at
        boolean is_active
    }

    promotion_usages {
        bigint id PK
        bigint promotion_id FK
        bigint user_id FK
        bigint order_id FK,UK
        decimal discount_applied
        datetime used_at
    }

    carts {
        bigint id PK
        bigint user_id FK
        bigint promotion_id FK
        varchar session_token UK
        varchar status
        datetime created_at
        datetime updated_at
    }

    cart_items {
        bigint id PK
        bigint cart_id FK
        bigint product_variant_id FK
        int quantity
        datetime added_at
        datetime updated_at
    }

    orders {
        bigint id PK
        bigint user_id FK
        bigint promotion_id FK
        varchar order_code UK
        varchar status
        decimal subtotal_amount
        decimal discount_amount
        decimal shipping_fee
        decimal total_amount
        varchar receiver_name
        varchar receiver_phone
        varchar shipping_address
        varchar cancel_reason
        text note
        datetime created_at
        datetime updated_at
    }

    order_items {
        bigint id PK
        bigint order_id FK
        bigint product_variant_id FK
        varchar product_name_snapshot
        varchar sku_snapshot
        decimal unit_price
        int quantity
        decimal line_total
    }

    order_status_history {
        bigint id PK
        bigint order_id FK
        bigint changed_by FK
        varchar from_status
        varchar to_status
        varchar note
        datetime created_at
    }

    payments {
        bigint id PK
        bigint order_id FK
        varchar method
        varchar status
        decimal amount
        varchar idempotency_key UK
        varchar txn_ref UK
        varchar provider_txn_no
        boolean signature_valid
        text raw_callback_json
        datetime paid_at
        datetime created_at
    }

    reviews {
        bigint id PK
        bigint product_id FK
        bigint user_id FK
        bigint order_item_id FK
        int rating
        text comment
        varchar status
        datetime created_at
    }

    review_images {
        bigint id PK
        bigint review_id FK
        varchar image_url
    }

    room_blueprints {
        bigint id PK
        bigint user_id FK
        varchar name
        decimal room_width_m
        decimal room_depth_m
        decimal room_height_m
        varchar floor_color_hex
        varchar wall_color_hex
        varchar thumbnail_url
        varchar share_token UK
        boolean is_public
        datetime created_at
        datetime updated_at
    }

    blueprint_items {
        bigint id PK
        bigint blueprint_id FK
        bigint product_variant_id FK
        decimal position_x
        decimal position_y
        decimal position_z
        decimal rotation_y
        decimal scale_x
        decimal scale_y
        decimal scale_z
        boolean is_locked
        datetime created_at
        datetime updated_at
    }
```

---

## 3. Phân nhóm triển khai đề xuất (để không bị quá tải)

- **Đợt P0 (lõi bắt buộc — nên migrate trước):**
  `refresh_tokens`, `user_addresses`, `product_images`, `order_status_history`, `payments`, thêm `deleted_at` (`products`) và `version` (`inventories`).
- **Đợt P1 (nên hoàn thành):**
  `otp_verifications`, `wishlists`, `brands`, `inventory_transactions`, `promotions`, `promotion_usages`, `reviews`.
- **Đợt P2 (mở rộng nâng cao):**
  `review_images`, `share_token` (`room_blueprints`), `auth_provider` / `provider_id` (Google OAuth).

> **Lưu ý về Flyway:** Hiện dự án đang dùng `schema.sql` chạy tay. Theo Baseline V1.0 (mục 1.2) và quy tắc Git của bạn, khi duyệt ERD v2 này ta nên giữ nguyên 12 bảng cũ và tạo file **migration bổ sung `schema_v2_migration.sql`** (không làm mất dữ liệu 20 sản phẩm + 10 mô hình 3D đang có trong `roomverse`).
