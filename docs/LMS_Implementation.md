# 物流管理系统实现文档

## 目录
1. 项目概述  
2. 系统目标与业务流程  
3. 技术选型  
4. 总体架构设计  
5. 功能模块设计  
6. 数据库设计  
7. REST API 设计  
8. 权限与安全设计  
9. 日志、监控与审计  
10. 自动化测试策略  
11. 部署运维方案  
12. 开发里程碑与分工  
13. 风险及应对  

---

## 1. 项目概述
- **名称**：物流管理系统 (Logistics Management System, LMS)  
- **目标用户**：物流企业调度员、仓库管理员、司机、财务人员、管理层  
- **主要能力**：订单管理、仓储管理、运输调度、轨迹跟踪、费用结算、统计报表  

## 2. 系统目标与业务流程
- **订单生命周期**：创建 → 仓储分配 → 车辆/司机分配 → 在途跟踪 → 送达签收 → 费用结算  
- **关键指标 (KPI)**：  
  - 订单处理时效 ≤ 5 min  
  - 轨迹上报频率 ≤ 30 s  
  - 日订单量设计峰值 50 k  

## 3. 技术选型
### Back-End
- JDK 17 + Spring Boot 3.x + Maven  
- Spring Web / Spring Data JPA / Spring Validation  
- Spring Security + JWT（无状态认证）  
- MySQL 8  
- Redis 7（缓存 & 分布式锁）  
- RabbitMQ（异步事件 / 轨迹上报）  
- Lombok / MapStruct / Hibernate Validator  
- SLF4J + Logback  
- SpringDoc OpenAPI 3  
- Spring Actuator  

### Front-End
- Vue 3 + TypeScript  
- Vite (构建)  
- Element Plus (UI)  
- Pinia (状态管理)  
- Axios (HTTP)  
- ECharts (报表)  

### DevOps
- Git + GitFlow  
- Docker / Docker-Compose  
- Nginx 1.24  
- Jenkins / GitHub Actions (CI/CD)  
- Prometheus + Grafana（监控）  
- SonarQube（代码质量）  

## 4. 总体架构设计
- 前后端分离，REST + JSON 通讯  
- 分层：UI → (可选 BFF) → Service → Repository → DB/Cache  
- 横切关注：日志、异常、权限、监控  
- 拓展性：领域划分 + Maven 多模块  

```mermaid
graph TD
  Browser -->|HTTPS| Nginx
  Nginx --> VueApp
  Nginx -->|/api| SpringBoot
  subgraph SpringBoot
    Controller --> Service --> Repository --> MySQL
    Service --> Redis
    Service --> RabbitMQ
  end
  GPSDevice -->|MQTT/HTTP| RabbitMQ
```

## 5. 功能模块设计
A. 用户与权限 (User, Role, Permission)  
B. 订单管理 (Order, OrderItem)  
C. 仓储管理 (Warehouse, Stock, Inbound, Outbound)  
D. 车辆与司机 (Truck, Driver, Assignment)  
E. 运输调度 (Route, Schedule)  
F. 轨迹跟踪 (TrackingPoint, Status)  
G. 费用结算 (Invoice, Payment)  
H. 统计报表 (Dashboard, KPI)  
I. 系统配置 (Dictionary, Param)  

## 6. 数据库设计（核心表）
| 表 | 字段（节选） |
|----|--------------|
| **User** | id, username, password, salt, phone, status, created_at, … |
| **Role** | id, name, desc |
| **User_Role** | user_id, role_id |
| **Order** | id, order_no, customer_id, src_addr, dest_addr, status, fee_est, fee_final, created_at, … |
| **Order_Item** | id, order_id, sku, qty, weight, volume |
| **Warehouse** | id, name, address, manager_id, … |
| **Stock** | id, warehouse_id, sku, qty_available, qty_reserved |
| **Truck** | id, plate_no, model, capacity, status |
| **Driver** | id, name, phone, license, status |
| **Assignment** | id, order_id, truck_id, driver_id, start_time, end_time, status |
| **Tracking_Point** | id, assignment_id, lat, lng, speed, ts |
| **Invoice** | id, order_id, amount, status, issued_at, paid_at |

> 注：所有表均包含 `created_by / updated_by / version` 字段以支持审计与乐观锁。

## 7. REST API 设计（示例）
- **认证**  
  - `POST /api/auth/login` → 返回 JWT
