-- =============================================================
-- C4 积分营销规则初始化 SQL
-- 数据库: hy_dt
-- 包含:
--   mall_points             (积分变动明细, MallMemberPoints @TableName)
--   tb_member_points_log    (积分日志 TB表, MallMemberPointsLog)
--   mall_points_product     (积分兑换商品, MallPointsProduct)
--   mall_points_exchange    (积分兑换记录, MallPointsExchange)
-- 幂等执行：CREATE TABLE IF NOT EXISTS
-- =============================================================
USE hy_dt;

-- -------------------------------------------------------------
-- 1. mall_points (积分变动流水)
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_points` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT,
    `user_id`        BIGINT       NOT NULL COMMENT '用户ID',
    `openid`         VARCHAR(64)  DEFAULT NULL COMMENT '微信OpenID',
    `type`           TINYINT      NOT NULL COMMENT '1=获得 2=使用 3=过期 4=退回',
    `points`         INT          NOT NULL COMMENT '积分数（正增负减）',
    `balance_before` INT          NOT NULL DEFAULT 0 COMMENT '变动前余额',
    `balance_after`  INT          NOT NULL DEFAULT 0 COMMENT '变动后余额',
    `source_type`    VARCHAR(30)  DEFAULT NULL COMMENT 'ORDER/SIGN/ACTIVITY/EXCHANGE/MANUAL',
    `source_id`      BIGINT       DEFAULT NULL COMMENT '来源ID',
    `source_no`      VARCHAR(64)  DEFAULT NULL COMMENT '来源单号',
    `reason`         VARCHAR(200) DEFAULT NULL COMMENT '备注/原因',
    `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_type` (`user_id`, `type`),
    KEY `idx_source` (`source_type`, `source_no`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分变动流水表';

-- -------------------------------------------------------------
-- 2. tb_member_points_log (Phase2 TB格式积分日志)
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `tb_member_points_log` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT,
    `sJTBM`           VARCHAR(32)  DEFAULT NULL COMMENT '集团编码',
    `iMemberId`       BIGINT       NOT NULL COMMENT '会员ID',
    `sMemberName`     VARCHAR(64)  DEFAULT NULL COMMENT '会员名称',
    `sOrderNo`        VARCHAR(64)  DEFAULT NULL COMMENT '关联订单号',
    `iPointsChange`   INT          NOT NULL COMMENT '积分变动（正增负减）',
    `iPointsBefore`   INT          NOT NULL DEFAULT 0 COMMENT '变动前积分',
    `iPointsAfter`    INT          NOT NULL DEFAULT 0 COMMENT '变动后积分',
    `sChangeType`     VARCHAR(30)  NOT NULL COMMENT 'ORDER/SIGN/EXCHANGE/EXPIRE/MANUAL/REFUND',
    `sChangeReason`   VARCHAR(200) DEFAULT NULL COMMENT '变动原因',
    `dExpireDate`     DATE         DEFAULT NULL COMMENT '积分过期日期',
    `iOperatorId`     BIGINT       DEFAULT NULL COMMENT '操作人ID',
    `sOperatorName`   VARCHAR(64)  DEFAULT NULL COMMENT '操作人名称',
    `sBZ`             VARCHAR(200) DEFAULT NULL COMMENT '备注',
    `dCJSJ`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_member` (`iMemberId`),
    KEY `idx_type` (`sChangeType`),
    KEY `idx_order` (`sOrderNo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员积分日志（TB表）';

-- -------------------------------------------------------------
-- 3. mall_points_product (积分兑换商品)
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_points_product` (
    `id`              BIGINT          NOT NULL AUTO_INCREMENT,
    `product_code`    VARCHAR(64)     NOT NULL COMMENT '商品编号',
    `product_name`    VARCHAR(100)    NOT NULL COMMENT '商品名称',
    `product_image`   VARCHAR(500)    DEFAULT NULL COMMENT '商品图片URL',
    `required_points` INT             NOT NULL COMMENT '所需积分',
    `product_cost`    DECIMAL(10,2)   DEFAULT NULL COMMENT '商品成本',
    `stock_quantity`  INT             NOT NULL DEFAULT 0 COMMENT '库存',
    `daily_limit`     INT             NOT NULL DEFAULT 0 COMMENT '每日限兑 0=不限',
    `sort_order`      INT             NOT NULL DEFAULT 0 COMMENT '排序',
    `status`          TINYINT         NOT NULL DEFAULT 1 COMMENT '1=上架 0=下架',
    `description`     VARCHAR(500)    DEFAULT NULL COMMENT '商品描述',
    `start_time`      DATETIME        DEFAULT NULL COMMENT '活动开始时间',
    `end_time`        DATETIME        DEFAULT NULL COMMENT '活动结束时间',
    `create_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_product_code` (`product_code`),
    KEY `idx_status_points` (`status`, `required_points`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分兑换商品配置';

-- -------------------------------------------------------------
-- 4. mall_points_exchange (积分兑换记录)
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_points_exchange` (
    `id`               BIGINT         NOT NULL AUTO_INCREMENT,
    `exchange_no`      VARCHAR(64)    NOT NULL COMMENT '兑换单号',
    `user_id`          BIGINT         NOT NULL COMMENT '用户ID',
    `openid`           VARCHAR(64)    DEFAULT NULL COMMENT '微信OpenID',
    `product_id`       BIGINT         NOT NULL COMMENT '兑换商品ID',
    `product_code`     VARCHAR(64)    DEFAULT NULL COMMENT '商品编号',
    `product_name`     VARCHAR(100)   DEFAULT NULL COMMENT '商品名称（冗余）',
    `points_consumed`  INT            NOT NULL COMMENT '消耗积分',
    `product_cost`     DECIMAL(10,2)  DEFAULT NULL COMMENT '商品成本',
    `status`           TINYINT        NOT NULL DEFAULT 1 COMMENT '1=待发货 2=已发货 3=已完成 4=已取消',
    `exchange_time`    DATETIME       DEFAULT NULL COMMENT '兑换时间',
    `delivery_time`    DATETIME       DEFAULT NULL COMMENT '发货时间',
    `complete_time`    DATETIME       DEFAULT NULL COMMENT '完成时间',
    `cancel_time`      DATETIME       DEFAULT NULL COMMENT '取消时间',
    `cancel_reason`    VARCHAR(200)   DEFAULT NULL COMMENT '取消原因',
    `receiver_name`    VARCHAR(64)    DEFAULT NULL COMMENT '收货人',
    `receiver_phone`   VARCHAR(20)    DEFAULT NULL COMMENT '联系电话',
    `receiver_address` VARCHAR(300)   DEFAULT NULL COMMENT '收货地址',
    `remark`           VARCHAR(200)   DEFAULT NULL COMMENT '备注',
    `create_time`      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_exchange_no` (`exchange_no`),
    KEY `idx_user_status` (`user_id`, `status`),
    KEY `idx_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分兑换记录表';

-- -------------------------------------------------------------
-- 5. 初始化积分兑换商品（6件）
-- -------------------------------------------------------------
INSERT IGNORE INTO `mall_points_product`
    (`product_code`, `product_name`, `required_points`, `product_cost`,
     `stock_quantity`, `daily_limit`, `sort_order`, `status`, `description`,
     `start_time`, `end_time`)
VALUES
('PP001', 'Premium Lamb Gift Box 5kg', 1500, 168.00,
 50, 2, 1, 1, 'Premium lamb, vacuum packed',
 NOW(), DATE_ADD(NOW(), INTERVAL 365 DAY)),
('PP002', 'Free Shipping Coupon', 200, 12.00,
 999, 0, 2, 1, 'Free shipping on any order',
 NOW(), DATE_ADD(NOW(), INTERVAL 365 DAY)),
('PP003', 'Dried Fruit Gift Pack 1kg', 500, 45.00,
 200, 5, 3, 1, 'Mixed dried fruit assortment',
 NOW(), DATE_ADD(NOW(), INTERVAL 180 DAY)),
('PP004', 'Nut Assortment 500g', 300, 28.00,
 300, 0, 4, 1, 'Premium nut mix, health snack',
 NOW(), DATE_ADD(NOW(), INTERVAL 180 DAY)),
('PP005', 'Member Exclusive 50 Off Coupon', 800, 50.00,
 100, 1, 5, 1, 'Redeem 800 points for 50 off coupon (min 300)',
 NOW(), DATE_ADD(NOW(), INTERVAL 90 DAY)),
('PP006', 'Gurban Special Combo Box', 2000, 258.00,
 30, 1, 6, 1, 'Limited Gurban festival combo',
 NOW(), DATE_ADD(NOW(), INTERVAL 60 DAY));

-- -------------------------------------------------------------
-- 6. 给前3个会员初始化积分流水（模拟消费返积分）
-- -------------------------------------------------------------
INSERT IGNORE INTO `mall_points`
    (`user_id`, `type`, `points`, `balance_before`, `balance_after`,
     `source_type`, `source_no`, `reason`)
SELECT
    u.id, 1, 500, 0, 500, 'ORDER', CONCAT('ORD2026', LPAD(u.id, 6, '0')), 'Order points reward'
FROM mall_user u
WHERE u.is_deleted = 0
ORDER BY u.id
LIMIT 3;

-- 积分日志（TB表）
INSERT IGNORE INTO `tb_member_points_log`
    (`iMemberId`, `sMemberName`, `iPointsChange`, `iPointsBefore`, `iPointsAfter`,
     `sChangeType`, `sChangeReason`, `sOperatorName`)
SELECT
    u.id, COALESCE(u.real_name, u.phone, CONCAT('Member', u.id)),
    500, 0, 500, 'ORDER', 'Order points reward', 'SYSTEM'
FROM mall_user u
WHERE u.is_deleted = 0
ORDER BY u.id
LIMIT 3;

-- -------------------------------------------------------------
-- 7. 验证
-- -------------------------------------------------------------
SELECT '=== mall_points_product ===' AS info;
SELECT id, product_code, product_name, required_points, stock_quantity, status FROM mall_points_product;

SELECT '=== mall_points count ===' AS info;
SELECT COUNT(*) AS cnt FROM mall_points;

SELECT '=== tb_member_points_log count ===' AS info;
SELECT COUNT(*) AS cnt FROM tb_member_points_log;

SELECT '=== mall_points_exchange count ===' AS info;
SELECT COUNT(*) AS cnt FROM mall_points_exchange;
