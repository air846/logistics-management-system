-- =============================================
-- 物流管理系统数据库简化安装脚本
-- =============================================

-- 创建数据库
DROP DATABASE IF EXISTS lms_dev;
CREATE DATABASE lms_dev CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE lms_dev;

-- 设置字符集
SET NAMES utf8mb4;

-- =============================================
-- 用户管理相关表
-- =============================================

-- 用户表
CREATE TABLE lms_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    salt VARCHAR(32),
    real_name VARCHAR(50),
    phone VARCHAR(11),
    email VARCHAR(100),
    avatar VARCHAR(255),
    status INT NOT NULL DEFAULT 1,
    last_login_at DATETIME,
    last_login_ip VARCHAR(50),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_username (username),
    INDEX idx_phone (phone),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 角色表
CREATE TABLE lms_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    status INT NOT NULL DEFAULT 1,
    sort_order INT DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_role_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 权限表
CREATE TABLE lms_permission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    type INT NOT NULL,
    parent_id BIGINT,
    path VARCHAR(255),
    icon VARCHAR(100),
    sort_order INT DEFAULT 0,
    status INT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_permission_code (code),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户角色关联表
CREATE TABLE lms_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 角色权限关联表
CREATE TABLE lms_role_permission (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 插入初始数据
-- =============================================

-- 插入角色
INSERT INTO lms_role (id, code, name, description, status, sort_order, created_by, updated_by) VALUES
(1, 'ADMIN', '系统管理员', '系统管理员角色', 1, 1, 'system', 'system'),
(2, 'MANAGER', '业务经理', '业务经理角色', 1, 2, 'system', 'system'),
(3, 'OPERATOR', '操作员', '操作员角色', 1, 3, 'system', 'system'),
(4, 'DRIVER', '司机', '司机角色', 1, 4, 'system', 'system');

-- 插入权限
INSERT INTO lms_permission (id, code, name, description, type, sort_order, status, created_by, updated_by) VALUES
(1, 'system:manage', '系统管理', '系统管理权限', 1, 1, 1, 'system', 'system'),
(2, 'user:manage', '用户管理', '用户管理权限', 1, 1, 1, 'system', 'system'),
(3, 'order:manage', '订单管理', '订单管理权限', 1, 2, 1, 'system', 'system'),
(4, 'order:create', '创建订单', '创建订单权限', 2, 1, 1, 'system', 'system'),
(5, 'order:view', '查看订单', '查看订单权限', 2, 2, 1, 'system', 'system');

-- 插入用户
INSERT INTO lms_user (id, username, password, real_name, phone, email, status, created_by, updated_by) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKTcn5g6M0E0LYrMVGpqEl7gd09i', '系统管理员', '13800138000', 'admin@lms.com', 1, 'system', 'system'),
(2, 'manager', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKTcn5g6M0E0LYrMVGpqEl7gd09i', '业务经理', '13800138001', 'manager@lms.com', 1, 'system', 'system'),
(3, 'operator', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKTcn5g6M0E0LYrMVGpqEl7gd09i', '操作员', '13800138002', 'operator@lms.com', 1, 'system', 'system');

-- 插入角色权限关联
INSERT INTO lms_role_permission (role_id, permission_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5),
(2, 3), (2, 4), (2, 5),
(3, 3), (3, 5);

-- 插入用户角色关联
INSERT INTO lms_user_role (user_id, role_id) VALUES
(1, 1), (2, 2), (3, 3);

-- 显示安装结果
SELECT '数据库安装完成' AS message;
SELECT COUNT(*) AS user_count FROM lms_user;
SELECT COUNT(*) AS role_count FROM lms_role;
SELECT COUNT(*) AS permission_count FROM lms_permission;
