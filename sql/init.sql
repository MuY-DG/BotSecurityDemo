-- 创建数据库
CREATE DATABASE IF NOT EXISTS bot_security DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE bot_security;

-- 用户表
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  `status` TINYINT DEFAULT 1 COMMENT '状态:0=禁用,1=正常',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除:0=未删除,1=已删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 角色表
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '角色描述',
  `status` TINYINT DEFAULT 1 COMMENT '状态:0=禁用,1=正常',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除:0=未删除,1=已删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 权限表
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `permission_name` VARCHAR(50) NOT NULL COMMENT '权限名称',
  `permission_code` VARCHAR(100) NOT NULL COMMENT '权限编码',
  `resource_type` VARCHAR(20) DEFAULT NULL COMMENT '资源类型:menu=菜单,button=按钮,api=接口',
  `url` VARCHAR(200) DEFAULT NULL COMMENT 'URL路径',
  `method` VARCHAR(10) DEFAULT NULL COMMENT '请求方法:GET,POST,PUT,DELETE',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父权限ID',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `icon` VARCHAR(100) DEFAULT NULL COMMENT '图标',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '描述',
  `status` TINYINT DEFAULT 1 COMMENT '状态:0=禁用,1=正常',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除:0=未删除,1=已删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_permission_code` (`permission_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 用户角色关联表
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 角色权限关联表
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 初始化数据
-- 插入默认管理员用户 (密码: admin123)
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `email`, `status`) 
VALUES ('admin', '$2a$10$hq6zxi54ZaCwC./9yqkn2e8fpbQlHvF1oH/bYNIoSym0uc6Umhn0W', '系统管理员', 'admin@example.com', 1);

-- 插入测试用户 (密码: user123)
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `email`, `status`) 
VALUES ('user', '$2a$10$br2ehRpS/v4cyCh5yRlob.mhBgcLWKwjm0UJUKtIfdfAN18O/AiH2', '普通用户', 'user@example.com', 1);

-- 插入默认角色
INSERT INTO `sys_role` (`role_name`, `role_code`, `description`, `status`) 
VALUES ('超级管理员', 'ROLE_ADMIN', '系统超级管理员,拥有所有权限', 1);

INSERT INTO `sys_role` (`role_name`, `role_code`, `description`, `status`) 
VALUES ('普通用户', 'ROLE_USER', '普通用户角色', 1);

-- 插入默认权限
INSERT INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `url`, `method`, `parent_id`, `sort_order`) VALUES
('用户管理', 'system:user', 'menu', '/system/user', NULL, 0, 1),
('用户查询', 'system:user:query', 'api', '/api/users/**', 'GET', 1, 1),
('用户新增', 'system:user:add', 'api', '/api/users', 'POST', 1, 2),
('用户修改', 'system:user:edit', 'api', '/api/users/*', 'PUT', 1, 3),
('用户删除', 'system:user:delete', 'api', '/api/users/*', 'DELETE', 1, 4),

('角色管理', 'system:role', 'menu', '/system/role', NULL, 0, 2),
('角色查询', 'system:role:query', 'api', '/api/roles/**', 'GET', 6, 1),
('角色新增', 'system:role:add', 'api', '/api/roles', 'POST', 6, 2),
('角色修改', 'system:role:edit', 'api', '/api/roles/*', 'PUT', 6, 3),
('角色删除', 'system:role:delete', 'api', '/api/roles/*', 'DELETE', 6, 4),

('权限管理', 'system:permission', 'menu', '/system/permission', NULL, 0, 3),
('权限查询', 'system:permission:query', 'api', '/api/permissions/**', 'GET', 11, 1),
('权限新增', 'system:permission:add', 'api', '/api/permissions', 'POST', 11, 2),
('权限修改', 'system:permission:edit', 'api', '/api/permissions/*', 'PUT', 11, 3),
('权限删除', 'system:permission:delete', 'api', '/api/permissions/*', 'DELETE', 11, 4);

-- 分配用户角色
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (1, 1), (2, 2);

-- 分配角色权限(超级管理员拥有所有权限)
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) 
SELECT 1, id FROM `sys_permission`;

-- 普通用户只有查询权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(2, 2), (2, 7), (2, 12);
