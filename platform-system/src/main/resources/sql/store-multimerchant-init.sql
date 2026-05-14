-- ============================================================
-- 多商家入驻商城 - 数据库初始化脚本
-- 版本: v1.0
-- 日期: 2026-04-29
-- 数据库: hy_dt
-- 说明:
--   1. 新增 tb_store（门店表）
--   2. 新增 tb_split_rule（分账规则表）
--   3. 新增 tb_split_record（分账记录表）
--   4. 现有表 mall_order / mall_cart / mall_order_item / mall_user 新增 store_id 等字段
-- ============================================================

USE hy_dt;

-- ============================================================
-- 一、新增门店表
-- ============================================================

CREATE TABLE IF NOT EXISTS `tb_store` (
  `id`            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `store_code`    VARCHAR(50)   NOT NULL COMMENT '门店编码(如store_001)',
  `store_name`    VARCHAR(100)  NOT NULL COMMENT '门店名称',
  `store_type`    VARCHAR(20)   DEFAULT 'SELF' COMMENT '门店类型:SELF-自营 FRANCHISE-加盟',

  -- 小程序配置
  `app_id`        VARCHAR(50)   COMMENT '微信小程序AppID',
  `app_secret`    VARCHAR(200)  COMMENT '微信小程序AppSecret(AES加密存储)',

  -- 微信支付配置（服务商模式，分账必需）
  `sub_mch_id`    VARCHAR(50)   COMMENT '微信支付子商户号',
  `sub_mch_name`  VARCHAR(100)  COMMENT '子商户名称',

  -- 门店基础信息
  `contact_name`  VARCHAR(50)   COMMENT '联系人姓名',
  `contact_phone` VARCHAR(20)   COMMENT '联系电话',
  `province`      VARCHAR(50)   COMMENT '省',
  `city`          VARCHAR(50)   COMMENT '市',
  `district`      VARCHAR(50)   COMMENT '区',
  `address`       VARCHAR(200)  COMMENT '详细地址',
  `logo_url`      VARCHAR(500)  COMMENT '门店Logo图片URL',
  `theme_color`   VARCHAR(20)   COMMENT '小程序主题色(如#FF6B35)',

  -- 运营配置
  `freight_rule`  VARCHAR(500)  COMMENT '运费规则JSON:{"free_threshold":99,"default_freight":10}',
  `points_ratio`  DECIMAL(5,2)  DEFAULT 1.00 COMMENT '积分倍率(1.00=1元1积分)',

  `status`        TINYINT       DEFAULT 1 COMMENT '状态:1-正常 0-停用',
  `sort`          INT           DEFAULT 0 COMMENT '排序',
  `remark`        VARCHAR(500)  COMMENT '备注',

  `create_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_store_code` (`store_code`),
  UNIQUE KEY `uk_app_id` (`app_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店表';


-- ============================================================
-- 二、新增分账规则表
-- ============================================================

CREATE TABLE IF NOT EXISTS `tb_split_rule` (
  `id`            BIGINT        NOT NULL AUTO_INCREMENT,
  `store_id`      BIGINT        NOT NULL COMMENT '门店ID',
  `rule_name`     VARCHAR(100)  COMMENT '规则名称',

  `platform_rate` DECIMAL(5,4)  NOT NULL DEFAULT 0.0300 COMMENT '平台服务费率(0.0300=3%)',
  `min_fee`       DECIMAL(10,2) DEFAULT 0.00 COMMENT '最低服务费(元)',
  `max_fee`       DECIMAL(10,2) COMMENT '服务费上限(元，NULL=不限)',

  `settle_cycle`  VARCHAR(20)   DEFAULT 'ORDER' COMMENT '结算周期:ORDER-单笔 DAILY-日结 WEEKLY-周结',
  `settle_delay`  INT           DEFAULT 7 COMMENT '收货确认后N天触发分账',

  `status`        TINYINT       DEFAULT 1 COMMENT '状态:1-启用 0-停用',
  `create_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP,
  `update_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_store_id` (`store_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分账规则表';


-- ============================================================
-- 三、新增分账记录表
-- ============================================================

CREATE TABLE IF NOT EXISTS `tb_split_record` (
  `id`             BIGINT        NOT NULL AUTO_INCREMENT,
  `split_no`       VARCHAR(50)   NOT NULL COMMENT '分账单号(系统生成)',
  `order_no`       VARCHAR(50)   NOT NULL COMMENT '商城订单号',
  `store_id`       BIGINT        NOT NULL COMMENT '门店ID',
  `transaction_id` VARCHAR(100)  COMMENT '微信支付交易号',

  `total_amount`   DECIMAL(12,2) COMMENT '订单实付金额',
  `platform_fee`   DECIMAL(10,2) COMMENT '平台服务费',
  `store_amount`   DECIMAL(12,2) COMMENT '门店实得金额',
  `platform_rate`  DECIMAL(5,4)  COMMENT '执行时的费率快照',

  `status`         VARCHAR(20)   DEFAULT 'PENDING' COMMENT '状态:PENDING/PROCESSING/FINISHED/FAILED',
  `wx_result`      TEXT          COMMENT '微信分账API原始返回',
  `fail_reason`    VARCHAR(500)  COMMENT '失败原因',

  `apply_time`     DATETIME      COMMENT '申请分账时间',
  `finish_time`    DATETIME      COMMENT '分账完成时间',
  `create_time`    DATETIME      DEFAULT CURRENT_TIMESTAMP,

  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_split_no` (`split_no`),
  INDEX `idx_order_no` (`order_no`),
  INDEX `idx_store_id` (`store_id`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分账记录表';


-- ============================================================
-- 四、现有表扩展字段（幂等，已存在则跳过）
-- ============================================================

-- 4.1 mall_order 新增 store_id + 分账相关字段
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='store_id');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN store_id BIGINT NULL COMMENT ''门店ID'' AFTER order_no', 'SELECT ''mall_order.store_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='store_name');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN store_name VARCHAR(100) NULL COMMENT ''门店名称(冗余)'' AFTER store_id', 'SELECT ''mall_order.store_name already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='openid');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN openid VARCHAR(100) NULL COMMENT ''该门店小程序的OpenID'' AFTER store_name', 'SELECT ''mall_order.openid already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='union_id');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN union_id VARCHAR(100) NULL COMMENT ''微信UnionID'' AFTER openid', 'SELECT ''mall_order.union_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='transaction_id');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN transaction_id VARCHAR(100) NULL COMMENT ''微信支付交易号'' AFTER pay_time', 'SELECT ''mall_order.transaction_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='sub_mch_id');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN sub_mch_id VARCHAR(50) NULL COMMENT ''子商户号(分账必需)'' AFTER transaction_id', 'SELECT ''mall_order.sub_mch_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='split_status');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN split_status VARCHAR(20) DEFAULT ''PENDING'' COMMENT ''分账状态:PENDING/PROCESSING/FINISHED/FAILED''', 'SELECT ''mall_order.split_status already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='split_amount');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN split_amount DECIMAL(12,2) NULL COMMENT ''门店实得金额''', 'SELECT ''mall_order.split_amount already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='platform_fee');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN platform_fee DECIMAL(10,2) NULL COMMENT ''平台服务费''', 'SELECT ''mall_order.platform_fee already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='platform_fee_rate');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN platform_fee_rate DECIMAL(5,4) NULL COMMENT ''平台服务费率快照''', 'SELECT ''mall_order.platform_fee_rate already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 4.2 mall_cart 新增 store_id + openid
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_cart' AND COLUMN_NAME='store_id');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_cart ADD COLUMN store_id BIGINT NULL COMMENT ''门店ID'' AFTER id', 'SELECT ''mall_cart.store_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_cart' AND COLUMN_NAME='openid');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_cart ADD COLUMN openid VARCHAR(100) NULL COMMENT ''该门店小程序的OpenID'' AFTER store_id', 'SELECT ''mall_cart.openid already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 4.3 mall_order_item 新增 store_id
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order_item' AND COLUMN_NAME='store_id');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order_item ADD COLUMN store_id BIGINT NULL COMMENT ''门店ID'' AFTER order_no', 'SELECT ''mall_order_item.store_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 4.4 mall_user 新增 store_id（每个用户在每个门店对应一条记录）
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_user' AND COLUMN_NAME='store_id');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_user ADD COLUMN store_id BIGINT NULL COMMENT ''门店ID(NULL=未绑定门店的老数据)'' AFTER id', 'SELECT ''mall_user.store_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ============================================================
-- 五、补充索引（幂等）
-- ============================================================

