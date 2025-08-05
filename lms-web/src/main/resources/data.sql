-- 初始化数据脚本

-- 插入默认角色
INSERT IGNORE INTO lms_role (id, code, name, description, status, sort_order, created_at, updated_at, created_by, updated_by, version, deleted)
VALUES
(1, 'ADMIN', 'System Admin', 'System administrator role with all permissions', 1, 1, NOW(), NOW(), 'system', 'system', 0, false),
(2, 'MANAGER', 'Business Manager', 'Business manager role for business management', 1, 2, NOW(), NOW(), 'system', 'system', 0, false),
(3, 'OPERATOR', 'Operator', 'Operator role for daily operations', 1, 3, NOW(), NOW(), 'system', 'system', 0, false),
(4, 'DRIVER', 'Driver', 'Driver role for transportation tasks', 1, 4, NOW(), NOW(), 'system', 'system', 0, false);

-- 插入默认权限
INSERT IGNORE INTO lms_permission (id, code, name, description, type, parent_id, path, icon, sort_order, status, created_at, updated_at, created_by, updated_by, version, deleted)
VALUES
-- 系统管理
(1, 'system:manage', 'System Management', 'System management permission', 1, NULL, '/system', 'system', 1, 1, NOW(), NOW(), 'system', 'system', 0, false),
(2, 'user:manage', 'User Management', 'User management permission', 1, 1, '/system/user', 'user', 1, 1, NOW(), NOW(), 'system', 'system', 0, false),
(3, 'role:manage', 'Role Management', 'Role management permission', 1, 1, '/system/role', 'role', 2, 1, NOW(), NOW(), 'system', 'system', 0, false),

-- 订单管理
(10, 'order:manage', 'Order Management', 'Order management permission', 1, NULL, '/order', 'order', 2, 1, NOW(), NOW(), 'system', 'system', 0, false),
(11, 'order:create', 'Create Order', 'Create order permission', 2, 10, NULL, NULL, 1, 1, NOW(), NOW(), 'system', 'system', 0, false),
(12, 'order:update', 'Update Order', 'Update order permission', 2, 10, NULL, NULL, 2, 1, NOW(), NOW(), 'system', 'system', 0, false),
(13, 'order:delete', 'Delete Order', 'Delete order permission', 2, 10, NULL, NULL, 3, 1, NOW(), NOW(), 'system', 'system', 0, false),
(14, 'order:view', 'View Order', 'View order permission', 2, 10, NULL, NULL, 4, 1, NOW(), NOW(), 'system', 'system', 0, false),

-- 仓储管理
(20, 'warehouse:manage', 'Warehouse Management', 'Warehouse management permission', 1, NULL, '/warehouse', 'warehouse', 3, 1, NOW(), NOW(), 'system', 'system', 0, false),
(21, 'warehouse:create', 'Create Warehouse', 'Create warehouse permission', 2, 20, NULL, NULL, 1, 1, NOW(), NOW(), 'system', 'system', 0, false),
(22, 'warehouse:update', 'Update Warehouse', 'Update warehouse permission', 2, 20, NULL, NULL, 2, 1, NOW(), NOW(), 'system', 'system', 0, false),
(23, 'stock:manage', 'Stock Management', 'Stock management permission', 2, 20, NULL, NULL, 3, 1, NOW(), NOW(), 'system', 'system', 0, false),

-- 车辆管理
(30, 'vehicle:manage', 'Vehicle Management', 'Vehicle management permission', 1, NULL, '/vehicle', 'truck', 4, 1, NOW(), NOW(), 'system', 'system', 0, false),
(31, 'truck:manage', 'Truck Management', 'Truck management permission', 2, 30, NULL, NULL, 1, 1, NOW(), NOW(), 'system', 'system', 0, false),
(32, 'driver:manage', 'Driver Management', 'Driver management permission', 2, 30, NULL, NULL, 2, 1, NOW(), NOW(), 'system', 'system', 0, false);

-- 角色权限关联
INSERT IGNORE INTO lms_role_permission (role_id, permission_id) 
VALUES 
-- 管理员拥有所有权限
(1, 1), (1, 2), (1, 3), (1, 10), (1, 11), (1, 12), (1, 13), (1, 14),
(1, 20), (1, 21), (1, 22), (1, 23), (1, 30), (1, 31), (1, 32),

-- 业务经理权限
(2, 10), (2, 11), (2, 12), (2, 14), (2, 20), (2, 23), (2, 30), (2, 31), (2, 32),

-- 操作员权限
(3, 10), (3, 11), (3, 12), (3, 14), (3, 20), (3, 23),

-- 司机权限
(4, 14);

-- 插入默认用户（密码为123456，使用BCrypt加密）
INSERT IGNORE INTO lms_user (id, username, password, real_name, phone, email, status, created_at, updated_at, created_by, updated_by, version, deleted)
VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKTcn5g6M0E0LYrMVGpqEl7gd09i', 'System Admin', '13800138000', 'admin@lms.com', 1, NOW(), NOW(), 'system', 'system', 0, false),
(2, 'manager', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKTcn5g6M0E0LYrMVGpqEl7gd09i', 'Business Manager', '13800138001', 'manager@lms.com', 1, NOW(), NOW(), 'system', 'system', 0, false),
(3, 'operator', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKTcn5g6M0E0LYrMVGpqEl7gd09i', 'Operator', '13800138002', 'operator@lms.com', 1, NOW(), NOW(), 'system', 'system', 0, false);

-- 用户角色关联
INSERT IGNORE INTO lms_user_role (user_id, role_id) 
VALUES 
(1, 1),  -- admin -> ADMIN
(2, 2),  -- manager -> MANAGER  
(3, 3);  -- operator -> OPERATOR
