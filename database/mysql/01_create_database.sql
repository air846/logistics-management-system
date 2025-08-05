-- =============================================
-- 物流管理系统数据库创建脚本
-- =============================================

-- 创建数据库
DROP DATABASE IF EXISTS lms_dev;
CREATE DATABASE lms_dev 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci 
COMMENT '物流管理系统开发环境数据库';

-- 使用数据库
USE lms_dev;

-- 创建用户（可选，根据实际需要调整）
-- CREATE USER 'lms_user'@'localhost' IDENTIFIED BY 'lms_password';
-- GRANT ALL PRIVILEGES ON lms_dev.* TO 'lms_user'@'localhost';
-- FLUSH PRIVILEGES;
