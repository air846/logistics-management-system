<template>
  <div class="order-page">
    <!-- 搜索表单 -->
    <el-card class="search-card">
      <el-form :model="searchForm" :inline="true" label-width="80px">
        <el-form-item label="订单号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入订单号" clearable />
        </el-form-item>
        <el-form-item label="客户名称">
          <el-input v-model="searchForm.customerName" placeholder="请输入客户名称" clearable />
        </el-form-item>
        <el-form-item label="客户电话">
          <el-input v-model="searchForm.customerPhone" placeholder="请输入客户电话" clearable />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option
              v-for="item in ORDER_STATUS_OPTIONS"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="创建时间">
          <el-date-picker
            v-model="dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            @change="handleDateRangeChange"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleCreate">新增订单</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        border
        style="width: 100%"
        @sort-change="handleSortChange"
      >
        <el-table-column prop="orderNo" label="订单号" width="180" sortable="custom" />
        <el-table-column prop="customerName" label="客户名称" width="120" />
        <el-table-column prop="customerPhone" label="客户电话" width="120" />
        <el-table-column prop="sourceAddress" label="起始地址" width="200" show-overflow-tooltip />
        <el-table-column prop="destinationAddress" label="目的地址" width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)">
              {{ scope.row.statusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="estimatedFee" label="预估费用" width="100">
          <template #default="scope">
            ¥{{ scope.row.estimatedFee }}
          </template>
        </el-table-column>
        <el-table-column prop="totalWeight" label="重量(kg)" width="100" />
        <el-table-column prop="totalVolume" label="体积(m³)" width="100" />
        <el-table-column prop="createdAt" label="创建时间" width="180" sortable="custom" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleView(scope.row)">查看</el-button>
            <el-button type="warning" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 订单详情/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      :close-on-click-modal="false"
    >
      <OrderForm
        v-if="dialogVisible"
        :order="currentOrder"
        :readonly="dialogMode === 'view'"
        @save="handleSave"
        @cancel="handleCancel"
      />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { queryOrders, deleteOrder, ORDER_STATUS_OPTIONS, getStatusTagType } from '@/api/order'
import type { OrderQuery, OrderInfo } from '@/api/order'
import OrderForm from './components/OrderForm.vue'

// 响应式数据
const loading = ref(false)
const tableData = ref<OrderInfo[]>([])
const dialogVisible = ref(false)
const dialogMode = ref<'view' | 'edit' | 'create'>('view')
const currentOrder = ref<OrderInfo | null>(null)
const dateRange = ref<[string, string] | null>(null)

// 搜索表单
const searchForm = reactive<OrderQuery>({
  page: 1,
  size: 10,
  orderNo: '',
  customerName: '',
  customerPhone: '',
  status: undefined,
  sourceAddress: '',
  destinationAddress: '',
  createdAtStart: '',
  createdAtEnd: '',
  sortField: 'createdAt',
  sortDirection: 'desc'
})

// 分页信息
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 计算属性
const dialogTitle = computed(() => {
  switch (dialogMode.value) {
    case 'view':
      return '查看订单'
    case 'edit':
      return '编辑订单'
    case 'create':
      return '新增订单'
    default:
      return '订单'
  }
})

// 方法
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      ...searchForm,
      page: pagination.page,
      size: pagination.size
    }
    const response = await queryOrders(params)
    if (response.code === 0) {
      tableData.value = response.data.records
      pagination.total = response.data.total
    } else {
      ElMessage.error(response.message || '查询失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '查询失败')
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
    orderNo: '',
    customerName: '',
    customerPhone: '',
    status: undefined,
    sourceAddress: '',
    destinationAddress: '',
    createdAtStart: '',
    createdAtEnd: '',
    sortField: 'createdAt',
    sortDirection: 'desc'
  })
  dateRange.value = null
  pagination.page = 1
  loadData()
}

const handleDateRangeChange = (value: [string, string] | null) => {
  if (value) {
    searchForm.createdAtStart = value[0]
    searchForm.createdAtEnd = value[1]
  } else {
    searchForm.createdAtStart = ''
    searchForm.createdAtEnd = ''
  }
}

const handleSortChange = ({ prop, order }: { prop: string; order: string | null }) => {
  if (order) {
    searchForm.sortField = prop
    searchForm.sortDirection = order === 'ascending' ? 'asc' : 'desc'
  } else {
    searchForm.sortField = 'createdAt'
    searchForm.sortDirection = 'desc'
  }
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

const handleCreate = () => {
  dialogMode.value = 'create'
  currentOrder.value = null
  dialogVisible.value = true
}

const handleView = (row: OrderInfo) => {
  dialogMode.value = 'view'
  currentOrder.value = { ...row }
  dialogVisible.value = true
}

const handleEdit = (row: OrderInfo) => {
  dialogMode.value = 'edit'
  currentOrder.value = { ...row }
  dialogVisible.value = true
}

const handleDelete = async (row: OrderInfo) => {
  try {
    await ElMessageBox.confirm(`确定要删除订单 ${row.orderNo} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const response = await deleteOrder(row.id)
    if (response.code === 0) {
      ElMessage.success('删除成功')
      loadData()
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const handleSave = () => {
  dialogVisible.value = false
  loadData()
}

const handleCancel = () => {
  dialogVisible.value = false
}

// 生命周期
onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.order-page {
  padding: 20px;

  .search-card {
    margin-bottom: 20px;

    .el-form {
      .el-form-item {
        margin-bottom: 20px;
      }
    }
  }

  .table-card {
    .pagination-container {
      margin-top: 20px;
      text-align: right;
    }
  }
}
</style>
