<template>
  <div class="file-manager">
    <h1>文件管理</h1>
    
    <!-- 文件上传区域 -->
    <el-card class="upload-card">
      <template #header>
        <span>文件上传</span>
      </template>
      
      <el-tabs v-model="activeTab">
        <el-tab-pane label="单文件上传" name="single">
          <FileUpload
            v-model="singleFiles"
            :multiple="false"
            :limit="1"
            accept="image/*,.pdf,.doc,.docx,.xls,.xlsx"
            :max-size="10"
            button-text="选择文件"
            tip-text="支持图片、PDF、Word、Excel格式，单个文件不超过10MB"
            @success="handleUploadSuccess"
            @error="handleUploadError"
          />
        </el-tab-pane>
        
        <el-tab-pane label="多文件上传" name="multiple">
          <FileUpload
            v-model="multipleFiles"
            :multiple="true"
            :limit="5"
            accept="image/*,.pdf,.doc,.docx,.xls,.xlsx"
            :max-size="10"
            button-text="选择多个文件"
            tip-text="最多可选择5个文件，每个文件不超过10MB"
            @success="handleUploadSuccess"
            @error="handleUploadError"
          />
        </el-tab-pane>
        
        <el-tab-pane label="拖拽上传" name="drag">
          <FileUpload
            v-model="dragFiles"
            :multiple="true"
            :limit="3"
            :drag="true"
            accept="image/*,.pdf"
            :max-size="5"
            tip-text="支持拖拽上传，最多3个文件，每个文件不超过5MB"
            @success="handleUploadSuccess"
            @error="handleUploadError"
          />
        </el-tab-pane>
      </el-tabs>
    </el-card>
    
    <!-- 上传历史 -->
    <el-card class="history-card">
      <template #header>
        <div class="card-header">
          <span>上传历史</span>
          <el-button type="danger" size="small" @click="clearHistory">清空历史</el-button>
        </div>
      </template>
      
      <el-table :data="uploadHistory" stripe style="width: 100%">
        <el-table-column prop="originalName" label="文件名" width="200" show-overflow-tooltip />
        <el-table-column prop="fileSize" label="文件大小" width="120">
          <template #default="scope">
            {{ formatFileSize(scope.row.fileSize) }}
          </template>
        </el-table-column>
        <el-table-column prop="contentType" label="文件类型" width="150" />
        <el-table-column prop="uploadTime" label="上传时间" width="180" />
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="previewFile(scope.row)">预览</el-button>
            <el-button type="success" size="small" @click="downloadFile(scope.row)">下载</el-button>
            <el-button type="danger" size="small" @click="deleteFile(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div v-if="uploadHistory.length === 0" class="empty-state">
        <el-empty description="暂无上传记录" />
      </div>
    </el-card>
    
    <!-- 文件预览对话框 -->
    <el-dialog
      v-model="previewVisible"
      title="文件预览"
      width="80%"
      :close-on-click-modal="false"
    >
      <div class="preview-container">
        <img
          v-if="isImage(previewFileInfo?.originalName)"
          :src="getPreviewUrl(previewFileInfo?.fileName)"
          style="width: 100%; max-height: 500px; object-fit: contain;"
          alt="预览图片"
        />
        <iframe
          v-else-if="isPdf(previewFileInfo?.originalName)"
          :src="getPreviewUrl(previewFileInfo?.fileName)"
          style="width: 100%; height: 500px; border: none;"
        />
        <div v-else class="file-info">
          <el-icon size="48"><Document /></el-icon>
          <p>{{ previewFileInfo?.originalName }}</p>
          <p>文件大小: {{ formatFileSize(previewFileInfo?.fileSize) }}</p>
          <p>文件类型: {{ previewFileInfo?.contentType }}</p>
          <el-button type="primary" @click="downloadFile(previewFileInfo)">
            <el-icon><Download /></el-icon>
            下载文件
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type UploadUserFile } from 'element-plus'
import { Document, Download } from '@element-plus/icons-vue'
import FileUpload from '@/components/FileUpload.vue'
import request from '@/api/request'

