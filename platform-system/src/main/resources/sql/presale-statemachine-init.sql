-- =====================================================
-- 预售订单状态机 数据库初始化 SQL
-- 执行环境：USE hy_dt
-- =====================================================
USE hy_dt;

-- -------------------------------------------------------
-- 1. presale_order 表新增字段（幂等，已存在则跳过）
-- -------------------------------------------------------

-- 增加 ship_time（如果不存在）
SET @col := (SELECT COUNT(*) FROM information_schema.columns
             WHERE table_schema='hy_dt' AND table_name='presale_order' AND column_name='ship_time');
SET @sql := IF(@col = 0,
    'ALTER TABLE presale_order ADD COLUMN ship_time DATETIME NULL COMMENT ''发货时间'' AFTER balance_deadline',
    'SELECT ''ship_time already exists'' AS msg');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 增加 confirm_time
SET @col := (SELECT COUNT(*) FROM information_schema.columns
             WHERE table_schema='hy_dt' AND table_name='presale_order' AND column_name='confirm_time');
SET @sql := IF(@col = 0,
    'ALTER TABLE presale_order ADD COLUMN confirm_time DATETIME NULL COMMENT ''确认收货时间'' AFTER ship_time',
    'SELECT ''confirm_time already exists'' AS msg');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 增加 refund_reason
SET @col := (SELECT COUNT(*) FROM information_schema.columns
             WHERE table_schema='hy_dt' AND table_name='presale_order' AND column_name='refund_reason');
SET @sql := IF(@col = 0,
    'ALTER TABLE presale_order ADD COLUMN refund_reason VARCHAR(500) NULL COMMENT ''退款原因'' AFTER cancel_reason',
    'SELECT ''refund_reason already exists'' AS msg');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- -------------------------------------------------------
