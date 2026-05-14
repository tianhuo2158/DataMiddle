-- 诊断 mall_user 表实际字段
USE hy_dt;

-- 1. 查看所有字段
SELECT COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE, COLUMN_DEFAULT
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'hy_dt' AND TABLE_NAME = 'mall_user'
ORDER BY ORDINAL_POSITION;

-- 2. 统计字段数量
SELECT CONCAT('mall_user total columns: ', COUNT(*)) AS result
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'hy_dt' AND TABLE_NAME = 'mall_user';

-- 3. 检查关键扩展字段是否存在
SELECT 
    MAX(CASE WHEN COLUMN_NAME='store_id' THEN 'YES' ELSE NULL END) AS has_store_id,
    MAX(CASE WHEN COLUMN_NAME='growth_value' THEN 'YES' ELSE NULL END) AS has_growth_value,
    MAX(CASE WHEN COLUMN_NAME='register_channel' THEN 'YES' ELSE NULL END) AS has_register_channel,
    MAX(CASE WHEN COLUMN_NAME='life_cycle_status' THEN 'YES' ELSE NULL END) AS has_life_cycle_status,
    MAX(CASE WHEN COLUMN_NAME='card_no' THEN 'YES' ELSE NULL END) AS has_card_no,
    MAX(CASE WHEN COLUMN_NAME='consume_2021_premium' THEN 'YES' ELSE NULL END) AS has_consume_2021,
    MAX(CASE WHEN COLUMN_NAME='ext_address1' THEN 'YES' ELSE NULL END) AS has_ext_address1
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'hy_dt' AND TABLE_NAME = 'mall_user';
