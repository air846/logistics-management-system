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
      <!-- 基本信息 -->
      <el-divider content-position="left">基本信息</el-divider>
      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="车辆编号" prop="vehicleNo">
            <el-input v-model="formData.vehicleNo" placeholder="请输入车辆编号" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="车牌号" prop="licensePlate">
            <el-input v-model="formData.licensePlate" placeholder="请输入车牌号" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="车辆类型" prop="vehicleType">
            <el-select v-model="formData.vehicleType" placeholder="请选择车辆类型" style="width: 100%">
              <el-option
                v-for="item in VEHICLE_TYPE_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="车辆品牌" prop="brand">
            <el-input v-model="formData.brand" placeholder="请输入车辆品牌" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="车辆型号" prop="model">
            <el-input v-model="formData.model" placeholder="请输入车辆型号" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="车辆颜色" prop="color">
            <el-input v-model="formData.color" placeholder="请输入车辆颜色" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="发动机号" prop="engineNo">
            <el-input v-model="formData.engineNo" placeholder="请输入发动机号" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="车架号" prop="vin">
            <el-input v-model="formData.vin" placeholder="请输入车架号" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <!-- 技术参数 -->
      <el-divider content-position="left">技术参数</el-divider>
      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="载重量(吨)" prop="loadCapacity">
            <el-input-number v-model="formData.loadCapacity" :min="0" :precision="2" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="载货体积(m³)" prop="cargoVolume">
            <el-input-number v-model="formData.cargoVolume" :min="0" :precision="2" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="燃油类型" prop="fuelType">
            <el-select v-model="formData.fuelType" placeholder="请选择燃油类型" style="width: 100%">
              <el-option
                v-for="item in FUEL_TYPE_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <!-- 购买信息 -->
      <el-divider content-position="left">购买信息</el-divider>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="购买日期" prop="purchaseDate">
            <el-date-picker
              v-model="formData.purchaseDate"
              type="date"
              placeholder="请选择购买日期"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="购买价格(元)" prop="purchasePrice">
            <el-input-number v-model="formData.purchasePrice" :min="0" :precision="2" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <!-- 驾驶员信息 -->
      <el-divider content-position="left">驾驶员信息</el-divider>
      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="驾驶员ID" prop="driverId">
            <el-input-number v-model="formData.driverId" :min="1" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="驾驶员姓名" prop="driverName">
            <el-input v-model="formData.driverName" placeholder="请输入驾驶员姓名" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="驾驶员电话" prop="driverPhone">
            <el-input v-model="formData.driverPhone" placeholder="请输入驾驶员电话" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <!-- 位置信息 -->
      <el-divider content-position="left">位置信息</el-divider>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="当前位置" prop="currentLocation">
            <el-input v-model="formData.currentLocation" placeholder="请输入当前位置" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="经度" prop="longitude">
            <el-input-number v-model="formData.longitude" :min="-180" :max="180" :precision="6" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="纬度" prop="latitude">
            <el-input-number v-model="formData.latitude" :min="-90" :max="90" :precision="6" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <!-- 其他信息 -->
      <el-divider content-position="left">其他信息</el-divider>
      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="总里程(公里)" prop="totalMileage">
            <el-input-number v-model="formData.totalMileage" :min="0" :precision="2" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="年检到期日期" prop="inspectionExpireDate">
            <el-date-picker
              v-model="formData.inspectionExpireDate"
              type="date"
              placeholder="请选择年检到期日期"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="保险到期日期" prop="insuranceExpireDate">
            <el-date-picker
              v-model="formData.insuranceExpireDate"
              type="date"
              placeholder="请选择保险到期日期"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20" v-if="!isCreate">
        <el-col :span="12">
          <el-form-item label="车辆状态" prop="status">
            <el-select v-model="formData.status" placeholder="请选择车辆状态" style="width: 100%">
              <el-option
                v-for="item in VEHICLE_STATUS_OPTIONS"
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

// 车辆类型选项
const VEHICLE_TYPE_OPTIONS = [
  { value: 1, label: '小型货车' },
  { value: 2, label: '中型货车' },
  { value: 3, label: '大型货车' },
  { value: 4, label: '厢式货车' },
  { value: 5, label: '冷藏车' },
  { value: 6, label: '危险品运输车' }
]

