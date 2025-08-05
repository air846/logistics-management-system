<template>
  <div class="dashboard">
    <h1>仪表盘</h1>
    
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-content">
            <div class="stats-icon orders">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-number">{{ stats.totalOrders }}</div>
              <div class="stats-label">总订单数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-content">
            <div class="stats-icon vehicles">
              <el-icon><Truck /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-number">{{ stats.totalVehicles }}</div>
              <div class="stats-label">车辆总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-content">
            <div class="stats-icon warehouses">
              <el-icon><House /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-number">{{ stats.totalWarehouses }}</div>
              <div class="stats-label">仓库总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-content">
            <div class="stats-icon revenue">
              <el-icon><Money /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-number">¥{{ stats.totalRevenue }}</div>
              <div class="stats-label">总收入</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 图表区域 -->
    <el-row :gutter="20" class="charts-row">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>订单趋势</span>
          </template>
          <div class="chart-container">
            <v-chart :option="orderTrendOption" style="height: 300px;" />
          </div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card>
          <template #header>
            <span>收入统计</span>
          </template>
          <div class="chart-container">
            <v-chart :option="revenueChartOption" style="height: 300px;" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 订单状态分布 -->
    <el-row :gutter="20" class="charts-row">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>订单状态分布</span>
          </template>
          <div class="chart-container">
            <v-chart :option="statusPieOption" style="height: 300px;" />
          </div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card>
          <template #header>
            <span>最近7天收入趋势</span>
          </template>
          <div class="chart-container">
            <v-chart :option="revenueTrendOption" style="height: 300px;" />
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 最近订单 -->
    <el-card class="recent-orders">
      <template #header>
        <span>最近订单</span>
      </template>
      
      <el-table :data="recentOrders" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="customerName" label="客户名称" width="150" />
        <el-table-column prop="destination" label="目的地" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, BarChart, PieChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
} from 'echarts/components'
import VChart from 'vue-echarts'
import request from '@/api/request'

// 注册ECharts组件
use([
  CanvasRenderer,
  LineChart,
  BarChart,
  PieChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
])

// 响应式数据
const loading = ref(false)
const dashboardData = ref<any>({
  totalOrders: 0,
  todayOrders: 0,
  thisMonthOrders: 0,
  totalRevenue: 0,
  thisMonthRevenue: 0,
  totalVehicles: 0,
  totalWarehouses: 0,
  orderStatusStats: [],
  orderTrend: [],
  revenueTrend: []
})

const stats = computed(() => ({
  totalOrders: dashboardData.value.totalOrders,
  totalVehicles: dashboardData.value.totalVehicles,
  totalWarehouses: dashboardData.value.totalWarehouses,
  totalRevenue: formatNumber(dashboardData.value.totalRevenue)
}))

const recentOrders = ref([
  {
    orderNo: 'ORD202406210001',
    customerName: '北京科技有限公司',
    destination: '上海市浦东新区',
    status: 1,
    createdAt: '2024-06-21 14:30:00'
  },
  {
    orderNo: 'ORD202406210002',
    customerName: '上海贸易公司',
    destination: '广州市天河区',
    status: 2,
    createdAt: '2024-06-21 13:15:00'
  }
])

// 图表配置
const orderTrendOption = computed(() => ({
  title: {
    text: '最近7天订单趋势',
    left: 'center',
    textStyle: {
      fontSize: 14
    }
  },
  tooltip: {
    trigger: 'axis'
  },
  xAxis: {
    type: 'category',
    data: dashboardData.value.orderTrend?.map((item: any) => item.date) || []
  },
  yAxis: {
    type: 'value'
  },
  series: [{
    data: dashboardData.value.orderTrend?.map((item: any) => item.value) || [],
    type: 'line',
    smooth: true,
    itemStyle: {
      color: '#409EFF'
    }
  }]
}))

