-- ============================================================
-- UAT Round-2 Fix: All remaining DB issues
-- Run this in MySQL on hy_dt database
-- Issues fixed:
--   1. stock_alert_rule: rename min_quantity->min_threshold, max_quantity->max_threshold
--   2. mall_cart: add store_id, openid columns
--   3. mall_order: add store_id, store_name, openid columns
--   4. mall_order_item: add store_id column
--   5. mall_user: add store_id column
-- ============================================================
USE hy_dt;

SELECT 'Starting UAT Round-2 DB Fix...' AS msg;

-- ============================================================
-- FIX 1: stock_alert_rule - rename columns if old names exist
-- ============================================================
-- rename min_quantity -> min_threshold
SET @col1 = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='stock_alert_rule' AND COLUMN_NAME='min_quantity');
SET @sql1 = IF(@col1 > 0,
    'ALTER TABLE stock_alert_rule CHANGE COLUMN min_quantity min_threshold DECIMAL(18,2) DEFAULT NULL COMMENT ''最小阈值''',
    'SELECT ''stock_alert_rule.min_threshold already correct'' AS msg');
PREPARE s1 FROM @sql1; EXECUTE s1; DEALLOCATE PREPARE s1;

-- rename max_quantity -> max_threshold
SET @col2 = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='stock_alert_rule' AND COLUMN_NAME='max_quantity');
SET @sql2 = IF(@col2 > 0,
    'ALTER TABLE stock_alert_rule CHANGE COLUMN max_quantity max_threshold DECIMAL(18,2) DEFAULT NULL COMMENT ''最大阈值''',
    'SELECT ''stock_alert_rule.max_threshold already correct'' AS msg');
PREPARE s2 FROM @sql2; EXECUTE s2; DEALLOCATE PREPARE s2;

-- rename alert_enabled -> enabled
SET @col3 = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='stock_alert_rule' AND COLUMN_NAME='alert_enabled');
SET @sql3 = IF(@col3 > 0,
    'ALTER TABLE stock_alert_rule CHANGE COLUMN alert_enabled enabled TINYINT(1) DEFAULT 1 COMMENT ''是否启用''',
    'SELECT ''stock_alert_rule.enabled already correct'' AS msg');
PREPARE s3 FROM @sql3; EXECUTE s3; DEALLOCATE PREPARE s3;

SELECT 'FIX 1 done: stock_alert_rule columns checked/fixed' AS msg;

-- ============================================================
-- FIX 2: mall_cart - add store_id, openid
-- ============================================================
SET @col4 = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_cart' AND COLUMN_NAME='store_id');
SET @sql4 = IF(@col4 = 0,
    'ALTER TABLE mall_cart ADD COLUMN store_id BIGINT NULL DEFAULT 1 COMMENT ''门店ID'' AFTER id',
    'SELECT ''mall_cart.store_id already exists'' AS msg');
PREPARE s4 FROM @sql4; EXECUTE s4; DEALLOCATE PREPARE s4;

SET @col5 = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_cart' AND COLUMN_NAME='openid');
SET @sql5 = IF(@col5 = 0,
    'ALTER TABLE mall_cart ADD COLUMN openid VARCHAR(100) NULL COMMENT ''微信OpenID'' AFTER store_id',
    'SELECT ''mall_cart.openid already exists'' AS msg');
PREPARE s5 FROM @sql5; EXECUTE s5; DEALLOCATE PREPARE s5;

SELECT 'FIX 2 done: mall_cart columns checked/fixed' AS msg;

-- ============================================================
-- FIX 3: mall_order - add store_id, store_name, openid
-- ============================================================
SET @col6 = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='store_id');
SET @sql6 = IF(@col6 = 0,
    'ALTER TABLE mall_order ADD COLUMN store_id BIGINT NULL DEFAULT 1 COMMENT ''门店ID'' AFTER order_no',
    'SELECT ''mall_order.store_id already exists'' AS msg');
