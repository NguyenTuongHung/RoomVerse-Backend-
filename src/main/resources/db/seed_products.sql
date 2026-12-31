-- Seed 20 san pham noi that, 20 bien the, 20 ton kho, va 10 mo hinh 3D (CC0)
-- An toan khi chay nhieu lan (INSERT IGNORE). Chay sau schema.sql va seed.sql.

-- 1. Danh muc (4 danh muc chinh)
INSERT IGNORE INTO categories (id, parent_id, name, slug, sort_order, is_active) VALUES
(1, NULL, 'Ghế & Sofa', 'ghe-sofa', 1, TRUE),
(2, NULL, 'Bàn ăn & Bàn trà', 'ban-an-ban-tra', 2, TRUE),
(3, NULL, 'Giường & Tủ', 'giuong-tu', 3, TRUE),
(4, NULL, 'Kệ & Đèn', 'ke-den', 4, TRUE);

-- 2. San pham (20 san pham voi kich thuoc thuc te cm)
INSERT IGNORE INTO products (id, category_id, name, slug, description, base_price, width_cm, depth_cm, height_cm, status) VALUES
(1,  1, 'Ghế Gỗ Bắc Âu Oak', 'ghe-go-bac-au', 'Khung gỗ sồi tự nhiên phủ dầu mờ an toàn, tựa lưng uốn cong ôm dáng.', 1250000.00, 50.00, 52.00, 82.00, 'ACTIVE'),
(2,  1, 'Sofa Vải Linen 3 Chỗ', 'sofa-vai-linen-3-cho', 'Đệm mút D40 đàn hồi tốt, áo bọc vải thoáng khí tháo rời dễ vệ sinh.', 12900000.00, 210.00, 90.00, 78.00, 'ACTIVE'),
(3,  2, 'Bàn Trà Mặt Đá Travertine', 'ban-tra-da-travertine', 'Mặt đá tự nhiên bo tròn an toàn cho gia đình có trẻ nhỏ.', 4200000.00, 110.00, 60.00, 38.00, 'ACTIVE'),
(4,  2, 'Bàn Ăn Gỗ Óc Chó 6 Người', 'ban-an-go-oc-cho-6', 'Cạnh vát tinh tế, chống thấm bề mặt tốt, phù hợp căn hộ 65–120m².', 9800000.00, 180.00, 90.00, 75.00, 'ACTIVE'),
(5,  3, 'Giường Ngủ Gỗ Sồi Đầu Vải', 'giuong-ngu-go-soi-dau-vai', 'Tựa đầu bọc đệm vải bố êm ái, dát giường chắc chắn không kêu cót két.', 11500000.00, 180.00, 200.00, 95.00, 'ACTIVE'),
(6,  2, 'Bàn Làm Việc Minimal 1m4', 'ban-lam-viec-minimal-1m4', 'Tích hợp khe đi dây điện gọn gàng và 2 ngăn kéo giấu mặt.', 3850000.00, 140.00, 65.00, 75.00, 'ACTIVE'),
(7,  4, 'Kệ Sách Architectural 5 Tầng', 'ke-sach-5-tang', 'Kệ gỗ 5 tầng thoáng sáng, vừa làm kệ sách vừa làm vách ngăn nhẹ.', 3650000.00, 90.00, 32.00, 185.00, 'ACTIVE'),
(8,  1, 'Ghế Thư Giãn Bouclé', 'ghe-thu-gian-boucle', 'Điểm nhấn êm ái cho góc đọc sách cạnh cửa sổ hoặc phòng ngủ master.', 4750000.00, 72.00, 76.00, 74.00, 'ACTIVE'),
(9,  1, 'Sofa Băng Kem Phòng Khách', 'sofa-bang-kem-phong-khach', 'Phom dáng thanh thoát, dễ phối bàn trà tròn hoặc vuông.', 10900000.00, 195.00, 86.00, 76.00, 'ACTIVE'),
(10, 4, 'Đèn Ngủ Để Bàn Ánh Ấm', 'den-ngu-de-ban-anh-am', 'Ánh sáng vàng dịu 2700K tạo cảm giác thư giãn dễ ngủ.', 1290000.00, 26.00, 26.00, 42.00, 'ACTIVE'),
(11, 4, 'Đèn Bàn Học & Làm Việc', 'den-ban-hoc-lam-viec', 'Tập trung ánh sáng chống chói khi đọc sách và làm việc tại nhà.', 980000.00, 22.00, 22.00, 48.00, 'ACTIVE'),
(12, 2, 'Bộ Bàn Ghế Ăn Căn Hộ 4 Chỗ', 'bo-ban-ghe-an-4-cho', 'Trọn bộ 1 bàn ăn và 4 ghế đồng bộ phong cách Bắc Âu.', 7600000.00, 140.00, 80.00, 75.00, 'ACTIVE'),
(13, 3, 'Tủ Quần Áo Cửa Lùa Gỗ Sồi', 'tu-quan-ao-cua-lua-go-soi', 'Cửa lùa tiết kiệm diện tích, chia khoang treo và xếp thông minh.', 13800000.00, 180.00, 60.00, 210.00, 'ACTIVE'),
(14, 3, 'Tủ TV Nan Gỗ Scandinavian', 'tu-tv-nan-go-scandinavian', 'Cánh nan gỗ thoáng khí cho thiết bị điện tử, có lỗ luồn dây.', 5400000.00, 160.00, 40.00, 48.00, 'ACTIVE'),
(15, 3, 'Tab Đầu Giường 2 Ngăn Kéo', 'tab-dau-giuong-2-ngan', 'Gọn gàng đặt đèn ngủ, sách và vật dụng cá nhân cạnh giường.', 1650000.00, 48.00, 40.00, 50.00, 'ACTIVE'),
(16, 1, 'Ghế Băng Dài Gỗ Sồi Lối Vào', 'ghe-bang-dai-go-soi', 'Phù hợp đặt ở hành lang thay giày hoặc cuối giường ngủ.', 2350000.00, 120.00, 38.00, 45.00, 'ACTIVE'),
(17, 1, 'Ghế Đôn Tròn Bọc Nỉ', 'ghe-don-tron-boc-ni', 'Gọn nhẹ, linh hoạt làm ghế phụ phòng khách hoặc bàn trang điểm.', 890000.00, 38.00, 38.00, 44.00, 'ACTIVE'),
(18, 2, 'Bàn Console Hành Lang Mặt Gỗ', 'ban-console-hanh-lang', 'Điểm nhấn thanh mảnh cho khu vực sảnh đón hoặc sau lưng sofa.', 3450000.00, 120.00, 32.00, 82.00, 'ACTIVE'),
(19, 4, 'Đèn Sàn Đứng Chụp Vải Linen', 'den-san-dung-chup-vai', 'Chân gỗ sồi thanh mảnh tạo chiều sâu ánh sáng ấm cho góc sofa.', 1890000.00, 38.00, 38.00, 158.00, 'ACTIVE'),
(20, 4, 'Kệ Treo Tường Gắn Nổi 2 Thanh', 'ke-treo-tuong-2-thanh', 'Trưng bày lọ gốm, sách ảnh và cây xanh nhỏ gọn trên tường.', 790000.00, 90.00, 20.00, 18.00, 'ACTIVE');