-- 2. 创建状态变更日志表
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS presale_order_state_log (
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_id         BIGINT       NOT NULL COMMENT '预售订单ID',
    presale_order_no VARCHAR(64)  NOT NULL COMMENT '预售订单号',

    from_status      VARCHAR(30)  NOT NULL DEFAULT '' COMMENT '变更前状态',
    to_status        VARCHAR(30)  NOT NULL COMMENT '变更后状态',
    action           VARCHAR(50)  NOT NULL COMMENT '触发动作/事件',

    operator_id      BIGINT       NOT NULL DEFAULT 0 COMMENT '操作人ID（0=系统自动）',
    operator_type    VARCHAR(20)  NOT NULL DEFAULT 'SYSTEM' COMMENT '操作人类型：USER/OPERATOR/SYSTEM',

    remark           VARCHAR(500) NULL COMMENT '备注/原因',
    extra_info       TEXT         NULL COMMENT '扩展信息（JSON）',

    create_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '变更时间',

    PRIMARY KEY (id),
    KEY idx_order_id (order_id),
    KEY idx_presale_order_no (presale_order_no),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预售订单状态变更日志';

-- -------------------------------------------------------
-- 3. 创建 presale_order 表（如果尚未创建）
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS presale_order (
    id                  BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    presale_order_no    VARCHAR(64)     NOT NULL COMMENT '预售订单号',
    main_order_no       VARCHAR(64)     NULL COMMENT '关联主订单号',
    presale_activity_id BIGINT          NOT NULL COMMENT '预售活动ID',
    user_id             BIGINT          NOT NULL COMMENT '用户ID',
    product_id          BIGINT          NOT NULL COMMENT '商品ID',
    product_name        VARCHAR(200)    NOT NULL COMMENT '商品名称',
    quantity            INT             NOT NULL DEFAULT 1 COMMENT '购买数量',

    unit_price          DECIMAL(12,2)   NOT NULL COMMENT '单价',
    deposit_amount      DECIMAL(12,2)   NULL COMMENT '定金金额',
    balance_amount      DECIMAL(12,2)   NULL COMMENT '尾款金额',
    total_amount        DECIMAL(12,2)   NULL COMMENT '总金额',
    deposit_bonus       DECIMAL(12,2)   NULL COMMENT '定金膨胀优惠',

    quota_lock_id       BIGINT          NULL COMMENT '虚拟仓配额锁定ID',
    physical_lock_id    BIGINT          NULL COMMENT '实物库存锁定ID',

    receiver_name       VARCHAR(50)     NULL COMMENT '收货人姓名',
    receiver_phone      VARCHAR(20)     NULL COMMENT '收货人手机',
    receiver_address    VARCHAR(300)    NULL COMMENT '详细地址',
    receiver_province   VARCHAR(50)     NULL COMMENT '省',
    receiver_city       VARCHAR(50)     NULL COMMENT '市',

    status              VARCHAR(30)     NOT NULL DEFAULT 'DEPOSIT_PAID' COMMENT '订单状态',

    deposit_pay_time    DATETIME        NULL COMMENT '定金支付时间',
    balance_pay_time    DATETIME        NULL COMMENT '尾款支付时间',
    balance_deadline    DATETIME        NULL COMMENT '尾款截止时间',
    ship_time           DATETIME        NULL COMMENT '发货时间',
    confirm_time        DATETIME        NULL COMMENT '确认收货时间',
    cancel_time         DATETIME        NULL COMMENT '取消时间',
    cancel_reason       VARCHAR(500)    NULL COMMENT '取消原因',
    refund_reason       VARCHAR(500)    NULL COMMENT '退款原因',
    remark              VARCHAR(500)    NULL COMMENT '备注',

    is_deleted          TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    version             INT             NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
    create_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (presale_order_no),
    KEY idx_activity_id (presale_activity_id),
    KEY idx_user_id (user_id),
    KEY idx_status (status),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预售订单';

-- -------------------------------------------------------
-- 4. 测试数据初始化
-- -------------------------------------------------------

-- 插入一个可用的预售活动（确保 id=1 的活动存在）
INSERT IGNORE INTO presale_activity
    (id, activity_no, activity_name, activity_type, status,
     deposit_start, deposit_end, balance_start, balance_end, ship_start, ship_end,
     deposit_amount, deposit_ratio, total_presale_qty, current_presale_qty,
     description, legal_entity_id, is_deleted, version)
VALUES
    (1, 'ACT20260101001', '春节预售活动2026', 'FESTIVAL', 'DEPOSIT_ACTIVE',
     '2026-01-01 00:00:00', '2026-06-30 23:59:59',
     '2026-02-01 00:00:00', '2026-12-31 23:59:59',
     '2026-04-01 00:00:00', '2026-04-30 23:59:59',
     100.00, 0.1, 1000, 0,
     'Spring Festival 2026 presale activity', 1, 0, 0);

-- 插入虚拟仓（确保 id=1 的虚拟仓存在）
INSERT IGNORE INTO virtual_warehouse
    (id, warehouse_code, warehouse_name, warehouse_type, status,
     total_quota, reserved_quota, confirmed_quota, available_quota,
     legal_entity_id, description, is_deleted, version)
VALUES
    (1, 'VW001', 'Spring Festival Virtual Warehouse', 'PRESALE', 'ACTIVE',
     1000, 0, 0, 1000, 1, 'Spring Festival 2026 virtual warehouse', 0, 0);

-- 更新活动关联虚拟仓
UPDATE presale_activity SET virtual_warehouse_id = 1 WHERE id = 1 AND virtual_warehouse_id IS NULL;

-- 插入虚拟仓配额
INSERT IGNORE INTO virtual_warehouse_quota
    (activity_id, warehouse_id, product_id, product_name,
     total_quota, reserved_quota, confirmed_quota, available_quota,
     is_deleted, version)
SELECT 1, 1, p.id, p.product_name,
       100, 0, 0, 100,
       0, 0
FROM tb_product p
WHERE p.is_deleted = 0
LIMIT 1;

-- 更新 presale_activity 的 virtual_warehouse_id（确保配额查询能匹配）
UPDATE presale_activity SET virtual_warehouse_id = 1 WHERE id = 1;

-- -------------------------------------------------------
-- 5. 插入测试预售订单（覆盖主要状态）
-- -------------------------------------------------------

-- 先获取一个有效的商品ID
SET @pid := (SELECT id FROM tb_product WHERE is_deleted = 0 LIMIT 1);
SET @pname := (SELECT product_name FROM tb_product WHERE is_deleted = 0 LIMIT 1);

-- 清空旧测试数据（避免重复执行冲突）
DELETE FROM presale_order_state_log WHERE presale_order_no LIKE 'PO_TEST_%';
DELETE FROM presale_order WHERE presale_order_no LIKE 'PO_TEST_%';

-- 订单1：定金已付（DEPOSIT_PAID）
INSERT INTO presale_order
    (presale_order_no, presale_activity_id, user_id, product_id, product_name, quantity,
     unit_price, deposit_amount, balance_amount, total_amount,
     receiver_name, receiver_phone, receiver_address,
     status, deposit_pay_time, balance_deadline, is_deleted, version)
VALUES
    ('PO_TEST_001', 1, 1001, @pid, @pname, 2,
     500.00, 100.00, 900.00, 1000.00,
     'Zhang San', '13800138001', 'Beijing Chaoyang District',
     'DEPOSIT_PAID', NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), 0, 0);

-- 订单2：尾款已付（BALANCE_PAID）
INSERT INTO presale_order
    (presale_order_no, presale_activity_id, user_id, product_id, product_name, quantity,
     unit_price, deposit_amount, balance_amount, total_amount,
     receiver_name, receiver_phone, receiver_address,
     status, deposit_pay_time, balance_pay_time, balance_deadline, is_deleted, version)
VALUES
    ('PO_TEST_002', 1, 1002, @pid, @pname, 1,
     500.00, 100.00, 400.00, 500.00,
     'Li Si', '13800138002', 'Shanghai Pudong District',
     'BALANCE_PAID', DATE_SUB(NOW(), INTERVAL 2 DAY), NOW(), DATE_ADD(NOW(), INTERVAL 5 DAY), 0, 0);

-- 订单3：已发货（SHIPPED）
INSERT INTO presale_order
    (presale_order_no, presale_activity_id, user_id, product_id, product_name, quantity,
     unit_price, deposit_amount, balance_amount, total_amount,
     receiver_name, receiver_phone, receiver_address,
     status, deposit_pay_time, balance_pay_time, ship_time, balance_deadline, is_deleted, version)
VALUES
    ('PO_TEST_003', 1, 1003, @pid, @pname, 3,
     500.00, 100.00, 1400.00, 1500.00,
     'Wang Wu', '13800138003', 'Guangzhou Tianhe District',
     'SHIPPED', DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY),
     DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 2 DAY), 0, 0);

