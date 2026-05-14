-- =====================================================================
-- Virtual Warehouse Init SQL
-- Database: hy_dt
-- Idempotent
-- =====================================================================
USE hy_dt;

-- 1. virtual_warehouse table
CREATE TABLE IF NOT EXISTS virtual_warehouse (
    id                    BIGINT       PRIMARY KEY AUTO_INCREMENT,
    warehouse_code        VARCHAR(50)  NOT NULL UNIQUE,
    warehouse_name        VARCHAR(100) NOT NULL,
    warehouse_type        VARCHAR(20)  NOT NULL DEFAULT 'GENERAL' COMMENT 'PRESALE/SECKILL/FESTIVAL/CAMPAIGN/GENERAL',
    physical_warehouse_id BIGINT       NULL     COMMENT 'linked physical warehouse id (from tb_warehouse)',
    alert_threshold       INT          NOT NULL DEFAULT 10,
    max_capacity          INT          NOT NULL DEFAULT 0 COMMENT '0=unlimited',
    status                VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE/INACTIVE/ARCHIVED',
    manager               VARCHAR(50)  NULL,
    remark                VARCHAR(255) NULL,
    is_deleted            TINYINT      NOT NULL DEFAULT 0,
    create_time           DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time           DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_type (warehouse_type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='虚拟仓';

-- 2. virtual_warehouse_quota table
CREATE TABLE IF NOT EXISTS virtual_warehouse_quota (
    id                BIGINT       PRIMARY KEY AUTO_INCREMENT,
    warehouse_id      BIGINT       NOT NULL COMMENT 'virtual_warehouse.id',
    product_id        BIGINT       NOT NULL COMMENT 'product id',
    total_quota       INT          NOT NULL DEFAULT 0,
    reserved_qty      INT          NOT NULL DEFAULT 0,
    confirmed_qty     INT          NOT NULL DEFAULT 0,
    released_qty      INT          NOT NULL DEFAULT 0,
    remark            VARCHAR(255) NULL,
    is_deleted        TINYINT      NOT NULL DEFAULT 0,
    create_time       DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time       DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_wh_prod (warehouse_id, product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='虚拟仓配额';

-- 3. Get a valid physical warehouse id from tb_warehouse
-- Use first PHYSICAL warehouse as the bound warehouse
SET @phys_id = (SELECT id FROM tb_warehouse WHERE warehouse_category = 'PHYSICAL' AND iXTSY = 1 LIMIT 1);
SET @phys_id = IFNULL(@phys_id, 1);

-- 4. Insert virtual warehouses (idempotent)
INSERT IGNORE INTO virtual_warehouse
    (warehouse_code, warehouse_name, warehouse_type, physical_warehouse_id,
     alert_threshold, max_capacity, status, manager, remark)
VALUES
    ('VW-PRESALE-2026',   'Presale Virtual Warehouse 2026',   'PRESALE',  @phys_id, 20, 5000,  'ACTIVE', 'ops-team', 'Presale quota container'),
    ('VW-SECKILL-2026',   'Seckill Virtual Warehouse 2026',   'SECKILL',  @phys_id, 10, 2000,  'ACTIVE', 'ops-team', 'Flash sale quota container'),
    ('VW-FESTIVAL-618',   'Festival 618 Virtual Warehouse',   'FESTIVAL', @phys_id, 30, 10000, 'ACTIVE', 'ops-team', '618 festival campaign warehouse'),
    ('VW-CAMPAIGN-2026',  'Campaign Virtual Warehouse 2026',  'CAMPAIGN', @phys_id, 15, 3000,  'ACTIVE', 'ops-team', 'General campaign warehouse'),
    ('VW-GENERAL-01',     'General Virtual Warehouse 01',     'GENERAL',  @phys_id, 10, 0,     'ACTIVE', 'ops-team', 'General purpose virtual warehouse');

-- 5. Insert quota records for each virtual warehouse (using first available product)
SET @prod_id = (SELECT id FROM tb_product WHERE status = 1 LIMIT 1);
SET @prod_id = IFNULL(@prod_id, 1);

INSERT IGNORE INTO virtual_warehouse_quota
    (warehouse_id, product_id, total_quota, reserved_qty, confirmed_qty, released_qty, remark)
SELECT
    vw.id,
    @prod_id,
    500,
    50,
    0,
    0,
    CONCAT('Initial quota for ', vw.warehouse_code)
FROM virtual_warehouse vw
WHERE vw.is_deleted = 0;

SELECT 'virtual_warehouse init done' AS status;
SELECT id, warehouse_code, warehouse_type, status FROM virtual_warehouse;
SELECT COUNT(*) AS quota_rows FROM virtual_warehouse_quota;
