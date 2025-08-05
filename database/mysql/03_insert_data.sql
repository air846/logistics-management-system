-- =============================================
-- 物流管理系统初始数据脚本
-- =============================================

USE lms_dev;

-- =============================================
-- 角色数据
-- =============================================

-- 插入默认角色
INSERT INTO lms_role (id, code, name, description, status, sort_order, created_at, updated_at, created_by, updated_by, version, deleted) 
VALUES 
(1, 'ADMIN', '系统管理员', '系统管理员角色，拥有所有权限', 1, 1, NOW(), NOW(), 'system', 'system', 0, false),
(2, 'MANAGER', '业务经理', '业务经理角色，负责业务管理', 1, 2, NOW(), NOW(), 'system', 'system', 0, false),
(3, 'OPERATOR', '操作员', '操作员角色，负责日常操作', 1, 3, NOW(), NOW(), 'system', 'system', 0, false),
(4, 'DRIVER', '司机', '司机角色，负责运输任务', 1, 4, NOW(), NOW(), 'system', 'system', 0, false),
(5, 'WAREHOUSE_KEEPER', '仓库管理员', '仓库管理员角色，负责仓储管理', 1, 5, NOW(), NOW(), 'system', 'system', 0, false);

-- =============================================
-- 权限数据
-- =============================================

-- 插入默认权限
INSERT INTO lms_permission (id, code, name, description, type, parent_id, path, icon, sort_order, status, created_at, updated_at, created_by, updated_by, version, deleted) 
VALUES 
-- 系统管理
(1, 'system:manage', '系统管理', '系统管理权限', 1, NULL, '/system', 'system', 1, 1, NOW(), NOW(), 'system', 'system', 0, false),
(2, 'user:manage', '用户管理', '用户管理权限', 1, 1, '/system/user', 'user', 1, 1, NOW(), NOW(), 'system', 'system', 0, false),
(3, 'role:manage', '角色管理', '角色管理权限', 1, 1, '/system/role', 'role', 2, 1, NOW(), NOW(), 'system', 'system', 0, false),
(4, 'permission:manage', '权限管理', '权限管理权限', 1, 1, '/system/permission', 'permission', 3, 1, NOW(), NOW(), 'system', 'system', 0, false),

-- 订单管理
(10, 'order:manage', '订单管理', '订单管理权限', 1, NULL, '/order', 'order', 2, 1, NOW(), NOW(), 'system', 'system', 0, false),
(11, 'order:create', '创建订单', '创建订单权限', 2, 10, NULL, NULL, 1, 1, NOW(), NOW(), 'system', 'system', 0, false),
(12, 'order:update', '修改订单', '修改订单权限', 2, 10, NULL, NULL, 2, 1, NOW(), NOW(), 'system', 'system', 0, false),
(13, 'order:delete', '删除订单', '删除订单权限', 2, 10, NULL, NULL, 3, 1, NOW(), NOW(), 'system', 'system', 0, false),
(14, 'order:view', '查看订单', '查看订单权限', 2, 10, NULL, NULL, 4, 1, NOW(), NOW(), 'system', 'system', 0, false),
(15, 'order:assign', '分配订单', '分配订单权限', 2, 10, NULL, NULL, 5, 1, NOW(), NOW(), 'system', 'system', 0, false),

-- 仓储管理
(20, 'warehouse:manage', '仓储管理', '仓储管理权限', 1, NULL, '/warehouse', 'warehouse', 3, 1, NOW(), NOW(), 'system', 'system', 0, false),
(21, 'warehouse:create', '创建仓库', '创建仓库权限', 2, 20, NULL, NULL, 1, 1, NOW(), NOW(), 'system', 'system', 0, false),
(22, 'warehouse:update', '修改仓库', '修改仓库权限', 2, 20, NULL, NULL, 2, 1, NOW(), NOW(), 'system', 'system', 0, false),
(23, 'warehouse:delete', '删除仓库', '删除仓库权限', 2, 20, NULL, NULL, 3, 1, NOW(), NOW(), 'system', 'system', 0, false),
(24, 'warehouse:view', '查看仓库', '查看仓库权限', 2, 20, NULL, NULL, 4, 1, NOW(), NOW(), 'system', 'system', 0, false),
(25, 'stock:manage', '库存管理', '库存管理权限', 2, 20, NULL, NULL, 5, 1, NOW(), NOW(), 'system', 'system', 0, false),
(26, 'stock:inbound', '入库操作', '入库操作权限', 2, 20, NULL, NULL, 6, 1, NOW(), NOW(), 'system', 'system', 0, false),
(27, 'stock:outbound', '出库操作', '出库操作权限', 2, 20, NULL, NULL, 7, 1, NOW(), NOW(), 'system', 'system', 0, false),

