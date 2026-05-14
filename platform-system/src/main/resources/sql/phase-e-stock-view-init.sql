-- ===========================================================
-- Phase E: Forward/Virtual Warehouse Stock View Init
-- tb_warehouse_stock_view: seed data for routing engine test
-- ===========================================================
USE hy_dt;

-- Forward Warehouses (id 4-9) × Product (id 3,4,5)
-- Beijing Forward (FW-BJ-001, id=4)
INSERT INTO tb_warehouse_stock_view
  (warehouse_id, warehouse_name, warehouse_category, product_id, total_qty, available_qty, locked_qty, in_transit_qty, presale_qty, replenish_threshold, legal_entity_id, update_time)
VALUES
  (4, '北京前置仓', 'FORWARD', 3, 200, 180, 10, 10, 0, 30, 1, NOW()),
  (4, '北京前置仓', 'FORWARD', 4, 150, 130, 10, 10, 0, 20, 1, NOW()),
  (4, '北京前置仓', 'FORWARD', 5, 100, 90,  5,  5,  0, 15, 1, NOW())
ON DUPLICATE KEY UPDATE
  warehouse_name      = VALUES(warehouse_name),
  warehouse_category  = VALUES(warehouse_category),
  available_qty       = VALUES(available_qty),
  total_qty           = VALUES(total_qty),
  update_time         = NOW();

-- Shanghai Forward (FW-SH-001, id=5)
INSERT INTO tb_warehouse_stock_view
  (warehouse_id, warehouse_name, warehouse_category, product_id, total_qty, available_qty, locked_qty, in_transit_qty, presale_qty, replenish_threshold, legal_entity_id, update_time)
VALUES
  (5, '上海前置仓', 'FORWARD', 3, 180, 160, 10, 10, 0, 30, 2, NOW()),
  (5, '上海前置仓', 'FORWARD', 4, 120, 100, 10, 10, 0, 20, 2, NOW()),
  (5, '上海前置仓', 'FORWARD', 5, 80,  70,  5,  5,  0, 15, 2, NOW())
ON DUPLICATE KEY UPDATE
  available_qty = VALUES(available_qty), total_qty = VALUES(total_qty), update_time = NOW();

-- Guangzhou Forward (FW-GZ-001, id=6)
INSERT INTO tb_warehouse_stock_view
  (warehouse_id, warehouse_name, warehouse_category, product_id, total_qty, available_qty, locked_qty, in_transit_qty, presale_qty, replenish_threshold, legal_entity_id, update_time)
VALUES
  (6, '广州前置仓', 'FORWARD', 3, 160, 140, 10, 10, 0, 25, 3, NOW()),
  (6, '广州前置仓', 'FORWARD', 4, 100, 85,  10, 5,  0, 20, 3, NOW()),
  (6, '广州前置仓', 'FORWARD', 5, 60,  50,  5,  5,  0, 10, 3, NOW())
ON DUPLICATE KEY UPDATE
  available_qty = VALUES(available_qty), total_qty = VALUES(total_qty), update_time = NOW();

-- Chengdu Forward (FW-CD-001, id=7)
INSERT INTO tb_warehouse_stock_view
  (warehouse_id, warehouse_name, warehouse_category, product_id, total_qty, available_qty, locked_qty, in_transit_qty, presale_qty, replenish_threshold, legal_entity_id, update_time)
VALUES
  (7, '成都前置仓', 'FORWARD', 3, 100, 85, 10, 5, 0, 20, 1, NOW()),
  (7, '成都前置仓', 'FORWARD', 4, 80,  65,  10, 5, 0, 15, 1, NOW()),
  (7, '成都前置仓', 'FORWARD', 5, 50,  40,  5,  5, 0, 10, 1, NOW())
ON DUPLICATE KEY UPDATE
  available_qty = VALUES(available_qty), total_qty = VALUES(total_qty), update_time = NOW();

-- Xinjiang Forward (FW-XJ-001, id=8) - low stock scenario
INSERT INTO tb_warehouse_stock_view
  (warehouse_id, warehouse_name, warehouse_category, product_id, total_qty, available_qty, locked_qty, in_transit_qty, presale_qty, replenish_threshold, legal_entity_id, update_time)
VALUES
  (8, '新疆前置仓', 'FORWARD', 3, 40, 25, 10, 5, 0, 30, 1, NOW()),
  (8, '新疆前置仓', 'FORWARD', 4, 30, 15, 10, 5, 0, 20, 1, NOW()),
  (8, '新疆前置仓', 'FORWARD', 5, 20, 8,  5,  5, 0, 15, 1, NOW())
ON DUPLICATE KEY UPDATE
  available_qty = VALUES(available_qty), total_qty = VALUES(total_qty), update_time = NOW();

-- Lhasa Forward (FW-XZ-001, id=9)
INSERT INTO tb_warehouse_stock_view
  (warehouse_id, warehouse_name, warehouse_category, product_id, total_qty, available_qty, locked_qty, in_transit_qty, presale_qty, replenish_threshold, legal_entity_id, update_time)
VALUES
  (9, '拉萨前置仓', 'FORWARD', 3, 50, 40, 5, 5, 0, 15, 1, NOW()),
  (9, '拉萨前置仓', 'FORWARD', 4, 40, 30, 5, 5, 0, 10, 1, NOW()),
  (9, '拉萨前置仓', 'FORWARD', 5, 30, 20, 5, 5, 0, 8,  1, NOW())
ON DUPLICATE KEY UPDATE
  available_qty = VALUES(available_qty), total_qty = VALUES(total_qty), update_time = NOW();

-- Virtual Warehouses (id 10-17) - PRESALE/SECKILL/FESTIVAL/CAMPAIGN
INSERT INTO tb_warehouse_stock_view
  (warehouse_id, warehouse_name, warehouse_category, product_id, total_qty, available_qty, locked_qty, in_transit_qty, presale_qty, replenish_threshold, update_time)
VALUES
  (10, '通用预售虚拟仓',   'VIRTUAL', 3, 500, 450, 30, 20, 200, 50, NOW()),
  (10, '通用预售虚拟仓',   'VIRTUAL', 4, 300, 270, 20, 10, 100, 30, NOW()),
  (13, '秒杀隔离虚拟仓',   'VIRTUAL', 3, 1000, 900, 50, 50, 0, 100, NOW()),
  (13, '秒杀隔离虚拟仓',   'VIRTUAL', 4, 800,  720, 40, 40, 0, 80,  NOW()),
  (11, '节日活动虚拟仓',   'VIRTUAL', 3, 400, 350, 30, 20, 0, 40, NOW()),
  (12, '大促活动虚拟仓',   'VIRTUAL', 3, 600, 540, 40, 20, 0, 60, NOW())
ON DUPLICATE KEY UPDATE
  available_qty = VALUES(available_qty), total_qty = VALUES(total_qty), update_time = NOW();

-- Add unique index if not exists (for ON DUPLICATE KEY to work)
-- ALTER TABLE tb_warehouse_stock_view ADD UNIQUE KEY uk_wh_product (warehouse_id, product_id);
-- (Run above only if the index does not exist)

SELECT
  warehouse_category,
  COUNT(*) AS row_cnt,
  SUM(available_qty) AS total_available
FROM tb_warehouse_stock_view
GROUP BY warehouse_category
ORDER BY warehouse_category;