- **订单**  
  - `GET /api/orders?page=&size=&status=`  
  - `POST /api/orders` (JSON Body)  
  - `PUT /api/orders/{id}/assign` (truckId, driverId)  
  - `GET /api/orders/{id}/tracking` → 轨迹点列表  
- **仓储**  
  - `GET /api/warehouses/{id}/stocks`  
- **报表**  
  - `GET /api/reports/kpi?from=&to=`  

所有接口返回统一结构：
```json
{
  "code": 0,
  "msg": "success",
  "data": { … },
  "traceId": "d12f…"
}
```

## 8. 权限与安全设计
- **登录方式**：用户名/密码 → BCrypt + JWT（15 min 有效 + Refresh Token）  
- **RBAC**：注解 `@PreAuthorize("hasRole('ADMIN')")`  
- **敏感数据脱敏**：手机号 & 车牌返回后四位  
- **日志链路追踪**：MDC 注入 `traceId` → 前端拦截器添加请求头  

## 9. 日志、监控与审计
- **日志**：Logback  
  - `app.log`（INFO）  
  - `error.log`（ERROR）  
  - `trace.log`（DEBUG/TRACE，按需开启）  
- **日志格式**：JSON，字段包含 `timestamp/level/traceId/service/…`  
- **集中日志**：Kafka/ELK（可选）  
- **健康检测**：Spring Actuator 暴露 `/health` `/metrics`  
- **监控**：Prometheus Scrape → Grafana Dashboards  
- **审计**：JPA `@CreatedDate` / `@LastModifiedDate` + 自定义 `AuditorAware`  

## 10. 自动化测试策略
- **单元测试**：JUnit 5 + Mockito，覆盖率 ≥ 80 %  
- **集成测试**：Testcontainers (MySQL、Redis)  
- **UI 测试**：Cypress（登录、主流程）  
- **性能测试**：JMeter（高峰 50 k 订单）  
- **安全测试**：OWASP Zap 自动扫描  

## 11. 部署运维方案
- **环境划分**：`dev` / `test` / `prod`（分支 + 配置中心）  
- **镜像构建**：`mvn clean package -Pprod && docker build …`  
- `docker-compose.yml` 服务：  
  - `lms-mysql`  
  - `lms-redis`  
  - `lms-rabbit`  
  - `lms-backend` (Spring Boot)  
  - `lms-frontend` (Nginx + Vue 静态资源)  
- **CI/CD**：Push → 单元测试 → 镜像 → 自动部署至测试服务器  
- **滚动发布**：蓝绿 / 金丝雀，使用 Nginx Upstream  

## 12. 开发里程碑与分工（示例）
| Sprint | 周期 | 关键交付物 | 负责人 |
|--------|------|------------|--------|
| 1 | 1-2 | 项目脚手架、登录模块 | BE1 / FE1 |
| 2 | 3-4 | 订单 & 仓储 CRUD + 列表页 | BE2 / FE2 |
| 3 | 5-6 | 调度 & 轨迹、地图展示 | BE1 / FE3 |
| 4 | 7-8 | 费用结算、报表 | BE2 / FE1 |
| 5 | 9-10 | 性能优化、自动化测试 | QA / DevOps |
| 6 | 11-12 | 上线准备、文档完善 | 全体 |

## 13. 风险及应对
- **GPS 轨迹数据量大** → 分表分库 & 压缩存储 (TSDB)  
- **高并发库存扣减** → Redis + Lua 原子脚本  
- **司机端网络不稳定** → 离线缓存 & 重试队列  
- **法规合规要求** → 隐私脱敏 & 安全扫描  

---

## 附录：关键代码片段示例
```java
// OrderController.java (片段)
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/orders")
public class OrderController {

  private final OrderService orderService;

  /**
   * 创建订单
   */
  @PostMapping
  public ApiResp<Long> create(@Valid @RequestBody OrderDTO dto) {
      long id = orderService.create(dto);
      log.info("create order: {}", id);
      return ApiResp.ok(id);
  }
}
```

```typescript
// src/api/order.ts
import request from '@/utils/request'

export function fetchOrders(params: any) {
  return request.get('/orders', { params })
}
```

> **提示**：本文件可作为需求评审、架构设计及项目立项的依据，后续迭代请在同目录补充更新。 