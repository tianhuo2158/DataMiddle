-- pos_order 表建表及测试数据初始化
-- 数据库: hy_dt
-- 对应实体类: com.platform.module.mall.entity.PosOrder (@TableName="pos_order")
-- 执行时间: 2026-04-24

USE hy_dt;

-- ============================================================
-- 1. 建表
-- ============================================================
CREATE TABLE IF NOT EXISTS `pos_order` (
    `id`               BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `pos_order_no`     VARCHAR(64)     NOT NULL COMMENT 'POS系统订单号',
    `platform_order_no` VARCHAR(64)    NOT NULL COMMENT '平台订单号（接入后生成）',
    `member_id`        BIGINT          NULL     COMMENT '会员ID（识别后填入，未识别为NULL）',
    `store_id`         BIGINT          NULL     COMMENT '门店ID',
    `store_name`       VARCHAR(128)    NULL     COMMENT '门店名称',
    `cashier_id`       VARCHAR(64)     NULL     COMMENT '收银员ID',
    `original_amount`  DECIMAL(18,2)   NOT NULL DEFAULT 0.00 COMMENT '原始金额',
    `discount_amount`  DECIMAL(18,2)   NOT NULL DEFAULT 0.00 COMMENT '优惠金额',
    `pay_amount`       DECIMAL(18,2)   NOT NULL DEFAULT 0.00 COMMENT '实付金额',
    `pay_method`       VARCHAR(16)     NOT NULL DEFAULT 'CASH' COMMENT '支付方式: CASH/WECHAT/ALIPAY/CARD/MIXED',
    `coupon_code`      VARCHAR(64)     NULL     COMMENT '使用的优惠券核销码',
    `earned_points`    INT             NOT NULL DEFAULT 0 COMMENT '本单获得积分',
    `status`           VARCHAR(16)     NOT NULL DEFAULT 'PAID' COMMENT '状态: PAID/REFUNDED/CANCELLED',
    `consume_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'POS系统记录的消费时间',
    `items_json`       TEXT            NULL     COMMENT '商品明细JSON',
    `raw_request`      TEXT            NULL     COMMENT '原始请求JSON（留存备查）',
    `points_settled`   TINYINT         NOT NULL DEFAULT 0 COMMENT '积分是否已结算: 1-是 0-否',
    `create_time`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`       TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-正常 1-删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_pos_order_no` (`pos_order_no`),
    UNIQUE KEY `uk_platform_order_no` (`platform_order_no`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_store_id` (`store_id`),
    KEY `idx_status` (`status`),
    KEY `idx_consume_time` (`consume_time`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='POS门店订单（线下收银记录）';

-- ============================================================
-- 2. 测试数据：已识别会员的POS消费记录（member_id取mall_user中真实存在的）
-- ============================================================
INSERT INTO `pos_order`
    (`pos_order_no`, `platform_order_no`, `member_id`, `store_id`, `store_name`,
     `cashier_id`, `original_amount`, `discount_amount`, `pay_amount`,
     `pay_method`, `earned_points`, `status`, `consume_time`, `points_settled`,
     `items_json`)
SELECT
    CONCAT('POS20260424', LPAD(u.id, 6, '0')),
    CONCAT('PLT20260424', LPAD(u.id, 6, '0')),
    u.id,
    1,
    'Flagship Store',
    'C001',
    ROUND(RAND() * 500 + 100, 2),
    ROUND(RAND() * 50, 2),
    ROUND(RAND() * 450 + 80, 2),
    ELT(FLOOR(RAND()*4)+1, 'WECHAT','ALIPAY','CASH','CARD'),
    FLOOR((RAND() * 450 + 80) * 10),
    'PAID',
    DATE_SUB(NOW(), INTERVAL FLOOR(RAND()*30) DAY),
    1,
    '[{"productId":1,"productName":"Beef Premium","qty":2,"price":129.00}]'
FROM mall_user u
WHERE u.is_deleted = 0
LIMIT 5
ON DUPLICATE KEY UPDATE update_time = NOW();

-- ============================================================
-- 3. 测试数据：未识别会员的匿名POS订单（member_id = NULL）
-- ============================================================
INSERT INTO `pos_order`
    (`pos_order_no`, `platform_order_no`, `member_id`, `store_id`, `store_name`,
     `cashier_id`, `original_amount`, `discount_amount`, `pay_amount`,
     `pay_method`, `earned_points`, `status`, `consume_time`, `points_settled`,
     `items_json`)
VALUES
    ('POS20260424ANON01', 'PLT20260424ANON01', NULL, 1, 'Flagship Store',
     'C002', 180.00, 0.00, 180.00, 'CASH', 0, 'PAID',
     DATE_SUB(NOW(), INTERVAL 3 DAY), 0,
     '[{"productId":2,"productName":"Frozen Dumplings","qty":3,"price":60.00}]'),
    ('POS20260424ANON02', 'PLT20260424ANON02', NULL, 2, 'Branch Store A',
     'C003', 320.00, 20.00, 300.00, 'WECHAT', 0, 'PAID',
     DATE_SUB(NOW(), INTERVAL 1 DAY), 0,
     '[{"productId":3,"productName":"Seasoning Pack","qty":5,"price":64.00}]')
ON DUPLICATE KEY UPDATE update_time = NOW();

-- ============================================================
-- 4. 验证
-- ============================================================
SELECT
    COUNT(*)           AS total_records,
    SUM(CASE WHEN member_id IS NOT NULL THEN 1 ELSE 0 END) AS with_member,
    SUM(CASE WHEN member_id IS NULL     THEN 1 ELSE 0 END) AS anonymous,
    SUM(CASE WHEN status = 'PAID'       THEN 1 ELSE 0 END) AS paid_count
FROM pos_order
WHERE is_deleted = 0;

SELECT 'pos_order table created and test data initialized OK' AS result;
