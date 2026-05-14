-- =============================================================================
-- 会员档案表字段扩展脚本 v2（修正字段名与实体类完全一致）
-- 实体类: MallMember.java  ->  MyBatis-Plus驼峰转下划线规则
-- 目标表: mall_user (MallMember)
-- 说明: 幂等执行；同时清理旧错误字段名（consume_2021_premium 等）
-- =============================================================================
USE hy_dt;

-- -----------------------------------------------------------
-- 0. 清理旧错误字段（consume_20xx_ 前缀）
--    如果之前执行过旧脚本，先 DROP 错误字段
-- -----------------------------------------------------------
SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2021_premium';
SET @s=IF(@c>0,'ALTER TABLE mall_user DROP COLUMN consume_2021_premium','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2021_fresh';
SET @s=IF(@c>0,'ALTER TABLE mall_user DROP COLUMN consume_2021_fresh','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2021_other';
SET @s=IF(@c>0,'ALTER TABLE mall_user DROP COLUMN consume_2021_other','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2021_total';
SET @s=IF(@c>0,'ALTER TABLE mall_user DROP COLUMN consume_2021_total','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2022_premium';
SET @s=IF(@c>0,'ALTER TABLE mall_user DROP COLUMN consume_2022_premium','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2022_fresh';
SET @s=IF(@c>0,'ALTER TABLE mall_user DROP COLUMN consume_2022_fresh','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2022_other';
SET @s=IF(@c>0,'ALTER TABLE mall_user DROP COLUMN consume_2022_other','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2022_total';
SET @s=IF(@c>0,'ALTER TABLE mall_user DROP COLUMN consume_2022_total','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2023_premium';
SET @s=IF(@c>0,'ALTER TABLE mall_user DROP COLUMN consume_2023_premium','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2023_fresh';
SET @s=IF(@c>0,'ALTER TABLE mall_user DROP COLUMN consume_2023_fresh','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2023_other';
SET @s=IF(@c>0,'ALTER TABLE mall_user DROP COLUMN consume_2023_other','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2023_total';
SET @s=IF(@c>0,'ALTER TABLE mall_user DROP COLUMN consume_2023_total','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2024_premium';
SET @s=IF(@c>0,'ALTER TABLE mall_user DROP COLUMN consume_2024_premium','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2024_fresh';
SET @s=IF(@c>0,'ALTER TABLE mall_user DROP COLUMN consume_2024_fresh','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2024_other';
SET @s=IF(@c>0,'ALTER TABLE mall_user DROP COLUMN consume_2024_other','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume_2024_total';
SET @s=IF(@c>0,'ALTER TABLE mall_user DROP COLUMN consume_2024_total','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='maintain_record_2021';
SET @s=IF(@c>0,'ALTER TABLE mall_user DROP COLUMN maintain_record_2021','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='maintain_record_2022';
SET @s=IF(@c>0,'ALTER TABLE mall_user DROP COLUMN maintain_record_2022','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='maintain_record_2023';
SET @s=IF(@c>0,'ALTER TABLE mall_user DROP COLUMN maintain_record_2023','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='maintain_record_2025';
SET @s=IF(@c>0,'ALTER TABLE mall_user DROP COLUMN maintain_record_2025','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- -----------------------------------------------------------
-- 1. 基础档案字段
-- -----------------------------------------------------------
SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='card_no';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN card_no VARCHAR(50) NULL COMMENT ''会员卡号'' AFTER openid','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='real_name';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN real_name VARCHAR(50) NULL COMMENT ''会员姓名'' AFTER nickname','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='area';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN area VARCHAR(100) NULL COMMENT ''地区'' AFTER phone','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='company_name';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN company_name VARCHAR(200) NULL COMMENT ''单位名称'' AFTER area','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='member_type';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN member_type VARCHAR(50) NULL COMMENT ''会员性质'' AFTER company_name','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='wechat_contact';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN wechat_contact VARCHAR(100) NULL COMMENT ''微信联系人'' AFTER member_type','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='card_issuer';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN card_issuer VARCHAR(100) NULL COMMENT ''发卡机构'' AFTER wechat_contact','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- -----------------------------------------------------------
-- 2. 账户余额字段
-- -----------------------------------------------------------
SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='total_recharge';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN total_recharge DECIMAL(12,2) DEFAULT 0.00 COMMENT ''充值总额'' AFTER total_amount','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='current_balance';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN current_balance DECIMAL(12,2) DEFAULT 0.00 COMMENT ''账户当前余额'' AFTER total_recharge','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- -----------------------------------------------------------
-- 3. 年度分品类消费字段（正确字段名：consume20xx_premium 等）
-- -----------------------------------------------------------
SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume2021_premium';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN consume2021_premium DECIMAL(12,2) DEFAULT 0.00 COMMENT ''21年精品消费''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume2021_fresh';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN consume2021_fresh DECIMAL(12,2) DEFAULT 0.00 COMMENT ''21年冷鲜消费''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume2021_other';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN consume2021_other DECIMAL(12,2) DEFAULT 0.00 COMMENT ''21年肉票及其他消费''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume2021_total';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN consume2021_total DECIMAL(12,2) DEFAULT 0.00 COMMENT ''21年消费合计''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume2022_premium';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN consume2022_premium DECIMAL(12,2) DEFAULT 0.00 COMMENT ''22年精品消费''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume2022_fresh';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN consume2022_fresh DECIMAL(12,2) DEFAULT 0.00 COMMENT ''22年冷鲜消费''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume2022_other';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN consume2022_other DECIMAL(12,2) DEFAULT 0.00 COMMENT ''22年肉票及其他消费''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume2022_total';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN consume2022_total DECIMAL(12,2) DEFAULT 0.00 COMMENT ''22年消费合计''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume2023_premium';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN consume2023_premium DECIMAL(12,2) DEFAULT 0.00 COMMENT ''23年精品消费''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume2023_fresh';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN consume2023_fresh DECIMAL(12,2) DEFAULT 0.00 COMMENT ''23年冷鲜消费''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume2023_other';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN consume2023_other DECIMAL(12,2) DEFAULT 0.00 COMMENT ''23年肉票及其他消费''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume2023_total';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN consume2023_total DECIMAL(12,2) DEFAULT 0.00 COMMENT ''23年消费合计''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume2024_premium';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN consume2024_premium DECIMAL(12,2) DEFAULT 0.00 COMMENT ''24年精品消费''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume2024_fresh';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN consume2024_fresh DECIMAL(12,2) DEFAULT 0.00 COMMENT ''24年冷鲜消费''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume2024_other';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN consume2024_other DECIMAL(12,2) DEFAULT 0.00 COMMENT ''24年肉票及其他消费''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='consume2024_total';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN consume2024_total DECIMAL(12,2) DEFAULT 0.00 COMMENT ''24年消费合计''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- -----------------------------------------------------------
-- 4. 年度维系记录字段（正确字段名：maintain_record20xx）
-- -----------------------------------------------------------
SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='maintain_record2021';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN maintain_record2021 VARCHAR(500) NULL COMMENT ''21年维系记录''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='maintain_record2022';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN maintain_record2022 VARCHAR(500) NULL COMMENT ''22年维系记录''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='maintain_record2023';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN maintain_record2023 VARCHAR(500) NULL COMMENT ''23年维系记录''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='maintain_record2025';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN maintain_record2025 VARCHAR(500) NULL COMMENT ''25年维系记录''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- -----------------------------------------------------------
-- 5. 业务运营字段
-- -----------------------------------------------------------
SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='latest_consume_org';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN latest_consume_org VARCHAR(100) NULL COMMENT ''最近消费机构''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='other_info';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN other_info VARCHAR(500) NULL COMMENT ''其他信息''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='maintain2023_winter';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN maintain2023_winter VARCHAR(500) NULL COMMENT ''23年冬至/春节维系''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='forecast2023_spring';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN forecast2023_spring DECIMAL(12,2) DEFAULT NULL COMMENT ''23年春节消费预测''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='delivery_address';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN delivery_address VARCHAR(300) NULL COMMENT ''收件地址''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='contact_result2023';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN contact_result2023 VARCHAR(500) NULL COMMENT ''2023冬至/春节联系结果''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='maintain2024_spring';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN maintain2024_spring VARCHAR(500) NULL COMMENT ''24年春节维系''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='forecast2024_spring';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN forecast2024_spring DECIMAL(12,2) DEFAULT NULL COMMENT ''24年春节消费预测''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- -----------------------------------------------------------
-- 6. 联系与开票信息
-- -----------------------------------------------------------
SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='email';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN email VARCHAR(100) NULL COMMENT ''邮箱''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='invoice_info1';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN invoice_info1 VARCHAR(200) NULL COMMENT ''开票信息1''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='invoice_info2';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN invoice_info2 VARCHAR(200) NULL COMMENT ''开票信息2''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='invoice_info3';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN invoice_info3 VARCHAR(200) NULL COMMENT ''开票信息3''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='invoice_info4';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN invoice_info4 VARCHAR(200) NULL COMMENT ''开票信息4''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- -----------------------------------------------------------
-- 7. 备用地址字段（地址1~4）
-- -----------------------------------------------------------
SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='ext_address1';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN ext_address1 VARCHAR(300) NULL COMMENT ''备用地址1''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='ext_address2';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN ext_address2 VARCHAR(300) NULL COMMENT ''备用地址2''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='ext_address3';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN ext_address3 VARCHAR(300) NULL COMMENT ''备用地址3''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND COLUMN_NAME='ext_address4';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD COLUMN ext_address4 VARCHAR(300) NULL COMMENT ''备用地址4''','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- -----------------------------------------------------------
-- 8. 添加索引
-- -----------------------------------------------------------
SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND INDEX_NAME='idx_card_no';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD INDEX idx_card_no (card_no)','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c=0; SELECT COUNT(*) INTO @c FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user' AND INDEX_NAME='idx_real_name';
SET @s=IF(@c=0,'ALTER TABLE mall_user ADD INDEX idx_real_name (real_name)','SELECT 1'); PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- -----------------------------------------------------------
-- 9. 验证：查看 mall_user 当前列数和关键字段
-- -----------------------------------------------------------
SELECT COLUMN_NAME, COLUMN_TYPE
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user'
  AND COLUMN_NAME IN (
    'consume2021_premium','consume2021_fresh','consume2021_total',
    'consume2024_premium','consume2024_total',
    'maintain_record2021','maintain_record2025',
    'maintain2023_winter','forecast2023_spring',
    'contact_result2023','maintain2024_spring','forecast2024_spring',
    'card_no','real_name','ext_address1','ext_address4',
    'invoice_info1','invoice_info4','email','delivery_address'
  )
ORDER BY COLUMN_NAME;

SELECT CONCAT('mall_user total columns: ', COUNT(*)) AS result
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='mall_user';
