-- =====================================================================
-- V3: Upgrade all 29 Apple 2026 SPUs & 70 SKUs to exact official Apple
--     product photography (1 distinct photo per product + SKU variants)
-- =====================================================================

UPDATE pms_spu SET cover_image = '/assets/products/spu-101-iphone-duo.jpg'         WHERE id = 101;
UPDATE pms_spu SET cover_image = '/assets/products/spu-102-iphone-18-pro-max.jpg'  WHERE id = 102;
UPDATE pms_spu SET cover_image = '/assets/products/spu-103-iphone-18-pro.jpg'      WHERE id = 103;
UPDATE pms_spu SET cover_image = '/assets/products/spu-104-iphone-air.jpg'         WHERE id = 104;
UPDATE pms_spu SET cover_image = '/assets/products/spu-105-iphone-17.jpg'          WHERE id = 105;
UPDATE pms_spu SET cover_image = '/assets/products/spu-106-iphone-17e.jpg'         WHERE id = 106;

UPDATE pms_spu SET cover_image = '/assets/products/spu-201-macbook-pro-14.jpg'     WHERE id = 201;
UPDATE pms_spu SET cover_image = '/assets/products/spu-202-macbook-pro-proled.jpg' WHERE id = 202;
UPDATE pms_spu SET cover_image = '/assets/products/spu-203-macbook-air.jpg'        WHERE id = 203;
UPDATE pms_spu SET cover_image = '/assets/products/spu-204-macbook-neo.jpg'        WHERE id = 204;
UPDATE pms_spu SET cover_image = '/assets/products/spu-205-mac-mini.jpg'           WHERE id = 205;
UPDATE pms_spu SET cover_image = '/assets/products/spu-206-imac.jpg'               WHERE id = 206;
UPDATE pms_spu SET cover_image = '/assets/products/spu-207-mac-studio.jpg'         WHERE id = 207;
UPDATE pms_spu SET cover_image = '/assets/products/spu-208-studio-display.jpg'     WHERE id = 208;

UPDATE pms_spu SET cover_image = '/assets/products/spu-301-ipad-pro.jpg'           WHERE id = 301;
UPDATE pms_spu SET cover_image = '/assets/products/spu-302-ipad-air.jpg'           WHERE id = 302;
UPDATE pms_spu SET cover_image = '/assets/products/spu-303-ipad-mini.jpg'          WHERE id = 303;
UPDATE pms_spu SET cover_image = '/assets/products/spu-304-ipad.jpg'               WHERE id = 304;

UPDATE pms_spu SET cover_image = '/assets/products/spu-401-watch-ultra-4.jpg'      WHERE id = 401;
UPDATE pms_spu SET cover_image = '/assets/products/spu-402-watch-series-12.jpg'    WHERE id = 402;
UPDATE pms_spu SET cover_image = '/assets/products/spu-403-watch-se-3.jpg'         WHERE id = 403;

UPDATE pms_spu SET cover_image = '/assets/products/spu-501-vision-pro.jpg'         WHERE id = 501;

UPDATE pms_spu SET cover_image = '/assets/products/spu-601-airpods-max-2.jpg'      WHERE id = 601;
UPDATE pms_spu SET cover_image = '/assets/products/spu-602-airpods-pro-3.jpg'      WHERE id = 602;
UPDATE pms_spu SET cover_image = '/assets/products/spu-603-airpods-5.jpg'          WHERE id = 603;
UPDATE pms_spu SET cover_image = '/assets/products/spu-604-homepod-mini-2.jpg'     WHERE id = 604;

UPDATE pms_spu SET cover_image = '/assets/products/spu-701-airtag.jpg'             WHERE id = 701;
UPDATE pms_spu SET cover_image = '/assets/products/spu-702-magsafe-case.jpg'       WHERE id = 702;
UPDATE pms_spu SET cover_image = '/assets/products/spu-703-iphone-duo-folio.jpg'   WHERE id = 703;

-- Sync all SKU images from their parent SPU official photo
UPDATE pms_sku k
SET image_url = s.cover_image
FROM pms_spu s
WHERE k.spu_id = s.id;

-- Apply dedicated variant-specific official photos where available
UPDATE pms_sku SET image_url = '/assets/products/sku-airpods-pro-3-red.jpg' WHERE sku_code = 'APL-APP3-RED';
UPDATE pms_sku SET image_url = '/assets/products/sku-airtag-4pack.jpg'      WHERE sku_code = 'APL-ATAG-4P';
UPDATE pms_sku SET image_url = '/assets/products/sku-iphone-duo-case.jpg'   WHERE sku_code = 'APL-CASE-DUO-SD';

-- Keep existing order item thumbnails synced to valid asset paths
UPDATE oms_order_item oi
SET image_url = k.image_url
FROM pms_sku k
WHERE oi.sku_id = k.id;
