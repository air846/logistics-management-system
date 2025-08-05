<template>
  <div class="layout-container">
    <el-container>
      <!-- 侧边栏 -->
      <el-aside :width="isCollapse ? '64px' : '200px'" class="sidebar">
        <div class="logo">
          <div class="logo-icon" v-if="!isCollapse">🚚</div>
          <span v-if="!isCollapse">物流管理系统</span>
        </div>
        
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :unique-opened="true"
          router
        >
          <el-menu-item index="/dashboard">
            <el-icon><Menu /></el-icon>
            <template #title>仪表盘</template>
          </el-menu-item>

          <el-menu-item index="/order">
            <el-icon><Document /></el-icon>
            <template #title>订单管理</template>
          </el-menu-item>

          <el-menu-item index="/vehicle">
            <el-icon><User /></el-icon>
            <template #title>车辆管理</template>
          </el-menu-item>

          <el-menu-item index="/tracking">
            <el-icon><Location /></el-icon>
            <template #title>轨迹跟踪</template>
          </el-menu-item>

          <el-menu-item index="/finance">
            <el-icon><Coin /></el-icon>
            <template #title>费用结算</template>
          </el-menu-item>
          
          <el-menu-item index="/system">
            <el-icon><Setting /></el-icon>
            <template #title>系统管理</template>
          </el-menu-item>

          <el-menu-item index="/test">
            <el-icon><Tools /></el-icon>
            <template #title>API测试</template>
          </el-menu-item>

          <el-menu-item index="/files">
            <el-icon><Folder /></el-icon>
            <template #title>文件管理</template>
          </el-menu-item>

          <el-sub-menu index="warehouse">
            <template #title>
              <el-icon><House /></el-icon>
              <span>仓储管理</span>
            </template>
            <el-menu-item index="/warehouses">
              <el-icon><House /></el-icon>
              <template #title>仓库管理</template>
            </el-menu-item>
            <el-menu-item index="/stocks">
              <el-icon><Box /></el-icon>
              <template #title>库存管理</template>
            </el-menu-item>
          </el-sub-menu>
        </el-menu>
      </el-aside>
      
      <!-- 主体内容 -->
      <el-container>
        <!-- 顶部导航 -->
        <el-header class="header">
          <div class="header-left">
            <el-button
              type="text"
              @click="toggleCollapse"
            >
              <el-icon><Fold v-if="!isCollapse" /><Expand v-else /></el-icon>
            </el-button>
          </div>
          
          <div class="header-right">
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar :size="32" :src="userStore.userInfo?.avatar">
                  {{ userStore.userInfo?.realName?.charAt(0) }}
                </el-avatar>
                <span class="username">{{ userStore.userInfo?.realName }}</span>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        
        <!-- 主要内容区域 -->
        <el-main class="main-content">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import {
  Menu,
  Document,
  User,
  Location,
  Coin,
  Setting,
  Tools,
  Folder,
  House,
  Box,
  ArrowDown,
  Fold,
  Expand
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)

const activeMenu = computed(() => route.path)

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleCommand = async (command: string) => {
  switch (command) {
    case 'profile':
      // 跳转到个人中心
      break
    case 'logout':
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await userStore.logout()
        router.push('/login')
      } catch (error) {
        // 用户取消
      }
      break
  }
}
</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;
}

.sidebar {
  background-color: #304156;
  transition: width 0.3s;
  
  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    font-weight: bold;
    border-bottom: 1px solid #434a50;

    .logo-icon {
      font-size: 24px;
      margin-right: 10px;
    }
  }
  
  .el-menu {
    border-right: none;
    background-color: #304156;

    .el-menu-item {
      color: #ffffff !important;
      font-weight: 500;

      &:hover {
        background-color: #434a50 !important;
        color: #ffffff !important;
      }

      &.is-active {
        background-color: #409eff !important;
        color: #ffffff !important;
      }

      .el-icon {
        color: #ffffff !important;
      }
    }

    .el-sub-menu {
      .el-sub-menu__title {
        color: #ffffff !important;
        font-weight: 500;

        &:hover {
          background-color: #434a50 !important;
          color: #ffffff !important;
        }

        .el-icon {
          color: #ffffff !important;
        }
      }

      .el-menu {
        background-color: #1f2d3d;

        .el-menu-item {
          color: #ffffff !important;
          background-color: #1f2d3d;
          font-weight: 400;
          padding-left: 50px !important;

          &:hover {
            background-color: #434a50 !important;
            color: #ffffff !important;
          }

          &.is-active {
            background-color: #409eff !important;
            color: #ffffff !important;
          }

          .el-icon {
            color: #ffffff !important;
          }
        }
      }
    }
  }
}

.header {
  background-color: white;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  
  .header-left {
    .el-button {
      font-size: 18px;
    }
  }
  
  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      cursor: pointer;
      
      .username {
        margin: 0 10px;
      }
    }
  }
}

.main-content {
  background-color: #f5f5f5;
  padding: 20px;
}
</style>
