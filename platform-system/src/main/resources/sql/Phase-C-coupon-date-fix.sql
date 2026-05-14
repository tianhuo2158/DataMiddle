-- Fix coupon validity dates to ensure they are currently active
-- Update all coupons to have valid date range covering 2026
USE hy_dt;

UPDATE tb_member_coupon
SET dStartDate = '2026-01-01 00:00:00',
    dEndDate   = '2027-12-31 23:59:59',
    iXTSY      = 1
WHERE id > 0;

-- Ensure iMaxPerUser is set (not null/0)
UPDATE tb_member_coupon
SET iMaxPerUser = 99
WHERE iMaxPerUser IS NULL OR iMaxPerUser = 0;

-- Ensure iTotalQuantity is sufficient
UPDATE tb_member_coupon
SET iTotalQuantity = 9999
WHERE iTotalQuantity IS NULL OR iTotalQuantity = 0;

SELECT id, sName, dStartDate, dEndDate, iXTSY, iMaxPerUser, iTotalQuantity 
FROM tb_member_coupon 
LIMIT 5;