// 响应式数据
const activeTab = ref('single')
const singleFiles = ref<UploadUserFile[]>([])
const multipleFiles = ref<UploadUserFile[]>([])
const dragFiles = ref<UploadUserFile[]>([])
const uploadHistory = ref<any[]>([])
const previewVisible = ref(false)
const previewFileInfo = ref<any>(null)

// 方法
const handleUploadSuccess = (response: any, file: UploadUserFile) => {
  // 添加到上传历史
  const historyItem = {
    ...response.data,
    uploadTime: new Date().toLocaleString()
  }
  uploadHistory.value.unshift(historyItem)
  
  // 保存到本地存储
  saveHistoryToStorage()
  
  ElMessage.success(`文件 ${file.name} 上传成功`)
}

const handleUploadError = (error: any, file: UploadUserFile) => {
  ElMessage.error(`文件 ${file.name} 上传失败: ${error.message}`)
}

const previewFile = (fileInfo: any) => {
  previewFileInfo.value = fileInfo
  previewVisible.value = true
}

const downloadFile = (fileInfo: any) => {
  const link = document.createElement('a')
  link.href = `/api/files/download/${fileInfo.fileName}`
  link.download = fileInfo.originalName
  link.click()
}

const deleteFile = async (fileInfo: any) => {
  try {
    await ElMessageBox.confirm(`确定要删除文件 ${fileInfo.originalName} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const response = await request.delete(`/files/${fileInfo.fileName}`)
    if (response.code === 0) {
      // 从历史记录中移除
      const index = uploadHistory.value.findIndex(item => item.fileName === fileInfo.fileName)
      if (index > -1) {
        uploadHistory.value.splice(index, 1)
        saveHistoryToStorage()
      }
      ElMessage.success('删除成功')
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败: ' + error.message)
    }
  }
}

const clearHistory = async () => {
  try {
    await ElMessageBox.confirm('确定要清空所有上传历史吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    uploadHistory.value = []
    saveHistoryToStorage()
    ElMessage.success('历史记录已清空')
  } catch {
    // 用户取消
  }
}

const isImage = (fileName?: string) => {
  if (!fileName) return false
  const imageExtensions = ['.jpg', '.jpeg', '.png', '.gif', '.bmp', '.webp']
  return imageExtensions.some(ext => fileName.toLowerCase().endsWith(ext))
}

const isPdf = (fileName?: string) => {
  if (!fileName) return false
  return fileName.toLowerCase().endsWith('.pdf')
}

const getPreviewUrl = (fileName?: string) => {
  return fileName ? `/api/files/preview/${fileName}` : ''
}

const formatFileSize = (size?: number) => {
  if (!size) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB']
  let index = 0
  let fileSize = size
  
  while (fileSize >= 1024 && index < units.length - 1) {
    fileSize /= 1024
    index++
  }
  
  return `${fileSize.toFixed(2)} ${units[index]}`
}

const saveHistoryToStorage = () => {
  localStorage.setItem('uploadHistory', JSON.stringify(uploadHistory.value))
}

const loadHistoryFromStorage = () => {
  const saved = localStorage.getItem('uploadHistory')
  if (saved) {
    try {
      uploadHistory.value = JSON.parse(saved)
    } catch (error) {
      console.error('加载上传历史失败:', error)
    }
  }
}

// 生命周期
onMounted(() => {
  loadHistoryFromStorage()
})
</script>

<style lang="scss" scoped>
.file-manager {
  padding: 20px;
  
  h1 {
    margin-bottom: 20px;
    color: #333;
  }
  
  .upload-card {
    margin-bottom: 20px;
  }
  
  .history-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    
    .empty-state {
      padding: 40px 0;
    }
  }
  
  .preview-container {
    text-align: center;
    
    .file-info {
      padding: 20px;
      
      .el-icon {
        color: #909399;
        margin-bottom: 10px;
      }
      
      p {
        margin: 10px 0;
        color: #606266;
      }
    }
  }
}
</style>
