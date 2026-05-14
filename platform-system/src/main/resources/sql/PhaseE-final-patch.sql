-- =====================================================================
-- Phase E Final Patch: Add receiver_lat/receiver_lng to tb_oms_order
-- Database: hy_dt
-- Purpose: Enable Haversine precise routing when routing by order ID
-- Idempotent: safe to run multiple times
-- =====================================================================
USE hy_dt;

-- Add receiver_lat column to tb_oms_order
SET @col_lat = 0;
SELECT COUNT(*) INTO @col_lat FROM information_schema.columns
  WHERE table_schema = 'hy_dt' AND table_name = 'tb_oms_order' AND column_name = 'receiver_lat';
SET @sql_lat = IF(@col_lat = 0,
  'ALTER TABLE tb_oms_order ADD COLUMN receiver_lat DECIMAL(10,6) NULL COMMENT "receiver address latitude for Haversine routing" AFTER receiver_address',
  'SELECT "receiver_lat already exists"');
PREPARE stmt FROM @sql_lat; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Add receiver_lng column to tb_oms_order
SET @col_lng = 0;
SELECT COUNT(*) INTO @col_lng FROM information_schema.columns
  WHERE table_schema = 'hy_dt' AND table_name = 'tb_oms_order' AND column_name = 'receiver_lng';
SET @sql_lng = IF(@col_lng = 0,
  'ALTER TABLE tb_oms_order ADD COLUMN receiver_lng DECIMAL(10,6) NULL COMMENT "receiver address longitude for Haversine routing" AFTER receiver_lat',
  'SELECT "receiver_lng already exists"');
PREPARE stmt FROM @sql_lng; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Verify tb_warehouse has forward warehouses with lat/lng
SELECT
  id, sCKBM AS warehouse_code, sCKMC AS warehouse_name,
  warehouse_category, virtual_type,
  latitude, longitude, service_radius, parent_warehouse_id
FROM tb_warehouse
WHERE warehouse_category IN ('FORWARD', 'VIRTUAL')
ORDER BY warehouse_category, id;

-- Show oms orders with/without coords
SELECT
  COUNT(*) AS total_orders,
  SUM(CASE WHEN receiver_lat IS NOT NULL THEN 1 ELSE 0 END) AS orders_with_gps,
  SUM(CASE WHEN receiver_lat IS NULL THEN 1 ELSE 0 END) AS orders_without_gps
FROM tb_oms_order;
