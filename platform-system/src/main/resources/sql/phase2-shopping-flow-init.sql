-- ============================================================
-- Phase 2: 核心购物流程 - 数据库初始化脚本
-- 版本: v1.0
-- 日期: 2026-04-29
-- 数据库: hy_dt
-- 说明:
--   1. 新增 mall_store_product（门店商品关联表）
--   2. mall_order_item 补全 line_no / product_code 字段
--   3. 初始化测试数据（门店商品绑定关系）
-- ============================================================

USE hy_dt;

-- ============================================================
-- 一、门店商品关联表
-- 设计说明：
--   Product 是供应链主数据，门店从中圈选自己销售的商品，
--   并可设置门店专属价格（store_price），为空则沿用商品 sale_price。
-- ============================================================

CREATE TABLE IF NOT EXISTS `mall_store_product` (
  `id`            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `store_id`      BIGINT        NOT NULL COMMENT '门店ID',
  `product_id`    BIGINT        NOT NULL COMMENT '商品ID（tb_product.id）',
  `product_code`  VARCHAR(50)   NOT NULL COMMENT '商品编码（冗余，加速查询）',

  -- 门店专属配置
  `store_price`   DECIMAL(10,2) NULL     COMMENT '门店专属价格（NULL=沿用商品sale_price）',
  `sort`          INT           DEFAULT 0 COMMENT '门店内排序（数字越小越靠前）',
  `is_recommend`  TINYINT(1)    DEFAULT 0 COMMENT '是否门店推荐商品',
  `is_featured`   TINYINT(1)    DEFAULT 0 COMMENT '是否首页精选',

  `status`        TINYINT       DEFAULT 1 COMMENT '状态:1-上架 0-下架',
  `create_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '绑定时间',
  `update_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_store_product` (`store_id`, `product_id`),
  INDEX `idx_store_id` (`store_id`),
  INDEX `idx_product_id` (`product_id`),
  INDEX `idx_store_status` (`store_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店商品关联表（门店圈选的可售商品）';


-- ============================================================
-- 二、mall_order_item 补全字段（幂等）
-- ============================================================

-- 补全 product_code 字段（方便对账、查询加速）
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS
             WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order_item' AND COLUMN_NAME='product_code');
SET @sql := IF(@col = 0,
  'ALTER TABLE mall_order_item ADD COLUMN product_code VARCHAR(50) NULL COMMENT ''商品编码(冗余)'' AFTER product_id',
  'SELECT ''mall_order_item.product_code already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 补全 line_no 字段（订单行号）
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS
             WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_order_item' AND COLUMN_NAME='line_no');
SET @sql := IF(@col = 0,
  'ALTER TABLE mall_order_item ADD COLUMN line_no INT NULL DEFAULT 1 COMMENT ''订单行号'' AFTER order_no',
  'SELECT ''mall_order_item.line_no already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;


-- ============================================================
-- 三、初始化测试数据：门店商品绑定
-- 将 tb_product 前20个商品绑定到所有门店（测试用）
-- 生产环境：由管理员手动在后台配置
-- ============================================================

-- 先确保 tb_store 存在数据（依赖 store-multimerchant-init.sql 已执行）
INSERT IGNORE INTO `mall_store_product` (`store_id`, `product_id`, `product_code`, `store_price`, `sort`, `is_recommend`, `is_featured`, `status`)
SELECT
    s.id                AS store_id,
    p.id                AS product_id,
    p.product_code      AS product_code,
    NULL                AS store_price,    -- 沿用商品原价
    ROW_NUMBER() OVER (PARTITION BY s.id ORDER BY p.id) AS sort,
    IF(ROW_NUMBER() OVER (PARTITION BY s.id ORDER BY p.id) <= 3, 1, 0) AS is_recommend,
    IF(ROW_NUMBER() OVER (PARTITION BY s.id ORDER BY p.id) <= 2, 1, 0) AS is_featured,
    1                   AS status
FROM
    tb_store s
    CROSS JOIN (SELECT id, product_code FROM tb_product WHERE status = 1 LIMIT 20) p
WHERE
    s.status = 1;


-- ============================================================
-- 三补充. mall_user 扩展字段（兼容未执行 member-identity-init.sql 的环境）
-- ============================================================

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_user' AND COLUMN_NAME='register_channel');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_user ADD COLUMN register_channel VARCHAR(20) NULL COMMENT ''注册渠道: WECHAT/MALL/POS/SCAN'' AFTER total_amount', 'SELECT ''mall_user.register_channel already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_user' AND COLUMN_NAME='life_cycle_status');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_user ADD COLUMN life_cycle_status VARCHAR(20) NULL COMMENT ''生命周期: NEW/GROWING/MATURE/SLEEP/LOST'' AFTER register_channel', 'SELECT ''mall_user.life_cycle_status already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_user' AND COLUMN_NAME='growth_value');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_user ADD COLUMN growth_value INT DEFAULT 0 COMMENT ''成长值（不可兑换，用于等级维持）'' AFTER life_cycle_status', 'SELECT ''mall_user.growth_value already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_user' AND COLUMN_NAME='alipay_id');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_user ADD COLUMN alipay_id VARCHAR(64) NULL COMMENT ''支付宝ID（OneID多渠道绑定）'' AFTER growth_value', 'SELECT ''mall_user.alipay_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_user' AND COLUMN_NAME='store_id');
SET @sql := IF(@col = 0, 'ALTER TABLE mall_user ADD COLUMN store_id BIGINT NULL COMMENT ''门店ID'' AFTER id', 'SELECT ''mall_user.store_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;


-- ============================================================
-- 验证
-- ============================================================

SELECT 'mall_store_product' AS tbl, COUNT(*) AS rows FROM mall_store_product;

SELECT s.store_name, COUNT(sp.id) AS product_count
FROM tb_store s
LEFT JOIN mall_store_product sp ON sp.store_id = s.id
GROUP BY s.id, s.store_name
ORDER BY s.id;
