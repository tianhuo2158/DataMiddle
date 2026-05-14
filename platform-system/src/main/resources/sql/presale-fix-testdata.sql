-- =====================================================
-- Presale Module - Fix Test Data
-- Run this if presale-module-init.sql partial failures
-- =====================================================
USE hy_dt;

-- Step 1: Insert festival templates (if missing)
INSERT IGNORE INTO festival_activity_template
    (festival_code, festival_name, festival_type, typical_date, advance_days, description,
     default_deposit_ratio, default_advance_days, default_presale_days, suggested_quota_factor, is_enabled)
VALUES
    ('SPRING_FESTIVAL', 'Spring Festival',  'TRADITIONAL', '2-1',   30, 'Chinese New Year presale',  0.30, 30, 14, 1.50, 1),
    ('618',             '618 Shopping',     'SHOPPING',    '6-18',  21, '618 big sale presale',       0.30, 21, 10, 1.50, 1),
    ('QIXI',            'Qixi Festival',    'TRADITIONAL', '8-7',   14, 'Chinese Valentines Day',     0.50, 14,  7, 1.20, 1),
    ('1111',            'Double 11',        'SHOPPING',    '11-11', 21, 'Singles Day presale',        0.20, 21, 10, 2.00, 1),
    ('1212',            'Double 12',        'SHOPPING',    '12-12', 14, 'Double 12 presale',          0.20, 14,  7, 1.30, 1),
    ('LABOR_DAY',       'Labor Day',        'SHOPPING',    '5-1',   14, 'May Day shopping festival',  0.20, 14,  7, 1.30, 1),
    ('NEW_YEAR',        'New Year',         'SEASONAL',    '1-1',   14, 'New Year presale',           0.25, 14,  7, 1.20, 1),
    ('QINGMING',        'Qingming',         'TRADITIONAL', '4-5',   14, 'Qingming Festival presale',  0.20, 14,  7, 1.20, 1),
    ('MOTHERS_DAY',     'Mothers Day',      'TRADITIONAL', '5-14',  10, 'Mothers Day presale',        0.30, 10,  5, 1.20, 1),
    ('FATHERS_DAY',     'Fathers Day',      'TRADITIONAL', '6-15',  10, 'Fathers Day presale',        0.30, 10,  5, 1.20, 1);

-- Verify templates
SELECT CONCAT('festival_activity_template: ', COUNT(*), ' rows') AS check1 FROM festival_activity_template;
SELECT id, festival_code, festival_name FROM festival_activity_template WHERE festival_code = '618';

-- Step 2: Rebuild PS-TEST-001 using subquery (avoids @variable cross-statement issues)
DELETE FROM virtual_warehouse_quota WHERE activity_id IN (
    SELECT id FROM presale_activity WHERE activity_no = 'PS-TEST-001'
);
DELETE FROM product_presale_config WHERE activity_id IN (
    SELECT id FROM presale_activity WHERE activity_no = 'PS-TEST-001'
);
DELETE FROM presale_order WHERE presale_activity_id IN (
    SELECT id FROM presale_activity WHERE activity_no = 'PS-TEST-001'
);
DELETE FROM presale_activity WHERE activity_no = 'PS-TEST-001';

-- Insert test activity (ACTIVE, starts now)
INSERT INTO presale_activity (
    activity_no, activity_name, activity_type,
    deposit_start, deposit_end,
    balance_start, balance_end,
    ship_start, ship_end,
    deposit_ratio, total_presale_qty, current_presale_qty,
    virtual_warehouse_id,
    festival_tag, description, status, legal_entity_id
) VALUES (
    'PS-TEST-001', 'Test Presale Activity - Virtual Quota', 'PRESALE',
    DATE_SUB(NOW(), INTERVAL 10 MINUTE), DATE_ADD(NOW(), INTERVAL 72 HOUR),
    DATE_ADD(NOW(), INTERVAL 72 HOUR),   DATE_ADD(NOW(), INTERVAL 120 HOUR),
    DATE_ADD(NOW(), INTERVAL 120 HOUR),  DATE_ADD(NOW(), INTERVAL 144 HOUR),
    0.30, 500, 0,
    1,
    '618', 'Test presale - DO NOT use in production', 'ACTIVE', 1
);

