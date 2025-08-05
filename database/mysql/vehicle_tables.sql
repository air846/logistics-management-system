-- 创建车辆表
CREATE TABLE IF NOT EXISTS lms_vehicle (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_no VARCHAR(32) NOT NULL UNIQUE,
    license_plate VARCHAR(20) NOT NULL UNIQUE,
    vehicle_type INT NOT NULL,
    brand VARCHAR(50),
    model VARCHAR(50),
    color VARCHAR(20),
    engine_no VARCHAR(50),
    vin VARCHAR(50),
    load_capacity DECIMAL(8,2),
    cargo_volume DECIMAL(8,2),
    fuel_type INT,
    purchase_date DATE,
    purchase_price DECIMAL(12,2),
    driver_id BIGINT,
    driver_name VARCHAR(50),
    driver_phone VARCHAR(20),
    status INT NOT NULL DEFAULT 1,
    current_location VARCHAR(200),
    longitude DECIMAL(10,7),
    latitude DECIMAL(10,7),
    total_mileage DECIMAL(10,2),
    inspection_expire_date DATE,
    insurance_expire_date DATE,
    remark VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_vehicle_no (vehicle_no),
    INDEX idx_license_plate (license_plate),
    INDEX idx_driver_id (driver_id),
    INDEX idx_vehicle_type (vehicle_type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入示例车辆数据
INSERT IGNORE INTO lms_vehicle (id, vehicle_no, license_plate, vehicle_type, brand, model, color, engine_no, vin, load_capacity, cargo_volume, fuel_type, purchase_date, purchase_price, driver_id, driver_name, driver_phone, status, current_location, longitude, latitude, total_mileage, inspection_expire_date, insurance_expire_date, remark, created_by, updated_by, created_at, updated_at, version, deleted) VALUES
(1, 'VH001', '京A12345', 1, '东风', 'DFA1040SJ11D2', '白色', 'DFA1040001', 'LGDFA1040001', 2.50, 12.00, 2, '2022-01-15', 120000.00, 1001, '张师傅', '13800138001', 1, '北京市朝阳区建国路88号', 116.397128, 39.916527, 25000.50, '2025-01-15', '2024-12-31', '小型货车，状态良好', 'admin', 'admin', NOW(), NOW(), 1, false),
(2, 'VH002', '沪B67890', 2, '解放', 'CA1180P62K1L4A1E5', '蓝色', 'CA1180001', 'LGCA1180001', 8.00, 35.00, 2, '2021-08-20', 280000.00, 1002, '李师傅', '13800138002', 2, '上海市浦东新区张江高科技园区', 121.473701, 31.230416, 45000.80, '2024-08-20', '2024-10-15', '中型货车，正在运输中', 'admin', 'admin', NOW(), NOW(), 1, false),
(3, 'VH003', '粤C11111', 3, '重汽', 'ZZ1257N4641W', '红色', 'ZZ1257001', 'LGZZ1257001', 25.00, 80.00, 2, '2020-12-10', 450000.00, 1003, '王师傅', '13800138003', 1, '广州市天河区珠江新城', 113.280637, 23.125178, 78000.20, '2024-12-10', '2024-11-30', '大型货车，载重能力强', 'admin', 'admin', NOW(), NOW(), 1, false),
(4, 'VH004', '浙D22222', 5, '福田', 'BJ5049XLC-F1', '白色', 'BJ5049001', 'LGBJ5049001', 3.50, 18.00, 2, '2023-03-25', 180000.00, 1004, '赵师傅', '13800138004', 1, '杭州市西湖区文三路', 120.153576, 30.287459, 12000.30, '2026-03-25', '2025-03-20', '冷藏车，适合生鲜运输', 'admin', 'admin', NOW(), NOW(), 1, false),
(5, 'VH005', '川E33333', 4, '江淮', 'HFC1061P91K1C2V', '绿色', 'HFC1061001', 'LGHFC1061001', 5.00, 25.00, 2, '2022-06-18', 160000.00, 1005, '孙师傅', '13800138005', 3, '成都市高新区天府大道', 104.065735, 30.659462, 32000.60, '2025-06-18', '2024-12-15', '厢式货车，维修中', 'admin', 'admin', NOW(), NOW(), 1, false),
(6, 'VH006', '鲁F44444', 1, '五菱', 'LZW1020SBQY', '银色', 'LZW1020001', 'LGLZW1020001', 1.50, 8.00, 1, '2023-09-12', 80000.00, NULL, NULL, NULL, 1, '济南市历下区经十路', 117.000923, 36.675807, 8000.10, '2026-09-12', '2025-09-10', '小型货车，暂无驾驶员', 'admin', 'admin', NOW(), NOW(), 1, false),
(7, 'VH007', '陕G55555', 6, '陕汽', 'SX5257GJYDR384', '黄色', 'SX5257001', 'LGSX5257001', 15.00, 45.00, 2, '2021-11-08', 380000.00, 1006, '周师傅', '13800138006', 1, '西安市雁塔区高新路', 108.948024, 34.259446, 55000.90, '2024-11-08', '2024-09-30', '危险品运输车，有特殊资质', 'admin', 'admin', NOW(), NOW(), 1, false),
(8, 'VH008', '苏H66666', 2, '东风', 'DFL1160BX1V', '白色', 'DFL1160001', 'LGDFL1160001', 6.50, 28.00, 3, '2023-05-30', 220000.00, 1007, '吴师傅', '13800138007', 1, '南京市建邺区江东中路', 118.767413, 32.041544, 15000.40, '2026-05-30', '2025-05-25', '电动货车，环保节能', 'admin', 'admin', NOW(), NOW(), 1, false);

-- 车辆类型说明
-- 1: 小型货车
-- 2: 中型货车  
-- 3: 大型货车
-- 4: 厢式货车
-- 5: 冷藏车
-- 6: 危险品运输车

-- 燃油类型说明
-- 1: 汽油
-- 2: 柴油
-- 3: 电动
-- 4: 混合动力
-- 5: 液化天然气
-- 6: 压缩天然气

-- 车辆状态说明
-- 1: 可用
-- 2: 使用中
-- 3: 维修中
-- 4: 停用
-- 5: 年检中
