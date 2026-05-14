-- =============================================================
-- Local DB Final Init - Supply Chain Platform Acceptance Test
-- Run ONCE before acceptance test on local machine
-- All CREATE TABLE use IF NOT EXISTS (idempotent)
-- =============================================================
USE hy_dt;

-- ------------------------------------------------------------------
-- B2: virtual_warehouse  (@TableName("virtual_warehouse"))
-- VirtualWarehouse.java fields: warehouseCode, warehouseName,
--   warehouseType, physicalWarehouseId, alertThreshold, maxCapacity,
--   status(VARCHAR), manager, remark
-- ------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `virtual_warehouse` (
    `id`                    BIGINT       NOT NULL AUTO_INCREMENT,
    `warehouse_code`        VARCHAR(50)  NOT NULL COMMENT 'Unique code',
    `warehouse_name`        VARCHAR(100) NOT NULL,
    `warehouse_type`        VARCHAR(20)  NOT NULL DEFAULT 'PRESALE' COMMENT 'PRESALE/SECKILL/GENERAL',
    `physical_warehouse_id` BIGINT       DEFAULT 0,
    `alert_threshold`       INT          DEFAULT 0,
    `max_capacity`          INT          DEFAULT 0,
    `status`                VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE/INACTIVE/ARCHIVED',
    `manager`               VARCHAR(50)  DEFAULT NULL,
    `remark`                VARCHAR(500) DEFAULT NULL,
    `is_deleted`            TINYINT(1)   NOT NULL DEFAULT 0,
    `create_time`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_warehouse_code` (`warehouse_code`),
    KEY `idx_status` (`status`),
    KEY `idx_type` (`warehouse_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Virtual Warehouse';

INSERT IGNORE INTO `virtual_warehouse`
    (`warehouse_code`, `warehouse_name`, `warehouse_type`, `physical_warehouse_id`, `alert_threshold`, `max_capacity`, `status`, `manager`, `remark`)
VALUES
    ('VW-618-2026',  '618 Presale Wh',  'PRESALE',  1, 100, 5000,  'ACTIVE',   'OpsA', '618 presale'),
    ('VW-SKL-2026',  'Seckill Wh',      'SECKILL',  1, 50,  2000,  'ACTIVE',   'OpsB', 'seckill'),
    ('VW-GEN-01',    'General Virt Wh', 'GENERAL',  2, 20,  10000, 'ACTIVE',   'OpsC', 'general'),
    ('VW-1111-2026', '1111 Presale Wh', 'PRESALE',  1, 200, 8000,  'INACTIVE', 'OpsA', 'ended'),
    ('VW-CNY-2026',  'CNY Festival Wh', 'PRESALE',  2, 150, 6000,  'ARCHIVED', 'OpsB', 'archived');

-- ------------------------------------------------------------------
-- INV: warehouse  (used by StockMapper.xml LEFT JOIN warehouse)
-- ------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `warehouse` (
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
    UNIQUE KEY `uk_warehouse_code` (`warehouse_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Warehouse';

INSERT IGNORE INTO `warehouse` (`id`, `warehouse_code`, `warehouse_name`, `warehouse_type`, `address`, `status`)
VALUES
    (1, 'WH-MAIN',  'Main Warehouse',  'NORMAL', 'Beijing',   1),
    (2, 'WH-SOUTH', 'South Warehouse', 'NORMAL', 'Guangzhou', 1),
    (3, 'WH-EAST',  'East Warehouse',  'NORMAL', 'Shanghai',  1);

-- ------------------------------------------------------------------
-- INV: stock  (@TableName("stock"))
-- Stock.java fields: warehouseId, productId, legalEntityId,
--   availableQuantity, lockedQuantity, totalQuantity, version
-- ------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `stock` (
    `id`                 BIGINT  NOT NULL AUTO_INCREMENT,
    `warehouse_id`       BIGINT  NOT NULL,
    `product_id`         BIGINT  NOT NULL,
    `legal_entity_id`    BIGINT  DEFAULT NULL,
    `available_quantity` INT     NOT NULL DEFAULT 0,
    `locked_quantity`    INT     NOT NULL DEFAULT 0,
    `total_quantity`     INT     NOT NULL DEFAULT 0,
    `version`            INT     NOT NULL DEFAULT 0,
    `create_time`        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_wh_prod_entity` (`warehouse_id`, `product_id`, `legal_entity_id`),
    KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Stock';

-- Insert 3 stock rows using real product IDs
INSERT IGNORE INTO `stock` (`warehouse_id`, `product_id`, `legal_entity_id`, `available_quantity`, `locked_quantity`, `total_quantity`, `version`)
SELECT 1, p.id, 1, 500, 10, 510, 0 FROM tb_product p WHERE p.is_deleted = 0 ORDER BY p.id ASC LIMIT 1;

INSERT IGNORE INTO `stock` (`warehouse_id`, `product_id`, `legal_entity_id`, `available_quantity`, `locked_quantity`, `total_quantity`, `version`)
SELECT 2, p.id, 1, 300,  5, 305, 0 FROM tb_product p WHERE p.is_deleted = 0 ORDER BY p.id ASC LIMIT 1;

INSERT IGNORE INTO `stock` (`warehouse_id`, `product_id`, `legal_entity_id`, `available_quantity`, `locked_quantity`, `total_quantity`, `version`)
SELECT 1, p.id, 1, 200,  0, 200, 0 FROM tb_product p WHERE p.is_deleted = 0 ORDER BY p.id DESC LIMIT 1;

-- ------------------------------------------------------------------
-- C1: member_tag (already exists, just insert data if missing)
-- member_tag fields: tag_code, tag_name, tag_level, tag_category,
--   description, is_enabled (NO status column)
-- ------------------------------------------------------------------
INSERT IGNORE INTO `member_tag` (`tag_code`, `tag_name`, `tag_level`, `tag_category`, `description`, `is_enabled`, `sort_order`)
VALUES
    ('VIP_GOLD',    'VIP Gold',     'L2', 'RFM',         'High value RFM',    1, 1),
    ('BIG_SPENDER', 'Big Spender',  'L1', 'CONSUMPTION', '30d spending>1000', 1, 2),
    ('FREQ_BUYER',  'Freq Buyer',   'L1', 'FREQUENCY',   '30d purchase>5',    1, 3),
    ('NEW_MEMBER',  'New Member',   'L1', 'LIFECYCLE',   'Registered<30days', 1, 4);

-- ------------------------------------------------------------------
-- C3: coupon_template  (@TableName("coupon_template"))
-- CouponTemplate.java fields:
--   couponCode, couponName, couponType,
--   discountAmount (BigDecimal -> discount_amount),
--   discountRate   (BigDecimal -> discount_rate),
--   minAmount      (BigDecimal -> min_amount),
--   maxDiscount    (BigDecimal -> max_discount),
--   totalQuantity  (Integer   -> total_quantity),
--   receivedQuantity, usedQuantity, perUserLimit, validDays,
--   startTime, endTime, productScope, productIds, categoryIds,
--   levelLimit, exchangePoints, description, status
-- NOTE: if table already exists with old columns (coupon_amount etc),
--       we need to add the correct columns
-- ------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `coupon_template` (
    `id`                BIGINT          NOT NULL AUTO_INCREMENT,
    `coupon_code`       VARCHAR(50)     DEFAULT NULL COMMENT 'Unique coupon code',
    `coupon_name`       VARCHAR(100)    NOT NULL,
    `coupon_type`       VARCHAR(20)     NOT NULL DEFAULT 'DISCOUNT',
    `discount_amount`   DECIMAL(10,2)   DEFAULT 0 COMMENT 'Full reduction amount',
    `discount_rate`     DECIMAL(4,2)    DEFAULT NULL COMMENT 'Discount rate e.g. 0.90',
    `min_amount`        DECIMAL(10,2)   DEFAULT 0 COMMENT 'Min purchase threshold',
    `max_discount`      DECIMAL(10,2)   DEFAULT NULL,
    `total_quantity`    INT             DEFAULT 0,
    `received_quantity` INT             DEFAULT 0,
    `used_quantity`     INT             DEFAULT 0,
    `per_user_limit`    INT             DEFAULT 1,
    `valid_days`        INT             DEFAULT NULL,
    `start_time`        DATETIME        DEFAULT NULL,
    `end_time`          DATETIME        DEFAULT NULL,
    `product_scope`     VARCHAR(20)     DEFAULT 'ALL',
    `product_ids`       VARCHAR(500)    DEFAULT NULL,
    `category_ids`      VARCHAR(500)    DEFAULT NULL,
    `level_limit`       VARCHAR(200)    DEFAULT NULL,
    `exchange_points`   INT             DEFAULT 0,
    `description`       VARCHAR(500)    DEFAULT NULL,
    `status`            INT             NOT NULL DEFAULT 1,
    `is_deleted`        TINYINT(1)      NOT NULL DEFAULT 0,
    `create_time`       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_coupon_code` (`coupon_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Coupon Template';

-- If table existed with old schema, add missing columns safely
SET @d1 = 0;
SELECT COUNT(*) INTO @d1 FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'hy_dt' AND TABLE_NAME = 'coupon_template' AND COLUMN_NAME = 'discount_amount';
SET @sql1 = IF(@d1 = 0,
    'ALTER TABLE coupon_template ADD COLUMN discount_amount DECIMAL(10,2) DEFAULT 0',
    'SELECT 1');
PREPARE s1 FROM @sql1; EXECUTE s1; DEALLOCATE PREPARE s1;

SET @d2 = 0;
SELECT COUNT(*) INTO @d2 FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'hy_dt' AND TABLE_NAME = 'coupon_template' AND COLUMN_NAME = 'min_amount';
SET @sql2 = IF(@d2 = 0,
    'ALTER TABLE coupon_template ADD COLUMN min_amount DECIMAL(10,2) DEFAULT 0',
    'SELECT 1');
PREPARE s2 FROM @sql2; EXECUTE s2; DEALLOCATE PREPARE s2;

SET @d3 = 0;
SELECT COUNT(*) INTO @d3 FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'hy_dt' AND TABLE_NAME = 'coupon_template' AND COLUMN_NAME = 'total_quantity';
SET @sql3 = IF(@d3 = 0,
    'ALTER TABLE coupon_template ADD COLUMN total_quantity INT DEFAULT 0',
    'SELECT 1');
PREPARE s3 FROM @sql3; EXECUTE s3; DEALLOCATE PREPARE s3;

SET @d4 = 0;
SELECT COUNT(*) INTO @d4 FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'hy_dt' AND TABLE_NAME = 'coupon_template' AND COLUMN_NAME = 'coupon_code';
SET @sql4 = IF(@d4 = 0,
    'ALTER TABLE coupon_template ADD COLUMN coupon_code VARCHAR(50) DEFAULT NULL',
    'SELECT 1');
PREPARE s4 FROM @sql4; EXECUTE s4; DEALLOCATE PREPARE s4;

INSERT IGNORE INTO `coupon_template`
    (`coupon_code`, `coupon_name`, `coupon_type`, `discount_amount`, `min_amount`, `total_quantity`, `start_time`, `end_time`, `status`)
VALUES
    ('NEW-USER-20', 'New Member 20 Off', 'FULL_REDUCTION', 20.00, 100.00, 1000, NOW(), DATE_ADD(NOW(), INTERVAL 90 DAY), 1),
    ('VIP-DISC-90', 'VIP 10pct Off',     'DISCOUNT',        NULL,  200.00, 500,  NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1),
    ('PROMO-30',    '200-30 Off',        'FULL_REDUCTION', 30.00, 200.00, 2000, NOW(), DATE_ADD(NOW(), INTERVAL 60 DAY), 1);

-- ------------------------------------------------------------------
-- C4: member_points  (@TableName("member_points"))
-- ------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `member_points` (
    `id`               BIGINT  NOT NULL AUTO_INCREMENT,
    `user_id`          BIGINT  NOT NULL,
    `level_code`       VARCHAR(20) DEFAULT 'NORMAL',
    `total_points`     INT     NOT NULL DEFAULT 0,
    `available_points` INT     NOT NULL DEFAULT 0,
    `frozen_points`    INT     NOT NULL DEFAULT 0,
    `used_points`      INT     NOT NULL DEFAULT 0,
    `expired_points`   INT     NOT NULL DEFAULT 0,
    `create_time`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Member Points Summary';

INSERT IGNORE INTO `member_points` (`user_id`, `level_code`, `total_points`, `available_points`, `frozen_points`, `used_points`)
SELECT id, 'NORMAL', 500, 500, 0, 0 FROM mall_user WHERE is_deleted = 0 LIMIT 5;

-- ------------------------------------------------------------------
-- E1: oms_order  (@TableName("oms_order"))
-- OmsOrder.java key field: orderStatus (Integer -> order_status tinyint)
-- NOT status VARCHAR!
-- ------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `oms_order` (
    `id`                    BIGINT          NOT NULL AUTO_INCREMENT,
    `oms_order_no`          VARCHAR(50)     NOT NULL,
    `platform_order_no`     VARCHAR(50)     DEFAULT NULL,
    `platform_type`         VARCHAR(30)     DEFAULT NULL,
    `buyer_nick`            VARCHAR(50)     DEFAULT NULL,
    `buyer_id`              VARCHAR(50)     DEFAULT NULL,
    `receiver_name`         VARCHAR(50)     DEFAULT NULL,
    `receiver_phone`        VARCHAR(20)     DEFAULT NULL,
    `receiver_province`     VARCHAR(50)     DEFAULT NULL,
    `receiver_city`         VARCHAR(50)     DEFAULT NULL,
    `receiver_district`     VARCHAR(50)     DEFAULT NULL,
    `receiver_address`      VARCHAR(300)    DEFAULT NULL,
    `total_amount`          DECIMAL(12,2)   DEFAULT 0,
    `pay_amount`            DECIMAL(12,2)   DEFAULT 0,
    `freight`               DECIMAL(12,2)   DEFAULT 0,
    `discount_amount`       DECIMAL(12,2)   DEFAULT 0,
    `order_status`          INT             NOT NULL DEFAULT 1 COMMENT '1=PENDING 2=ROUTED 3=PUSHED 4=DONE 5=ERROR',
    `pay_status`            INT             DEFAULT 1,
    `pay_time`              DATETIME        DEFAULT NULL,
    `platform_create_time`  DATETIME        DEFAULT NULL,
    `buyer_message`         VARCHAR(500)    DEFAULT NULL,
    `remark`                VARCHAR(500)    DEFAULT NULL,
    `routed_warehouse_id`   BIGINT          DEFAULT NULL,
    `routed_legal_entity_id` BIGINT         DEFAULT NULL,
    `routing_reason`        VARCHAR(200)    DEFAULT NULL,
    `routing_time`          DATETIME        DEFAULT NULL,
    `pushed_to_platform`    TINYINT(1)      DEFAULT 0,
    `platform_order_id`     BIGINT          DEFAULT NULL,
    `push_time`             DATETIME        DEFAULT NULL,
    `push_error`            VARCHAR(500)    DEFAULT NULL,
    `parent_order_id`       BIGINT          DEFAULT NULL,
    `create_by`             VARCHAR(50)     DEFAULT NULL,
    `update_by`             VARCHAR(50)     DEFAULT NULL,
    `is_deleted`            TINYINT(1)      NOT NULL DEFAULT 0,
    `create_time`           DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`           DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_oms_order_no` (`oms_order_no`),
    KEY `idx_order_status` (`order_status`),
    KEY `idx_platform_type` (`platform_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='OMS Order';

CREATE TABLE IF NOT EXISTS `oms_order_item` (
    `id`           BIGINT          NOT NULL AUTO_INCREMENT,
    `oms_order_id` BIGINT          NOT NULL,
    `oms_order_no` VARCHAR(50)     NOT NULL,
    `product_id`   BIGINT          DEFAULT NULL,
    `product_name` VARCHAR(200)    DEFAULT NULL,
    `sku_id`       VARCHAR(50)     DEFAULT NULL,
    `quantity`     INT             NOT NULL DEFAULT 1,
    `unit_price`   DECIMAL(12,2)   DEFAULT 0,
    `total_price`  DECIMAL(12,2)   DEFAULT 0,
    `create_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`oms_order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='OMS Order Item';

-- If table existed with old status VARCHAR column, add order_status INT
SET @os = 0;
SELECT COUNT(*) INTO @os FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'hy_dt' AND TABLE_NAME = 'oms_order' AND COLUMN_NAME = 'order_status';
SET @sqlos = IF(@os = 0,
    'ALTER TABLE oms_order ADD COLUMN order_status INT NOT NULL DEFAULT 1 AFTER discount_amount',
    'SELECT 1');
PREPARE sos FROM @sqlos; EXECUTE sos; DEALLOCATE PREPARE sos;

INSERT IGNORE INTO `oms_order`
    (`oms_order_no`, `platform_type`, `platform_order_no`, `buyer_nick`, `receiver_name`, `receiver_phone`,
     `receiver_address`, `receiver_city`, `receiver_province`, `total_amount`, `pay_amount`, `order_status`)
VALUES
    ('OMS20260430001', 'youzan', 'YZ-20260430-001', 'Buyer1', 'Recv1', '13800000001', 'Beijing Addr',  'Beijing',   'Beijing',  299.00, 299.00, 1),
    ('OMS20260430002', 'tmall',  'TM-20260430-001', 'Buyer2', 'Recv2', '13800000002', 'Shanghai Addr', 'Shanghai',  'Shanghai', 599.00, 599.00, 2),
    ('OMS20260430003', 'jd',     'JD-20260430-001', 'Buyer3', 'Recv3', '13800000001', 'Shenzhen Addr', 'Shenzhen',  'Guangdong',199.00, 199.00, 1);

-- =============================================================
-- Verification: Check all table counts
-- =============================================================
SELECT '=== Final Verification ===' AS info;
SELECT 'virtual_warehouse' AS tbl, COUNT(*) AS cnt FROM virtual_warehouse
UNION ALL SELECT 'warehouse',     COUNT(*) FROM warehouse
UNION ALL SELECT 'stock',         COUNT(*) FROM stock
UNION ALL SELECT 'member_tag',    COUNT(*) FROM member_tag
UNION ALL SELECT 'coupon_template', COUNT(*) FROM coupon_template
UNION ALL SELECT 'member_points', COUNT(*) FROM member_points
UNION ALL SELECT 'oms_order',     COUNT(*) FROM oms_order;
