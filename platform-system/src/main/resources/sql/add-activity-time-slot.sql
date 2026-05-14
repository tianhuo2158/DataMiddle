-- ============================================================
-- 营销活动主表新增"活动有效时段"字段
-- 功能：支持活动精确到时段生效，如 18:00-19:00
-- 幂等执行：使用 information_schema 检查字段是否存在
-- Database: hy_dt
-- ============================================================

USE hy_dt;

SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists
FROM information_schema.columns
WHERE table_schema = 'hy_dt'
  AND table_name   = 'mall_marketing_activity'
  AND column_name  = 'active_time_slot';

SET @sql = IF(@col_exists = 0,
  'ALTER TABLE mall_marketing_activity ADD COLUMN active_time_slot VARCHAR(50) NULL COMMENT ''活动有效时段（HH:mm-HH:mm，为空表示全天有效）'' AFTER badge',
  'SELECT ''Column active_time_slot already exists, skipped.'''
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 验证
SELECT column_name, column_type, column_comment
FROM information_schema.columns
WHERE table_schema = 'hy_dt'
  AND table_name   = 'mall_marketing_activity'
  AND column_name  = 'active_time_slot';
