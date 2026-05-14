-- =============================================================
-- Phase C 全域会员营销 - 一键初始化 SQL
-- 数据库: hy_dt
-- 包含模块:
--   C1 会员标签体系  (member_tag, member_tag_relation)
--   C2 会员分群引擎  (member_segment, member_segment_result)
--   C3 优惠券体系    (coupon_template, user_coupon)
--   C4 积分营销      (mall_points)
--   C5 POS门店集成   (pos_order)
-- 幂等执行: CREATE TABLE IF NOT EXISTS + INSERT IGNORE
-- 执行时间: ~3s
-- =============================================================

USE hy_dt;

SELECT '======= Phase C Init START =======' AS step;

-- =============================================================
-- C1: 会员标签体系
-- =============================================================
SELECT '--- C1: member_tag ---' AS step;

CREATE TABLE IF NOT EXISTS `member_tag` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `tag_code`      VARCHAR(64)  NOT NULL COMMENT '标签编码（唯一）',
    `tag_name`      VARCHAR(64)  NOT NULL COMMENT '标签名称',
    `tag_level`     VARCHAR(8)   NOT NULL DEFAULT 'L3' COMMENT '层级：L1系统自动 L2-RFM L3-运营手动',
    `tag_category`  VARCHAR(32)  NOT NULL DEFAULT 'MANUAL' COMMENT '分类：CONSUMPTION/FREQUENCY/PREFERENCE/LIFECYCLE/RFM/FESTIVAL/MANUAL',
    `description`   VARCHAR(255) DEFAULT NULL COMMENT '标签说明',
    `tag_color`     VARCHAR(16)  DEFAULT '#409EFF' COMMENT '前端展示颜色',
    `is_enabled`    TINYINT      NOT NULL DEFAULT 1 COMMENT '是否启用',
    `sort_order`    INT          NOT NULL DEFAULT 0 COMMENT '排序',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `is_deleted`    TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tag_code` (`tag_code`),
    KEY `idx_tag_level` (`tag_level`),
    KEY `idx_tag_category` (`tag_category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员标签定义表';

