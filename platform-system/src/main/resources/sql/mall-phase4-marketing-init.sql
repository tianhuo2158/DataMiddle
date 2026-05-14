-- ==========================================================================
-- Mall Phase 4 - 营销活动管理 - 数据库初始化脚本
-- 数据库: hy_dt
-- 执行时机: Phase 4 上线前在 IDEA DataSource 执行一次（幂等）
-- ==========================================================================

USE hy_dt;

-- ------------------------------------------------------------------
-- 1. 营销活动主表（mall_marketing_activity）
--    实体类已存在，此处补充报名相关新字段
-- ------------------------------------------------------------------
SET @col_rs = 0;
SELECT COUNT(*) INTO @col_rs
  FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = 'hy_dt'
   AND TABLE_NAME   = 'mall_marketing_activity'
   AND COLUMN_NAME  = 'require_signup';
SET @sql_rs = IF(@col_rs = 0,
  'ALTER TABLE mall_marketing_activity
     ADD COLUMN require_signup  TINYINT(1)     DEFAULT 0       COMMENT ''是否需要报名 0否1是'' AFTER remark,
     ADD COLUMN signup_points   INT            DEFAULT 0       COMMENT ''报名所需积分'' AFTER require_signup,
     ADD COLUMN signup_fee      DECIMAL(10,2)  DEFAULT 0.00    COMMENT ''报名费（元）'' AFTER signup_points,
     ADD COLUMN location        VARCHAR(200)   DEFAULT NULL    COMMENT ''活动地点'' AFTER signup_fee,
     ADD COLUMN badge           VARCHAR(50)    DEFAULT NULL    COMMENT ''前端徽章文案'' AFTER location',
  'SELECT ''mall_marketing_activity already has require_signup column''');
