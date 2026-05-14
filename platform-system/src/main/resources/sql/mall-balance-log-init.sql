-- ==========================================
-- 会员余额流水表初始化
-- 数据库: hy_dt
-- 执行前确保: mall_user 表已存在且有 current_balance / total_recharge 字段
-- ==========================================
USE hy_dt;

-- 创建余额流水表（幂等）
CREATE TABLE IF NOT EXISTS mall_balance_log (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id        BIGINT       NOT NULL                COMMENT '会员ID',
    type           VARCHAR(20)  NOT NULL                COMMENT '流水类型: RECHARGE/CONSUME/REFUND/ADMIN_ADD/ADMIN_DEDUCT',
    amount         DECIMAL(12,2) NOT NULL               COMMENT '变动金额（正数增加，负数减少）',
    before_balance DECIMAL(12,2) NOT NULL DEFAULT 0     COMMENT '变动前余额',
    after_balance  DECIMAL(12,2) NOT NULL DEFAULT 0     COMMENT '变动后余额',
    ref_no         VARCHAR(64)  DEFAULT NULL            COMMENT '关联单号（充值单/订单号等）',
    remark         VARCHAR(255) DEFAULT NULL            COMMENT '备注',
    status         VARCHAR(20)  NOT NULL DEFAULT 'SUCCESS' COMMENT '状态: SUCCESS/PENDING/FAILED',
    create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_user_id  (user_id),
    KEY idx_type     (type),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员余额流水表';

-- 确保 mall_user 表有余额相关字段（幂等）
SET @col1 = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_user' AND COLUMN_NAME='current_balance');
SET @sql1 = IF(@col1 = 0,
    'ALTER TABLE mall_user ADD COLUMN current_balance DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT ''账户当前余额'' AFTER used_points',
    'SELECT ''current_balance already exists''');
PREPARE stmt1 FROM @sql1; EXECUTE stmt1; DEALLOCATE PREPARE stmt1;

SET @col2 = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA='hy_dt' AND TABLE_NAME='mall_user' AND COLUMN_NAME='total_recharge');
SET @sql2 = IF(@col2 = 0,
    'ALTER TABLE mall_user ADD COLUMN total_recharge DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT ''累计充值总额'' AFTER current_balance',
    'SELECT ''total_recharge already exists''');
PREPARE stmt2 FROM @sql2; EXECUTE stmt2; DEALLOCATE PREPARE stmt2;

-- 插入测试数据（如果 mall_user 已有数据则跳过）
-- 为 id=1 的会员添加示例余额记录（仅供测试，可删除）
/*
INSERT INTO mall_balance_log (user_id, type, amount, before_balance, after_balance, ref_no, remark, status)
SELECT 1, 'RECHARGE', 200.00, 0.00, 200.00, 'RC20260430001', 'init test recharge', 'SUCCESS'
FROM DUAL
WHERE EXISTS (SELECT 1 FROM mall_user WHERE id = 1)
  AND NOT EXISTS (SELECT 1 FROM mall_balance_log WHERE user_id = 1 LIMIT 1);
*/

SELECT 'mall_balance_log initialized OK' AS result;