// 燃油类型选项
const FUEL_TYPE_OPTIONS = [
  { value: 1, label: '汽油' },
  { value: 2, label: '柴油' },
  { value: 3, label: '电动' },
  { value: 4, label: '混合动力' },
  { value: 5, label: '液化天然气' },
  { value: 6, label: '压缩天然气' }
]

// 车辆状态选项
const VEHICLE_STATUS_OPTIONS = [
  { value: 1, label: '可用' },
  { value: 2, label: '使用中' },
  { value: 3, label: '维修中' },
  { value: 4, label: '停用' },
  { value: 5, label: '年检中' }
]

// Props
interface Props {
  modelValue: boolean
  vehicle?: any
  readonly?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: false,
  vehicle: null,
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
  vehicleNo: '',
  licensePlate: '',
  vehicleType: null,
  brand: '',
  model: '',
  color: '',
  engineNo: '',
  vin: '',
  loadCapacity: null,
  cargoVolume: null,
  fuelType: null,
  purchaseDate: null,
  purchasePrice: null,
  driverId: null,
  driverName: '',
  driverPhone: '',
  currentLocation: '',
  longitude: null,
  latitude: null,
  totalMileage: null,
  inspectionExpireDate: null,
  insuranceExpireDate: null,
  status: 1,
  remark: ''
})

// 表单验证规则
const formRules: FormRules = {
  vehicleNo: [
    { required: true, message: '请输入车辆编号', trigger: 'blur' }
  ],
  licensePlate: [
    { required: true, message: '请输入车牌号', trigger: 'blur' }
  ],
  vehicleType: [
    { required: true, message: '请选择车辆类型', trigger: 'change' }
  ]
}

// 计算属性
const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const isCreate = computed(() => !props.vehicle)

const dialogTitle = computed(() => {
  if (props.readonly) return '查看车辆'
  return isCreate.value ? '新增车辆' : '编辑车辆'
})

// 监听props变化
watch(() => props.vehicle, (newVehicle) => {
  if (newVehicle) {
    Object.assign(formData, {
      vehicleNo: newVehicle.vehicleNo,
      licensePlate: newVehicle.licensePlate,
      vehicleType: newVehicle.vehicleType,
      brand: newVehicle.brand,
      model: newVehicle.model,
      color: newVehicle.color,
      engineNo: newVehicle.engineNo,
      vin: newVehicle.vin,
      loadCapacity: newVehicle.loadCapacity,
      cargoVolume: newVehicle.cargoVolume,
      fuelType: newVehicle.fuelType,
      purchaseDate: newVehicle.purchaseDate,
      purchasePrice: newVehicle.purchasePrice,
      driverId: newVehicle.driverId,
      driverName: newVehicle.driverName,
      driverPhone: newVehicle.driverPhone,
      currentLocation: newVehicle.currentLocation,
      longitude: newVehicle.longitude,
      latitude: newVehicle.latitude,
      totalMileage: newVehicle.totalMileage,
      inspectionExpireDate: newVehicle.inspectionExpireDate,
      insuranceExpireDate: newVehicle.insuranceExpireDate,
      status: newVehicle.status,
      remark: newVehicle.remark
    })
  } else {
    // 重置表单
    Object.assign(formData, {
      vehicleNo: '',
      licensePlate: '',
      vehicleType: null,
      brand: '',
      model: '',
      color: '',
      engineNo: '',
      vin: '',
      loadCapacity: null,
      cargoVolume: null,
      fuelType: null,
      purchaseDate: null,
      purchasePrice: null,
      driverId: null,
      driverName: '',
      driverPhone: '',
      currentLocation: '',
      longitude: null,
      latitude: null,
      totalMileage: null,
      inspectionExpireDate: null,
      insuranceExpireDate: null,
      status: 1,
      remark: ''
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
      // 创建车辆
      const response = await request.post('/test/vehicles', formData)
      if (response.code === 0) {
        ElMessage.success('创建成功')
        emit('save')
      } else {
        ElMessage.error(response.message || '创建失败')
      }
    } else {
      // 更新车辆
      const updateData = {
        ...formData,
        id: props.vehicle.id,
        version: props.vehicle.version
      }
      const response = await request.put(`/test/vehicles/${props.vehicle.id}`, updateData)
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
</script>

<style lang="scss" scoped>
.dialog-footer {
  text-align: right;
  
  .el-button {
    margin-left: 10px;
  }
}
</style>
