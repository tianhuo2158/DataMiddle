-- ==========================================================
-- Fix Missing Tables for Acceptance Test
-- Database: hy_dt
-- Run this before acceptance test
-- ==========================================================
USE hy_dt;

-- ----------------------------------------------------------
-- B2: virtual_warehouse table
-- VirtualWarehouse entity uses @TableName("virtual_warehouse")
-- ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `virtual_warehouse` (
    `id`                    BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    `warehouse_code`        VARCHAR(50)     NOT NULL COMMENT '虚拟仓编码（唯一，如VW-618-2026）',
    `warehouse_name`        VARCHAR(100)    NOT NULL COMMENT '虚拟仓名称',
    `warehouse_type`        VARCHAR(20)     NOT NULL DEFAULT 'PRESALE'
                            COMMENT '类型: PRESALE=预售专用, SECKILL=秒杀专用, GENERAL=通用',
    `physical_warehouse_id` BIGINT          DEFAULT 0 COMMENT '关联物理仓ID（0=不绑定）',
    `alert_threshold`       INT             DEFAULT 0 COMMENT '配额告警阈值（低于此值告警）',
    `max_capacity`          INT             DEFAULT 0 COMMENT '总容量上限（0=不限）',
    `status`                VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE'
                            COMMENT '状态: ACTIVE=启用, INACTIVE=停用, ARCHIVED=归档',
    `manager`               VARCHAR(50)     DEFAULT NULL COMMENT '负责人',
    `remark`                VARCHAR(500)    DEFAULT NULL COMMENT '备注',
    `is_deleted`            TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0=正常, 1=删除',
    `create_time`           DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`           DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_warehouse_code` (`warehouse_code`),
    KEY `idx_status` (`status`),
    KEY `idx_type` (`warehouse_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='虚拟仓（逻辑配额容器，与物理仓解耦）';

-- Insert test data for virtual warehouse
INSERT IGNORE INTO `virtual_warehouse`
    (`warehouse_code`, `warehouse_name`, `warehouse_type`, `physical_warehouse_id`, `alert_threshold`, `max_capacity`, `status`, `manager`, `remark`)
VALUES
    ('VW-618-2026',  '618大促-预售专用仓',    'PRESALE',  1, 100, 5000,  'ACTIVE',   '张运营', '618活动专用虚拟仓'),
    ('VW-SKL-2026',  '秒杀活动专用仓',        'SECKILL',  1, 50,  2000,  'ACTIVE',   '李运营', '秒杀专用虚拟仓'),
    ('VW-GENERAL-01','通用虚拟仓-1',          'GENERAL',  2, 20,  10000, 'ACTIVE',   '王运营', '通用虚拟仓'),
    ('VW-1111-2026', '双11预售专用仓',        'PRESALE',  1, 200, 8000,  'INACTIVE', '张运营', '双11活动（已结束）'),
    ('VW-CNY-2026',  '春节年货预售仓',        'PRESALE',  2, 150, 6000,  'ARCHIVED', '李运营', '春节专场（已归档）');

-- ----------------------------------------------------------
-- Check stock and warehouse table existence
-- stock: @TableName("stock")
-- warehouse: used in StockMapper.xml LEFT JOIN warehouse
-- ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `stock` (
    `id`                 BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    `warehouse_id`       BIGINT          NOT NULL COMMENT '仓库ID',
    `product_id`         BIGINT          NOT NULL COMMENT '商品ID',
    `legal_entity_id`    BIGINT          DEFAULT NULL COMMENT '法人主体ID',
    `available_quantity` INT             NOT NULL DEFAULT 0 COMMENT '可用库存',
    `locked_quantity`    INT             NOT NULL DEFAULT 0 COMMENT '锁定库存',
    `total_quantity`     INT             NOT NULL DEFAULT 0 COMMENT '总库存',
    `version`            INT             NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    `create_time`        DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`        DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_warehouse_product` (`warehouse_id`, `product_id`, `legal_entity_id`),
    KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存主表';

CREATE TABLE IF NOT EXISTS `warehouse` (
    `id`              BIGINT          NOT NULL AUTO_INCREMENT COMMENT '仓库ID',
    `warehouse_code`  VARCHAR(50)     NOT NULL COMMENT '仓库编码',
    `warehouse_name`  VARCHAR(100)    NOT NULL COMMENT '仓库名称',
    `warehouse_type`  VARCHAR(20)     DEFAULT 'NORMAL' COMMENT '类型',
    `address`         VARCHAR(300)    DEFAULT NULL COMMENT '地址',
    `status`          INT             NOT NULL DEFAULT 1 COMMENT '状态: 1=正常 0=停用',
    `is_deleted`      TINYINT(1)      NOT NULL DEFAULT 0,
    `create_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_warehouse_code` (`warehouse_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓库信息表（库存模块用）';

-- Insert test data for stock
INSERT IGNORE INTO `warehouse` (`id`, `warehouse_code`, `warehouse_name`, `warehouse_type`, `address`, `status`)
VALUES
    (1, 'WH-MAIN', '主仓库', 'NORMAL', '北京市朝阳区', 1),
    (2, 'WH-SOUTH', '华南仓', 'NORMAL', '广州市天河区', 1),
    (3, 'WH-EAST',  '华东仓', 'NORMAL', '上海市浦东新区', 1);

-- Get a valid product id for stock init (use subquery to be safe)
INSERT IGNORE INTO `stock` (`warehouse_id`, `product_id`, `legal_entity_id`, `available_quantity`, `locked_quantity`, `total_quantity`, `version`)
SELECT 1, p.id, 1, 500, 10, 510, 0
FROM tb_product p
WHERE p.is_deleted = 0
LIMIT 1;

INSERT IGNORE INTO `stock` (`warehouse_id`, `product_id`, `legal_entity_id`, `available_quantity`, `locked_quantity`, `total_quantity`, `version`)
SELECT 2, p.id, 1, 300, 5, 305, 0
FROM tb_product p
WHERE p.is_deleted = 0
LIMIT 1;

INSERT IGNORE INTO `stock` (`warehouse_id`, `product_id`, `legal_entity_id`, `available_quantity`, `locked_quantity`, `total_quantity`, `version`)
SELECT 1, p.id, 1, 200, 0, 200, 0
FROM tb_product p
WHERE p.is_deleted = 0
ORDER BY p.id DESC
LIMIT 1;

-- ----------------------------------------------------------
-- C1: member_tag (already has CREATE TABLE IF NOT EXISTS in C1-member-tag-init.sql)
-- Just ensure data exists
-- ----------------------------------------------------------
INSERT IGNORE INTO `member_tag` (`tag_code`, `tag_name`, `tag_level`, `tag_category`, `description`, `is_enabled`, `sort_order`)
VALUES
    ('VIP_GOLD',     'VIP黄金会员',    'L2', 'RFM',         'RFM高价值用户',   1, 1),
    ('BIG_SPENDER',  '高消费能力',      'L1', 'CONSUMPTION', '近30天消费>1000', 1, 2),
    ('FREQ_BUYER',   '高频购买者',      'L1', 'FREQUENCY',   '近30天购买>5次',  1, 3),
    ('NEW_MEMBER',   '新会员',          'L1', 'LIFECYCLE',   '注册<30天',       1, 4);

-- ----------------------------------------------------------
-- C3: coupon_template (CouponTemplate entity uses @TableName("coupon_template"))
-- ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `coupon_template` (
    `id`              BIGINT          NOT NULL AUTO_INCREMENT,
    `coupon_name`     VARCHAR(100)    NOT NULL COMMENT '优惠券名称',
    `coupon_type`     VARCHAR(20)     NOT NULL DEFAULT 'DISCOUNT' COMMENT 'FULL_REDUCTION=满减,DISCOUNT=折扣,EXCHANGE=兑换',
    `coupon_amount`   DECIMAL(10,2)   DEFAULT 0 COMMENT '优惠金额/折扣率',
    `minimum_amount`  DECIMAL(10,2)   DEFAULT 0 COMMENT '使用门槛',
    `required_points` INT             DEFAULT 0 COMMENT '兑换所需积分（0=免费）',
    `total_count`     INT             DEFAULT 0 COMMENT '发放总数量（0=不限）',
    `used_count`      INT             DEFAULT 0 COMMENT '已使用数量',
    `start_time`      DATETIME        DEFAULT NULL COMMENT '有效期开始',
    `end_time`        DATETIME        DEFAULT NULL COMMENT '有效期结束',
    `status`          INT             NOT NULL DEFAULT 1 COMMENT '1=启用 0=停用',
    `is_deleted`      TINYINT(1)      NOT NULL DEFAULT 0,
    `create_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券模板表';

INSERT IGNORE INTO `coupon_template`
    (`id`, `coupon_name`, `coupon_type`, `coupon_amount`, `minimum_amount`, `required_points`, `total_count`, `start_time`, `end_time`, `status`)
VALUES
    (1, 'New Member Coupon',  'FULL_REDUCTION', 20.00, 100.00, 0,   1000, NOW(), DATE_ADD(NOW(), INTERVAL 90 DAY), 1),
    (2, '10 Percent Off',     'DISCOUNT',       0.90,  200.00, 500, 500,  NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1),
    (3, 'Reduce 30 on 200',   'FULL_REDUCTION', 30.00, 200.00, 0,   2000, NOW(), DATE_ADD(NOW(), INTERVAL 60 DAY), 1);

-- ----------------------------------------------------------
-- C4: member_points table
-- MemberPoints entity uses @TableName("member_points")
-- ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `member_points` (
    `id`               BIGINT          NOT NULL AUTO_INCREMENT,
    `user_id`          BIGINT          NOT NULL COMMENT '会员ID',
    `level_code`       VARCHAR(20)     DEFAULT 'NORMAL' COMMENT '等级编码',
    `total_points`     INT             NOT NULL DEFAULT 0,
    `available_points` INT             NOT NULL DEFAULT 0,
    `frozen_points`    INT             NOT NULL DEFAULT 0,
    `used_points`      INT             NOT NULL DEFAULT 0,
    `expired_points`   INT             NOT NULL DEFAULT 0,
    `create_time`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员积分汇总表';

INSERT IGNORE INTO `member_points` (`user_id`, `level_code`, `total_points`, `available_points`, `frozen_points`, `used_points`)
SELECT id, 'NORMAL', 500, 500, 0, 0
FROM mall_user
WHERE is_deleted = 0
LIMIT 5;

-- ----------------------------------------------------------
-- E1: oms_order table
-- OmsOrder entity uses @TableName("oms_order")
-- Fields: platformOrderNo, platformType, buyerNick, buyerId, receiverName/Phone/Province/City/District/Address
--         totalAmount, payAmount, freight, discountAmount, status, routingWarehouseId, routingRule, routingTime
-- ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `oms_order` (
    `id`                   BIGINT          NOT NULL AUTO_INCREMENT,
    `oms_order_no`         VARCHAR(50)     NOT NULL COMMENT 'OMS订单号',
    `platform_order_no`    VARCHAR(50)     DEFAULT NULL COMMENT '平台订单号',
    `platform_type`        VARCHAR(30)     DEFAULT NULL COMMENT '平台类型: TAOBAO/JD/PDD/MEITUAN/TEST',
    `buyer_nick`           VARCHAR(50)     DEFAULT NULL COMMENT '买家昵称',
    `buyer_id`             VARCHAR(50)     DEFAULT NULL COMMENT '买家ID',
    `receiver_name`        VARCHAR(50)     DEFAULT NULL COMMENT '收货人',
    `receiver_phone`       VARCHAR(20)     DEFAULT NULL COMMENT '收件人电话',
    `receiver_province`    VARCHAR(50)     DEFAULT NULL COMMENT '省',
    `receiver_city`        VARCHAR(50)     DEFAULT NULL COMMENT '市',
    `receiver_district`    VARCHAR(50)     DEFAULT NULL COMMENT '区',
    `receiver_address`     VARCHAR(300)    DEFAULT NULL COMMENT '详细地址',
    `total_amount`         DECIMAL(12,2)   DEFAULT 0 COMMENT '订单总金额',
    `pay_amount`           DECIMAL(12,2)   DEFAULT 0 COMMENT '实付金额',
    `freight`              DECIMAL(12,2)   DEFAULT 0 COMMENT '运费',
    `discount_amount`      DECIMAL(12,2)   DEFAULT 0 COMMENT '优惠金额',
    `status`               VARCHAR(20)     NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/ROUTING/ROUTED/PICKING/SHIPPED/DONE/CANCELLED',
    `routing_warehouse_id` BIGINT          DEFAULT NULL COMMENT '路由仓库ID',
    `routing_rule`         VARCHAR(100)    DEFAULT NULL COMMENT '路由规则',
    `routing_time`         DATETIME        DEFAULT NULL COMMENT '路由时间',
    `is_deleted`           TINYINT(1)      NOT NULL DEFAULT 0,
    `create_time`          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_oms_order_no` (`oms_order_no`),
    KEY `idx_status` (`status`),
    KEY `idx_platform_type` (`platform_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='OMS统一订单表';

CREATE TABLE IF NOT EXISTS `oms_order_item` (
    `id`              BIGINT          NOT NULL AUTO_INCREMENT,
    `oms_order_id`    BIGINT          NOT NULL,
    `oms_order_no`    VARCHAR(50)     NOT NULL,
    `product_id`      BIGINT          DEFAULT NULL,
    `product_name`    VARCHAR(200)    DEFAULT NULL,
    `sku_id`          VARCHAR(50)     DEFAULT NULL,
    `quantity`        INT             NOT NULL DEFAULT 1,
    `unit_price`      DECIMAL(12,2)   DEFAULT 0,
    `total_price`     DECIMAL(12,2)   DEFAULT 0,
    `create_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`oms_order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='OMS订单明细表';

-- Insert test OMS orders
INSERT IGNORE INTO `oms_order`
    (`oms_order_no`, `platform_type`, `platform_order_no`, `buyer_nick`, `receiver_name`, `receiver_phone`, `receiver_address`, `receiver_city`, `receiver_province`, `total_amount`, `status`)
VALUES
    ('OMS20260430001', 'youzan', 'YZ-20260430-001', 'TestBuyer1', 'Test User',  '13800000001', 'Beijing Test Address',   'Beijing',  'Beijing',  299.00, 'PENDING'),
    ('OMS20260430002', 'tmall',  'TM-20260430-001', 'TestBuyer2', 'Test User2', '13800000002', 'Shanghai Test Address',  'Shanghai', 'Shanghai', 599.00, 'ROUTING'),
    ('OMS20260430003', 'jd',     'JD-20260430-001', 'TestBuyer3', 'Test User',  '13800000001', 'Shenzhen Test Address',  'Shenzhen', 'Guangdong',199.00, 'PENDING');

-- ----------------------------------------------------------
-- Verification
-- ----------------------------------------------------------
SELECT '=== Table Count Check ===' AS info;
SELECT 'virtual_warehouse' AS tbl, COUNT(*) AS cnt FROM virtual_warehouse
UNION ALL SELECT 'stock', COUNT(*) FROM stock
UNION ALL SELECT 'warehouse', COUNT(*) FROM warehouse
UNION ALL SELECT 'member_tag', COUNT(*) FROM member_tag
UNION ALL SELECT 'coupon_template', COUNT(*) FROM coupon_template
UNION ALL SELECT 'member_points', COUNT(*) FROM member_points
UNION ALL SELECT 'oms_order', COUNT(*) FROM oms_order;
