# Thiết kế ERD — Hệ thống Nội thất 3D (MySQL)

Tài liệu này chốt mô hình dữ liệu quan hệ (ERD) cho 6 phân hệ chính: **sản phẩm**, **mô hình 3D**, **tồn kho**, **giỏ hàng**, **đơn hàng**, và **bản thiết kế phòng** (cùng bảng `users` tối thiểu để liên kết chủ sở hữu).

## 1. Sơ đồ ERD

```mermaid
erDiagram
    users ||--o{ carts : "has"
    users ||--o{ orders : "places"
    users ||--o{ room_blueprints : "creates"

    categories ||--o{ categories : "parent_of"
    categories ||--o{ products : "contains"

    products ||--o{ product_variants : "has"
    products ||--o{ model_assets : "uses"
    product_variants ||--o| model_assets : "overrides_with"
    product_variants ||--|| inventories : "tracks"

    carts ||--o{ cart_items : "contains"
    product_variants ||--o{ cart_items : "added_to"

    orders ||--o{ order_items : "contains"
    product_variants ||--o{ order_items : "ordered_in"

    room_blueprints ||--o{ blueprint_items : "places"
    product_variants ||--o{ blueprint_items : "referenced_by"

    users {
        bigint id PK
        varchar email UK
        varchar full_name
        varchar password_hash
        varchar role
        datetime created_at
        datetime updated_at
    }

    categories {
        bigint id PK
        bigint parent_id FK
        varchar name
        varchar slug UK
        int sort_order
        boolean is_active
    }

    products {
        bigint id PK
        bigint category_id FK
        varchar name
        varchar slug UK
        text description
        decimal base_price
        decimal width_cm
        decimal depth_cm
        decimal height_cm
        varchar status
        datetime created_at
        datetime updated_at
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
        datetime updated_at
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

    carts {
        bigint id PK
        bigint user_id FK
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
        varchar order_code UK
        varchar status
        decimal subtotal_amount
        decimal shipping_fee
        decimal total_amount
        varchar receiver_name
        varchar receiver_phone
        varchar shipping_address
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

## 2. Chi tiết & lý do thiết kế theo từng phân hệ

### Sản phẩm (`categories`, `products`, `product_variants`)
- `categories` hỗ trợ đa cấp qua `parent_id` (tự tham chiếu).
- `products` lưu thông tin chung và kích thước thực tế (`width_cm`, `depth_cm`, `height_cm`) để kiểm tra vừa phòng hay không.
- `product_variants` tách riêng từng biến thể (màu sắc, chất liệu, `sku` duy nhất, `price` riêng). **Giỏ hàng, đơn hàng, tồn kho và bản thiết kế đều gắn vào `product_variant_id`** để chính xác đến từng SKU.

### Mô hình 3D (`model_assets`)
- Tách riêng khỏi `products` để một sản phẩm có thể có nhiều file 3D (ví dụ bản nhẹ cho mobile/POC, bản PBR đầy đủ, hoặc model riêng cho từng `product_variant_id`).
- `format`: `GLB` / `GLTF`.
- `default_scale`: chuẩn hóa tỉ lệ mét khi đưa vào phòng 3D.
- `license_type` & `source_url`: lưu nguồn/giấy phép (CC0, CC-BY...) phục vụ quản lý bản quyền.

### Tồn kho (`inventories`)
- Quan hệ **1-1** với `product_variants` (`product_variant_id` là `UNIQUE`).
- `quantity_on_hand`: số lượng thực tế trong kho.
- `quantity_reserved`: số lượng đang giữ cho các đơn chờ thanh toán/xác nhận.
- Số lượng bán được = `quantity_on_hand - quantity_reserved` (nên có ràng buộc `>= 0` ở tầng ứng dụng/transaction).

### Giỏ hàng (`carts`, `cart_items`)
- Hỗ trợ cả khách đã đăng nhập (`user_id`) lẫn khách vãng lai (`session_token`).
- `cart_items` có unique composite `(cart_id, product_variant_id)` để không bị trùng dòng cùng một SKU trong một giỏ.
- `status`: `ACTIVE`, `CHECKED_OUT`, `ABANDONED`.

### Đơn hàng (`orders`, `order_items`)
- `orders.status`: `PENDING`, `CONFIRMED`, `SHIPPING`, `COMPLETED`, `CANCELLED`.
- `order_items` lưu **snapshot** (`product_name_snapshot`, `sku_snapshot`, `unit_price`) để khi giá hoặc tên sản phẩm thay đổi sau này thì đơn cũ vẫn đúng lịch sử.

### Bản thiết kế phòng (`room_blueprints`, `blueprint_items`)
- `room_blueprints` dùng đơn vị **mét (`m`)** để khớp trực tiếp với hệ tọa độ Three.js / React Three Fiber (`1 unit = 1m`).
- `blueprint_items` lưu vị trí (`position_x`, `position_y`, `position_z`), góc xoay trục đứng (`rotation_y` tính bằng radian hoặc độ — chốt dùng **radian** cho khớp trực tiếp Three.js), và tỉ lệ (`scale_x`, `scale_y`, `scale_z`).
- Liên kết trực tiếp tới `product_variant_id` nên về sau có thể làm nút **"Thêm toàn bộ nội thất trong phòng vào giỏ hàng"** rất dễ.

## 3. Ràng buộc & Index khuyến nghị (MySQL 8+)
- Unique indexes: `users.email`, `categories.slug`, `products.slug`, `product_variants.sku`, `inventories.product_variant_id`, `orders.order_code`, `cart_items(cart_id, product_variant_id)`.
- Foreign key indexes: `products.category_id`, `product_variants.product_id`, `model_assets.product_id`, `model_assets.product_variant_id`, `orders.user_id`, `order_items.order_id`, `room_blueprints.user_id`, `blueprint_items.blueprint_id`.
- Check constraints: `quantity >= 1` trên `cart_items` và `order_items`; `quantity_on_hand >= 0`, `quantity_reserved >= 0` trên `inventories`; `room_width_m > 0`, `room_depth_m > 0`, `room_height_m > 0` trên `room_blueprints`.
