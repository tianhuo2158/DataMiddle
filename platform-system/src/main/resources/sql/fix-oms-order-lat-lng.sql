-- =====================================================================
-- Fix: Add receiver_lat/receiver_lng to oms_order (NOT tb_oms_order)
-- Database: hy_dt
-- =====================================================================
USE hy_dt;

SET @col_lat = 0;
SELECT COUNT(*) INTO @col_lat FROM information_schema.columns
  WHERE table_schema = 'hy_dt' AND table_name = 'oms_order' AND column_name = 'receiver_lat';
SET @sql_lat = IF(@col_lat = 0,
  'ALTER TABLE oms_order ADD COLUMN receiver_lat DECIMAL(10,6) NULL COMMENT "receiver address latitude" AFTER receiver_address',
  'SELECT "receiver_lat already exists"');
PREPARE stmt FROM @sql_lat; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_lng = 0;
SELECT COUNT(*) INTO @col_lng FROM information_schema.columns
  WHERE table_schema = 'hy_dt' AND table_name = 'oms_order' AND column_name = 'receiver_lng';
SET @sql_lng = IF(@col_lng = 0,
  'ALTER TABLE oms_order ADD COLUMN receiver_lng DECIMAL(10,6) NULL COMMENT "receiver address longitude" AFTER receiver_lat',
  'SELECT "receiver_lng already exists"');
PREPARE stmt FROM @sql_lng; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Verify
SELECT column_name, column_type, is_nullable
FROM information_schema.columns
WHERE table_schema = 'hy_dt' AND table_name = 'oms_order'
  AND column_name IN ('receiver_lat', 'receiver_lng');
