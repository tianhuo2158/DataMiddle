-- =============================================================
-- C2 会员分群体系初始化 SQL
-- 数据库: hy_dt
-- 包含: member_segment（分群定义）+ member_segment_result（分群快照）
-- 依赖: C1-member-tag-init.sql（member_tag_relation 需先存在）
-- 幂等执行：CREATE TABLE IF NOT EXISTS
-- =============================================================
USE hy_dt;

-- -------------------------------------------------------------
-- 1. 分群定义表
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `member_segment` (
    `id`               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `segment_name`     VARCHAR(100) NOT NULL COMMENT '分群名称',
    `description`      VARCHAR(500)          COMMENT '分群描述',
    `rules_json`       TEXT                  COMMENT '规则JSON（逻辑+条件数组）',
    `refresh_mode`     VARCHAR(20)  NOT NULL DEFAULT 'MANUAL' COMMENT '刷新模式：MANUAL/DAILY/REALTIME',
    `estimated_count`  INT                   COMMENT '预估人数',
    `linked_action`    VARCHAR(100)          COMMENT '关联动作（如：PRESALE_COUPON_GURBAN_2026）',
    `status`           TINYINT      NOT NULL DEFAULT 1 COMMENT '1-启用 0-禁用',
    `last_refresh_time` DATETIME             COMMENT '最后刷新时间',
    `created_by`       VARCHAR(64)           COMMENT '创建人',
    `create_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`       TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-正常 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`, `is_deleted`),
    KEY `idx_refresh_mode` (`refresh_mode`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员分群定义表';

-- -------------------------------------------------------------
-- 2. 分群会员快照表（每次刷新后写入）
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `member_segment_result` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `segment_id`  BIGINT   NOT NULL COMMENT '分群ID',
    `member_id`   BIGINT   NOT NULL COMMENT '会员ID',
    `join_time`   DATETIME          COMMENT '加入分群时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_segment_member` (`segment_id`, `member_id`),
    KEY `idx_segment_id` (`segment_id`),
    KEY `idx_member_id` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分群会员快照表';

-- -------------------------------------------------------------
-- 3. 初始化4个典型分群（幂等，按名称去重）
-- -------------------------------------------------------------

-- 分群1：高消费 VIP（AND条件：RFM=VIP + 消费能力=HIGH）
INSERT IGNORE INTO `member_segment` (
    `segment_name`, `description`, `rules_json`, `refresh_mode`,
    `estimated_count`, `linked_action`, `status`, `created_by`
) VALUES (
    'High-Value VIP Members',
    'RFM VIP level with high consumption ability',
    '{"logic":"AND","conditions":[{"field":"rfm_level","operator":"eq","value":"VIP"},{"field":"consumption_level","operator":"eq","value":"HIGH"}]}',
    'DAILY', 0, NULL, 1, 'admin'
);

-- 分群2：沉睡会员（90天未下单）
INSERT IGNORE INTO `member_segment` (
    `segment_name`, `description`, `rules_json`, `refresh_mode`,
    `estimated_count`, `linked_action`, `status`, `created_by`
) VALUES (
    'Dormant Members (90d)',
    'No order in last 90 days, suitable for reactivation campaign',
    '{"logic":"AND","conditions":[{"field":"last_order_days","operator":"gte","value":90},{"field":"lifecycle","operator":"eq","value":"DORMANT"}]}',
    'DAILY', 0, NULL, 1, 'admin'
);

-- 分群3：古尔邦节高意向（OR条件：有高意向标签 OR VIP/成长型）
INSERT IGNORE INTO `member_segment` (
    `segment_name`, `description`, `rules_json`, `refresh_mode`,
    `estimated_count`, `linked_action`, `status`, `created_by`
) VALUES (
    'Gurban High Intent Segment',
    'Members with Gurban tag or VIP/GROWTH RFM level',
    '{"logic":"OR","conditions":[{"field":"tags","operator":"contains","value":"GURBAN_HIGH_INTENT"},{"field":"rfm_level","operator":"in","value":["VIP","GROWTH"]}]}',
    'MANUAL', 0, 'PRESALE_COUPON_GURBAN_2026', 1, 'admin'
);

-- 分群4：新会员（生命周期=NEW）
INSERT IGNORE INTO `member_segment` (
    `segment_name`, `description`, `rules_json`, `refresh_mode`,
    `estimated_count`, `linked_action`, `status`, `created_by`
) VALUES (
    'New Member Onboarding',
    'Newly registered members in onboarding lifecycle',
    '{"logic":"AND","conditions":[{"field":"lifecycle","operator":"eq","value":"NEW"}]}',
    'REALTIME', 0, NULL, 1, 'admin'
);

-- -------------------------------------------------------------
-- 4. 验证
-- -------------------------------------------------------------
SELECT '=== member_segment table ===' AS info;
SELECT id, segment_name, refresh_mode, status FROM member_segment WHERE is_deleted = 0;

SELECT '=== member_segment_result count ===' AS info;
SELECT COUNT(*) AS result_count FROM member_segment_result;
