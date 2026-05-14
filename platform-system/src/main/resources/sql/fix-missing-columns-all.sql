-- ============================================================
-- 修复缺失的数据库字段（幂等，可重复执行）
-- 数据库: hy_dt
-- 解决问题: Unknown column 'store_id', 'store_name' 等
-- ============================================================
USE hy_dt;

-- ============================================================
-- 1. 创建门店表 tb_store（如不存在）
-- ============================================================
CREATE TABLE IF NOT EXISTS `tb_store` (
  `id`              BIGINT       NOT NULL AUTO_INCREMENT,
  `store_code`      VARCHAR(50)  NOT NULL COMMENT '门店编码',
  `store_name`      VARCHAR(100) NOT NULL COMMENT '门店名称',
  `store_type`      VARCHAR(20)  DEFAULT 'SELF' COMMENT '门店类型:SELF-自营 FRANCHISE-加盟',
  `app_id`          VARCHAR(50)  COMMENT '微信小程序AppID',
  `app_secret`      VARCHAR(100) COMMENT '微信小程序AppSecret',
  `sub_mch_id`      VARCHAR(50)  COMMENT '微信支付子商户号',
  `sub_mch_name`    VARCHAR(100) COMMENT '子商户名称',
  `contact_name`    VARCHAR(50)  COMMENT '联系人',
  `contact_phone`   VARCHAR(20)  COMMENT '联系电话',
  `province`        VARCHAR(50)  COMMENT '省',
  `city`            VARCHAR(50)  COMMENT '市',
  `district`        VARCHAR(50)  COMMENT '区',
  `address`         VARCHAR(200) COMMENT '详细地址',
  `status`          VARCHAR(20)  DEFAULT 'ACTIVE' COMMENT '状态:ACTIVE-正常 CLOSED-已关闭',
  `platform_rate`   DECIMAL(5,4) DEFAULT 0.0300 COMMENT '平台服务费率',
  `create_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP,
  `update_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_store_code` (`store_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店表';

-- ============================================================
-- 2. mall_order 新增字段（幂等）
-- ============================================================
-- store_id
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='store_id');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN store_id BIGINT NULL COMMENT ''门店ID'' AFTER order_no', 'SELECT ''mall_order.store_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- store_name
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='store_name');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN store_name VARCHAR(100) NULL COMMENT ''门店名称'' AFTER store_id', 'SELECT ''mall_order.store_name already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- openid
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='openid');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN openid VARCHAR(100) NULL COMMENT ''小程序OpenID'' AFTER store_name', 'SELECT ''mall_order.openid already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- union_id
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='union_id');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN union_id VARCHAR(100) NULL COMMENT ''微信UnionID'' AFTER openid', 'SELECT ''mall_order.union_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- transaction_id
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='transaction_id');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN transaction_id VARCHAR(100) NULL COMMENT ''微信支付交易号'' AFTER pay_time', 'SELECT ''mall_order.transaction_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- sub_mch_id
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='sub_mch_id');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN sub_mch_id VARCHAR(50) NULL COMMENT ''子商户号'' AFTER transaction_id', 'SELECT ''mall_order.sub_mch_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- split_status
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='split_status');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN split_status VARCHAR(20) DEFAULT ''PENDING'' COMMENT ''分账状态''', 'SELECT ''mall_order.split_status already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- split_amount
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='split_amount');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN split_amount DECIMAL(12,2) NULL COMMENT ''门店实得金额''', 'SELECT ''mall_order.split_amount already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- platform_fee
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='platform_fee');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN platform_fee DECIMAL(10,2) NULL COMMENT ''平台服务费''', 'SELECT ''mall_order.platform_fee already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- platform_fee_rate
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='platform_fee_rate');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN platform_fee_rate DECIMAL(5,4) NULL COMMENT ''平台服务费率快照''', 'SELECT ''mall_order.platform_fee_rate already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- seckill_activity_id
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='seckill_activity_id');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN seckill_activity_id BIGINT NULL COMMENT ''秒杀活动ID''', 'SELECT ''mall_order.seckill_activity_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- seckill_product_id
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='seckill_product_id');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN seckill_product_id BIGINT NULL COMMENT ''秒杀商品ID''', 'SELECT ''mall_order.seckill_product_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- user_level_code
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order' AND COLUMN_NAME='user_level_code');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order ADD COLUMN user_level_code VARCHAR(50) NULL COMMENT ''下单时会员等级''', 'SELECT ''mall_order.user_level_code already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ============================================================
-- 3. mall_cart 新增字段（幂等）
-- ============================================================
-- store_id
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_cart' AND COLUMN_NAME='store_id');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_cart ADD COLUMN store_id BIGINT NULL COMMENT ''门店ID'' AFTER id', 'SELECT ''mall_cart.store_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- openid
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_cart' AND COLUMN_NAME='openid');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_cart ADD COLUMN openid VARCHAR(100) NULL COMMENT ''小程序OpenID'' AFTER store_id', 'SELECT ''mall_cart.openid already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ============================================================
-- 4. mall_order_item 新增 store_id（幂等）
-- ============================================================
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order_item' AND COLUMN_NAME='store_id');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_order_item ADD COLUMN store_id BIGINT NULL COMMENT ''门店ID'' AFTER order_no', 'SELECT ''mall_order_item.store_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ============================================================
-- 5. mall_user 新增 store_id（幂等）
-- ============================================================
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_user' AND COLUMN_NAME='store_id');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_user ADD COLUMN store_id BIGINT NULL COMMENT ''门店ID'' AFTER id', 'SELECT ''mall_user.store_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ============================================================
-- 6. 补充索引（幂等）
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

-- ============================================================
-- 7. 插入默认测试门店（如不存在）
-- ============================================================
INSERT IGNORE INTO `tb_store` (`store_code`, `store_name`, `store_type`, `status`, `platform_rate`)
VALUES ('store_default', '总部直营店', 'SELF', 'ACTIVE', 0.0300);

-- ============================================================
-- 8. 验证结果
-- ============================================================
SELECT TABLE_NAME, COLUMN_NAME, COLUMN_TYPE, COLUMN_COMMENT
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'hy_dt'
  AND TABLE_NAME IN ('mall_order', 'mall_cart', 'mall_order_item', 'mall_user')
  AND COLUMN_NAME IN ('store_id', 'store_name', 'split_status', 'seckill_activity_id', 'user_level_code')
ORDER BY TABLE_NAME, COLUMN_NAME;

SELECT 'Done! All missing columns added.' AS result;
