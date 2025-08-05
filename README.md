# 物流管理系统 (Logistics Management System)

## 项目简介

物流管理系统是一个基于Spring Boot 3.x和Vue 3的现代化物流管理平台，提供订单管理、仓储管理、运输调度、轨迹跟踪、费用结算等核心功能。

## 技术栈

### 后端技术
- **框架**: Spring Boot 3.2.0 + JDK 17
- **数据库**: MySQL 8.0 + Redis 7
- **消息队列**: RabbitMQ
- **安全**: Spring Security + JWT
- **文档**: SpringDoc OpenAPI 3
- **工具**: Lombok, MapStruct, Hibernate Validator

### 前端技术
- **框架**: Vue 3 + TypeScript
- **构建**: Vite
- **UI组件**: Element Plus
- **状态管理**: Pinia
- **HTTP客户端**: Axios
- **图表**: ECharts

## 项目结构

```
logistics-management-system/
├── docs/                           # 项目文档
├── lms-common/                     # 通用模块
│   └── src/main/java/com/lms/common/
│       ├── constant/               # 常量定义
│       ├── exception/              # 异常类
│       ├── response/               # 响应类
│       └── util/                   # 工具类
├── lms-domain/                     # 领域模型
│   └── src/main/java/com/lms/domain/
│       ├── entity/                 # 实体类
│       ├── repository/             # 仓储接口
│       └── service/                # 领域服务
├── lms-infrastructure/             # 基础设施
│   └── src/main/java/com/lms/infrastructure/
│       ├── repository/             # 仓储实现
│       ├── cache/                  # 缓存实现
│       └── mq/                     # 消息队列
├── lms-application/                # 应用服务
│   └── src/main/java/com/lms/application/
│       ├── service/                # 应用服务
│       ├── dto/                    # 数据传输对象
│       └── security/               # 安全配置
└── lms-web/                        # Web层
    └── src/main/java/com/lms/
        ├── controller/             # 控制器
        ├── config/                 # 配置类
        └── LmsApplication.java     # 启动类
```

## 快速开始

### 环境要求
- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 7+
- RabbitMQ 3.12+

### 数据库准备
1. 创建数据库
```sql
CREATE DATABASE lms_dev CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 配置数据库连接
修改 `lms-web/src/main/resources/application-dev.yml` 中的数据库配置

### 启动应用
1. 克隆项目
```bash
git clone <repository-url>
cd logistics-management-system
```

2. 编译项目
```bash
mvn clean compile
```

3. 启动应用
```bash
mvn spring-boot:run -pl lms-web
```

4. 访问应用
- 应用地址: http://localhost:8080/api
- API文档: http://localhost:8080/api/swagger-ui.html
- 健康检查: http://localhost:8080/api/health
- Spring Actuator: http://localhost:8080/api/actuator/health

### 测试账号
系统已预置以下测试账号（密码均为：123456）：
- 管理员：admin / 123456
- 业务经理：manager / 123456
- 操作员：operator / 123456

### API测试示例
1. 健康检查
```bash
curl -X GET http://localhost:8080/api/health
```

2. 用户登录
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'
```

3. 获取用户信息（需要先登录获取token）
```bash
curl -X GET http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### 运行测试
```bash
# 运行所有测试
mvn test

# 运行特定模块测试
mvn test -pl lms-web
```

## 🎨 前端启动

### 环境要求
- Node.js 16+
- npm/yarn/pnpm

### 启动前端
```bash
# 进入前端目录
cd lms-frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端应用将在 http://localhost:3000 启动

### 前端特性
- ✅ Vue 3 + TypeScript + Element Plus
- ✅ 响应式设计，支持移动端
- ✅ 用户认证和权限控制
- ✅ 仪表盘数据展示
- ✅ 自动代理后端API
- 🚧 业务模块开发中

### 完整启动流程
1. **启动后端服务**:
   ```bash
   mvn spring-boot:run -pl lms-web
   ```
   后端服务: http://localhost:8080

2. **启动前端应用**:
   ```bash
   cd lms-frontend
   npm run dev
   ```
   前端应用: http://localhost:3000

3. **访问系统**:
   - 前端地址: http://localhost:3000
   - 默认账号: admin / 123456

## 核心功能模块

### 1. 用户与权限管理
- 用户注册、登录、注销
- 基于RBAC的权限控制
- JWT无状态认证

### 2. 订单管理
- 订单创建、查询、修改
- 订单状态流转
- 订单分配与调度

### 3. 仓储管理
- 仓库信息管理
- 库存管理
- 入库出库操作

### 4. 车辆与司机管理
- 车辆信息维护
- 司机信息管理
- 车辆司机分配

### 5. 运输调度
- 路线规划
- 任务分配
- 调度优化

### 6. 轨迹跟踪
- GPS轨迹数据接收
- 实时位置跟踪
- 历史轨迹查询

### 7. 费用结算
- 运费计算
- 发票管理
- 支付结算

### 8. 统计报表
- 业务KPI统计
- 数据可视化
- 报表导出

## 开发指南

### 代码规范
- 遵循阿里巴巴Java开发手册
- 使用Lombok减少样板代码
- 使用MapStruct进行对象映射
- 统一异常处理和响应格式

### 测试策略
- 单元测试覆盖率 ≥ 80%
- 使用Testcontainers进行集成测试
- Mock外部依赖

### API设计
- RESTful API设计
- 统一响应格式
- 完整的OpenAPI文档

## 部署说明

### Docker部署
```bash
# 构建镜像
mvn clean package -Pprod
docker build -t lms:latest .

# 启动服务
docker-compose up -d
```

### 环境配置
- 开发环境: application-dev.yml
- 测试环境: application-test.yml  
- 生产环境: application-prod.yml

## 监控与运维

### 健康检查
- Spring Actuator健康端点
- 自定义健康检查指标

### 日志管理
- 结构化日志输出
- 链路追踪支持
- 日志级别动态调整

### 性能监控
- Prometheus指标收集
- Grafana可视化监控
- JVM性能监控

## 贡献指南

1. Fork项目
2. 创建特性分支
3. 提交代码
4. 创建Pull Request

## 许可证

本项目采用MIT许可证，详见LICENSE文件。

## 联系方式

- 项目维护者: LMS Team
- 邮箱: lms@example.com
- 问题反馈: [GitHub Issues](https://github.com/your-org/lms/issues)
