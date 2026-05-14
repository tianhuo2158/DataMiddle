-- Fix: Add missing seckill columns to mall_order table
-- Run this in hy_dt database

USE hy_dt;

-- Add seckill_activity_id column if not exists
SET @col1_exists = 0;
SELECT COUNT(*) INTO @col1_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'mall_order'
  AND COLUMN_NAME = 'seckill_activity_id';

SET @sql1 = IF(@col1_exists = 0,
    'ALTER TABLE mall_order ADD COLUMN seckill_activity_id BIGINT NULL COMMENT ''秒杀活动ID（非秒杀订单为NULL）'' AFTER logistics_no',
    'SELECT ''seckill_activity_id already exists''');
PREPARE stmt1 FROM @sql1;
EXECUTE stmt1;
DEALLOCATE PREPARE stmt1;

-- Add seckill_product_id column if not exists
SET @col2_exists = 0;
SELECT COUNT(*) INTO @col2_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'mall_order'
  AND COLUMN_NAME = 'seckill_product_id';

SET @sql2 = IF(@col2_exists = 0,
    'ALTER TABLE mall_order ADD COLUMN seckill_product_id BIGINT NULL COMMENT ''秒杀商品ID（activity_product.id）'' AFTER seckill_activity_id',
    'SELECT ''seckill_product_id already exists''');
PREPARE stmt2 FROM @sql2;
EXECUTE stmt2;
DEALLOCATE PREPARE stmt2;

-- Verify
SELECT COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE, COLUMN_COMMENT
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'mall_order'
  AND COLUMN_NAME IN ('seckill_activity_id', 'seckill_product_id');
