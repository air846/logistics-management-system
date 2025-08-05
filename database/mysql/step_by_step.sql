-- 第1步：创建数据库
DROP DATABASE IF EXISTS lms_dev;

-- 第2步：创建数据库
CREATE DATABASE lms_dev CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 第3步：使用数据库
USE lms_dev;

-- 第4步：创建用户表
CREATE TABLE lms_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(50),
    phone VARCHAR(11),
    email VARCHAR(100),
    status INT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 第5步：创建角色表
CREATE TABLE lms_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    status INT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 第6步：创建权限表
CREATE TABLE lms_permission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    type INT NOT NULL,
    status INT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 第7步：创建用户角色关联表
CREATE TABLE lms_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 第8步：创建角色权限关联表
CREATE TABLE lms_role_permission (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 第9步：插入角色数据
INSERT INTO lms_role (id, code, name, description, created_by, updated_by) VALUES
(1, 'ADMIN', '系统管理员', '系统管理员角色', 'system', 'system');

INSERT INTO lms_role (id, code, name, description, created_by, updated_by) VALUES
(2, 'MANAGER', '业务经理', '业务经理角色', 'system', 'system');

INSERT INTO lms_role (id, code, name, description, created_by, updated_by) VALUES
(3, 'OPERATOR', '操作员', '操作员角色', 'system', 'system');

-- 第10步：插入权限数据
INSERT INTO lms_permission (id, code, name, description, type, created_by, updated_by) VALUES
(1, 'system:manage', '系统管理', '系统管理权限', 1, 'system', 'system');

INSERT INTO lms_permission (id, code, name, description, type, created_by, updated_by) VALUES
(2, 'user:manage', '用户管理', '用户管理权限', 1, 'system', 'system');

INSERT INTO lms_permission (id, code, name, description, type, created_by, updated_by) VALUES
(3, 'order:manage', '订单管理', '订单管理权限', 1, 'system', 'system');

-- 第11步：插入用户数据
INSERT INTO lms_user (id, username, password, real_name, phone, email, created_by, updated_by) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKTcn5g6M0E0LYrMVGpqEl7gd09i', '系统管理员', '13800138000', 'admin@lms.com', 'system', 'system');

INSERT INTO lms_user (id, username, password, real_name, phone, email, created_by, updated_by) VALUES
(2, 'manager', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKTcn5g6M0E0LYrMVGpqEl7gd09i', '业务经理', '13800138001', 'manager@lms.com', 'system', 'system');

-- 第12步：插入关联数据
INSERT INTO lms_role_permission (role_id, permission_id) VALUES (1, 1);
INSERT INTO lms_role_permission (role_id, permission_id) VALUES (1, 2);
INSERT INTO lms_role_permission (role_id, permission_id) VALUES (1, 3);
INSERT INTO lms_role_permission (role_id, permission_id) VALUES (2, 3);

INSERT INTO lms_user_role (user_id, role_id) VALUES (1, 1);
INSERT INTO lms_user_role (user_id, role_id) VALUES (2, 2);

-- 验证安装
SELECT '安装完成' AS status;
SELECT COUNT(*) AS table_count FROM information_schema.tables WHERE table_schema = 'lms_dev';
SELECT username, real_name FROM lms_user;
