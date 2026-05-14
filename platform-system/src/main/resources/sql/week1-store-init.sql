-- ============================================================
-- Week 1 初始化SQL：多商家入驻基础建表 + 测试数据
-- 数据库: hy_dt
-- ============================================================
USE hy_dt;

-- ============================================================
-- 1. 门店表 tb_store
-- ============================================================
CREATE TABLE IF NOT EXISTS `tb_store` (
  `id`              BIGINT       NOT NULL AUTO_INCREMENT,
  `store_code`      VARCHAR(50)  NOT NULL COMMENT '门店编码(如store_001)',
  `store_name`      VARCHAR(100) NOT NULL COMMENT '门店名称',
  `store_type`      VARCHAR(20)  DEFAULT 'SELF' COMMENT '门店类型:SELF-自营 FRANCHISE-加盟',

  -- 小程序配置
  `app_id`          VARCHAR(50)  COMMENT '微信小程序AppID',
  `app_secret`      VARCHAR(100) COMMENT '微信小程序AppSecret(加密存储)',

  -- 微信支付配置（服务商模式）
  `sub_mch_id`      VARCHAR(50)  COMMENT '微信支付子商户号(分账必需)',
  `sub_mch_name`    VARCHAR(100) COMMENT '子商户名称',

  -- 门店信息
  `contact_name`    VARCHAR(50)  COMMENT '联系人',
  `contact_phone`   VARCHAR(20)  COMMENT '联系电话',
  `province`        VARCHAR(50)  COMMENT '省',
  `city`            VARCHAR(50)  COMMENT '市',
  `district`        VARCHAR(50)  COMMENT '区',
  `address`         VARCHAR(200) COMMENT '详细地址',
  `logo_url`        VARCHAR(500) COMMENT '门店Logo',
  `theme_color`     VARCHAR(20)  COMMENT '主题色(如#FF6B35)',

  -- 运营配置
  `freight_rule`    VARCHAR(500) COMMENT '运费规则JSON',
  `points_ratio`    DECIMAL(5,2) DEFAULT 1.00 COMMENT '积分倍率',
  `status`          TINYINT      DEFAULT 1 COMMENT '状态:1-正常 0-停用',
  `sort`            INT          DEFAULT 0 COMMENT '排序',
  `remark`          VARCHAR(500) COMMENT '备注',

  `create_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP,
  `update_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_store_code` (`store_code`),
  UNIQUE KEY `uk_app_id` (`app_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店表';

-- ============================================================
-- 2. 分账规则表 tb_split_rule
-- ============================================================
CREATE TABLE IF NOT EXISTS `tb_split_rule` (
  `id`              BIGINT        NOT NULL AUTO_INCREMENT,
  `store_id`        BIGINT        NOT NULL COMMENT '门店ID',
  `rule_name`       VARCHAR(100)  COMMENT '规则名称',
  `platform_rate`   DECIMAL(5,4)  NOT NULL DEFAULT 0.0300 COMMENT '平台服务费率(0.03=3%)',
  `min_fee`         DECIMAL(10,2) DEFAULT 0 COMMENT '最低服务费(元)',
  `max_fee`         DECIMAL(10,2) COMMENT '最高服务费上限(元)',
  `settle_cycle`    VARCHAR(20)   DEFAULT 'ORDER' COMMENT '结算周期:ORDER/DAILY/WEEKLY',
  `settle_delay`    INT           DEFAULT 7 COMMENT '结算延迟天数(确认收货后N天触发分账)',
  `status`          TINYINT       DEFAULT 1,
  `create_time`     DATETIME      DEFAULT CURRENT_TIMESTAMP,
  `update_time`     DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_store_id` (`store_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分账规则表';

-- ============================================================
-- 3. 分账记录表 tb_split_record
-- ============================================================
CREATE TABLE IF NOT EXISTS `tb_split_record` (
  `id`              BIGINT        NOT NULL AUTO_INCREMENT,
  `split_no`        VARCHAR(50)   NOT NULL COMMENT '分账单号',
  `order_no`        VARCHAR(50)   NOT NULL COMMENT '商城订单号',
  `store_id`        BIGINT        NOT NULL COMMENT '门店ID',
  `transaction_id`  VARCHAR(100)  COMMENT '微信支付交易号',
  `total_amount`    DECIMAL(12,2) COMMENT '订单实付金额',
  `platform_fee`    DECIMAL(10,2) COMMENT '平台服务费',
  `store_amount`    DECIMAL(12,2) COMMENT '门店实得金额',
  `status`          VARCHAR(20)   DEFAULT 'PENDING' COMMENT '状态:PENDING/PROCESSING/FINISHED/FAILED',
  `wx_result`       TEXT          COMMENT '微信分账API返回结果',
  `fail_reason`     VARCHAR(500)  COMMENT '失败原因',
  `apply_time`      DATETIME      COMMENT '申请分账时间',
  `finish_time`     DATETIME      COMMENT '分账完成时间',
  `create_time`     DATETIME      DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_split_no` (`split_no`),
  INDEX `idx_order_no` (`order_no`),
  INDEX `idx_store_id` (`store_id`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分账记录表';

-- ============================================================
-- 4. 现有表新增 store_id 字段（幂等执行）
-- ============================================================

-- mall_order 新增 store_id, store_name, union_id, sub_mch_id, split字段
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='store_id');
SET @sql := IF(@col=0, 'ALTER TABLE mall_order ADD COLUMN store_id BIGINT NOT NULL DEFAULT 1 COMMENT ''门店ID'' AFTER order_no', 'SELECT ''mall_order.store_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='store_name');
SET @sql := IF(@col=0, 'ALTER TABLE mall_order ADD COLUMN store_name VARCHAR(100) COMMENT ''门店名称'' AFTER store_id', 'SELECT ''already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='union_id');
SET @sql := IF(@col=0, 'ALTER TABLE mall_order ADD COLUMN union_id VARCHAR(100) COMMENT ''微信UnionID'' AFTER openid', 'SELECT ''already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='sub_mch_id');
SET @sql := IF(@col=0, 'ALTER TABLE mall_order ADD COLUMN sub_mch_id VARCHAR(50) COMMENT ''子商户号'' AFTER transaction_id', 'SELECT ''already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='split_status');
SET @sql := IF(@col=0, 'ALTER TABLE mall_order ADD COLUMN split_status VARCHAR(20) DEFAULT ''PENDING'' COMMENT ''分账状态''', 'SELECT ''already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='split_amount');
SET @sql := IF(@col=0, 'ALTER TABLE mall_order ADD COLUMN split_amount DECIMAL(12,2) COMMENT ''门店实得金额''', 'SELECT ''already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='platform_fee');
SET @sql := IF(@col=0, 'ALTER TABLE mall_order ADD COLUMN platform_fee DECIMAL(10,2) COMMENT ''平台服务费''', 'SELECT ''already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='platform_fee_rate');
SET @sql := IF(@col=0, 'ALTER TABLE mall_order ADD COLUMN platform_fee_rate DECIMAL(5,4) COMMENT ''平台服务费率''', 'SELECT ''already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- mall_cart 新增 store_id
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_cart' AND COLUMN_NAME='store_id');
SET @sql := IF(@col=0, 'ALTER TABLE mall_cart ADD COLUMN store_id BIGINT NOT NULL DEFAULT 1 COMMENT ''门店ID'' AFTER id', 'SELECT ''mall_cart.store_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- mall_user 新增 store_id, union_id
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_user' AND COLUMN_NAME='store_id');
SET @sql := IF(@col=0, 'ALTER TABLE mall_user ADD COLUMN store_id BIGINT NOT NULL DEFAULT 1 COMMENT ''门店ID'' AFTER id', 'SELECT ''mall_user.store_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_user' AND COLUMN_NAME='union_id');
SET @sql := IF(@col=0, 'ALTER TABLE mall_user ADD COLUMN union_id VARCHAR(100) COMMENT ''微信UnionID(跨店识别)'' AFTER openid', 'SELECT ''mall_user.union_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- mall_order_item 新增 store_id
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order_item' AND COLUMN_NAME='store_id');
SET @sql := IF(@col=0, 'ALTER TABLE mall_order_item ADD COLUMN store_id BIGINT NOT NULL DEFAULT 1 COMMENT ''门店ID'' AFTER order_no', 'SELECT ''mall_order_item.store_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 补充索引
SET @idx := (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND INDEX_NAME='idx_store_id');
SET @sql := IF(@idx=0, 'ALTER TABLE mall_order ADD INDEX idx_store_id (store_id)', 'SELECT ''index already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx := (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_cart' AND INDEX_NAME='idx_store_user');
SET @sql := IF(@idx=0, 'ALTER TABLE mall_cart ADD INDEX idx_store_user (store_id, user_id)', 'SELECT ''index already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx := (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_user' AND INDEX_NAME='idx_store_id');
SET @sql := IF(@idx=0, 'ALTER TABLE mall_user ADD INDEX idx_store_id (store_id)', 'SELECT ''index already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ============================================================
-- 5. 初始化测试门店数据
-- ============================================================
INSERT INTO `tb_store` (`store_code`, `store_name`, `store_type`, `app_id`, `app_secret`,
  `sub_mch_id`, `sub_mch_name`, `contact_name`, `contact_phone`,
  `province`, `city`, `district`, `address`, `logo_url`, `theme_color`,
  `freight_rule`, `points_ratio`, `status`, `sort`, `remark`)
VALUES
  ('store_001', 'Yunmulian Flagship', 'SELF', 'wx_appid_store_001', 'appsecret_001_placeholder',
   'sub_mch_001', 'Yunmulian Co. Ltd', 'Zhang San', '13800000001',
   'Guangdong', 'Shenzhen', 'Nanshan',
   'Science Park South Road', 'https://cdn.placeholder.com/store_001/logo.png', '#FF6B35',
   '{"free_threshold":99,"default_freight":10}', 1.00, 1, 1, 'Self-operated flagship store'),
  ('store_002', 'East Fresh Store', 'FRANCHISE', 'wx_appid_store_002', 'appsecret_002_placeholder',
   'sub_mch_002', 'East Fresh Foods', 'Li Si', '13800000002',
   'Guangdong', 'Shenzhen', 'Longhua',
   'Longhua Street No.88', 'https://cdn.placeholder.com/store_002/logo.png', '#2E7D32',
   '{"free_threshold":59,"default_freight":8}', 1.20, 1, 2, 'Franchise fresh store')
ON DUPLICATE KEY UPDATE
  `store_name` = VALUES(`store_name`),
  `status` = VALUES(`status`);

-- 初始化分账规则
INSERT INTO `tb_split_rule` (`store_id`, `rule_name`, `platform_rate`, `min_fee`, `max_fee`, `settle_cycle`, `settle_delay`, `status`)
SELECT id, CONCAT(store_name, ' - Split Rule'), 0.0300, 1.00, 500.00, 'ORDER', 7, 1
FROM `tb_store`
WHERE store_code IN ('store_001', 'store_002')
ON DUPLICATE KEY UPDATE `platform_rate` = VALUES(`platform_rate`);

-- ============================================================
-- 6. 验证查询
-- ============================================================
SELECT '=== tb_store ===' AS info;
SELECT id, store_code, store_name, app_id, status FROM tb_store;

SELECT '=== mall_order new columns ===' AS info;
SELECT COLUMN_NAME, COLUMN_TYPE, COLUMN_COMMENT
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order'
AND COLUMN_NAME IN ('store_id','store_name','union_id','sub_mch_id','split_status','split_amount','platform_fee')
ORDER BY ORDINAL_POSITION;
