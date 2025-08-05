<template>
  <div class="vehicle-list">
    <div class="page-header">
      <h1>车辆管理</h1>
      <p>管理系统中的所有车辆信息</p>
    </div>
    
    <!-- 搜索表单 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="车辆编号">
          <el-input v-model="searchForm.vehicleNo" placeholder="请输入车辆编号" clearable />
        </el-form-item>
        <el-form-item label="车牌号">
          <el-input v-model="searchForm.licensePlate" placeholder="请输入车牌号" clearable />
        </el-form-item>
        <el-form-item label="车辆类型">
          <el-select v-model="searchForm.vehicleType" placeholder="请选择车辆类型" clearable>
            <el-option
              v-for="item in VEHICLE_TYPE_OPTIONS"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="车辆状态">
          <el-select v-model="searchForm.status" placeholder="请选择车辆状态" clearable>
            <el-option
              v-for="item in VEHICLE_STATUS_OPTIONS"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="驾驶员">
          <el-input v-model="searchForm.driverName" placeholder="请输入驾驶员姓名" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleCreate">新增车辆</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 数据表格 -->
    <el-card class="table-card">
      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        style="width: 100%"
        @sort-change="handleSortChange"
      >
        <el-table-column prop="vehicleNo" label="车辆编号" width="120" sortable="custom" />
        <el-table-column prop="licensePlate" label="车牌号" width="120" sortable="custom" />
        <el-table-column prop="vehicleTypeName" label="车辆类型" width="100" />
        <el-table-column prop="brand" label="品牌" width="100" />
        <el-table-column prop="model" label="型号" width="120" />
        <el-table-column prop="driverName" label="驾驶员" width="100" />
        <el-table-column prop="driverPhone" label="联系电话" width="120" />
        <el-table-column label="载重/体积" width="120">
          <template #default="scope">
            <div>
              <div v-if="scope.row.loadCapacity">{{ scope.row.loadCapacity }}吨</div>
              <div v-if="scope.row.cargoVolume">{{ scope.row.cargoVolume }}m³</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="statusName" label="状态" width="80">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ scope.row.statusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="到期提醒" width="100">
          <template #default="scope">
            <div>
              <el-tag v-if="scope.row.isInspectionExpired" type="danger" size="small">年检过期</el-tag>
              <el-tag v-else-if="scope.row.isInspectionExpiringSoon" type="warning" size="small">年检将到期</el-tag>
            </div>
            <div style="margin-top: 2px;">
              <el-tag v-if="scope.row.isInsuranceExpired" type="danger" size="small">保险过期</el-tag>
              <el-tag v-else-if="scope.row.isInsuranceExpiringSoon" type="warning" size="small">保险将到期</el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="160" sortable="custom" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleView(scope.row)">查看</el-button>
            <el-button type="warning" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 车辆表单对话框 -->
    <VehicleForm
      v-model="formVisible"
      :vehicle="currentVehicle"
      :readonly="formReadonly"
      @save="handleFormSave"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import VehicleForm from './components/VehicleForm.vue'
import request from '@/api/request'

// 车辆类型选项
const VEHICLE_TYPE_OPTIONS = [
  { value: 1, label: '小型货车' },
  { value: 2, label: '中型货车' },
  { value: 3, label: '大型货车' },
  { value: 4, label: '厢式货车' },
  { value: 5, label: '冷藏车' },
  { value: 6, label: '危险品运输车' }
]

// 车辆状态选项
const VEHICLE_STATUS_OPTIONS = [
  { value: 1, label: '可用' },
  { value: 2, label: '使用中' },
  { value: 3, label: '维修中' },
  { value: 4, label: '停用' },
  { value: 5, label: '年检中' }
]

// 响应式数据
const loading = ref(false)
const tableData = ref([])
const formVisible = ref(false)
const formReadonly = ref(false)
const currentVehicle = ref(null)

// 搜索表单
const searchForm = reactive({
  vehicleNo: '',
  licensePlate: '',
  vehicleType: null,
  status: null,
  driverName: ''
})

// 分页信息
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 排序信息
const sortInfo = reactive({
  sortField: 'createdAt',
  sortDirection: 'desc'
})

// 方法
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchForm,
      ...sortInfo
    }
    
    const response = await request.post('/test/vehicles/query', params)
    if (response.code === 0) {
      tableData.value = response.data.records
      pagination.total = response.data.total
    } else {
      ElMessage.error(response.message || '查询失败')
    }
  } catch (error: any) {
    ElMessage.error('查询失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadData()
}

const handleReset = () => {
  Object.assign(searchForm, {
    vehicleNo: '',
    licensePlate: '',
    vehicleType: null,
    status: null,
    driverName: ''
  })
  pagination.page = 1
  loadData()
}

const handleCreate = () => {
  currentVehicle.value = null
  formReadonly.value = false
  formVisible.value = true
}

const handleView = (row: any) => {
  currentVehicle.value = row
  formReadonly.value = true
  formVisible.value = true
}

const handleEdit = (row: any) => {
  currentVehicle.value = row
  formReadonly.value = false
  formVisible.value = true
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm(`确定要删除车辆 ${row.licensePlate} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const response = await request.delete(`/test/vehicles/${row.id}`)
    if (response.code === 0) {
      ElMessage.success('删除成功')
      loadData()
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败: ' + error.message)
    }
  }
}

const handleFormSave = () => {
  formVisible.value = false
  loadData()
}

const handleSizeChange = (size: number) => {
  pagination.size = size
  pagination.page = 1
  loadData()
}

const handleCurrentChange = (page: number) => {
  pagination.page = page
  loadData()
}

const handleSortChange = ({ prop, order }: any) => {
  if (prop) {
    sortInfo.sortField = prop
    sortInfo.sortDirection = order === 'ascending' ? 'asc' : 'desc'
  } else {
    sortInfo.sortField = 'createdAt'
    sortInfo.sortDirection = 'desc'
  }
  loadData()
}

const getStatusType = (status: number) => {
  const types: Record<number, string> = {
    1: 'success',
    2: 'primary',
    3: 'warning',
    4: 'danger',
    5: 'info'
  }
  return types[status] || 'info'
}

// 生命周期
onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.vehicle-list {
  padding: 20px;
  
  .page-header {
    margin-bottom: 20px;
    
    h1 {
      margin: 0 0 8px 0;
      color: #333;
    }
    
    p {
      margin: 0;
      color: #666;
    }
  }
  
  .search-card {
    margin-bottom: 20px;
  }
  
  .table-card {
    .pagination-wrapper {
      margin-top: 20px;
      text-align: right;
    }
  }
}
</style>
