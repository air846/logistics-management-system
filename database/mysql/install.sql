-- =============================================
-- 物流管理系统数据库完整安装脚本
-- 执行顺序：创建数据库 -> 创建表结构 -> 插入初始数据
-- =============================================

-- 执行数据库创建脚本
SOURCE 01_create_database.sql;

-- 执行表结构创建脚本
SOURCE 02_create_tables.sql;

-- 执行初始数据插入脚本
SOURCE 03_insert_data.sql;

-- 显示安装完成信息
SELECT '物流管理系统数据库安装完成！' AS message;
SELECT '数据库名称: lms_dev' AS info;
SELECT '字符集: utf8mb4' AS charset;
SELECT '排序规则: utf8mb4_unicode_ci' AS collation;

-- 显示表统计信息
SELECT 
    TABLE_NAME AS '表名',
    TABLE_ROWS AS '记录数',
    TABLE_COMMENT AS '表说明'
FROM 
    information_schema.TABLES 
WHERE 
    TABLE_SCHEMA = 'lms_dev' 
    AND TABLE_TYPE = 'BASE TABLE'
ORDER BY 
    TABLE_NAME;