-- Step 3: Insert quota using subquery (no cross-statement variable dependency)
INSERT INTO virtual_warehouse_quota (
    warehouse_id, product_id, activity_id, activity_type,
    total_quota, reserved_qty, confirmed_qty, released_qty,
    quota_start_time, quota_end_time
)
SELECT
    1,
    p.id,
    (SELECT id FROM presale_activity WHERE activity_no = 'PS-TEST-001'),
    'PRESALE',
    500, 0, 0, 0,
    DATE_SUB(NOW(), INTERVAL 10 MINUTE),
    DATE_ADD(NOW(), INTERVAL 144 HOUR)
FROM tb_product p
WHERE p.status = 1 AND p.is_deleted = 0
ORDER BY p.id
LIMIT 1;

-- Step 4: Insert product presale config using subquery
INSERT INTO product_presale_config (
    activity_id, product_id, product_name, product_code,
    presale_price, deposit_ratio, deposit_amount, balance_amount,
    estimated_ship_date, presale_qty_limit, limit_per_user, use_virtual_quota, status
)
SELECT
    (SELECT id FROM presale_activity WHERE activity_no = 'PS-TEST-001'),
    p.id,
    p.product_name,
    p.product_code,
    ROUND(IFNULL(p.sale_price, 99.00) * 0.90, 2),
    0.30,
    ROUND(IFNULL(p.sale_price, 99.00) * 0.90 * 0.30, 2),
    ROUND(IFNULL(p.sale_price, 99.00) * 0.90 * 0.70, 2),
    DATE(DATE_ADD(NOW(), INTERVAL 120 HOUR)),
    500, 3, 1, 'ACTIVE'
FROM tb_product p
WHERE p.status = 1 AND p.is_deleted = 0
ORDER BY p.id
LIMIT 1;

-- =====================================================
-- Verification
-- =====================================================
SELECT '=== VERIFICATION RESULTS ===' AS info;

SELECT
    a.id          AS activityId,
    a.activity_no AS activityNo,
    a.status,
    a.total_presale_qty,
    a.deposit_start,
    a.deposit_end
FROM presale_activity a
WHERE a.activity_no = 'PS-TEST-001';

SELECT
    q.id, q.warehouse_id, q.product_id, q.activity_id,
    q.total_quota, q.reserved_qty, q.confirmed_qty,
    (q.total_quota - q.reserved_qty - q.confirmed_qty) AS available_quota
FROM virtual_warehouse_quota q
WHERE q.activity_id = (SELECT id FROM presale_activity WHERE activity_no = 'PS-TEST-001');

SELECT
    c.id, c.activity_id, c.product_id, c.product_name,
    c.presale_price, c.deposit_amount, c.balance_amount
FROM product_presale_config c
WHERE c.activity_id = (SELECT id FROM presale_activity WHERE activity_no = 'PS-TEST-001');

SELECT
    t.id, t.festival_code, t.festival_name, t.festival_type, t.is_enabled
FROM festival_activity_template t
WHERE t.festival_code = '618';

SELECT '=== COUNT CHECK ===' AS info;
SELECT 'presale_activity (ACTIVE)'       AS tbl, COUNT(*) AS cnt FROM presale_activity WHERE status = 'ACTIVE'
UNION ALL
SELECT 'virtual_warehouse_quota',          COUNT(*) FROM virtual_warehouse_quota
UNION ALL
SELECT 'product_presale_config (ACTIVE)', COUNT(*) FROM product_presale_config WHERE status = 'ACTIVE'
UNION ALL
SELECT 'festival_activity_template',       COUNT(*) FROM festival_activity_template;