-- 车辆管理
(30, 'vehicle:manage', '车辆管理', '车辆管理权限', 1, NULL, '/vehicle', 'truck', 4, 1, NOW(), NOW(), 'system', 'system', 0, false),
(31, 'truck:manage', '车辆信息管理', '车辆信息管理权限', 2, 30, NULL, NULL, 1, 1, NOW(), NOW(), 'system', 'system', 0, false),
(32, 'driver:manage', '司机管理', '司机管理权限', 2, 30, NULL, NULL, 2, 1, NOW(), NOW(), 'system', 'system', 0, false),
(33, 'assignment:manage', '任务分配', '任务分配权限', 2, 30, NULL, NULL, 3, 1, NOW(), NOW(), 'system', 'system', 0, false),

-- 轨迹跟踪
(40, 'tracking:manage', '轨迹跟踪', '轨迹跟踪权限', 1, NULL, '/tracking', 'location', 5, 1, NOW(), NOW(), 'system', 'system', 0, false),
(41, 'tracking:view', '查看轨迹', '查看轨迹权限', 2, 40, NULL, NULL, 1, 1, NOW(), NOW(), 'system', 'system', 0, false),
(42, 'tracking:realtime', '实时跟踪', '实时跟踪权限', 2, 40, NULL, NULL, 2, 1, NOW(), NOW(), 'system', 'system', 0, false),

-- 费用结算
(50, 'finance:manage', '费用结算', '费用结算权限', 1, NULL, '/finance', 'money', 6, 1, NOW(), NOW(), 'system', 'system', 0, false),
(51, 'invoice:manage', '发票管理', '发票管理权限', 2, 50, NULL, NULL, 1, 1, NOW(), NOW(), 'system', 'system', 0, false),
(52, 'invoice:create', '开具发票', '开具发票权限', 2, 50, NULL, NULL, 2, 1, NOW(), NOW(), 'system', 'system', 0, false),
(53, 'payment:manage', '付款管理', '付款管理权限', 2, 50, NULL, NULL, 3, 1, NOW(), NOW(), 'system', 'system', 0, false),

-- 统计报表
(60, 'report:manage', '统计报表', '统计报表权限', 1, NULL, '/report', 'chart', 7, 1, NOW(), NOW(), 'system', 'system', 0, false),
(61, 'report:view', '查看报表', '查看报表权限', 2, 60, NULL, NULL, 1, 1, NOW(), NOW(), 'system', 'system', 0, false),
(62, 'report:export', '导出报表', '导出报表权限', 2, 60, NULL, NULL, 2, 1, NOW(), NOW(), 'system', 'system', 0, false);

-- =============================================
-- 角色权限关联数据
-- =============================================

-- 角色权限关联
INSERT INTO lms_role_permission (role_id, permission_id)
VALUES
-- 管理员拥有所有权限
(1, 1), (1, 2), (1, 3), (1, 4), (1, 10), (1, 11), (1, 12), (1, 13), (1, 14), (1, 15),
(1, 20), (1, 21), (1, 22), (1, 23), (1, 24), (1, 25), (1, 26), (1, 27),
(1, 30), (1, 31), (1, 32), (1, 33), (1, 40), (1, 41), (1, 42),
(1, 50), (1, 51), (1, 52), (1, 53), (1, 60), (1, 61), (1, 62),

-- 业务经理权限
(2, 10), (2, 11), (2, 12), (2, 14), (2, 15), (2, 20), (2, 24), (2, 25),
(2, 30), (2, 31), (2, 32), (2, 33), (2, 40), (2, 41), (2, 42),
(2, 50), (2, 51), (2, 52), (2, 53), (2, 60), (2, 61), (2, 62),

-- 操作员权限
(3, 10), (3, 11), (3, 12), (3, 14), (3, 20), (3, 24), (3, 25), (3, 26), (3, 27),
(3, 30), (3, 31), (3, 32), (3, 40), (3, 41),

-- 司机权限
(4, 14), (4, 41),

-- 仓库管理员权限
(5, 20), (5, 21), (5, 22), (5, 24), (5, 25), (5, 26), (5, 27);

-- =============================================
-- 用户数据
-- =============================================

