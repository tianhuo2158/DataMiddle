-- ============================================
-- 修复数据库问题
-- 执行日期: 2026-02-13
-- ============================================

USE hy_dt;

-- ============================================
-- 问题1: stock_lock表缺少lock_type字段
-- ============================================
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM information_schema.columns 
WHERE table_schema = 'hy_dt' 
  AND table_name = 'stock_lock' 
  AND column_name = 'lock_type';

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE stock_lock ADD COLUMN lock_type VARCHAR(20) DEFAULT NULL COMMENT ''锁定类型: PICKING-拣货 ORDER-订单'' AFTER business_id',
    'SELECT ''Column lock_type already exists in stock_lock'' as Info');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ============================================
-- 问题2: 创建tb_inventory表（库存汇总表）
-- ============================================
CREATE TABLE IF NOT EXISTS `tb_inventory` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `warehouse_code` varchar(50) NOT NULL COMMENT '仓库编码',
  `product_code` varchar(100) NOT NULL COMMENT '商品编码',
  `total_quantity` decimal(15,4) DEFAULT '0.0000' COMMENT '总库存数量',
  `available_quantity` decimal(15,4) DEFAULT '0.0000' COMMENT '可用数量',
  `locked_quantity` decimal(15,4) DEFAULT '0.0000' COMMENT '锁定数量',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_warehouse_product` (`warehouse_code`,`product_code`),
  KEY `idx_warehouse` (`warehouse_code`),
  KEY `idx_product` (`product_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存汇总表';

-- ============================================
-- 问题3: 从stock表同步数据到tb_inventory
-- ============================================
INSERT INTO tb_inventory (warehouse_code, product_code, total_quantity, available_quantity, locked_quantity, create_time, update_time)
SELECT 
    w.warehouse_code,
    p.product_code,
    COALESCE(SUM(s.available_qty + s.locked_qty), 0) as total_quantity,
    COALESCE(SUM(s.available_qty), 0) as available_quantity,
    COALESCE(SUM(s.locked_qty), 0) as locked_quantity,
    NOW(),
    NOW()
FROM stock s
INNER JOIN tb_warehouse w ON s.warehouse_id = w.id
INNER JOIN tb_product p ON s.product_id = p.id
GROUP BY w.warehouse_code, p.product_code
ON DUPLICATE KEY UPDATE
    total_quantity = VALUES(total_quantity),
    available_quantity = VALUES(available_quantity),
    locked_quantity = VALUES(locked_quantity),
    update_time = NOW();

-- ============================================
-- 验证修复结果
-- ============================================
SELECT '=== Fix Verification ===' as Info;

-- 检查stock_lock表的lock_type字段
SELECT 
    CASE 
        WHEN COUNT(*) > 0 THEN CONCAT('✅ stock_lock.lock_type field exists')
        ELSE '❌ stock_lock.lock_type field missing'
    END as Result
FROM information_schema.columns 
WHERE table_schema = 'hy_dt' 
  AND table_name = 'stock_lock' 
  AND column_name = 'lock_type';

-- 检查tb_inventory表
SELECT 
    CASE 
        WHEN COUNT(*) > 0 THEN CONCAT('✅ tb_inventory table exists with ', COUNT(*), ' records')
        ELSE '❌ tb_inventory table missing or empty'
    END as Result
FROM information_schema.tables 
WHERE table_schema = 'hy_dt' 
  AND table_name = 'tb_inventory';

-- 显示tb_inventory数据统计
SELECT COUNT(*) as 'tb_inventory_record_count' FROM tb_inventory;

SELECT '=== Fix Completed ===' as Info;
