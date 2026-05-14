-- =============================================================================
-- mall_user 字段重命名脚本
-- 目的: 将数据库字段名与实体类 MyBatis-Plus 自动映射规则对齐
-- 规则: consume2021Premium -> consume2021_premium (不是 consume_2021_premium)
-- 幂等: 字段不存在则跳过，已是目标名则跳过
-- =============================================================================
USE hy_dt;

-- consume 系列 (consume_2021_x -> consume2021_x)
SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2021_premium';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE consume_2021_premium consume2021_premium DECIMAL(12,2) NULL COMMENT ''21年精品消费''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2021_fresh';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE consume_2021_fresh consume2021_fresh DECIMAL(12,2) NULL COMMENT ''21年冷鲜消费''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2021_other';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE consume_2021_other consume2021_other DECIMAL(12,2) NULL COMMENT ''21年肉票及其他消费''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2021_total';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE consume_2021_total consume2021_total DECIMAL(12,2) NULL COMMENT ''21年消费合计''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2022_premium';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE consume_2022_premium consume2022_premium DECIMAL(12,2) NULL COMMENT ''22年精品消费''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2022_fresh';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE consume_2022_fresh consume2022_fresh DECIMAL(12,2) NULL COMMENT ''22年冷鲜消费''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2022_other';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE consume_2022_other consume2022_other DECIMAL(12,2) NULL COMMENT ''22年肉票及其他消费''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2022_total';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE consume_2022_total consume2022_total DECIMAL(12,2) NULL COMMENT ''22年消费合计''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2023_premium';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE consume_2023_premium consume2023_premium DECIMAL(12,2) NULL COMMENT ''23年精品消费''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2023_fresh';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE consume_2023_fresh consume2023_fresh DECIMAL(12,2) NULL COMMENT ''23年冷鲜消费''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2023_other';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE consume_2023_other consume2023_other DECIMAL(12,2) NULL COMMENT ''23年肉票及其他消费''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2023_total';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE consume_2023_total consume2023_total DECIMAL(12,2) NULL COMMENT ''23年消费合计''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2024_premium';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE consume_2024_premium consume2024_premium DECIMAL(12,2) NULL COMMENT ''24年精品消费''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2024_fresh';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE consume_2024_fresh consume2024_fresh DECIMAL(12,2) NULL COMMENT ''24年冷鲜消费''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2024_other';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE consume_2024_other consume2024_other DECIMAL(12,2) NULL COMMENT ''24年肉票及其他消费''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2024_total';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE consume_2024_total consume2024_total DECIMAL(12,2) NULL COMMENT ''24年消费合计''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- maintain_record 系列 (maintain_record_202x -> maintain_record202x)
SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='maintain_record_2021';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE maintain_record_2021 maintain_record2021 VARCHAR(500) NULL COMMENT ''21年维系记录''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='maintain_record_2022';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE maintain_record_2022 maintain_record2022 VARCHAR(500) NULL COMMENT ''22年维系记录''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='maintain_record_2023';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE maintain_record_2023 maintain_record2023 VARCHAR(500) NULL COMMENT ''23年维系记录''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='maintain_record_2025';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE maintain_record_2025 maintain_record2025 VARCHAR(500) NULL COMMENT ''25年维系记录''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- maintain_2023_winter -> maintain2023_winter
SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='maintain_2023_winter';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE maintain_2023_winter maintain2023_winter VARCHAR(500) NULL COMMENT ''23年冬至/春节维系内容''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- forecast_2023_spring -> forecast2023_spring
SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='forecast_2023_spring';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE forecast_2023_spring forecast2023_spring DECIMAL(12,2) NULL COMMENT ''23年春节消费预测金额''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- contact_result_2023 -> contact_result2023
SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='contact_result_2023';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE contact_result_2023 contact_result2023 VARCHAR(500) NULL COMMENT ''2023冬至/春节联系结果''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- maintain_2024_spring -> maintain2024_spring
SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='maintain_2024_spring';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE maintain_2024_spring maintain2024_spring VARCHAR(500) NULL COMMENT ''24年春节维系内容''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- forecast_2024_spring -> forecast2024_spring
SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='forecast_2024_spring';
SET @s=IF(@c>0,'ALTER TABLE mall_user CHANGE forecast_2024_spring forecast2024_spring DECIMAL(12,2) NULL COMMENT ''24年春节消费预测金额''','SELECT ''skip'''); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- 验证最终字段数
SELECT CONCAT('mall_user total columns after rename: ', COUNT(*)) as result
FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user';
