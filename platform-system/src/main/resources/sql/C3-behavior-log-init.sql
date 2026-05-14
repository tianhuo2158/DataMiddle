-- =============================================================
-- C3 会员行为埋点初始化 SQL
-- 数据库: hy_dt
-- 表: member_behavior_log
-- 幂等执行：CREATE TABLE IF NOT EXISTS
-- =============================================================
USE hy_dt;

CREATE TABLE IF NOT EXISTS `member_behavior_log` (
    `id`               BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    `member_id`        BIGINT          DEFAULT NULL COMMENT '会员ID（未登录时为null）',
    `behavior_type`    VARCHAR(30)     NOT NULL COMMENT '行为类型: VIEW_PRODUCT/VIEW_CATEGORY/SEARCH/ADD_CART/REMOVE_CART/CREATE_ORDER/PAY_ORDER/CANCEL_ORDER/SHARE_PRODUCT/COLLECT/REVIEW/SIGN_IN/COUPON_RECEIVE/COUPON_USE',
    `target_type`      VARCHAR(20)     DEFAULT NULL COMMENT '关联对象类型: PRODUCT/CATEGORY/ORDER/KEYWORD/COUPON',
    `target_id`        BIGINT          DEFAULT NULL COMMENT '关联对象ID',
    `target_name`      VARCHAR(200)    DEFAULT NULL COMMENT '关联对象名称/关键词',
    `page_path`        VARCHAR(200)    DEFAULT NULL COMMENT '行为发生页面路径',
    `ref_page`         VARCHAR(200)    DEFAULT NULL COMMENT '来源页面',
    `stay_seconds`     INT             DEFAULT NULL COMMENT '停留时长(秒)',
    `amount`           DECIMAL(12,2)   DEFAULT NULL COMMENT '行为金额(下单/支付时有值)',
    `product_category` VARCHAR(50)     DEFAULT NULL COMMENT '商品品类(冗余)',
    `device_id`        VARCHAR(100)    DEFAULT NULL COMMENT '设备标识',
    `channel`          VARCHAR(20)     DEFAULT NULL COMMENT '渠道: MINIAPP/H5/POS/WEB',
    `store_id`         BIGINT          DEFAULT NULL COMMENT '门店ID',
    `ext_data`         TEXT            DEFAULT NULL COMMENT '扩展属性JSON',
    `behavior_time`    DATETIME        NOT NULL COMMENT '行为发生时间',
    `create_time`      DATETIME        DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
    `is_deleted`       TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    INDEX `idx_member_type` (`member_id`, `behavior_type`),
    INDEX `idx_behavior_time` (`behavior_time`),
    INDEX `idx_target` (`target_type`, `target_id`),
    INDEX `idx_channel` (`channel`),
    INDEX `idx_device` (`device_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员行为埋点日志';

-- =============================================================
-- 初始化测试数据（模拟近30天行为）
-- =============================================================

INSERT IGNORE INTO `member_behavior_log`
(member_id, behavior_type, target_type, target_id, target_name, page_path, stay_seconds, amount, product_category, device_id, channel, behavior_time, create_time, is_deleted)
VALUES
-- 会员1 行为
(1, 'VIEW_PRODUCT',  'PRODUCT',  3, 'Premium Seafood Gift Box', '/pages/product/detail', 45,  NULL,   'premium',  'dev001', 'MINIAPP', DATE_SUB(NOW(), INTERVAL 1 DAY),  NOW(), 0),
(1, 'ADD_CART',      'PRODUCT',  3, 'Premium Seafood Gift Box', '/pages/cart',           NULL, NULL,  'premium',  'dev001', 'MINIAPP', DATE_SUB(NOW(), INTERVAL 1 DAY),  NOW(), 0),
(1, 'CREATE_ORDER',  'ORDER',    101, 'Order-20260505-001',     '/pages/order/confirm',  NULL, 598.00,'premium',  'dev001', 'MINIAPP', DATE_SUB(NOW(), INTERVAL 1 DAY),  NOW(), 0),
(1, 'PAY_ORDER',     'ORDER',    101, 'Order-20260505-001',     '/pages/order/pay',      NULL, 598.00,'premium',  'dev001', 'MINIAPP', DATE_SUB(NOW(), INTERVAL 1 DAY),  NOW(), 0),
(1, 'VIEW_PRODUCT',  'PRODUCT',  4, 'Fresh Lobster 500g',       '/pages/product/detail', 30,  NULL,  'fresh',    'dev001', 'MINIAPP', DATE_SUB(NOW(), INTERVAL 3 DAY),  NOW(), 0),
(1, 'SEARCH',        'KEYWORD',  NULL,'lobster',                '/pages/search',         NULL, NULL, NULL,        'dev001', 'MINIAPP', DATE_SUB(NOW(), INTERVAL 3 DAY),  NOW(), 0),
(1, 'COLLECT',       'PRODUCT',  4, 'Fresh Lobster 500g',       '/pages/product/detail', NULL, NULL, 'fresh',    'dev001', 'MINIAPP', DATE_SUB(NOW(), INTERVAL 3 DAY),  NOW(), 0),
(1, 'VIEW_PRODUCT',  'PRODUCT',  5, 'Dried Scallop Gift Set',   '/pages/product/detail', 60,  NULL,  'other',    'dev001', 'MINIAPP', DATE_SUB(NOW(), INTERVAL 5 DAY),  NOW(), 0),
(1, 'SIGN_IN',       NULL,       NULL, NULL,                    '/pages/member/signin',  NULL, NULL, NULL,        'dev001', 'MINIAPP', DATE_SUB(NOW(), INTERVAL 7 DAY),  NOW(), 0),
(1, 'COUPON_RECEIVE','COUPON',   1, 'Welcome Coupon',           '/pages/coupon/list',    NULL, NULL, NULL,        'dev001', 'MINIAPP', DATE_SUB(NOW(), INTERVAL 10 DAY), NOW(), 0),

-- 会员2 行为
(2, 'VIEW_PRODUCT',  'PRODUCT',  3, 'Premium Seafood Gift Box', '/pages/product/detail', 90,  NULL,  'premium',  'dev002', 'MINIAPP', DATE_SUB(NOW(), INTERVAL 2 DAY),  NOW(), 0),
(2, 'VIEW_PRODUCT',  'PRODUCT',  4, 'Fresh Lobster 500g',       '/pages/product/detail', 55,  NULL,  'fresh',    'dev002', 'MINIAPP', DATE_SUB(NOW(), INTERVAL 2 DAY),  NOW(), 0),
(2, 'ADD_CART',      'PRODUCT',  4, 'Fresh Lobster 500g',       '/pages/cart',           NULL, NULL, 'fresh',    'dev002', 'MINIAPP', DATE_SUB(NOW(), INTERVAL 2 DAY),  NOW(), 0),
(2, 'CREATE_ORDER',  'ORDER',    102, 'Order-20260504-002',      '/pages/order/confirm', NULL, 298.00,'fresh',    'dev002', 'MINIAPP', DATE_SUB(NOW(), INTERVAL 2 DAY),  NOW(), 0),
(2, 'PAY_ORDER',     'ORDER',    102, 'Order-20260504-002',      '/pages/order/pay',     NULL, 298.00,'fresh',    'dev002', 'MINIAPP', DATE_SUB(NOW(), INTERVAL 2 DAY),  NOW(), 0),
(2, 'REVIEW',        'PRODUCT',  3, 'Premium Seafood Gift Box', '/pages/review/add',     NULL, NULL,  'premium',  'dev002', 'MINIAPP', DATE_SUB(NOW(), INTERVAL 4 DAY),  NOW(), 0),
(2, 'SHARE_PRODUCT', 'PRODUCT',  3, 'Premium Seafood Gift Box', '/pages/product/detail', NULL, NULL, 'premium',  'dev002', 'MINIAPP', DATE_SUB(NOW(), INTERVAL 6 DAY),  NOW(), 0),

-- 会员3 行为
(3, 'VIEW_CATEGORY', 'CATEGORY', 1, 'premium',                  '/pages/category',       20,  NULL,  'premium',  'dev003', 'H5',      DATE_SUB(NOW(), INTERVAL 1 DAY),  NOW(), 0),
(3, 'VIEW_PRODUCT',  'PRODUCT',  5, 'Dried Scallop Gift Set',   '/pages/product/detail', 40,  NULL,  'other',    'dev003', 'H5',      DATE_SUB(NOW(), INTERVAL 1 DAY),  NOW(), 0),
(3, 'SEARCH',        'KEYWORD',  NULL,'gift',                   '/pages/search',         NULL, NULL, NULL,        'dev003', 'H5',      DATE_SUB(NOW(), INTERVAL 2 DAY),  NOW(), 0),
(3, 'ADD_CART',      'PRODUCT',  5, 'Dried Scallop Gift Set',   '/pages/cart',           NULL, NULL, 'other',    'dev003', 'H5',      DATE_SUB(NOW(), INTERVAL 2 DAY),  NOW(), 0),
(3, 'CANCEL_ORDER',  'ORDER',    103, 'Order-20260503-003',      '/pages/order/list',    NULL, 198.00,'other',    'dev003', 'H5',      DATE_SUB(NOW(), INTERVAL 3 DAY),  NOW(), 0),
(3, 'SIGN_IN',       NULL,       NULL, NULL,                    '/pages/member/signin',  NULL, NULL, NULL,        'dev003', 'H5',      DATE_SUB(NOW(), INTERVAL 1 DAY),  NOW(), 0),

-- 未登录匿名访客
(NULL, 'VIEW_PRODUCT', 'PRODUCT', 3, 'Premium Seafood Gift Box', '/pages/product/detail', 25, NULL, 'premium', 'anon001', 'MINIAPP', DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), 0),
(NULL, 'VIEW_PRODUCT', 'PRODUCT', 4, 'Fresh Lobster 500g',       '/pages/product/detail', 15, NULL, 'fresh',   'anon001', 'MINIAPP', DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), 0),
(NULL, 'SEARCH',       'KEYWORD', NULL,'seafood',               '/pages/search',          NULL,NULL, NULL,      'anon002', 'H5',      DATE_SUB(NOW(), INTERVAL 2 DAY), NOW(), 0);

-- =============================================================
-- 验证
-- =============================================================
SELECT
    COUNT(*) AS total_records,
    COUNT(DISTINCT member_id) AS unique_members,
    COUNT(DISTINCT behavior_type) AS behavior_types
FROM member_behavior_log;
