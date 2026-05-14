-- =====================================================
-- 导购员代客下单功能 - 数据库初始化SQL
-- 数据库: hy_dt
-- =====================================================
USE hy_dt;

-- 1. 导购员表
CREATE TABLE IF NOT EXISTS `mall_guide_staff` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name`        VARCHAR(50)  NOT NULL                COMMENT '导购员姓名',
  `nickname`    VARCHAR(50)  DEFAULT NULL            COMMENT '导购员昵称（分享时展示给顾客）',
  `phone`       VARCHAR(20)  NOT NULL                COMMENT '手机号',
  `openid`      VARCHAR(100) DEFAULT NULL            COMMENT '微信openid（可选）',
  `store_id`    BIGINT       DEFAULT NULL            COMMENT '所属门店ID',
  `store_name`  VARCHAR(100) DEFAULT NULL            COMMENT '门店名称（冗余）',
  `status`      TINYINT      NOT NULL DEFAULT 1      COMMENT '状态：1-启用 0-禁用',
  `remark`      VARCHAR(255) DEFAULT NULL            COMMENT '备注',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`),
  KEY `idx_store_id` (`store_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='导购员表';

-- 2. 导购员代客下单记录表
CREATE TABLE IF NOT EXISTS `mall_guide_staff_order` (
  `id`           BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `staff_id`     BIGINT         NOT NULL               COMMENT '导购员ID',
  `staff_name`   VARCHAR(50)    DEFAULT NULL            COMMENT '导购员姓名（冗余）',
  `order_no`     VARCHAR(64)    NOT NULL               COMMENT '关联订单号',
  `user_id`      BIGINT         NOT NULL               COMMENT '顾客用户ID',
  `order_amount` DECIMAL(10,2)  NOT NULL DEFAULT 0.00  COMMENT '订单金额（冗余）',
  `commission`   DECIMAL(10,2)  NOT NULL DEFAULT 0.00  COMMENT '佣金金额（预留）',
  `create_time`  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_staff_id` (`staff_id`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='导购员代客下单记录表';

-- 3. 初始化测试数据（导购员示例）
INSERT IGNORE INTO `mall_guide_staff` (`id`, `name`, `nickname`, `phone`, `status`, `remark`) VALUES
(1, 'Guide01', 'Xiaohua', '13800000001', 1, 'Test guide staff 1'),
(2, 'Guide02', 'Xiaomei', '13800000002', 1, 'Test guide staff 2'),
(3, 'Guide03', 'Xiaogang', '13800000003', 0, 'Disabled guide staff');

-- 4. 验证
SELECT 'mall_guide_staff count:' AS info, COUNT(*) AS cnt FROM mall_guide_staff
UNION ALL
SELECT 'mall_guide_staff_order count:', COUNT(*) FROM mall_guide_staff_order;
