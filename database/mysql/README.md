# 物流管理系统 MySQL 数据库脚本

## 📁 文件说明

| 文件名 | 说明 |
|--------|------|
| `01_create_database.sql` | 创建数据库和用户 |
| `02_create_tables.sql` | 创建所有表结构 |
| `03_insert_data.sql` | 插入初始数据 |
| `install.sql` | 完整安装脚本（一键执行） |

## 🚀 快速安装

### 方法1：一键安装（推荐）
```bash
# 进入MySQL命令行
mysql -u root -p

# 执行完整安装脚本
mysql> source /path/to/database/mysql/install.sql;
```

### 方法2：分步安装
```bash
# 1. 创建数据库
mysql -u root -p < 01_create_database.sql

# 2. 创建表结构
mysql -u root -p < 02_create_tables.sql

# 3. 插入初始数据
mysql -u root -p < 03_insert_data.sql
```

## 📊 数据库结构

### 核心表说明

#### 用户管理
- `lms_user` - 用户表
- `lms_role` - 角色表
- `lms_permission` - 权限表
- `lms_user_role` - 用户角色关联表
- `lms_role_permission` - 角色权限关联表

#### 订单管理
- `lms_order` - 订单表
- `lms_order_item` - 订单明细表

#### 仓储管理
- `lms_warehouse` - 仓库表
- `lms_stock` - 库存表

#### 车辆管理
- `lms_truck` - 车辆表
- `lms_driver` - 司机表

#### 任务调度
- `lms_assignment` - 任务分配表
- `lms_tracking_point` - 轨迹跟踪表

#### 费用结算
- `lms_invoice` - 发票表

## 👥 默认用户账号

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| admin | 123456 | 系统管理员 | 拥有所有权限 |
| manager | 123456 | 业务经理 | 业务管理权限 |
| operator | 123456 | 操作员 | 日常操作权限 |
| driver001 | 123456 | 司机 | 司机权限 |
| warehouse001 | 123456 | 仓库管理员 | 仓储管理权限 |

## 🔧 配置说明

### 数据库配置
- **数据库名**: `lms_dev`
- **字符集**: `utf8mb4`
- **排序规则**: `utf8mb4_unicode_ci`
- **引擎**: `InnoDB`

### 连接配置
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/lms_dev?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver
```

## 🛠️ 维护操作

### 备份数据库
```bash
mysqldump -u root -p lms_dev > lms_backup_$(date +%Y%m%d_%H%M%S).sql
```

### 恢复数据库
```bash
mysql -u root -p lms_dev < lms_backup_20240621_143000.sql
```

### 清空数据（保留结构）
```sql
-- 禁用外键检查
SET FOREIGN_KEY_CHECKS = 0;

-- 清空所有表数据
TRUNCATE TABLE lms_tracking_point;
TRUNCATE TABLE lms_invoice;
TRUNCATE TABLE lms_assignment;
TRUNCATE TABLE lms_stock;
TRUNCATE TABLE lms_order_item;
TRUNCATE TABLE lms_order;
TRUNCATE TABLE lms_driver;
TRUNCATE TABLE lms_truck;
TRUNCATE TABLE lms_warehouse;
TRUNCATE TABLE lms_user_role;
TRUNCATE TABLE lms_role_permission;
TRUNCATE TABLE lms_user;
TRUNCATE TABLE lms_permission;
TRUNCATE TABLE lms_role;

-- 启用外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- 重新插入初始数据
SOURCE 03_insert_data.sql;
```

## ⚠️ 注意事项

1. **权限设置**: 确保MySQL用户有足够的权限创建数据库和表
2. **字符编码**: 建议使用utf8mb4字符集以支持完整的Unicode字符
3. **时区设置**: 脚本中使用了NOW()函数，请确保MySQL时区设置正确
4. **外键约束**: 删除数据时注意外键约束关系
5. **密码安全**: 生产环境请修改默认密码

## 🔍 验证安装

安装完成后，可以执行以下SQL验证：

```sql
-- 检查数据库
SHOW DATABASES LIKE 'lms_dev';

-- 检查表结构
USE lms_dev;
SHOW TABLES;

-- 检查用户数据
SELECT username, real_name FROM lms_user WHERE deleted = false;

-- 检查角色权限
SELECT r.name AS role_name, p.name AS permission_name 
FROM lms_role r 
JOIN lms_role_permission rp ON r.id = rp.role_id 
JOIN lms_permission p ON rp.permission_id = p.id 
WHERE r.code = 'ADMIN';
```

## 📞 技术支持

如果在安装过程中遇到问题，请检查：
1. MySQL版本是否为8.0+
2. 用户权限是否足够
3. 字符集设置是否正确
4. 脚本路径是否正确
