-- =====================================================================
-- A3+A4: Warehouse Extension - tb_warehouse field extension + init data
-- Phase A Core Foundation
-- Database: hy_dt
-- =====================================================================

USE hy_dt;

-- =====================================================================
-- A3: ALTER TABLE tb_warehouse (add new fields, idempotent)
-- =====================================================================

-- warehouse_category
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists FROM information_schema.columns
  WHERE table_schema='hy_dt' AND table_name='tb_warehouse' AND column_name='warehouse_category';
SET @sql = IF(@col_exists = 0,
  'ALTER TABLE tb_warehouse ADD COLUMN warehouse_category VARCHAR(20) NULL COMMENT ''PHYSICAL/VIRTUAL/FORWARD/TRANSIT'' AFTER sCKMC',
  'SELECT ''warehouse_category already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- virtual_type
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists FROM information_schema.columns
  WHERE table_schema='hy_dt' AND table_name='tb_warehouse' AND column_name='virtual_type';
SET @sql = IF(@col_exists = 0,
  'ALTER TABLE tb_warehouse ADD COLUMN virtual_type VARCHAR(30) NULL COMMENT ''PRESALE/CAMPAIGN/CHANNEL/FESTIVAL/INFLIGHT/RESERVED'' AFTER warehouse_category',
  'SELECT ''virtual_type already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- latitude
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists FROM information_schema.columns
  WHERE table_schema='hy_dt' AND table_name='tb_warehouse' AND column_name='latitude';
SET @sql = IF(@col_exists = 0,
  'ALTER TABLE tb_warehouse ADD COLUMN latitude DECIMAL(10,6) NULL COMMENT ''精确纬度'' AFTER virtual_type',
  'SELECT ''latitude already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- longitude
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists FROM information_schema.columns
  WHERE table_schema='hy_dt' AND table_name='tb_warehouse' AND column_name='longitude';
SET @sql = IF(@col_exists = 0,
  'ALTER TABLE tb_warehouse ADD COLUMN longitude DECIMAL(10,6) NULL COMMENT ''精确经度'' AFTER latitude',
  'SELECT ''longitude already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- service_radius
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists FROM information_schema.columns
  WHERE table_schema='hy_dt' AND table_name='tb_warehouse' AND column_name='service_radius';
SET @sql = IF(@col_exists = 0,
  'ALTER TABLE tb_warehouse ADD COLUMN service_radius INT NULL COMMENT ''前置仓服务半径(km)'' AFTER longitude',
  'SELECT ''service_radius already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- parent_warehouse_id
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists FROM information_schema.columns
  WHERE table_schema='hy_dt' AND table_name='tb_warehouse' AND column_name='parent_warehouse_id';
SET @sql = IF(@col_exists = 0,
  'ALTER TABLE tb_warehouse ADD COLUMN parent_warehouse_id BIGINT NULL COMMENT ''所属总仓ID'' AFTER service_radius',
  'SELECT ''parent_warehouse_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- quota_limit
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists FROM information_schema.columns
  WHERE table_schema='hy_dt' AND table_name='tb_warehouse' AND column_name='quota_limit';
SET @sql = IF(@col_exists = 0,
  'ALTER TABLE tb_warehouse ADD COLUMN quota_limit INT NULL COMMENT ''配额上限（虚拟仓使用）'' AFTER parent_warehouse_id',
  'SELECT ''quota_limit already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- index on warehouse_category
SET @idx_exists = 0;
SELECT COUNT(*) INTO @idx_exists FROM information_schema.statistics
  WHERE table_schema='hy_dt' AND table_name='tb_warehouse' AND index_name='idx_warehouse_category';
SET @sql = IF(@idx_exists = 0,
  'ALTER TABLE tb_warehouse ADD KEY idx_warehouse_category (warehouse_category)',
  'SELECT ''idx_warehouse_category already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT 'A3: tb_warehouse field extension done' AS status;

-- =====================================================================
-- A4: Init data - 6 forward warehouses + 8 virtual warehouses
-- =====================================================================

-- Forward Warehouses (6 major cities)
INSERT IGNORE INTO tb_warehouse
  (sCKBM, sCKMC, warehouse_category, iCKLX, latitude, longitude, service_radius, iXTSY, dCJSJ, dXGSJ)
VALUES
  ('FW-BJ-01',  'Beijing Forward Warehouse',    'FORWARD', 4,  39.904989,  116.405285, 50, 1, NOW(), NOW()),
  ('FW-SH-01',  'Shanghai Forward Warehouse',   'FORWARD', 4,  31.232897,  121.473765, 50, 1, NOW(), NOW()),
  ('FW-GZ-01',  'Guangzhou Forward Warehouse',  'FORWARD', 4,  23.124908,  113.280637, 50, 1, NOW(), NOW()),
  ('FW-CD-01',  'Chengdu Forward Warehouse',    'FORWARD', 4,  30.572269,  104.066541, 60, 1, NOW(), NOW()),
  ('FW-XJ-01',  'Urumqi Forward Warehouse',     'FORWARD', 4,  43.793759,   87.627704, 80, 1, NOW(), NOW()),
  ('FW-KM-01',  'Kunming Forward Warehouse',    'FORWARD', 4,  25.045806,  102.679607, 60, 1, NOW(), NOW());

-- Virtual Warehouses (8: presale/festival/campaign/channel)
INSERT IGNORE INTO tb_warehouse
  (sCKBM, sCKMC, warehouse_category, virtual_type, iCKLX, iXTSY, dCJSJ, dXGSJ)
VALUES
  ('VW-PRESALE-01',        'Presale General Virtual Warehouse',  'VIRTUAL', 'PRESALE',  5, 1, NOW(), NOW()),
  ('VW-FESTIVAL-GURBAN',   'Gurban Festival Virtual Warehouse',  'VIRTUAL', 'FESTIVAL', 5, 1, NOW(), NOW()),
  ('VW-FESTIVAL-TIBETAN',  'Tibetan New Year Virtual Warehouse', 'VIRTUAL', 'FESTIVAL', 5, 1, NOW(), NOW()),
  ('VW-FESTIVAL-TORCH',    'Torch Festival Virtual Warehouse',   'VIRTUAL', 'FESTIVAL', 5, 1, NOW(), NOW()),
  ('VW-CAMPAIGN-TMALL',    'Tmall Campaign Virtual Warehouse',   'VIRTUAL', 'CAMPAIGN', 5, 1, NOW(), NOW()),
  ('VW-CAMPAIGN-JD',       'JD Campaign Virtual Warehouse',      'VIRTUAL', 'CAMPAIGN', 5, 1, NOW(), NOW()),
  ('VW-CHANNEL-TMALL',     'Tmall Channel Virtual Warehouse',    'VIRTUAL', 'CHANNEL',  5, 1, NOW(), NOW()),
  ('VW-CHANNEL-JD',        'JD Channel Virtual Warehouse',       'VIRTUAL', 'CHANNEL',  5, 1, NOW(), NOW());

SELECT 'A4: forward + virtual warehouse init data done' AS status;

-- Verify result
SELECT
  warehouse_category,
  COUNT(*) AS cnt,
  GROUP_CONCAT(sCKBM ORDER BY sCKBM SEPARATOR ', ') AS warehouse_codes
FROM tb_warehouse
WHERE sCKBM LIKE 'FW-%' OR sCKBM LIKE 'VW-%'
GROUP BY warehouse_category;
