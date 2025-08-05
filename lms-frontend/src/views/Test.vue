<template>
  <div class="test-page">
    <h1>API连接测试</h1>
    
    <el-card class="test-card">
      <h3>后端连接测试</h3>
      
      <el-button @click="testPing" type="primary">测试Ping</el-button>
      <el-button @click="testHealth" type="primary">测试健康检查</el-button>
      <el-button @click="testJwtConfig" type="info">测试JWT配置</el-button>
      <el-button @click="testDatabase" type="info">测试数据库连接</el-button>
      <el-button @click="testAuth" type="warning">测试用户认证</el-button>
      <el-button @click="resetAdminPassword" type="danger">重置admin密码</el-button>
      <el-button @click="testSimpleLogin" type="success">简单登录测试</el-button>
      <el-button @click="testLogin" type="success">正式登录测试</el-button>
      
      <div class="result-area" v-if="testResult">
        <h4>测试结果:</h4>
        <pre>{{ testResult }}</pre>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/api/request'

const testResult = ref('')

const testPing = async () => {
  try {
    const response = await request.get('/test/ping')
    testResult.value = `Ping响应: ${response}`
    ElMessage.success('Ping成功')
  } catch (error: any) {
    testResult.value = `Ping错误: ${error.message}`
    ElMessage.error('Ping失败')
  }
}

const testHealth = async () => {
  try {
    const response = await request.get('/test/health')
    testResult.value = JSON.stringify(response, null, 2)
    ElMessage.success('健康检查成功')
  } catch (error: any) {
    testResult.value = `错误: ${error.message}`
    ElMessage.error('健康检查失败')
  }
}

const testJwtConfig = async () => {
  try {
    const response = await request.get('/test/jwt-config')
    testResult.value = JSON.stringify(response, null, 2)
    ElMessage.success('JWT配置检查完成')
  } catch (error: any) {
    testResult.value = `错误: ${error.message}`
    ElMessage.error('JWT配置检查失败')
  }
}

const testDatabase = async () => {
  try {
    const response = await request.get('/test/db')
    testResult.value = JSON.stringify(response, null, 2)
    ElMessage.success('数据库连接成功')
  } catch (error: any) {
    testResult.value = `错误: ${error.message}`
    ElMessage.error('数据库连接失败')
  }
}

const testAuth = async () => {
  try {
    const response = await request.post('/test/auth', {
      username: 'admin',
      password: '123456'
    })
    testResult.value = JSON.stringify(response, null, 2)
    ElMessage.success('认证测试完成')
  } catch (error: any) {
    testResult.value = `错误: ${error.message}`
    ElMessage.error('认证测试失败')
  }
}

const resetAdminPassword = async () => {
  try {
    const response = await request.post('/test/reset-admin')
    testResult.value = JSON.stringify(response, null, 2)
    ElMessage.success('密码重置成功')
  } catch (error: any) {
    testResult.value = `错误: ${error.message}`
    ElMessage.error('密码重置失败')
  }
}

const testSimpleLogin = async () => {
  try {
    const response = await request.post('/test/simple-login', {
      username: 'admin',
      password: '123456'
    })
    testResult.value = JSON.stringify(response, null, 2)
    ElMessage.success('简单登录测试完成')
  } catch (error: any) {
    testResult.value = `错误: ${error.message}`
    ElMessage.error('简单登录测试失败')
  }
}

const testLogin = async () => {
  try {
    const response = await request.post('/auth/login', {
      username: 'admin',
      password: '123456'
    })
    testResult.value = JSON.stringify(response, null, 2)
    ElMessage.success('登录测试成功')
  } catch (error: any) {
    testResult.value = `错误: ${error.message}`
    ElMessage.error('登录测试失败')
  }
}
</script>

<style lang="scss" scoped>
.test-page {
  padding: 20px;
  
  h1 {
    margin-bottom: 20px;
    color: #333;
  }
}

.test-card {
  max-width: 800px;
  
  h3 {
    margin-bottom: 20px;
    color: #666;
  }
  
  .el-button {
    margin-right: 10px;
    margin-bottom: 20px;
  }
}

.result-area {
  margin-top: 20px;
  padding: 15px;
  background-color: #f5f5f5;
  border-radius: 4px;
  
  h4 {
    margin-bottom: 10px;
    color: #333;
  }
  
  pre {
    background-color: #fff;
    padding: 10px;
    border-radius: 4px;
    border: 1px solid #ddd;
    overflow-x: auto;
    font-size: 12px;
  }
}
</style>
