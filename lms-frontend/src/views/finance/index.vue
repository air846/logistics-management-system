<template>
  <div class="finance-page">
    <div class="page-header">
      <h1>费用结算</h1>
      <p>管理订单费用结算、应收应付款项和财务统计</p>
    </div>

    <!-- 统计卡片 -->
    <div class="statistics-cards">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="stat-card receivable">
            <div class="stat-content">
              <div class="stat-icon">
                <el-icon size="32"><Money /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">¥{{ formatAmount(statistics.totalReceivable) }}</div>
                <div class="stat-label">应收总额</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card payable">
            <div class="stat-content">
              <div class="stat-icon">
                <el-icon size="32"><CreditCard /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">¥{{ formatAmount(statistics.totalPayable) }}</div>
                <div class="stat-label">应付总额</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card received">
            <div class="stat-content">
              <div class="stat-icon">
                <el-icon size="32"><Check /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">¥{{ formatAmount(statistics.totalReceived) }}</div>
                <div class="stat-label">已收款</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card paid">
            <div class="stat-content">
              <div class="stat-icon">
                <el-icon size="32"><Wallet /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">¥{{ formatAmount(statistics.totalPaid) }}</div>
                <div class="stat-label">已付款</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="searchForm" inline>
        <el-form-item label="结算单号">
          <el-input
            v-model="searchForm.settlementNo"
            placeholder="请输入结算单号"
            style="width: 180px"
            clearable
          />
        </el-form-item>
        <el-form-item label="订单号">
          <el-input
            v-model="searchForm.orderNo"
            placeholder="请输入订单号"
            style="width: 180px"
            clearable
          />
        </el-form-item>
        <el-form-item label="客户名称">
          <el-input
            v-model="searchForm.customerName"
            placeholder="请输入客户名称"
            style="width: 180px"
            clearable
          />
        </el-form-item>
        <el-form-item label="结算类型">
          <el-select v-model="searchForm.settlementType" placeholder="请选择" style="width: 120px" clearable>
            <el-option label="应收" :value="1" />
            <el-option label="应付" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="结算状态">
          <el-select v-model="searchForm.settlementStatus" placeholder="请选择" style="width: 120px" clearable>
            <el-option label="待结算" :value="1" />
            <el-option label="部分结算" :value="2" />
            <el-option label="已结算" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData" :loading="loading">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="resetSearch">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 结算列表 -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>费用结算列表</span>
          <div class="header-actions">
            <el-button type="primary" size="small" @click="showCreateDialog">
              <el-icon><Plus /></el-icon>
              新增结算
            </el-button>
            <el-button type="success" size="small" @click="exportData" :loading="exportLoading">
              <el-icon><Download /></el-icon>
              导出
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="financeList" v-loading="loading" stripe>
        <el-table-column prop="settlementNo" label="结算单号" width="120" />
        <el-table-column prop="orderNo" label="订单号" width="120" />
        <el-table-column prop="customerName" label="客户名称" width="180" />
        <el-table-column prop="settlementTypeName" label="结算类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.settlementTypeName === '应收' ? 'success' : 'warning'">
              {{ row.settlementTypeName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="settlementStatusName" label="结算状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.settlementStatusName)">
              {{ row.settlementStatusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="总金额" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatAmount(row.totalAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="settledAmount" label="已结算" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatAmount(row.settledAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="remainingAmount" label="剩余金额" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatAmount(row.remainingAmount) }}
          </template>
        </el-table-column>
        <el-table-column label="结算进度" width="120">
          <template #default="{ row }">
            <el-progress
              :percentage="row.progressPercentage"
              :status="row.progressPercentage === 100 ? 'success' : ''"
              :stroke-width="8"
            />
          </template>
        </el-table-column>
        <el-table-column prop="settlementDate" label="结算日期" width="120" />
        <el-table-column prop="dueDate" label="到期日期" width="120">
          <template #default="{ row }">
            <span :class="{ 'overdue': row.isOverdue }">{{ row.dueDate }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="viewDetail(row.settlementNo)">
              查看详情
            </el-button>
            <el-button type="warning" size="small" @click="editSettlement(row)">
              编辑
            </el-button>
            <el-button type="success" size="small" v-if="row.remainingAmount > 0">
              收付款
            </el-button>
            <el-button type="danger" size="small" @click="deleteSettlement(row)">
              删除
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
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="费用结算详情" width="80%" :before-close="closeDetail">
      <div v-if="financeDetail" class="detail-content">
        <el-row :gutter="20">
          <el-col :span="12">
            <h3>基本信息</h3>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="结算单号">{{ financeDetail.settlementNo }}</el-descriptions-item>
              <el-descriptions-item label="订单号">{{ financeDetail.orderNo }}</el-descriptions-item>
              <el-descriptions-item label="客户名称">{{ financeDetail.customerName }}</el-descriptions-item>
              <el-descriptions-item label="结算类型">
                <el-tag :type="financeDetail.settlementTypeName === '应收' ? 'success' : 'warning'">
                  {{ financeDetail.settlementTypeName }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="结算状态">
                <el-tag :type="getStatusType(financeDetail.settlementStatusName)">
                  {{ financeDetail.settlementStatusName }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="币种">{{ financeDetail.currency }}</el-descriptions-item>
            </el-descriptions>
          </el-col>
          <el-col :span="12">
            <h3>金额信息</h3>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="总金额">¥{{ formatAmount(financeDetail.totalAmount) }}</el-descriptions-item>
              <el-descriptions-item label="已结算">¥{{ formatAmount(financeDetail.settledAmount) }}</el-descriptions-item>
              <el-descriptions-item label="剩余金额">¥{{ formatAmount(financeDetail.remainingAmount) }}</el-descriptions-item>
              <el-descriptions-item label="税率">{{ (financeDetail.taxRate * 100).toFixed(2) }}%</el-descriptions-item>
              <el-descriptions-item label="税额">¥{{ formatAmount(financeDetail.taxAmount) }}</el-descriptions-item>
              <el-descriptions-item label="结算进度">
                <el-progress :percentage="financeDetail.progressPercentage" />
              </el-descriptions-item>
            </el-descriptions>
          </el-col>
        </el-row>

        <div class="expense-details">
          <h3>费用明细</h3>
          <el-table :data="financeDetail.expenseDetails" border>
            <el-table-column prop="expenseTypeName" label="费用类型" />
            <el-table-column prop="quantity" label="数量" align="right" />
            <el-table-column prop="unitPrice" label="单价" align="right">
              <template #default="{ row }">
                ¥{{ formatAmount(row.unitPrice) }}
              </template>
            </el-table-column>
            <el-table-column prop="amount" label="金额" align="right">
              <template #default="{ row }">
                ¥{{ formatAmount(row.amount) }}
              </template>
            </el-table-column>
            <el-table-column prop="taxAmount" label="税额" align="right">
              <template #default="{ row }">
                ¥{{ formatAmount(row.taxAmount) }}
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </el-dialog>

    <!-- 新增/编辑结算对话框 -->
    <el-dialog v-model="createVisible" :title="isEditMode ? '编辑费用结算' : '新增费用结算'" width="60%" :before-close="closeCreateDialog">
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="订单号" prop="orderNo">
              <el-input v-model="createForm.orderNo" placeholder="请输入订单号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="客户名称" prop="customerName">
              <el-input v-model="createForm.customerName" placeholder="请输入客户名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="结算类型" prop="settlementType">
              <el-select v-model="createForm.settlementType" placeholder="请选择结算类型" style="width: 100%">
                <el-option label="应收" :value="1" />
                <el-option label="应付" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结算金额" prop="totalAmount">
              <el-input-number v-model="createForm.totalAmount" :precision="2" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="到期日期" prop="dueDate">
              <el-date-picker
                v-model="createForm.dueDate"
                type="date"
                placeholder="请选择到期日期"
                style="width: 100%"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="createForm.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="createForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注信息"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="closeCreateDialog">取消</el-button>
          <el-button type="primary" @click="handleCreate" :loading="createLoading">
            {{ isEditMode ? '保存' : '确定' }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Plus, Download, Money, CreditCard, Check, Wallet } from '@element-plus/icons-vue'
import request from '@/api/request'

// 响应式数据
const loading = ref(false)
const detailVisible = ref(false)
const createVisible = ref(false)
const createLoading = ref(false)
const exportLoading = ref(false)
const financeList = ref<any[]>([])
const financeDetail = ref<any>(null)
const createFormRef = ref<any>(null)
const isEditMode = ref(false)
const editingSettlement = ref<any>(null)

// 统计数据
const statistics = reactive({
  totalReceivable: 0,
  totalPayable: 0,
  totalReceived: 0,
  totalPaid: 0,
  receivableBalance: 0,
  payableBalance: 0,
  pendingCount: 0,
  partialCount: 0,
  completedCount: 0,
  overdueCount: 0
})

// 搜索表单
const searchForm = reactive({
  settlementNo: '',
  orderNo: '',
  customerName: '',
  settlementType: null,
  settlementStatus: null
})

// 新增结算表单
const createForm = reactive({
  orderNo: '',
  customerName: '',
  settlementType: null,
  totalAmount: 0,
  dueDate: '',
  contactPhone: '',
  remark: ''
})

// 表单验证规则
const createRules = {
  orderNo: [
    { required: true, message: '请输入订单号', trigger: 'blur' }
  ],
  customerName: [
    { required: true, message: '请输入客户名称', trigger: 'blur' }
  ],
  settlementType: [
    { required: true, message: '请选择结算类型', trigger: 'change' }
  ],
  totalAmount: [
    { required: true, message: '请输入结算金额', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '结算金额必须大于0', trigger: 'blur' }
  ],
  dueDate: [
    { required: true, message: '请选择到期日期', trigger: 'change' }
  ]
}

// 分页信息
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 获取状态类型
const getStatusType = (status: string) => {
  switch (status) {
    case '已结算':
      return 'success'
    case '部分结算':
      return 'warning'
    case '待结算':
      return 'info'
    case '已取消':
      return 'danger'
    default:
      return 'info'
  }
}

// 格式化金额
const formatAmount = (amount: number) => {
  if (amount == null) return '0.00'
  return Number(amount).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    }

    const response = await request.post('/test/finance/query', params)
    if (response.code === 0) {
      financeList.value = response.data.records
      pagination.total = response.data.total
    } else {
      ElMessage.error(response.message || '加载失败')
    }
  } catch (error) {
    console.error('加载费用结算列表失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    const response = await request.get('/test/finance/statistics')
    if (response.code === 0) {
      Object.assign(statistics, response.data)
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 查看详情
const viewDetail = async (settlementNo: string) => {
  try {
    const response = await request.get(`/test/finance/${settlementNo}`)
    if (response.code === 0) {
      financeDetail.value = response.data
      detailVisible.value = true
    } else {
      ElMessage.error(response.message || '获取详情失败')
    }
  } catch (error) {
    console.error('获取费用结算详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

// 关闭详情对话框
const closeDetail = () => {
  detailVisible.value = false
  financeDetail.value = null
}

// 重置搜索
const resetSearch = () => {
  Object.assign(searchForm, {
    settlementNo: '',
    orderNo: '',
    customerName: '',
    settlementType: null,
    settlementStatus: null
  })
  pagination.page = 1
  loadData()
}

// 显示新增对话框
const showCreateDialog = () => {
  isEditMode.value = false
  editingSettlement.value = null
  createVisible.value = true
  // 重置表单
  Object.assign(createForm, {
    orderNo: '',
    customerName: '',
    settlementType: null,
    totalAmount: 0,
    dueDate: '',
    contactPhone: '',
    remark: ''
  })
  // 清除验证
  if (createFormRef.value) {
    createFormRef.value.clearValidate()
  }
}

// 编辑结算
const editSettlement = (row: any) => {
  isEditMode.value = true
  editingSettlement.value = row
  createVisible.value = true
  // 填充表单数据
  Object.assign(createForm, {
    orderNo: row.orderNo,
    customerName: row.customerName,
    settlementType: row.settlementType === '应收' ? 1 : 2,
    totalAmount: row.totalAmount,
    dueDate: row.dueDate,
    contactPhone: row.contactPhone || '',
    remark: row.remark || ''
  })
  // 清除验证
  if (createFormRef.value) {
    createFormRef.value.clearValidate()
  }
}

// 删除结算
const deleteSettlement = (row: any) => {
  ElMessageBox.confirm(
    `确定要删除结算单号为 ${row.settlementNo} 的记录吗？`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      const response = await request.delete(`/test/finance/${row.settlementNo}`)
      if (response.code === 0) {
        ElMessage.success('删除成功')
        loadData() // 重新加载数据
      } else {
        ElMessage.error(response.message || '删除失败')
      }
    } catch (error: any) {
      console.error('删除费用结算失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 用户取消删除
  })
}

// 关闭新增对话框
const closeCreateDialog = () => {
  createVisible.value = false
}

// 处理新增/编辑结算
const handleCreate = async () => {
  if (!createFormRef.value) return

  try {
    const valid = await createFormRef.value.validate()
    if (!valid) return

    createLoading.value = true

    if (isEditMode.value) {
      // 编辑模式
      const response = await request.put(`/test/finance/${editingSettlement.value.settlementNo}`, createForm)
      if (response.code === 0) {
        ElMessage.success('编辑结算成功')
        closeCreateDialog()
        loadData() // 重新加载数据
      } else {
        ElMessage.error(response.message || '编辑失败')
      }
    } else {
      // 新增模式
      const response = await request.post('/test/finance/create', createForm)
      if (response.code === 0) {
        ElMessage.success('新增结算成功')
        closeCreateDialog()
        loadData() // 重新加载数据
      } else {
        ElMessage.error(response.message || '新增失败')
      }
    }
  } catch (error: any) {
    console.error(isEditMode.value ? '编辑费用结算失败:' : '新增费用结算失败:', error)
    ElMessage.error(isEditMode.value ? '编辑失败' : '新增失败')
  } finally {
    createLoading.value = false
  }
}

// 导出数据
const exportData = async () => {
  try {
    exportLoading.value = true

    // 构建导出参数
    const params = {
      ...searchForm,
      exportType: 'csv'
    }

    // 调用导出API
    const response = await request.post('/test/finance/export', params, {
      responseType: 'blob'
    })

    // 检查响应数据
    console.log('Export response:', response)
    console.log('Response type:', typeof response)
    console.log('Response data:', response.data)

    // 创建下载链接
    let blob
    if (response.data instanceof Blob) {
      blob = response.data
    } else if (response instanceof Blob) {
      blob = response
    } else {
      // 如果响应不是Blob，创建一个新的Blob
      blob = new Blob([response.data || response], { type: 'text/csv;charset=utf-8' })
    }

    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `费用结算_${new Date().toISOString().slice(0, 10)}.csv`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)

    ElMessage.success('导出成功')
  } catch (error: any) {
    console.error('导出费用结算失败:', error)
    ElMessage.error('导出失败')
  } finally {
    exportLoading.value = false
  }
}

// 页面加载时获取数据
onMounted(() => {
  loadData()
  loadStatistics()
})
</script>

<style lang="scss" scoped>
.finance-page {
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

  .statistics-cards {
    margin-bottom: 20px;

    .stat-card {
      height: 100px;

      &.receivable {
        border-left: 4px solid #67c23a;
      }

      &.payable {
        border-left: 4px solid #e6a23c;
      }

      &.received {
        border-left: 4px solid #409eff;
      }

      &.paid {
        border-left: 4px solid #909399;
      }

      .stat-content {
        display: flex;
        align-items: center;
        height: 100%;

        .stat-icon {
          margin-right: 16px;
          color: #409eff;
        }

        .stat-info {
          flex: 1;

          .stat-value {
            font-size: 24px;
            font-weight: bold;
            color: #333;
            margin-bottom: 4px;
          }

          .stat-label {
            font-size: 14px;
            color: #666;
          }
        }
      }
    }
  }

  .search-card {
    margin-bottom: 20px;
  }

  .table-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .header-actions {
        display: flex;
        gap: 8px;
      }
    }

    .pagination {
      margin-top: 20px;
      display: flex;
      justify-content: center;
    }

    .overdue {
      color: #f56c6c;
      font-weight: bold;
    }
  }

  .detail-content {
    h3 {
      margin: 0 0 16px 0;
      color: #333;
      font-size: 16px;
      border-left: 4px solid #409eff;
      padding-left: 12px;
    }

    .expense-details {
      margin-top: 30px;
    }
  }
}
</style>