-- 订单4：退款审核中（REFUND_PENDING）
INSERT INTO presale_order
    (presale_order_no, presale_activity_id, user_id, product_id, product_name, quantity,
     unit_price, deposit_amount, balance_amount, total_amount,
     receiver_name, receiver_phone, receiver_address,
     status, deposit_pay_time, balance_pay_time, balance_deadline, refund_reason, is_deleted, version)
VALUES
    ('PO_TEST_004', 1, 1004, @pid, @pname, 1,
     500.00, 100.00, 400.00, 500.00,
     'Zhao Liu', '13800138004', 'Shenzhen Nanshan District',
     'REFUND_PENDING', DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY),
     DATE_ADD(NOW(), INTERVAL 3 DAY), 'Quality issue, request refund', 0, 0);

-- 订单5：已完成（COMPLETED）
INSERT INTO presale_order
    (presale_order_no, presale_activity_id, user_id, product_id, product_name, quantity,
     unit_price, deposit_amount, balance_amount, total_amount,
     receiver_name, receiver_phone, receiver_address,
     status, deposit_pay_time, balance_pay_time, ship_time, confirm_time, balance_deadline, is_deleted, version)
VALUES
    ('PO_TEST_005', 1, 1005, @pid, @pname, 2,
     500.00, 100.00, 900.00, 1000.00,
     'Sun Qi', '13800138005', 'Chengdu Wuhou District',
     'COMPLETED', DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 8 DAY),
     DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY),
     DATE_ADD(NOW(), INTERVAL 1 DAY), 0, 0);

-- -------------------------------------------------------
-- 6. 查询测试订单ID（执行后查看这里的输出）
-- -------------------------------------------------------
SELECT id, presale_order_no, status, user_id
FROM presale_order
WHERE presale_order_no LIKE 'PO_TEST_%'
ORDER BY id;

SELECT '=== DB Init Complete ===' AS msg;
