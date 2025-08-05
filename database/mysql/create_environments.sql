-- =============================================
-- 创建不同环境的数据库
-- =============================================

-- 开发环境数据库
DROP DATABASE IF EXISTS lms_dev;
CREATE DATABASE lms_dev 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci 
COMMENT '物流管理系统开发环境数据库';

-- 测试环境数据库
DROP DATABASE IF EXISTS lms_test;
CREATE DATABASE lms_test 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci 
COMMENT '物流管理系统测试环境数据库';

-- 生产环境数据库
DROP DATABASE IF EXISTS lms_prod;
CREATE DATABASE lms_prod 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci 
COMMENT '物流管理系统生产环境数据库';

-- 创建专用用户（可选）
-- 开发环境用户
CREATE USER IF NOT EXISTS 'lms_dev_user'@'localhost' IDENTIFIED BY 'lms_dev_password';
GRANT ALL PRIVILEGES ON lms_dev.* TO 'lms_dev_user'@'localhost';

-- 测试环境用户
CREATE USER IF NOT EXISTS 'lms_test_user'@'localhost' IDENTIFIED BY 'lms_test_password';
GRANT ALL PRIVILEGES ON lms_test.* TO 'lms_test_user'@'localhost';

-- 生产环境用户（权限更严格）
CREATE USER IF NOT EXISTS 'lms_prod_user'@'localhost' IDENTIFIED BY 'lms_prod_strong_password';
GRANT SELECT, INSERT, UPDATE, DELETE ON lms_prod.* TO 'lms_prod_user'@'localhost';

-- 刷新权限
FLUSH PRIVILEGES;

-- 显示创建的数据库
SHOW DATABASES LIKE 'lms_%';

-- 显示创建的用户
SELECT User, Host FROM mysql.user WHERE User LIKE 'lms_%';
