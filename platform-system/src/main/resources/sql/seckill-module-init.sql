-- =============================================================================
-- 秒杀模块数据库初始化脚本 (A1 - 超卖漏洞修复)
-- 数据库: hy_dt
-- =============================================================================
USE hy_dt;

-- 1. 秒杀活动表
CREATE TABLE IF NOT EXISTS mall_seckill_activity (
    id                  BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    activity_id         BIGINT          COMMENT '关联营销活动ID',
    activity_name       VARCHAR(100)    COMMENT '活动名称',
    session_name        VARCHAR(50)     COMMENT '场次名称（10点场/14点场）',
    session_start_time  VARCHAR(10)     COMMENT '每日循环场次开始时间(HH:mm)',
    session_end_time    VARCHAR(10)     COMMENT '每日循环场次结束时间(HH:mm)',
    session_date        DATETIME        COMMENT '具体日期场次',
    seckill_start_time  DATETIME        COMMENT '秒杀精确开始时间',
    seckill_end_time    DATETIME        COMMENT '秒杀精确结束时间',
    status              VARCHAR(20)     NOT NULL DEFAULT 'UPCOMING' COMMENT 'UPCOMING/ACTIVE/ENDED',
    banner_image        VARCHAR(500)    COMMENT '背景图',
    min_price           DECIMAL(10,2)   COMMENT '最低价格（展示用）',
    product_count       INT             DEFAULT 0 COMMENT '参与商品数',
    sort_order          INT             DEFAULT 0 COMMENT '排序',
    create_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted          TINYINT         NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_status (status),
    KEY idx_start_time (seckill_start_time),
    KEY idx_end_time (seckill_end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀活动表';

-- 2. 秒杀活动商品表（含秒杀价格和库存）
CREATE TABLE IF NOT EXISTS mall_activity_product (
    id              BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    activity_id     BIGINT          NOT NULL COMMENT '关联秒杀活动ID',
    product_id      BIGINT          NOT NULL COMMENT '商品ID',
    product_code    VARCHAR(50)     COMMENT '商品编码（冗余）',
    product_name    VARCHAR(200)    COMMENT '商品名称（冗余）',
    product_image   VARCHAR(500)    COMMENT '商品图片（冗余）',
    sku_id          BIGINT          COMMENT 'SKU ID（NULL=不区分规格）',
    activity_price  DECIMAL(10,2)   COMMENT '秒杀价格（NULL=原价）',
    discount_rate   DECIMAL(5,4)    COMMENT '折扣率（如0.80=8折）',
    activity_stock  INT             DEFAULT 0 COMMENT '秒杀专属库存(0=不限)',
    sold_count      INT             DEFAULT 0 COMMENT '已售数量',
    limit_per_user  INT             DEFAULT 0 COMMENT '每人限购数(0=不限)',
    sort_order      INT             DEFAULT 0 COMMENT '排序',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_activity_product (activity_id, product_id),
    KEY idx_activity_id (activity_id),
    KEY idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀活动商品表';

-- 3. 秒杀购买记录表（DB层限购依据 + 审计）
CREATE TABLE IF NOT EXISTS mall_seckill_order (
    id          BIGINT  NOT NULL AUTO_INCREMENT COMMENT '主键',
    activity_id BIGINT  NOT NULL COMMENT '秒杀活动ID',
    product_id  BIGINT  NOT NULL COMMENT '商品ID',
    user_id     BIGINT  NOT NULL COMMENT '用户ID',
    quantity    INT     NOT NULL DEFAULT 1 COMMENT '购买数量',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_activity_product_user (activity_id, product_id, user_id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀购买记录（限购校验+审计）';

-- 4. mall_order 表增加秒杀标识字段（如果不存在则添加）
SET @col1_exists = 0;
SELECT COUNT(*) INTO @col1_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'mall_order'
  AND COLUMN_NAME = 'seckill_activity_id';

SET @sql1 = IF(@col1_exists = 0,
    'ALTER TABLE mall_order ADD COLUMN seckill_activity_id BIGINT NULL COMMENT ''秒杀活动ID（非秒杀订单为NULL）'' AFTER remark',
    'SELECT ''seckill_activity_id already exists''');
PREPARE stmt1 FROM @sql1;
EXECUTE stmt1;
DEALLOCATE PREPARE stmt1;

SET @col2_exists = 0;
SELECT COUNT(*) INTO @col2_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'mall_order'
  AND COLUMN_NAME = 'seckill_product_id';

SET @sql2 = IF(@col2_exists = 0,
    'ALTER TABLE mall_order ADD COLUMN seckill_product_id BIGINT NULL COMMENT ''秒杀商品ID（activity_product.product_id）'' AFTER seckill_activity_id',
    'SELECT ''seckill_product_id already exists''');
PREPARE stmt2 FROM @sql2;
EXECUTE stmt2;
DEALLOCATE PREPARE stmt2;

-- 5. 强制清理所有旧测试数据（保证幂等，可重复执行）
-- 清理所有已有的 activity_product 记录（包含重复数据）
DELETE FROM mall_seckill_order;
DELETE FROM mall_activity_product;
DELETE FROM mall_seckill_activity;

-- 插入测试秒杀活动（固定名称，可重复执行；有效期48小时）
INSERT INTO mall_seckill_activity (
    activity_name, session_name,
    seckill_start_time, seckill_end_time,
    status, min_price, product_count, sort_order
) VALUES (
    'A1-Test-Seckill', 'Test-Session',
    DATE_SUB(NOW(), INTERVAL 5 MINUTE),
    DATE_ADD(NOW(), INTERVAL 48 HOUR),
    'ACTIVE', 9.90, 1, 1
);

-- 获取刚插入的活动ID
SET @act_id = LAST_INSERT_ID();

-- 获取一个真实存在的商品ID
SET @prod_id = 0;
SELECT id INTO @prod_id FROM tb_product LIMIT 1;

-- 插入测试活动商品（库存100件，每人限购3件，匹配测试脚本预期）
INSERT INTO mall_activity_product (
    activity_id, product_id, activity_price, activity_stock, sold_count, limit_per_user, sort_order
)
SELECT @act_id, @prod_id, p.sale_price * 0.5, 100, 0, 3, 1
FROM tb_product p
WHERE p.id = @prod_id;

-- 验证插入结果
SELECT
    sa.id AS activity_id,
    sa.activity_name,
    sa.status,
    sa.seckill_start_time,
    sa.seckill_end_time,
    ap.product_id,
    ap.activity_price,
    ap.activity_stock,
    ap.limit_per_user
FROM mall_seckill_activity sa
JOIN mall_activity_product ap ON ap.activity_id = sa.id
WHERE sa.id = @act_id;

SELECT CONCAT('Seckill init done. activityId=', @act_id, ' productId=', @prod_id) AS result;
