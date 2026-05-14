-- ETL同步日志表（建在MySQL hy_dt，不依赖Doris是否在线）
-- 执行环境：MySQL 8.0，数据库 hy_dt
USE hy_dt;

CREATE TABLE IF NOT EXISTS tb_etl_sync_log (
    id             BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    table_name     VARCHAR(100)    NOT NULL COMMENT '目标ODS表名',
    sync_type      VARCHAR(20)     NOT NULL DEFAULT 'INCREMENTAL' COMMENT '同步类型: FULL/INCREMENTAL',
    status         VARCHAR(20)     NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/RUNNING/SUCCESS/FAILED/SKIPPED',
    source_rows    INT             NOT NULL DEFAULT 0 COMMENT 'MySQL导出行数',
    synced_rows    INT             NOT NULL DEFAULT 0 COMMENT '成功写入Doris行数',
    failed_rows    INT             NOT NULL DEFAULT 0 COMMENT '失败行数',
    last_sync_time DATETIME        COMMENT '本次同步完成时间',
    last_max_id    BIGINT          COMMENT '最大已同步ID（增量游标）',
    error_msg      VARCHAR(2000)   COMMENT '错误信息',
    duration_ms    INT             COMMENT '耗时（毫秒）',
    trigger_type   VARCHAR(20)     NOT NULL DEFAULT 'SCHEDULER' COMMENT '触发方式: SCHEDULER/MANUAL',
    triggered_by   VARCHAR(50)     COMMENT '手动触发者（用户名）',
    create_time    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
    update_time    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    PRIMARY KEY (id),
    KEY idx_table_name (table_name),
    KEY idx_status (status),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Doris ETL同步日志（MySQL侧）';

-- ETL任务明细日志（每次任务的详细步骤日志）
CREATE TABLE IF NOT EXISTS tb_etl_task_detail (
    id             BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    sync_log_id    BIGINT          NOT NULL COMMENT '关联tb_etl_sync_log.id',
    table_name     VARCHAR(100)    NOT NULL COMMENT '表名',
    step           VARCHAR(50)     COMMENT '步骤名: QUERY/TRUNCATE/INSERT/UPDATE_LOG',
    message        VARCHAR(1000)   NOT NULL COMMENT '日志内容',
    level          VARCHAR(10)     NOT NULL DEFAULT 'INFO' COMMENT '级别: INFO/WARN/ERROR',
    create_time    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_sync_log_id (sync_log_id),
    KEY idx_table_name (table_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='ETL任务步骤明细日志';

-- 初始化各ODS表的同步状态记录（首次运行基准）
INSERT IGNORE INTO tb_etl_sync_log (table_name, sync_type, status, synced_rows, last_sync_time, trigger_type)
VALUES
-- 主数据（全量）
('ods_tb_product',          'FULL',        'PENDING', 0, '2020-01-01 00:00:00', 'SCHEDULER'),
('ods_tb_warehouse',        'FULL',        'PENDING', 0, '2020-01-01 00:00:00', 'SCHEDULER'),
('ods_tb_customer',         'FULL',        'PENDING', 0, '2020-01-01 00:00:00', 'SCHEDULER'),
('ods_tb_supplier',         'FULL',        'PENDING', 0, '2020-01-01 00:00:00', 'SCHEDULER'),
-- 库存（全量快照）
('ods_tb_stock',            'FULL',        'PENDING', 0, '2020-01-01 00:00:00', 'SCHEDULER'),
-- 销售（增量）
('ods_tb_sales_order',      'INCREMENTAL', 'PENDING', 0, '2020-01-01 00:00:00', 'SCHEDULER'),
('ods_tb_sales_order_item', 'INCREMENTAL', 'PENDING', 0, '2020-01-01 00:00:00', 'SCHEDULER'),
-- 采购（增量）
('ods_tb_purchase_order',   'INCREMENTAL', 'PENDING', 0, '2020-01-01 00:00:00', 'SCHEDULER'),
-- 商城订单（增量）
('ods_mall_order',          'INCREMENTAL', 'PENDING', 0, '2020-01-01 00:00:00', 'SCHEDULER'),
('ods_mall_member',         'FULL',        'PENDING', 0, '2020-01-01 00:00:00', 'SCHEDULER'),
-- Phase B/C 新表
('ods_tb_presale_activity',  'FULL',        'PENDING', 0, '2020-01-01 00:00:00', 'SCHEDULER'),
('ods_tb_presale_order',     'INCREMENTAL', 'PENDING', 0, '2020-01-01 00:00:00', 'SCHEDULER'),
('ods_tb_virtual_quota',     'INCREMENTAL', 'PENDING', 0, '2020-01-01 00:00:00', 'SCHEDULER'),
('ods_tb_seckill_activity',  'FULL',        'PENDING', 0, '2020-01-01 00:00:00', 'SCHEDULER'),
('ods_tb_points_record',     'INCREMENTAL', 'PENDING', 0, '2020-01-01 00:00:00', 'SCHEDULER'),
-- ADS层
('ads_finance_drilldown',    'FULL',        'PENDING', 0, '2020-01-01 00:00:00', 'SCHEDULER'),
('ads_inventory_health',     'FULL',        'PENDING', 0, '2020-01-01 00:00:00', 'SCHEDULER'),
('ads_member_rfm_full',      'FULL',        'PENDING', 0, '2020-01-01 00:00:00', 'SCHEDULER');

SELECT CONCAT('ETL sync log table initialized. Total tasks: ', COUNT(*)) AS result FROM tb_etl_sync_log;
