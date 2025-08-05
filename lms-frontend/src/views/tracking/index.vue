<template>
  <div class="tracking-page">
    <div class="page-header">
      <h1>轨迹跟踪</h1>
      <p>实时跟踪订单运输状态和位置信息</p>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="searchForm" inline>
        <el-form-item label="订单号">
          <el-input
            v-model="searchForm.orderNo"
            placeholder="请输入订单号"
            style="width: 200px"
            @keyup.enter="searchTracking"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchTracking" :loading="searching">
            <el-icon><Search /></el-icon>
            查询轨迹
          </el-button>
          <el-button @click="loadTrackingList">
            <el-icon><List /></el-icon>
            轨迹列表
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 轨迹详情 -->
    <el-card v-if="trackingDetail" class="tracking-detail" shadow="never">
      <template #header>
        <div class="card-header">
          <span>订单轨迹详情 - {{ trackingDetail.orderNo }}</span>
          <el-tag :type="getStatusType(trackingDetail.status)">{{ trackingDetail.status }}</el-tag>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="12">
          <div class="info-section">
            <h3>基本信息</h3>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="订单号">{{ trackingDetail.orderNo }}</el-descriptions-item>
              <el-descriptions-item label="当前状态">
                <el-tag :type="getStatusType(trackingDetail.status)">{{ trackingDetail.status }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="当前位置">{{ trackingDetail.currentLocation }}</el-descriptions-item>
              <el-descriptions-item label="预计到达">{{ trackingDetail.estimatedArrival }}</el-descriptions-item>
            </el-descriptions>
          </div>

          <div class="info-section">
            <h3>车辆信息</h3>
            <el-descriptions :column="2" border v-if="trackingDetail.vehicle">
              <el-descriptions-item label="车牌号">{{ trackingDetail.vehicle.licensePlate }}</el-descriptions-item>
              <el-descriptions-item label="车辆类型">{{ trackingDetail.vehicle.vehicleTypeName }}</el-descriptions-item>
              <el-descriptions-item label="驾驶员">{{ trackingDetail.vehicle.driverName }}</el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ trackingDetail.vehicle.driverPhone }}</el-descriptions-item>
            </el-descriptions>
          </div>
        </el-col>

        <el-col :span="12">
          <div class="map-container">
            <h3>运输路线</h3>
            <div class="map-placeholder">
              <el-icon size="48"><Location /></el-icon>
              <p>地图显示区域</p>
              <p class="map-note">（实际项目中可集成百度地图、高德地图等）</p>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 轨迹时间线 -->
      <div class="timeline-section">
        <h3>运输轨迹</h3>
        <el-timeline>
          <el-timeline-item
            v-for="(point, index) in trackingDetail.trackingPoints"
            :key="index"
            :timestamp="point.time"
            :type="point.isCompleted ? 'success' : 'info'"
            :hollow="!point.isCompleted"
          >
            <div class="timeline-content">
              <h4>{{ point.location }}</h4>
              <p>{{ point.description }}</p>
              <small>经度: {{ point.longitude }}, 纬度: {{ point.latitude }}</small>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-card>

    <!-- 轨迹列表 -->
    <el-card v-if="showTrackingList" class="tracking-list" shadow="never">
      <template #header>
        <div class="card-header">
          <span>运输轨迹列表</span>
          <el-button type="primary" size="small" @click="loadTrackingList">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>

      <el-table :data="trackingList" v-loading="loading" stripe>
        <el-table-column prop="orderNo" label="订单号" width="120" />
        <el-table-column prop="route" label="运输路线" width="200" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="progress" label="进度" width="120">
          <template #default="{ row }">
            <el-progress :percentage="row.progress" :status="row.status === '已送达' ? 'success' : ''" />
          </template>
        </el-table-column>
        <el-table-column prop="driverName" label="驾驶员" width="100" />
        <el-table-column prop="licensePlate" label="车牌号" width="120" />
        <el-table-column prop="startTime" label="发车时间" width="160" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="viewTracking(row.orderNo)">
              查看轨迹
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadTrackingList"
          @current-change="loadTrackingList"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, List, Location, Refresh } from '@element-plus/icons-vue'
import request from '@/api/request'

// 响应式数据
const searching = ref(false)
const loading = ref(false)
const showTrackingList = ref(true)
const trackingDetail = ref<any>(null)
const trackingList = ref<any[]>([])

// 搜索表单
const searchForm = reactive({
  orderNo: ''
})

// 分页信息
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 获取状态类型
const getStatusType = (status: string) => {
  switch (status) {
    case '已送达':
      return 'success'
    case '运输中':
      return 'warning'
    case '已发货':
      return 'info'
    default:
      return 'info'
  }
}

// 搜索轨迹
const searchTracking = async () => {
  if (!searchForm.orderNo.trim()) {
    ElMessage.warning('请输入订单号')
    return
  }

  searching.value = true
  try {
    const response = await request.get(`/test/tracking/${searchForm.orderNo}`)
    if (response.code === 0) {
      trackingDetail.value = response.data
      showTrackingList.value = false
      ElMessage.success('查询成功')
    } else {
      ElMessage.error(response.message || '查询失败')
    }
  } catch (error) {
    console.error('查询轨迹失败:', error)
    ElMessage.error('查询失败')
  } finally {
    searching.value = false
  }
}

// 加载轨迹列表
const loadTrackingList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size
    }

    const response = await request.post('/test/tracking/query', params)
    if (response.code === 0) {
      trackingList.value = response.data.records
      pagination.total = response.data.total
      showTrackingList.value = true
      trackingDetail.value = null
    } else {
      ElMessage.error(response.message || '加载失败')
    }
  } catch (error) {
    console.error('加载轨迹列表失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 查看轨迹详情
const viewTracking = async (orderNo: string) => {
  searchForm.orderNo = orderNo
  await searchTracking()
}

// 页面加载时获取轨迹列表
onMounted(() => {
  loadTrackingList()
})
</script>

<style lang="scss" scoped>
.tracking-page {
  .page-header {
    margin-bottom: 20px;

    h1 {
      margin: 0 0 8px 0;
      color: #333;
      font-size: 24px;
    }

    p {
      margin: 0;
      color: #666;
      font-size: 14px;
    }
  }

  .search-card {
    margin-bottom: 20px;
  }

  .tracking-detail {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .info-section {
      margin-bottom: 20px;

      h3 {
        margin: 0 0 16px 0;
        color: #333;
        font-size: 16px;
        border-left: 4px solid #409eff;
        padding-left: 12px;
      }
    }

    .map-container {
      .map-placeholder {
        height: 300px;
        border: 2px dashed #dcdfe6;
        border-radius: 8px;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        color: #909399;
        background-color: #fafafa;

        .map-note {
          font-size: 12px;
          margin-top: 8px;
        }
      }
    }

    .timeline-section {
      margin-top: 30px;

      h3 {
        margin: 0 0 20px 0;
        color: #333;
        font-size: 16px;
        border-left: 4px solid #409eff;
        padding-left: 12px;
      }

      .timeline-content {
        h4 {
          margin: 0 0 8px 0;
          color: #333;
          font-size: 14px;
        }

        p {
          margin: 0 0 4px 0;
          color: #666;
          font-size: 13px;
        }

        small {
          color: #999;
          font-size: 12px;
        }
      }
    }
  }

  .tracking-list {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .pagination {
      margin-top: 20px;
      display: flex;
      justify-content: center;
    }
  }
}
</style>
