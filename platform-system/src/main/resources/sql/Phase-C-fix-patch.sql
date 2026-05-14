-- =============================================================
-- Phase C Fix Patch
-- Fix missing columns in user_coupon table
-- Safe to run multiple times (idempotent)
-- Database: hy_dt
-- =============================================================
USE hy_dt;

-- Add max_discount column to user_coupon if not exists
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists
FROM information_schema.columns
WHERE table_schema = 'hy_dt'
  AND table_name   = 'user_coupon'
  AND column_name  = 'max_discount';

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE user_coupon ADD COLUMN max_discount DECIMAL(10,2) DEFAULT NULL COMMENT ''最大折扣金额''',
    'SELECT ''max_discount already exists'' AS info'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Verify user_coupon structure
SELECT COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE
FROM information_schema.columns
WHERE table_schema = 'hy_dt' AND table_name = 'user_coupon'
ORDER BY ORDINAL_POSITION;

-- Ensure test data exists in user_coupon for userId=1
INSERT IGNORE INTO `user_coupon`
    (`user_id`, `template_id`, `coupon_code`, `coupon_name`, `coupon_type`,
     `discount_amount`, `min_amount`, `use_status`, `start_time`, `end_time`)
SELECT
    1,
    id,
    coupon_code,
    coupon_name,
    coupon_type,
    discount_amount,
    min_amount,
    0,
    NOW(),
    DATE_ADD(NOW(), INTERVAL 30 DAY)
FROM coupon_template
WHERE coupon_code = 'NEWBIE50'
  AND NOT EXISTS (
      SELECT 1 FROM user_coupon WHERE user_id = 1 AND coupon_code = 'NEWBIE50'
  )
LIMIT 1;

SELECT 'user_coupon count for userId=1:' AS info, COUNT(*) AS cnt
FROM user_coupon WHERE user_id = 1;