PREPARE stmt FROM @sql_rs; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ------------------------------------------------------------------
-- 2. 活动报名记录表（mall_activity_signup）
-- ------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS mall_activity_signup (
  id             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  activity_id    BIGINT        NOT NULL                COMMENT '活动ID',
  activity_name  VARCHAR(200)  DEFAULT NULL            COMMENT '活动名称（冗余）',
  user_id        BIGINT        NOT NULL                COMMENT '用户ID',
  signup_status  VARCHAR(20)   DEFAULT 'REGISTERED'   COMMENT '状态: REGISTERED/PAID/CHECKED_IN/ABSENT/REFUNDED/CANCELLED',
  pay_type       VARCHAR(20)   DEFAULT 'FREE'          COMMENT '支付方式: POINTS/FEE/FREE',
  signup_points  INT           DEFAULT 0              COMMENT '消耗积分',
  signup_fee     DECIMAL(10,2) DEFAULT 0.00           COMMENT '报名费',
  actual_refund  DECIMAL(10,2) DEFAULT 0.00           COMMENT '实际退款',
  checkin_code   VARCHAR(20)   DEFAULT NULL            COMMENT '签到码',
  checkin_time   DATETIME      DEFAULT NULL            COMMENT '签到时间',
  order_no       VARCHAR(64)   DEFAULT NULL            COMMENT '关联订单号',
  note           VARCHAR(500)  DEFAULT NULL            COMMENT '备注',
  create_time    DATETIME      DEFAULT NULL            COMMENT '创建时间',
  update_time    DATETIME      DEFAULT NULL            COMMENT '更新时间',
  is_deleted     TINYINT(1)    DEFAULT 0              COMMENT '逻辑删除',
  PRIMARY KEY (id),
  KEY idx_user_id     (user_id),
  KEY idx_activity_id (activity_id),
  KEY idx_status      (signup_status),
  UNIQUE KEY uk_user_activity (user_id, activity_id, is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动报名记录';

-- ------------------------------------------------------------------
-- 3. 营销活动主表初始化数据（如不存在则插入）
-- ------------------------------------------------------------------
INSERT IGNORE INTO mall_marketing_activity
  (id, activity_no, activity_name, activity_type, description, status,
   is_global, priority, limit_per_user, budget, used_budget, participant_count,
   require_signup, signup_points, signup_fee, location, badge,
   start_time, end_time, remark, create_time, update_time, is_deleted)
VALUES
  -- 满减活动
  (101, 'ACT20260501001', '春季满减活动', 'DISCOUNT',
   '满199减30，满399减80，叠加享优惠',
   'ACTIVE', 1, 10, 0, 50000.00, 0.00, 0,
   0, 0, 0.00, NULL, '进行中',
   '2026-04-01 00:00:00', '2026-05-31 23:59:59',
   NULL, NOW(), NOW(), 0),

  -- 限时折扣
  (102, 'ACT20260502002', '会员专享折扣', 'FOLD',
   '精选商品7折起，会员专属优惠',
   'ACTIVE', 0, 8, 0, 20000.00, 0.00, 0,
   0, 0, 0.00, NULL, '限时',
   '2026-04-15 00:00:00', '2026-05-30 23:59:59',
   NULL, NOW(), NOW(), 0),

  -- 新品限时特惠
  (103, 'ACT20260503003', '新品限时特惠', 'FLASH',
   '新品上市，限时5折特惠，数量有限',
   'ACTIVE', 0, 9, 2, 5000.00, 0.00, 0,
   0, 0, 0.00, NULL, '新品',
   '2026-04-28 00:00:00', '2026-05-05 23:59:59',
   NULL, NOW(), NOW(), 0),

  -- 活动报名 - 亲子厨艺课
  (104, 'ACT20260504004', '五一亲子厨艺课', 'SIGNUP',
   '名厨带队，亲子互动体验，报名费100积分',
   'ACTIVE', 0, 7, 50, 0.00, 0.00, 0,
   1, 100, 0.00, '小巴依旗舰店3楼', '报名中',
   '2026-05-01 14:00:00', '2026-05-05 18:00:00',
   '小巴依旗舰店3楼', NOW(), NOW(), 0),

  -- 活动报名 - 食材溯源
  (105, 'ACT20260505005', '食材溯源参观活动', 'SIGNUP',
   '实地参观供应基地，了解食材从农场到餐桌全过程',
   'ACTIVE', 0, 6, 30, 0.00, 0.00, 0,
   1, 200, 50.00, '供应基地（班车出发）', '报名中',
   '2026-05-10 09:00:00', '2026-05-20 17:00:00',
   '供应基地（班车出发）', NOW(), NOW(), 0),

  -- 购物送好礼（GIFT）
  (106, 'ACT20260506006', '购物送好礼', 'GIFT',
   '消费满299赠精美礼品一份，数量有限',
   'ACTIVE', 1, 5, 1, 10000.00, 0.00, 0,
   0, 0, 0.00, NULL, '即将结束',
   '2026-05-01 00:00:00', '2026-05-31 23:59:59',
   NULL, NOW(), NOW(), 0)

ON DUPLICATE KEY UPDATE
  activity_name = VALUES(activity_name),
  status        = VALUES(status),
  badge         = VALUES(badge),
  update_time   = NOW();

-- ------------------------------------------------------------------
-- 4. 活动规则初始化（满减规则）
-- ------------------------------------------------------------------
INSERT IGNORE INTO mall_activity_rule
  (id, activity_id, rule_type, condition_value, condition_type,
   discount_value, stackable, description, sort_order, create_time)
VALUES
  -- 满减阶梯规则（活动101）
  (1001, 101, 'FULL_REDUCE', 199.00, 'AMOUNT', 30.00, 1, '满199减30', 1, NOW()),
  (1002, 101, 'FULL_REDUCE', 399.00, 'AMOUNT', 80.00, 1, '满399减80', 2, NOW()),
  (1003, 101, 'FULL_REDUCE', 599.00, 'AMOUNT', 150.00, 1, '满599减150', 3, NOW()),
  -- 折扣规则（活动102）
  (1004, 102, 'FULL_DISCOUNT', 1.00, 'AMOUNT', 0.70, 0, '全场7折', 1, NOW())

ON DUPLICATE KEY UPDATE description = VALUES(description);

-- ------------------------------------------------------------------
-- 5. 确认数据
-- ------------------------------------------------------------------
SELECT id, activity_name, activity_type, status, require_signup, signup_points, signup_fee, badge
  FROM mall_marketing_activity
 WHERE is_deleted = 0
 ORDER BY id;

SELECT COUNT(*) AS signup_table_rows FROM mall_activity_signup;