-- 3. Bien the mac dinh (20 bien the kem anh that Unsplash)
INSERT IGNORE INTO product_variants (id, product_id, sku, name, color_name, color_hex, material, price, image_url, is_active) VALUES
(1,  1,  'CHR-OAK-001', 'Ghế Gỗ Bắc Âu Oak - Gỗ Sồi', 'Gỗ Sồi', '#C29B72', 'Gỗ sồi', 1250000.00, 'https://images.unsplash.com/photo-1506439773649-6e0eb8cfb237?auto=format&fit=crop&w=900&q=80', TRUE),
(2,  2,  'SFA-LIN-002', 'Sofa Vải Linen 3 Chỗ - Xanh Rêu', 'Xanh Rêu', '#6B7559', 'Vải Linen', 12900000.00, 'https://images.unsplash.com/photo-1555041469-a586c61ea9bc?auto=format&fit=crop&w=900&q=80', TRUE),
(3,  3,  'TBL-TRV-003', 'Bàn Trà Đá Travertine - Đá Cát', 'Đá Cát', '#D8C7B2', 'Đá Travertine', 4200000.00, 'https://images.unsplash.com/photo-1532372576444-dda954194ad0?auto=format&fit=crop&w=900&q=80', TRUE),
(4,  4,  'DIN-WAL-004', 'Bàn Ăn Gỗ Óc Chó 6 Người', 'Óc Chó', '#634737', 'Gỗ óc chó', 9800000.00, 'https://images.unsplash.com/photo-1617806118233-18e1de247200?auto=format&fit=crop&w=900&q=80', TRUE),
(5,  5,  'BED-OAK-005', 'Giường Ngủ Gỗ Sồi Đầu Vải', 'Gỗ Sáng', '#CBB191', 'Gỗ sồi', 11500000.00, 'https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=900&q=80', TRUE),
(6,  6,  'DSK-OAK-006', 'Bàn Làm Việc Minimal 1m4', 'Gỗ Sồi', '#BFA07A', 'Gỗ sồi', 3850000.00, 'https://images.unsplash.com/photo-1518455027359-f3f8164ba6bd?auto=format&fit=crop&w=900&q=80', TRUE),
(7,  7,  'SHF-WAL-007', 'Kệ Sách Architectural 5 Tầng', 'Nâu Trầm', '#7A543E', 'Gỗ óc chó', 3650000.00, 'https://images.unsplash.com/photo-1594620302200-9a762244a156?auto=format&fit=crop&w=900&q=80', TRUE),
(8,  8,  'ARM-BCL-008', 'Ghế Thư Giãn Bouclé - Vàng Kem', 'Vàng Kem', '#E0C080', 'Vải Bouclé', 4750000.00, 'https://images.unsplash.com/photo-1586023492125-27b2c045efd7?auto=format&fit=crop&w=900&q=80', TRUE),
(9,  9,  'SFA-BGE-009', 'Sofa Băng Kem Phòng Khách', 'Be Sáng', '#E5DBD0', 'Vải Linen', 10900000.00, 'https://images.unsplash.com/photo-1493663284031-b7e3aefcae8e?auto=format&fit=crop&w=900&q=80', TRUE),
(10, 10, 'LMP-BED-010', 'Đèn Ngủ Để Bàn Ánh Ấm', 'Trắng Ấm', '#EFE8DD', 'Vải Linen', 1290000.00, 'https://images.unsplash.com/photo-1569428047118-ae9338065103?auto=format&fit=crop&w=900&q=80', TRUE),
(11, 11, 'LMP-DSK-011', 'Đèn Bàn Học & Làm Việc', 'Nâu Gỗ', '#B89B7A', 'Gỗ sồi', 980000.00, 'https://images.unsplash.com/photo-1564540574859-0dfb63985953?auto=format&fit=crop&w=900&q=80', TRUE),
(12, 12, 'DIN-SET-012', 'Bộ Bàn Ghế Ăn Căn Hộ 4 Chỗ', 'Gỗ Tự Nhiên', '#C4A482', 'Gỗ sồi', 7600000.00, 'https://images.unsplash.com/photo-1617806118233-18e1de247200?auto=format&fit=crop&w=900&q=80', TRUE),
(13, 13, 'WRD-OAK-013', 'Tủ Quần Áo Cửa Lùa Gỗ Sồi', 'Gỗ Sáng', '#CBB191', 'Gỗ sồi', 13800000.00, 'https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=900&q=80', TRUE),
(14, 14, 'TVC-OAK-014', 'Tủ TV Nan Gỗ Scandinavian', 'Gỗ Sồi', '#C29B72', 'Gỗ sồi', 5400000.00, 'https://images.unsplash.com/photo-1493663284031-b7e3aefcae8e?auto=format&fit=crop&w=900&q=80', TRUE),
(15, 15, 'NST-OAK-015', 'Tab Đầu Giường 2 Ngăn Kéo', 'Gỗ Sồi', '#C29B72', 'Gỗ sồi', 1650000.00, 'https://images.unsplash.com/photo-1569428047118-ae9338065103?auto=format&fit=crop&w=900&q=80', TRUE),
(16, 16, 'BCH-OAK-016', 'Ghế Băng Dài Gỗ Sồi', 'Gỗ Sồi', '#B89B7A', 'Gỗ sồi', 2350000.00, 'https://images.unsplash.com/photo-1506439773649-6e0eb8cfb237?auto=format&fit=crop&w=900&q=80', TRUE),
(17, 17, 'OTM-BGE-017', 'Ghế Đôn Tròn Bọc Nỉ', 'Be Kem', '#DDD2C2', 'Vải Bouclé', 890000.00, 'https://images.unsplash.com/photo-1586023492125-27b2c045efd7?auto=format&fit=crop&w=900&q=80', TRUE),
(18, 18, 'CON-WAL-018', 'Bàn Console Hành Lang', 'Óc Chó', '#634737', 'Gỗ óc chó', 3450000.00, 'https://images.unsplash.com/photo-1532372576444-dda954194ad0?auto=format&fit=crop&w=900&q=80', TRUE),
(19, 19, 'LMP-FLR-019', 'Đèn Sàn Đứng Chụp Vải Linen', 'Trắng Ấm', '#EFE8DD', 'Vải Linen', 1890000.00, 'https://images.unsplash.com/photo-1564540574859-0dfb63985953?auto=format&fit=crop&w=900&q=80', TRUE),
(20, 20, 'SHF-WAL-020', 'Kệ Treo Tường Gắn Nổi 2 Thanh', 'Gỗ Sồi', '#BFA07A', 'Gỗ sồi', 790000.00, 'https://images.unsplash.com/photo-1594620302200-9a762244a156?auto=format&fit=crop&w=900&q=80', TRUE);

