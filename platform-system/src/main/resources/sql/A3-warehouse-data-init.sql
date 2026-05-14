-- ============================================================
-- A3: Warehouse System Data Normalization
-- Purpose: Clean duplicate records, fill in coordinates,
--          parent_warehouse_id, sJTBM for all warehouses
-- Safe to re-run (idempotent UPDATE, no INSERT duplicates)
-- ============================================================
USE hy_dt;

-- ------------------------------------------------------------
-- Step 1: Soft-delete duplicate records (id 18~39)
--   These were inserted with incorrect warehouse_category
--   and missing coordinates. Keep id 1~17 as authoritative.
-- ------------------------------------------------------------
UPDATE tb_warehouse SET is_deleted = 1
WHERE id BETWEEN 18 AND 39;

-- ------------------------------------------------------------
-- Step 2: Set sJTBM (group code) for all remaining rows
-- ------------------------------------------------------------
UPDATE tb_warehouse SET sJTBM = 'YML' WHERE is_deleted = 0;

-- ------------------------------------------------------------
-- Step 3: Patch 3 physical warehouses (id 1~3)
--   Add real coordinates for routing fallback
-- ------------------------------------------------------------
UPDATE tb_warehouse SET
    latitude        = 39.904200,
    longitude       = 116.407394,
    service_radius  = 200,
    iCKLX           = 1,
    warehouse_category = 'PHYSICAL'
WHERE id = 1;  -- 北京成品仓

UPDATE tb_warehouse SET
    latitude        = 31.230416,
    longitude       = 121.473701,
    service_radius  = 200,
    iCKLX           = 1,
    warehouse_category = 'PHYSICAL'
WHERE id = 2;  -- 上海成品仓

UPDATE tb_warehouse SET
    latitude        = 23.129110,
    longitude       = 113.264385,
    service_radius  = 200,
    iCKLX           = 1,
    warehouse_category = 'PHYSICAL'
WHERE id = 3;  -- 广州成品仓

-- ------------------------------------------------------------
-- Step 4: Patch 6 forward warehouses (id 4~9)
--   Chinese names, correct iCKLX=4(FORWARD), parent → nearest physical
-- ------------------------------------------------------------
UPDATE tb_warehouse SET
    sCKMC              = '北京前置仓',
    iCKLX              = 4,
    warehouse_category = 'FORWARD',
    service_radius     = 50,
    parent_warehouse_id = 1
WHERE id = 4;  -- FW-BJ-001

UPDATE tb_warehouse SET
    sCKMC              = '上海前置仓',
    iCKLX              = 4,
    warehouse_category = 'FORWARD',
    service_radius     = 50,
    parent_warehouse_id = 2
WHERE id = 5;  -- FW-SH-001

UPDATE tb_warehouse SET
    sCKMC              = '广州前置仓',
    iCKLX              = 4,
    warehouse_category = 'FORWARD',
    service_radius     = 50,
    parent_warehouse_id = 3
WHERE id = 6;  -- FW-GZ-001

UPDATE tb_warehouse SET
    sCKMC              = '成都前置仓',
    iCKLX              = 4,
    warehouse_category = 'FORWARD',
    service_radius     = 60,
    parent_warehouse_id = 3   -- 最近的实体仓：广州
WHERE id = 7;  -- FW-CD-001

UPDATE tb_warehouse SET
    sCKMC              = '新疆前置仓',
    iCKLX              = 4,
    warehouse_category = 'FORWARD',
    service_radius     = 150,
    parent_warehouse_id = 1   -- 北京总仓调配
WHERE id = 8;  -- FW-XJ-001

UPDATE tb_warehouse SET
    sCKMC              = '拉萨前置仓',
    iCKLX              = 4,
    warehouse_category = 'FORWARD',
    service_radius     = 100,
    parent_warehouse_id = 1   -- 北京总仓调配
WHERE id = 9;  -- FW-XZ-001

-- ------------------------------------------------------------
-- Step 5: Patch 8 virtual warehouses (id 10~17)
--   Chinese names, correct iCKLX=5(VIRTUAL), parent → 北京总仓(id=1)
-- ------------------------------------------------------------
UPDATE tb_warehouse SET
    sCKMC              = '通用预售虚拟仓',
    iCKLX              = 5,
    warehouse_category = 'VIRTUAL',
    virtual_type       = 'PRESALE',
    quota_limit        = 10000,
    parent_warehouse_id = 1
WHERE id = 10; -- VW-PRESALE-001

UPDATE tb_warehouse SET
    sCKMC              = '节日活动虚拟仓',
    iCKLX              = 5,
    warehouse_category = 'VIRTUAL',
    virtual_type       = 'FESTIVAL',
    quota_limit        = 5000,
    parent_warehouse_id = 1
WHERE id = 11; -- VW-FESTIVAL-001

UPDATE tb_warehouse SET
    sCKMC              = '大促活动虚拟仓',
    iCKLX              = 5,
    warehouse_category = 'VIRTUAL',
    virtual_type       = 'CAMPAIGN',
    quota_limit        = 20000,
    parent_warehouse_id = 1
WHERE id = 12; -- VW-CAMPAIGN-001

UPDATE tb_warehouse SET
    sCKMC              = '秒杀隔离虚拟仓',
    iCKLX              = 5,
    warehouse_category = 'VIRTUAL',
    virtual_type       = 'CAMPAIGN',
    quota_limit        = 2000,
    parent_warehouse_id = 1
WHERE id = 13; -- VW-SECKILL-001

UPDATE tb_warehouse SET
    sCKMC              = '天猫渠道虚拟仓',
    iCKLX              = 5,
    warehouse_category = 'VIRTUAL',
    virtual_type       = 'CHANNEL',
    quota_limit        = 50000,
    parent_warehouse_id = 2   -- 上海华东辐射天猫
WHERE id = 14; -- VW-TMALL-001

UPDATE tb_warehouse SET
    sCKMC              = '京东渠道虚拟仓',
    iCKLX              = 5,
    warehouse_category = 'VIRTUAL',
    virtual_type       = 'CHANNEL',
    quota_limit        = 50000,
    parent_warehouse_id = 1   -- 北京华北辐射京东
WHERE id = 15; -- VW-JD-001

UPDATE tb_warehouse SET
    sCKMC              = '拼多多渠道虚拟仓',
    iCKLX              = 5,
    warehouse_category = 'VIRTUAL',
    virtual_type       = 'CHANNEL',
    quota_limit        = 30000,
    parent_warehouse_id = 2
WHERE id = 16; -- VW-PDD-001

UPDATE tb_warehouse SET
    sCKMC              = '在途虚拟仓',
    iCKLX              = 5,
    warehouse_category = 'VIRTUAL',
    virtual_type       = 'INFLIGHT',
    quota_limit        = 9999,
    parent_warehouse_id = 1
WHERE id = 17; -- VW-INFLIGHT-001

-- ------------------------------------------------------------
-- Step 6: Verify final result
-- ------------------------------------------------------------
SELECT
    id,
    sCKBM AS code,
    sCKMC AS name,
    warehouse_category AS category,
    virtual_type,
    latitude,
    longitude,
    service_radius AS radius_km,
    parent_warehouse_id AS parent_id,
    quota_limit,
    iXTSY AS status
FROM tb_warehouse
WHERE is_deleted = 0
ORDER BY warehouse_category, id;
