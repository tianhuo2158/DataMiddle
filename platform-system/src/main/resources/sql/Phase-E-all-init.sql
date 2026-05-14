-- =====================================================================
-- Phase E: Routing Engine Enhancement - Full Init SQL
-- Database: hy_dt
-- Idempotent: safe to run multiple times
-- =====================================================================
USE hy_dt;

-- =====================================================================
-- Step 1: Ensure tb_warehouse has Phase-E required columns
-- =====================================================================

SET @c1 = 0;
SELECT COUNT(*) INTO @c1 FROM information_schema.columns
  WHERE table_schema='hy_dt' AND table_name='tb_warehouse' AND column_name='warehouse_category';
SET @s1 = IF(@c1=0,
  "ALTER TABLE tb_warehouse ADD COLUMN warehouse_category VARCHAR(20) NULL COMMENT 'PHYSICAL/FORWARD/VIRTUAL' AFTER iXTSY",
  "SELECT 'warehouse_category already exists'");
PREPARE stmt FROM @s1; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @c2 = 0;
SELECT COUNT(*) INTO @c2 FROM information_schema.columns
  WHERE table_schema='hy_dt' AND table_name='tb_warehouse' AND column_name='virtual_type';
SET @s2 = IF(@c2=0,
  "ALTER TABLE tb_warehouse ADD COLUMN virtual_type VARCHAR(20) NULL COMMENT 'PRESALE/CAMPAIGN/FESTIVAL/CHANNEL'",
  "SELECT 'virtual_type already exists'");
PREPARE stmt FROM @s2; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @c3 = 0;
SELECT COUNT(*) INTO @c3 FROM information_schema.columns
  WHERE table_schema='hy_dt' AND table_name='tb_warehouse' AND column_name='latitude';
SET @s3 = IF(@c3=0,
  "ALTER TABLE tb_warehouse ADD COLUMN latitude DECIMAL(10,6) NULL COMMENT 'latitude'",
  "SELECT 'latitude already exists'");
PREPARE stmt FROM @s3; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @c4 = 0;
SELECT COUNT(*) INTO @c4 FROM information_schema.columns
  WHERE table_schema='hy_dt' AND table_name='tb_warehouse' AND column_name='longitude';
SET @s4 = IF(@c4=0,
  "ALTER TABLE tb_warehouse ADD COLUMN longitude DECIMAL(10,6) NULL COMMENT 'longitude'",
  "SELECT 'longitude already exists'");
PREPARE stmt FROM @s4; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @c5 = 0;
SELECT COUNT(*) INTO @c5 FROM information_schema.columns
  WHERE table_schema='hy_dt' AND table_name='tb_warehouse' AND column_name='service_radius';
SET @s5 = IF(@c5=0,
  "ALTER TABLE tb_warehouse ADD COLUMN service_radius INT NULL COMMENT 'service radius km, for FORWARD warehouse'",
  "SELECT 'service_radius already exists'");
PREPARE stmt FROM @s5; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @c6 = 0;
SELECT COUNT(*) INTO @c6 FROM information_schema.columns
  WHERE table_schema='hy_dt' AND table_name='tb_warehouse' AND column_name='parent_warehouse_id';
SET @s6 = IF(@c6=0,
  "ALTER TABLE tb_warehouse ADD COLUMN parent_warehouse_id BIGINT NULL COMMENT 'parent physical warehouse id'",
  "SELECT 'parent_warehouse_id already exists'");
PREPARE stmt FROM @s6; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @c7 = 0;
SELECT COUNT(*) INTO @c7 FROM information_schema.columns
  WHERE table_schema='hy_dt' AND table_name='tb_warehouse' AND column_name='quota_limit';
SET @s7 = IF(@c7=0,
  "ALTER TABLE tb_warehouse ADD COLUMN quota_limit INT NULL COMMENT 'quota limit for virtual warehouse'",
  "SELECT 'quota_limit already exists'");
PREPARE stmt FROM @s7; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT 'Step 1 Done: tb_warehouse columns ready' AS status;

-- =====================================================================
-- Step 1b: Ensure sCKBM has unique index for ON DUPLICATE KEY UPDATE
-- =====================================================================

SET @idx_exists = 0;
SELECT COUNT(*) INTO @idx_exists FROM information_schema.statistics
  WHERE table_schema='hy_dt' AND table_name='tb_warehouse'
    AND index_name='uk_tb_wh_sCKBM' AND non_unique=0;
