-- =============================================================
-- C3 定向发券体系初始化 SQL
-- 数据库: hy_dt
-- 包含:
--   coupon_template         (通用优惠券模板, Phase2 标准表)
--   user_coupon             (用户持有优惠券, Phase1 兼容表)
--   tb_member_coupon        (会员优惠券模板, Phase2 TB表, 含中文字段名)
--   tb_member_coupon_receive (会员领券记录, Phase2 TB表)
-- 幂等执行：CREATE TABLE IF NOT EXISTS
-- =============================================================
USE hy_dt;

-- -------------------------------------------------------------
-- 1. coupon_template (Phase2 通用模板)
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `coupon_template` (
    `id`                BIGINT          NOT NULL AUTO_INCREMENT,
    `coupon_code`       VARCHAR(64)     NOT NULL COMMENT '优惠券编码',
    `coupon_name`       VARCHAR(100)    NOT NULL COMMENT '优惠券名称',
    `coupon_type`       VARCHAR(30)     NOT NULL COMMENT 'FULL_REDUCTION/DISCOUNT/EXCHANGE',
    `discount_amount`   DECIMAL(10,2)   DEFAULT NULL COMMENT '满减金额',
    `discount_rate`     DECIMAL(4,2)    DEFAULT NULL COMMENT '折扣率 0.9=九折',
    `min_amount`        DECIMAL(10,2)   DEFAULT 0.00 COMMENT '最低消费金额',
    `max_discount`      DECIMAL(10,2)   DEFAULT NULL COMMENT '折扣上限',
    `total_quantity`    INT             NOT NULL DEFAULT 0 COMMENT '总量 0=不限',
    `received_quantity` INT             NOT NULL DEFAULT 0 COMMENT '已领取数量',
    `used_quantity`     INT             NOT NULL DEFAULT 0 COMMENT '已使用数量',
    `per_user_limit`    INT             NOT NULL DEFAULT 1 COMMENT '每人限领',
    `valid_days`        INT             DEFAULT NULL COMMENT '领取后有效天数',
    `start_time`        DATETIME        DEFAULT NULL COMMENT '活动开始时间',
    `end_time`          DATETIME        DEFAULT NULL COMMENT '活动结束时间',
    `product_scope`     VARCHAR(20)     NOT NULL DEFAULT 'ALL' COMMENT 'ALL/CATEGORY/PRODUCT',
    `product_ids`       VARCHAR(500)    DEFAULT NULL COMMENT '指定商品ID（逗号分隔）',
    `category_ids`      VARCHAR(200)    DEFAULT NULL COMMENT '指定分类ID（逗号分隔）',
    `level_limit`       VARCHAR(100)    DEFAULT NULL COMMENT '会员等级限制（逗号分隔）',
    `exchange_points`   INT             NOT NULL DEFAULT 0 COMMENT '积分兑换所需积分 0=不可兑换',
    `description`       VARCHAR(500)    DEFAULT NULL COMMENT '使用说明',
    `status`            TINYINT         NOT NULL DEFAULT 1 COMMENT '1=启用 0=禁用',
    `create_time`       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_coupon_code` (`coupon_code`),
    KEY `idx_type_status` (`coupon_type`, `status`),
    KEY `idx_time` (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券模板表';

-- -------------------------------------------------------------
-- 2. user_coupon (Phase1 用户持有券)
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `user_coupon` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT,
    `user_id`         BIGINT       NOT NULL COMMENT '用户ID',
    `template_id`     BIGINT       DEFAULT NULL COMMENT 'coupon_template.id',
    `coupon_code`     VARCHAR(64)  DEFAULT NULL COMMENT '券码',
    `coupon_name`     VARCHAR(100) DEFAULT NULL COMMENT '券名（冗余）',
    `coupon_type`     VARCHAR(30)  DEFAULT NULL COMMENT '类型（冗余）',
    `discount_amount` DECIMAL(10,2) DEFAULT NULL,
    `discount_rate`   DECIMAL(4,2)  DEFAULT NULL,
    `min_amount`      DECIMAL(10,2) DEFAULT NULL,
    `max_discount`    DECIMAL(10,2) DEFAULT NULL COMMENT '最大折扣金额',
    `receive_source`  VARCHAR(20)  DEFAULT 'MANUAL' COMMENT '来源: MANUAL/SIGN_IN/ORDER/EXCHANGE/GIFT',
    `receive_time`    DATETIME     DEFAULT NULL COMMENT '领取时间',
    `start_time`      DATETIME     DEFAULT NULL COMMENT '生效时间',
    `end_time`        DATETIME     DEFAULT NULL COMMENT '过期时间',
    `use_status`      INT          NOT NULL DEFAULT 0 COMMENT '0=未使用 1=已使用 2=已过期',
    `use_time`        DATETIME     DEFAULT NULL COMMENT '使用时间',
    `order_id`        BIGINT       DEFAULT NULL COMMENT '使用时的订单ID',
    `remark`          VARCHAR(200) DEFAULT NULL COMMENT '备注',
    `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_status` (`user_id`, `use_status`),
    KEY `idx_template_id` (`template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户持有优惠券表（Phase1）';

-- -------------------------------------------------------------
-- 3. tb_member_coupon (Phase2 TB表, 注意字段命名风格)
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `tb_member_coupon` (
    `id`                    BIGINT          NOT NULL AUTO_INCREMENT,
    `sJTBM`                 VARCHAR(32)     DEFAULT NULL COMMENT '集团编码',
    `sCouponCode`           VARCHAR(64)     NOT NULL COMMENT '优惠券编码',
    `sCouponName`           VARCHAR(100)    NOT NULL COMMENT '优惠券名称',
    `sCouponType`           VARCHAR(30)     NOT NULL COMMENT 'FULL_REDUCE/DISCOUNT/FIXED',
    `dMinAmount`            DECIMAL(10,2)   DEFAULT 0.00 COMMENT '最低消费',
    `dDiscountAmount`       DECIMAL(10,2)   DEFAULT NULL COMMENT '满减金额',
    `dDiscountRate`         DECIMAL(4,2)    DEFAULT NULL COMMENT '折扣率',
    `dMaxDiscount`          DECIMAL(10,2)   DEFAULT NULL COMMENT '最大折扣',
    `iMinLevel`             INT             DEFAULT 0 COMMENT '最低等级要求',
    `sApplicableProducts`   TEXT            DEFAULT NULL COMMENT '适用商品JSON',
    `sApplicableCategories` TEXT            DEFAULT NULL COMMENT '适用分类JSON',
    `iTotalQuantity`        INT             DEFAULT 0 COMMENT '总量 0=不限',
    `iReceivedQuantity`     INT             DEFAULT 0 COMMENT '已领取',
    `iUsedQuantity`         INT             DEFAULT 0 COMMENT '已使用',
    `iMaxPerUser`           INT             DEFAULT 1 COMMENT '每人限领',
    `dStartDate`            DATETIME        DEFAULT NULL COMMENT '开始日期',
    `dEndDate`              DATETIME        DEFAULT NULL COMMENT '截止日期',
    `iValidDays`            INT             DEFAULT NULL COMMENT '有效天数',
    `sDescription`          VARCHAR(500)    DEFAULT NULL COMMENT '描述',
    `iXTSY`                 TINYINT         DEFAULT 1 COMMENT '状态 1=启用 0=禁用',
    `sBZ`                   VARCHAR(200)    DEFAULT NULL COMMENT '备注',
    `dCJSJ`                 DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `dXGSJ`                 DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_coupon_code` (`sCouponCode`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员优惠券模板（TB表）';

-- -------------------------------------------------------------
-- 4. tb_member_coupon_receive (Phase2 领券记录 TB表)
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `tb_member_coupon_receive` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT,
    `sJTBM`           VARCHAR(32)  DEFAULT NULL COMMENT '集团编码',
    `iMemberId`       BIGINT       NOT NULL COMMENT '会员ID',
    `sMemberName`     VARCHAR(64)  DEFAULT NULL COMMENT '会员名称',
    `iCouponId`       BIGINT       NOT NULL COMMENT '优惠券模板ID',
    `sCouponCode`     VARCHAR(64)  DEFAULT NULL COMMENT '券码',
    `sCouponName`     VARCHAR(100) DEFAULT NULL COMMENT '券名',
    `sReceiveCode`    VARCHAR(64)  DEFAULT NULL COMMENT '领券唯一码',
    `sReceiveSource`  VARCHAR(20)  DEFAULT 'MANUAL' COMMENT 'MANUAL/AUTO/ACTIVITY',
    `dReceiveDate`    DATETIME     DEFAULT NULL COMMENT '领取时间',
    `dValidStartDate` DATETIME     DEFAULT NULL COMMENT '有效开始',
    `dValidEndDate`   DATETIME     DEFAULT NULL COMMENT '有效截止',
    `iStatus`         TINYINT      DEFAULT 1 COMMENT '1=未用 2=已用 3=已过期 4=已作废',
    `sOrderNo`        VARCHAR(64)  DEFAULT NULL COMMENT '使用时订单号',
    `dUseDate`        DATETIME     DEFAULT NULL COMMENT '使用时间',
    `sBZ`             VARCHAR(200) DEFAULT NULL COMMENT '备注',
    `dCJSJ`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `dXGSJ`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_receive_code` (`sReceiveCode`),
    KEY `idx_member_status` (`iMemberId`, `iStatus`),
    KEY `idx_coupon_id` (`iCouponId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员领券记录（TB表）';

-- -------------------------------------------------------------
-- 5. 初始化优惠券模板测试数据
-- -------------------------------------------------------------
INSERT IGNORE INTO `coupon_template`
    (`coupon_code`, `coupon_name`, `coupon_type`, `discount_amount`, `min_amount`,
     `total_quantity`, `per_user_limit`, `valid_days`, `start_time`, `end_time`,
     `product_scope`, `exchange_points`, `description`, `status`)
VALUES
-- 满减券：满200减30
('NEW_USER_30', 'New User 30 Off', 'FULL_REDUCTION', 30.00, 200.00,
 1000, 1, 30, NOW(), DATE_ADD(NOW(), INTERVAL 90 DAY), 'ALL', 0,
 'New user exclusive, 30 off on orders over 200', 1),
-- 折扣券：全场9折
('MEMBER_9_DISCOUNT', 'Member 10% Off', 'DISCOUNT', NULL, 0.00,
 500, 2, 60, NOW(), DATE_ADD(NOW(), INTERVAL 180 DAY), 'ALL', 0,
 'Member exclusive 10% off coupon', 1),
-- 积分兑换券：500积分换50元券
('POINTS_EXCHANGE_50', 'Points Exchange 50 Off', 'EXCHANGE', 50.00, 300.00,
 200, 1, 90, NOW(), DATE_ADD(NOW(), INTERVAL 365 DAY), 'ALL', 500,
 'Exchange with 500 points, 50 off on orders over 300', 1),
-- 古尔邦节专属券：满500减80
('GURBAN_2026_SPECIAL', 'Gurban 2026 Special Coupon', 'FULL_REDUCTION', 80.00, 500.00,
 300, 1, 15, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 'ALL', 0,
 'Gurban 2026 exclusive, 80 off on orders over 500', 1),
-- 春节大礼包：满1000减150
('SPRING_FESTIVAL_150', 'Spring Festival 150 Off', 'FULL_REDUCTION', 150.00, 1000.00,
 100, 1, 7, NOW(), DATE_ADD(NOW(), INTERVAL 60 DAY), 'ALL', 0,
 'Spring festival gift, 150 off on orders over 1000', 1);

-- 同步一份到 tb_member_coupon（Phase2 TB表）
INSERT IGNORE INTO `tb_member_coupon`
    (`sCouponCode`, `sCouponName`, `sCouponType`, `dDiscountAmount`, `dMinAmount`,
     `iTotalQuantity`, `iMaxPerUser`, `iValidDays`, `dStartDate`, `dEndDate`,
     `sDescription`, `iXTSY`)
VALUES
('NEW_USER_30', 'New User 30 Off', 'FULL_REDUCE', 30.00, 200.00,
 1000, 1, 30, NOW(), DATE_ADD(NOW(), INTERVAL 90 DAY), 'New user 30 off', 1),
('GURBAN_2026_SPECIAL', 'Gurban 2026 Special', 'FULL_REDUCE', 80.00, 500.00,
 300, 1, 15, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 'Gurban 80 off', 1);

-- -------------------------------------------------------------
-- 6. 给前3个会员分配测试优惠券（user_coupon）
-- -------------------------------------------------------------
INSERT IGNORE INTO `user_coupon`
    (`user_id`, `template_id`, `coupon_code`, `coupon_name`,
     `coupon_type`, `discount_amount`, `min_amount`, `receive_source`,
     `receive_time`, `start_time`, `end_time`, `use_status`)
SELECT
    u.id,
    ct.id,
    ct.coupon_code,
    ct.coupon_name,
    ct.coupon_type,
    ct.discount_amount,
    ct.min_amount,
    'MANUAL',
    NOW(),
    NOW(),
    DATE_ADD(NOW(), INTERVAL ct.valid_days DAY),
    0
FROM mall_user u
CROSS JOIN coupon_template ct
WHERE u.is_deleted = 0
  AND ct.coupon_code IN ('NEW_USER_30', 'GURBAN_2026_SPECIAL')
ORDER BY u.id
LIMIT 6;

-- -------------------------------------------------------------
-- 7. 验证
-- -------------------------------------------------------------
SELECT '=== coupon_template ===' AS info;
SELECT id, coupon_code, coupon_name, coupon_type, status FROM coupon_template;

SELECT '=== user_coupon count ===' AS info;
SELECT COUNT(*) AS cnt FROM user_coupon;

SELECT '=== tb_member_coupon ===' AS info;
SELECT id, sCouponCode, sCouponName, iXTSY AS status FROM tb_member_coupon;
