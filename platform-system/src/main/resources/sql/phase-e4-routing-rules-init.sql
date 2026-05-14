-- =====================================================================
-- Phase E4: Forward Warehouse Auto-Replenishment Routing Rules
-- Database: hy_dt
-- Idempotent (INSERT IGNORE + safe UPDATE)
-- =====================================================================

USE hy_dt;

-- =====================================================================
-- 1. Ensure tb_stock_routing_rule table exists
-- =====================================================================
CREATE TABLE IF NOT EXISTS tb_stock_routing_rule (
    id                      BIGINT PRIMARY KEY AUTO_INCREMENT,
    rule_code               VARCHAR(50)  NOT NULL UNIQUE,
    rule_name               VARCHAR(100) NOT NULL,
    source_warehouse_category VARCHAR(20) NULL COMMENT 'FORWARD/VIRTUAL',
    source_warehouse_id     BIGINT       NULL COMMENT 'NULL=applies to all warehouses of that category',
    target_warehouse_id     BIGINT       NULL COMMENT 'NULL=auto-select nearest physical warehouse',
    priority                INT          NOT NULL DEFAULT 10,
    trigger_threshold       INT          NOT NULL DEFAULT 50  COMMENT 'replenish when available_qty <= this value',
    replenish_qty           INT          NULL     COMMENT 'NULL=auto-calculate (3x threshold)',
    channel_tag             VARCHAR(30)  NULL     COMMENT 'CAMPAIGN/CHANNEL/PRESALE/FESTIVAL',
    status                  INT          NOT NULL DEFAULT 1,
    remark                  VARCHAR(255) NULL,
    create_time             DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time             DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存寻源路由规则';

-- =====================================================================
-- 2. Ensure tb_stock_routing_log table exists
-- =====================================================================
CREATE TABLE IF NOT EXISTS tb_stock_routing_log (
    id                    BIGINT PRIMARY KEY AUTO_INCREMENT,
    log_no                VARCHAR(30)  NOT NULL UNIQUE,
    rule_id               BIGINT       NULL,
    trigger_type          VARCHAR(20)  NULL COMMENT 'AUTO/MANUAL',
    trigger_source        VARCHAR(50)  NULL,
    source_warehouse_id   BIGINT       NULL,
    source_warehouse_name VARCHAR(100) NULL,
    target_warehouse_id   BIGINT       NULL,
    target_warehouse_name VARCHAR(100) NULL,
    product_id            BIGINT       NULL,
    requested_qty         INT          NULL,
    approved_qty          INT          NULL,
    status                VARCHAR(20)  DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/COMPLETED/REJECTED',
    operator              VARCHAR(50)  NULL,
    transfer_id           BIGINT       NULL,
    transfer_no           VARCHAR(50)  NULL,
    create_time           DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time           DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存寻源路由日志';

-- =====================================================================
-- 3. Insert routing rules for forward warehouses -> physical warehouses
--    Rule logic: when forward warehouse available_qty <= trigger_threshold,
--    auto trigger replenishment from nearest physical warehouse
-- =====================================================================

-- Rule 1: All forward warehouses -> nearest physical warehouse (general replenishment)
INSERT IGNORE INTO tb_stock_routing_rule
    (rule_code, rule_name, source_warehouse_category, source_warehouse_id,
     target_warehouse_id, priority, trigger_threshold, replenish_qty, channel_tag, status, remark)
VALUES
    ('RULE-FW-GENERAL-01', 'Forward Warehouse General Replenishment',
     'FORWARD', NULL, NULL, 10, 100, 500, NULL, 1,
     'Auto replenish all forward warehouses from physical warehouse when stock <= 100'),

    ('RULE-FW-BJ-01', 'Beijing Forward Warehouse Replenishment',
     'FORWARD', NULL, NULL, 5, 80, 300, NULL, 1,
     'Beijing forward warehouse auto replenishment, higher priority'),

    ('RULE-FW-SH-01', 'Shanghai Forward Warehouse Replenishment',
     'FORWARD', NULL, NULL, 5, 80, 300, NULL, 1,
     'Shanghai forward warehouse auto replenishment, higher priority'),

    ('RULE-VW-PRESALE-01', 'Presale Virtual Warehouse Replenishment',
     'VIRTUAL', NULL, NULL, 3, 50, 200, 'PRESALE', 1,
     'Presale virtual warehouse quota top-up when available <= 50'),

    ('RULE-VW-FESTIVAL-01', 'Festival Virtual Warehouse Replenishment',
     'VIRTUAL', NULL, NULL, 3, 30, 150, 'FESTIVAL', 1,
     'Festival virtual warehouse quota top-up'),

    ('RULE-VW-CAMPAIGN-01', 'Campaign Virtual Warehouse Replenishment',
     'VIRTUAL', NULL, NULL, 4, 60, 300, 'CAMPAIGN', 1,
     'Campaign virtual warehouse quota replenishment for promotions');

SELECT 'Phase E4: Routing rules inserted' AS status;

-- =====================================================================
-- 4. Update replenish_threshold in tb_warehouse_stock_view for forward warehouses
--    This value is used by autoRouting() to identify low-stock items
-- =====================================================================

-- Ensure replenish_threshold column exists in tb_warehouse_stock_view
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists FROM information_schema.columns
  WHERE table_schema='hy_dt' AND table_name='tb_warehouse_stock_view' AND column_name='replenish_threshold';
SET @sql = IF(@col_exists = 0,
  'ALTER TABLE tb_warehouse_stock_view ADD COLUMN replenish_threshold INT DEFAULT 50 COMMENT auto-replenish trigger threshold AFTER available_qty',
  'SELECT ''replenish_threshold already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Set thresholds for existing forward/virtual warehouse stock records
UPDATE tb_warehouse_stock_view wsv
INNER JOIN tb_warehouse w ON w.id = wsv.warehouse_id
SET wsv.replenish_threshold = CASE
    WHEN w.warehouse_category = 'FORWARD'  THEN 100
    WHEN w.warehouse_category = 'VIRTUAL'  THEN 50
    ELSE 0
END
WHERE w.warehouse_category IN ('FORWARD', 'VIRTUAL');

SELECT CONCAT('Updated replenish_threshold for forward/virtual warehouses: ',
    (SELECT COUNT(*) FROM tb_warehouse_stock_view wsv
     INNER JOIN tb_warehouse w ON w.id = wsv.warehouse_id
     WHERE w.warehouse_category IN ('FORWARD','VIRTUAL')),
    ' rows') AS status;

-- =====================================================================
-- 5. Verify routing rules
-- =====================================================================
SELECT
    rule_code,
    rule_name,
    source_warehouse_category,
    trigger_threshold,
    replenish_qty,
    channel_tag,
    status
FROM tb_stock_routing_rule
ORDER BY priority;
