USE hy_dt;

-- virtual_warehouse test data
INSERT IGNORE INTO `virtual_warehouse`
    (`warehouse_code`, `warehouse_name`, `warehouse_type`, `physical_warehouse_id`, `alert_threshold`, `max_capacity`, `status`, `manager`, `remark`)
VALUES
    ('VW-618-2026',  '618 Presale Wh',  'PRESALE',  1, 100, 5000,  'ACTIVE',   'OpsA', '618'),
    ('VW-SKL-2026',  'Seckill Wh',      'SECKILL',  1, 50,  2000,  'ACTIVE',   'OpsB', 'seckill'),
    ('VW-GEN-01',    'General Virt Wh', 'GENERAL',  2, 20,  10000, 'ACTIVE',   'OpsC', 'general'),
    ('VW-1111-2026', '1111 Presale Wh', 'PRESALE',  1, 200, 8000,  'INACTIVE', 'OpsA', 'ended'),
    ('VW-CNY-2026',  'CNY Festival Wh', 'PRESALE',  2, 150, 6000,  'ARCHIVED', 'OpsB', 'archived');

-- member_tag test data (no status column, use is_enabled)
INSERT IGNORE INTO `member_tag` (`tag_code`, `tag_name`, `tag_level`, `tag_category`, `description`, `is_enabled`, `sort_order`)
VALUES
    ('VIP_GOLD',    'VIP Gold',     'L2', 'RFM',         'High value RFM',      1, 1),
    ('BIG_SPENDER', 'Big Spender',  'L1', 'CONSUMPTION', '30d spending>1000',   1, 2),
    ('FREQ_BUYER',  'Freq Buyer',   'L1', 'FREQUENCY',   '30d purchase cnt>5',  1, 3),
    ('NEW_MEMBER',  'New Member',   'L1', 'LIFECYCLE',   'Registered<30days',   1, 4);

-- member_points test data
INSERT IGNORE INTO `member_points` (`user_id`, `level_code`, `total_points`, `available_points`, `frozen_points`, `used_points`)
SELECT id, 'NORMAL', 500, 500, 0, 0
FROM mall_user
WHERE is_deleted = 0
LIMIT 5;

-- oms_order test data (use order_status tinyint, not status varchar)
INSERT IGNORE INTO `oms_order`
    (`oms_order_no`, `platform_type`, `platform_order_no`, `buyer_nick`, `receiver_name`, `receiver_phone`, `receiver_address`, `receiver_city`, `receiver_province`, `total_amount`, `pay_amount`, `order_status`)
VALUES
    ('OMS20260430001', 'youzan', 'YZ-20260430-001', 'Buyer1', 'Recv1', '13800000001', 'Beijing Addr',   'Beijing',  'Beijing',  299.00, 299.00, 1),
    ('OMS20260430002', 'tmall',  'TM-20260430-001', 'Buyer2', 'Recv2', '13800000002', 'Shanghai Addr',  'Shanghai', 'Shanghai', 599.00, 599.00, 2),
    ('OMS20260430003', 'jd',     'JD-20260430-001', 'Buyer3', 'Recv3', '13800000001', 'Shenzhen Addr',  'Shenzhen', 'Guangdong',199.00, 199.00, 1);

-- coupon_template test data (use actual table columns)
INSERT IGNORE INTO `coupon_template`
    (`coupon_code`, `coupon_name`, `coupon_type`, `discount_amount`, `min_amount`, `total_quantity`, `start_time`, `end_time`, `status`)
VALUES
    ('NEW-USER-20', 'New 20 Off',  'FULL_REDUCTION', 20.00, 100.00, 1000, NOW(), DATE_ADD(NOW(), INTERVAL 90 DAY), 1),
    ('VIP-DISC-90', 'VIP 10% Off', 'DISCOUNT',        NULL,  200.00, 500,  NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1),
    ('PROMO-30',    '200-30 Off',  'FULL_REDUCTION', 30.00, 200.00, 2000, NOW(), DATE_ADD(NOW(), INTERVAL 60 DAY), 1);

-- warehouse test data
INSERT IGNORE INTO `warehouse` (`id`, `warehouse_code`, `warehouse_name`, `warehouse_type`, `address`, `status`)
VALUES
    (1, 'WH-MAIN', 'Main Warehouse',  'NORMAL', 'Beijing',   1),
    (2, 'WH-SOUTH','South Warehouse', 'NORMAL', 'Guangzhou', 1),
    (3, 'WH-EAST', 'East Warehouse',  'NORMAL', 'Shanghai',  1);

-- stock test data
INSERT IGNORE INTO `stock` (`warehouse_id`, `product_id`, `legal_entity_id`, `available_quantity`, `locked_quantity`, `total_quantity`, `version`)
SELECT 1, p.id, 1, 500, 10, 510, 0
FROM tb_product p WHERE p.is_deleted = 0 ORDER BY p.id ASC LIMIT 1;

INSERT IGNORE INTO `stock` (`warehouse_id`, `product_id`, `legal_entity_id`, `available_quantity`, `locked_quantity`, `total_quantity`, `version`)
SELECT 2, p.id, 1, 300, 5,  305, 0
FROM tb_product p WHERE p.is_deleted = 0 ORDER BY p.id ASC LIMIT 1;

INSERT IGNORE INTO `stock` (`warehouse_id`, `product_id`, `legal_entity_id`, `available_quantity`, `locked_quantity`, `total_quantity`, `version`)
SELECT 1, p.id, 1, 200, 0,  200, 0
FROM tb_product p WHERE p.is_deleted = 0 ORDER BY p.id DESC LIMIT 1;

-- Verify counts
SELECT 'virtual_warehouse' AS tbl, COUNT(*) AS cnt FROM virtual_warehouse
UNION ALL SELECT 'member_tag', COUNT(*) FROM member_tag
UNION ALL SELECT 'member_points', COUNT(*) FROM member_points
UNION ALL SELECT 'oms_order', COUNT(*) FROM oms_order
UNION ALL SELECT 'coupon_template', COUNT(*) FROM coupon_template
UNION ALL SELECT 'stock', COUNT(*) FROM stock;
