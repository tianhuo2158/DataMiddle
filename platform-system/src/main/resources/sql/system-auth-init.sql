-- ============================================
-- 后台管理系统 - 用户认证与权限管理模块
-- 数据库初始化SQL
-- Version: 1.0
-- Date: 2026-02-13
-- ============================================

-- ============================================
-- 1. 系统用户表 (sys_user)
-- ============================================
CREATE TABLE IF NOT EXISTS `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名（登录账号）',
    `password` VARCHAR(100) NOT NULL COMMENT '密码（加密存储）',
    `real_name` VARCHAR(50) COMMENT '真实姓名',
    `nickname` VARCHAR(50) COMMENT '昵称',
    `email` VARCHAR(100) COMMENT '邮箱',
    `phone` VARCHAR(20) COMMENT '手机号',
    `avatar` VARCHAR(255) COMMENT '头像URL',
    `gender` TINYINT DEFAULT 0 COMMENT '性别: 0-未知 1-男 2-女',
    `dept_id` BIGINT COMMENT '部门ID',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `is_admin` TINYINT DEFAULT 0 COMMENT '是否超级管理员: 0-否 1-是',
    `last_login_time` DATETIME COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) COMMENT '最后登录IP',
    `create_time` DATETIME NOT NULL COMMENT '创建时间',
    `update_time` DATETIME NOT NULL COMMENT '更新时间',
    `create_by` VARCHAR(50) COMMENT '创建人',
    `update_by` VARCHAR(50) COMMENT '更新人',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-否 1-是',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_dept_id` (`dept_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- ============================================
-- 2. 角色表 (sys_role)
-- ============================================
CREATE TABLE IF NOT EXISTS `sys_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码（唯一）',
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `description` VARCHAR(200) COMMENT '角色描述',
    `sort_order` INT DEFAULT 0 COMMENT '排序号',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `create_time` DATETIME NOT NULL COMMENT '创建时间',
    `update_time` DATETIME NOT NULL COMMENT '更新时间',
    `create_by` VARCHAR(50) COMMENT '创建人',
    `update_by` VARCHAR(50) COMMENT '更新人',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-否 1-是',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ============================================
-- 3. 权限表 (sys_permission)
-- ============================================
CREATE TABLE IF NOT EXISTS `sys_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `permission_code` VARCHAR(100) NOT NULL COMMENT '权限编码（唯一，如: user:create）',
    `permission_name` VARCHAR(50) NOT NULL COMMENT '权限名称',
    `resource_type` VARCHAR(20) NOT NULL COMMENT '资源类型: menu-菜单 button-按钮 api-接口',
    `url` VARCHAR(200) COMMENT 'API路径（resource_type=api时必填）',
    `method` VARCHAR(10) COMMENT 'HTTP方法（GET/POST/PUT/DELETE）',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父权限ID（0表示顶级）',
    `sort_order` INT DEFAULT 0 COMMENT '排序号',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `create_time` DATETIME NOT NULL COMMENT '创建时间',
    `update_time` DATETIME NOT NULL COMMENT '更新时间',
    `create_by` VARCHAR(50) COMMENT '创建人',
    `update_by` VARCHAR(50) COMMENT '更新人',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-否 1-是',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_permission_code` (`permission_code`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- ============================================
-- 4. 菜单表 (sys_menu)
-- ============================================
CREATE TABLE IF NOT EXISTS `sys_menu` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `menu_code` VARCHAR(50) NOT NULL COMMENT '菜单编码（唯一）',
    `menu_name` VARCHAR(50) NOT NULL COMMENT '菜单名称',
    `menu_type` TINYINT NOT NULL COMMENT '菜单类型: 1-目录 2-菜单 3-按钮',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父菜单ID（0表示顶级）',
    `path` VARCHAR(200) COMMENT '路由路径',
    `component` VARCHAR(200) COMMENT '组件路径',
    `icon` VARCHAR(50) COMMENT '菜单图标',
    `sort_order` INT DEFAULT 0 COMMENT '排序号',
    `visible` TINYINT DEFAULT 1 COMMENT '是否可见: 0-隐藏 1-显示',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `permission_id` BIGINT COMMENT '关联的权限ID',
    `create_time` DATETIME NOT NULL COMMENT '创建时间',
    `update_time` DATETIME NOT NULL COMMENT '更新时间',
    `create_by` VARCHAR(50) COMMENT '创建人',
    `update_by` VARCHAR(50) COMMENT '更新人',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-否 1-是',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_menu_code` (`menu_code`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- ============================================
-- 5. 部门表 (sys_dept)
-- ============================================
CREATE TABLE IF NOT EXISTS `sys_dept` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `dept_code` VARCHAR(50) NOT NULL COMMENT '部门编码（唯一）',
    `dept_name` VARCHAR(50) NOT NULL COMMENT '部门名称',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父部门ID（0表示顶级）',
    `leader` VARCHAR(50) COMMENT '部门负责人',
    `phone` VARCHAR(20) COMMENT '联系电话',
    `email` VARCHAR(100) COMMENT '邮箱',
    `sort_order` INT DEFAULT 0 COMMENT '排序号',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `create_time` DATETIME NOT NULL COMMENT '创建时间',
    `update_time` DATETIME NOT NULL COMMENT '更新时间',
    `create_by` VARCHAR(50) COMMENT '创建人',
    `update_by` VARCHAR(50) COMMENT '更新人',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-否 1-是',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_dept_code` (`dept_code`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- ============================================
-- 6. 用户角色关联表 (sys_user_role)
-- ============================================
CREATE TABLE IF NOT EXISTS `sys_user_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `create_time` DATETIME NOT NULL COMMENT '创建时间',
    `create_by` VARCHAR(50) COMMENT '创建人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ============================================
-- 7. 角色权限关联表 (sys_role_permission)
-- ============================================
CREATE TABLE IF NOT EXISTS `sys_role_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT NOT NULL COMMENT '权限ID',
    `create_time` DATETIME NOT NULL COMMENT '创建时间',
    `create_by` VARCHAR(50) COMMENT '创建人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- ============================================
-- 初始化数据
-- ============================================

-- 1. 初始化超级管理员用户
-- 密码: admin123（MD5加密）
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `nickname`, `email`, `phone`, `gender`, `status`, `is_admin`, `create_time`, `update_time`, `create_by`, `update_by`)
VALUES 
(1, 'admin', '0192023a7bbd73250516f069df18b500', '超级管理员', 'Admin', 'admin@platform.com', '13800138000', 1, 1, 1, NOW(), NOW(), 'system', 'system'),
(2, 'test', '0192023a7bbd73250516f069df18b500', '测试用户', 'Test', 'test@platform.com', '13900139000', 1, 1, 0, NOW(), NOW(), 'system', 'system');

-- 2. 初始化角色
INSERT INTO `sys_role` (`id`, `role_code`, `role_name`, `description`, `sort_order`, `status`, `create_time`, `update_time`, `create_by`, `update_by`)
VALUES 
(1, 'SUPER_ADMIN', '超级管理员', '拥有所有权限', 1, 1, NOW(), NOW(), 'system', 'system'),
(2, 'ADMIN', '系统管理员', '系统管理权限', 2, 1, NOW(), NOW(), 'system', 'system'),
(3, 'WAREHOUSE_MANAGER', '仓库管理员', '库存和仓储管理权限', 3, 1, NOW(), NOW(), 'system', 'system'),
(4, 'PURCHASE_MANAGER', '采购经理', '采购管理权限', 4, 1, NOW(), NOW(), 'system', 'system'),
(5, 'SALES_MANAGER', '销售经理', '销售管理权限', 5, 1, NOW(), NOW(), 'system', 'system'),
(6, 'PRODUCTION_MANAGER', '生产经理', '生产管理权限', 6, 1, NOW(), NOW(), 'system', 'system'),
(7, 'FINANCE_MANAGER', '财务经理', '财务管理权限', 7, 1, NOW(), NOW(), 'system', 'system'),
(8, 'OPERATOR', '操作员', '基础操作权限', 8, 1, NOW(), NOW(), 'system', 'system');

-- 3. 初始化部门
INSERT INTO `sys_dept` (`id`, `dept_code`, `dept_name`, `parent_id`, `leader`, `phone`, `sort_order`, `status`, `create_time`, `update_time`, `create_by`, `update_by`)
VALUES 
(1, 'HEAD_OFFICE', '总公司', 0, '张总', '13800138000', 1, 1, NOW(), NOW(), 'system', 'system'),
(2, 'TECH_DEPT', '技术部', 1, '李经理', '13800138001', 2, 1, NOW(), NOW(), 'system', 'system'),
(3, 'WAREHOUSE_DEPT', '仓储部', 1, '王经理', '13800138002', 3, 1, NOW(), NOW(), 'system', 'system'),
(4, 'PURCHASE_DEPT', '采购部', 1, '赵经理', '13800138003', 4, 1, NOW(), NOW(), 'system', 'system'),
(5, 'SALES_DEPT', '销售部', 1, '刘经理', '13800138004', 5, 1, NOW(), NOW(), 'system', 'system'),
(6, 'PRODUCTION_DEPT', '生产部', 1, '孙经理', '13800138005', 6, 1, NOW(), NOW(), 'system', 'system'),
(7, 'FINANCE_DEPT', '财务部', 1, '周经理', '13800138006', 7, 1, NOW(), NOW(), 'system', 'system'),
(8, 'QUALITY_DEPT', '质量部', 1, '吴经理', '13800138007', 8, 1, NOW(), NOW(), 'system', 'system');

-- 4. 初始化权限（核心功能模块）
INSERT INTO `sys_permission` (`id`, `permission_code`, `permission_name`, `resource_type`, `url`, `method`, `parent_id`, `sort_order`, `status`, `create_time`, `update_time`, `create_by`, `update_by`)
VALUES 
-- 系统管理
(1, 'system:manage', '系统管理', 'menu', NULL, NULL, 0, 1, 1, NOW(), NOW(), 'system', 'system'),
(2, 'system:user:view', '用户查询', 'api', '/api/system/user/*', 'GET', 1, 2, 1, NOW(), NOW(), 'system', 'system'),
(3, 'system:user:create', '用户创建', 'api', '/api/system/user', 'POST', 1, 3, 1, NOW(), NOW(), 'system', 'system'),
(4, 'system:user:update', '用户更新', 'api', '/api/system/user', 'PUT', 1, 4, 1, NOW(), NOW(), 'system', 'system'),
(5, 'system:user:delete', '用户删除', 'api', '/api/system/user/*', 'DELETE', 1, 5, 1, NOW(), NOW(), 'system', 'system'),
(6, 'system:role:view', '角色查询', 'api', '/api/system/role/*', 'GET', 1, 6, 1, NOW(), NOW(), 'system', 'system'),
(7, 'system:role:create', '角色创建', 'api', '/api/system/role', 'POST', 1, 7, 1, NOW(), NOW(), 'system', 'system'),
(8, 'system:role:update', '角色更新', 'api', '/api/system/role', 'PUT', 1, 8, 1, NOW(), NOW(), 'system', 'system'),
(9, 'system:role:delete', '角色删除', 'api', '/api/system/role/*', 'DELETE', 1, 9, 1, NOW(), NOW(), 'system', 'system'),

-- 库存管理
(100, 'inventory:manage', '库存管理', 'menu', NULL, NULL, 0, 100, 1, NOW(), NOW(), 'system', 'system'),
(101, 'inventory:stock:view', '库存查询', 'api', '/api/inventory/stock/*', 'GET', 100, 101, 1, NOW(), NOW(), 'system', 'system'),
(102, 'inventory:stock:update', '库存调整', 'api', '/api/inventory/stock/*', 'PUT', 100, 102, 1, NOW(), NOW(), 'system', 'system'),
(103, 'inventory:check:manage', '库存盘点', 'api', '/api/inventory/check/*', 'POST', 100, 103, 1, NOW(), NOW(), 'system', 'system'),

-- 采购管理
(200, 'purchase:manage', '采购管理', 'menu', NULL, NULL, 0, 200, 1, NOW(), NOW(), 'system', 'system'),
(201, 'purchase:order:view', '采购单查询', 'api', '/api/purchase/order/*', 'GET', 200, 201, 1, NOW(), NOW(), 'system', 'system'),
(202, 'purchase:order:create', '采购单创建', 'api', '/api/purchase/order', 'POST', 200, 202, 1, NOW(), NOW(), 'system', 'system'),

-- 销售管理
(300, 'sales:manage', '销售管理', 'menu', NULL, NULL, 0, 300, 1, NOW(), NOW(), 'system', 'system'),
(301, 'sales:order:view', '销售单查询', 'api', '/api/sales/order/*', 'GET', 300, 301, 1, NOW(), NOW(), 'system', 'system'),
(302, 'sales:order:create', '销售单创建', 'api', '/api/sales/order', 'POST', 300, 302, 1, NOW(), NOW(), 'system', 'system');

-- 5. 初始化菜单（顶级菜单 + 常用菜单）
INSERT INTO `sys_menu` (`id`, `menu_code`, `menu_name`, `menu_type`, `parent_id`, `path`, `component`, `icon`, `sort_order`, `visible`, `status`, `permission_id`, `create_time`, `update_time`, `create_by`, `update_by`)
VALUES 
-- 一级菜单
(1, 'SYSTEM', '系统管理', 1, 0, '/system', NULL, 'setting', 1, 1, 1, 1, NOW(), NOW(), 'system', 'system'),
(2, 'INVENTORY', '库存管理', 1, 0, '/inventory', NULL, 'inbox', 2, 1, 1, 100, NOW(), NOW(), 'system', 'system'),
(3, 'PURCHASE', '采购管理', 1, 0, '/purchase', NULL, 'shopping-cart', 3, 1, 1, 200, NOW(), NOW(), 'system', 'system'),
(4, 'SALES', '销售管理', 1, 0, '/sales', NULL, 'dollar', 4, 1, 1, 300, NOW(), NOW(), 'system', 'system'),

-- 系统管理子菜单
(101, 'USER_MANAGE', '用户管理', 2, 1, '/system/user', 'system/user/index', 'user', 1, 1, 1, 2, NOW(), NOW(), 'system', 'system'),
(102, 'ROLE_MANAGE', '角色管理', 2, 1, '/system/role', 'system/role/index', 'team', 2, 1, 1, 6, NOW(), NOW(), 'system', 'system'),
(103, 'MENU_MANAGE', '菜单管理', 2, 1, '/system/menu', 'system/menu/index', 'menu', 3, 1, 1, 1, NOW(), NOW(), 'system', 'system'),
(104, 'DEPT_MANAGE', '部门管理', 2, 1, '/system/dept', 'system/dept/index', 'apartment', 4, 1, 1, 1, NOW(), NOW(), 'system', 'system'),

-- 库存管理子菜单
(201, 'STOCK_QUERY', '库存查询', 2, 2, '/inventory/stock', 'inventory/stock/index', 'database', 1, 1, 1, 101, NOW(), NOW(), 'system', 'system'),
(202, 'STOCK_CHECK', '库存盘点', 2, 2, '/inventory/check', 'inventory/check/index', 'audit', 2, 1, 1, 103, NOW(), NOW(), 'system', 'system');

-- 6. 分配用户角色
INSERT INTO `sys_user_role` (`user_id`, `role_id`, `create_time`, `create_by`)
VALUES 
(1, 1, NOW(), 'system'),  -- admin -> 超级管理员
(2, 8, NOW(), 'system');  -- test -> 操作员

-- 7. 分配角色权限（超级管理员拥有所有权限）
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`, `create_time`, `create_by`)
SELECT 1, id, NOW(), 'system' FROM `sys_permission`;  -- 超级管理员获得所有权限

-- 8. 分配仓库管理员权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`, `create_time`, `create_by`)
VALUES 
(3, 100, NOW(), 'system'),
(3, 101, NOW(), 'system'),
(3, 102, NOW(), 'system'),
(3, 103, NOW(), 'system');

-- ============================================
-- 完成提示
-- ============================================
SELECT '==================================================' AS '';
SELECT '系统认证与权限管理模块初始化完成!' AS '';
SELECT '==================================================' AS '';
SELECT '默认管理员账号:' AS '';
SELECT '  用户名: admin' AS '';
SELECT '  密码: admin123' AS '';
SELECT '--------------------------------------------------' AS '';
SELECT '测试账号:' AS '';
SELECT '  用户名: test' AS '';
SELECT '  密码: admin123' AS '';
SELECT '==================================================' AS '';