-- 4. Ton kho (20 dong - bao gom con nhieu, sap het <= 4, va het hang = 0)
INSERT IGNORE INTO inventories (id, product_variant_id, quantity_on_hand, quantity_reserved, reorder_threshold) VALUES
(1,  1,  20, 2, 5),
(2,  2,  12, 1, 5),
(3,  3,  15, 0, 5),
(4,  4,  4,  1, 5),
(5,  5,  8,  0, 4),
(6,  6,  14, 1, 5),
(7,  7,  0,  0, 4),
(8,  8,  10, 0, 4),
(9,  9,  6,  1, 4),
(10, 10, 25, 2, 5),
(11, 11, 18, 0, 5),
(12, 12, 3,  0, 4),
(13, 13, 5,  0, 3),
(14, 14, 7,  1, 4),
(15, 15, 16, 0, 5),
(16, 16, 9,  0, 4),
(17, 17, 22, 1, 6),
(18, 18, 0,  0, 3),
(19, 19, 11, 0, 4),
(20, 20, 30, 2, 8);

-- 5. Mo hinh 3D (10 san pham co mo hinh 3D - dat tieu chi nghiem thu >= 10 SP co 3D)
INSERT IGNORE INTO model_assets (id, product_id, product_variant_id, format, file_url, thumbnail_url, default_scale, file_size_bytes, license_type, source_url, is_default) VALUES
(1,  1,  1,  'GLB', '/models/chair-oak.glb',           'https://images.unsplash.com/photo-1506439773649-6e0eb8cfb237?auto=format&fit=crop&w=400&q=80', 1.0000, 1245600, 'CC0', 'https://polyhaven.com/models', TRUE),
(2,  2,  2,  'GLB', '/models/sofa-linen.glb',          'https://images.unsplash.com/photo-1555041469-a586c61ea9bc?auto=format&fit=crop&w=400&q=80', 1.0000, 2480000, 'CC0', 'https://polyhaven.com/models', TRUE),
(3,  3,  3,  'GLB', '/models/coffee-table.glb',        'https://images.unsplash.com/photo-1532372576444-dda954194ad0?auto=format&fit=crop&w=400&q=80', 1.0000, 980400,  'CC0', 'https://polyhaven.com/models', TRUE),
(4,  4,  4,  'GLB', '/models/dining-table-walnut.glb', 'https://images.unsplash.com/photo-1617806118233-18e1de247200?auto=format&fit=crop&w=400&q=80', 1.0000, 1850200, 'CC0', 'https://quaternius.com', TRUE),
(5,  5,  5,  'GLB', '/models/bed-oak.glb',             'https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=400&q=80', 1.0000, 2120000, 'CC0', 'https://quaternius.com', TRUE),
(6,  6,  6,  'GLB', '/models/desk-minimal.glb',        'https://images.unsplash.com/photo-1518455027359-f3f8164ba6bd?auto=format&fit=crop&w=400&q=80', 1.0000, 1140000, 'CC0', 'https://kenney.nl/assets', TRUE),
(7,  7,  7,  'GLB', '/models/bookshelf-5tier.glb',     'https://images.unsplash.com/photo-1594620302200-9a762244a156?auto=format&fit=crop&w=400&q=80', 1.0000, 1320500, 'CC0', 'https://kenney.nl/assets', TRUE),
(8,  8,  8,  'GLB', '/models/armchair-boucle.glb',     'https://images.unsplash.com/photo-1586023492125-27b2c045efd7?auto=format&fit=crop&w=400&q=80', 1.0000, 1590000, 'CC0', 'https://polyhaven.com/models', TRUE),
(9,  9,  9,  'GLB', '/models/sofa-beige.glb',          'https://images.unsplash.com/photo-1493663284031-b7e3aefcae8e?auto=format&fit=crop&w=400&q=80', 1.0000, 2310000, 'CC0', 'https://polyhaven.com/models', TRUE),
(10, 10, 10, 'GLB', '/models/lamp-table-warm.glb',     'https://images.unsplash.com/photo-1569428047118-ae9338065103?auto=format&fit=crop&w=400&q=80', 1.0000, 640200,  'CC0', 'https://github.com/KhronosGroup/glTF-Sample-Assets', TRUE);
