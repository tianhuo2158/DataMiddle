-- UAT Fix: Ensure stock_alert_rule table has correct column names
-- Error: Unknown column 'r.min_threshold' in 'field list'
-- This means the DB table may have old column names: min_quantity/max_quantity

USE hy_dt;

-- Check current columns in stock_alert_rule
SELECT COLUMN_NAME, DATA_TYPE 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = 'hy_dt' AND TABLE_NAME = 'stock_alert_rule'
ORDER BY ORDINAL_POSITION;

-- ----------------------------------------------------------------
-- FIX: If table has min_quantity/max_quantity, rename to min_threshold/max_threshold
-- ----------------------------------------------------------------

-- Step 1: rename min_quantity -> min_threshold (if exists)
SET @col_min_qty = 0;
SELECT COUNT(*) INTO @col_min_qty 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = 'hy_dt' AND TABLE_NAME = 'stock_alert_rule' AND COLUMN_NAME = 'min_quantity';

SET @sql_min = IF(@col_min_qty > 0,
    'ALTER TABLE stock_alert_rule CHANGE COLUMN min_quantity min_threshold DECIMAL(18,2) DEFAULT NULL COMMENT ''最小阈值''',
    'SELECT ''min_threshold already exists, skip'' AS msg'
);
PREPARE stmt_min FROM @sql_min;
EXECUTE stmt_min;
DEALLOCATE PREPARE stmt_min;

-- Step 2: rename max_quantity -> max_threshold (if exists)
SET @col_max_qty = 0;
SELECT COUNT(*) INTO @col_max_qty 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = 'hy_dt' AND TABLE_NAME = 'stock_alert_rule' AND COLUMN_NAME = 'max_quantity';

SET @sql_max = IF(@col_max_qty > 0,
    'ALTER TABLE stock_alert_rule CHANGE COLUMN max_quantity max_threshold DECIMAL(18,2) DEFAULT NULL COMMENT ''最大阈值''',
    'SELECT ''max_threshold already exists, skip'' AS msg'
);
PREPARE stmt_max FROM @sql_max;
EXECUTE stmt_max;
DEALLOCATE PREPARE stmt_max;

-- Step 3: rename alert_enabled -> enabled (if exists)
SET @col_alert_en = 0;
SELECT COUNT(*) INTO @col_alert_en
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = 'hy_dt' AND TABLE_NAME = 'stock_alert_rule' AND COLUMN_NAME = 'alert_enabled';

SET @sql_en = IF(@col_alert_en > 0,
    'ALTER TABLE stock_alert_rule CHANGE COLUMN alert_enabled enabled TINYINT(1) DEFAULT 1 COMMENT ''是否启用''',
    'SELECT ''enabled already correct, skip'' AS msg'
);
PREPARE stmt_en FROM @sql_en;
EXECUTE stmt_en;
DEALLOCATE PREPARE stmt_en;

-- ----------------------------------------------------------------
-- Ensure stock_alert_rule has sample data for testing
-- ----------------------------------------------------------------
INSERT IGNORE INTO stock_alert_rule 
    (id, rule_name, rule_type, alert_level, scope, warehouse_id, product_id, min_threshold, max_threshold, enabled, create_time, update_time)
VALUES
    (1, 'Global Low Stock Alert', 'LOW_STOCK', 'HIGH', 'GLOBAL', NULL, NULL, 10, 10000, 1, NOW(), NOW()),
    (2, 'Warehouse 1 Alert', 'LOW_STOCK', 'NORMAL', 'WAREHOUSE', 1, NULL, 5, 50000, 1, NOW(), NOW());

-- Verify final state
SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = 'hy_dt' AND TABLE_NAME = 'stock_alert_rule'
ORDER BY ORDINAL_POSITION;

SELECT COUNT(*) AS alert_rule_count FROM stock_alert_rule;

-- ----------------------------------------------------------------
-- Fix seckill: ensure mall_seckill_activity has correct schema
-- ----------------------------------------------------------------
-- Check if seckill_start_time column exists
SET @col_sst = 0;
SELECT COUNT(*) INTO @col_sst
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'hy_dt' AND TABLE_NAME = 'mall_seckill_activity' AND COLUMN_NAME = 'seckill_start_time';

SET @sql_sst = IF(@col_sst = 0,
    'ALTER TABLE mall_seckill_activity ADD COLUMN seckill_start_time DATETIME DEFAULT NULL COMMENT ''秒杀开始时间'' AFTER session_date',
    'SELECT ''seckill_start_time already exists'' AS msg'
);
PREPARE stmt_sst FROM @sql_sst;
EXECUTE stmt_sst;
DEALLOCATE PREPARE stmt_sst;

SET @col_set = 0;
SELECT COUNT(*) INTO @col_set
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'hy_dt' AND TABLE_NAME = 'mall_seckill_activity' AND COLUMN_NAME = 'seckill_end_time';

SET @sql_set = IF(@col_set = 0,
    'ALTER TABLE mall_seckill_activity ADD COLUMN seckill_end_time DATETIME DEFAULT NULL COMMENT ''秒杀结束时间'' AFTER seckill_start_time',
    'SELECT ''seckill_end_time already exists'' AS msg'
);
PREPARE stmt_set FROM @sql_set;
EXECUTE stmt_set;
DEALLOCATE PREPARE stmt_set;

SELECT 'UAT fix SQL completed successfully' AS result;
