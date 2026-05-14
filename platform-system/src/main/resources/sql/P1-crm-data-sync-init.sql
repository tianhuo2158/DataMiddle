-- P1 CRM与平台数据打通 - 数据库初始化SQL
-- 数据库: hy_dt
-- 创建时间: 2026-04-22

USE hy_dt;

-- ============================================================
-- 1. 客户画像表 (customer_profile)
-- ============================================================
CREATE TABLE IF NOT EXISTS `customer_profile` (
    `id`                  BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `customer_id`         BIGINT          NOT NULL COMMENT '关联客户ID(customer.id)',
    `customer_code`       VARCHAR(64)     NOT NULL COMMENT '客户编码',
    `last_order_time`     DATETIME        NULL COMMENT '最近下单时间(R-Recency)',
    `order_count`         INT             NOT NULL DEFAULT 0 COMMENT '累计订单数(F-Frequency)',
    `total_amount`        DECIMAL(18,2)   NOT NULL DEFAULT 0 COMMENT '累计消费金额(M-Monetary)',
    `avg_order_amount`    DECIMAL(18,2)   NOT NULL DEFAULT 0 COMMENT '平均订单金额',
    `top_category`        VARCHAR(64)     NULL COMMENT '偏好品类',
    `top_product_code`    VARCHAR(64)     NULL COMMENT '偏好SKU编码',
    `top_product_name`    VARCHAR(128)    NULL COMMENT '偏好SKU名称',
    `rfm_score`           DECIMAL(5,2)    NOT NULL DEFAULT 0 COMMENT 'RFM综合评分(0-100)',
    `customer_level`      VARCHAR(16)     NOT NULL DEFAULT 'D' COMMENT '客户等级: S/A/B/C/D',
    `avg_purchase_cycle`  INT             NULL COMMENT '平均购买周期(天)',
    `predicted_next_order`DATETIME        NULL COMMENT '预测下次下单时间',
    `prefer_season`       VARCHAR(32)     NULL COMMENT '偏好季节',
    `tags`                VARCHAR(512)    NULL COMMENT '标签(逗号分隔)',
    `remark`              VARCHAR(512)    NULL COMMENT '备注',
    `create_time`         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `is_deleted`          TINYINT         NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_customer_id` (`customer_id`),
    KEY `idx_customer_code` (`customer_code`),
    KEY `idx_customer_level` (`customer_level`),
    KEY `idx_last_order_time` (`last_order_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户画像表';

-- ============================================================
-- 2. 客户拜访记录表 (customer_visit)
-- ============================================================
CREATE TABLE IF NOT EXISTS `customer_visit` (
    `id`              BIGINT          NOT NULL AUTO_INCREMENT,
    `customer_id`     BIGINT          NOT NULL COMMENT '关联客户ID',
    `customer_code`   VARCHAR(64)     NOT NULL COMMENT '客户编码',
    `customer_name`   VARCHAR(128)    NOT NULL COMMENT '客户名称',
    `visit_no`        VARCHAR(64)     NOT NULL COMMENT '拜访单号',
    `visit_type`      TINYINT         NOT NULL DEFAULT 1 COMMENT '1-上门 2-电话 3-线上 4-展会',
    `visit_time`      DATETIME        NOT NULL COMMENT '拜访时间',
    `visitor`         VARCHAR(64)     NOT NULL COMMENT '拜访人',
    `contact_person`  VARCHAR(64)     NULL COMMENT '被拜访联系人',
    `location`        VARCHAR(256)    NULL COMMENT '拜访地点',
    `purpose`         VARCHAR(256)    NULL COMMENT '拜访目的',
    `content`         TEXT            NULL COMMENT '拜访内容',
    `outcome`         VARCHAR(512)    NULL COMMENT '拜访成果',
    `follow_up`       VARCHAR(512)    NULL COMMENT '后续跟进',
    `next_visit_time` DATETIME        NULL COMMENT '下次拜访时间',
    `status`          TINYINT         NOT NULL DEFAULT 1 COMMENT '1-计划中 2-已完成 3-已取消',
    `images`          TEXT            NULL COMMENT '图片URL(JSON数组)',
    `create_by`       VARCHAR(64)     NULL,
    `update_by`       VARCHAR(64)     NULL,
    `create_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `is_deleted`      TINYINT         NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_visit_no` (`visit_no`),
    KEY `idx_customer_id` (`customer_id`),
    KEY `idx_visitor` (`visitor`),
    KEY `idx_visit_time` (`visit_time`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户拜访记录表';

-- ============================================================
-- 3. B2B合同管理表 (b2b_contract)
-- ============================================================
CREATE TABLE IF NOT EXISTS `b2b_contract` (
    `id`                  BIGINT          NOT NULL AUTO_INCREMENT,
    `contract_no`         VARCHAR(64)     NOT NULL COMMENT '合同编号',
    `customer_id`         BIGINT          NOT NULL COMMENT '关联客户ID',
    `customer_code`       VARCHAR(64)     NOT NULL COMMENT '客户编码',
    `customer_name`       VARCHAR(128)    NOT NULL COMMENT '客户名称',
    `contract_name`       VARCHAR(256)    NOT NULL COMMENT '合同名称',
    `contract_type`       TINYINT         NOT NULL DEFAULT 1 COMMENT '1-年度框架 2-项目 3-补充协议',
    `sign_date`           DATE            NOT NULL COMMENT '签订日期',
    `start_date`          DATE            NOT NULL COMMENT '开始日期',
    `end_date`            DATE            NOT NULL COMMENT '到期日期',
    `contract_amount`     DECIMAL(18,2)   NOT NULL DEFAULT 0 COMMENT '合同金额',
    `fulfilled_amount`    DECIMAL(18,2)   NOT NULL DEFAULT 0 COMMENT '已履约金额',
    `fulfill_rate`        DECIMAL(5,2)    NOT NULL DEFAULT 0 COMMENT '履约率(%)',
    `payment_terms`       VARCHAR(256)    NULL COMMENT '付款条件',
    `delivery_terms`      VARCHAR(256)    NULL COMMENT '交货条件',
    `status`              TINYINT         NOT NULL DEFAULT 1 COMMENT '1-草稿 2-执行中 3-已完成 4-已到期 5-已终止',
    `our_signer`          VARCHAR(64)     NULL COMMENT '我方签署人',
    `their_signer`        VARCHAR(64)     NULL COMMENT '对方签署人',
    `file_url`            VARCHAR(512)    NULL COMMENT '合同文件URL',
    `auto_renew`          TINYINT         NOT NULL DEFAULT 0 COMMENT '是否自动续签',
    `renew_count`         INT             NOT NULL DEFAULT 0 COMMENT '续签次数',
    `parent_contract_no`  VARCHAR(64)     NULL COMMENT '母合同编号',
    `remark`              VARCHAR(512)    NULL,
    `create_by`           VARCHAR(64)     NULL,
    `update_by`           VARCHAR(64)     NULL,
    `create_time`         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `is_deleted`          TINYINT         NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_contract_no` (`contract_no`),
    KEY `idx_customer_id` (`customer_id`),
    KEY `idx_status` (`status`),
    KEY `idx_end_date` (`end_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='B2B合同管理表';

-- ============================================================
-- 4. CRM同步日志表 (crm_sync_log)
-- ============================================================
CREATE TABLE IF NOT EXISTS `crm_sync_log` (
    `id`          BIGINT          NOT NULL AUTO_INCREMENT,
    `sync_type`   VARCHAR(32)     NOT NULL COMMENT 'ORDER_TO_PROFILE/MANUAL_REFRESH',
    `customer_id` BIGINT          NOT NULL COMMENT '客户ID',
    `order_no`    VARCHAR(64)     NULL COMMENT '关联订单号',
    `before_data` TEXT            NULL COMMENT '同步前快照(JSON)',
    `after_data`  TEXT            NULL COMMENT '同步后快照(JSON)',
    `status`      TINYINT         NOT NULL DEFAULT 1 COMMENT '1-成功 2-失败',
    `error_msg`   VARCHAR(512)    NULL COMMENT '失败原因',
    `create_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_customer_id` (`customer_id`),
    KEY `idx_sync_type` (`sync_type`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CRM同步日志表';

-- ============================================================
-- 5. 初始化测试数据
-- ============================================================
-- 客户画像测试数据（基于已有customer表数据）
INSERT INTO `customer_profile` (`customer_id`, `customer_code`, `last_order_time`, `order_count`, `total_amount`, `avg_order_amount`, `top_category`, `rfm_score`, `customer_level`, `avg_purchase_cycle`, `tags`)
SELECT 
    c.id, c.customer_code,
    DATE_SUB(NOW(), INTERVAL FLOOR(RAND()*30) DAY),
    FLOOR(RAND()*50 + 5),
    ROUND(RAND()*500000 + 10000, 2),
    ROUND(RAND()*20000 + 2000, 2),
    ELT(FLOOR(RAND()*5)+1, 'cooked', 'newprod', 'seasoning', 'frozen', 'beverage'),
    ROUND(RAND()*60 + 30, 2),
    ELT(FLOOR(RAND()*5)+1, 'S','A','A','B','C'),
    FLOOR(RAND()*30 + 7),
    'B2B,key-account'
FROM customer c
WHERE c.is_deleted = 0
LIMIT 10
ON DUPLICATE KEY UPDATE update_time = NOW();

-- 拜访记录测试数据
INSERT INTO `customer_visit` (`customer_id`, `customer_code`, `customer_name`, `visit_no`, `visit_type`, `visit_time`, `visitor`, `contact_person`, `purpose`, `content`, `outcome`, `status`)
SELECT 
    c.id, c.customer_code, c.customer_name,
    CONCAT('VIS', DATE_FORMAT(NOW(),'%Y%m%d'), LPAD(c.id, 4, '0')),
    FLOOR(RAND()*4+1),
    DATE_SUB(NOW(), INTERVAL FLOOR(RAND()*60) DAY),
    ELT(FLOOR(RAND()*3)+1, 'Zhang San', 'Li Si', 'Wang Wu'),
    c.contact_person,
    'Annual contract renewal discussion',
    'Discussed product pricing and delivery schedule for next year',
    'Customer agreed to renew, pending contract draft',
    2
FROM customer c
WHERE c.is_deleted = 0
LIMIT 5;

-- 合同测试数据
INSERT INTO `b2b_contract` (`contract_no`, `customer_id`, `customer_code`, `customer_name`, `contract_name`, `contract_type`, `sign_date`, `start_date`, `end_date`, `contract_amount`, `fulfilled_amount`, `fulfill_rate`, `status`, `our_signer`, `their_signer`)
SELECT
    CONCAT('CON', YEAR(NOW()), LPAD(c.id, 6, '0')),
    c.id, c.customer_code, c.customer_name,
    CONCAT(c.customer_name, ' Annual Supply Contract ', YEAR(NOW())),
    1,
    DATE_FORMAT(DATE_SUB(NOW(), INTERVAL 3 MONTH), '%Y-%m-01'),
    DATE_FORMAT(DATE_SUB(NOW(), INTERVAL 3 MONTH), '%Y-%m-01'),
    DATE_FORMAT(DATE_ADD(NOW(), INTERVAL 9 MONTH), '%Y-%m-28'),
    ROUND(RAND()*1000000 + 100000, 2),
    ROUND(RAND()*300000 + 50000, 2),
    ROUND(RAND()*60 + 20, 2),
    2,
    'Sales Manager',
    c.contact_person
FROM customer c
WHERE c.is_deleted = 0
LIMIT 5;

SELECT 'P1 CRM tables created and test data initialized!' AS result;
