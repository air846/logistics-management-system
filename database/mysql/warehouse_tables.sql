-- 创建仓库表
CREATE TABLE IF NOT EXISTS lms_warehouse (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    type INT NOT NULL DEFAULT 1,
    address VARCHAR(500) NOT NULL,
    manager_id BIGINT,
    manager_name VARCHAR(50),
    manager_phone VARCHAR(20),
    capacity DECIMAL(12,2),
    used_capacity DECIMAL(12,2) DEFAULT 0.00,
    longitude DECIMAL(10,7),
    latitude DECIMAL(10,7),
    status INT NOT NULL DEFAULT 1,
    remark VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_warehouse_code (code),
    INDEX idx_manager_id (manager_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 创建库存表
CREATE TABLE IF NOT EXISTS lms_stock (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    warehouse_id BIGINT NOT NULL,
    sku VARCHAR(100) NOT NULL,
    product_name VARCHAR(200) NOT NULL,
    specification VARCHAR(200),
    available_quantity INT NOT NULL DEFAULT 0,
    reserved_quantity INT NOT NULL DEFAULT 0,
    total_quantity INT NOT NULL DEFAULT 0,
    safety_stock INT NOT NULL DEFAULT 0,
    max_stock INT,
    unit VARCHAR(20) DEFAULT '件',
    location_code VARCHAR(50),
    status INT NOT NULL DEFAULT 1,
    remark VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE INDEX idx_warehouse_sku (warehouse_id, sku),
    INDEX idx_warehouse_id (warehouse_id),
    INDEX idx_sku (sku)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 创建订单表（如果不存在）
CREATE TABLE IF NOT EXISTS lms_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(32) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    customer_name VARCHAR(100),
    customer_phone VARCHAR(20),
    source_address VARCHAR(500) NOT NULL,
    source_contact VARCHAR(50),
    source_phone VARCHAR(20),
    destination_address VARCHAR(500) NOT NULL,
    destination_contact VARCHAR(50),
    destination_phone VARCHAR(20),
    status INT NOT NULL,
    estimated_fee DECIMAL(10,2),
    actual_fee DECIMAL(10,2),
    total_weight DECIMAL(10,3),
    total_volume DECIMAL(10,3),
    required_delivery_time DATETIME,
    actual_delivery_time DATETIME,
    remark VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_order_no (order_no),
    INDEX idx_customer_id (customer_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入示例仓库数据
INSERT IGNORE INTO lms_warehouse (id, code, name, type, address, manager_id, manager_name, manager_phone, capacity, used_capacity, longitude, latitude, status, remark, created_by, updated_by, created_at, updated_at, version, deleted) VALUES
(1, 'WH001', '北京中央仓库', 1, '北京市朝阳区建国路88号', 2, '张三', '13800138001', 10000.00, 2500.00, 116.397128, 39.916527, 1, '主要仓库', 'admin', 'admin', NOW(), NOW(), 1, false),
(2, 'WH002', '上海分拣中心', 1, '上海市浦东新区张江高科技园区', 2, '李四', '13800138002', 8000.00, 1800.00, 121.473701, 31.230416, 1, '分拣中心', 'admin', 'admin', NOW(), NOW(), 1, false),
(3, 'WH003', '广州冷藏仓库', 2, '广州市天河区珠江新城', 2, '王五', '13800138003', 5000.00, 800.00, 113.280637, 23.125178, 1, '冷藏专用', 'admin', 'admin', NOW(), NOW(), 1, false),
(4, 'WH004', '深圳转运中心', 1, '深圳市南山区科技园', 2, '赵六', '13800138004', 12000.00, 3200.00, 113.947368, 22.547, 1, '转运中心', 'admin', 'admin', NOW(), NOW(), 1, false);

-- 插入示例库存数据
INSERT IGNORE INTO lms_stock (id, warehouse_id, sku, product_name, specification, available_quantity, reserved_quantity, total_quantity, safety_stock, max_stock, unit, location_code, status, remark, created_by, updated_by, created_at, updated_at, version, deleted) VALUES
(1, 1, 'SKU001', '苹果手机', 'iPhone 15 Pro 256GB', 50, 10, 60, 20, 200, '台', 'A01-01-01', 1, '热销商品', 'admin', 'admin', NOW(), NOW(), 1, false),
(2, 1, 'SKU002', '笔记本电脑', 'MacBook Pro 14寸', 30, 5, 35, 15, 100, '台', 'A01-02-01', 1, '办公设备', 'admin', 'admin', NOW(), NOW(), 1, false),
(3, 2, 'SKU003', '运动鞋', 'Nike Air Max 270', 100, 20, 120, 50, 500, '双', 'B01-01-01', 1, '运动用品', 'admin', 'admin', NOW(), NOW(), 1, false),
(4, 3, 'SKU004', '冷冻食品', '进口牛肉', 200, 30, 230, 100, 1000, '公斤', 'C01-01-01', 1, '需冷藏', 'admin', 'admin', NOW(), NOW(), 1, false),
(5, 4, 'SKU005', '电子产品', '智能手表', 80, 15, 95, 30, 300, '块', 'D01-01-01', 1, '智能设备', 'admin', 'admin', NOW(), NOW(), 1, false);

-- 插入示例订单数据
INSERT IGNORE INTO lms_order (id, order_no, customer_id, customer_name, customer_phone, source_address, source_contact, source_phone, destination_address, destination_contact, destination_phone, status, estimated_fee, total_weight, total_volume, required_delivery_time, remark, created_by, updated_by, created_at, updated_at, version, deleted) VALUES
(1, 'ORD202406210001', 1001, '北京科技有限公司', '010-12345678', '北京市朝阳区建国路88号', '张三', '13800138001', '上海市浦东新区张江高科技园区', '李四', '13800138002', 1, 1500.00, 25.500, 0.800, '2024-06-25 18:00:00', '紧急订单', 'admin', 'admin', NOW(), NOW(), 1, false),
(2, 'ORD202406210002', 1002, '上海贸易公司', '021-87654321', '上海市黄浦区南京路100号', '王五', '13800138003', '广州市天河区珠江新城', '赵六', '13800138004', 2, 2800.00, 45.200, 1.500, '2024-06-26 12:00:00', '易碎物品', 'admin', 'admin', NOW(), NOW(), 1, false),
(3, 'ORD202406210003', 1003, '深圳电子厂', '0755-11111111', '深圳市南山区科技园', '孙七', '13800138005', '成都市高新区天府大道', '周八', '13800138006', 3, 3200.00, 68.800, 2.200, '2024-06-27 09:00:00', '电子产品', 'admin', 'admin', NOW(), NOW(), 1, false),
(4, 'ORD202406210004', 1004, '广州物流公司', '020-22222222', '广州市白云区机场路', '吴九', '13800138007', '西安市雁塔区高新路', '郑十', '13800138008', 4, 1800.00, 32.100, 1.100, '2024-06-28 15:00:00', '标准运输', 'admin', 'admin', NOW(), NOW(), 1, false),
(5, 'ORD202406210005', 1005, '杭州互联网公司', '0571-33333333', '杭州市西湖区文三路', '陈一', '13800138009', '武汉市洪山区光谷大道', '刘二', '13800138010', 6, 2100.00, 38.600, 1.300, '2024-06-24 10:00:00', '已完成订单', 'admin', 'admin', NOW(), NOW(), 1, false);
