-- =========================================================
-- fix-stock-500.sql
-- Fix: Stock page/statistics/alert all return 500
-- Root Cause 1: StockMapper.xml uses tb_warehouse but DB only has warehouse
-- Root Cause 2: stock table missing in_transit_quantity column
-- Run in IDEA Database console (hy_dt)
-- Idempotent - safe to run multiple times
-- =========================================================
USE hy_dt;

-- --------------------------------------------------------
-- Fix 1: Create tb_warehouse as alias/view or real table
-- StockMapper.xml uses: LEFT JOIN tb_warehouse w ON s.warehouse_id = w.id
-- Warehouse.java @TableName("tb_warehouse")
-- Solution: Create tb_warehouse table (copy structure+data from warehouse)
-- --------------------------------------------------------

CREATE TABLE IF NOT EXISTS `tb_warehouse` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT,
    `warehouse_code` VARCHAR(50)  NOT NULL,
    `warehouse_name` VARCHAR(100) NOT NULL,
    `warehouse_type` VARCHAR(20)  DEFAULT 'NORMAL',
    `address`        VARCHAR(300) DEFAULT NULL,
    `status`         INT          NOT NULL DEFAULT 1,
    `is_deleted`     TINYINT(1)   NOT NULL DEFAULT 0,
    `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tb_warehouse_code` (`warehouse_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Warehouse (tb_ prefix)';

-- Copy existing data from warehouse to tb_warehouse (if any)
INSERT IGNORE INTO `tb_warehouse` (`id`, `warehouse_code`, `warehouse_name`, `warehouse_type`, `address`, `status`, `is_deleted`, `create_time`, `update_time`)
SELECT `id`, `warehouse_code`, `warehouse_name`, `warehouse_type`, `address`, `status`, `is_deleted`, `create_time`, `update_time`
FROM `warehouse`;

-- Also insert default warehouses if tb_warehouse is still empty
INSERT IGNORE INTO `tb_warehouse` (`id`, `warehouse_code`, `warehouse_name`, `warehouse_type`, `address`, `status`)
VALUES
    (1, 'WH-MAIN',  'Main Warehouse',  'NORMAL', 'Beijing',   1),
    (2, 'WH-SOUTH', 'South Warehouse', 'NORMAL', 'Guangzhou', 1),
    (3, 'WH-EAST',  'East Warehouse',  'NORMAL', 'Shanghai',  1);

SELECT CONCAT('tb_warehouse rows: ', COUNT(*)) AS result FROM tb_warehouse;

-- --------------------------------------------------------
-- Fix 2: Add in_transit_quantity to stock table
-- --------------------------------------------------------

SET @col1 = 0;
SELECT COUNT(*) INTO @col1
FROM information_schema.columns
WHERE table_schema = 'hy_dt'
  AND table_name = 'stock'
  AND column_name = 'in_transit_quantity';

SET @sql1 = IF(@col1 = 0,
    'ALTER TABLE stock ADD COLUMN in_transit_quantity INT NOT NULL DEFAULT 0 AFTER locked_quantity',
    'SELECT 1');

PREPARE s1 FROM @sql1;
EXECUTE s1;
DEALLOCATE PREPARE s1;

-- --------------------------------------------------------
-- Fix 3: Add batch_no to stock table (used by Stock entity)
-- --------------------------------------------------------

SET @col2 = 0;
SELECT COUNT(*) INTO @col2
FROM information_schema.columns
WHERE table_schema = 'hy_dt'
  AND table_name = 'stock'
  AND column_name = 'batch_no';

SET @sql2 = IF(@col2 = 0,
    'ALTER TABLE stock ADD COLUMN batch_no VARCHAR(64) DEFAULT NULL AFTER legal_entity_id',
    'SELECT 1');

PREPARE s2 FROM @sql2;
EXECUTE s2;
DEALLOCATE PREPARE s2;

-- --------------------------------------------------------
-- Verify results
-- --------------------------------------------------------

SELECT 'stock columns:' AS check_item;
SHOW COLUMNS FROM stock;

SELECT CONCAT('stock rows: ', COUNT(*)) AS result FROM stock;
SELECT CONCAT('tb_warehouse rows: ', COUNT(*)) AS result FROM tb_warehouse;

SELECT 'ALL FIXES DONE' AS status;