SET @idx_sql = IF(@idx_exists=0,
  'ALTER TABLE tb_warehouse ADD UNIQUE KEY uk_tb_wh_sCKBM (sCKBM)',
  "SELECT 'uk_tb_wh_sCKBM already exists'");
PREPARE stmt FROM @idx_sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT 'Step 1b Done: sCKBM unique index ready' AS status;

-- =====================================================================
-- Step 2: Insert/Update 2 physical warehouses (total warehouse)
-- =====================================================================

INSERT INTO tb_warehouse (sCKBM, sCKMC, iCKLX, iXTSY, warehouse_category,
    latitude, longitude, service_radius, sProvince, sCity, sDistrict, sBZ, dCJSJ, dXGSJ)
VALUES
  ('WH-BJ-MAIN', 'Beijing Main Warehouse', 1, 1, 'PHYSICAL',
   39.904989, 116.405285, NULL, 'Beijing', 'Beijing', 'Chaoyang', 'Beijing main physical warehouse', NOW(), NOW()),
  ('WH-SH-MAIN', 'Shanghai Main Warehouse', 1, 1, 'PHYSICAL',
   31.224361, 121.469170, NULL, 'Shanghai', 'Shanghai', 'Pudong', 'Shanghai main physical warehouse', NOW(), NOW())
ON DUPLICATE KEY UPDATE
  warehouse_category = VALUES(warehouse_category),
  latitude  = VALUES(latitude),
  longitude = VALUES(longitude),
  dXGSJ = NOW();

SELECT 'Step 2 Done: Physical warehouses ready' AS status;

-- =====================================================================
-- Step 3: Insert 6 forward warehouses with GPS coordinates
-- =====================================================================

INSERT INTO tb_warehouse (sCKBM, sCKMC, iCKLX, iXTSY, warehouse_category,
    latitude, longitude, service_radius, sProvince, sCity, sDistrict, sBZ, dCJSJ, dXGSJ)
VALUES
  -- Beijing forward warehouses
  ('FW-BJ-CHAOYANG', 'Beijing Chaoyang Forward Warehouse', 1, 1, 'FORWARD',
   39.921984, 116.443299, 15, 'Beijing', 'Beijing', 'Chaoyang',
   'Beijing Chaoyang district forward warehouse, radius 15km', NOW(), NOW()),
  ('FW-BJ-HAIDIAN', 'Beijing Haidian Forward Warehouse', 1, 1, 'FORWARD',
   39.981040, 116.307689, 12, 'Beijing', 'Beijing', 'Haidian',
   'Beijing Haidian district forward warehouse, radius 12km', NOW(), NOW()),
  -- Shanghai forward warehouses
  ('FW-SH-PUDONG', 'Shanghai Pudong Forward Warehouse', 1, 1, 'FORWARD',
   31.221508, 121.539802, 15, 'Shanghai', 'Shanghai', 'Pudong',
   'Shanghai Pudong forward warehouse, radius 15km', NOW(), NOW()),
  ('FW-SH-MINHANG', 'Shanghai Minhang Forward Warehouse', 1, 1, 'FORWARD',
   31.113136, 121.381851, 12, 'Shanghai', 'Shanghai', 'Minhang',
   'Shanghai Minhang forward warehouse, radius 12km', NOW(), NOW()),
  -- Guangzhou/Shenzhen forward warehouse
  ('FW-GZ-TIANHE', 'Guangzhou Tianhe Forward Warehouse', 1, 1, 'FORWARD',
   23.129163, 113.352779, 20, 'Guangdong', 'Guangzhou', 'Tianhe',
   'Guangzhou Tianhe forward warehouse, radius 20km', NOW(), NOW()),
  ('FW-SZ-NANSHAN', 'Shenzhen Nanshan Forward Warehouse', 1, 1, 'FORWARD',
   22.529478, 113.929605, 15, 'Guangdong', 'Shenzhen', 'Nanshan',
   'Shenzhen Nanshan forward warehouse, radius 15km', NOW(), NOW())
ON DUPLICATE KEY UPDATE
  warehouse_category = VALUES(warehouse_category),
  latitude  = VALUES(latitude),
  longitude = VALUES(longitude),
  service_radius = VALUES(service_radius),
  dXGSJ = NOW();

