-- 彻底修复合同页面英文数据 - 全量无条件替换
USE hy_dt;

-- =============================================
-- 1. 先查看当前 b2b_contract 表所有记录（诊断用）
-- =============================================
SELECT id, contract_no, customer_id, customer_code, customer_name, contract_name FROM `b2b_contract` ORDER BY id;

-- =============================================
-- 2. 无条件更新所有合同记录 - 按 customer_id JOIN
-- =============================================
UPDATE `b2b_contract` bc
JOIN `customer` c ON bc.customer_id = c.id
SET
  bc.customer_name = c.customer_name,
  bc.contract_name = CONCAT(c.customer_name, ' 年度供货合同 2026'),
  bc.our_signer = '销售总监',
  bc.their_signer = c.contact_person;

-- =============================================
-- 3. 对 JOIN 失败（customer_id 关联不到）的记录
--    直接按英文关键词做字符串替换，无条件执行
-- =============================================
UPDATE `b2b_contract`
SET
  customer_name = CASE
    WHEN customer_name LIKE '%Test Customer%' THEN '哪哒尔旗舰店'
    WHEN customer_name LIKE '%Online Customer C%' THEN '线上旗舰店C'
    WHEN customer_name LIKE '%Distributor D%' THEN '华北总经销D'
    WHEN customer_name LIKE '%Test Store E%' THEN '浙江区域店E'
    WHEN customer_name LIKE '%Test Store A%' THEN '哪哒尔旗舰店A'
    WHEN customer_name LIKE '%Test Store B%' THEN '哪哒尔加盟店B'
    ELSE customer_name
  END,
  contract_name = CASE
    WHEN contract_name LIKE '%Test Customer%' THEN '哪哒尔旗舰店 年度供货合同 2026'
    WHEN contract_name LIKE '%Online Customer C%' THEN '线上旗舰店C 年度供货合同 2026'
    WHEN contract_name LIKE '%Distributor D%' THEN '华北总经销D 年度供货合同 2026'
    WHEN contract_name LIKE '%Test Store E%' THEN '浙江区域店E 年度供货合同 2026'
    WHEN contract_name LIKE '%Test Store A%' THEN '哪哒尔旗舰店A 年度供货合同 2026'
    WHEN contract_name LIKE '%Test Store B%' THEN '哪哒尔加盟店B 年度供货合同 2026'
    WHEN contract_name LIKE '%Annual Supply%' THEN CONCAT(customer_name, ' 年度供货合同 2026')
    ELSE contract_name
  END,
  our_signer = '销售总监'
WHERE customer_name LIKE '%Test%'
   OR customer_name LIKE '%Customer%'
   OR customer_name LIKE '%Distributor%'
   OR customer_name LIKE '%Online%'
   OR contract_name LIKE '%Annual%'
   OR contract_name LIKE '%Supply%'
   OR contract_name LIKE '%Test%';

-- =============================================
-- 4. 最终验证
-- =============================================
SELECT id, contract_no, customer_name, contract_name FROM `b2b_contract` ORDER BY id;