PREPARE s6 FROM @sql6; EXECUTE s6; DEALLOCATE PREPARE s6;

SET @col7 = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='store_name');
SET @sql7 = IF(@col7 = 0,
    'ALTER TABLE mall_order ADD COLUMN store_name VARCHAR(100) NULL COMMENT ''门店名称'' AFTER store_id',
    'SELECT ''mall_order.store_name already exists'' AS msg');
PREPARE s7 FROM @sql7; EXECUTE s7; DEALLOCATE PREPARE s7;

SET @col8 = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='openid');
SET @sql8 = IF(@col8 = 0,
    'ALTER TABLE mall_order ADD COLUMN openid VARCHAR(100) NULL COMMENT ''微信OpenID'' AFTER store_name',
    'SELECT ''mall_order.openid already exists'' AS msg');
PREPARE s8 FROM @sql8; EXECUTE s8; DEALLOCATE PREPARE s8;

SELECT 'FIX 3 done: mall_order columns checked/fixed' AS msg;

-- ============================================================
-- FIX 4: mall_order_item - add store_id
-- ============================================================
SET @col9 = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order_item' AND COLUMN_NAME='store_id');
SET @sql9 = IF(@col9 = 0,
    'ALTER TABLE mall_order_item ADD COLUMN store_id BIGINT NULL DEFAULT 1 COMMENT ''门店ID'' AFTER id',
    'SELECT ''mall_order_item.store_id already exists'' AS msg');
PREPARE s9 FROM @sql9; EXECUTE s9; DEALLOCATE PREPARE s9;

SELECT 'FIX 4 done: mall_order_item columns checked/fixed' AS msg;

-- ============================================================
-- FIX 5: mall_user - add store_id
-- ============================================================
SET @col10 = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_user' AND COLUMN_NAME='store_id');
SET @sql10 = IF(@col10 = 0,
    'ALTER TABLE mall_user ADD COLUMN store_id BIGINT NULL DEFAULT 1 COMMENT ''门店ID'' AFTER id',
    'SELECT ''mall_user.store_id already exists'' AS msg');
PREPARE s10 FROM @sql10; EXECUTE s10; DEALLOCATE PREPARE s10;

SELECT 'FIX 5 done: mall_user columns checked/fixed' AS msg;

-- ============================================================
-- FIX 6: mall_user - add union_id column (fixes T9-4 "Unknown column 'union_id'")
-- ============================================================
SET @col11 = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_user' AND COLUMN_NAME='union_id');
SET @sql11 = IF(@col11 = 0,
    'ALTER TABLE mall_user ADD COLUMN union_id VARCHAR(100) NULL COMMENT ''微信UnionID'' AFTER openid',
    'SELECT ''mall_user.union_id already exists'' AS msg');
PREPARE s11 FROM @sql11; EXECUTE s11; DEALLOCATE PREPARE s11;

-- session_key column also needed
SET @col12 = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_user' AND COLUMN_NAME='session_key');
SET @sql12 = IF(@col12 = 0,
    'ALTER TABLE mall_user ADD COLUMN session_key VARCHAR(200) NULL COMMENT ''会话密钥'' AFTER union_id',
    'SELECT ''mall_user.session_key already exists'' AS msg');
PREPARE s12 FROM @sql12; EXECUTE s12; DEALLOCATE PREPARE s12;

SELECT 'FIX 6 done: mall_user union_id/session_key columns checked/fixed' AS msg;

