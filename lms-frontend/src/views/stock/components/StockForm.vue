<template>
  <el-dialog
    v-model="visible"
    :title="dialogTitle"
    width="900px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="120px"
      :disabled="readonly"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="仓库" prop="warehouseId">
            <el-select v-model="formData.warehouseId" placeholder="请选择仓库" style="width: 100%">
              <el-option
                v-for="item in warehouseOptions"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="SKU" prop="sku">
            <el-input v-model="formData.sku" placeholder="请输入SKU" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="商品名称" prop="productName">
            <el-input v-model="formData.productName" placeholder="请输入商品名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="商品规格" prop="specification">
            <el-input v-model="formData.specification" placeholder="请输入商品规格" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="总库存数量" prop="totalQuantity">
            <el-input-number v-model="formData.totalQuantity" :min="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="可用数量" prop="availableQuantity">
            <el-input-number v-model="formData.availableQuantity" :min="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="预留数量" prop="reservedQuantity">
            <el-input-number v-model="formData.reservedQuantity" :min="0" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="安全库存" prop="safetyStock">
            <el-input-number v-model="formData.safetyStock" :min="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="最大库存" prop="maxStock">
            <el-input-number v-model="formData.maxStock" :min="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="单位" prop="unit">
            <el-input v-model="formData.unit" placeholder="请输入单位" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="库位号" prop="locationCode">
            <el-input v-model="formData.locationCode" placeholder="请输入库位号" />
          </el-form-item>
        </el-col>
        <el-col :span="12" v-if="!isCreate">
          <el-form-item label="库存状态" prop="status">
            <el-select v-model="formData.status" placeholder="请选择库存状态" style="width: 100%">
              <el-option
                v-for="item in STOCK_STATUS_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-form-item label="备注" prop="remark">
        <el-input
          v-model="formData.remark"
          type="textarea"
          :rows="3"
          placeholder="请输入备注信息"
        />
      </el-form-item>
      
      <div v-if="!readonly && stock" class="form-info">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="创建时间">
              <el-input v-model="stock.createdAt" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="更新时间">
              <el-input v-model="stock.updatedAt" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="创建人">
              <el-input v-model="stock.createdBy" readonly />
            </el-form-item>
          </el-col>
        </el-row>
      </div>
    </el-form>
    
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button v-if="!readonly" type="primary" @click="handleSave" :loading="saving">保存</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import request from '@/api/request'

// 库存状态选项
const STOCK_STATUS_OPTIONS = [
  { value: 1, label: '正常' },
  { value: 2, label: '冻结' },
  { value: 3, label: '损坏' }
]

// Props
interface Props {
  modelValue: boolean
  stock?: any
  readonly?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: false,
  stock: null,
  readonly: false
})

// Emits
const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  save: []
}>()

// 响应式数据
const formRef = ref<FormInstance>()
const saving = ref(false)
const warehouseOptions = ref([])

// 表单数据
const formData = reactive({
  warehouseId: null,
  sku: '',
  productName: '',
  specification: '',
  totalQuantity: 0,
  availableQuantity: 0,
  reservedQuantity: 0,
  safetyStock: 0,
  maxStock: null,
  unit: '件',
  locationCode: '',
  status: 1,
  remark: ''
})

// 表单验证规则
const formRules: FormRules = {
  warehouseId: [
    { required: true, message: '请选择仓库', trigger: 'change' }
  ],
  sku: [
    { required: true, message: '请输入SKU', trigger: 'blur' }
  ],
  productName: [
    { required: true, message: '请输入商品名称', trigger: 'blur' }
  ],
  totalQuantity: [
    { required: true, message: '请输入总库存数量', trigger: 'blur' }
  ],
  availableQuantity: [
    { required: true, message: '请输入可用数量', trigger: 'blur' }
  ]
}

// 计算属性
const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const isCreate = computed(() => !props.stock)

const dialogTitle = computed(() => {
  if (props.readonly) return '查看库存'
  return isCreate.value ? '新增库存' : '编辑库存'
})

// 监听props变化
watch(() => props.stock, (newStock) => {
  if (newStock) {
    Object.assign(formData, {
      warehouseId: newStock.warehouseId,
      sku: newStock.sku,
      productName: newStock.productName,
      specification: newStock.productSpec,
      totalQuantity: newStock.totalQuantity,
      availableQuantity: newStock.availableQuantity,
      reservedQuantity: newStock.reservedQuantity,
      safetyStock: newStock.safetyStock,
      maxStock: newStock.maxStock,
      unit: newStock.productUnit,
      locationCode: newStock.locationCode,
      status: newStock.status,
      remark: newStock.remark
    })
  } else {
    // 重置表单
    Object.assign(formData, {
      warehouseId: null,
      sku: '',
      productName: '',
      specification: '',
      totalQuantity: 0,
      availableQuantity: 0,
      reservedQuantity: 0,
      safetyStock: 0,
      maxStock: null,
      unit: '件',
      locationCode: '',
      status: 1,
      remark: ''
    })
  }
}, { immediate: true })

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

const handleSave = async () => {
  if (!formRef.value) return
  
  try {
    const valid = await formRef.value.validate()
    if (!valid) return
    
    saving.value = true
    
    if (isCreate.value) {
      // 创建库存
      const response = await request.post('/stocks', formData)
      if (response.code === 0) {
        ElMessage.success('创建成功')
        emit('save')
      } else {
        ElMessage.error(response.message || '创建失败')
      }
    } else {
      // 更新库存
      const updateData = {
        ...formData,
        id: props.stock.id,
        version: props.stock.version
      }
      const response = await request.put(`/stocks/${props.stock.id}`, updateData)
      if (response.code === 0) {
        ElMessage.success('更新成功')
        emit('save')
      } else {
        ElMessage.error(response.message || '更新失败')
      }
    }
  } catch (error: any) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    saving.value = false
  }
}

const handleClose = () => {
  visible.value = false
}

// 生命周期
onMounted(() => {
  loadWarehouses()
})
</script>

<style lang="scss" scoped>
.form-info {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.dialog-footer {
  text-align: right;
  
  .el-button {
    margin-left: 10px;
  }
}
</style>
