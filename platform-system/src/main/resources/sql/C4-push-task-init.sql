-- ============================================================
-- C4: Targeted Coupon Push Task System
-- Database: hy_dt
-- Tables: push_task, push_record
-- ============================================================

USE hy_dt;

-- ------------------------------------------------------------
-- Table: push_task  (推送任务主表)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `push_task` (
  `id`               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_no`          VARCHAR(32)  NOT NULL COMMENT '任务编号 PT-yyyyMMdd-xxx',
  `task_name`        VARCHAR(100) NOT NULL COMMENT '任务名称',
  `task_type`        VARCHAR(20)  NOT NULL DEFAULT 'COUPON' COMMENT '任务类型: COUPON定向发券 POINTS积分赠送',
  `segment_id`       BIGINT       DEFAULT NULL COMMENT '目标分群ID (NULL=全体)',
  `segment_name`     VARCHAR(100) DEFAULT NULL COMMENT '分群名称（冗余）',
  `coupon_id`        BIGINT       DEFAULT NULL COMMENT '关联优惠券模板ID',
  `coupon_name`      VARCHAR(100) DEFAULT NULL COMMENT '优惠券名称（冗余）',
  `points_amount`    INT          DEFAULT 0 COMMENT '积分赠送数量（task_type=POINTS时有效）',
  `target_count`     INT          DEFAULT 0 COMMENT '目标人数（计划）',
  `sent_count`       INT          DEFAULT 0 COMMENT '已发送人数',
  `success_count`    INT          DEFAULT 0 COMMENT '成功人数',
  `fail_count`       INT          DEFAULT 0 COMMENT '失败人数',
  `status`           VARCHAR(20)  NOT NULL DEFAULT 'DRAFT' COMMENT '状态: DRAFT草稿 PENDING待执行 RUNNING执行中 DONE完成 FAILED失败 CANCELLED已取消',
  `schedule_type`    VARCHAR(20)  NOT NULL DEFAULT 'IMMEDIATE' COMMENT '执行方式: IMMEDIATE立即 SCHEDULED定时',
  `scheduled_time`   DATETIME     DEFAULT NULL COMMENT '定时执行时间',
  `start_time`       DATETIME     DEFAULT NULL COMMENT '实际开始时间',
  `end_time`         DATETIME     DEFAULT NULL COMMENT '实际结束时间',
  `error_msg`        VARCHAR(500) DEFAULT NULL COMMENT '错误信息',
  `remark`           VARCHAR(300) DEFAULT NULL COMMENT '备注',
  `create_by`        VARCHAR(50)  DEFAULT NULL COMMENT '创建人',
  `create_time`      DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_no` (`task_no`),
  KEY `idx_segment_id` (`segment_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='C4 定向推送任务';


-- ------------------------------------------------------------
-- Table: push_record  (推送明细记录)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `push_record` (
  `id`            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_id`       BIGINT      NOT NULL COMMENT '关联任务ID',
  `task_no`       VARCHAR(32) NOT NULL COMMENT '任务编号（冗余）',
  `member_id`     BIGINT      NOT NULL COMMENT '会员ID',
  `member_name`   VARCHAR(50) DEFAULT NULL COMMENT '会员姓名（冗余）',
  `member_phone`  VARCHAR(20) DEFAULT NULL COMMENT '手机号（冗余）',
  `task_type`     VARCHAR(20) NOT NULL DEFAULT 'COUPON' COMMENT '任务类型',
  `coupon_id`     BIGINT      DEFAULT NULL COMMENT '优惠券模板ID',
  `receive_code`  VARCHAR(64) DEFAULT NULL COMMENT '领取记录编号',
  `points_amount` INT         DEFAULT 0 COMMENT '积分数量',
  `status`        VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING待处理 SUCCESS成功 FAIL失败 SKIP跳过（已持有）',
  `fail_reason`   VARCHAR(200) DEFAULT NULL COMMENT '失败原因',
  `process_time`  DATETIME    DEFAULT NULL COMMENT '处理时间',
  `create_time`   DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_member_id` (`member_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='C4 推送明细记录';


-- ------------------------------------------------------------
-- Test Data
-- ------------------------------------------------------------

-- Push Tasks
INSERT INTO `push_task` (`task_no`,`task_name`,`task_type`,`segment_id`,`segment_name`,`coupon_id`,`coupon_name`,`target_count`,`sent_count`,`success_count`,`fail_count`,`status`,`schedule_type`,`start_time`,`end_time`,`remark`,`create_by`) VALUES
('PT-20260420-001', 'VIP Spring Festival Coupon Push', 'COUPON', 1, 'VIP High-Value Members', 1, '100-Off-500 Coupon', 3, 3, 3, 0, 'DONE', 'IMMEDIATE', '2026-04-20 10:00:00', '2026-04-20 10:00:35', 'Spring Festival targeted push', 'admin'),
('PT-20260425-001', 'Growth Member Points Gift', 'POINTS', 2, 'Growth Members 3-Month Active', NULL, NULL, 2, 2, 2, 0, 'DONE', 'IMMEDIATE', '2026-04-25 14:00:00', '2026-04-25 14:00:12', '200 points each', 'admin'),
('PT-20260501-001', 'Labour Day All-Member Discount', 'COUPON', NULL, 'All Members', 2, '20% Off Coupon', 5, 5, 4, 1, 'DONE', 'IMMEDIATE', '2026-05-01 09:00:00', '2026-05-01 09:01:20', 'Labour Day promotion', 'admin'),
('PT-20260510-001', 'Mother Day Premium Push', 'COUPON', 3, 'Female Premium Members', 1, '100-Off-500 Coupon', 50, 0, 0, 0, 'DRAFT', 'SCHEDULED', NULL, NULL, 'Scheduled for 2026-05-11', 'admin'),
('PT-20260506-001', 'May New Member Welcome Coupon', 'COUPON', NULL, 'New Members May 2026', 3, 'Free Shipping Coupon', 10, 0, 0, 0, 'PENDING', 'IMMEDIATE', NULL, NULL, 'New member welcome pack', 'admin');


-- Push Records for PT-20260420-001
INSERT INTO `push_record` (`task_id`,`task_no`,`member_id`,`member_name`,`member_phone`,`task_type`,`coupon_id`,`receive_code`,`status`,`process_time`) VALUES
(1,'PT-20260420-001',101,'Alice Wang','13800138001','COUPON',1,'RC-20260420-001','SUCCESS','2026-04-20 10:00:10'),
(1,'PT-20260420-001',102,'Bob Chen','13800138002','COUPON',1,'RC-20260420-002','SUCCESS','2026-04-20 10:00:18'),
(1,'PT-20260420-001',103,'Carol Liu','13800138003','COUPON',1,'RC-20260420-003','SUCCESS','2026-04-20 10:00:25');

-- Push Records for PT-20260425-001
INSERT INTO `push_record` (`task_id`,`task_no`,`member_id`,`member_name`,`member_phone`,`task_type`,`points_amount`,`status`,`process_time`) VALUES
(2,'PT-20260425-001',104,'David Zhang','13800138004','POINTS',200,'SUCCESS','2026-04-25 14:00:05'),
(2,'PT-20260425-001',105,'Eva Li','13800138005','POINTS',200,'SUCCESS','2026-04-25 14:00:09');

-- Push Records for PT-20260501-001
INSERT INTO `push_record` (`task_id`,`task_no`,`member_id`,`member_name`,`member_phone`,`task_type`,`coupon_id`,`receive_code`,`status`,`fail_reason`,`process_time`) VALUES
(3,'PT-20260501-001',101,'Alice Wang','13800138001','COUPON',2,'RC-20260501-001','SUCCESS',NULL,'2026-05-01 09:00:10'),
(3,'PT-20260501-001',102,'Bob Chen','13800138002','COUPON',2,'RC-20260501-002','SUCCESS',NULL,'2026-05-01 09:00:20'),
(3,'PT-20260501-001',103,'Carol Liu','13800138003','COUPON',2,'RC-20260501-003','SUCCESS',NULL,'2026-05-01 09:00:30'),
(3,'PT-20260501-001',104,'David Zhang','13800138004','COUPON',2,'RC-20260501-004','SUCCESS',NULL,'2026-05-01 09:00:45'),
(3,'PT-20260501-001',106,'Frank Zhao','13800138006','COUPON',NULL,NULL,'FAIL','Member account frozen',NULL);

-- Verify
SELECT 'push_task count' AS info, COUNT(*) AS cnt FROM push_task
UNION ALL
SELECT 'push_record count', COUNT(*) FROM push_record;
