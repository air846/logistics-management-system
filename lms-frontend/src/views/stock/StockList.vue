<template>
  <div class="stock-list">
    <div class="page-header">
      <h1>库存管理</h1>
      <p>管理系统中的所有库存信息</p>
    </div>
    
    <!-- 搜索表单 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="仓库">
          <el-select v-model="searchForm.warehouseId" placeholder="请选择仓库" clearable style="width: 200px">
            <el-option
              v-for="item in warehouseOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="SKU">
          <el-input v-model="searchForm.sku" placeholder="请输入SKU" clearable />
        </el-form-item>
        <el-form-item label="商品名称">
          <el-input v-model="searchForm.productName" placeholder="请输入商品名称" clearable />
        </el-form-item>
        <el-form-item label="库存状态">
          <el-select v-model="searchForm.status" placeholder="请选择库存状态" clearable>
            <el-option
              v-for="item in STOCK_STATUS_OPTIONS"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleCreate">新增库存</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 快捷筛选 -->
      <div class="quick-filters">
        <el-button-group>
          <el-button :type="quickFilter === 'all' ? 'primary' : ''" @click="setQuickFilter('all')">全部</el-button>
          <el-button :type="quickFilter === 'low' ? 'warning' : ''" @click="setQuickFilter('low')">低库存</el-button>
          <el-button :type="quickFilter === 'zero' ? 'danger' : ''" @click="setQuickFilter('zero')">零库存</el-button>
          <el-button :type="quickFilter === 'expiry' ? 'info' : ''" @click="setQuickFilter('expiry')">即将过期</el-button>
        </el-button-group>
      </div>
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
        <el-table-column prop="sku" label="SKU" width="120" sortable="custom" />
        <el-table-column prop="productName" label="商品名称" width="150" sortable="custom" />
        <el-table-column prop="warehouseName" label="仓库" width="120" />
        <el-table-column prop="specification" label="规格" width="120" show-overflow-tooltip />
        <el-table-column label="库存数量" width="150">
          <template #default="scope">
            <div>
              <div>总量: {{ scope.row.totalQuantity }} {{ scope.row.unit }}</div>
              <div>可用: {{ scope.row.availableQuantity }} {{ scope.row.unit }}</div>
              <div>预留: {{ scope.row.reservedQuantity }} {{ scope.row.unit }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="安全库存" width="100">
          <template #default="scope">
            {{ scope.row.safetyStock }} {{ scope.row.unit }}
          </template>
        </el-table-column>
        <el-table-column prop="locationCode" label="库位号" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <div>
              <el-tag :type="getStatusType(scope.row.status)">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
              <div v-if="isLowStock(scope.row)" class="mt-1">
                <el-tag type="warning" size="small">低库存</el-tag>
              </div>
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
    
    <!-- 库存表单对话框 -->
    <StockForm
      v-model="formVisible"
      :stock="currentStock"
      :readonly="formReadonly"
      @save="handleFormSave"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import StockForm from './components/StockForm.vue'
import request from '@/api/request'

// 库存状态选项
const STOCK_STATUS_OPTIONS = [
  { value: 1, label: '正常' },
  { value: 2, label: '冻结' },
  { value: 3, label: '损坏' }
]

// 响应式数据
const loading = ref(false)
const tableData = ref([])
const formVisible = ref(false)
const formReadonly = ref(false)
const currentStock = ref(null)
const warehouseOptions = ref([])
const quickFilter = ref('all')

// 搜索表单
const searchForm = reactive({
  warehouseId: null,
  sku: '',
  productName: '',
  status: null,
  isLowStock: null,
  isZeroStock: null,
  isNearExpiry: null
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
const loadWarehouses = async () => {
  try {
    const response = await request.get('/warehouses/active')
    if (response.code === 0) {
      warehouseOptions.value = response.data
    }
  } catch (error) {
    console.error('加载仓库列表失败:', error)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchForm,
      ...sortInfo
    }
    
    const response = await request.post('/stocks/query', params)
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
    warehouseId: null,
    sku: '',
    productName: '',
    status: null,
    isLowStock: null,
    isZeroStock: null,
    isNearExpiry: null
  })
  quickFilter.value = 'all'
  pagination.page = 1
  loadData()
}

const setQuickFilter = (filter: string) => {
  quickFilter.value = filter
  
  // 重置筛选条件
  searchForm.isLowStock = null
  searchForm.isZeroStock = null
  searchForm.isNearExpiry = null
  
  // 设置对应的筛选条件
  switch (filter) {
    case 'low':
      searchForm.isLowStock = true
      break
    case 'zero':
      searchForm.isZeroStock = true
      break
    case 'expiry':
      searchForm.isNearExpiry = true
      break
  }
  
  pagination.page = 1
  loadData()
}

const handleCreate = () => {
  currentStock.value = null
  formReadonly.value = false
  formVisible.value = true
}

const handleView = (row: any) => {
  currentStock.value = row
  formReadonly.value = true
  formVisible.value = true
}

const handleEdit = (row: any) => {
  currentStock.value = row
  formReadonly.value = false
  formVisible.value = true
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm(`确定要删除库存 ${row.productName} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const response = await request.delete(`/stocks/${row.id}`)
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
const getStatusType = (status: number) => {
  const types: Record<number, string> = {
    1: 'success',
    2: 'warning',
    3: 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status: number) => {
  const texts: Record<number, string> = {
    1: '正常',
    2: '冻结',
    3: '损坏'
  }
  return texts[status] || '未知'
}

const isLowStock = (stock: any) => {
  return stock.totalQuantity <= stock.safetyStock
}

// 生命周期
onMounted(() => {
  loadWarehouses()
  loadData()
})
</script>

<style lang="scss" scoped>
.stock-list {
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
    
    .quick-filters {
      margin-top: 15px;
      padding-top: 15px;
      border-top: 1px solid #ebeef5;
    }
  }
  
  .table-card {
    .pagination-wrapper {
      margin-top: 20px;
      text-align: right;
    }
  }
  
  .mt-1 {
    margin-top: 4px;
  }
}
</style>
