-- Phase E: Routing Engine Test Data
-- 1. 查看可用商品（执行后记录 product_code）
SELECT id, product_code, product_name, status
FROM tb_product
WHERE status = 1
LIMIT 5;

-- 2. 查看仓库列表（含新增的前置仓/虚拟仓）
SELECT id, warehouse_code, warehouse_name, warehouse_category, virtual_type, quota_limit
FROM tb_warehouse
WHERE status = 1
ORDER BY warehouse_category;

-- 3. 插入测试库存：将前5个商品分配到所有启用仓库（available_quantity=1000）
-- 使用动态方式：基于已有的product和warehouse数据
INSERT IGNORE INTO tb_stock (warehouse_id, product_id, product_code, product_name,
    available_quantity, locked_quantity, total_quantity, create_time, update_time)
SELECT
    w.id          AS warehouse_id,
    p.id          AS product_id,
    p.product_code,
    p.product_name,
    1000          AS available_quantity,
    0             AS locked_quantity,
    1000          AS total_quantity,
    NOW(),
    NOW()
FROM tb_warehouse w
CROSS JOIN (
    SELECT id, product_code, product_name
    FROM tb_product
    WHERE status = 1
    LIMIT 5
) p
WHERE w.status = 1
ON DUPLICATE KEY UPDATE
    available_quantity = IF(available_quantity < 100, 1000, available_quantity),
    update_time = NOW();

-- 4. 验证插入结果
SELECT
    w.warehouse_code,
    w.warehouse_name,
    w.warehouse_category,
    COUNT(s.id) AS stock_lines,
    SUM(s.available_quantity) AS total_available
FROM tb_warehouse w
LEFT JOIN tb_stock s ON s.warehouse_id = w.id
WHERE w.status = 1
GROUP BY w.id, w.warehouse_code, w.warehouse_name, w.warehouse_category
ORDER BY w.warehouse_category;

-- 5. 显示可用于测试的 productCode
SELECT product_code, product_name FROM tb_product WHERE status = 1 LIMIT 5;
