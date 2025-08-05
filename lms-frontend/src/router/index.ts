import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'

NProgress.configure({ showSpinner: false })

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login.vue'),
      meta: { title: '登录', requiresAuth: false }
    },
    {
      path: '/',
      name: 'Layout',
      component: () => import('@/layout/index.vue'),
      redirect: '/dashboard',
      meta: { requiresAuth: true },
      children: [
        {
          path: '/dashboard',
          name: 'Dashboard',
          component: () => import('@/views/Dashboard.vue'),
          meta: { title: '仪表盘', icon: 'Dashboard' }
        },
        {
          path: '/order',
          name: 'Order',
          component: () => import('@/views/order/index.vue'),
          meta: { title: '订单管理', icon: 'Document' }
        },
        {
          path: '/vehicle',
          name: 'Vehicle',
          component: () => import('@/views/vehicle/VehicleList.vue'),
          meta: { title: '车辆管理', icon: 'Truck' }
        },
        {
          path: '/tracking',
          name: 'Tracking',
          component: () => import('@/views/tracking/index.vue'),
          meta: { title: '轨迹跟踪', icon: 'Location' }
        },
        {
          path: '/finance',
          name: 'Finance',
          component: () => import('@/views/finance/index.vue'),
          meta: { title: '费用结算', icon: 'Money' }
        },
        {
          path: '/system',
          name: 'System',
          component: () => import('@/views/system/index.vue'),
          meta: { title: '系统管理', icon: 'Setting' }
        },
        {
          path: '/test',
          name: 'Test',
          component: () => import('@/views/Test.vue'),
          meta: { title: 'API测试', icon: 'Tools' }
        },
        {
          path: '/files',
          name: 'FileManager',
          component: () => import('@/views/FileManager.vue'),
          meta: { title: '文件管理', icon: 'Folder' }
        },
        {
          path: '/warehouses',
          name: 'WarehouseList',
          component: () => import('@/views/warehouse/WarehouseList.vue'),
          meta: { title: '仓库管理', icon: 'House' }
        },
        {
          path: '/stocks',
          name: 'StockList',
          component: () => import('@/views/stock/StockList.vue'),
          meta: { title: '库存管理', icon: 'Box' }
        }
      ]
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: () => import('@/views/404.vue')
    }
  ]
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  NProgress.start()
  
  const userStore = useUserStore()
  const token = userStore.token
  
  if (to.meta.requiresAuth !== false) {
    if (!token) {
      next('/login')
      return
    }
    
    if (!userStore.userInfo) {
      try {
        await userStore.getUserInfo()
      } catch (error) {
        userStore.logout()
        next('/login')
        return
      }
    }
  }
  
  if (to.path === '/login' && token) {
    next('/')
    return
  }
  
  next()
})

router.afterEach(() => {
  NProgress.done()
})

export default router
