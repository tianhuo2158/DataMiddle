-- ============================================================
-- Phase D：数据中心对接  MySQL端初始化脚本
-- 功能：ETL同步配置表、ETL日志表、BI看板配置表、
--        节日预测配置表、ADS层汇总缓存表、Doris连接配置
-- 数据库：hy_dt
-- 执行顺序：在 Phase-C-all-init.sql 之后执行
-- 幂等性：全部使用 IF NOT EXISTS / INSERT IGNORE / ON DUPLICATE KEY UPDATE
-- ============================================================

USE hy_dt;

-- ============================================================
-- D1-1. Doris数据源连接配置表（MySQL端记录Doris连接状态）
-- ============================================================
CREATE TABLE IF NOT EXISTS analytics_doris_config (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    config_key      VARCHAR(64) NOT NULL UNIQUE       COMMENT '配置键',
    config_value    VARCHAR(512)                      COMMENT '配置值',
    description     VARCHAR(256)                      COMMENT '说明',
    is_active       TINYINT(1) DEFAULT 1              COMMENT '是否启用 1:是 0:否',
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Doris数据源连接配置';

INSERT INTO analytics_doris_config (config_key, config_value, description, is_active) VALUES
('doris.fe.host',          '127.0.0.1',          'Doris FE节点地址',             0),
('doris.fe.query_port',    '9030',               'Doris FE MySQL协议端口',        0),
('doris.database',         'ods_supply_chain',   'Doris ODS层数据库名',           0),
('doris.username',         'root',               'Doris用户名',                   0),
('doris.enabled',          'false',              '是否启用Doris（false=使用Mock）', 1),
('etl.batch_size',         '1000',               'ETL批量同步条数',               1),
('etl.incremental_days',   '1',                  '增量同步回溯天数',              1),
('forecast.festival.gurban_factor',  '1.15',     '古尔邦节需求放大系数',          1),
('forecast.festival.tibetan_ny_factor', '1.08',  '藏历新年需求放大系数',          1),
('forecast.festival.torch_factor',   '1.05',     '火把节需求放大系数',            1)
ON DUPLICATE KEY UPDATE
    config_value = VALUES(config_value),
    description  = VALUES(description),
    is_active    = VALUES(is_active);

-- ============================================================
-- D1-2. ETL同步任务配置表
-- ============================================================
CREATE TABLE IF NOT EXISTS analytics_etl_task (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    task_code       VARCHAR(64) NOT NULL UNIQUE       COMMENT '任务编码',
    task_name       VARCHAR(128) NOT NULL              COMMENT '任务名称',
    source_table    VARCHAR(128)                       COMMENT '源表（MySQL）',
    target_table    VARCHAR(128)                       COMMENT '目标表（Doris）',
    sync_type       VARCHAR(20) DEFAULT 'INCREMENTAL' COMMENT '同步类型: FULL/INCREMENTAL',
    cron_expr       VARCHAR(64)                        COMMENT 'Cron表达式',
    is_active       TINYINT(1) DEFAULT 1              COMMENT '是否启用',
    last_sync_time  DATETIME                           COMMENT '上次同步时间',
    last_max_id     BIGINT DEFAULT 0                   COMMENT '上次同步最大ID（增量用）',
    last_sync_rows  INT DEFAULT 0                      COMMENT '上次同步行数',
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='ETL同步任务配置';

INSERT INTO analytics_etl_task (task_code, task_name, source_table, target_table, sync_type, cron_expr, is_active) VALUES
('FULL_PRODUCT',    '商品主数据全量同步',     'tb_product',          'ods_tb_product',          'FULL',        '0 0 1 * * ?', 1),
('FULL_WAREHOUSE',  '仓库主数据全量同步',     'tb_warehouse',        'ods_tb_warehouse',        'FULL',        '0 5 1 * * ?', 1),
('FULL_SUPPLIER',   '供应商主数据全量同步',   'tb_supplier',         'ods_tb_supplier',         'FULL',        '0 10 1 * * ?',1),
('FULL_CUSTOMER',   '客户主数据全量同步',     'tb_customer',         'ods_tb_customer',         'FULL',        '0 15 1 * * ?',1),
('INCR_SALES_ORDER','销售订单增量同步',       'tb_sales_order',      'ods_tb_order',            'INCREMENTAL', '0 */10 * * * ?',1),
('INCR_SALES_ITEM', '销售订单明细增量同步',   'tb_sales_order_item', 'ods_tb_order_item',       'INCREMENTAL', '0 */10 * * * ?',1),
('INCR_PURCHASE',   '采购订单增量同步',       'purchase_order',      'ods_tb_purchase_order',   'INCREMENTAL', '0 */10 * * * ?',1),
('INCR_STOCK',      '库存快照增量同步',       'tb_stock',            'ods_tb_stock',            'INCREMENTAL', '0 */10 * * * ?',1),
('INCR_PRESALE',    '预售订单增量同步',       'presale_order',       'ods_presale_order',       'INCREMENTAL', '0 */5 * * * ?', 1),
('INCR_QUOTA_FLOW', '配额变动实时同步',       'virtual_quota_log',   'ods_virtual_quota_flow',  'INCREMENTAL', '0 */1 * * * ?', 1)
ON DUPLICATE KEY UPDATE
    task_name    = VALUES(task_name),
    sync_type    = VALUES(sync_type),
    cron_expr    = VALUES(cron_expr);

-- ============================================================
-- D1-3. ETL同步日志表（记录每次同步执行情况）
-- ============================================================
CREATE TABLE IF NOT EXISTS analytics_etl_log (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    task_code       VARCHAR(64) NOT NULL               COMMENT '任务编码',
    task_name       VARCHAR(128)                       COMMENT '任务名称',
    sync_type       VARCHAR(20)                        COMMENT '同步类型',
    start_time      DATETIME                           COMMENT '开始时间',
    end_time        DATETIME                           COMMENT '结束时间',
    cost_ms         BIGINT DEFAULT 0                   COMMENT '耗时(ms)',
    sync_rows       INT DEFAULT 0                      COMMENT '同步行数',
    status          VARCHAR(20) DEFAULT 'RUNNING'      COMMENT '状态: RUNNING/SUCCESS/FAILED',
    error_msg       TEXT                               COMMENT '错误信息',
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='ETL同步执行日志';

CREATE INDEX IF NOT EXISTS idx_etl_log_task_time ON analytics_etl_log(task_code, start_time);
CREATE INDEX IF NOT EXISTS idx_etl_log_status ON analytics_etl_log(status, start_time);

-- 写入初始化日志（表明Phase-D配置已执行）
INSERT INTO analytics_etl_log (task_code, task_name, sync_type, start_time, end_time, cost_ms, sync_rows, status)
VALUES ('SYSTEM_INIT', 'Phase-D初始化', 'INIT', NOW(), NOW(), 0, 0, 'SUCCESS');

-- ============================================================
-- D2. 节日需求预测配置表
-- ============================================================
CREATE TABLE IF NOT EXISTS analytics_festival_config (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    festival_code   VARCHAR(32) NOT NULL UNIQUE       COMMENT '节日编码',
    festival_name   VARCHAR(64) NOT NULL              COMMENT '节日名称',
    demand_factor   DECIMAL(5,3) DEFAULT 1.000        COMMENT '需求放大系数',
    pre_days        INT DEFAULT 60                    COMMENT '节前备货窗口(天)',
    post_days       INT DEFAULT 15                    COMMENT '节后清仓窗口(天)',
    lunar_based     TINYINT(1) DEFAULT 0             COMMENT '是否农历/民族历法',
    description     VARCHAR(256)                      COMMENT '说明',
    is_active       TINYINT(1) DEFAULT 1,
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='节日需求预测配置';

INSERT INTO analytics_festival_config (festival_code, festival_name, demand_factor, pre_days, post_days, lunar_based, description) VALUES
('GURBAN',      '古尔邦节',     1.150, 60, 15, 1, '新疆最重要节日，肉类礼盒需求增长15%，提前60天启动备货'),
('TIBETAN_NY',  '藏历新年',     1.080, 45, 10, 1, '藏区重要节日，需求增长8%，区域性较强'),
('TORCH',       '火把节',       1.050, 30, 7,  1, '彝族节日，需求增长5%，覆盖云南四川地区'),
('SPRING',      '春节',         2.200, 90, 20, 0, '全年最大旺季，需求增长120%，1-2月高峰，提前90天备货'),
('MID_AUTUMN',  '中秋节',       1.800, 45, 10, 0, '礼盒旺季，需求增长80%，9月高峰'),
('NATIONAL_DAY','国庆黄金周',   1.200, 15, 5,  0, '出行礼盒，需求增长20%'),
('NEW_YEAR',    '元旦',         1.150, 20, 5,  0, '年货礼盒启动，12月底旺季')
ON DUPLICATE KEY UPDATE
    demand_factor = VALUES(demand_factor),
    description   = VALUES(description);

-- ============================================================
-- D2-2. 节日需求预测结果缓存表（ADS层，Java端生成写入）
-- ============================================================
CREATE TABLE IF NOT EXISTS analytics_festival_forecast (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    festival_code    VARCHAR(32) NOT NULL               COMMENT '节日编码',
    festival_year    INT NOT NULL                       COMMENT '预测年份',
    product_type     VARCHAR(64)                        COMMENT '品类',
    forecast_qty     DECIMAL(14,2) DEFAULT 0            COMMENT '预测需求量(kg)',
    lower_bound      DECIMAL(14,2) DEFAULT 0            COMMENT '预测下界(80%置信)',
    upper_bound      DECIMAL(14,2) DEFAULT 0            COMMENT '预测上界(80%置信)',
    recommended_presale_qty DECIMAL(14,2) DEFAULT 0     COMMENT '建议预售量(kg)',
    recommended_stock_qty   DECIMAL(14,2) DEFAULT 0     COMMENT '建议备货量(kg)',
    confidence       DECIMAL(5,3) DEFAULT 0.800         COMMENT '置信度',
    model_version    VARCHAR(32) DEFAULT 'v1.0'         COMMENT '模型版本',
    generated_at     DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
    UNIQUE KEY uk_festival_year_type (festival_code, festival_year, product_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='节日需求预测结果（ADS层缓存）';

-- 写入2026年节日预测示例数据（基于历史成本率反推）
INSERT INTO analytics_festival_forecast
    (festival_code, festival_year, product_type, forecast_qty, lower_bound, upper_bound,
     recommended_presale_qty, recommended_stock_qty, confidence, model_version)
VALUES
-- 春节2026
('SPRING', 2026, '羊肉类礼盒',   68000.0, 57800.0, 81600.0, 47600.0, 89760.0, 0.80, 'v1.0'),
('SPRING', 2026, '牛肉类礼盒',    9800.0,  8330.0, 11760.0,  6860.0, 12936.0, 0.80, 'v1.0'),
('SPRING', 2026, '冷鲜羊肉',      1500.0,  1275.0,  1800.0,  1050.0,  1980.0, 0.80, 'v1.0'),
-- 古尔邦2026
('GURBAN', 2026, '羊肉类礼盒',   12000.0, 10200.0, 14400.0,  8400.0, 15840.0, 0.80, 'v1.0'),
('GURBAN', 2026, '牛肉类礼盒',    2200.0,  1870.0,  2640.0,  1540.0,  2904.0, 0.80, 'v1.0'),
-- 中秋2026
('MID_AUTUMN', 2026, '羊肉类礼盒', 15000.0, 12750.0, 18000.0, 10500.0, 19800.0, 0.80, 'v1.0'),
('MID_AUTUMN', 2026, '牛肉类礼盒',  3500.0,  2975.0,  4200.0,  2450.0,  4620.0, 0.80, 'v1.0')
ON DUPLICATE KEY UPDATE
    forecast_qty            = VALUES(forecast_qty),
    recommended_presale_qty = VALUES(recommended_presale_qty),
    recommended_stock_qty   = VALUES(recommended_stock_qty),
    generated_at            = NOW();

-- ============================================================
-- D3. BI看板配置表（4个核心看板元数据）
-- ============================================================
CREATE TABLE IF NOT EXISTS analytics_dashboard_config (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    dashboard_code  VARCHAR(64) NOT NULL UNIQUE        COMMENT '看板编码',
    dashboard_name  VARCHAR(128) NOT NULL              COMMENT '看板名称',
    dashboard_type  VARCHAR(32) DEFAULT 'REALTIME'     COMMENT '类型: REALTIME/HOURLY/DAILY/EVENT',
    refresh_interval INT DEFAULT 60                    COMMENT '刷新间隔(秒)',
    target_audience VARCHAR(64)                        COMMENT '目标受众',
    api_path        VARCHAR(256)                       COMMENT '对应API路径',
    frontend_path   VARCHAR(256)                       COMMENT '前端路由路径',
    description     TEXT                               COMMENT '看板说明',
    chart_configs   JSON                               COMMENT '图表配置JSON',
    is_active       TINYINT(1) DEFAULT 1,
    sort_order      INT DEFAULT 0,
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='BI看板配置';

INSERT INTO analytics_dashboard_config
    (dashboard_code, dashboard_name, dashboard_type, refresh_interval, target_audience, api_path, frontend_path, description, sort_order)
VALUES
(
    'QUOTA_REALTIME',
    '配额实时监控大屏',
    'REALTIME',
    10,
    '运营团队',
    '/analytics/quota/realtime',
    '/analytics/quota-monitor',
    '实时监控所有活跃活动的配额使用率。含：仪表盘（配额使用率）、近1小时下单趋势（折线图，10秒刷新）、预计售罄倒计时、一键加量功能。数据来源：WebSocket推送 + analytics/quota/realtime接口。',
    1
),
(
    'INVENTORY_HEALTH',
    '库存健康度看板',
    'HOURLY',
    3600,
    '采购/仓管',
    '/analytics/inventory/abc',
    '/analytics/inventory-health',
    '每小时刷新的库存健康度全景。含：全国仓库库存地图（高德热力图）、滞销/告警/正常SKU分布（饼图）、前置仓补货建议表格（附建议补货量）。数据来源：Doris ODS库存快照 + ABC分类算法。',
    2
),
(
    'MEMBER_RFM',
    '会员RFM分层看板',
    'DAILY',
    86400,
    '运营团队',
    '/analytics/member/rfm',
    '/analytics/member-rfm',
    '每日更新的会员价值分层。含：5类会员占比（堆叠柱状图，近6个月趋势）、各分层平均消费金额/频次、节日偏好标签人数（古尔邦/藏历/火把节高意向人数）。数据来源：mall_member + member_tag + 消费记录。',
    3
),
(
    'ACTIVITY_ROI',
    '活动ROI分析看板',
    'EVENT',
    0,
    '运营/管理层',
    '/analytics/activity/roi',
    '/analytics/activity-roi',
    '活动结束后生成的ROI分析报告。含：各活动销售额/券成本/ROI对比（水平柱状图）、核销率漏斗（发券→打开→使用→核销）、节日活动效果趋势（年度对比）。数据来源：coupon_template + user_coupon + mall_order。',
    4
)
ON DUPLICATE KEY UPDATE
    dashboard_name   = VALUES(dashboard_name),
    refresh_interval = VALUES(refresh_interval),
    description      = VALUES(description);

-- ============================================================
-- D3-2. BI看板指标定义表（每个看板的核心KPI指标配置）
-- ============================================================
CREATE TABLE IF NOT EXISTS analytics_kpi_metric (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    dashboard_code  VARCHAR(64) NOT NULL               COMMENT '所属看板编码',
    metric_code     VARCHAR(64) NOT NULL               COMMENT '指标编码',
    metric_name     VARCHAR(128) NOT NULL              COMMENT '指标名称',
    metric_type     VARCHAR(32) DEFAULT 'NUMBER'       COMMENT '类型: NUMBER/PERCENT/TREND/MAP',
    data_source     VARCHAR(64) DEFAULT 'DORIS'        COMMENT '数据来源: DORIS/MYSQL/CACHE',
    query_sql       TEXT                               COMMENT '查询SQL（Doris SQL）',
    unit            VARCHAR(32)                        COMMENT '单位',
    is_active       TINYINT(1) DEFAULT 1,
    sort_order      INT DEFAULT 0,
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_dashboard_metric (dashboard_code, metric_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='BI看板KPI指标定义';

INSERT INTO analytics_kpi_metric (dashboard_code, metric_code, metric_name, metric_type, data_source, unit, sort_order) VALUES
-- 配额监控大屏
('QUOTA_REALTIME', 'QUOTA_USAGE_RATE',    '配额使用率',       'PERCENT', 'MYSQL',  '%',   1),
('QUOTA_REALTIME', 'HOURLY_ORDER_TREND',  '近1小时下单趋势',  'TREND',   'MYSQL',  '单',  2),
('QUOTA_REALTIME', 'SELLOUT_COUNTDOWN',   '预计售罄倒计时',   'NUMBER',  'MYSQL',  '分钟',3),
-- 库存健康度
('INVENTORY_HEALTH','ABC_DISTRIBUTION',  'ABC分类分布',      'NUMBER',  'DORIS',  '',    1),
('INVENTORY_HEALTH','WAREHOUSE_MAP',      '仓库库存地图',     'MAP',     'DORIS',  '',    2),
('INVENTORY_HEALTH','REPLENISH_ADVICE',   '补货建议列表',     'NUMBER',  'DORIS',  'kg',  3),
-- 会员RFM
('MEMBER_RFM',     'RFM_SEGMENT_RATIO',  '会员分层占比',     'PERCENT', 'MYSQL',  '',    1),
('MEMBER_RFM',     'AVG_ORDER_BY_TIER',  '各层级客单价',     'NUMBER',  'MYSQL',  '元',  2),
('MEMBER_RFM',     'FESTIVAL_INTENT',    '节日高意向人数',   'NUMBER',  'MYSQL',  '人',  3),
-- 活动ROI
('ACTIVITY_ROI',   'ACTIVITY_ROI_RANK',  '活动ROI排名',      'NUMBER',  'MYSQL',  '',    1),
('ACTIVITY_ROI',   'COUPON_FUNNEL',      '优惠券核销漏斗',   'TREND',   'MYSQL',  '%',   2),
('ACTIVITY_ROI',   'YOY_FESTIVAL_ROI',   '节日活动年度对比', 'TREND',   'MYSQL',  '',    3)
ON DUPLICATE KEY UPDATE
    metric_name = VALUES(metric_name),
    sort_order  = VALUES(sort_order);

-- ============================================================
-- D4. ADS层汇总缓存表（MySQL端，供Doris不可用时fallback）
-- ============================================================

-- ADS：2026年月度采购预测汇总（从DorisAnalyticsService计算结果持久化）
CREATE TABLE IF NOT EXISTS ads_purchase_forecast_2026 (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    category         VARCHAR(64) NOT NULL               COMMENT '品类名称',
    month_no         INT NOT NULL                       COMMENT '月份(1-12)',
    ym               VARCHAR(10)                        COMMENT '年月(2026-01)',
    forecast_qty     DECIMAL(14,2) DEFAULT 0            COMMENT '预测采购量(kg)',
    forecast_amount  DECIMAL(14,2) DEFAULT 0            COMMENT '预测销售额(元)',
    safety_ratio     DECIMAL(5,3) DEFAULT 0             COMMENT '安全系数',
    purchase_qty     DECIMAL(14,2) DEFAULT 0            COMMENT '计划采购量(含安全备货)',
    net_purchase_qty DECIMAL(14,2) DEFAULT 0            COMMENT '净采购量',
    ref_price        DECIMAL(10,2) DEFAULT 0            COMMENT '参考价格(元/kg)',
    est_purchase_amount DECIMAL(14,2) DEFAULT 0         COMMENT '预计采购金额(元)',
    yoy_2025_qty     DECIMAL(14,2) DEFAULT 0            COMMENT '2025年同期量',
    yoy_growth_rate  DECIMAL(5,3) DEFAULT 0.087         COMMENT 'YoY增长率',
    generated_at     DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
    UNIQUE KEY uk_category_month (category, month_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='ADS-2026年月度采购预测（MySQL缓存）';

-- ADS：年度采购量品类汇总
CREATE TABLE IF NOT EXISTS ads_annual_purchase_summary (
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
    category                VARCHAR(64) NOT NULL UNIQUE    COMMENT '品类',
    annual_forecast_qty     DECIMAL(14,2) DEFAULT 0        COMMENT '年度预测量(kg)',
    annual_forecast_amount  DECIMAL(14,2) DEFAULT 0        COMMENT '年度预测销售额',
    annual_purchase_qty     DECIMAL(14,2) DEFAULT 0        COMMENT '年度采购量(含安全)',
    annual_net_purchase     DECIMAL(14,2) DEFAULT 0        COMMENT '净采购量',
    annual_purchase_amount  DECIMAL(14,2) DEFAULT 0        COMMENT '年度采购金额',
    safety_ratio            DECIMAL(5,3) DEFAULT 0         COMMENT '安全系数',
    avg_ref_price           DECIMAL(10,2) DEFAULT 0        COMMENT '平均参考价',
    purchase_ratio          DECIMAL(5,2) DEFAULT 0         COMMENT '采购成本率(%)',
    yoy_growth_rate         DECIMAL(5,3) DEFAULT 0.087,
    generated_at            DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time             DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='ADS-年度采购汇总（MySQL缓存）';

-- 写入2026年度采购汇总数据（来源：DorisAnalyticsService.buildMockPurchaseForecastSummary()财务验证版）
INSERT INTO ads_annual_purchase_summary
    (category, annual_forecast_qty, annual_forecast_amount, annual_purchase_qty,
     annual_net_purchase, annual_purchase_amount, safety_ratio, avg_ref_price, purchase_ratio, yoy_growth_rate)
VALUES
('羊肉类礼盒', 68919,  102000000, 75811,  68919,  51000000, 0.50, 74.0, 50.0, 0.087),
('牛肉类礼盒', 10800,   13500000, 13500,  10800,   7020000, 0.52, 65.0, 52.0, 0.087),
('冷鲜羊肉',   1568,    2100000,  1882,   1568,   1155000, 0.55, 74.0, 55.0, 0.087),
('冷鲜牛肉',   1077,    1400000,  1292,   1077,    770000, 0.55, 65.0, 55.0, 0.087),
('熟食及其他', 10667,   4800000,  11520,  10667,  2640000, 0.55, 45.0, 55.0, 0.087),
('鸡肉类礼盒', 2642,    2100000,  2905,   2642,   1008000, 0.48, 38.0, 48.0, 0.087),
('果蔬类',     96000,   1200000,  103680, 96000,   600000, 0.50,  7.5, 50.0, 0.087)
ON DUPLICATE KEY UPDATE
    annual_forecast_amount  = VALUES(annual_forecast_amount),
    annual_purchase_amount  = VALUES(annual_purchase_amount),
    purchase_ratio          = VALUES(purchase_ratio),
    generated_at            = NOW();

-- ============================================================
-- D4-2. 会员RFM分层汇总（ADS层缓存，每日刷新）
-- ============================================================
CREATE TABLE IF NOT EXISTS ads_member_rfm_snapshot (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    snap_date       DATE NOT NULL                       COMMENT '快照日期',
    rfm_segment     VARCHAR(32) NOT NULL               COMMENT 'RFM分层: VIP/LOYAL/POTENTIAL/NEW/DORMANT',
    member_count    INT DEFAULT 0                       COMMENT '该层会员数',
    avg_order_amount DECIMAL(10,2) DEFAULT 0           COMMENT '平均客单价',
    avg_order_freq  DECIMAL(8,2) DEFAULT 0             COMMENT '平均消费频次(次/年)',
    total_amount    DECIMAL(14,2) DEFAULT 0            COMMENT '该层总消费金额',
    festival_intent_gurban  INT DEFAULT 0              COMMENT '古尔邦高意向人数',
    festival_intent_tibetan INT DEFAULT 0              COMMENT '藏历新年高意向人数',
    festival_intent_torch   INT DEFAULT 0              COMMENT '火把节高意向人数',
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_date_segment (snap_date, rfm_segment)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员RFM分层日快照（ADS层）';

-- 写入当日示例快照（基于Phase-C已有会员数据估算）
INSERT INTO ads_member_rfm_snapshot
    (snap_date, rfm_segment, member_count, avg_order_amount, avg_order_freq, total_amount,
     festival_intent_gurban, festival_intent_tibetan, festival_intent_torch)
VALUES
(CURDATE(), 'VIP',       12,  3860.00, 8.5,   556560.0, 8,  3,  2),
(CURDATE(), 'LOYAL',     35,  1820.00, 4.2,   756756.0, 18, 8,  5),
(CURDATE(), 'POTENTIAL', 68,   860.00, 2.1,   696048.0, 24, 12, 9),
(CURDATE(), 'NEW',       45,   420.00, 1.0,   226800.0, 10, 5,  3),
(CURDATE(), 'DORMANT',   28,   180.00, 0.3,    60480.0, 4,  2,  1)
ON DUPLICATE KEY UPDATE
    member_count    = VALUES(member_count),
    avg_order_amount= VALUES(avg_order_amount),
    total_amount    = VALUES(total_amount);

-- ============================================================
-- D4-3. 活动ROI汇总（ADS层，活动结束后写入）
-- ============================================================
CREATE TABLE IF NOT EXISTS ads_activity_roi (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    activity_id         BIGINT                            COMMENT '关联presale_activity.id',
    activity_name       VARCHAR(128)                      COMMENT '活动名称',
    festival_code       VARCHAR(32)                       COMMENT '关联节日',
    activity_year       INT                               COMMENT '活动年份',
    total_sales_amount  DECIMAL(14,2) DEFAULT 0           COMMENT '活动销售额',
    coupon_cost         DECIMAL(14,2) DEFAULT 0           COMMENT '优惠券成本',
    marketing_cost      DECIMAL(14,2) DEFAULT 0           COMMENT '营销总成本（含优惠券）',
    gross_profit        DECIMAL(14,2) DEFAULT 0           COMMENT '毛利额',
    roi                 DECIMAL(8,4) DEFAULT 0            COMMENT 'ROI（销售额/营销成本）',
    coupon_issued       INT DEFAULT 0                     COMMENT '发券数',
    coupon_opened       INT DEFAULT 0                     COMMENT '打开数',
    coupon_used         INT DEFAULT 0                     COMMENT '使用数',
    coupon_verified     INT DEFAULT 0                     COMMENT '核销数',
    open_rate           DECIMAL(5,2) DEFAULT 0            COMMENT '打开率(%)',
    use_rate            DECIMAL(5,2) DEFAULT 0            COMMENT '使用率(%)',
    verify_rate         DECIMAL(5,2) DEFAULT 0            COMMENT '核销率(%)',
    calc_time           DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '计算时间',
    UNIQUE KEY uk_activity (activity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动ROI分析汇总（ADS层）';

-- 写入示例活动ROI数据（对应Phase-C已创建的优惠券活动）
INSERT INTO ads_activity_roi
    (activity_id, activity_name, festival_code, activity_year,
     total_sales_amount, coupon_cost, marketing_cost, gross_profit, roi,
     coupon_issued, coupon_opened, coupon_used, coupon_verified,
     open_rate, use_rate, verify_rate)
VALUES
(1, '2026春节礼盒预售活动', 'SPRING',     2026, 6200000.0, 185000.0, 310000.0, 2604000.0, 20.00, 8500, 6800, 3400, 3100, 80.0, 40.0, 91.2),
(2, '2026中秋礼盒预售活动', 'MID_AUTUMN', 2026, 1050000.0,  28000.0,  52500.0,  441000.0, 20.00, 2200, 1650, 880,  820,  75.0, 40.0, 93.2),
(3, '古尔邦节清真礼盒',     'GURBAN',     2026,  480000.0,   9600.0,  14400.0,  196800.0, 33.33, 1200, 1020, 580,  550,  85.0, 48.3, 94.8)
ON DUPLICATE KEY UPDATE
    total_sales_amount = VALUES(total_sales_amount),
    roi                = VALUES(roi),
    verify_rate        = VALUES(verify_rate),
    calc_time          = NOW();

-- ============================================================
-- D5. QuotaDashboard推送配置（WebSocket配额监控）
-- ============================================================
CREATE TABLE IF NOT EXISTS analytics_quota_alert (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    activity_id     BIGINT NOT NULL                    COMMENT '预售活动ID',
    activity_name   VARCHAR(128)                       COMMENT '活动名称',
    product_id      BIGINT                             COMMENT '商品ID',
    total_quota     INT DEFAULT 0                      COMMENT '总配额',
    used_quota      INT DEFAULT 0                      COMMENT '已用配额',
    usage_rate      DECIMAL(5,2) DEFAULT 0             COMMENT '使用率(%)',
    alert_threshold DECIMAL(5,2) DEFAULT 80.00         COMMENT '预警阈值(%)',
    is_alert        TINYINT(1) DEFAULT 0               COMMENT '是否触发预警',
    estimated_sellout_minutes INT DEFAULT NULL          COMMENT '预计售罄分钟数',
    last_calc_time  DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '最后计算时间',
    UNIQUE KEY uk_activity_product (activity_id, product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配额实时监控告警状态';

-- ============================================================
-- 最终验证查询（执行后确认各表已创建）
-- ============================================================
SELECT 'Phase-D-all-init.sql executed successfully' AS result;

SELECT
    TABLE_NAME AS table_name,
    TABLE_ROWS AS estimated_rows,
    TABLE_COMMENT AS comment
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'hy_dt'
  AND TABLE_NAME IN (
      'analytics_doris_config',
      'analytics_etl_task',
      'analytics_etl_log',
      'analytics_festival_config',
      'analytics_festival_forecast',
      'analytics_dashboard_config',
      'analytics_kpi_metric',
      'ads_purchase_forecast_2026',
      'ads_annual_purchase_summary',
      'ads_member_rfm_snapshot',
      'ads_activity_roi',
      'analytics_quota_alert'
  )
ORDER BY TABLE_NAME;
