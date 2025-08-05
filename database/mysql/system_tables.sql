-- 系统设置相关表

-- 1. 系统配置表
CREATE TABLE IF NOT EXISTS lms_system_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    config_name VARCHAR(200) NOT NULL COMMENT '配置名称',
    config_group VARCHAR(50) NOT NULL COMMENT '配置分组',
    config_type VARCHAR(20) NOT NULL DEFAULT 'STRING' COMMENT '配置类型: STRING, NUMBER, BOOLEAN, JSON',
    description VARCHAR(500) COMMENT '配置描述',
    is_system BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否系统配置',
    is_encrypted BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否加密存储',
    sort_order INT DEFAULT 0 COMMENT '排序',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    INDEX idx_config_key (config_key),
    INDEX idx_config_group (config_group),
    INDEX idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 2. 数据字典表
CREATE TABLE IF NOT EXISTS lms_dict_type (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dict_code VARCHAR(50) NOT NULL UNIQUE COMMENT '字典编码',
    dict_name VARCHAR(100) NOT NULL COMMENT '字典名称',
    description VARCHAR(500) COMMENT '描述',
    is_system BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否系统字典',
    status BOOLEAN NOT NULL DEFAULT TRUE COMMENT '状态',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    INDEX idx_dict_code (dict_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据字典类型表';

-- 3. 数据字典项表
CREATE TABLE IF NOT EXISTS lms_dict_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dict_type_id BIGINT NOT NULL COMMENT '字典类型ID',
    dict_code VARCHAR(50) NOT NULL COMMENT '字典类型编码',
    item_code VARCHAR(50) NOT NULL COMMENT '字典项编码',
    item_name VARCHAR(100) NOT NULL COMMENT '字典项名称',
    item_value VARCHAR(200) COMMENT '字典项值',
    description VARCHAR(500) COMMENT '描述',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status BOOLEAN NOT NULL DEFAULT TRUE COMMENT '状态',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    INDEX idx_dict_type_id (dict_type_id),
    INDEX idx_dict_code (dict_code),
    INDEX idx_item_code (item_code),
    INDEX idx_sort_order (sort_order),
    UNIQUE KEY uk_dict_item (dict_code, item_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据字典项表';

-- 4. 操作日志表
CREATE TABLE IF NOT EXISTS lms_operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT COMMENT '用户ID',
    username VARCHAR(50) COMMENT '用户名',
    operation VARCHAR(100) NOT NULL COMMENT '操作类型',
    method VARCHAR(200) COMMENT '请求方法',
    params TEXT COMMENT '请求参数',
    result TEXT COMMENT '返回结果',
    ip VARCHAR(50) COMMENT 'IP地址',
    location VARCHAR(200) COMMENT '操作地点',
    user_agent VARCHAR(500) COMMENT '用户代理',
    status INT NOT NULL COMMENT '操作状态: 1-成功 2-失败',
    error_msg TEXT COMMENT '错误信息',
    operation_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    cost_time BIGINT COMMENT '耗时(毫秒)',
    INDEX idx_user_id (user_id),
    INDEX idx_username (username),
    INDEX idx_operation (operation),
    INDEX idx_operation_time (operation_time),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 插入系统配置基础数据
INSERT INTO lms_system_config (config_key, config_value, config_name, config_group, config_type, description, is_system, sort_order, created_by) VALUES
-- 系统基础配置
('system.name', '物流管理系统', '系统名称', 'SYSTEM', 'STRING', '系统显示名称', TRUE, 1, 'system'),
('system.version', '1.0.0', '系统版本', 'SYSTEM', 'STRING', '当前系统版本号', TRUE, 2, 'system'),
('system.logo', '/logo.png', '系统Logo', 'SYSTEM', 'STRING', '系统Logo图片路径', TRUE, 3, 'system'),
('system.copyright', '© 2024 物流管理系统', '版权信息', 'SYSTEM', 'STRING', '系统版权信息', TRUE, 4, 'system'),

-- 业务配置
('business.order.auto_no', 'true', '订单号自动生成', 'BUSINESS', 'BOOLEAN', '是否自动生成订单号', FALSE, 10, 'system'),
('business.order.prefix', 'ORD', '订单号前缀', 'BUSINESS', 'STRING', '订单号生成前缀', FALSE, 11, 'system'),
('business.vehicle.auto_assign', 'false', '车辆自动分配', 'BUSINESS', 'BOOLEAN', '是否自动分配车辆', FALSE, 12, 'system'),
('business.finance.auto_settlement', 'false', '费用自动结算', 'BUSINESS', 'BOOLEAN', '是否自动生成费用结算单', FALSE, 13, 'system'),

-- 安全配置
('security.password.min_length', '6', '密码最小长度', 'SECURITY', 'NUMBER', '用户密码最小长度要求', FALSE, 20, 'system'),
('security.password.complexity', 'false', '密码复杂度检查', 'SECURITY', 'BOOLEAN', '是否启用密码复杂度检查', FALSE, 21, 'system'),
('security.login.max_attempts', '5', '登录最大尝试次数', 'SECURITY', 'NUMBER', '登录失败最大尝试次数', FALSE, 22, 'system'),
('security.session.timeout', '30', '会话超时时间', 'SECURITY', 'NUMBER', '用户会话超时时间(分钟)', FALSE, 23, 'system'),

-- 通知配置
('notification.email.enabled', 'false', '邮件通知启用', 'NOTIFICATION', 'BOOLEAN', '是否启用邮件通知功能', FALSE, 30, 'system'),
('notification.sms.enabled', 'false', '短信通知启用', 'NOTIFICATION', 'BOOLEAN', '是否启用短信通知功能', FALSE, 31, 'system'),
('notification.order.status_change', 'true', '订单状态变更通知', 'NOTIFICATION', 'BOOLEAN', '订单状态变更时是否发送通知', FALSE, 32, 'system');

-- 插入数据字典类型
INSERT INTO lms_dict_type (dict_code, dict_name, description, is_system, created_by) VALUES
('ORDER_STATUS', '订单状态', '订单各种状态定义', TRUE, 'system'),
('VEHICLE_TYPE', '车辆类型', '车辆类型分类', TRUE, 'system'),
('VEHICLE_STATUS', '车辆状态', '车辆状态定义', TRUE, 'system'),
('PAYMENT_METHOD', '付款方式', '收付款方式定义', TRUE, 'system'),
('SETTLEMENT_TYPE', '结算类型', '费用结算类型', TRUE, 'system'),
('SETTLEMENT_STATUS', '结算状态', '费用结算状态', TRUE, 'system'),
('USER_STATUS', '用户状态', '用户账户状态', TRUE, 'system'),
('GENDER', '性别', '性别选项', TRUE, 'system');

-- 插入数据字典项
INSERT INTO lms_dict_item (dict_type_id, dict_code, item_code, item_name, item_value, sort_order, created_by) VALUES
-- 订单状态
(1, 'ORDER_STATUS', 'PENDING', '待确认', '1', 1, 'system'),
(1, 'ORDER_STATUS', 'CONFIRMED', '已确认', '2', 2, 'system'),
(1, 'ORDER_STATUS', 'IN_TRANSIT', '运输中', '3', 3, 'system'),
(1, 'ORDER_STATUS', 'DELIVERED', '已送达', '4', 4, 'system'),
(1, 'ORDER_STATUS', 'COMPLETED', '已完成', '5', 5, 'system'),
(1, 'ORDER_STATUS', 'CANCELLED', '已取消', '6', 6, 'system'),

-- 车辆类型
(2, 'VEHICLE_TYPE', 'SMALL_TRUCK', '小型货车', '1', 1, 'system'),
(2, 'VEHICLE_TYPE', 'MEDIUM_TRUCK', '中型货车', '2', 2, 'system'),
(2, 'VEHICLE_TYPE', 'LARGE_TRUCK', '大型货车', '3', 3, 'system'),
(2, 'VEHICLE_TYPE', 'REFRIGERATED', '冷藏车', '4', 4, 'system'),
(2, 'VEHICLE_TYPE', 'CONTAINER', '集装箱车', '5', 5, 'system'),

-- 车辆状态
(3, 'VEHICLE_STATUS', 'AVAILABLE', '可用', '1', 1, 'system'),
(3, 'VEHICLE_STATUS', 'IN_USE', '使用中', '2', 2, 'system'),
(3, 'VEHICLE_STATUS', 'MAINTENANCE', '维修中', '3', 3, 'system'),
(3, 'VEHICLE_STATUS', 'OUT_OF_SERVICE', '停用', '4', 4, 'system'),

-- 付款方式
(4, 'PAYMENT_METHOD', 'CASH', '现金', '1', 1, 'system'),
(4, 'PAYMENT_METHOD', 'BANK_TRANSFER', '银行转账', '2', 2, 'system'),
(4, 'PAYMENT_METHOD', 'CHECK', '支票', '3', 3, 'system'),
(4, 'PAYMENT_METHOD', 'BILL', '承兑汇票', '4', 4, 'system'),
(4, 'PAYMENT_METHOD', 'OTHER', '其他', '5', 5, 'system'),

-- 结算类型
(5, 'SETTLEMENT_TYPE', 'RECEIVABLE', '应收', '1', 1, 'system'),
(5, 'SETTLEMENT_TYPE', 'PAYABLE', '应付', '2', 2, 'system'),

-- 结算状态
(6, 'SETTLEMENT_STATUS', 'PENDING', '待结算', '1', 1, 'system'),
(6, 'SETTLEMENT_STATUS', 'PARTIAL', '部分结算', '2', 2, 'system'),
(6, 'SETTLEMENT_STATUS', 'COMPLETED', '已结算', '3', 3, 'system'),
(6, 'SETTLEMENT_STATUS', 'CANCELLED', '已取消', '4', 4, 'system'),

-- 用户状态
(7, 'USER_STATUS', 'ACTIVE', '正常', '1', 1, 'system'),
(7, 'USER_STATUS', 'DISABLED', '禁用', '2', 2, 'system'),
(7, 'USER_STATUS', 'LOCKED', '锁定', '3', 3, 'system'),

-- 性别
(8, 'GENDER', 'MALE', '男', '1', 1, 'system'),
(8, 'GENDER', 'FEMALE', '女', '2', 2, 'system'),
(8, 'GENDER', 'UNKNOWN', '未知', '0', 3, 'system');
