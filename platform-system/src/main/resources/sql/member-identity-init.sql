-- =============================================================================
-- member_identity 统一身份识别模块 数据库初始化脚本 (A2)
-- 数据库: hy_dt
-- =============================================================================
USE hy_dt;

-- ============================================================
-- 1. mall_user 主表建立（如不存在）
-- ============================================================
CREATE TABLE IF NOT EXISTS mall_user (
    id              BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    openid          VARCHAR(64)     COMMENT '微信OpenID',
    union_id        VARCHAR(64)     COMMENT '微信UnionID',
    session_key     VARCHAR(128)    COMMENT '会话密钥',
    nickname        VARCHAR(50)     COMMENT '昵称',
    avatar_url      VARCHAR(500)    COMMENT '头像URL',
    gender          TINYINT         DEFAULT 0 COMMENT '性别: 0-未知 1-男 2-女',
    phone           VARCHAR(20)     COMMENT '手机号',
    birthday        DATE            COMMENT '生日',
    tags            VARCHAR(500)    COMMENT '会员标签（逗号分隔）',
    member_level    INT             DEFAULT 1 COMMENT '会员等级: 1-普通 2-银卡 3-金卡 4-钻卡',
    total_points    INT             DEFAULT 0 COMMENT '总积分',
    available_points INT            DEFAULT 0 COMMENT '可用积分',
    used_points     INT             DEFAULT 0 COMMENT '已用积分',
    total_orders    INT             DEFAULT 0 COMMENT '订单总数',
    total_amount    DECIMAL(12,2)   DEFAULT 0 COMMENT '消费总金额',
    -- 全域会员扩展字段
    register_channel VARCHAR(20)    COMMENT '注册渠道: WECHAT/MALL/POS/SCAN',
    life_cycle_status VARCHAR(20)   COMMENT '生命周期: NEW/GROWING/MATURE/SLEEP/LOST',
    growth_value    INT             DEFAULT 0 COMMENT '成长值（不可兑换，用于等级维持）',
    alipay_id       VARCHAR(64)     COMMENT '支付宝ID（OneID多渠道绑定）',
    status          TINYINT         DEFAULT 1 COMMENT '状态: 1-正常 0-禁用',
    last_login_time DATETIME        COMMENT '最后登录时间',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted      TINYINT         NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_openid (openid),
    KEY idx_phone (phone),
    KEY idx_union_id (union_id),
    KEY idx_member_level (member_level),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员主表';

-- ============================================================
-- 2. mall_user 表补充全域会员扩展字段（如表已存在但缺少这些列）
-- ============================================================
SET @c1 = 0;
SELECT COUNT(*) INTO @c1 FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'mall_user' AND COLUMN_NAME = 'register_channel';
SET @s1 = IF(@c1 = 0,
    'ALTER TABLE mall_user ADD COLUMN register_channel VARCHAR(20) NULL COMMENT ''注册渠道: WECHAT/MALL/POS/SCAN'' AFTER total_amount',
    'SELECT ''register_channel already exists''');
PREPARE stmt FROM @s1; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @c2 = 0;
SELECT COUNT(*) INTO @c2 FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'mall_user' AND COLUMN_NAME = 'life_cycle_status';
SET @s2 = IF(@c2 = 0,
    'ALTER TABLE mall_user ADD COLUMN life_cycle_status VARCHAR(20) NULL COMMENT ''生命周期: NEW/GROWING/MATURE/SLEEP/LOST'' AFTER register_channel',
    'SELECT ''life_cycle_status already exists''');
PREPARE stmt FROM @s2; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @c3 = 0;
SELECT COUNT(*) INTO @c3 FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'mall_user' AND COLUMN_NAME = 'growth_value';
SET @s3 = IF(@c3 = 0,
    'ALTER TABLE mall_user ADD COLUMN growth_value INT DEFAULT 0 COMMENT ''成长值'' AFTER life_cycle_status',
    'SELECT ''growth_value already exists''');
PREPARE stmt FROM @s3; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @c4 = 0;
SELECT COUNT(*) INTO @c4 FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'mall_user' AND COLUMN_NAME = 'alipay_id';
SET @s4 = IF(@c4 = 0,
    'ALTER TABLE mall_user ADD COLUMN alipay_id VARCHAR(64) NULL COMMENT ''支付宝ID'' AFTER growth_value',
    'SELECT ''alipay_id already exists''');
PREPARE stmt FROM @s4; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ============================================================
-- 3. 统一身份识别表 member_identity
-- ============================================================
CREATE TABLE IF NOT EXISTS member_identity (
    id              BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    member_id       BIGINT          NOT NULL COMMENT '关联会员ID（mall_user.id）',
    identity_type   VARCHAR(30)     NOT NULL COMMENT '标识类型: PHONE/WECHAT_OPENID/WECHAT_UNIONID/MEMBER_CARD/DEVICE/ALIPAY',
    identity_value  VARCHAR(256)    NOT NULL COMMENT '标识值（手机号/openId/unionId/会员卡号/设备指纹）',
    source_channel  VARCHAR(30)     COMMENT '来源渠道: WECHAT_MP/POS/WEB/APP/TMALL',
    is_primary      TINYINT         DEFAULT 0 COMMENT '是否主标识: 1-是 0-否',
    is_verified     TINYINT         DEFAULT 0 COMMENT '是否已验证: 1-是 0-否',
    bind_time       DATETIME        COMMENT '绑定时间',
    remark          VARCHAR(200)    COMMENT '备注',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted      TINYINT         NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    -- 同一类型的标识值全局唯一（未删除）
    UNIQUE KEY uk_type_value (identity_type, identity_value, is_deleted),
    -- 查询会员所有标识
    KEY idx_member_id (member_id),
    -- 跨渠道识别核心查询：按标识值反查会员
    KEY idx_identity_value (identity_value),
    KEY idx_identity_type (identity_type),
    KEY idx_source_channel (source_channel)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员统一身份识别表（OneID）';

-- ============================================================
-- 4. 会员身份合并日志表 member_identity_merge_log
-- ============================================================
CREATE TABLE IF NOT EXISTS member_identity_merge_log (
    id                      BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    source_member_id        BIGINT      NOT NULL COMMENT '源会员ID（被合并的）',
    target_member_id        BIGINT      NOT NULL COMMENT '目标会员ID（保留的）',
    merge_reason            VARCHAR(50) COMMENT '合并原因: PHONE_MATCH/UNIONID_MATCH/MANUAL/CARD_MATCH',
    operator                VARCHAR(50) COMMENT '操作人（NULL=系统自动合并）',
    merged_identity_count   INT         DEFAULT 0 COMMENT '合并的标识数量',
    remark                  VARCHAR(200) COMMENT '备注',
    create_time             DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_source_member (source_member_id),
    KEY idx_target_member (target_member_id),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员身份合并日志';

-- ============================================================
-- 5. 初始化测试数据
-- ============================================================

-- 测试会员
INSERT IGNORE INTO mall_user (id, openid, union_id, nickname, phone, member_level,
    total_points, available_points, register_channel, life_cycle_status, growth_value, status)
VALUES
(1001, 'test_openid_1001', 'test_unionid_1001', 'TestUser1001', '13800001001', 1, 100, 100, 'WECHAT', 'NEW', 100, 1),
(1002, 'test_openid_1002', 'test_unionid_1002', 'TestUser1002', '13800001002', 2, 500, 500, 'MALL',   'GROWING', 300, 1),
(1003, 'test_openid_1003', NULL,                'TestUser1003', '13800001003', 1, 50,  50,  'POS',    'NEW',     50,  1);

-- 为测试会员建立 member_identity 记录
INSERT IGNORE INTO member_identity (member_id, identity_type, identity_value, source_channel, is_primary, is_verified, bind_time)
VALUES
-- 用户1001: 微信 + 手机号
(1001, 'WECHAT_OPENID',  'test_openid_1001',  'WECHAT_MP', 1, 1, NOW()),
(1001, 'WECHAT_UNIONID', 'test_unionid_1001', 'WECHAT_MP', 0, 1, NOW()),
(1001, 'PHONE',          '13800001001',       'WECHAT_MP', 0, 1, NOW()),
-- 用户1002: 微信 + 手机号
(1002, 'WECHAT_OPENID',  'test_openid_1002',  'WECHAT_MP', 1, 1, NOW()),
(1002, 'WECHAT_UNIONID', 'test_unionid_1002', 'WECHAT_MP', 0, 1, NOW()),
(1002, 'PHONE',          '13800001002',       'MALL',      0, 1, NOW()),
-- 用户1003: 仅手机号（POS渠道入会）
(1003, 'PHONE',          '13800001003',       'POS',       1, 1, NOW());

-- ============================================================
-- 6. 验证结果
-- ============================================================
SELECT 'mall_user' AS tbl, COUNT(*) AS cnt FROM mall_user WHERE id IN (1001,1002,1003)
UNION ALL
SELECT 'member_identity', COUNT(*) FROM member_identity WHERE is_deleted = 0;

-- 验证 OneID 查询（通过手机号找会员ID）
SELECT mi.identity_type, mi.identity_value, mi.source_channel, mu.nickname, mu.register_channel
FROM member_identity mi
JOIN mall_user mu ON mu.id = mi.member_id
WHERE mi.is_deleted = 0
ORDER BY mi.member_id, mi.identity_type;

SELECT 'member_identity module init completed.' AS result;
