-- =============================================================
-- ONE-CLICK FIX & INIT SQL  (Idempotent, safe to re-run)
-- Fix 1: mall_order missing seckill columns
-- Fix 2: festival_activity_template empty
-- Fix 3: virtual_warehouse / quota_alert_rule tables (new)
-- Fix 4: presale PS-TEST-001 activity + quota + config
-- Database: hy_dt
-- =============================================================
USE hy_dt;

-- =============================================================
SELECT '=== FIX 1: mall_order seckill columns ===' AS step;
-- =============================================================

SET @c1 = 0;
SELECT COUNT(*) INTO @c1 FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'mall_order' AND COLUMN_NAME = 'seckill_activity_id';
SET @sql1 = IF(@c1 = 0,
    'ALTER TABLE mall_order ADD COLUMN seckill_activity_id BIGINT NULL COMMENT "秒杀活动ID" AFTER logistics_no',
    'SELECT "seckill_activity_id already exists" AS info');
PREPARE s1 FROM @sql1; EXECUTE s1; DEALLOCATE PREPARE s1;

SET @c2 = 0;
SELECT COUNT(*) INTO @c2 FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'mall_order' AND COLUMN_NAME = 'seckill_product_id';
SET @sql2 = IF(@c2 = 0,
    'ALTER TABLE mall_order ADD COLUMN seckill_product_id BIGINT NULL COMMENT "秒杀商品ID" AFTER seckill_activity_id',
    'SELECT "seckill_product_id already exists" AS info');
PREPARE s2 FROM @sql2; EXECUTE s2; DEALLOCATE PREPARE s2;

SELECT CONCAT('mall_order seckill cols: ',
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_order'
       AND COLUMN_NAME IN ('seckill_activity_id','seckill_product_id')),
    '/2 (expect 2)') AS fix1_result;

-- =============================================================
SELECT '=== FIX 2: festival_activity_template data ===' AS step;
-- =============================================================

INSERT IGNORE INTO festival_activity_template
    (festival_code, festival_name, festival_type, typical_date, advance_days, description,
     default_deposit_ratio, default_advance_days, default_presale_days, suggested_quota_factor, is_enabled)
VALUES
    ('SPRING_FESTIVAL','Spring Festival',  'TRADITIONAL','2-1',  30,'Chinese New Year presale',  0.30,30,14,1.50,1),
    ('618',            '618 Shopping',    'SHOPPING',   '6-18', 21,'618 big sale presale',       0.30,21,10,1.50,1),
    ('QIXI',           'Qixi Festival',   'TRADITIONAL','8-7',  14,'Chinese Valentines Day',     0.50,14, 7,1.20,1),
    ('1111',           'Double 11',       'SHOPPING',   '11-11',21,'Singles Day presale',        0.20,21,10,2.00,1),
    ('1212',           'Double 12',       'SHOPPING',   '12-12',14,'Double 12 presale',          0.20,14, 7,1.30,1),
    ('LABOR_DAY',      'Labor Day',       'SHOPPING',   '5-1',  14,'May Day shopping festival',  0.20,14, 7,1.30,1),
    ('NEW_YEAR',       'New Year',        'SEASONAL',   '1-1',  14,'New Year presale',           0.25,14, 7,1.20,1),
    ('QINGMING',       'Qingming',        'TRADITIONAL','4-5',  14,'Qingming Festival presale',  0.20,14, 7,1.20,1),
    ('MOTHERS_DAY',    'Mothers Day',     'TRADITIONAL','5-14', 10,'Mothers Day presale',        0.30,10, 5,1.20,1),
    ('FATHERS_DAY',    'Fathers Day',     'TRADITIONAL','6-15', 10,'Fathers Day presale',        0.30,10, 5,1.20,1);

SELECT CONCAT('festival_activity_template rows: ', COUNT(*)) AS fix2_result FROM festival_activity_template;

-- =============================================================
SELECT '=== FIX 3: Create virtual_warehouse table ===' AS step;
-- =============================================================

