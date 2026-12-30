-- Cap nhat anh that do nguoi dung cung cap vao bang product_variants (MySQL roomverse)
-- Cac anh da copy vao frontend/public/images/products/

USE roomverse;

UPDATE product_variants SET image_url = '/images/products/bed-cream-real.jpg'       WHERE id = 5;  -- Giuong ngu go soi dau vai
UPDATE product_variants SET image_url = '/images/products/desk-office.jpg'          WHERE id = 6;  -- Ban lam viec minimal 1m4
UPDATE product_variants SET image_url = '/images/products/desk-bookshelf.jpg'       WHERE id = 7;  -- Ke sach / ban hoc lien ke
UPDATE product_variants SET image_url = '/images/products/wardrobe-glass-led.jpg'   WHERE id = 13; -- Tu quan ao canh kinh den LED
UPDATE product_variants SET image_url = '/images/products/tv-wall-marble.jpg'       WHERE id = 14; -- Tu TV / vach da trang van may
UPDATE product_variants SET image_url = '/images/products/cabinet-corner-cream.jpg' WHERE id = 15; -- Tab / tu ke goc mau kem
UPDATE product_variants SET image_url = '/images/products/cabinet-kitchen-led.jpg'  WHERE id = 18; -- Tu bep / tu lanh go oc cho den LED
UPDATE product_variants SET image_url = '/images/products/tv-wall-curved.jpg'       WHERE id = 20; -- Ke / vach bo cong den LED
