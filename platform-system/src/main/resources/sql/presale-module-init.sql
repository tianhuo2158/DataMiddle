-- ==========================================================
-- 预售模块数据库初始化 SQL
-- 数据库: hy_dt
-- ==========================================================
USE hy_dt;

-- ----------------------------------------------------------
-- 1. 预售活动主表
-- ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_presale_activity` (
  `id`                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `activity_name`       VARCHAR(100) NOT NULL COMMENT '活动名称',
  `description`         TEXT                  COMMENT '活动描述',
  `cover_image`         VARCHAR(500)          COMMENT '封面图URL',
  `status`              VARCHAR(20)  NOT NULL DEFAULT 'DRAFT'
                        COMMENT '状态: DRAFT/ACTIVE/BALANCE/SHIPPING/ENDED/CANCELLED',
  `total_presale_qty`   INT          NOT NULL DEFAULT 0  COMMENT '预售总配额',
  `current_presale_qty` INT          NOT NULL DEFAULT 0  COMMENT '当前已售数量',
  `deposit_start`       DATETIME              COMMENT '定金支付开始时间',
  `deposit_end`         DATETIME              COMMENT '定金支付截止时间',
  `balance_start`       DATETIME              COMMENT '尾款支付开始时间',
  `balance_end`         DATETIME              COMMENT '尾款支付截止时间',
  `ship_start`          DATETIME              COMMENT '预计发货开始时间',
  `ship_end`            DATETIME              COMMENT '预计发货截止时间',
  `remark`              VARCHAR(500)          COMMENT '备注',
  `create_time`         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预售活动主表';

-- ----------------------------------------------------------
-- 2. 预售活动商品表
-- ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_presale_activity_product` (
  `id`                   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `presale_activity_id`  BIGINT       NOT NULL COMMENT '关联预售活动ID',
  `product_id`           BIGINT                COMMENT '商品ID',
  `product_name`         VARCHAR(200)          COMMENT '商品名称（冗余）',
  `product_image`        VARCHAR(500)          COMMENT '商品图片（冗余）',
  `specification`        VARCHAR(200)          COMMENT '规格',
  `deposit_amount`       DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '定金金额',
  `balance_amount`       DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '尾款金额',
  `presale_price`        DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '预售价格（定金+尾款）',
  `original_price`       DECIMAL(12,2)          COMMENT '原价',
  `quota`                INT                    COMMENT '商品配额（0=不限）',
  `create_time`          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_activity_id` (`presale_activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预售活动商品表';

-- ----------------------------------------------------------
-- 3. 预售订单表
-- ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_presale_order` (
  `id`                    BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `presale_order_no`      VARCHAR(50)  NOT NULL COMMENT '预售订单号',
  `presale_activity_id`   BIGINT       NOT NULL COMMENT '关联预售活动ID',
  `user_id`               BIGINT       NOT NULL COMMENT '用户ID',
  `product_id`            BIGINT                COMMENT '商品ID',
  `product_name`          VARCHAR(200)          COMMENT '商品名称（冗余）',
  `cover_image`           VARCHAR(500)          COMMENT '商品图片（冗余）',
  `specification`         VARCHAR(200)          COMMENT '规格',
  `quantity`              INT          NOT NULL DEFAULT 1 COMMENT '购买数量',
  `unit_price`            DECIMAL(12,2) NOT NULL COMMENT '单价（预售价）',
  `deposit_amount`        DECIMAL(12,2) NOT NULL COMMENT '定金金额（单笔）',
  `balance_amount`        DECIMAL(12,2) NOT NULL COMMENT '尾款金额（单笔）',
  `total_amount`          DECIMAL(12,2) NOT NULL COMMENT '订单总金额',
  `status`                VARCHAR(30)  NOT NULL DEFAULT 'PENDING_DEPOSIT'
                          COMMENT '状态: PENDING_DEPOSIT/DEPOSIT_PAID/PENDING_BALANCE/BALANCE_PAID/SHIPPING/COMPLETED/CANCELLED',
  `deposit_pay_time`      DATETIME              COMMENT '定金支付时间',
  `balance_deadline`      DATETIME              COMMENT '尾款截止时间',
  `balance_pay_time`      DATETIME              COMMENT '尾款支付时间',
  `receiver_name`         VARCHAR(50)           COMMENT '收货人姓名',
  `receiver_phone`        VARCHAR(20)           COMMENT '收货人电话',
  `receiver_province`     VARCHAR(50)           COMMENT '收货省份',
  `receiver_city`         VARCHAR(50)           COMMENT '收货城市',
  `receiver_address`      VARCHAR(300)          COMMENT '详细地址',
  `logistics_company`     VARCHAR(50)           COMMENT '物流公司',
  `tracking_no`           VARCHAR(100)          COMMENT '物流单号',
  `estimated_delivery`    DATETIME              COMMENT '预计送达时间',
  `cancel_reason`         VARCHAR(300)          COMMENT '取消原因',
  `create_time`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`presale_order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_activity_id` (`presale_activity_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预售订单表';

-- ----------------------------------------------------------
-- 4. 测试数据：2个预售活动
-- ----------------------------------------------------------
INSERT INTO `mall_presale_activity`
  (`activity_name`, `description`, `status`, `total_presale_qty`, `current_presale_qty`,
   `deposit_start`, `deposit_end`, `balance_start`, `balance_end`, `ship_start`, `ship_end`, `remark`)
VALUES
  ('Xinjiang Aksu Apple 20kg Gift Box (Presale)',
   'Premium Xinjiang Aksu Apple, 20kg per box, cold chain delivery',
   'ACTIVE', 200, 38,
   NOW() - INTERVAL 2 DAY, NOW() + INTERVAL 15 DAY,
   NOW() + INTERVAL 16 DAY, NOW() + INTERVAL 25 DAY,
   NOW() + INTERVAL 30 DAY, NOW() + INTERVAL 35 DAY,
   'Presale Activity 1'),
  ('Xinjiang Korla Pear 10kg Gift Box (Presale)',
   'Premium Korla Pear, sweet and crispy, 10kg per box',
   'ACTIVE', 150, 12,
   NOW() - INTERVAL 1 DAY, NOW() + INTERVAL 20 DAY,
   NOW() + INTERVAL 21 DAY, NOW() + INTERVAL 30 DAY,
   NOW() + INTERVAL 35 DAY, NOW() + INTERVAL 40 DAY,
   'Presale Activity 2');

-- ----------------------------------------------------------
-- 5. 活动商品数据（关联上面插入的活动）
-- ----------------------------------------------------------
INSERT INTO `mall_presale_activity_product`
  (`presale_activity_id`, `product_id`, `product_name`, `specification`,
   `deposit_amount`, `balance_amount`, `presale_price`, `original_price`, `quota`)
SELECT a.id, NULL,
       'Xinjiang Aksu Apple 20kg', '20kg Gift Box',
       29.90, 59.10, 89.00, 108.00, 200
FROM `mall_presale_activity` a
WHERE a.activity_name LIKE '%Aksu Apple%'
LIMIT 1;

INSERT INTO `mall_presale_activity_product`
  (`presale_activity_id`, `product_id`, `product_name`, `specification`,
   `deposit_amount`, `balance_amount`, `presale_price`, `original_price`, `quota`)
SELECT a.id, NULL,
       'Xinjiang Korla Pear 10kg', '10kg Gift Box',
       19.90, 39.10, 59.00, 75.00, 150
FROM `mall_presale_activity` a
WHERE a.activity_name LIKE '%Korla Pear%'
LIMIT 1;

-- ----------------------------------------------------------
-- 6. 查询验证
-- ----------------------------------------------------------
SELECT id, activity_name, status, total_presale_qty, current_presale_qty,
       deposit_start, deposit_end, ship_start
FROM mall_presale_activity;

SELECT p.id, p.presale_activity_id, p.product_name, p.deposit_amount,
       p.balance_amount, p.presale_price, p.original_price
FROM mall_presale_activity_product p;

SELECT 'Tables created successfully' AS result;