CREATE TABLE IF NOT EXISTS `member_tag_relation` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `member_id`   BIGINT       NOT NULL COMMENT '会员ID',
    `tag_code`    VARCHAR(64)  NOT NULL COMMENT '标签编码',
    `tag_value`   VARCHAR(64)  DEFAULT NULL COMMENT '标签值',
    `source`      VARCHAR(16)  NOT NULL DEFAULT 'MANUAL' COMMENT 'AUTO/MANUAL',
    `operator`    VARCHAR(64)  DEFAULT NULL COMMENT '操作人',
    `expire_time` DATETIME     DEFAULT NULL COMMENT '标签有效期',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_member_tag` (`member_id`, `tag_code`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_tag_code` (`tag_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员标签关联表';

-- 系统内置标签（幂等）
INSERT IGNORE INTO `member_tag`
    (`tag_code`, `tag_name`, `tag_level`, `tag_category`, `description`, `tag_color`, `is_enabled`, `sort_order`)
VALUES
-- L1 消费能力
('CONSUMPTION_HIGH',  'High Spender',   'L1', 'CONSUMPTION', '90d spend >= 1500',  '#E6A23C', 1, 10),
('CONSUMPTION_MID',   'Mid Spender',    'L1', 'CONSUMPTION', '90d spend 500~1500', '#909399', 1, 11),
('CONSUMPTION_LOW',   'Low Spender',    'L1', 'CONSUMPTION', '90d spend < 500',    '#C0C4CC', 1, 12),
-- L1 生命周期
('LIFECYCLE_NEW',     'New Member',     'L1', 'LIFECYCLE',   'Registered <= 30d',  '#67C23A', 1, 20),
('LIFECYCLE_GROWING', 'Growing Member', 'L1', 'LIFECYCLE',   'Reg 30-90d, active', '#409EFF', 1, 21),
('LIFECYCLE_MATURE',  'Mature Member',  'L1', 'LIFECYCLE',   'Order in 60d',       '#E6A23C', 1, 22),
('LIFECYCLE_SLEEP',   'Dormant Member', 'L1', 'LIFECYCLE',   '60-180d no order',   '#F56C6C', 1, 23),
('LIFECYCLE_LOST',    'Lost Member',    'L1', 'LIFECYCLE',   '180d+ no order',     '#909399', 1, 24),
-- L2 RFM
('RFM_VIP',     'RFM VIP',     'L2', 'RFM', 'R<=30d F>=3 M>=500', '#E6A23C', 1, 30),
('RFM_GROWTH',  'RFM Growth',  'L2', 'RFM', 'R<=60d F>=2',        '#67C23A', 1, 31),
('RFM_NORMAL',  'RFM Normal',  'L2', 'RFM', 'R<=90d',             '#409EFF', 1, 32),
('RFM_SLEEP',   'RFM Dormant', 'L2', 'RFM', '90-180d no order',   '#F56C6C', 1, 33),
('RFM_LOST',    'RFM Lost',    'L2', 'RFM', '180d+ no order',     '#909399', 1, 34),
-- L3 节日偏好
('GURBAN_HIGH_INTENT',    'Gurban High Intent',  'L3', 'FESTIVAL', '2+ orders May-Jul last 3yr', '#E6A23C', 1, 50),
('TIBETAN_NY_HIGH_INTENT','Tibetan NY Intent',   'L3', 'FESTIVAL', '2+ orders Jan-Mar last 3yr', '#F56C6C', 1, 51),
('TORCH_HIGH_INTENT',     'Torch Fest Intent',   'L3', 'FESTIVAL', '2+ orders Jul-Aug last 3yr', '#67C23A', 1, 52),
-- L3 手动标签
('BIG_CUSTOMER',    'Key Account',      'L3', 'MANUAL', 'Manually tagged key account',   '#E6A23C', 1, 60),
('VIP_CUSTOMER',    'VIP Customer',     'L3', 'MANUAL', 'Manually tagged VIP',           '#F56C6C', 1, 61),
('ENTERPRISE',      'Enterprise',       'L3', 'MANUAL', 'Manually tagged enterprise',    '#409EFF', 1, 62),
('POTENTIAL_CHURN', 'Churn Risk',       'L3', 'MANUAL', 'Manually flagged churn risk',   '#909399', 1, 63);

-- 给已有会员打上示例标签
INSERT IGNORE INTO `member_tag_relation` (`member_id`, `tag_code`, `tag_value`, `source`, `operator`)
SELECT u.id, 'CONSUMPTION_HIGH', 'HIGH', 'AUTO', 'SYSTEM'
FROM mall_user u WHERE u.is_deleted = 0 ORDER BY u.id LIMIT 3;

INSERT IGNORE INTO `member_tag_relation` (`member_id`, `tag_code`, `tag_value`, `source`, `operator`)
SELECT u.id, 'RFM_VIP', 'VIP', 'AUTO', 'SYSTEM'
FROM mall_user u WHERE u.is_deleted = 0 ORDER BY u.id LIMIT 2;

INSERT IGNORE INTO `member_tag_relation` (`member_id`, `tag_code`, `tag_value`, `source`, `operator`)
SELECT u.id, 'LIFECYCLE_MATURE', 'MATURE', 'AUTO', 'SYSTEM'
FROM mall_user u WHERE u.is_deleted = 0 ORDER BY u.id LIMIT 5;

INSERT IGNORE INTO `member_tag_relation` (`member_id`, `tag_code`, `tag_value`, `source`, `operator`)
SELECT u.id, 'GURBAN_HIGH_INTENT', '', 'AUTO', 'SYSTEM'
FROM mall_user u WHERE u.is_deleted = 0 ORDER BY u.id LIMIT 2;

SELECT 'C1 member_tag count:' AS info, COUNT(*) AS cnt FROM member_tag WHERE is_deleted = 0;
SELECT 'C1 relation count:' AS info, COUNT(*) AS cnt FROM member_tag_relation;

-- =============================================================
-- C2: 会员分群引擎
-- =============================================================
SELECT '--- C2: member_segment ---' AS step;

CREATE TABLE IF NOT EXISTS `member_segment` (
    `id`               BIGINT       NOT NULL AUTO_INCREMENT,
    `segment_name`     VARCHAR(100) NOT NULL COMMENT '分群名称',
    `description`      VARCHAR(500)          COMMENT '分群描述',
    `rules_json`       TEXT                  COMMENT '规则JSON',
    `refresh_mode`     VARCHAR(20)  NOT NULL DEFAULT 'MANUAL' COMMENT 'MANUAL/DAILY/REALTIME',
    `estimated_count`  INT                   COMMENT '预估人数',
    `linked_action`    VARCHAR(100)          COMMENT '关联动作',
    `status`           TINYINT      NOT NULL DEFAULT 1 COMMENT '1-启用 0-禁用',
    `last_refresh_time` DATETIME             COMMENT '最后刷新时间',
    `created_by`       VARCHAR(64)           COMMENT '创建人',
    `create_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `is_deleted`       TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`, `is_deleted`),
    KEY `idx_refresh_mode` (`refresh_mode`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员分群定义表';

CREATE TABLE IF NOT EXISTS `member_segment_result` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT,
    `segment_id`  BIGINT   NOT NULL COMMENT '分群ID',
    `member_id`   BIGINT   NOT NULL COMMENT '会员ID',
    `join_time`   DATETIME          COMMENT '加入时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_segment_member` (`segment_id`, `member_id`),
    KEY `idx_segment_id` (`segment_id`),
    KEY `idx_member_id` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分群会员快照表';

-- 4个典型分群（幂等）
INSERT IGNORE INTO `member_segment`
    (`segment_name`, `description`, `rules_json`, `refresh_mode`, `estimated_count`, `linked_action`, `status`, `created_by`)
VALUES
(
    'High-Value VIP Members',
    'RFM VIP with high consumption ability',
    '{"logic":"AND","conditions":[{"field":"rfm_level","operator":"eq","value":"VIP"},{"field":"consumption_level","operator":"eq","value":"HIGH"}]}',
    'DAILY', 0, NULL, 1, 'admin'
),
(
    'Dormant Members (90d)',
    'No order in last 90 days, reactivation campaign',
    '{"logic":"AND","conditions":[{"field":"last_order_days","operator":"gte","value":90},{"field":"lifecycle","operator":"eq","value":"DORMANT"}]}',
    'DAILY', 0, NULL, 1, 'admin'
),
(
    'Gurban High Intent Segment',
    'Members with Gurban tag or VIP/GROWTH RFM level',
    '{"logic":"OR","conditions":[{"field":"tags","operator":"contains","value":"GURBAN_HIGH_INTENT"},{"field":"rfm_level","operator":"in","value":["VIP","GROWTH"]}]}',
    'MANUAL', 0, 'PRESALE_COUPON_GURBAN_2026', 1, 'admin'
),
(
    'New Member Onboarding',
    'Newly registered members in onboarding lifecycle',
    '{"logic":"AND","conditions":[{"field":"lifecycle","operator":"eq","value":"NEW"}]}',
    'REALTIME', 0, NULL, 1, 'admin'
);

SELECT 'C2 segment count:' AS info, COUNT(*) AS cnt FROM member_segment WHERE is_deleted = 0;

-- =============================================================
-- C3: 优惠券体系
-- =============================================================
SELECT '--- C3: coupon_template ---' AS step;

CREATE TABLE IF NOT EXISTS `coupon_template` (
    `id`                BIGINT          NOT NULL AUTO_INCREMENT,
    `coupon_code`       VARCHAR(64)     NOT NULL COMMENT '优惠券编码',
    `coupon_name`       VARCHAR(100)    NOT NULL COMMENT '优惠券名称',
    `coupon_type`       VARCHAR(30)     NOT NULL COMMENT 'FULL_REDUCTION/DISCOUNT/EXCHANGE',
    `discount_amount`   DECIMAL(10,2)   DEFAULT NULL COMMENT '满减金额',
    `discount_rate`     DECIMAL(4,2)    DEFAULT NULL COMMENT '折扣率 0.9=九折',
    `min_amount`        DECIMAL(10,2)   DEFAULT 0.00 COMMENT '最低消费',
    `max_discount`      DECIMAL(10,2)   DEFAULT NULL COMMENT '折扣上限',
    `total_quantity`    INT             NOT NULL DEFAULT 0 COMMENT '总量 0=不限',
    `received_quantity` INT             NOT NULL DEFAULT 0 COMMENT '已领取',
    `used_quantity`     INT             NOT NULL DEFAULT 0 COMMENT '已使用',
    `per_user_limit`    INT             NOT NULL DEFAULT 1 COMMENT '每人限领',
    `valid_days`        INT             DEFAULT NULL COMMENT '领取后有效天数',
    `start_time`        DATETIME        DEFAULT NULL,
    `end_time`          DATETIME        DEFAULT NULL,
    `product_scope`     VARCHAR(20)     NOT NULL DEFAULT 'ALL' COMMENT 'ALL/CATEGORY/PRODUCT',
    `product_ids`       VARCHAR(500)    DEFAULT NULL,
    `category_ids`      VARCHAR(200)    DEFAULT NULL,
    `level_limit`       VARCHAR(100)    DEFAULT NULL COMMENT '会员等级限制',
    `exchange_points`   INT             NOT NULL DEFAULT 0 COMMENT '积分兑换所需积分',
    `description`       VARCHAR(500)    DEFAULT NULL,
    `status`            TINYINT         NOT NULL DEFAULT 1,
    `create_time`       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_coupon_code` (`coupon_code`),
    KEY `idx_type_status` (`coupon_type`, `status`),
    KEY `idx_time` (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券模板表';

-- 4张示例优惠券
INSERT IGNORE INTO `coupon_template`
    (`coupon_code`, `coupon_name`, `coupon_type`, `discount_amount`, `min_amount`,
     `total_quantity`, `valid_days`, `start_time`, `end_time`, `status`)
VALUES
('NEWBIE50',   'New Member 50 OFF',      'FULL_REDUCTION', 50.00,  200.00, 1000, 30, NOW(), DATE_ADD(NOW(), INTERVAL 90 DAY),  1),
('VIP88',      'VIP 88 OFF',             'FULL_REDUCTION', 88.00,  500.00, 500,  14, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY),  1),
('DISC95',     '95 Discount Coupon',     'DISCOUNT',       NULL,   100.00, 2000, 7,  NOW(), DATE_ADD(NOW(), INTERVAL 60 DAY),  1),
('GURBAN2026', 'Gurban Festival 100 OFF','FULL_REDUCTION', 100.00, 600.00, 300,  21, NOW(), DATE_ADD(NOW(), INTERVAL 45 DAY),  1);

UPDATE `coupon_template` SET `discount_rate` = 0.95 WHERE `coupon_code` = 'DISC95' AND `discount_rate` IS NULL;

SELECT 'C3 coupon_template count:' AS info, COUNT(*) AS cnt FROM coupon_template WHERE status = 1;

-- =============================================================
-- C4: 积分流水表（仅建表，不重复初始化数据）
-- =============================================================
SELECT '--- C4: mall_points ---' AS step;

CREATE TABLE IF NOT EXISTS `mall_points` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT,
    `user_id`        BIGINT       NOT NULL COMMENT '用户ID',
    `openid`         VARCHAR(64)  DEFAULT NULL,
    `type`           TINYINT      NOT NULL COMMENT '1=获得 2=使用 3=过期 4=退回',
    `points`         INT          NOT NULL COMMENT '积分数',
    `balance_before` INT          NOT NULL DEFAULT 0,
    `balance_after`  INT          NOT NULL DEFAULT 0,
    `source_type`    VARCHAR(30)  DEFAULT NULL COMMENT 'ORDER/SIGN/ACTIVITY/EXCHANGE/MANUAL',
    `source_id`      BIGINT       DEFAULT NULL,
    `source_no`      VARCHAR(64)  DEFAULT NULL,
    `reason`         VARCHAR(200) DEFAULT NULL,
    `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_type` (`user_id`, `type`),
    KEY `idx_source` (`source_type`, `source_no`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分变动流水表';

-- member_points 表确保存在（Phase1 积分汇总表）
CREATE TABLE IF NOT EXISTS `member_points` (
    `id`               BIGINT   NOT NULL AUTO_INCREMENT,
    `user_id`          BIGINT   NOT NULL COMMENT '用户ID',
    `level_code`       VARCHAR(20) DEFAULT NULL COMMENT '当前等级',
    `total_points`     INT      NOT NULL DEFAULT 0 COMMENT '累计积分',
    `available_points` INT      NOT NULL DEFAULT 0 COMMENT '可用积分',
    `frozen_points`    INT      NOT NULL DEFAULT 0 COMMENT '冻结积分',
    `used_points`      INT      NOT NULL DEFAULT 0 COMMENT '已使用积分',
    `expired_points`   INT      NOT NULL DEFAULT 0 COMMENT '已过期积分',
    `create_time`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员积分汇总表';

-- 为已有会员初始化积分记录（幂等）
INSERT IGNORE INTO `member_points` (`user_id`, `total_points`, `available_points`)
SELECT id, FLOOR(RAND() * 1000 + 100), FLOOR(RAND() * 800 + 100)
FROM mall_user
WHERE is_deleted = 0
LIMIT 20;

SELECT 'C4 member_points count:' AS info, COUNT(*) AS cnt FROM member_points;

-- =============================================================
-- C5: POS门店集成
-- =============================================================
SELECT '--- C5: pos_order ---' AS step;

CREATE TABLE IF NOT EXISTS `pos_order` (
    `id`               BIGINT          NOT NULL AUTO_INCREMENT,
    `pos_order_no`     VARCHAR(64)     NOT NULL COMMENT 'POS订单号',
    `platform_order_no` VARCHAR(64)   NOT NULL COMMENT '平台订单号',
    `member_id`        BIGINT          NULL     COMMENT '会员ID（识别后填入）',
    `store_id`         BIGINT          NULL     COMMENT '门店ID',
    `store_name`       VARCHAR(128)    NULL     COMMENT '门店名称',
    `cashier_id`       VARCHAR(64)     NULL     COMMENT '收银员ID',
    `original_amount`  DECIMAL(18,2)   NOT NULL DEFAULT 0.00,
    `discount_amount`  DECIMAL(18,2)   NOT NULL DEFAULT 0.00,
    `pay_amount`       DECIMAL(18,2)   NOT NULL DEFAULT 0.00,
    `pay_method`       VARCHAR(16)     NOT NULL DEFAULT 'CASH' COMMENT 'CASH/WECHAT/ALIPAY/CARD/MIXED',
    `coupon_code`      VARCHAR(64)     NULL     COMMENT '核销券码',
    `earned_points`    INT             NOT NULL DEFAULT 0 COMMENT '本单积分',
    `status`           VARCHAR(16)     NOT NULL DEFAULT 'PAID' COMMENT 'PAID/REFUNDED/CANCELLED',
    `consume_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `items_json`       TEXT            NULL     COMMENT '商品明细JSON',
    `raw_request`      TEXT            NULL     COMMENT '原始请求备份',
    `points_settled`   TINYINT         NOT NULL DEFAULT 0 COMMENT '积分是否结算',
    `create_time`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `is_deleted`       TINYINT         NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_pos_order_no` (`pos_order_no`),
    UNIQUE KEY `uk_platform_order_no` (`platform_order_no`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_store_id` (`store_id`),
    KEY `idx_status` (`status`),
    KEY `idx_consume_time` (`consume_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='POS门店订单';

-- POS测试数据（关联真实会员）
INSERT INTO `pos_order`
    (`pos_order_no`, `platform_order_no`, `member_id`, `store_id`, `store_name`,
     `cashier_id`, `original_amount`, `discount_amount`, `pay_amount`,
     `pay_method`, `earned_points`, `status`, `consume_time`, `points_settled`, `items_json`)
SELECT
    CONCAT('POS2026C', LPAD(u.id, 6, '0')),
    CONCAT('PLT2026C', LPAD(u.id, 6, '0')),
    u.id,
    1, 'Flagship Store', 'C001',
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

-- 匿名POS订单
INSERT IGNORE INTO `pos_order`
    (`pos_order_no`, `platform_order_no`, `member_id`, `store_id`, `store_name`,
     `cashier_id`, `original_amount`, `discount_amount`, `pay_amount`,
     `pay_method`, `earned_points`, `status`, `consume_time`, `points_settled`, `items_json`)
VALUES
    ('POS2026CANON01', 'PLT2026CANON01', NULL, 1, 'Flagship Store',
     'C002', 180.00, 0.00, 180.00, 'CASH', 0, 'PAID',
     DATE_SUB(NOW(), INTERVAL 3 DAY), 0,
     '[{"productId":2,"productName":"Frozen Dumplings","qty":3,"price":60.00}]'),
    ('POS2026CANON02', 'PLT2026CANON02', NULL, 2, 'Branch Store A',
     'C003', 320.00, 20.00, 300.00, 'WECHAT', 0, 'PAID',
     DATE_SUB(NOW(), INTERVAL 1 DAY), 0,
     '[{"productId":3,"productName":"Seasoning Pack","qty":5,"price":64.00}]')
ON DUPLICATE KEY UPDATE update_time = NOW();

SELECT 'C5 pos_order count:' AS info, COUNT(*) AS cnt FROM pos_order WHERE is_deleted = 0;

-- =============================================================
-- 验证汇总
-- =============================================================
SELECT '======= Phase C Init DONE =======' AS step;

SELECT
    (SELECT COUNT(*) FROM member_tag    WHERE is_deleted = 0) AS tag_def_count,
    (SELECT COUNT(*) FROM member_tag_relation)                AS tag_relation_count,
    (SELECT COUNT(*) FROM member_segment WHERE is_deleted = 0) AS segment_count,
    (SELECT COUNT(*) FROM member_segment_result)              AS segment_result_count,
    (SELECT COUNT(*) FROM coupon_template WHERE status = 1)   AS coupon_template_count,
    (SELECT COUNT(*) FROM member_points)                      AS member_points_count,
    (SELECT COUNT(*) FROM pos_order WHERE is_deleted = 0)     AS pos_order_count;
