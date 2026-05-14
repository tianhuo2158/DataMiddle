-- =============================================================
-- C1 会员标签体系初始化 SQL
-- 数据库: hy_dt
-- 包含: member_tag（标签定义）+ member_tag_relation（会员-标签关系）
-- 幂等执行：CREATE TABLE IF NOT EXISTS
-- =============================================================

USE hy_dt;

-- -------------------------------------------------------------
-- 1. 标签定义表
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `member_tag` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `tag_code`      VARCHAR(64)  NOT NULL COMMENT '标签编码（唯一）',
    `tag_name`      VARCHAR(64)  NOT NULL COMMENT '标签名称',
    `tag_level`     VARCHAR(8)   NOT NULL DEFAULT 'L3' COMMENT '层级：L1系统自动 L2-RFM L3-运营手动',
    `tag_category`  VARCHAR(32)  NOT NULL DEFAULT 'MANUAL' COMMENT '分类：CONSUMPTION/FREQUENCY/PREFERENCE/LIFECYCLE/RFM/FESTIVAL/MANUAL',
    `description`   VARCHAR(255) DEFAULT NULL COMMENT '标签说明',
    `tag_color`     VARCHAR(16)  DEFAULT '#409EFF' COMMENT '前端展示颜色（十六进制）',
    `is_enabled`    TINYINT      NOT NULL DEFAULT 1 COMMENT '是否启用：1-是 0-否',
    `sort_order`    INT          NOT NULL DEFAULT 0 COMMENT '排序',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`    TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-否 1-是',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tag_code` (`tag_code`),
    KEY `idx_tag_level` (`tag_level`),
    KEY `idx_tag_category` (`tag_category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员标签定义表';

-- -------------------------------------------------------------
-- 2. 会员-标签关系表
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `member_tag_relation` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `member_id`   BIGINT       NOT NULL COMMENT '会员ID（mall_user.id）',
    `tag_code`    VARCHAR(64)  NOT NULL COMMENT '标签编码',
    `tag_value`   VARCHAR(64)  DEFAULT NULL COMMENT '标签值（如 HIGH/MID/LOW、VIP等）',
    `source`      VARCHAR(16)  NOT NULL DEFAULT 'MANUAL' COMMENT '来源：AUTO-自动打标 MANUAL-运营手动',
    `operator`    VARCHAR(64)  DEFAULT NULL COMMENT '操作人（手动打标时记录）',
    `expire_time` DATETIME     DEFAULT NULL COMMENT '标签有效期（NULL=永久）',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '打标时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_member_tag` (`member_id`, `tag_code`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_tag_code` (`tag_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员标签关联表';

-- -------------------------------------------------------------
-- 3. 初始化标签定义数据（系统内置标签）
-- -------------------------------------------------------------
INSERT IGNORE INTO `member_tag`
    (`tag_code`, `tag_name`, `tag_level`, `tag_category`, `description`, `tag_color`, `is_enabled`, `sort_order`)
VALUES
-- L1 系统自动标签：消费能力
('CONSUMPTION_HIGH',  '高消费能力',   'L1', 'CONSUMPTION', '近90天消费金额>=1500元',  '#E6A23C', 1, 10),
('CONSUMPTION_MID',   '中消费能力',   'L1', 'CONSUMPTION', '近90天消费金额500~1500元', '#909399', 1, 11),
('CONSUMPTION_LOW',   '低消费能力',   'L1', 'CONSUMPTION', '近90天消费金额<500元',     '#C0C4CC', 1, 12),
-- L1 系统自动标签：生命周期
('LIFECYCLE_NEW',     '新客',         'L1', 'LIFECYCLE',   '注册<=30天',              '#67C23A', 1, 20),
('LIFECYCLE_GROWING', '成长客',       'L1', 'LIFECYCLE',   '注册30~90天且近30天有登录', '#409EFF', 1, 21),
('LIFECYCLE_MATURE',  '成熟客',       'L1', 'LIFECYCLE',   '近60天内有消费',           '#E6A23C', 1, 22),
('LIFECYCLE_SLEEP',   '沉默客',       'L1', 'LIFECYCLE',   '60~180天未消费',           '#F56C6C', 1, 23),
('LIFECYCLE_LOST',    '流失客',       'L1', 'LIFECYCLE',   '超过180天未消费',          '#909399', 1, 24),
-- L2 RFM分层标签
('RFM_VIP',     'VIP高价值',    'L2', 'RFM', 'R<=30天 且 F>=3次 且 M>=500元',  '#E6A23C', 1, 30),
('RFM_GROWTH',  '成长型',       'L2', 'RFM', 'R<=60天 且 F>=2次',             '#67C23A', 1, 31),
('RFM_NORMAL',  '普通活跃',     'L2', 'RFM', 'R<=90天',                       '#409EFF', 1, 32),
('RFM_SLEEP',   'RFM沉睡',     'L2', 'RFM', '90~180天未消费',                '#F56C6C', 1, 33),
('RFM_LOST',    'RFM流失',     'L2', 'RFM', '超过180天未消费',               '#909399', 1, 34),
-- L3 运营手动标签：节日偏好
('GURBAN_HIGH_INTENT',   '古尔邦节高意向',  'L3', 'FESTIVAL', '近3年5-7月有2次以上消费',   '#E6A23C', 1, 50),
('TIBETAN_NY_HIGH_INTENT','藏历新年高意向', 'L3', 'FESTIVAL', '近3年1-3月有2次以上消费',   '#F56C6C', 1, 51),
('TORCH_HIGH_INTENT',    '火把节高意向',    'L3', 'FESTIVAL', '近3年7-8月有2次以上消费',   '#67C23A', 1, 52),
-- L3 运营手动标签：客户性质
('BIG_CUSTOMER',    '大客户',    'L3', 'MANUAL', '手动标记的大客户',  '#E6A23C', 1, 60),
('VIP_CUSTOMER',    'VIP客户',   'L3', 'MANUAL', '手动标记的VIP客户', '#F56C6C', 1, 61),
('ENTERPRISE',      '企业客户',  'L3', 'MANUAL', '手动标记的企业客户','#409EFF', 1, 62),
('POTENTIAL_CHURN', '流失预警',  'L3', 'MANUAL', '人工判断的流失风险会员','#909399', 1, 63);

-- -------------------------------------------------------------
-- 4. 初始化测试数据（给前5个会员打上示例标签）
-- 使用 SELECT 避免 member_id 不存在的问题
-- -------------------------------------------------------------
INSERT IGNORE INTO `member_tag_relation` (`member_id`, `tag_code`, `tag_value`, `source`, `operator`)
SELECT u.id, 'CONSUMPTION_HIGH', 'HIGH', 'AUTO', 'SYSTEM'
FROM mall_user u
WHERE u.is_deleted = 0
ORDER BY u.id LIMIT 3;

INSERT IGNORE INTO `member_tag_relation` (`member_id`, `tag_code`, `tag_value`, `source`, `operator`)
SELECT u.id, 'RFM_VIP', 'VIP', 'AUTO', 'SYSTEM'
FROM mall_user u
WHERE u.is_deleted = 0
ORDER BY u.id LIMIT 2;

INSERT IGNORE INTO `member_tag_relation` (`member_id`, `tag_code`, `tag_value`, `source`, `operator`)
SELECT u.id, 'LIFECYCLE_MATURE', 'MATURE', 'AUTO', 'SYSTEM'
FROM mall_user u
WHERE u.is_deleted = 0
ORDER BY u.id LIMIT 5;

-- -------------------------------------------------------------
-- 5. 验证输出
-- -------------------------------------------------------------
SELECT '=== member_tag count ===' AS info;
SELECT COUNT(*) AS tag_count FROM member_tag WHERE is_deleted = 0;

SELECT '=== Tags by level ===' AS info;
SELECT tag_level, COUNT(*) AS cnt FROM member_tag WHERE is_deleted = 0 GROUP BY tag_level;

SELECT '=== member_tag_relation count ===' AS info;
SELECT COUNT(*) AS relation_count FROM member_tag_relation;
