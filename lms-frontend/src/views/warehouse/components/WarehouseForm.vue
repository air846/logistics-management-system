<template>
  <el-dialog
    v-model="visible"
    :title="dialogTitle"
    width="800px"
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
          <el-form-item label="仓库编码" prop="code">
            <el-input v-model="formData.code" placeholder="请输入仓库编码" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="仓库名称" prop="name">
            <el-input v-model="formData.name" placeholder="请输入仓库名称" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="仓库类型" prop="type">
            <el-select v-model="formData.type" placeholder="请选择仓库类型" style="width: 100%">
              <el-option
                v-for="item in WAREHOUSE_TYPE_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12" v-if="!isCreate">
          <el-form-item label="仓库状态" prop="status">
            <el-select v-model="formData.status" placeholder="请选择仓库状态" style="width: 100%">
              <el-option
                v-for="item in WAREHOUSE_STATUS_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-form-item label="仓库地址" prop="address">
        <el-input v-model="formData.address" placeholder="请输入仓库地址" />
      </el-form-item>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="联系人" prop="contactPerson">
            <el-input v-model="formData.contactPerson" placeholder="请输入联系人" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="联系电话" prop="contactPhone">
            <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="仓库容量(m³)" prop="capacity">
            <el-input-number v-model="formData.capacity" :min="0" :precision="2" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="管理员ID" prop="managerId">
            <el-input-number v-model="formData.managerId" :min="1" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="经度" prop="longitude">
            <el-input-number v-model="formData.longitude" :min="-180" :max="180" :precision="6" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="纬度" prop="latitude">
            <el-input-number v-model="formData.latitude" :min="-90" :max="90" :precision="6" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-form-item label="描述" prop="description">
        <el-input
          v-model="formData.description"
          type="textarea"
          :rows="3"
          placeholder="请输入仓库描述"
        />
      </el-form-item>
      
      <div v-if="!readonly && warehouse" class="form-info">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="已用容量">
              <el-input :value="formatCapacity(warehouse.usedCapacity)" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="剩余容量">
              <el-input :value="formatCapacity(warehouse.remainingCapacity)" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="使用率">
              <el-input :value="formatUsageRate(warehouse.usageRate)" readonly />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="创建时间">
              <el-input v-model="warehouse.createdAt" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="更新时间">
              <el-input v-model="warehouse.updatedAt" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="创建人">
              <el-input v-model="warehouse.createdBy" readonly />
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
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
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

// Props
interface Props {
  modelValue: boolean
  warehouse?: any
  readonly?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: false,
  warehouse: null,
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

// 表单数据
const formData = reactive({
  code: '',
  name: '',
  type: null,
  address: '',
  contactPerson: '',
  contactPhone: '',
  managerId: null,
  capacity: null,
  longitude: null,
  latitude: null,
  status: 1,
  description: ''
})

// 表单验证规则
const formRules: FormRules = {
  code: [
    { required: true, message: '请输入仓库编码', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入仓库名称', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择仓库类型', trigger: 'change' }
  ],
  address: [
    { required: true, message: '请输入仓库地址', trigger: 'blur' }
  ],
  capacity: [
    { required: true, message: '请输入仓库容量', trigger: 'blur' }
  ]
}

// 计算属性
const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const isCreate = computed(() => !props.warehouse)

const dialogTitle = computed(() => {
  if (props.readonly) return '查看仓库'
  return isCreate.value ? '新增仓库' : '编辑仓库'
})

// 监听props变化
watch(() => props.warehouse, (newWarehouse) => {
  if (newWarehouse) {
    Object.assign(formData, {
      code: newWarehouse.code,
      name: newWarehouse.name,
      type: newWarehouse.type,
      address: newWarehouse.address,
      contactPerson: newWarehouse.contactPerson,
      contactPhone: newWarehouse.contactPhone,
      managerId: newWarehouse.managerId,
      capacity: newWarehouse.capacity,
      longitude: newWarehouse.longitude,
      latitude: newWarehouse.latitude,
      status: newWarehouse.status,
      description: newWarehouse.description
    })
  } else {
    // 重置表单
    Object.assign(formData, {
      code: '',
      name: '',
      type: null,
      address: '',
      contactPerson: '',
      contactPhone: '',
      managerId: null,
      capacity: null,
      longitude: null,
      latitude: null,
      status: 1,
      description: ''
    })
  }
}, { immediate: true })

// 方法
const handleSave = async () => {
  if (!formRef.value) return
  
  try {
    const valid = await formRef.value.validate()
    if (!valid) return
    
    saving.value = true
    
    if (isCreate.value) {
      // 创建仓库
      const response = await request.post('/warehouses', formData)
      if (response.code === 0) {
        ElMessage.success('创建成功')
        emit('save')
      } else {
        ElMessage.error(response.message || '创建失败')
      }
    } else {
      // 更新仓库
      const updateData = {
        ...formData,
        id: props.warehouse.id,
        version: props.warehouse.version
      }
      const response = await request.put(`/warehouses/${props.warehouse.id}`, updateData)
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

const formatUsageRate = (rate: number) => {
  if (!rate) return '0%'
  return `${rate.toFixed(1)}%`
}

const formatCapacity = (capacity: number) => {
  if (!capacity) return '0 m³'
  return `${capacity.toLocaleString()} m³`
}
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
