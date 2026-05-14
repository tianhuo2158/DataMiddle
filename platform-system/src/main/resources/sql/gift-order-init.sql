-- =====================================================================
-- 送礼订单表初始化 SQL
-- 数据库: hy_dt
-- 幂等执行：CREATE TABLE IF NOT EXISTS
-- =====================================================================

USE hy_dt;

CREATE TABLE IF NOT EXISTS `mall_gift_order` (
    `id`                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `gift_order_no`       VARCHAR(64)  NOT NULL COMMENT '礼物订单号',
    `sender_id`           BIGINT       NOT NULL COMMENT '送礼人用户ID',
    `receiver_id`         BIGINT       DEFAULT NULL COMMENT '收礼人用户ID',
    `order_no`            VARCHAR(64)  DEFAULT NULL COMMENT '关联商城订单号',
    `gift_token`          VARCHAR(128) NOT NULL COMMENT '礼物令牌（唯一）',
    `product_id`          BIGINT       NOT NULL COMMENT '商品ID',
    `product_name`        VARCHAR(200) DEFAULT NULL COMMENT '商品名称（冗余）',
    `product_image`       VARCHAR(500) DEFAULT NULL COMMENT '商品图片（冗余）',
    `quantity`            INT          NOT NULL DEFAULT 1 COMMENT '数量',
    `unit_price`          DECIMAL(12,2) DEFAULT '0.00' COMMENT '单价',
    `total_amount`        DECIMAL(12,2) DEFAULT '0.00' COMMENT '总金额',
    `gift_message`        VARCHAR(500) DEFAULT NULL COMMENT '礼物留言',
    `status`              VARCHAR(30)  NOT NULL DEFAULT 'PENDING_ADDRESS' COMMENT '状态: PENDING_PAY/PENDING_ADDRESS/PROCESSING/SHIPPED/COMPLETED/EXPIRED',
    `receiver_name`       VARCHAR(50)  DEFAULT NULL COMMENT '收件人姓名',
    `receiver_phone`      VARCHAR(20)  DEFAULT NULL COMMENT '收件人手机',
    `province`            VARCHAR(50)  DEFAULT NULL COMMENT '省份',
    `city`                VARCHAR(50)  DEFAULT NULL COMMENT '城市',
    `district`            VARCHAR(50)  DEFAULT NULL COMMENT '区县',
    `address`             VARCHAR(300) DEFAULT NULL COMMENT '详细地址',
    `token_expire_time`   DATETIME     DEFAULT NULL COMMENT '令牌过期时间（默认7天）',
    `address_submit_time` DATETIME     DEFAULT NULL COMMENT '地址提交时间',
    `create_time`         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`          TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-否 1-是',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_gift_order_no` (`gift_order_no`),
    UNIQUE KEY `uk_gift_token` (`gift_token`),
    KEY `idx_sender_id` (`sender_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='送礼订单表';

SELECT 'mall_gift_order table created/verified' AS status;
