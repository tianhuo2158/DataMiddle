-- D4 配额智能推荐 - 数据库初始化脚本
-- 数据库: hy_dt
USE hy_dt;

-- ============================================================
-- 1. 创建推荐记录表
-- ============================================================
CREATE TABLE IF NOT EXISTS analytics_quota_recommend (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    festival_code   VARCHAR(50)  NOT NULL COMMENT '节日代码，如 GURBAN_2026',
    festival_name   VARCHAR(100) NOT NULL COMMENT '节日名称',
    activity_name   VARCHAR(200) NOT NULL COMMENT '关联预售活动名称',
    warehouse_id    BIGINT       DEFAULT NULL COMMENT '目标仓库ID（关联 tb_warehouse）',
    warehouse_name  VARCHAR(100) NOT NULL COMMENT '目标仓库名称（冗余）',
    current_quota   INT          NOT NULL DEFAULT 0 COMMENT '当前配额',
    recommended_quota INT        NOT NULL DEFAULT 0 COMMENT '推荐配额',
    delta           INT          NOT NULL DEFAULT 0 COMMENT '变化量（推荐-当前）',
    reason          TEXT         COMMENT '推荐理由（AI分析结论）',
    confidence      DECIMAL(4,2) DEFAULT 0.80 COMMENT '置信度 0~1',
    status          VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/APPROVED/REJECTED',
    operator_name   VARCHAR(100) DEFAULT NULL COMMENT '操作人名称',
    operator_remark VARCHAR(500) DEFAULT NULL COMMENT '操作备注',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_status (status),
    INDEX idx_festival_code (festival_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='D4 配额智能推荐记录表';

-- ============================================================
-- 2. 初始化推荐数据（与前端 Mock 数据一致）
-- ============================================================
INSERT IGNORE INTO analytics_quota_recommend
    (id, festival_code, festival_name, activity_name, warehouse_name,
     current_quota, recommended_quota, delta, reason, confidence, status, operator_name)
VALUES
(1, 'GURBAN_2026', '古尔邦节', '2026古尔邦节伊犁羊肉预售', '新疆乌鲁木齐前置仓',
 500, 850, 350,
 '历史3年古尔邦节同期销量平均增长35%，加之今年推广力度加大，预测需求提升约15%。建议将配额从500提升至850。',
 0.82, 'PENDING', NULL),

(2, 'GURBAN_2026', '古尔邦节', '2026古尔邦节高原牦牛肉预售', '西藏拉萨前置仓',
 200, 320, 120,
 '牦牛肉在藏区节日消费高，历史数据显示古尔邦节前30天需求激增60%，建议提前补充配额。',
 0.78, 'PENDING', NULL),

(3, 'NADAM_2026', '那达慕', '2026那达慕内蒙古烤全羊预售', '内蒙古呼和浩特虚拟仓',
 300, 420, 120,
 '那达慕期间羊肉需求稳定增长，虚拟仓配额需提前锁定。建议增加120件配额以覆盖预期需求。',
 0.75, 'APPROVED', '运营: 张三'),

(4, 'TORCH_2026', '彝族火把节', '2026火把节云南特产礼盒', '云南昆明前置仓',
 400, 350, -50,
 '根据近两年销售数据，火把节礼盒销量略有回落，建议适当压缩配额，避免滞销风险。',
 0.71, 'REJECTED', '运营: 李四'),

(5, 'GURBAN_2026', '古尔邦节', '2026古尔邦节整羊礼盒预售', '甘肃兰州前置仓',
 250, 380, 130,
 '甘肃市场古尔邦节近三年复合增长率达28%，考虑到今年节日时间较好（周末），建议大幅提升配额至380。',
 0.85, 'PENDING', NULL);

SELECT CONCAT('D4 quota recommend init done, total rows: ', COUNT(*)) AS msg FROM analytics_quota_recommend;
