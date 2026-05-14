-- ============================================================
-- B端分销系统 - 数据库初始化脚本
-- 版本: v1.0
-- 日期: 2026-04-30
-- 数据库: hy_dt
-- ============================================================

USE hy_dt;

-- ============================================================
-- 一、分销商表
-- ============================================================
CREATE TABLE IF NOT EXISTS `dist_distributor` (
  `id`                 BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `distributor_code`   VARCHAR(50)   NOT NULL COMMENT '分销商编码',
  `distributor_name`   VARCHAR(200)  NOT NULL COMMENT '分销商名称',
  `distributor_type`   TINYINT       NOT NULL DEFAULT 1 COMMENT '类型:1-一级代理 2-二级代理 3-零售商',

  `contact_person`     VARCHAR(100)  COMMENT '联系人',
  `contact_phone`      VARCHAR(20)   COMMENT '联系电话',
  `contact_email`      VARCHAR(100)  COMMENT '邮箱',
  `province`           VARCHAR(50)   COMMENT '省',
  `city`               VARCHAR(50)   COMMENT '市',
  `district`           VARCHAR(50)   COMMENT '区',
  `address`            VARCHAR(500)  COMMENT '详细地址',

  `tax_no`             VARCHAR(50)   COMMENT '纳税人识别号',
  `bank_name`          VARCHAR(200)  COMMENT '开户行',
  `bank_account`       VARCHAR(100)  COMMENT '银行账号',
  `credit_limit`       DECIMAL(18,2) DEFAULT 0 COMMENT '信用额度',
  `used_credit`        DECIMAL(18,2) DEFAULT 0 COMMENT '已用额度',
  `available_credit`   DECIMAL(18,2) DEFAULT 0 COMMENT '可用额度',

  `payment_term`       TINYINT       DEFAULT 2 COMMENT '账期:1-15天 2-30天 3-60天',
  `payment_term_days`  INT           DEFAULT 30 COMMENT '账期天数',
  `price_level`        TINYINT       DEFAULT 1 COMMENT '价格等级:1-一级价 2-二级价 3-三级价',

  `total_orders`       INT           DEFAULT 0 COMMENT '订单总数',
  `total_amount`       DECIMAL(18,2) DEFAULT 0 COMMENT '累计采购金额',
  `total_receivable`   DECIMAL(18,2) DEFAULT 0 COMMENT '应收账款总额',

  `username`           VARCHAR(50)   COMMENT '登录账号',
  `password`           VARCHAR(200)  COMMENT '登录密码(BCrypt加密)',
  `last_login_time`    DATETIME      COMMENT '最后登录时间',

  `status`             TINYINT       DEFAULT 1 COMMENT '状态:1-正常 0-停用',
  `remark`             VARCHAR(500)  COMMENT '备注',
  `create_time`        DATETIME      DEFAULT CURRENT_TIMESTAMP,
  `update_time`        DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by`          VARCHAR(50),
  `update_by`          VARCHAR(50),
  `is_deleted`         TINYINT       DEFAULT 0,

  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_distributor_code` (`distributor_code`),
  UNIQUE KEY `uk_username` (`username`),
  INDEX `idx_distributor_type` (`distributor_type`),
  INDEX `idx_city` (`city`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分销商表';

-- ============================================================
-- 二、分销商价格表
-- ============================================================
CREATE TABLE IF NOT EXISTS `dist_product_price` (
  `id`                 BIGINT        NOT NULL AUTO_INCREMENT,
  `distributor_id`     BIGINT        NOT NULL COMMENT '分销商ID',
  `distributor_code`   VARCHAR(50)   NOT NULL COMMENT '分销商编码',
  `price_level`        TINYINT       NOT NULL DEFAULT 1 COMMENT '价格等级',

  `product_id`         BIGINT        NOT NULL COMMENT '商品ID',
  `product_code`       VARCHAR(50)   NOT NULL COMMENT '商品编码',
  `product_name`       VARCHAR(200)  COMMENT '商品名称',

  `standard_price`     DECIMAL(10,2) COMMENT '标准价',
  `distributor_price`  DECIMAL(10,2) NOT NULL COMMENT '分销价',
  `min_order_qty`      INT           DEFAULT 1 COMMENT '最小订货量',

  `effective_date`     DATE          COMMENT '生效日期',
  `expire_date`        DATE          COMMENT '失效日期',
  `status`             TINYINT       DEFAULT 1 COMMENT '状态:1-生效 0-失效',

  `create_time`        DATETIME      DEFAULT CURRENT_TIMESTAMP,
  `update_time`        DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by`          VARCHAR(50),

  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dist_product` (`distributor_id`, `product_id`),
  INDEX `idx_distributor_code` (`distributor_code`),
  INDEX `idx_product_code` (`product_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分销商价格表';

-- ============================================================
-- 三、分销订单表
-- ============================================================
CREATE TABLE IF NOT EXISTS `dist_order` (
  `id`                     BIGINT        NOT NULL AUTO_INCREMENT,
  `order_no`               VARCHAR(50)   NOT NULL COMMENT '分销订单号',

  `distributor_id`         BIGINT        NOT NULL COMMENT '分销商ID',
  `distributor_code`       VARCHAR(50)   NOT NULL COMMENT '分销商编码',
  `distributor_name`       VARCHAR(200)  COMMENT '分销商名称',

  `order_date`             DATE          NOT NULL COMMENT '订单日期',
  `expected_delivery_date` DATE          COMMENT '期望送货日期',

  `total_qty`              INT           DEFAULT 0 COMMENT '订单总数量',
  `total_amount`           DECIMAL(18,2) DEFAULT 0 COMMENT '订单总金额',
  `freight`                DECIMAL(10,2) DEFAULT 0 COMMENT '运费',
  `discount_amount`        DECIMAL(10,2) DEFAULT 0 COMMENT '优惠金额',
  `pay_amount`             DECIMAL(18,2) DEFAULT 0 COMMENT '应付金额',

  `receiver_name`          VARCHAR(50)   COMMENT '收货人',
  `receiver_phone`         VARCHAR(20)   COMMENT '联系电话',
  `receiver_address`       VARCHAR(500)  COMMENT '收货地址',

  `order_status`           TINYINT       DEFAULT 1 COMMENT '订单状态:1-待审核 2-已审核 3-已发货 4-已完成 5-已取消',
  `audit_status`           TINYINT       DEFAULT 1 COMMENT '审核状态:1-待审核 2-已通过 3-已拒绝',
  `audit_reason`           VARCHAR(500)  COMMENT '审核说明',
  `audit_time`             DATETIME      COMMENT '审核时间',
  `audit_by`               VARCHAR(50)   COMMENT '审核人',

  `payment_term`           TINYINT       COMMENT '账期:1-15天 2-30天 3-60天',
  `payment_term_days`      INT           COMMENT '账期天数',
  `payment_due_date`       DATE          COMMENT '应付款日期',
  `payment_status`         TINYINT       DEFAULT 1 COMMENT '付款状态:1-未付款 2-部分付款 3-已付款',
  `paid_amount`            DECIMAL(18,2) DEFAULT 0 COMMENT '已付金额',

  `platform_order_id`      BIGINT        COMMENT '数据中心订单ID',
  `platform_order_no`      VARCHAR(50)   COMMENT '数据中心订单号',

  `buyer_message`          VARCHAR(500)  COMMENT '买家留言',
  `remark`                 VARCHAR(500),
  `create_time`            DATETIME      DEFAULT CURRENT_TIMESTAMP,
  `update_time`            DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by`              VARCHAR(50),
  `update_by`              VARCHAR(50),
  `is_deleted`             TINYINT       DEFAULT 0,

  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  INDEX `idx_distributor_id` (`distributor_id`),
  INDEX `idx_order_status` (`order_status`),
  INDEX `idx_order_date` (`order_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分销订单表';

-- ============================================================
-- 四、分销订单明细表
-- ============================================================
CREATE TABLE IF NOT EXISTS `dist_order_detail` (
  `id`              BIGINT        NOT NULL AUTO_INCREMENT,
  `order_id`        BIGINT        NOT NULL COMMENT '订单ID',
  `order_no`        VARCHAR(50)   NOT NULL COMMENT '订单号',
  `line_no`         INT           NOT NULL COMMENT '行号',

  `product_id`      BIGINT        NULL COMMENT '商品ID(关联系统商品，可为空)',
  `product_code`    VARCHAR(50)   NOT NULL COMMENT '商品编码',
  `product_name`    VARCHAR(200)  COMMENT '商品名称',
  `specification`   VARCHAR(200)  COMMENT '规格',
  `unit`            VARCHAR(20)   COMMENT '单位',

  `order_qty`       INT           NOT NULL COMMENT '订单数量',
  `delivered_qty`   INT           DEFAULT 0 COMMENT '已发货数量',
  `unit_price`      DECIMAL(10,2) NOT NULL COMMENT '单价',
  `amount`          DECIMAL(12,2) NOT NULL COMMENT '金额',
  `discount_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '优惠金额',

  `remark`          VARCHAR(500),
  `create_time`     DATETIME      DEFAULT CURRENT_TIMESTAMP,
  `update_time`     DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (`id`),
  INDEX `idx_order_id` (`order_id`),
  INDEX `idx_order_no` (`order_no`),
  INDEX `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分销订单明细表';

-- ============================================================
-- 五、应收账款表
-- ============================================================
CREATE TABLE IF NOT EXISTS `dist_account_receivable` (
  `id`                 BIGINT        NOT NULL AUTO_INCREMENT,
  `receivable_no`      VARCHAR(50)   NOT NULL COMMENT '应收单号',

  `distributor_id`     BIGINT        NOT NULL COMMENT '分销商ID',
  `distributor_code`   VARCHAR(50)   NOT NULL COMMENT '分销商编码',
  `distributor_name`   VARCHAR(200)  COMMENT '分销商名称',

  `receivable_type`    TINYINT       NOT NULL DEFAULT 1 COMMENT '类型:1-销货应收 2-退货应付',
  `source_order_id`    BIGINT        COMMENT '来源订单ID',
  `source_order_no`    VARCHAR(50)   COMMENT '来源订单号',

  `receivable_amount`  DECIMAL(18,2) NOT NULL COMMENT '应收金额',
  `received_amount`    DECIMAL(18,2) DEFAULT 0 COMMENT '已收金额',
  `remain_amount`      DECIMAL(18,2) COMMENT '剩余金额',

  `receivable_date`    DATE          NOT NULL COMMENT '应收日期',
  `due_date`           DATE          NOT NULL COMMENT '应收到期日',

  `status`             TINYINT       DEFAULT 1 COMMENT '状态:1-未收款 2-部分收款 3-已收款 4-逾期',

  `remark`             VARCHAR(500),
  `create_time`        DATETIME      DEFAULT CURRENT_TIMESTAMP,
  `update_time`        DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by`          VARCHAR(50),

  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_receivable_no` (`receivable_no`),
  INDEX `idx_distributor_id` (`distributor_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_due_date` (`due_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='应收账款表';

-- ============================================================
-- 六、收款记录表
-- ============================================================
CREATE TABLE IF NOT EXISTS `dist_payment_record` (
  `id`              BIGINT        NOT NULL AUTO_INCREMENT,
  `payment_no`      VARCHAR(50)   NOT NULL COMMENT '收款单号',

  `distributor_id`  BIGINT        NOT NULL COMMENT '分销商ID',
  `distributor_code`VARCHAR(50)   NOT NULL COMMENT '分销商编码',
  `distributor_name`VARCHAR(200)  COMMENT '分销商名称',

  `payment_amount`  DECIMAL(18,2) NOT NULL COMMENT '收款金额',
  `payment_date`    DATE          NOT NULL COMMENT '收款日期',
  `payment_method`  TINYINT       COMMENT '付款方式:1-银行转账 2-现金 3-承兑汇票',

  `receivable_ids`  VARCHAR(500)  COMMENT '核销的应收账款ID(逗号分隔)',
  `bank_name`       VARCHAR(200)  COMMENT '收款银行',
  `bank_account`    VARCHAR(100)  COMMENT '收款账号',
  `transaction_no`  VARCHAR(100)  COMMENT '交易流水号',

  `remark`          VARCHAR(500),
  `create_time`     DATETIME      DEFAULT CURRENT_TIMESTAMP,
  `create_by`       VARCHAR(50),

  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_payment_no` (`payment_no`),
  INDEX `idx_distributor_id` (`distributor_id`),
  INDEX `idx_payment_date` (`payment_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收款记录表';

-- ============================================================
-- 七、测试数据
-- ============================================================

-- 插入测试分销商（密码是 dist123456 的BCrypt hash）
INSERT IGNORE INTO `dist_distributor`
  (`distributor_code`,`distributor_name`,`distributor_type`,`contact_person`,`contact_phone`,
   `province`,`city`,`district`,`address`,
   `credit_limit`,`available_credit`,`payment_term`,`payment_term_days`,`price_level`,
   `username`,`password`,`status`)
VALUES
  ('DIST001','北京荣盛批发商','1','张经理','13800138001','北京市','北京市','朝阳区','朝阳区望京街88号',
   200000,200000,2,30,1,'dist001','$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.',1),
  ('DIST002','上海鑫诚代理商','2','李总','13800138002','上海市','上海市','浦东新区','浦东新区陆家嘴100号',
   100000,100000,2,30,2,'dist002','$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.',1),
  ('DIST003','广州天然零售商','3','王老板','13800138003','广东省','广州市','天河区','天河区珠江新城88号',
   50000,50000,1,15,3,'dist003','$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.',1);

SELECT '=== B端分销系统数据库初始化完成 ===' AS msg;
SELECT '分销商数量:' AS label, COUNT(*) AS cnt FROM dist_distributor;

-- ============================================================
-- 兼容修复：如果表已存在，修改 product_id 允许为 NULL
-- ============================================================
-- 修复测试分销商密码 hash（dist123456 的正确BCrypt hash）
-- 注：如果已执行过旧SQL，需要手动在IDEA中运行此UPDATE
UPDATE `dist_distributor`
SET `password` = '$2a$10$slYQmyNdgTY18LGdwbWKHeZiP5pQRfVN5MFpzNv3vQ1ZnKNVX9Y5i'
WHERE `distributor_code` IN ('DIST001','DIST002','DIST003');

ALTER TABLE `dist_order_detail` MODIFY COLUMN `product_id` BIGINT NULL COMMENT '商品ID(关联系统商品，可为空)';