const revenueChartOption = computed(() => ({
  title: {
    text: '收入概览',
    left: 'center',
    textStyle: {
      fontSize: 14
    }
  },
  tooltip: {
    trigger: 'item'
  },
  series: [{
    type: 'pie',
    radius: '60%',
    data: [
      { value: dashboardData.value.thisMonthRevenue, name: '本月收入' },
      { value: dashboardData.value.totalRevenue - dashboardData.value.thisMonthRevenue, name: '历史收入' }
    ],
    emphasis: {
      itemStyle: {
        shadowBlur: 10,
        shadowOffsetX: 0,
        shadowColor: 'rgba(0, 0, 0, 0.5)'
      }
    }
  }]
}))

const statusPieOption = computed(() => ({
  title: {
    text: '订单状态分布',
    left: 'center',
    textStyle: {
      fontSize: 14
    }
  },
  tooltip: {
    trigger: 'item'
  },
  legend: {
    orient: 'vertical',
    left: 'left'
  },
  series: [{
    type: 'pie',
    radius: '50%',
    data: dashboardData.value.orderStatusStats?.map((item: any) => ({
      value: item.count,
      name: item.name,
      itemStyle: {
        color: item.color
      }
    })) || [],
    emphasis: {
      itemStyle: {
        shadowBlur: 10,
        shadowOffsetX: 0,
        shadowColor: 'rgba(0, 0, 0, 0.5)'
      }
    }
  }]
}))

const revenueTrendOption = computed(() => ({
  title: {
    text: '收入趋势',
    left: 'center',
    textStyle: {
      fontSize: 14
    }
  },
  tooltip: {
    trigger: 'axis',
    formatter: (params: any) => {
      const data = params[0]
      return `${data.name}<br/>收入: ¥${data.value}`
    }
  },
  xAxis: {
    type: 'category',
    data: dashboardData.value.revenueTrend?.map((item: any) => item.date) || []
  },
  yAxis: {
    type: 'value',
    axisLabel: {
      formatter: '¥{value}'
    }
  },
  series: [{
    data: dashboardData.value.revenueTrend?.map((item: any) => item.amount) || [],
    type: 'bar',
    itemStyle: {
      color: '#67C23A'
    }
  }]
}))

// 方法
const loadDashboardData = async () => {
  loading.value = true
  try {
    const response = await request.get('/dashboard/stats')
    if (response.code === 0) {
      dashboardData.value = response.data
    }
  } catch (error) {
    console.error('加载仪表盘数据失败:', error)
  } finally {
    loading.value = false
  }
}

const formatNumber = (num: number) => {
  return new Intl.NumberFormat('zh-CN').format(num)
}

const getStatusType = (status: number) => {
  const types: Record<number, string> = {
    1: 'warning',
    2: 'success',
    3: 'info',
    4: 'primary',
    5: 'success',
    6: 'success',
    9: 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status: number) => {
  const texts: Record<number, string> = {
    1: '待处理',
    2: '已确认',
    3: '已分配',
    4: '运输中',
    5: '已送达',
    6: '已完成',
    9: '已取消'
  }
  return texts[status] || '未知'
}

onMounted(() => {
  loadDashboardData()
})
</script>

<style lang="scss" scoped>
.dashboard {
  h1 {
    margin-bottom: 20px;
    color: #333;
  }
}

.stats-row {
  margin-bottom: 20px;
}

.stats-card {
  .stats-content {
    display: flex;
    align-items: center;
    
    .stats-icon {
      width: 60px;
      height: 60px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 15px;
      
      .el-icon {
        font-size: 24px;
        color: white;
      }
      
      &.orders {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      }
      
      &.vehicles {
        background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
      }
      
      &.warehouses {
        background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
      }
      
      &.revenue {
        background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
      }
    }
    
    .stats-info {
      .stats-number {
        font-size: 24px;
        font-weight: bold;
        color: #333;
        margin-bottom: 5px;
      }
      
      .stats-label {
        color: #666;
        font-size: 14px;
      }
    }
  }
}

.charts-row {
  margin-bottom: 20px;
}

.chart-container {
  height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
  
  .chart-placeholder {
    color: #999;
    font-size: 16px;
  }
}

.recent-orders {
  .el-table {
    margin-top: 10px;
  }
}
</style>
