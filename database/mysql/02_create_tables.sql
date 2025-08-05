-- =============================================
-- 物流管理系统表结构创建脚本
-- =============================================

USE lms_dev;

-- 设置SQL模式和字符集
SET SQL_MODE = 'STRICT_TRANS_TABLES,NO_ZERO_DATE,NO_ZERO_IN_DATE,ERROR_FOR_DIVISION_BY_ZERO';
SET NAMES utf8mb4;

-- =============================================
-- 用户管理相关表
-- =============================================

-- 用户表
CREATE TABLE lms_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    salt VARCHAR(32) COMMENT '密码盐值',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(11) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像URL',
    status INT NOT NULL DEFAULT 1 COMMENT '用户状态：0-禁用，1-启用',
    last_login_at DATETIME COMMENT '最后登录时间',
    last_login_ip VARCHAR(50) COMMENT '最后登录IP',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    version BIGINT DEFAULT 0 COMMENT '版本号',
    deleted BOOLEAN NOT NULL DEFAULT FALSE COMMENT '逻辑删除标记',
    INDEX idx_username (username),
    INDEX idx_phone (phone),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 角色表
CREATE TABLE lms_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    name VARCHAR(100) NOT NULL COMMENT '角色名称',
    description VARCHAR(255) COMMENT '角色描述',
    status INT NOT NULL DEFAULT 1 COMMENT '角色状态：0-禁用，1-启用',
    sort_order INT DEFAULT 0 COMMENT '排序',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    version BIGINT DEFAULT 0 COMMENT '版本号',
    deleted BOOLEAN NOT NULL DEFAULT FALSE COMMENT '逻辑删除标记',
    INDEX idx_role_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- 权限表
CREATE TABLE lms_permission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    code VARCHAR(100) NOT NULL UNIQUE COMMENT '权限编码',
    name VARCHAR(100) NOT NULL COMMENT '权限名称',
    description VARCHAR(255) COMMENT '权限描述',
    type INT NOT NULL COMMENT '权限类型：1-菜单，2-按钮，3-接口',
    parent_id BIGINT COMMENT '父权限ID',
    path VARCHAR(255) COMMENT '权限路径',
    icon VARCHAR(100) COMMENT '权限图标',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status INT NOT NULL DEFAULT 1 COMMENT '权限状态：0-禁用，1-启用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    version BIGINT DEFAULT 0 COMMENT '版本号',
    deleted BOOLEAN NOT NULL DEFAULT FALSE COMMENT '逻辑删除标记',
    INDEX idx_permission_code (code),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';

