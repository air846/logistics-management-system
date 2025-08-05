<template>
  <div class="order-form">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="120px"
      :disabled="readonly"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="客户ID" prop="customerId">
            <el-input-number v-model="formData.customerId" :min="1" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="客户名称" prop="customerName">
            <el-input v-model="formData.customerName" placeholder="请输入客户名称" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="客户电话" prop="customerPhone">
            <el-input v-model="formData.customerPhone" placeholder="请输入客户电话" />
          </el-form-item>
        </el-col>
        <el-col :span="12" v-if="!isCreate">
          <el-form-item label="订单状态" prop="status">
            <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
              <el-option
                v-for="item in ORDER_STATUS_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-form-item label="起始地址" prop="sourceAddress">
        <el-input v-model="formData.sourceAddress" placeholder="请输入起始地址" />
      </el-form-item>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="起始联系人" prop="sourceContact">
            <el-input v-model="formData.sourceContact" placeholder="请输入起始联系人" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="起始联系电话" prop="sourcePhone">
            <el-input v-model="formData.sourcePhone" placeholder="请输入起始联系电话" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-form-item label="目的地址" prop="destinationAddress">
        <el-input v-model="formData.destinationAddress" placeholder="请输入目的地址" />
      </el-form-item>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="目的联系人" prop="destinationContact">
            <el-input v-model="formData.destinationContact" placeholder="请输入目的联系人" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="目的联系电话" prop="destinationPhone">
            <el-input v-model="formData.destinationPhone" placeholder="请输入目的联系电话" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="预估费用" prop="estimatedFee">
            <el-input-number v-model="formData.estimatedFee" :min="0" :precision="2" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="总重量(kg)" prop="totalWeight">
            <el-input-number v-model="formData.totalWeight" :min="0" :precision="3" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="总体积(m³)" prop="totalVolume">
            <el-input-number v-model="formData.totalVolume" :min="0" :precision="3" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-form-item label="要求送达时间" prop="requiredDeliveryTime">
        <el-date-picker
          v-model="formData.requiredDeliveryTime"
          type="datetime"
          placeholder="请选择要求送达时间"
          format="YYYY-MM-DD HH:mm:ss"
          value-format="YYYY-MM-DD HH:mm:ss"
          style="width: 100%"
        />
      </el-form-item>
      
      <el-form-item label="备注" prop="remarks">
        <el-input
          v-model="formData.remarks"
          type="textarea"
          :rows="3"
          placeholder="请输入备注信息"
        />
      </el-form-item>
      
      <div v-if="!readonly && order" class="form-info">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="订单号">
              <el-input v-model="order.orderNo" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="创建时间">
              <el-input v-model="order.createdAt" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="创建人">
              <el-input v-model="order.createdBy" readonly />
            </el-form-item>
          </el-col>
        </el-row>
      </div>
    </el-form>
    
    <div class="form-actions">
      <el-button @click="handleCancel">取消</el-button>
      <el-button v-if="!readonly" type="primary" @click="handleSave">保存</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { createOrder, updateOrder, ORDER_STATUS_OPTIONS } from '@/api/order'
import type { OrderInfo, OrderCreate, OrderUpdate } from '@/api/order'

// Props
interface Props {
  order?: OrderInfo | null
  readonly?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  order: null,
  readonly: false
})

// Emits
const emit = defineEmits<{
  save: []
  cancel: []
}>()

// 响应式数据
const formRef = ref<FormInstance>()
const loading = ref(false)

// 表单数据
const formData = reactive<OrderCreate & { status?: number }>({
  customerId: 1001,
  customerName: '',
  customerPhone: '',
  sourceAddress: '',
  sourceContact: '',
  sourcePhone: '',
  destinationAddress: '',
  destinationContact: '',
  destinationPhone: '',
  estimatedFee: 0,
  totalWeight: 0,
  totalVolume: 0,
  requiredDeliveryTime: '',
  remarks: '',
  status: undefined
})

// 表单验证规则
const formRules: FormRules = {
  customerId: [
    { required: true, message: '请输入客户ID', trigger: 'blur' }
  ],
  customerName: [
    { required: true, message: '请输入客户名称', trigger: 'blur' }
  ],
  customerPhone: [
    { required: true, message: '请输入客户电话', trigger: 'blur' }
  ],
  sourceAddress: [
    { required: true, message: '请输入起始地址', trigger: 'blur' }
  ],
  sourceContact: [
    { required: true, message: '请输入起始联系人', trigger: 'blur' }
  ],
  sourcePhone: [
    { required: true, message: '请输入起始联系电话', trigger: 'blur' }
  ],
  destinationAddress: [
    { required: true, message: '请输入目的地址', trigger: 'blur' }
  ],
  destinationContact: [
    { required: true, message: '请输入目的联系人', trigger: 'blur' }
  ],
  destinationPhone: [
    { required: true, message: '请输入目的联系电话', trigger: 'blur' }
  ],
  estimatedFee: [
    { required: true, message: '请输入预估费用', trigger: 'blur' }
  ],
  totalWeight: [
    { required: true, message: '请输入总重量', trigger: 'blur' }
  ],
  totalVolume: [
    { required: true, message: '请输入总体积', trigger: 'blur' }
  ]
}

// 计算属性
const isCreate = computed(() => !props.order)

// 监听props变化
watch(() => props.order, (newOrder) => {
  if (newOrder) {
    Object.assign(formData, {
      customerId: newOrder.customerId,
      customerName: newOrder.customerName,
      customerPhone: newOrder.customerPhone,
      sourceAddress: newOrder.sourceAddress,
      sourceContact: newOrder.sourceContact,
      sourcePhone: newOrder.sourcePhone,
      destinationAddress: newOrder.destinationAddress,
      destinationContact: newOrder.destinationContact,
      destinationPhone: newOrder.destinationPhone,
      estimatedFee: newOrder.estimatedFee,
      totalWeight: newOrder.totalWeight,
      totalVolume: newOrder.totalVolume,
      requiredDeliveryTime: newOrder.requiredDeliveryTime,
      remarks: newOrder.remarks,
      status: newOrder.status
    })
  } else {
    // 重置表单
    Object.assign(formData, {
      customerId: 1001,
      customerName: '',
      customerPhone: '',
      sourceAddress: '',
      sourceContact: '',
      sourcePhone: '',
      destinationAddress: '',
      destinationContact: '',
      destinationPhone: '',
      estimatedFee: 0,
      totalWeight: 0,
      totalVolume: 0,
      requiredDeliveryTime: '',
      remarks: '',
      status: undefined
    })
  }
}, { immediate: true })

// 方法
const handleSave = async () => {
  if (!formRef.value) return
  
  try {
    const valid = await formRef.value.validate()
    if (!valid) return
    
    loading.value = true
    
    if (isCreate.value) {
      // 创建订单
      const response = await createOrder(formData)
      if (response.code === 0) {
        ElMessage.success('创建成功')
        emit('save')
      } else {
        ElMessage.error(response.message || '创建失败')
      }
    } else {
      // 更新订单
      const updateData: OrderUpdate = {
        ...formData,
        id: props.order!.id,
        version: props.order!.version
      }
      const response = await updateOrder(props.order!.id, updateData)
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
    loading.value = false
  }
}

const handleCancel = () => {
  emit('cancel')
}
</script>

<style lang="scss" scoped>
.order-form {
  .form-info {
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid #ebeef5;
  }
  
  .form-actions {
    margin-top: 30px;
    text-align: right;
    
    .el-button {
      margin-left: 10px;
    }
  }
}
</style>
