-- 轨迹跟踪相关表

-- 1. 运输任务表
CREATE TABLE IF NOT EXISTS lms_transport_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_no VARCHAR(32) NOT NULL UNIQUE COMMENT '任务编号',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_no VARCHAR(32) NOT NULL COMMENT '订单号',
    vehicle_id BIGINT COMMENT '车辆ID',
    driver_id BIGINT COMMENT '驾驶员ID',
    driver_name VARCHAR(50) COMMENT '驾驶员姓名',
    driver_phone VARCHAR(20) COMMENT '驾驶员电话',
    start_location VARCHAR(200) COMMENT '起始地点',
    end_location VARCHAR(200) COMMENT '目的地点',
    start_longitude DECIMAL(10,7) COMMENT '起始经度',
    start_latitude DECIMAL(10,7) COMMENT '起始纬度',
    end_longitude DECIMAL(10,7) COMMENT '目的经度',
    end_latitude DECIMAL(10,7) COMMENT '目的纬度',
    planned_start_time DATETIME COMMENT '计划发车时间',
    actual_start_time DATETIME COMMENT '实际发车时间',
    planned_arrival_time DATETIME COMMENT '计划到达时间',
    estimated_arrival_time DATETIME COMMENT '预计到达时间',
    actual_arrival_time DATETIME COMMENT '实际到达时间',
    distance DECIMAL(10,2) COMMENT '运输距离(公里)',
    status INT NOT NULL DEFAULT 1 COMMENT '状态: 1-待发车 2-运输中 3-已到达 4-已完成 5-异常',
    progress INT DEFAULT 0 COMMENT '运输进度(0-100)',
    current_location VARCHAR(200) COMMENT '当前位置',
    current_longitude DECIMAL(10,7) COMMENT '当前经度',
    current_latitude DECIMAL(10,7) COMMENT '当前纬度',
    remark VARCHAR(500) COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_task_no (task_no),
    INDEX idx_order_id (order_id),
    INDEX idx_order_no (order_no),
    INDEX idx_vehicle_id (vehicle_id),
    INDEX idx_driver_id (driver_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运输任务表';

-- 2. 轨迹点表
CREATE TABLE IF NOT EXISTS lms_tracking_point (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT NOT NULL COMMENT '运输任务ID',
    task_no VARCHAR(32) NOT NULL COMMENT '任务编号',
    point_time DATETIME NOT NULL COMMENT '轨迹点时间',
    location VARCHAR(200) COMMENT '位置描述',
    longitude DECIMAL(10,7) NOT NULL COMMENT '经度',
    latitude DECIMAL(10,7) NOT NULL COMMENT '纬度',
    speed DECIMAL(6,2) COMMENT '速度(km/h)',
    direction DECIMAL(6,2) COMMENT '方向角度',
    altitude DECIMAL(8,2) COMMENT '海拔高度',
    accuracy DECIMAL(6,2) COMMENT '定位精度',
    point_type INT DEFAULT 1 COMMENT '点类型: 1-普通轨迹点 2-关键节点 3-异常点',
    description VARCHAR(200) COMMENT '描述信息',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_task_id (task_id),
    INDEX idx_task_no (task_no),
    INDEX idx_point_time (point_time),
    INDEX idx_point_type (point_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='轨迹点表';

-- 3. 运输事件表
CREATE TABLE IF NOT EXISTS lms_transport_event (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT NOT NULL COMMENT '运输任务ID',
    task_no VARCHAR(32) NOT NULL COMMENT '任务编号',
    event_time DATETIME NOT NULL COMMENT '事件时间',
    event_type INT NOT NULL COMMENT '事件类型: 1-发车 2-到达 3-装货 4-卸货 5-异常 6-休息',
    event_title VARCHAR(100) NOT NULL COMMENT '事件标题',
    event_description VARCHAR(500) COMMENT '事件描述',
    location VARCHAR(200) COMMENT '事件位置',
    longitude DECIMAL(10,7) COMMENT '经度',
    latitude DECIMAL(10,7) COMMENT '纬度',
    operator VARCHAR(50) COMMENT '操作人',
    remark VARCHAR(500) COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    INDEX idx_task_id (task_id),
    INDEX idx_task_no (task_no),
    INDEX idx_event_time (event_time),
    INDEX idx_event_type (event_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运输事件表';

-- 插入测试数据
INSERT INTO lms_transport_task (task_no, order_id, order_no, vehicle_id, driver_name, driver_phone, 
    start_location, end_location, start_longitude, start_latitude, end_longitude, end_latitude,
    planned_start_time, actual_start_time, planned_arrival_time, estimated_arrival_time,
    distance, status, progress, current_location, current_longitude, current_latitude, created_by) VALUES
('TT001', 1, 'ORD001', 1, '张师傅', '13800138001', '北京市海淀区仓库', '上海市浦东新区', 
    116.3074, 39.9042, 121.4737, 31.2304, '2024-06-21 08:00:00', '2024-06-21 08:15:00', 
    '2024-06-22 18:00:00', '2024-06-22 15:30:00', 1200.5, 2, 65, '江苏省南京市', 118.7969, 32.0603, 'system'),
('TT002', 2, 'ORD002', 2, '李师傅', '13800138002', '广州市天河区', '深圳市南山区',
    113.3245, 23.1291, 113.9308, 22.5329, '2024-06-21 09:30:00', '2024-06-21 09:45:00',
    '2024-06-21 15:00:00', '2024-06-21 14:30:00', 120.8, 3, 100, '深圳市南山区', 113.9308, 22.5329, 'system'),
('TT003', 3, 'ORD003', 3, '王师傅', '13800138003', '成都市武侯区', '重庆市渝中区',
    104.0665, 30.5723, 106.5516, 29.5630, '2024-06-21 10:15:00', '2024-06-21 10:30:00',
    '2024-06-21 18:00:00', '2024-06-21 17:45:00', 308.2, 2, 45, '重庆市永川区', 105.8944, 29.3563, 'system');