-- 用户角色关联表
CREATE TABLE lms_user_role (
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES lms_user(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES lms_role(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- 角色权限关联表
CREATE TABLE lms_role_permission (
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES lms_role(id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES lms_permission(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';

-- =============================================
-- 订单管理相关表
-- =============================================

-- 订单表
CREATE TABLE lms_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    order_no VARCHAR(32) NOT NULL UNIQUE COMMENT '订单号',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    customer_name VARCHAR(100) COMMENT '客户名称',
    customer_phone VARCHAR(20) COMMENT '客户联系电话',
    source_address VARCHAR(500) NOT NULL COMMENT '发货地址',
    source_contact VARCHAR(50) COMMENT '发货联系人',
    source_phone VARCHAR(20) COMMENT '发货联系电话',
    destination_address VARCHAR(500) NOT NULL COMMENT '收货地址',
    destination_contact VARCHAR(50) COMMENT '收货联系人',
    destination_phone VARCHAR(20) COMMENT '收货联系电话',
    status INT NOT NULL COMMENT '订单状态：1-待处理，2-已确认，3-已分配，4-运输中，5-已送达，6-已完成，9-已取消',
    estimated_fee DECIMAL(10,2) COMMENT '预估费用',
    actual_fee DECIMAL(10,2) COMMENT '实际费用',
    total_weight DECIMAL(10,3) COMMENT '总重量(kg)',
    total_volume DECIMAL(10,3) COMMENT '总体积(m³)',
    required_delivery_time DATETIME COMMENT '要求送达时间',
    actual_delivery_time DATETIME COMMENT '实际送达时间',
    remark VARCHAR(500) COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    version BIGINT DEFAULT 0 COMMENT '版本号',
    deleted BOOLEAN NOT NULL DEFAULT FALSE COMMENT '逻辑删除标记',
    INDEX idx_order_no (order_no),
    INDEX idx_customer_id (customer_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- 订单明细表
CREATE TABLE lms_order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    sku VARCHAR(100) NOT NULL COMMENT '商品SKU',
    product_name VARCHAR(200) NOT NULL COMMENT '商品名称',
    specification VARCHAR(200) COMMENT '商品规格',
    quantity INT NOT NULL COMMENT '数量',
    unit VARCHAR(20) DEFAULT '件' COMMENT '单位',
    unit_weight DECIMAL(10,3) COMMENT '单件重量(kg)',
    unit_volume DECIMAL(10,3) COMMENT '单件体积(m³)',
    total_weight DECIMAL(10,3) COMMENT '总重量(kg)',
    total_volume DECIMAL(10,3) COMMENT '总体积(m³)',
    unit_price DECIMAL(10,2) COMMENT '单价',
    total_price DECIMAL(10,2) COMMENT '总价',
    remark VARCHAR(255) COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    version BIGINT DEFAULT 0 COMMENT '版本号',
    deleted BOOLEAN NOT NULL DEFAULT FALSE COMMENT '逻辑删除标记',
    INDEX idx_order_id (order_id),
    INDEX idx_sku (sku),
    FOREIGN KEY (order_id) REFERENCES lms_order(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单明细表';

-- =============================================
-- 仓储管理相关表
-- =============================================

-- 仓库表
CREATE TABLE lms_warehouse (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '仓库编码',
    name VARCHAR(100) NOT NULL COMMENT '仓库名称',
    address VARCHAR(500) NOT NULL COMMENT '仓库地址',
    longitude DECIMAL(10,7) COMMENT '经度',
    latitude DECIMAL(10,7) COMMENT '纬度',
    manager_id BIGINT COMMENT '仓库管理员ID',
    manager_name VARCHAR(50) COMMENT '管理员姓名',
    manager_phone VARCHAR(20) COMMENT '管理员电话',
    capacity DECIMAL(12,2) COMMENT '仓库容量(m³)',
    used_capacity DECIMAL(12,2) DEFAULT 0.00 COMMENT '已用容量(m³)',
    type INT NOT NULL DEFAULT 1 COMMENT '仓库类型：1-普通仓库，2-冷藏仓库，3-危险品仓库',
    status INT NOT NULL DEFAULT 1 COMMENT '仓库状态：0-停用，1-启用，2-维护中',
    remark VARCHAR(500) COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    version BIGINT DEFAULT 0 COMMENT '版本号',
    deleted BOOLEAN NOT NULL DEFAULT FALSE COMMENT '逻辑删除标记',
    INDEX idx_warehouse_code (code),
    INDEX idx_manager_id (manager_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='仓库表';

-- 库存表
CREATE TABLE lms_stock (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
    sku VARCHAR(100) NOT NULL COMMENT '商品SKU',
    product_name VARCHAR(200) NOT NULL COMMENT '商品名称',
    specification VARCHAR(200) COMMENT '商品规格',
    available_quantity INT NOT NULL DEFAULT 0 COMMENT '可用库存数量',
    reserved_quantity INT NOT NULL DEFAULT 0 COMMENT '预留库存数量',
    total_quantity INT NOT NULL DEFAULT 0 COMMENT '总库存数量',
    safety_stock INT NOT NULL DEFAULT 0 COMMENT '安全库存数量',
    max_stock INT COMMENT '最大库存数量',
    unit VARCHAR(20) DEFAULT '件' COMMENT '单位',
    location_code VARCHAR(50) COMMENT '库位号',
    status INT NOT NULL DEFAULT 1 COMMENT '库存状态：1-正常，2-冻结，3-损坏',
    remark VARCHAR(255) COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    version BIGINT DEFAULT 0 COMMENT '版本号',
    deleted BOOLEAN NOT NULL DEFAULT FALSE COMMENT '逻辑删除标记',
    UNIQUE KEY uk_warehouse_sku (warehouse_id, sku),
    INDEX idx_warehouse_id (warehouse_id),
    INDEX idx_sku (sku),
    FOREIGN KEY (warehouse_id) REFERENCES lms_warehouse(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库存表';

-- =============================================
-- 车辆管理相关表
-- =============================================

-- 车辆表
CREATE TABLE lms_truck (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    plate_no VARCHAR(20) NOT NULL UNIQUE COMMENT '车牌号',
    brand VARCHAR(50) COMMENT '车辆品牌',
    model VARCHAR(100) COMMENT '车辆型号',
    type INT NOT NULL COMMENT '车辆类型：1-小型货车，2-中型货车，3-大型货车，4-特种车辆',
    load_capacity DECIMAL(8,2) COMMENT '载重量(吨)',
    volume_capacity DECIMAL(8,2) COMMENT '载货体积(m³)',
    length DECIMAL(6,2) COMMENT '车辆长度(m)',
    width DECIMAL(6,2) COMMENT '车辆宽度(m)',
    height DECIMAL(6,2) COMMENT '车辆高度(m)',
    fuel_type INT COMMENT '燃料类型：1-汽油，2-柴油，3-电动，4-混合动力',
    purchase_date DATE COMMENT '购买日期',
    mileage DECIMAL(10,2) DEFAULT 0.00 COMMENT '行驶里程(km)',
    insurance_expiry_date DATE COMMENT '保险到期日期',
    inspection_expiry_date DATE COMMENT '年检到期日期',
    status INT NOT NULL DEFAULT 1 COMMENT '车辆状态：1-可用，2-使用中，3-维修中，4-停用',
    remark VARCHAR(500) COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    version BIGINT DEFAULT 0 COMMENT '版本号',
    deleted BOOLEAN NOT NULL DEFAULT FALSE COMMENT '逻辑删除标记',
    INDEX idx_plate_no (plate_no),
    INDEX idx_status (status),
    INDEX idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='车辆表';

-- 司机表
CREATE TABLE lms_driver (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(50) NOT NULL COMMENT '司机姓名',
    id_card VARCHAR(18) COMMENT '身份证号',
    phone VARCHAR(11) NOT NULL COMMENT '手机号',
    license_no VARCHAR(20) NOT NULL UNIQUE COMMENT '驾驶证号',
    license_type VARCHAR(10) NOT NULL COMMENT '驾驶证类型',
    license_issue_date DATE COMMENT '驾驶证发证日期',
    license_expiry_date DATE COMMENT '驾驶证到期日期',
    qualification_no VARCHAR(30) COMMENT '从业资格证号',
    qualification_expiry_date DATE COMMENT '从业资格证到期日期',
    emergency_contact VARCHAR(50) COMMENT '紧急联系人',
    emergency_phone VARCHAR(11) COMMENT '紧急联系人电话',
    address VARCHAR(200) COMMENT '家庭住址',
    hire_date DATE COMMENT '入职日期',
    status INT NOT NULL DEFAULT 1 COMMENT '司机状态：1-可用，2-执行任务中，3-休假，4-离职',
    experience_years INT COMMENT '驾驶经验年数',
    safety_score INT DEFAULT 100 COMMENT '安全评分（0-100）',
    remark VARCHAR(500) COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    version BIGINT DEFAULT 0 COMMENT '版本号',
    deleted BOOLEAN NOT NULL DEFAULT FALSE COMMENT '逻辑删除标记',
    INDEX idx_license_no (license_no),
    INDEX idx_phone (phone),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='司机表';

-- =============================================
-- 任务分配相关表
-- =============================================

-- 任务分配表
CREATE TABLE lms_assignment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    truck_id BIGINT NOT NULL COMMENT '车辆ID',
    driver_id BIGINT NOT NULL COMMENT '司机ID',
    planned_start_time DATETIME COMMENT '计划开始时间',
    actual_start_time DATETIME COMMENT '实际开始时间',
    planned_end_time DATETIME COMMENT '计划结束时间',
    actual_end_time DATETIME COMMENT '实际结束时间',
    status INT NOT NULL DEFAULT 1 COMMENT '任务状态：1-已分配，2-进行中，3-已完成，4-已取消',
    estimated_distance DECIMAL(10,2) COMMENT '预计距离(km)',
    actual_distance DECIMAL(10,2) COMMENT '实际距离(km)',
    estimated_duration INT COMMENT '预计耗时(分钟)',
    actual_duration INT COMMENT '实际耗时(分钟)',
    remark VARCHAR(500) COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    version BIGINT DEFAULT 0 COMMENT '版本号',
    deleted BOOLEAN NOT NULL DEFAULT FALSE COMMENT '逻辑删除标记',
    INDEX idx_order_id (order_id),
    INDEX idx_truck_id (truck_id),
    INDEX idx_driver_id (driver_id),
    INDEX idx_status (status),
    INDEX idx_start_time (actual_start_time),
    FOREIGN KEY (order_id) REFERENCES lms_order(id) ON DELETE CASCADE,
    FOREIGN KEY (truck_id) REFERENCES lms_truck(id) ON DELETE CASCADE,
    FOREIGN KEY (driver_id) REFERENCES lms_driver(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='任务分配表';

-- 轨迹跟踪表
CREATE TABLE lms_tracking_point (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    assignment_id BIGINT NOT NULL COMMENT '任务分配ID',
    latitude DECIMAL(10,7) NOT NULL COMMENT '纬度',
    longitude DECIMAL(10,7) NOT NULL COMMENT '经度',
    altitude DECIMAL(8,2) COMMENT '海拔高度(米)',
    speed DECIMAL(6,2) COMMENT '速度(km/h)',
    direction DECIMAL(6,2) COMMENT '方向角(度，0-360)',
    accuracy DECIMAL(6,2) COMMENT 'GPS精度(米)',
    timestamp DATETIME NOT NULL COMMENT '定位时间戳',
    address VARCHAR(500) COMMENT '地址信息',
    mileage DECIMAL(10,2) COMMENT '里程数(km)',
    status INT NOT NULL DEFAULT 1 COMMENT '状态：1-正常，2-停车，3-熄火，4-报警',
    device_id VARCHAR(50) COMMENT '设备ID',
    signal_strength INT COMMENT '信号强度',
    battery_level DECIMAL(5,2) COMMENT '电池电量百分比',
    extra_data TEXT COMMENT '扩展数据(JSON格式)',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    version BIGINT DEFAULT 0 COMMENT '版本号',
    deleted BOOLEAN NOT NULL DEFAULT FALSE COMMENT '逻辑删除标记',
    INDEX idx_assignment_id (assignment_id),
    INDEX idx_timestamp (timestamp),
    INDEX idx_assignment_timestamp (assignment_id, timestamp),
    FOREIGN KEY (assignment_id) REFERENCES lms_assignment(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='轨迹跟踪表';

-- =============================================
-- 费用结算相关表
-- =============================================

-- 发票表
CREATE TABLE lms_invoice (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    invoice_no VARCHAR(32) NOT NULL UNIQUE COMMENT '发票号',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    type INT NOT NULL COMMENT '发票类型：1-运费发票，2-代收货款发票，3-其他费用发票',
    amount DECIMAL(10,2) NOT NULL COMMENT '发票金额',
    tax_rate DECIMAL(5,4) COMMENT '税率',
    tax_amount DECIMAL(10,2) COMMENT '税额',
    amount_without_tax DECIMAL(10,2) COMMENT '不含税金额',
    issue_date DATETIME COMMENT '开票日期',
    payment_date DATETIME COMMENT '付款日期',
    status INT NOT NULL DEFAULT 1 COMMENT '发票状态：1-待开票，2-已开票，3-已付款，4-已作废',
    payment_method INT COMMENT '付款方式：1-现金，2-银行转账，3-支票，4-在线支付',
    issuer_company VARCHAR(200) COMMENT '开票公司',
    recipient_company VARCHAR(200) COMMENT '收票公司',
    recipient_tax_no VARCHAR(50) COMMENT '收票公司税号',
    recipient_address VARCHAR(500) COMMENT '收票公司地址',
    recipient_phone VARCHAR(50) COMMENT '收票公司电话',
    recipient_bank VARCHAR(200) COMMENT '收票公司开户行',
    recipient_account VARCHAR(50) COMMENT '收票公司银行账号',
    remark VARCHAR(500) COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    version BIGINT DEFAULT 0 COMMENT '版本号',
    deleted BOOLEAN NOT NULL DEFAULT FALSE COMMENT '逻辑删除标记',
    INDEX idx_invoice_no (invoice_no),
    INDEX idx_order_id (order_id),
    INDEX idx_status (status),
    INDEX idx_issue_date (issue_date),
    FOREIGN KEY (order_id) REFERENCES lms_order(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='发票表';
