<template>
  <!-- Element Plus 上传组件封装 -->
  <el-upload
    v-model:file-list="fileList"
    :action="actionUrl"
    :drag="drag"
    :multiple="multiple"
    :limit="limit"
    :accept="accept"
    :headers="headers"
    :show-file-list="false"
    :before-upload="beforeUpload"
    :on-success="handleSuccess"
    :on-error="handleError"
    :on-exceed="handleExceed"
  >
    <el-button type="primary">{{ buttonText }}</el-button>
    <template #tip>
      <div class="el-upload__tip">{{ tipText }}</div>
    </template>
  </el-upload>
</template>

<script setup lang="ts">
// -----------------------------------------------------------------------------
// FileUpload.vue
// 封装 Element-Plus ElUpload 组件，统一处理文件大小限制、拖拽、事件透传等逻辑。
// 被 FileManager.vue 等页面复用。
// -----------------------------------------------------------------------------
import { ref, watch } from 'vue'
import { ElMessage, type UploadUserFile, type UploadRawFile } from 'element-plus'

// -------------------------
// Props & Emits Definition
// -------------------------
const props = withDefaults(
  defineProps<{
    /** v-model 绑定的文件列表 */
    modelValue: UploadUserFile[]
    /** 是否支持多文件上传 */
    multiple?: boolean
    /** 最大可上传文件数量 */
    limit?: number
    /** 是否允许拖拽上传 */
    drag?: boolean
    /** 接受的文件类型（同 input accept）*/
    accept?: string
    /** 单文件最大体积（MB） */
    maxSize?: number
    /** 上传按钮文本 */
    buttonText?: string
    /** 上传提示文本 */
    tipText?: string
  }>(),
  {
    multiple: false,
    limit: 1,
    drag: false,
    accept: '*',
    maxSize: 10, // MB
    buttonText: '选择文件',
    tipText: ''
  }
)

const emits = defineEmits<{
  /** v-model 双向绑定 */
  (e: 'update:modelValue', val: UploadUserFile[]): void
  /** 上传成功 */
  (e: 'success', response: any, file: UploadUserFile): void
  /** 上传失败 */
  (e: 'error', error: any, file: UploadUserFile): void
}>()

// -------------------------
// Reactive State
// -------------------------
const fileList = ref<UploadUserFile[]>(props.modelValue || [])

// -------------------------
// Computed / Consts
// -------------------------
/** 上传地址（根据后端接口修改） */
const actionUrl = '/api/files/upload'

/** HTTP 头部（如需要 token，可在此处统一添加） */
const headers: Record<string, string> = {}

// -------------------------
// Watchers
// -------------------------
watch(
  () => props.modelValue,
  (val) => {
    // 外部变动 → 内部同步
    fileList.value = val
  }
)

watch(fileList, (list) => {
  // 内部变动 → 向外同步
  emits('update:modelValue', list)
})

// -------------------------
// Handlers
// -------------------------
/**
 * 上传前校验文件大小 / 数量
 */
const beforeUpload = (rawFile: UploadRawFile) => {
  if (!rawFile) return false
  const isSizeAllowed = rawFile.size / 1024 / 1024 < (props.maxSize || 10)
  if (!isSizeAllowed) {
    ElMessage.error(`文件大小不能超过 ${props.maxSize}MB`)
  }
  return isSizeAllowed
}

/** 成功回调，向上传递 */
const handleSuccess = (response: any, file: UploadUserFile) => {
  emits('success', response, file)
}

/** 失败回调，向上传递 */
const handleError = (error: any, file: UploadUserFile) => {
  emits('error', error, file)
}

/** 文件超出限制时的提示 */
const handleExceed = () => {
  ElMessage.warning(`最多只能上传 ${props.limit} 个文件`)
}
</script>

<style scoped>
/* 简单覆写按钮 & 拖拽区域样式，可按需调整 */
.el-upload {
  display: inline-block;
}
</style> 