SELECT 'Step 3 Done: Forward warehouses (6) ready' AS status;

-- =====================================================================
-- Step 4: Insert 4 virtual warehouses (presale / festival / campaign)
-- =====================================================================

INSERT INTO tb_warehouse (sCKBM, sCKMC, iCKLX, iXTSY, warehouse_category, virtual_type,
    quota_limit, sProvince, sCity, sBZ, dCJSJ, dXGSJ)
VALUES
  ('VW-PRESALE-SPRING', 'Spring Festival Presale Virtual Warehouse', 1, 1, 'VIRTUAL', 'PRESALE',
   5000, NULL, NULL, 'Spring festival presale virtual warehouse', NOW(), NOW()),
  ('VW-FESTIVAL-618', '618 Campaign Virtual Warehouse', 1, 1, 'VIRTUAL', 'CAMPAIGN',
   10000, NULL, NULL, '618 shopping festival campaign warehouse', NOW(), NOW()),
  ('VW-FESTIVAL-1111', 'Double 11 Virtual Warehouse', 1, 1, 'VIRTUAL', 'FESTIVAL',
   20000, NULL, NULL, 'Double 11 global festival virtual warehouse', NOW(), NOW()),
  ('VW-CHANNEL-YOUZAN', 'Youzan Channel Virtual Warehouse', 1, 1, 'VIRTUAL', 'PRESALE',
   3000, NULL, NULL, 'Youzan channel dedicated virtual warehouse', NOW(), NOW())
ON DUPLICATE KEY UPDATE
  warehouse_category = VALUES(warehouse_category),
  virtual_type  = VALUES(virtual_type),
  quota_limit   = VALUES(quota_limit),
  dXGSJ = NOW();

SELECT 'Step 4 Done: Virtual warehouses (4) ready' AS status;

-- =====================================================================
-- Step 5: Ensure routing tables exist
-- =====================================================================

