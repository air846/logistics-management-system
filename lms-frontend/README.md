# 物流管理系统前端

基于 Vue 3 + TypeScript + Element Plus 的现代化前端应用。

## 🚀 快速开始

### 环境要求
- Node.js 16+
- npm 或 yarn 或 pnpm

### 安装依赖
```bash
cd lms-frontend
npm install
# 或
yarn install
# 或
pnpm install
```

### 启动开发服务器
```bash
npm run dev
# 或
yarn dev
# 或
pnpm dev
```

应用将在 http://localhost:3000 启动

### 构建生产版本
```bash
npm run build
# 或
yarn build
# 或
pnpm build
```

## 📁 项目结构

```
lms-frontend/
├── public/                 # 静态资源
├── src/
│   ├── api/               # API接口
│   ├── components/        # 公共组件
│   ├── layout/           # 布局组件
│   ├── router/           # 路由配置
│   ├── stores/           # 状态管理
│   ├── styles/           # 全局样式
│   ├── types/            # TypeScript类型定义
│   ├── utils/            # 工具函数
│   ├── views/            # 页面组件
│   ├── App.vue           # 根组件
│   └── main.ts           # 入口文件
├── index.html            # HTML模板
├── package.json          # 项目配置
├── tsconfig.json         # TypeScript配置
└── vite.config.ts        # Vite配置
```

## 🛠️ 技术栈

- **框架**: Vue 3
- **语言**: TypeScript
- **构建工具**: Vite
- **UI库**: Element Plus
- **状态管理**: Pinia
- **路由**: Vue Router
- **HTTP客户端**: Axios
- **图表**: ECharts
- **样式**: SCSS

## 🔧 开发配置

### 代理配置
开发环境下，前端请求会自动代理到后端服务：
- 前端地址: http://localhost:3000
- 后端地址: http://localhost:8080
- API代理: `/api` -> `http://localhost:8080/api`

### 环境变量
可以创建 `.env.local` 文件配置环境变量：
```bash
# API基础URL
VITE_API_BASE_URL=http://localhost:8080/api

# 应用标题
VITE_APP_TITLE=物流管理系统
```

## 👥 默认账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | 123456 | 系统管理员 |
| manager | 123456 | 业务经理 |
| operator | 123456 | 操作员 |

## 📱 功能模块

- ✅ **用户认证**: 登录/登出/权限控制
- ✅ **仪表盘**: 数据统计和图表展示
- 🚧 **订单管理**: 订单CRUD和状态管理
- 🚧 **仓储管理**: 仓库和库存管理
- 🚧 **车辆管理**: 车辆和司机管理
- 🚧 **轨迹跟踪**: 实时位置跟踪
- 🚧 **费用结算**: 发票和付款管理
- 🚧 **系统管理**: 用户和权限管理

## 🎨 UI特性

- 响应式设计，支持多种屏幕尺寸
- 暗色主题支持
- 侧边栏折叠/展开
- 面包屑导航
- 加载进度条
- 统一的错误处理

## 🔍 开发指南

### 添加新页面
1. 在 `src/views/` 下创建页面组件
2. 在 `src/router/index.ts` 中添加路由配置
3. 在布局组件中添加菜单项

### API调用
```typescript
import request from '@/api/request'

// GET请求
const getData = () => {
  return request.get('/api/data')
}

// POST请求
const createData = (data: any) => {
  return request.post('/api/data', data)
}
```

### 状态管理
```typescript
import { defineStore } from 'pinia'

export const useExampleStore = defineStore('example', () => {
  const data = ref([])
  
  const fetchData = async () => {
    // 获取数据逻辑
  }
  
  return {
    data,
    fetchData
  }
})
```

## 📝 代码规范

- 使用 ESLint + Prettier 进行代码格式化
- 组件名使用 PascalCase
- 文件名使用 kebab-case
- 变量名使用 camelCase
- 常量使用 UPPER_SNAKE_CASE

## 🚀 部署

### 构建
```bash
npm run build
```

### 部署到Nginx
```nginx
server {
    listen 80;
    server_name your-domain.com;
    root /path/to/dist;
    index index.html;
    
    location / {
        try_files $uri $uri/ /index.html;
    }
    
    location /api {
        proxy_pass http://backend-server:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

## 📞 技术支持

如有问题，请检查：
1. Node.js版本是否为16+
2. 依赖是否正确安装
3. 后端服务是否正常运行
4. 网络代理配置是否正确
