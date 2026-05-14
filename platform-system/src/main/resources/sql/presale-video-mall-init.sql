-- ============================================================
-- 预售模块 + 商品视频模块 新建表初始化 SQL
-- 表名均带 mall_ 前缀，与 PresaleActivity、PresaleOrder、
-- PresaleActivityProduct、ProductVideo 实体类对应
-- 执行环境：USE hy_dt
-- ============================================================

USE hy_dt;

-- -------------------------------------------------------
-- 1. 预售活动表 mall_presale_activity
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS mall_presale_activity (
    id                  BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    activity_name       VARCHAR(100)  NOT NULL COMMENT '活动名称',
    description         VARCHAR(500)  COMMENT '活动描述',
    cover_image         VARCHAR(500)  COMMENT '封面图URL',
    status              VARCHAR(20)   NOT NULL DEFAULT 'DRAFT'
                            COMMENT 'DRAFT/ACTIVE/BALANCE/SHIPPING/ENDED/CANCELLED',
    presale_start       DATETIME      COMMENT '预售开始时间',
    presale_end         DATETIME      COMMENT '预售结束时间',
    ship_start          DATETIME      COMMENT '预计发货开始',
    ship_end            DATETIME      COMMENT '预计发货结束',
    balance_deadline    DATETIME      COMMENT '尾款支付截止',
    total_presale_qty   INT           DEFAULT 0 COMMENT '总配额（0=不限）',
    current_presale_qty INT           DEFAULT 0 COMMENT '已售数量',
    deposit_amount      DECIMAL(12,2) COMMENT '最低定金金额',
    sort_order          INT           DEFAULT 0 COMMENT '排序',
    is_deleted          TINYINT       NOT NULL DEFAULT 0,
    create_time         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_status (status),
    KEY idx_sort (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预售活动（小程序商城）';


-- -------------------------------------------------------
-- 2. 预售活动商品表 mall_presale_activity_product
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS mall_presale_activity_product (
    id                    BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    presale_activity_id   BIGINT        NOT NULL COMMENT '预售活动ID',
    product_id            BIGINT        COMMENT '商品ID',
    product_name          VARCHAR(200)  COMMENT '商品名称（冗余）',
    product_image         VARCHAR(500)  COMMENT '商品图片（冗余）',
    specification         VARCHAR(200)  COMMENT '规格描述',
    presale_price         DECIMAL(12,2) COMMENT '预售价格',
    original_price        DECIMAL(12,2) COMMENT '原价（划线价）',
    deposit_amount        DECIMAL(12,2) COMMENT '定金金额',
    balance_amount        DECIMAL(12,2) COMMENT '尾款金额',
    stock_limit           INT           DEFAULT 0 COMMENT '单品配额（0=跟随活动）',
    sort_order            INT           DEFAULT 0 COMMENT '排序',
    create_time           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_activity_id (presale_activity_id),
    KEY idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预售活动商品';


-- -------------------------------------------------------
-- 3. 预售订单表 mall_presale_order
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS mall_presale_order (
    id                    BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    presale_order_no      VARCHAR(32)   NOT NULL COMMENT '预售订单号',
    presale_activity_id   BIGINT        NOT NULL COMMENT '预售活动ID',
    user_id               BIGINT        NOT NULL COMMENT '用户ID',
    product_name          VARCHAR(200)  COMMENT '商品名称（冗余）',
    cover_image           VARCHAR(500)  COMMENT '商品图片（冗余）',
    specification         VARCHAR(200)  COMMENT '规格（冗余）',
    unit_price            DECIMAL(12,2) COMMENT '单价（预售价）',
    quantity              INT           NOT NULL DEFAULT 1 COMMENT '购买数量',
    deposit_amount        DECIMAL(12,2) COMMENT '定金金额',
    balance_amount        DECIMAL(12,2) COMMENT '尾款金额',
    total_amount          DECIMAL(12,2) COMMENT '总金额',
    status                VARCHAR(30)   NOT NULL DEFAULT 'PENDING_DEPOSIT'
                              COMMENT 'PENDING_DEPOSIT/DEPOSIT_PAID/PENDING_BALANCE/BALANCE_PAID/SHIPPING/COMPLETED/CANCELLED',
    cancel_reason         VARCHAR(200)  COMMENT '取消原因',
    receiver_name         VARCHAR(100)  COMMENT '收货人',
    receiver_phone        VARCHAR(20)   COMMENT '收货电话',
    receiver_province     VARCHAR(50)   COMMENT '省',
    receiver_city         VARCHAR(50)   COMMENT '市',
    receiver_address      VARCHAR(500)  COMMENT '详细地址',
    balance_deadline      DATETIME      COMMENT '尾款截止时间',
    deposit_pay_time      DATETIME      COMMENT '定金支付时间',
    balance_pay_time      DATETIME      COMMENT '尾款支付时间',
    logistics_company     VARCHAR(100)  COMMENT '物流公司',
    tracking_no           VARCHAR(100)  COMMENT '物流单号',
    estimated_delivery    DATETIME      COMMENT '预计送达',
    remark                VARCHAR(500)  COMMENT '备注',
    is_deleted            TINYINT       NOT NULL DEFAULT 0,
    create_time           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (presale_order_no),
    KEY idx_activity_id (presale_activity_id),
    KEY idx_user_id (user_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预售订单（小程序商城）';


-- -------------------------------------------------------
-- 4. 商品视频表 mall_product_video
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS mall_product_video (
    id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    title        VARCHAR(200)  NOT NULL COMMENT '视频标题',
    category     VARCHAR(50)   NOT NULL COMMENT '分类：lamb/beef/rice/bbq/fresh/gift',
    cover        VARCHAR(500)  COMMENT '封面图URL',
    url          VARCHAR(1000) COMMENT '视频播放地址',
    product_id   BIGINT        COMMENT '关联商品ID（可选）',
    product_name VARCHAR(200)  COMMENT '商品名称（冗余）',
    price        DECIMAL(12,2) COMMENT '展示价格（冗余）',
    play_count   INT           NOT NULL DEFAULT 0 COMMENT '播放次数',
    status       TINYINT       NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    sort_order   INT           NOT NULL DEFAULT 0 COMMENT '排序（越小越靠前）',
    is_deleted   TINYINT       NOT NULL DEFAULT 0,
    create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_category (category),
    KEY idx_status_sort (status, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品视频（小程序商城）';


-- -------------------------------------------------------
-- 5. 测试数据 - 预售活动
-- -------------------------------------------------------
INSERT INTO mall_presale_activity
    (activity_name, description, status,
     presale_start, presale_end,
     ship_start, ship_end,
     balance_deadline,
     total_presale_qty, current_presale_qty, deposit_amount, sort_order)
VALUES
    ('618 Presale - Premium Lamb',
     'Premium Xinjiang lamb - presale discount, pay 30% deposit to lock in price',
     'ACTIVE',
     DATE_SUB(NOW(), INTERVAL 1 DAY),
     DATE_ADD(NOW(), INTERVAL 30 DAY),
     DATE_ADD(NOW(), INTERVAL 35 DAY),
     DATE_ADD(NOW(), INTERVAL 45 DAY),
     DATE_ADD(NOW(), INTERVAL 33 DAY),
     500, 0, 50.00, 1),

    ('New Season Fresh Beef Pre-order',
     'Fresh chilled beef from Inner Mongolia, pre-order for guaranteed delivery',
     'ACTIVE',
     DATE_SUB(NOW(), INTERVAL 2 DAY),
     DATE_ADD(NOW(), INTERVAL 25 DAY),
     DATE_ADD(NOW(), INTERVAL 30 DAY),
     DATE_ADD(NOW(), INTERVAL 40 DAY),
     DATE_ADD(NOW(), INTERVAL 27 DAY),
     300, 0, 30.00, 2),

    ('Upcoming Summer Presale',
     'Summer promotional presale - coming soon, click to set reminder',
     'DRAFT',
     DATE_ADD(NOW(), INTERVAL 7 DAY),
     DATE_ADD(NOW(), INTERVAL 37 DAY),
     DATE_ADD(NOW(), INTERVAL 42 DAY),
     DATE_ADD(NOW(), INTERVAL 52 DAY),
     DATE_ADD(NOW(), INTERVAL 40 DAY),
     200, 0, 20.00, 3);

-- 预售活动商品（关联上面的活动，动态取真实商品ID）
SET @act1 = (SELECT id FROM mall_presale_activity WHERE activity_name = '618 Presale - Premium Lamb' LIMIT 1);
SET @act2 = (SELECT id FROM mall_presale_activity WHERE activity_name = 'New Season Fresh Beef Pre-order' LIMIT 1);
SET @prod1 = (SELECT id FROM tb_product WHERE is_deleted = 0 ORDER BY id LIMIT 1);
SET @prod2 = (SELECT id FROM tb_product WHERE is_deleted = 0 ORDER BY id LIMIT 1 OFFSET 1);
SET @prod1_name = IFNULL((SELECT product_name FROM tb_product WHERE id = @prod1), 'Premium Lamb Gift Box');
SET @prod2_name = IFNULL((SELECT product_name FROM tb_product WHERE id = @prod2), 'Fresh Beef Premium');
SET @prod1_img  = IFNULL((SELECT product_image FROM tb_product WHERE id = @prod1), '');
SET @prod2_img  = IFNULL((SELECT product_image FROM tb_product WHERE id = @prod2), '');
SET @prod1_price = IFNULL((SELECT sale_price FROM tb_product WHERE id = @prod1), 299.00);
SET @prod2_price = IFNULL((SELECT sale_price FROM tb_product WHERE id = @prod2), 199.00);

INSERT INTO mall_presale_activity_product
    (presale_activity_id, product_id, product_name, product_image, specification,
     presale_price, original_price, deposit_amount, balance_amount, stock_limit, sort_order)
VALUES
    (@act1, @prod1, @prod1_name, @prod1_img, '20斤礼盒装',
     ROUND(@prod1_price * 0.85, 2), @prod1_price,
     ROUND(@prod1_price * 0.85 * 0.30, 2), ROUND(@prod1_price * 0.85 * 0.70, 2),
     500, 1),

    (@act2, @prod2, @prod2_name, @prod2_img, '10斤鲜装',
     ROUND(@prod2_price * 0.88, 2), @prod2_price,
     ROUND(@prod2_price * 0.88 * 0.30, 2), ROUND(@prod2_price * 0.88 * 0.70, 2),
     300, 1);


-- -------------------------------------------------------
-- 6. 测试数据 - 视频
-- -------------------------------------------------------
INSERT INTO mall_product_video
    (title, category, cover, url, product_name, price, play_count, status, sort_order)
VALUES
    ('Xinjiang Premium Lamb Whole Roast', 'lamb', '', '', 'Xinjiang Premium Lamb', 720.39, 128, 1, 1),
    ('Baby Lamb Selection',               'lamb', '', '', 'Baby Lamb Chops',       299.00, 86,  1, 2),
    ('Wagyu Beef Premium Cut',            'beef', '', '', 'Wagyu Ribeye',          368.00, 210, 1, 1),
    ('Fresh Braised Beef Brisket',        'beef', '', '', 'Beef Brisket',          128.00, 95,  1, 2),
    ('Xinjiang Hand-Pulled Rice Set',     'rice', '', '', 'Pilaf Set',             38.00,  67,  1, 1),
    ('BBQ Lamb Skewers Pack',             'bbq',  '', '', 'Lamb Skewers',          15.00,  320, 1, 1),
    ('Whole Roasted Lamb',                'bbq',  '', '', 'Whole Roasted Lamb',    880.00, 156, 1, 2),
    ('Fresh Direct from Farm',            'fresh','', '', 'Fresh Daily',           99.00,  44,  1, 1),
    ('Mid-Autumn Gift Box Deluxe',        'gift', '', '', 'Mid-Autumn Gift Box',   299.00, 188, 1, 1),
    ('Spring Festival Hamper',            'gift', '', '', 'Spring Festival Gift',  599.00, 97,  1, 2);


-- -------------------------------------------------------
-- 7. 验证
-- -------------------------------------------------------
SELECT 'mall_presale_activity'         AS tbl, COUNT(*) AS cnt FROM mall_presale_activity
UNION ALL
SELECT 'mall_presale_activity_product', COUNT(*) FROM mall_presale_activity_product
UNION ALL
SELECT 'mall_presale_order',            COUNT(*) FROM mall_presale_order
UNION ALL
SELECT 'mall_product_video',            COUNT(*) FROM mall_product_video;

SELECT 'ACTIVE presale activities:' AS info;
SELECT id, activity_name, status, total_presale_qty, deposit_amount FROM mall_presale_activity WHERE status='ACTIVE';

SELECT 'Video categories:' AS info;
SELECT category, COUNT(*) AS video_count FROM mall_product_video WHERE is_deleted=0 GROUP BY category;
