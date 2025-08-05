<template>
  <div class="system-page">
    <div class="page-header">
      <h1>系统设置</h1>
      <p>管理系统配置、数据字典和系统参数</p>
    </div>

    <!-- 统计卡片 -->
    <div class="statistics-cards">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="stat-card configs">
            <div class="stat-content">
              <div class="stat-icon">
                <el-icon size="32"><Setting /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.totalConfigs }}</div>
                <div class="stat-label">配置项总数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card dicts">
            <div class="stat-content">
              <div class="stat-icon">
                <el-icon size="32"><Collection /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.totalDictTypes }}</div>
                <div class="stat-label">字典类型</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card items">
            <div class="stat-content">
              <div class="stat-icon">
                <el-icon size="32"><List /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.totalDictItems }}</div>
                <div class="stat-label">字典项总数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card system">
            <div class="stat-content">
              <div class="stat-icon">
                <el-icon size="32"><Monitor /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.systemConfigs }}</div>
                <div class="stat-label">系统配置</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 主要内容区域 -->
    <el-row :gutter="20">
      <!-- 系统配置 -->
      <el-col :span="14">
        <el-card class="config-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>系统配置</span>
              <div class="header-actions">
                <el-button type="primary" size="small" @click="saveConfigs" :loading="saving">
                  <el-icon><Check /></el-icon>
                  保存配置
                </el-button>
                <el-button size="small" @click="loadConfigs">
                  <el-icon><Refresh /></el-icon>
                  重新加载
                </el-button>
              </div>
            </div>
          </template>

          <el-tabs v-model="activeConfigTab" type="border-card">
            <el-tab-pane label="系统配置" name="SYSTEM">
              <div class="config-group">
                <div v-for="(config, key) in configs.SYSTEM" :key="key" class="config-item">
                  <el-form-item :label="config.configName">
                    <el-input
                      v-if="config.configType === 'STRING'"
                      v-model="config.configValue"
                      :placeholder="config.configName"
                    />
                    <el-input-number
                      v-else-if="config.configType === 'NUMBER'"
                      v-model.number="config.configValue"
                      :min="0"
                      style="width: 100%"
                    />
                    <el-switch
                      v-else-if="config.configType === 'BOOLEAN'"
                      v-model="config.configValue"
                      :active-value="'true'"
                      :inactive-value="'false'"
                    />
                    <span class="config-desc">{{ config.description || config.configName }}</span>
                  </el-form-item>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="业务配置" name="BUSINESS">
              <div class="config-group">
                <div v-for="(config, key) in configs.BUSINESS" :key="key" class="config-item">
                  <el-form-item :label="config.configName">
                    <el-input
                      v-if="config.configType === 'STRING'"
                      v-model="config.configValue"
                      :placeholder="config.configName"
                    />
                    <el-input-number
                      v-else-if="config.configType === 'NUMBER'"
                      v-model.number="config.configValue"
                      :min="0"
                      style="width: 100%"
                    />
                    <el-switch
                      v-else-if="config.configType === 'BOOLEAN'"
                      v-model="config.configValue"
                      :active-value="'true'"
                      :inactive-value="'false'"
                    />
                    <span class="config-desc">{{ config.description || config.configName }}</span>
                  </el-form-item>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="安全配置" name="SECURITY">
              <div class="config-group">
                <div v-for="(config, key) in configs.SECURITY" :key="key" class="config-item">
                  <el-form-item :label="config.configName">
                    <el-input
                      v-if="config.configType === 'STRING'"
                      v-model="config.configValue"
                      :placeholder="config.configName"
                    />
                    <el-input-number
                      v-else-if="config.configType === 'NUMBER'"
                      v-model.number="config.configValue"
                      :min="0"
                      style="width: 100%"
                    />
                    <el-switch
                      v-else-if="config.configType === 'BOOLEAN'"
                      v-model="config.configValue"
                      :active-value="'true'"
                      :inactive-value="'false'"
                    />
                    <span class="config-desc">{{ config.description || config.configName }}</span>
                  </el-form-item>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="通知配置" name="NOTIFICATION">
              <div class="config-group">
                <div v-for="(config, key) in configs.NOTIFICATION" :key="key" class="config-item">
                  <el-form-item :label="config.configName">
                    <el-input
                      v-if="config.configType === 'STRING'"
                      v-model="config.configValue"
                      :placeholder="config.configName"
                    />
                    <el-input-number
                      v-else-if="config.configType === 'NUMBER'"
                      v-model.number="config.configValue"
                      :min="0"
                      style="width: 100%"
                    />
                    <el-switch
                      v-else-if="config.configType === 'BOOLEAN'"
                      v-model="config.configValue"
                      :active-value="'true'"
                      :inactive-value="'false'"
                    />
                    <span class="config-desc">{{ config.description || config.configName }}</span>
                  </el-form-item>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>

      <!-- 数据字典 -->
      <el-col :span="10">
        <el-card class="dict-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>数据字典</span>
              <div class="header-actions">
                <el-button type="primary" size="small">
                  <el-icon><Plus /></el-icon>
                  新增字典
                </el-button>
              </div>
            </div>
          </template>

          <div class="dict-list">
            <div v-for="dict in dicts" :key="dict.dictCode" class="dict-item">
              <div class="dict-header" @click="toggleDict(dict.dictCode)">
                <div class="dict-info">
                  <span class="dict-name">{{ dict.dictName }}</span>
                  <span class="dict-code">{{ dict.dictCode }}</span>
                </div>
                <el-icon class="expand-icon" :class="{ expanded: expandedDicts.includes(dict.dictCode) }">
                  <ArrowRight />
                </el-icon>
              </div>

              <div v-show="expandedDicts.includes(dict.dictCode)" class="dict-items">
                <div v-for="item in dict.items" :key="item.itemCode" class="dict-item-row">
                  <span class="item-name">{{ item.itemName }}</span>
                  <span class="item-value">{{ item.itemValue }}</span>
                  <el-tag size="small" type="success">{{ item.itemCode }}</el-tag>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Setting, Collection, List, Monitor, Check, Refresh, Plus, ArrowRight } from '@element-plus/icons-vue'