CREATE TABLE IF NOT EXISTS tb_stock_routing_rule (
    id                        BIGINT PRIMARY KEY AUTO_INCREMENT,
    rule_code                 VARCHAR(50)  NOT NULL UNIQUE,
    rule_name                 VARCHAR(100) NOT NULL,
    source_warehouse_category VARCHAR(20)  NULL  COMMENT 'FORWARD/VIRTUAL',
    source_warehouse_id       BIGINT       NULL  COMMENT 'NULL=all warehouses of that category',
    target_warehouse_id       BIGINT       NULL  COMMENT 'NULL=auto-select nearest physical warehouse',
    priority                  INT          NOT NULL DEFAULT 10,
    trigger_threshold         INT          NOT NULL DEFAULT 50,
    replenish_qty             INT          NULL  COMMENT 'NULL=auto 3x threshold',
    channel_tag               VARCHAR(30)  NULL  COMMENT 'CAMPAIGN/PRESALE/FESTIVAL',
    status                    INT          NOT NULL DEFAULT 1,
    remark                    VARCHAR(255) NULL,
    create_time               DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time               DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='stock routing rules';

CREATE TABLE IF NOT EXISTS tb_stock_routing_log (
    id                    BIGINT PRIMARY KEY AUTO_INCREMENT,
    log_no                VARCHAR(30)  NOT NULL UNIQUE,
    rule_id               BIGINT       NULL,
    trigger_type          VARCHAR(20)  NULL  COMMENT 'AUTO/MANUAL/ORDER',
    trigger_source        VARCHAR(50)  NULL,
    source_warehouse_id   BIGINT       NULL,
    source_warehouse_name VARCHAR(100) NULL,
    target_warehouse_id   BIGINT       NULL,
    target_warehouse_name VARCHAR(100) NULL,
    product_id            BIGINT       NULL,
    product_code          VARCHAR(50)  NULL,
    product_name          VARCHAR(100) NULL,
    requested_qty         INT          NULL,
    approved_qty          INT          NULL,
    status                VARCHAR(20)  DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/COMPLETED/REJECTED',
    operator              VARCHAR(50)  NULL,
    transfer_id           BIGINT       NULL,
    transfer_no           VARCHAR(50)  NULL,
    remark                VARCHAR(255) NULL,
    create_time           DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time           DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='stock routing execution log';

SELECT 'Step 5 Done: Routing tables ready' AS status;

-- =====================================================================
-- Step 6: Insert routing rules
-- =====================================================================

INSERT IGNORE INTO tb_stock_routing_rule
  (rule_code, rule_name, source_warehouse_category, source_warehouse_id,
   target_warehouse_id, priority, trigger_threshold, replenish_qty, channel_tag, status, remark)
VALUES
  ('RULE-FW-ALL-01', 'All Forward Warehouses Auto Replenishment',
   'FORWARD', NULL, NULL, 10, 100, 500, NULL, 1,
   'Replenish all forward warehouses from nearest physical warehouse when stock <= 100'),
  ('RULE-FW-BJ-02', 'Beijing Forward Warehouse Priority Replenishment',
   'FORWARD', NULL, NULL, 5, 80, 300, NULL, 1,
   'Beijing area forward warehouses higher priority replenishment'),
  ('RULE-FW-SH-03', 'Shanghai Forward Warehouse Priority Replenishment',
   'FORWARD', NULL, NULL, 5, 80, 300, NULL, 1,
   'Shanghai area forward warehouses higher priority replenishment'),
  ('RULE-VW-PRESALE-01', 'Presale Virtual Warehouse Quota Top-up',
   'VIRTUAL', NULL, NULL, 3, 50, 200, 'PRESALE', 1,
   'Top-up presale virtual warehouse quota when available <= 50'),
  ('RULE-VW-FESTIVAL-01', 'Festival Virtual Warehouse Replenishment',
   'VIRTUAL', NULL, NULL, 3, 30, 150, 'FESTIVAL', 1,
   'Festival virtual warehouse replenishment trigger'),
  ('RULE-VW-CAMPAIGN-01', 'Campaign Virtual Warehouse Replenishment',
   'VIRTUAL', NULL, NULL, 4, 60, 300, 'CAMPAIGN', 1,
   'Campaign virtual warehouse replenishment for promotions');

SELECT 'Step 6 Done: Routing rules ready' AS status;

-- =====================================================================
-- Step 7: Ensure tb_warehouse_stock_view has replenish_threshold column
-- =====================================================================

SET @cv = 0;
SELECT COUNT(*) INTO @cv FROM information_schema.columns
  WHERE table_schema='hy_dt' AND table_name='tb_warehouse_stock_view' AND column_name='replenish_threshold';
SET @sv = IF(@cv=0,
  'ALTER TABLE tb_warehouse_stock_view ADD COLUMN replenish_threshold INT DEFAULT 0 COMMENT auto-replenish threshold',
  "SELECT 'replenish_threshold already exists'");
PREPARE stmt FROM @sv; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Set threshold for forward/virtual warehouses
UPDATE tb_warehouse_stock_view wsv
INNER JOIN tb_warehouse w ON w.id = wsv.warehouse_id
SET wsv.replenish_threshold = CASE
    WHEN w.warehouse_category = 'FORWARD' THEN 100
    WHEN w.warehouse_category = 'VIRTUAL' THEN 50
    ELSE 0
END
WHERE w.warehouse_category IN ('FORWARD', 'VIRTUAL');

SELECT 'Step 7 Done: replenish_threshold updated' AS status;

-- Ensure unique index on tb_warehouse_stock_view for ON DUPLICATE KEY UPDATE
SET @vidx = 0;
SELECT COUNT(*) INTO @vidx FROM information_schema.statistics
  WHERE table_schema='hy_dt' AND table_name='tb_warehouse_stock_view'
    AND index_name='uk_wh_product' AND non_unique=0;
SET @vidx_sql = IF(@vidx=0,
  'ALTER TABLE tb_warehouse_stock_view ADD UNIQUE KEY uk_wh_product (warehouse_id, product_id)',
  "SELECT 'uk_wh_product already exists'");
PREPARE stmt FROM @vidx_sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- =====================================================================
-- Step 8: Initialize test stock for all warehouses
-- Cross join top 5 products with all enabled warehouses
-- =====================================================================

INSERT INTO stock (warehouse_id, product_id, legal_entity_id,
    available_quantity, locked_quantity, total_quantity, update_time)
SELECT
    w.id          AS warehouse_id,
    p.id          AS product_id,
    IFNULL(w.iFRZTID, 1) AS legal_entity_id,
    CASE
        WHEN w.warehouse_category = 'FORWARD'  THEN 200
        WHEN w.warehouse_category = 'VIRTUAL'  THEN 500
        ELSE 2000
    END           AS available_quantity,
    0             AS locked_quantity,
    CASE
        WHEN w.warehouse_category = 'FORWARD'  THEN 200
        WHEN w.warehouse_category = 'VIRTUAL'  THEN 500
        ELSE 2000
    END           AS total_quantity,
    NOW()
FROM tb_warehouse w
CROSS JOIN (
    SELECT id, product_code, product_name
    FROM tb_product
    WHERE status = 1
    LIMIT 5
) p
WHERE w.iXTSY = 1
ON DUPLICATE KEY UPDATE
    available_quantity = IF(available_quantity < 100, VALUES(available_quantity), available_quantity),
    total_quantity     = IF(total_quantity < 100, VALUES(total_quantity), total_quantity),
    update_time = NOW();

SELECT 'Step 8 Done: Test stock initialized' AS status;

-- =====================================================================
-- Step 9: Sync warehouse_stock_view for all warehouses
-- =====================================================================

INSERT INTO tb_warehouse_stock_view (warehouse_id, product_id, warehouse_name,
    warehouse_category, total_qty, available_qty, locked_qty, in_transit_qty,
    replenish_threshold, update_time)
SELECT
    s.warehouse_id,
    s.product_id,
    w.sCKMC   AS warehouse_name,
    w.warehouse_category,
    SUM(s.total_quantity)     AS total_qty,
    SUM(s.available_quantity) AS available_qty,
    SUM(s.locked_quantity)    AS locked_qty,
    0                         AS in_transit_qty,
    CASE
        WHEN w.warehouse_category = 'FORWARD' THEN 100
        WHEN w.warehouse_category = 'VIRTUAL' THEN 50
        ELSE 0
    END AS replenish_threshold,
    NOW()
FROM stock s
INNER JOIN tb_warehouse w ON w.id = s.warehouse_id
WHERE w.iXTSY = 1
GROUP BY s.warehouse_id, s.product_id, w.sCKMC, w.warehouse_category
ON DUPLICATE KEY UPDATE
    warehouse_name     = VALUES(warehouse_name),
    warehouse_category = VALUES(warehouse_category),
    total_qty          = VALUES(total_qty),
    available_qty      = VALUES(available_qty),
    locked_qty         = VALUES(locked_qty),
    in_transit_qty     = VALUES(in_transit_qty),
    replenish_threshold = VALUES(replenish_threshold),
    update_time        = VALUES(update_time);

SELECT 'Step 9 Done: warehouse_stock_view synced' AS status;

-- =====================================================================
-- Verification
-- =====================================================================

SELECT '=== Warehouse Summary ===' AS info;
SELECT warehouse_category,
       COUNT(*) AS warehouse_count,
       SUM(CASE WHEN iXTSY=1 THEN 1 ELSE 0 END) AS enabled_count
FROM tb_warehouse
GROUP BY warehouse_category
ORDER BY warehouse_category;

SELECT '=== Forward Warehouses with GPS ===' AS info;
SELECT sCKBM AS code, sCKMC AS name, warehouse_category,
       latitude, longitude, service_radius
FROM tb_warehouse
WHERE warehouse_category = 'FORWARD'
ORDER BY sCKBM;

SELECT '=== Virtual Warehouses ===' AS info;
SELECT sCKBM AS code, sCKMC AS name, virtual_type, quota_limit
FROM tb_warehouse
WHERE warehouse_category = 'VIRTUAL'
ORDER BY virtual_type;

SELECT '=== Routing Rules ===' AS info;
SELECT rule_code, rule_name, source_warehouse_category, trigger_threshold, replenish_qty, status
FROM tb_stock_routing_rule
ORDER BY priority;

SELECT '=== Stock Summary by Warehouse Category ===' AS info;
SELECT w.warehouse_category,
       COUNT(DISTINCT s.warehouse_id) AS warehouses,
       COUNT(*) AS stock_lines,
       SUM(s.available_quantity) AS total_available
FROM stock s
INNER JOIN tb_warehouse w ON w.id = s.warehouse_id
WHERE w.iXTSY = 1
GROUP BY w.warehouse_category;

SELECT '=== Available Product Codes for Testing ===' AS info;
SELECT product_code, product_name FROM tb_product WHERE status = 1 LIMIT 5;

SELECT 'Phase-E Init Complete!' AS final_status;
