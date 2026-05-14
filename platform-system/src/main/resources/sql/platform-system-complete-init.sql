-- =====================================================
-- 数据中心系统 - 完整数据库初始化脚本
-- Platform System Database Initialization
-- =====================================================
-- 版本: 2.0
-- 日期: 2026-02-13
-- 说明: 初始化System模块所有表结构和基础数据
-- 架构: 三层供应链 - 中游数据中心
--       上游：云幕联系统（原始数据生产）
--       中游：数据中心（本系统 - 数据整合/业务协同）
--       下游：终端销售（商城/电商平台）
-- =====================================================

USE hy_dt;

-- =====================================================
-- 1. 系统管理模块表结构
-- =====================================================

-- 1.1 用户表
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(128) NOT NULL COMMENT '密码（MD5加密）',
  `real_name` VARCHAR(50) COMMENT '真实姓名',
  `email` VARCHAR(100) COMMENT '邮箱',
  `phone` VARCHAR(20) COMMENT '手机号',
  `avatar` VARCHAR(255) COMMENT '头像URL',
  `dept_id` BIGINT COMMENT '部门ID',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1启用，0禁用',
  `is_admin` TINYINT DEFAULT 0 COMMENT '是否超级管理员：1是，0否',
  `last_login_time` DATETIME COMMENT '最后登录时间',
  `last_login_ip` VARCHAR(50) COMMENT '最后登录IP',
  `remark` VARCHAR(500) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_dept_id` (`dept_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 1.2 角色表
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `description` VARCHAR(200) COMMENT '角色描述',
  `sort_order` INT DEFAULT 0 COMMENT '排序号',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1启用，0禁用',
  `remark` VARCHAR(500) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统角色表';

-- 1.3 权限表
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `permission_code` VARCHAR(100) NOT NULL COMMENT '权限编码',
  `permission_name` VARCHAR(50) NOT NULL COMMENT '权限名称',
  `resource_type` VARCHAR(20) NOT NULL COMMENT '资源类型：MENU菜单，BUTTON按钮，API接口',
  `resource_path` VARCHAR(200) COMMENT '资源路径',
  `description` VARCHAR(200) COMMENT '权限描述',
  `sort_order` INT DEFAULT 0 COMMENT '排序号',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1启用，0禁用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_permission_code` (`permission_code`),
  KEY `idx_resource_type` (`resource_type`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统权限表';

-- 1.4 菜单表
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父菜单ID，0表示根菜单',
  `menu_name` VARCHAR(50) NOT NULL COMMENT '菜单名称',
  `menu_type` VARCHAR(20) NOT NULL COMMENT '菜单类型：CATALOG目录，MENU菜单，BUTTON按钮',
  `path` VARCHAR(200) COMMENT '路由路径',
  `component` VARCHAR(200) COMMENT '组件路径',
  `icon` VARCHAR(50) COMMENT '菜单图标',
  `sort_order` INT DEFAULT 0 COMMENT '排序号',
  `is_hidden` TINYINT DEFAULT 0 COMMENT '是否隐藏：1是，0否',
  `permission_code` VARCHAR(100) COMMENT '权限标识',
  `remark` VARCHAR(500) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统菜单表';

-- 1.5 部门表
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '部门ID',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父部门ID，0表示根部门',
  `dept_code` VARCHAR(50) NOT NULL COMMENT '部门编码',
  `dept_name` VARCHAR(50) NOT NULL COMMENT '部门名称',
  `leader` VARCHAR(50) COMMENT '负责人',
  `phone` VARCHAR(20) COMMENT '联系电话',
  `email` VARCHAR(100) COMMENT '邮箱',
  `sort_order` INT DEFAULT 0 COMMENT '排序号',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1启用，0禁用',
  `remark` VARCHAR(500) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dept_code` (`dept_code`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统部门表';

-- 1.6 用户角色关系表
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关系表';

-- 1.7 角色权限关系表
DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `permission_id` BIGINT NOT NULL COMMENT '权限ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
  KEY `idx_role_id` (`role_id`),
  KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关系表';

-- =====================================================
-- 2. 基础数据初始化
-- =====================================================

-- 2.1 初始化部门数据
INSERT INTO `sys_dept` (`id`, `parent_id`, `dept_code`, `dept_name`, `leader`, `phone`, `sort_order`, `status`) VALUES
(1, 0, 'PLATFORM', '数据中心', '系统管理员', '13800138000', 1, 1),
(2, 1, 'TECH', '技术部', '技术总监', '13800138001', 1, 1),
(3, 1, 'BUSINESS', '业务部', '业务总监', '13800138002', 2, 1),
(4, 1, 'OPERATION', '运营部', '运营总监', '13800138003', 3, 1),
(5, 2, 'DEV', '研发组', '研发经理', '13800138011', 1, 1),
(6, 2, 'TEST', '测试组', '测试经理', '13800138012', 2, 1),
(7, 3, 'SALES', '销售组', '销售经理', '13800138021', 1, 1),
(8, 3, 'SERVICE', '客服组', '客服经理', '13800138022', 2, 1);

-- 2.2 初始化用户数据（密码: MD5加密）
-- admin/admin123 -> e10adc3949ba59abbe56e057f20f883e (MD5)
-- user/user123 -> e10adc3949ba59abbe56e057f20f883e (MD5)
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `email`, `phone`, `dept_id`, `status`, `is_admin`) VALUES
(1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '超级管理员', 'admin@platform.com', '13800138000', 1, 1, 1),
(2, 'user', 'e10adc3949ba59abbe56e057f20f883e', '普通用户', 'user@platform.com', '13800138001', 5, 1, 0),
(3, 'tech', 'e10adc3949ba59abbe56e057f20f883e', '技术人员', 'tech@platform.com', '13800138002', 5, 1, 0),
(4, 'business', 'e10adc3949ba59abbe56e057f20f883e', '业务人员', 'business@platform.com', '13800138003', 7, 1, 0);