-- 插入默认用户（密码为123456，使用BCrypt加密）
INSERT INTO lms_user (id, username, password, real_name, phone, email, status, created_at, updated_at, created_by, updated_by, version, deleted)
VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKTcn5g6M0E0LYrMVGpqEl7gd09i', '系统管理员', '13800138000', 'admin@lms.com', 1, NOW(), NOW(), 'system', 'system', 0, false),
(2, 'manager', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKTcn5g6M0E0LYrMVGpqEl7gd09i', '业务经理', '13800138001', 'manager@lms.com', 1, NOW(), NOW(), 'system', 'system', 0, false),
(3, 'operator', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKTcn5g6M0E0LYrMVGpqEl7gd09i', '操作员', '13800138002', 'operator@lms.com', 1, NOW(), NOW(), 'system', 'system', 0, false),
(4, 'driver001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKTcn5g6M0E0LYrMVGpqEl7gd09i', '张师傅', '13800138003', 'driver001@lms.com', 1, NOW(), NOW(), 'system', 'system', 0, false),
(5, 'warehouse001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKTcn5g6M0E0LYrMVGpqEl7gd09i', '仓库管理员', '13800138004', 'warehouse001@lms.com', 1, NOW(), NOW(), 'system', 'system', 0, false);

-- 用户角色关联
INSERT INTO lms_user_role (user_id, role_id)
VALUES
(1, 1),  -- admin -> ADMIN
(2, 2),  -- manager -> MANAGER
(3, 3),  -- operator -> OPERATOR
(4, 4),  -- driver001 -> DRIVER
(5, 5);  -- warehouse001 -> WAREHOUSE_KEEPER

-- =============================================
-- 示例业务数据
-- =============================================

-- 仓库数据
INSERT INTO lms_warehouse (id, code, name, address, longitude, latitude, manager_id, manager_name, manager_phone, capacity, used_capacity, type, status, created_at, updated_at, created_by, updated_by, version, deleted)
VALUES
(1, 'WH001', '北京总仓', '北京市朝阳区物流园区1号', 116.4074, 39.9042, 5, '仓库管理员', '13800138004', 10000.00, 0.00, 1, 1, NOW(), NOW(), 'system', 'system', 0, false),
(2, 'WH002', '上海分仓', '上海市浦东新区物流园区2号', 121.4737, 31.2304, NULL, '李管理员', '13800138005', 8000.00, 0.00, 1, 1, NOW(), NOW(), 'system', 'system', 0, false),
(3, 'WH003', '广州冷库', '广州市天河区冷链物流园3号', 113.2644, 23.1291, NULL, '王管理员', '13800138006', 5000.00, 0.00, 2, 1, NOW(), NOW(), 'system', 'system', 0, false);

-- 车辆数据
INSERT INTO lms_truck (id, plate_no, brand, model, type, load_capacity, volume_capacity, length, width, height, fuel_type, purchase_date, mileage, status, created_at, updated_at, created_by, updated_by, version, deleted)
VALUES
(1, '京A12345', '东风', 'DFL1160A', 2, 8.00, 45.00, 8.60, 2.50, 2.80, 2, '2023-01-15', 15000.00, 1, NOW(), NOW(), 'system', 'system', 0, false),
(2, '沪B67890', '解放', 'CA1180P', 2, 10.00, 50.00, 9.00, 2.50, 3.00, 2, '2023-03-20', 12000.00, 1, NOW(), NOW(), 'system', 'system', 0, false),
(3, '粤C11111', '重汽', 'ZZ1257M', 3, 15.00, 75.00, 12.00, 2.50, 3.50, 2, '2023-05-10', 8000.00, 1, NOW(), NOW(), 'system', 'system', 0, false);

-- 司机数据
INSERT INTO lms_driver (id, name, id_card, phone, license_no, license_type, license_issue_date, license_expiry_date, emergency_contact, emergency_phone, hire_date, status, experience_years, safety_score, created_at, updated_at, created_by, updated_by, version, deleted)
VALUES
(1, '张师傅', '110101198001011234', '13800138003', '110101198001011234', 'A2', '2020-01-15', '2026-01-15', '张夫人', '13800138013', '2023-01-01', 1, 15, 95, NOW(), NOW(), 'system', 'system', 0, false),
(2, '李师傅', '310101198502022345', '13800138007', '310101198502022345', 'A2', '2019-03-20', '2025-03-20', '李夫人', '13800138017', '2023-02-01', 1, 12, 98, NOW(), NOW(), 'system', 'system', 0, false),
(3, '王师傅', '440101199003033456', '13800138008', '440101199003033456', 'A2', '2021-05-10', '2027-05-10', '王夫人', '13800138018', '2023-03-01', 1, 8, 92, NOW(), NOW(), 'system', 'system', 0, false);

-- 示例订单数据
INSERT INTO lms_order (id, order_no, customer_id, customer_name, customer_phone, source_address, source_contact, source_phone, destination_address, destination_contact, destination_phone, status, estimated_fee, total_weight, total_volume, required_delivery_time, created_at, updated_at, created_by, updated_by, version, deleted)
VALUES
(1, 'ORD202406210001', 1001, '北京科技有限公司', '010-12345678', '北京市海淀区中关村大街1号', '张经理', '13800001001', '上海市浦东新区陆家嘴环路1000号', '李经理', '13800001002', 1, 1500.00, 500.000, 2.500, '2024-06-25 18:00:00', NOW(), NOW(), 'admin', 'admin', 0, false),
(2, 'ORD202406210002', 1002, '上海贸易公司', '021-87654321', '上海市黄浦区南京东路200号', '王总', '13800002001', '广州市天河区珠江新城300号', '刘总', '13800002002', 2, 2000.00, 800.000, 4.000, '2024-06-26 16:00:00', NOW(), NOW(), 'manager', 'manager', 0, false);
