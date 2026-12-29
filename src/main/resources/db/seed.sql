-- Seed mau cho POC phong 3D + 1 ghe

INSERT IGNORE INTO users (id, email, full_name, password_hash, role)
VALUES (1, 'demo@example.com', 'Demo User', '$2a$10$placeholderhash', 'CUSTOMER');

INSERT IGNORE INTO categories (id, parent_id, name, slug, sort_order, is_active)
VALUES (1, NULL, 'Ghe', 'ghe', 1, TRUE);

INSERT IGNORE INTO products (id, category_id, name, slug, description, base_price, width_cm, depth_cm, height_cm, status)
VALUES (1, 1, 'Ghe Go Bac Au', 'ghe-go-bac-au', 'Ghe go toi gian phong cach Scandinavian dung cho POC phong 3D.', 1250000.00, 50.00, 52.00, 82.00, 'ACTIVE');

INSERT IGNORE INTO product_variants (id, product_id, sku, name, color_name, color_hex, material, price, is_active)
VALUES (1, 1, 'CHR-OAK-001', 'Ghe Go Bac Au - Mau Go Soi', 'Go Soi', '#B08968', 'Go soi tu nhien', 1250000.00, TRUE);

INSERT IGNORE INTO inventories (id, product_variant_id, quantity_on_hand, quantity_reserved, reorder_threshold)
VALUES (1, 1, 20, 0, 5);

INSERT IGNORE INTO room_blueprints (id, user_id, name, room_width_m, room_depth_m, room_height_m, floor_color_hex, wall_color_hex, is_public)
VALUES (1, 1, 'Phong khach mau POC', 6.00, 5.00, 2.80, '#D8C3A5', '#F4F1EA', TRUE);

INSERT IGNORE INTO blueprint_items (id, blueprint_id, product_variant_id, position_x, position_y, position_z, rotation_y, scale_x, scale_y, scale_z, is_locked)
VALUES (1, 1, 1, 0.000, 0.000, 0.000, 0.0000, 1.000, 1.000, 1.000, FALSE);
