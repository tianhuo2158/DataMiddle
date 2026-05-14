-- ============================================================
-- Doris ODS Data Extension - Expand ETL Sync Coverage
-- Target: ods_supply_chain database in Apache Doris
-- Execute on Doris: mysql -h 127.0.0.1 -P 9030 -uroot -p ods_supply_chain
-- Date: 2026-05-07
-- ============================================================

-- ============================================================
-- STEP 1: Create ODS tables for additional source tables
-- ============================================================

USE ods_supply_chain;

-- ODS: Product Master Data
CREATE TABLE IF NOT EXISTS ods_tb_product (
    id              BIGINT,
    product_code    VARCHAR(100),
    product_name    VARCHAR(200),
    product_type    VARCHAR(50),
    sale_price      DECIMAL(10,2),
    status          VARCHAR(20),
    category_name   VARCHAR(100),
    brand_name      VARCHAR(100),
    remark          VARCHAR(500),
    create_time     DATETIME,
    update_time     DATETIME,
    etl_time        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'ETL sync time'
) ENGINE=OLAP
DUPLICATE KEY(id)
DISTRIBUTED BY HASH(id) BUCKETS 8
PROPERTIES ("replication_num" = "1");

-- ODS: Presale Activity
CREATE TABLE IF NOT EXISTS ods_tb_presale_activity (
    id              BIGINT,
    activity_name   VARCHAR(200),
    product_id      BIGINT,
    deposit_rate    DECIMAL(5,2),
    total_quota     INT,
    status          VARCHAR(30),
    start_time      DATETIME,
    end_time        DATETIME,
    final_pay_deadline DATETIME,
    create_time     DATETIME,
    update_time     DATETIME,
    etl_time        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=OLAP
DUPLICATE KEY(id)
DISTRIBUTED BY HASH(id) BUCKETS 4
PROPERTIES ("replication_num" = "1");

-- ODS: Presale Order
CREATE TABLE IF NOT EXISTS ods_tb_presale_order (
    id              BIGINT,
    order_no        VARCHAR(64),
    activity_id     BIGINT,
    user_id         BIGINT,
    product_id      BIGINT,
    quantity        INT,
    deposit_amount  DECIMAL(10,2),
    final_amount    DECIMAL(10,2),
    total_amount    DECIMAL(10,2),
    status          VARCHAR(30),
    create_time     DATETIME,
    update_time     DATETIME,
    etl_time        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=OLAP
DUPLICATE KEY(id)
DISTRIBUTED BY HASH(id) BUCKETS 8
PROPERTIES ("replication_num" = "1");

-- ODS: Seckill Activity
CREATE TABLE IF NOT EXISTS ods_tb_seckill_activity (
    id              BIGINT,
    activity_name   VARCHAR(200),
    product_id      BIGINT,
    seckill_price   DECIMAL(10,2),
    original_price  DECIMAL(10,2),
    total_stock     INT,
    sold_count      INT,
    limit_per_user  INT,
    status          VARCHAR(20),
    start_time      DATETIME,
    end_time        DATETIME,
    create_time     DATETIME,
    etl_time        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=OLAP
DUPLICATE KEY(id)
DISTRIBUTED BY HASH(id) BUCKETS 4
PROPERTIES ("replication_num" = "1");

-- ODS: Mall Member (key fields only, privacy-safe)
CREATE TABLE IF NOT EXISTS ods_mall_member (
    id              BIGINT,
    member_no       VARCHAR(64),
    phone_hash      VARCHAR(64) COMMENT 'MD5 hashed phone for privacy',
    real_name       VARCHAR(50),
    member_type     VARCHAR(30),
    level_code      VARCHAR(20),
    total_points    BIGINT,
    available_points BIGINT,
    total_amount    DECIMAL(12,2),
    total_orders    INT,
    area            VARCHAR(100),
    company_name    VARCHAR(200),
    create_time     DATETIME,
    update_time     DATETIME,
    etl_time        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=OLAP
DUPLICATE KEY(id)
DISTRIBUTED BY HASH(id) BUCKETS 8
PROPERTIES ("replication_num" = "1");

-- ODS: Mall Order
CREATE TABLE IF NOT EXISTS ods_mall_order (
    id              BIGINT,
    order_no        VARCHAR(64),
    user_id         BIGINT,
    status          VARCHAR(20),
    total_amount    DECIMAL(10,2),
    pay_amount      DECIMAL(10,2),
    discount_amount DECIMAL(10,2),
    pay_time        DATETIME,
    ship_time       DATETIME,
    complete_time   DATETIME,
    cancel_time     DATETIME,
    create_time     DATETIME,
    update_time     DATETIME,
    etl_time        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=OLAP
DUPLICATE KEY(id)
DISTRIBUTED BY HASH(id) BUCKETS 16
PROPERTIES ("replication_num" = "1");

-- ODS: Virtual Quota (presale channel allocation)
CREATE TABLE IF NOT EXISTS ods_tb_virtual_quota (
    id              BIGINT,
    activity_id     BIGINT,
    warehouse_id    BIGINT,
    quota_amount    INT,
    used_amount     INT,
    available_amount INT,
    locked_amount   INT,
    status          VARCHAR(20),
    create_time     DATETIME,
    update_time     DATETIME,
    etl_time        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=OLAP
DUPLICATE KEY(id)
DISTRIBUTED BY HASH(id) BUCKETS 4
PROPERTIES ("replication_num" = "1");

-- ODS: Points Record
CREATE TABLE IF NOT EXISTS ods_tb_points_record (
    id              BIGINT,
    member_id       BIGINT,
    change_type     VARCHAR(30),
    change_points   INT,
    before_points   BIGINT,
    after_points    BIGINT,
    remark          VARCHAR(200),
    create_time     DATETIME,
    etl_time        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=OLAP
DUPLICATE KEY(id)
DISTRIBUTED BY HASH(id) BUCKETS 8
PROPERTIES ("replication_num" = "1");

-- ODS: Warehouse
CREATE TABLE IF NOT EXISTS ods_tb_warehouse (
    id                  BIGINT,
    warehouse_code      VARCHAR(50),
    warehouse_name      VARCHAR(200),
    warehouse_type      VARCHAR(30),
    warehouse_category  VARCHAR(30),
    virtual_type        VARCHAR(30),
    latitude            DECIMAL(10,7),
    longitude           DECIMAL(10,7),
    service_radius      DECIMAL(8,2),
    parent_warehouse_id BIGINT,
    quota_limit         INT,
    status              VARCHAR(20),
    create_time         DATETIME,
    etl_time            DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=OLAP
DUPLICATE KEY(id)
DISTRIBUTED BY HASH(id) BUCKETS 4
PROPERTIES ("replication_num" = "1");

-- ============================================================
-- STEP 2: ADS (Application Data Store) - Analysis Layer Views
-- ============================================================

-- ADS: Daily Sales Summary (for BI dashboard)
CREATE TABLE IF NOT EXISTS ads_daily_sales_summary (
    stat_date       DATE,
    order_count     INT,
    user_count      INT,
    total_amount    DECIMAL(14,2),
    avg_order_amount DECIMAL(10,2),
    presale_amount  DECIMAL(14,2),
    seckill_amount  DECIMAL(14,2),
    mall_amount     DECIMAL(14,2),
    etl_time        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=OLAP
DUPLICATE KEY(stat_date)
DISTRIBUTED BY HASH(stat_date) BUCKETS 4
PROPERTIES ("replication_num" = "1");

-- ADS: Member RFM Layer
CREATE TABLE IF NOT EXISTS ads_member_rfm (
    member_id       BIGINT,
    stat_month      VARCHAR(7) COMMENT 'YYYY-MM',
    recency_days    INT COMMENT 'Days since last order',
    frequency       INT COMMENT 'Orders in 90 days',
    monetary        DECIMAL(12,2) COMMENT 'Amount in 90 days',
    rfm_score       DECIMAL(4,2),
    rfm_segment     VARCHAR(30) COMMENT 'VIP/Loyal/Potential/NewMember/Dormant/LostMember',
    etl_time        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=OLAP
UNIQUE KEY(member_id, stat_month)
DISTRIBUTED BY HASH(member_id) BUCKETS 8
PROPERTIES ("replication_num" = "1");

-- ADS: Product Sales Rank
CREATE TABLE IF NOT EXISTS ads_product_sales_rank (
    stat_date       DATE,
    product_id      BIGINT,
    product_name    VARCHAR(200),
    product_type    VARCHAR(50),
    order_count     INT,
    sale_quantity   INT,
    sale_amount     DECIMAL(12,2),
    rank_in_type    INT,
    etl_time        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=OLAP
DUPLICATE KEY(stat_date, product_id)
DISTRIBUTED BY HASH(product_id) BUCKETS 8
PROPERTIES ("replication_num" = "1");

-- ADS: Presale Conversion Funnel
CREATE TABLE IF NOT EXISTS ads_presale_funnel (
    activity_id     BIGINT,
    activity_name   VARCHAR(200),
    stat_date       DATE,
    view_count      INT DEFAULT 0,
    deposit_count   INT DEFAULT 0,
    finalpay_count  INT DEFAULT 0,
    ship_count      INT DEFAULT 0,
    complete_count  INT DEFAULT 0,
    cancel_count    INT DEFAULT 0,
    deposit_rate    DECIMAL(5,4) COMMENT 'deposit/view',
    finalpay_rate   DECIMAL(5,4) COMMENT 'finalpay/deposit',
    complete_rate   DECIMAL(5,4) COMMENT 'complete/finalpay',
    etl_time        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=OLAP
DUPLICATE KEY(activity_id, stat_date)
DISTRIBUTED BY HASH(activity_id) BUCKETS 4
PROPERTIES ("replication_num" = "1");

-- ============================================================
-- STEP 3: Insert initial sample data for analytics testing
-- ============================================================

-- Sample daily sales (last 30 days simulation)
INSERT INTO ads_daily_sales_summary (stat_date, order_count, user_count, total_amount, avg_order_amount, presale_amount, seckill_amount, mall_amount) VALUES
('2026-04-07', 45, 38, 22450.00, 498.89, 12000.00, 3200.00, 7250.00),
('2026-04-14', 62, 55, 31890.00, 514.35, 18000.00, 4100.00, 9790.00),
('2026-04-21', 78, 67, 41250.00, 528.85, 22000.00, 5500.00, 13750.00),
('2026-04-28', 95, 82, 52800.00, 555.79, 28000.00, 7200.00, 17600.00),
('2026-05-05', 110, 94, 63500.00, 577.27, 35000.00, 8500.00, 20000.00),
('2026-05-06', 118, 101, 68200.00, 578.00, 38000.00, 9000.00, 21200.00),
('2026-05-07', 125, 108, 72000.00, 576.00, 40000.00, 9600.00, 22400.00);

-- Sample RFM segments
INSERT INTO ads_member_rfm (member_id, stat_month, recency_days, frequency, monetary, rfm_score, rfm_segment) VALUES
(1001, '2026-05', 3, 12, 8800.00, 4.8, 'VIP'),
(1002, '2026-05', 8, 8, 5200.00, 4.2, 'Loyal'),
(1003, '2026-05', 15, 5, 2800.00, 3.5, 'Potential'),
(1004, '2026-05', 45, 2, 980.00, 2.1, 'Dormant'),
(1005, '2026-05', 2, 15, 12500.00, 5.0, 'VIP'),
(1006, '2026-05', 60, 1, 320.00, 1.5, 'LostMember'),
(1007, '2026-05', 5, 3, 1800.00, 3.0, 'NewMember');

-- ============================================================
-- STEP 4: Verify
-- ============================================================
SHOW TABLES;
SELECT 'ods_tb_product' as tbl, COUNT(*) as cnt FROM ods_tb_product
UNION ALL SELECT 'ods_tb_presale_activity', COUNT(*) FROM ods_tb_presale_activity
UNION ALL SELECT 'ods_mall_order', COUNT(*) FROM ods_mall_order
UNION ALL SELECT 'ads_daily_sales_summary', COUNT(*) FROM ads_daily_sales_summary
UNION ALL SELECT 'ads_member_rfm', COUNT(*) FROM ads_member_rfm;
