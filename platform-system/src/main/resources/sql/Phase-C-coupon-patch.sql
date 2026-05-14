-- =============================================================
-- Phase C Coupon Patch
-- Ensures NEWBIE50 coupon exists in coupon_template
-- Safe to run multiple times (idempotent)
-- Database: hy_dt
-- =============================================================
USE hy_dt;

-- Insert NEWBIE50 if not exists, or update to active status if disabled
INSERT INTO `coupon_template`
    (`coupon_code`, `coupon_name`, `coupon_type`, `discount_amount`, `min_amount`,
     `total_quantity`, `valid_days`, `start_time`, `end_time`, `status`)
VALUES
('NEWBIE50', 'New Member 50 OFF', 'FULL_REDUCTION', 50.00, 200.00,
 1000, 30, NOW(), DATE_ADD(NOW(), INTERVAL 90 DAY), 1)
ON DUPLICATE KEY UPDATE
    `status`     = 1,
    `end_time`   = DATE_ADD(NOW(), INTERVAL 90 DAY),
    `update_time`= NOW();

-- Also ensure VIP88, DISC95, GURBAN2026 exist
INSERT INTO `coupon_template`
    (`coupon_code`, `coupon_name`, `coupon_type`, `discount_amount`, `discount_rate`, `min_amount`,
     `total_quantity`, `valid_days`, `start_time`, `end_time`, `status`)
VALUES
('VIP88',      'VIP 88 OFF',             'FULL_REDUCTION', 88.00,  NULL,  500.00, 500,  14, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1),
('DISC95',     '95 Discount Coupon',     'DISCOUNT',       NULL,   0.95,  100.00, 2000, 7,  NOW(), DATE_ADD(NOW(), INTERVAL 60 DAY), 1),
('GURBAN2026', 'Gurban Festival 100 OFF','FULL_REDUCTION', 100.00, NULL,  600.00, 300,  21, NOW(), DATE_ADD(NOW(), INTERVAL 45 DAY), 1)
ON DUPLICATE KEY UPDATE
    `status`     = 1,
    `end_time`   = DATE_ADD(NOW(), INTERVAL 90 DAY),
    `update_time`= NOW();

-- Verify
SELECT coupon_code, coupon_name, status, end_time
FROM coupon_template
WHERE coupon_code IN ('NEWBIE50', 'VIP88', 'DISC95', 'GURBAN2026');