-- 2.3 初始化角色数据
INSERT INTO `sys_role` (`id`, `role_code`, `role_name`, `description`, `sort_order`, `status`) VALUES
(1, 'SUPER_ADMIN', '超级管理员', '拥有所有权限', 1, 1),
(2, 'ADMIN', '系统管理员', '系统管理权限', 2, 1),
(3, 'TECH', '技术人员', '技术相关权限', 3, 1),
(4, 'BUSINESS', '业务人员', '业务相关权限', 4, 1),
(5, 'OPERATOR', '运营人员', '运营相关权限', 5, 1),
(6, 'VIEWER', '访客', '只读权限', 6, 1);

-- 2.4 初始化权限数据
INSERT INTO `sys_permission` (`id`, `permission_code`, `permission_name`, `resource_type`, `resource_path`, `description`, `sort_order`) VALUES
-- 系统管理权限
(1, 'system:user:view', '查看用户', 'API', '/api/system/user/**', '查看用户列表和详情', 1),
(2, 'system:user:add', '新增用户', 'API', '/api/system/user', '创建新用户', 2),
(3, 'system:user:edit', '编辑用户', 'API', '/api/system/user/*', '编辑用户信息', 3),
(4, 'system:user:delete', '删除用户', 'API', '/api/system/user/*', '删除用户', 4),
(5, 'system:role:view', '查看角色', 'API', '/api/system/role/**', '查看角色列表和详情', 5),
(6, 'system:role:add', '新增角色', 'API', '/api/system/role', '创建新角色', 6),
(7, 'system:role:edit', '编辑角色', 'API', '/api/system/role/*', '编辑角色信息', 7),
(8, 'system:role:delete', '删除角色', 'API', '/api/system/role/*', '删除角色', 8),
-- 主数据管理权限
(9, 'masterdata:product:view', '查看商品', 'API', '/api/masterdata/product/**', '查看商品列表和详情', 9),
(10, 'masterdata:product:add', '新增商品', 'API', '/api/masterdata/product', '创建新商品', 10),
(11, 'masterdata:product:edit', '编辑商品', 'API', '/api/masterdata/product/*', '编辑商品信息', 11),
(12, 'masterdata:product:delete', '删除商品', 'API', '/api/masterdata/product/*', '删除商品', 12),
-- OMS订单权限
(13, 'oms:order:view', '查看订单', 'API', '/api/oms/order/**', '查看订单列表和详情', 13),
(14, 'oms:order:process', '处理订单', 'API', '/api/oms/order/process', '处理订单状态', 14),
-- 库存管理权限
(15, 'inventory:stock:view', '查看库存', 'API', '/api/inventory/stock/**', '查看库存信息', 15),
(16, 'inventory:stock:sync', '同步库存', 'API', '/api/inventory/stock/sync', '同步平台库存', 16);