CREATE TABLE IF NOT EXISTS virtual_warehouse (
    id                  BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    warehouse_code      VARCHAR(64) NOT NULL COMMENT '仓库编码（唯一）',
    warehouse_name      VARCHAR(128) NOT NULL COMMENT '仓库名称',
    warehouse_type      VARCHAR(32) NOT NULL DEFAULT 'PRESALE' COMMENT '仓库类型: PRESALE/SECKILL/GENERAL',
    physical_warehouse_id BIGINT DEFAULT 0 COMMENT '关联物理仓ID，0=不绑定',
    alert_threshold     INT DEFAULT 0 COMMENT '配额告警阈值（绝对值），0=不告警',
    max_capacity        INT DEFAULT 0 COMMENT '总容量上限，0=不限',
    status              VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE/INACTIVE/ARCHIVED',
    manager             VARCHAR(64) COMMENT '负责人',
    remark              VARCHAR(500) COMMENT '备注',
    is_deleted          TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    create_time         DATETIME COMMENT '创建时间',
    update_time         DATETIME COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_warehouse_code (warehouse_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='虚拟仓表';

-- =============================================================
SELECT '=== FIX 3b: Create quota_alert_rule table ===' AS step;
-- =============================================================

CREATE TABLE IF NOT EXISTS quota_alert_rule (
    id                  BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    warehouse_id        BIGINT COMMENT '虚拟仓ID，NULL=全局',
    activity_id         BIGINT COMMENT '活动ID，NULL=对该仓所有活动生效',
    product_id          BIGINT COMMENT '商品ID，NULL=对活动所有商品生效',
    alert_type          VARCHAR(32) NOT NULL DEFAULT 'PERCENT' COMMENT '告警类型: PERCENT/ABSOLUTE',
    alert_threshold     INT NOT NULL DEFAULT 10 COMMENT '告警阈值',
    alert_level         VARCHAR(32) NOT NULL DEFAULT 'WARN' COMMENT '告警级别: WARN/CRITICAL/EMERGENCY',
    is_enabled          TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用',
    last_triggered_at   DATETIME COMMENT '上次触发时间',
    notify_targets      VARCHAR(500) COMMENT '告警接收人（逗号分隔）',
    cooldown_seconds    INT DEFAULT 3600 COMMENT '冷却时间（秒）',
    remark              VARCHAR(500) COMMENT '备注',
    is_deleted          TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    create_time         DATETIME COMMENT '创建时间',
    update_time         DATETIME COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_warehouse_activity (warehouse_id, activity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配额预警规则表';

-- =============================================================
SELECT '=== FIX 3c: Init virtual_warehouse test data ===' AS step;
-- =============================================================

INSERT IGNORE INTO virtual_warehouse
    (warehouse_code, warehouse_name, warehouse_type, physical_warehouse_id,
     alert_threshold, max_capacity, status, manager, remark,
     create_time, update_time)
VALUES
    ('VW-PRESALE-DEFAULT', 'Default Presale Virtual Warehouse', 'PRESALE', 0,
     50, 10000, 'ACTIVE', 'admin', 'Default presale virtual warehouse for testing',
     NOW(), NOW()),
    ('VW-618-2026', '618-2026 Special Warehouse', 'PRESALE', 0,
     30, 5000, 'ACTIVE', 'admin', '618 shopping festival 2026 special quota warehouse',
     NOW(), NOW()),
    ('VW-SECKILL-01', 'Seckill Virtual Warehouse 01', 'SECKILL', 0,
     10, 2000, 'ACTIVE', 'admin', 'Seckill activity virtual warehouse',
     NOW(), NOW());

-- Insert default alert rules
INSERT IGNORE INTO quota_alert_rule
    (warehouse_id, activity_id, product_id, alert_type, alert_threshold, alert_level, is_enabled, cooldown_seconds, remark, create_time, update_time)
VALUES
    (1, NULL, NULL, 'PERCENT', 10, 'WARN',      1, 3600, 'Default WARN rule for VW-PRESALE-DEFAULT',    NOW(), NOW()),
    (1, NULL, NULL, 'PERCENT',  5, 'CRITICAL',  1, 1800, 'Default CRITICAL rule for VW-PRESALE-DEFAULT', NOW(), NOW()),
    (2, NULL, NULL, 'PERCENT', 15, 'WARN',      1, 3600, '618 warehouse WARN rule',                      NOW(), NOW()),
    (3, NULL, NULL, 'PERCENT',  5, 'EMERGENCY', 1,  600, 'Seckill warehouse EMERGENCY rule',             NOW(), NOW());

SELECT CONCAT('virtual_warehouse rows: ', COUNT(*)) AS fix3_result FROM virtual_warehouse;
SELECT CONCAT('quota_alert_rule rows: ',  COUNT(*)) AS fix3b_result FROM quota_alert_rule;

-- =============================================================
SELECT '=== FIX 4: PS-TEST-001 presale activity ===' AS step;
-- =============================================================

-- Step 4a: Clean old test data
DELETE vwq FROM virtual_warehouse_quota vwq
INNER JOIN presale_activity pa ON pa.id = vwq.activity_id
WHERE pa.activity_no = 'PS-TEST-001';

DELETE ppc FROM product_presale_config ppc
INNER JOIN presale_activity pa ON pa.id = ppc.activity_id
WHERE pa.activity_no = 'PS-TEST-001';

DELETE po FROM presale_order po
INNER JOIN presale_activity pa ON pa.id = po.presale_activity_id
WHERE pa.activity_no = 'PS-TEST-001';

DELETE FROM presale_activity WHERE activity_no = 'PS-TEST-001';

-- Step 4b: Confirm product exists
SET @test_prod_id = (
    SELECT id FROM tb_product
    WHERE status = 1 AND is_deleted = 0
    ORDER BY id LIMIT 1
);

SELECT IF(@test_prod_id IS NOT NULL,
    CONCAT('Product found: id=', @test_prod_id),
    'ERROR: No active product in tb_product!') AS product_check;

-- Step 4c: Get virtual warehouse id
SET @test_wh_id = (SELECT id FROM virtual_warehouse WHERE warehouse_code = 'VW-PRESALE-DEFAULT' LIMIT 1);
SELECT IF(@test_wh_id IS NOT NULL,
    CONCAT('VirtualWarehouse found: id=', @test_wh_id),
    'Will use id=1 as fallback') AS warehouse_check;
SET @test_wh_id = IFNULL(@test_wh_id, 1);

-- Step 4d: Insert fresh test activity
INSERT INTO presale_activity (
    activity_no, activity_name, activity_type,
    deposit_start,                          deposit_end,
    balance_start,                          balance_end,
    ship_start,                             ship_end,
    deposit_ratio, total_presale_qty, current_presale_qty,
    virtual_warehouse_id,
    festival_tag, description, status, legal_entity_id
) VALUES (
    'PS-TEST-001', 'Test Presale Activity 2026', 'PRESALE',
    DATE_SUB(NOW(), INTERVAL 10 MINUTE),    DATE_ADD(NOW(), INTERVAL 72 HOUR),
    DATE_ADD(NOW(), INTERVAL 72 HOUR),      DATE_ADD(NOW(), INTERVAL 120 HOUR),
    DATE_ADD(NOW(), INTERVAL 120 HOUR),     DATE_ADD(NOW(), INTERVAL 144 HOUR),
    0.30, 500, 0,
    @test_wh_id,
    '618', 'Test presale - DO NOT use in production', 'ACTIVE', 1
);

SET @test_act_id = LAST_INSERT_ID();

SELECT CONCAT('Inserted presale_activity id=', @test_act_id,
              ', warehouseId=', @test_wh_id,
              ', productId=', IFNULL(@test_prod_id,'NULL')) AS insert_check;

-- Step 4e: Insert quota record
INSERT INTO virtual_warehouse_quota (
    warehouse_id, product_id, activity_id, activity_type,
    total_quota, reserved_qty, confirmed_qty, released_qty,
    quota_start_time, quota_end_time
) VALUES (
    @test_wh_id, @test_prod_id, @test_act_id, 'PRESALE',
    500, 0, 0, 0,
    DATE_SUB(NOW(), INTERVAL 10 MINUTE), DATE_ADD(NOW(), INTERVAL 144 HOUR)
);

-- Step 4f: Insert product presale config
INSERT INTO product_presale_config (
    activity_id, product_id, product_name, product_code,
    presale_price, deposit_ratio, deposit_amount, balance_amount,
    estimated_ship_date, presale_qty_limit, limit_per_user, use_virtual_quota, status
)
SELECT
    @test_act_id,
    p.id, p.product_name, p.product_code,
    ROUND(IFNULL(p.sale_price, 99.00) * 0.90, 2),
    0.30,
    ROUND(IFNULL(p.sale_price, 99.00) * 0.90 * 0.30, 2),
    ROUND(IFNULL(p.sale_price, 99.00) * 0.90 * 0.70, 2),
    DATE(DATE_ADD(NOW(), INTERVAL 120 HOUR)),
    500, 3, 1, 'ACTIVE'
FROM tb_product p
WHERE p.id = @test_prod_id;

-- =============================================================
SELECT '=== FINAL VERIFICATION ===' AS step;
-- =============================================================

SELECT id AS activityId, activity_no, status, virtual_warehouse_id,
       deposit_start, deposit_end
FROM presale_activity WHERE activity_no = 'PS-TEST-001';

SELECT id, warehouse_id, product_id, activity_id,
       total_quota, reserved_qty, confirmed_qty,
       (total_quota - IFNULL(reserved_qty,0) - IFNULL(confirmed_qty,0)) AS available_quota
FROM virtual_warehouse_quota WHERE activity_id = @test_act_id;

SELECT id, activity_id, product_id, product_name, presale_price, status
FROM product_presale_config WHERE activity_id = @test_act_id;

SELECT id, warehouse_code, warehouse_name, warehouse_type, status
FROM virtual_warehouse ORDER BY id;

-- Summary
SELECT 'presale_activity ACTIVE'        AS item, COUNT(*) AS cnt FROM presale_activity WHERE status='ACTIVE' AND is_deleted=0
UNION ALL SELECT 'virtual_warehouse_quota',       COUNT(*) FROM virtual_warehouse_quota WHERE is_deleted=0
UNION ALL SELECT 'product_presale_config ACTIVE', COUNT(*) FROM product_presale_config WHERE status='ACTIVE'
UNION ALL SELECT 'festival_activity_template',    COUNT(*) FROM festival_activity_template
UNION ALL SELECT 'virtual_warehouse ACTIVE',      COUNT(*) FROM virtual_warehouse WHERE status='ACTIVE' AND is_deleted=0
UNION ALL SELECT 'quota_alert_rule enabled',      COUNT(*) FROM quota_alert_rule WHERE is_enabled=1 AND is_deleted=0
UNION ALL SELECT 'mall_order seckill cols (expect 2)',
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_order'
       AND COLUMN_NAME IN ('seckill_activity_id','seckill_product_id'));