-- ============================================================
-- FIX 7: Insert test data for mall_points_product (fixes T10-3 "Product does not exist")
-- ============================================================
SET @ppcount = (SELECT COUNT(*) FROM mall_points_product WHERE status = 1);
SET @sql13 = IF(@ppcount = 0, 
    'INSERT INTO mall_points_product (product_name, description, product_image, required_points, product_cost, stock_quantity, daily_limit, sort_order, status, start_time, end_time, create_time, update_time) VALUES (''UAT Test Gift A'', ''Points exchange product for UAT testing'', ''https://via.placeholder.com/200'', 100, 29.90, 999, 5, 1, 1, NOW(), DATE_ADD(NOW(), INTERVAL 365 DAY), NOW(), NOW()), (''UAT Test Gift B'', ''Points exchange product B for UAT'', ''https://via.placeholder.com/200'', 200, 59.90, 999, 3, 2, 1, NOW(), DATE_ADD(NOW(), INTERVAL 365 DAY), NOW(), NOW())',
    'SELECT ''mall_points_product already has active data'' AS msg');
PREPARE s13 FROM @sql13; EXECUTE s13; DEALLOCATE PREPARE s13;

SELECT 'FIX 7 done: mall_points_product test data inserted if empty' AS msg;

-- ============================================================
-- FIX 8: Insert test data for seckill + activity_product (fixes T6-3)
-- Need at least one SeckillActivity with ActivityProduct records
-- ============================================================
-- Step 1: Insert a seckill activity in ACTIVE status (if none exist)
SET @seckill_count = (SELECT COUNT(*) FROM mall_seckill_activity WHERE status = 'ACTIVE');
SET @sql14 = IF(@seckill_count = 0,
    'INSERT INTO mall_seckill_activity (activity_name, status, seckill_start_time, seckill_end_time, create_time, update_time) VALUES (''UAT-Fixed-Seckill'', ''ACTIVE'', NOW(), DATE_ADD(NOW(), INTERVAL 2 HOUR), NOW(), NOW())',
    'SELECT ''mall_seckill_activity already has ACTIVE records'' AS msg');
PREPARE s14 FROM @sql14; EXECUTE s14; DEALLOCATE PREPARE s14;

-- Step 2: Get the seckill activity id and product id, insert activity_product if not exists
SET @act_id = (SELECT id FROM mall_seckill_activity WHERE status = 'ACTIVE' ORDER BY id ASC LIMIT 1);
SET @prod_id = (SELECT id FROM tb_product LIMIT 1);
SET @ap_count = (SELECT COUNT(*) FROM mall_activity_product WHERE activity_id = @act_id);
SET @sql15 = IF(@ap_count = 0,
    CONCAT('INSERT INTO mall_activity_product (activity_id, product_id, activity_price, activity_stock, sold_count, limit_per_user, create_time) VALUES (', @act_id, ', ', @prod_id, ', 9.90, 100, 0, 2, NOW())'),
    'SELECT ''mall_activity_product already has data'' AS msg');
PREPARE s15 FROM @sql15; EXECUTE s15; DEALLOCATE PREPARE s15;

SELECT 'FIX 8 done: seckill activity_product test data prepared' AS msg;
SELECT @act_id AS seckill_activity_id, @prod_id AS seckill_product_id;

-- ============================================================
-- FIX 9: Ensure all mall_user have enough available_points for exchange test (>=10000)
-- ============================================================
UPDATE mall_user SET available_points = 10000 WHERE COALESCE(available_points, 0) < 1000;

SELECT 'FIX 9 done: ensured mall_users have enough points (>=1000)' AS msg;

-- ============================================================
-- Verify: show current columns for key tables
-- ============================================================
SELECT TABLE_NAME, COLUMN_NAME, COLUMN_TYPE
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'hy_dt'
  AND TABLE_NAME IN ('stock_alert_rule', 'mall_cart', 'mall_order', 'mall_order_item', 'mall_user')
  AND COLUMN_NAME IN ('min_threshold','max_threshold','enabled','store_id','store_name','openid','union_id','session_key')
ORDER BY TABLE_NAME, COLUMN_NAME;

SELECT COUNT(*) AS points_product_count FROM mall_points_product WHERE status = 1;

SELECT 'All UAT Round-3 DB fixes applied successfully!' AS result;