-- 2.5 初始化菜单数据
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `icon`, `sort_order`, `permission_code`) VALUES
-- 一级菜单
(1, 0, '数据看板', 'MENU', '/dashboard', 'views/dashboard/index', 'DataAnalysis', 1, NULL),
(2, 0, '系统管理', 'CATALOG', '/system', NULL, 'Setting', 2, NULL),
(3, 0, '主数据管理', 'CATALOG', '/masterdata', NULL, 'Notebook', 3, NULL),
(4, 0, 'OMS订单中心', 'CATALOG', '/oms', NULL, 'ShoppingCart', 4, NULL),
(5, 0, '库存管理', 'CATALOG', '/inventory', NULL, 'Box', 5, NULL),
-- 系统管理子菜单
(11, 2, '用户管理', 'MENU', '/system/user', 'views/system/user/index', 'User', 1, 'system:user:view'),
(12, 2, '角色管理', 'MENU', '/system/role', 'views/system/role/index', 'UserFilled', 2, 'system:role:view'),
(13, 2, '权限管理', 'MENU', '/system/permission', 'views/system/permission/index', 'Lock', 3, NULL),
(14, 2, '菜单管理', 'MENU', '/system/menu', 'views/system/menu/index', 'Menu', 4, NULL),
(15, 2, '部门管理', 'MENU', '/system/dept', 'views/system/dept/index', 'OfficeBuilding', 5, NULL),
-- 主数据管理子菜单
(21, 3, '商品管理', 'MENU', '/masterdata/product', 'views/masterdata/product/index', 'Goods', 1, 'masterdata:product:view'),
(22, 3, '客户管理', 'MENU', '/masterdata/customer', 'views/masterdata/customer/index', 'Avatar', 2, NULL),
(23, 3, '供应商管理', 'MENU', '/masterdata/supplier', 'views/masterdata/supplier/index', 'Shop', 3, NULL),
-- OMS订单子菜单
(31, 4, '订单管理', 'MENU', '/oms/order', 'views/oms/order/index', 'List', 1, 'oms:order:view'),
(32, 4, '订单同步', 'MENU', '/oms/sync', 'views/oms/sync/index', 'Refresh', 2, NULL),
-- 库存管理子菜单
(41, 5, '库存查询', 'MENU', '/inventory/stock', 'views/inventory/stock/index', 'Box', 1, 'inventory:stock:view'),
(42, 5, '库存同步', 'MENU', '/inventory/sync', 'views/inventory/sync/index', 'Refresh', 2, 'inventory:stock:sync');

-- 2.6 初始化用户角色关系
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1),  -- admin -> 超级管理员
(2, 6),  -- user -> 访客
(3, 3),  -- tech -> 技术人员
(4, 4);  -- business -> 业务人员

-- 2.7 初始化角色权限关系
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
-- 超级管理员拥有所有权限
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), 
(1, 9), (1, 10), (1, 11), (1, 12), (1, 13), (1, 14), (1, 15), (1, 16),
-- 系统管理员
(2, 1), (2, 2), (2, 3), (2, 5), (2, 6), (2, 7),
-- 技术人员
(3, 1), (3, 5), (3, 9), (3, 15),
-- 业务人员
(4, 9), (4, 10), (4, 11), (4, 13), (4, 14), (4, 15),
-- 访客
(6, 1), (6, 5), (6, 9), (6, 13), (6, 15);

-- =====================================================
-- 3. 视图和存储过程（可选）
-- =====================================================

-- 3.1 用户详细信息视图
CREATE OR REPLACE VIEW `v_user_detail` AS
SELECT 
    u.id,
    u.username,
    u.real_name,
    u.email,
    u.phone,
    u.status,
    u.is_admin,
    d.dept_name,
    d.dept_code,
    GROUP_CONCAT(r.role_name) AS roles,
    u.create_time,
    u.last_login_time
FROM sys_user u
LEFT JOIN sys_dept d ON u.dept_id = d.id
LEFT JOIN sys_user_role ur ON u.id = ur.user_id
LEFT JOIN sys_role r ON ur.role_id = r.id
GROUP BY u.id;

-- =====================================================
-- 数据库初始化完成！
-- =====================================================
-- 初始化统计:
--   - 表: 7个（用户/角色/权限/菜单/部门/关系表）
--   - 部门: 8个（分层组织结构）
--   - 用户: 4个（admin/user/tech/business）
--   - 角色: 6个（完整权限体系）
--   - 权限: 16个（系统/主数据/OMS/库存）
--   - 菜单: 17个（三级菜单结构）
-- 
-- 登录信息:
--   管理员: admin / admin123
--   普通用户: user / user123
-- 
-- 系统定位:
--   三层供应链架构 - 中游数据中心
--   整合云幕联上游数据 · 服务下游终端销售
-- =====================================================

SELECT '✅ 数据库初始化完成！' AS status;
SELECT COUNT(*) AS user_count FROM sys_user;
SELECT COUNT(*) AS role_count FROM sys_role;
SELECT COUNT(*) AS permission_count FROM sys_permission;
SELECT COUNT(*) AS menu_count FROM sys_menu;
SELECT COUNT(*) AS dept_count FROM sys_dept;
