<template>
  <div class="warehouse-list">
    <div class="page-header">
      <h1>仓库管理</h1>
      <p>管理系统中的所有仓库信息</p>
    </div>
    
    <!-- 搜索表单 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="仓库编码">
          <el-input v-model="searchForm.code" placeholder="请输入仓库编码" clearable />
        </el-form-item>
        <el-form-item label="仓库名称">
          <el-input v-model="searchForm.name" placeholder="请输入仓库名称" clearable />
        </el-form-item>
        <el-form-item label="仓库类型">
          <el-select v-model="searchForm.type" placeholder="请选择仓库类型" clearable>
            <el-option
              v-for="item in WAREHOUSE_TYPE_OPTIONS"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="仓库状态">
          <el-select v-model="searchForm.status" placeholder="请选择仓库状态" clearable>
            <el-option
              v-for="item in WAREHOUSE_STATUS_OPTIONS"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleCreate">新增仓库</el-button>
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
        <el-table-column prop="code" label="仓库编码" width="120" sortable="custom" />
        <el-table-column prop="name" label="仓库名称" width="150" sortable="custom" />
        <el-table-column prop="typeName" label="仓库类型" width="100" />
        <el-table-column prop="address" label="地址" min-width="200" show-overflow-tooltip />
        <el-table-column prop="contactPerson" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="120" />
        <el-table-column label="容量信息" width="150">
          <template #default="scope">
            <div>
              <div>总容量: {{ formatCapacity(scope.row.capacity) }}</div>
              <div>已用: {{ formatCapacity(scope.row.usedCapacity) }}</div>
              <div>使用率: {{ formatUsageRate(scope.row.usageRate) }}</div>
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
    
    <!-- 仓库表单对话框 -->
    <WarehouseForm
      v-model="formVisible"
      :warehouse="currentWarehouse"
      :readonly="formReadonly"
      @save="handleFormSave"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import WarehouseForm from './components/WarehouseForm.vue'
import request from '@/api/request'

// 仓库类型选项
const WAREHOUSE_TYPE_OPTIONS = [
  { value: 1, label: '普通仓库' },
  { value: 2, label: '冷藏仓库' },
  { value: 3, label: '危险品仓库' }
]

// 仓库状态选项
const WAREHOUSE_STATUS_OPTIONS = [
  { value: 0, label: '停用' },
  { value: 1, label: '启用' },
  { value: 2, label: '维护中' }
]

// 响应式数据
const loading = ref(false)
const tableData = ref([])
const formVisible = ref(false)
const formReadonly = ref(false)
const currentWarehouse = ref(null)

// 搜索表单
const searchForm = reactive({
  code: '',
  name: '',
  type: null,
  status: null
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
    
    const response = await request.post('/warehouses/query', params)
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
    code: '',
    name: '',
    type: null,
    status: null
  })
  pagination.page = 1
  loadData()
}

const handleCreate = () => {
  currentWarehouse.value = null
  formReadonly.value = false
  formVisible.value = true
}

const handleView = (row: any) => {
  currentWarehouse.value = row
  formReadonly.value = true
  formVisible.value = true
}

const handleEdit = (row: any) => {
  currentWarehouse.value = row
  formReadonly.value = false
  formVisible.value = true
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm(`确定要删除仓库 ${row.name} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const response = await request.delete(`/warehouses/${row.id}`)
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

// 格式化方法
const formatCapacity = (capacity: number) => {
  if (!capacity) return '0 m³'
  return `${capacity.toLocaleString()} m³`
}

const formatUsageRate = (rate: number) => {
  if (!rate) return '0%'
  return `${rate.toFixed(1)}%`
}

const getStatusType = (status: number) => {
  const types: Record<number, string> = {
    0: 'danger',
    1: 'success',
    2: 'warning'
  }
  return types[status] || 'info'
}

// 生命周期
onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.warehouse-list {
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