import request from '@/api/request'

// 响应式数据
const loading = ref(false)
const saving = ref(false)
const activeConfigTab = ref('SYSTEM')
const expandedDicts = ref<string[]>(['ORDER_STATUS', 'VEHICLE_TYPE'])

// 统计数据
const statistics = reactive({
  totalConfigs: 0,
  systemConfigs: 0,
  userConfigs: 0,
  totalDictTypes: 0,
  systemDictTypes: 0,
  userDictTypes: 0,
  totalDictItems: 0,
  configGroupStats: {}
})

// 配置数据
const configs = reactive<any>({
  SYSTEM: {},
  BUSINESS: {},
  SECURITY: {},
  NOTIFICATION: {}
})

// 字典数据
const dicts = ref<any[]>([])

// 加载配置数据
const loadConfigs = async () => {
  loading.value = true
  try {
    const response = await request.get('/test/system/configs')
    if (response.code === 0) {
      Object.assign(configs, response.data)
    } else {
      ElMessage.error(response.message || '加载配置失败')
    }
  } catch (error) {
    console.error('加载系统配置失败:', error)
    ElMessage.error('加载配置失败')
  } finally {
    loading.value = false
  }
}

// 保存配置
const saveConfigs = async () => {
  saving.value = true
  try {
    // 收集所有配置项
    const configMap: Record<string, string> = {}

    Object.values(configs).forEach((group: any) => {
      Object.values(group).forEach((config: any) => {
        configMap[config.configKey] = String(config.configValue)
      })
    })

    const response = await request.post('/test/system/configs', configMap)
    if (response.code === 0) {
      ElMessage.success('配置保存成功')
    } else {
      ElMessage.error(response.message || '保存配置失败')
    }
  } catch (error) {
    console.error('保存系统配置失败:', error)
    ElMessage.error('保存配置失败')
  } finally {
    saving.value = false
  }
}

// 加载字典数据
const loadDicts = async () => {
  try {
    const response = await request.get('/test/system/dicts')
    if (response.code === 0) {
      dicts.value = response.data
    } else {
      ElMessage.error(response.message || '加载字典失败')
    }
  } catch (error) {
    console.error('加载数据字典失败:', error)
    ElMessage.error('加载字典失败')
  }
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    const response = await request.get('/test/system/statistics')
    if (response.code === 0) {
      Object.assign(statistics, response.data)
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 切换字典展开状态
const toggleDict = (dictCode: string) => {
  const index = expandedDicts.value.indexOf(dictCode)
  if (index > -1) {
    expandedDicts.value.splice(index, 1)
  } else {
    expandedDicts.value.push(dictCode)
  }
}

// 页面加载时获取数据
onMounted(() => {
  loadConfigs()
  loadDicts()
  loadStatistics()
})
</script>

<style lang="scss" scoped>
.system-page {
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

      &.configs {
        border-left: 4px solid #409eff;
      }

      &.dicts {
        border-left: 4px solid #67c23a;
      }

      &.items {
        border-left: 4px solid #e6a23c;
      }

      &.system {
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

  .config-card, .dict-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .header-actions {
        display: flex;
        gap: 8px;
      }
    }

    .config-group {
      .config-item {
        margin-bottom: 20px;

        .el-form-item {
          margin-bottom: 8px;
        }

        .config-desc {
          font-size: 12px;
          color: #999;
          display: block;
          margin-top: 4px;
        }
      }
    }
  }

  .dict-card {
    height: calc(100vh - 300px);

    .dict-list {
      max-height: calc(100vh - 400px);
      overflow-y: auto;

      .dict-item {
        margin-bottom: 16px;
        border: 1px solid #ebeef5;
        border-radius: 4px;

        .dict-header {
          padding: 12px 16px;
          background: #f5f7fa;
          cursor: pointer;
          display: flex;
          justify-content: space-between;
          align-items: center;

          &:hover {
            background: #ecf5ff;
          }

          .dict-info {
            .dict-name {
              font-weight: 500;
              color: #333;
              margin-right: 8px;
            }

            .dict-code {
              font-size: 12px;
              color: #999;
              background: #f0f0f0;
              padding: 2px 6px;
              border-radius: 2px;
            }
          }

          .expand-icon {
            transition: transform 0.3s;

            &.expanded {
              transform: rotate(90deg);
            }
          }
        }

        .dict-items {
          padding: 8px 0;

          .dict-item-row {
            display: flex;
            align-items: center;
            padding: 8px 16px;

            &:hover {
              background: #f9f9f9;
            }

            .item-name {
              flex: 1;
              color: #333;
            }

            .item-value {
              margin-right: 8px;
              color: #666;
              font-size: 12px;
            }
          }
        }
      }
    }
  }
}

:deep(.el-tabs__content) {
  padding: 20px 0;
}

:deep(.el-form-item__label) {
  font-weight: 500;
}
</style>