SET @idx := (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND INDEX_NAME='idx_store_id');
SET @sql := IF(@idx = 0, 'ALTER TABLE mall_order ADD INDEX idx_store_id (store_id)', 'SELECT ''index already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx := (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_cart' AND INDEX_NAME='idx_store_user');
SET @sql := IF(@idx = 0, 'ALTER TABLE mall_cart ADD INDEX idx_store_user (store_id, user_id)', 'SELECT ''index already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx := (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order_item' AND INDEX_NAME='idx_store_id');
SET @sql := IF(@idx = 0, 'ALTER TABLE mall_order_item ADD INDEX idx_store_id (store_id)', 'SELECT ''index already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx := (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_user' AND INDEX_NAME='idx_store_id');
SET @sql := IF(@idx = 0, 'ALTER TABLE mall_user ADD INDEX idx_store_id (store_id)', 'SELECT ''index already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;


-- ============================================================
-- 六、初始化示例数据（5个门店）
-- ============================================================

INSERT IGNORE INTO `tb_store` (`store_code`, `store_name`, `store_type`, `app_id`, `contact_name`, `contact_phone`, `province`, `city`, `district`, `address`, `theme_color`, `points_ratio`, `status`, `sort`) VALUES
('store_001', 'Flagship Store',    'SELF',      'wx_appid_001', 'Manager Wang', '13800000001', 'Beijing',   'Beijing',   'Chaoyang',  'No.1 Main Street',    '#FF6B35', 1.00, 1, 1),
('store_002', 'East District Store', 'SELF',    'wx_appid_002', 'Manager Li',   '13800000002', 'Shanghai',  'Shanghai',  'Pudong',    'No.2 East Avenue',    '#2E7D32', 1.00, 1, 2),
('store_003', 'West District Store', 'FRANCHISE','wx_appid_003', 'Manager Zhang','13800000003', 'Guangzhou', 'Guangzhou', 'Tianhe',    'No.3 West Road',      '#1565C0', 1.20, 1, 3),
('store_004', 'South Gate Store',  'FRANCHISE', 'wx_appid_004', 'Manager Zhao', '13800000004', 'Shenzhen',  'Shenzhen',  'Nanshan',   'No.4 South Gate Blvd','#6A1B9A', 1.00, 1, 4),
('store_005', 'CBD Premium Store', 'SELF',      'wx_appid_005', 'Manager Chen', '13800000005', 'Chengdu',   'Chengdu',   'Jinjiang',  'No.5 CBD Plaza',      '#E65100', 1.50, 1, 5);

-- 初始化分账规则（各门店默认3%平台服务费，7天结算）
INSERT IGNORE INTO `tb_split_rule` (`store_id`, `rule_name`, `platform_rate`, `min_fee`, `settle_cycle`, `settle_delay`, `status`)
SELECT id, CONCAT(store_name, ' - Default Rule'), 0.0300, 0.00, 'ORDER', 7, 1
FROM tb_store;

-- ============================================================
-- 验证
-- ============================================================
SELECT 'tb_store' AS tbl, COUNT(*) AS rows FROM tb_store
UNION ALL SELECT 'tb_split_rule', COUNT(*) FROM tb_split_rule
UNION ALL SELECT 'tb_split_record', COUNT(*) FROM tb_split_record;

SELECT 'mall_order has store_id' AS check_item,
  COUNT(*) AS col_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='store_id';
