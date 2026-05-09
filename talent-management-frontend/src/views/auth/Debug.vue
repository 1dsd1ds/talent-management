<template>
  <div class="debug-container">
    <el-card>
      <template #header>
        <h2>API调试工具</h2>
      </template>

      <div class="debug-content">
        <!-- API状态 -->
        <div class="api-status">
          <h3>API状态</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="API基础URL">
              {{ apiBaseUrl }}
            </el-descriptions-item>
            <el-descriptions-item label="环境">
              {{ envMode }}
            </el-descriptions-item>
            <el-descriptions-item label="当前Token">
              {{ token ? `${token.substring(0, 20)}...` : '未登录' }}
            </el-descriptions-item>
            <el-descriptions-item label="用户">
              {{ user ? user.username : '未登录' }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 测试接口 -->
        <div class="test-section">
          <h3>接口测试</h3>
          <div class="test-buttons">
            <el-button @click="testApiConnection" :loading="testing.test">
              <el-icon><Connection /></el-icon>
              测试API连接
            </el-button>
            <el-button @click="testLogin" :loading="testing.login">
              <el-icon><User /></el-icon>
              测试登录
            </el-button>
            <el-button @click="testUserInfo" :loading="testing.userInfo">
              <el-icon><InfoFilled /></el-icon>
              测试用户信息
            </el-button>
          </div>
        </div>

        <!-- 测试结果 -->
        <div class="test-results">
          <h3>测试结果</h3>
          <div class="result-display">
            <el-input
                type="textarea"
                :rows="10"
                v-model="testResult"
                readonly
                placeholder="测试结果将显示在这里..."
            />
          </div>
        </div>

        <!-- 调试工具 -->
        <div class="debug-tools">
          <h3>调试工具</h3>
          <div class="tool-buttons">
            <el-button type="primary" @click="clearLocalStorage">
              <el-icon><Delete /></el-icon>
              清除本地存储
            </el-button>
            <el-button type="warning" @click="simulateLoginSuccess">
              <el-icon><Check /></el-icon>
              模拟登录成功
            </el-button>
            <el-button type="danger" @click="simulateLoginError">
              <el-icon><Close /></el-icon>
              模拟登录失败
            </el-button>
            <el-button @click="viewNetworkLogs">
              <el-icon><Monitor /></el-icon>
              查看网络日志
            </el-button>
          </div>
        </div>

        <!-- 日志输出 -->
        <div class="log-output">
          <h3>控制台日志</h3>
          <div class="log-controls">
            <el-button size="small" @click="clearConsole">清空控制台</el-button>
            <el-checkbox v-model="autoScroll">自动滚动</el-checkbox>
          </div>
          <div class="log-content" ref="logContainer">
            <div v-for="(log, index) in consoleLogs" :key="index" :class="['log-item', log.type]">
              <span class="log-time">{{ log.time }}</span>
              <span class="log-message">{{ log.message }}</span>
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { test, login } from '@/api/auth'
import { getUserInfo } from '@/api/user'
import {
  Connection,
  User,
  InfoFilled,
  Delete,
  Check,
  Close,
  Monitor
} from '@element-plus/icons-vue'

const authStore = useAuthStore()
const logContainer = ref(null)

const token = computed(() => authStore.token)
const user = computed(() => authStore.user)

// 使用计算属性访问环境变量
const apiBaseUrl = computed(() => {
  return import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'
})

const envMode = computed(() => {
  return import.meta.env.MODE || 'development'
})

const testing = reactive({
  test: false,
  login: false,
  userInfo: false
})

const testResult = ref('')
const consoleLogs = ref([])
const autoScroll = ref(true)

// 添加日志
const addLog = (message, type = 'info') => {
  const time = new Date().toLocaleTimeString()
  consoleLogs.value.push({ time, message, type })

  if (autoScroll.value) {
    nextTick(() => {
      if (logContainer.value) {
        logContainer.value.scrollTop = logContainer.value.scrollHeight
      }
    })
  }
}

// 测试API连接
const testApiConnection = async () => {
  testing.test = true
  addLog('开始测试API连接...')

  try {
    const response = await test()
    testResult.value = JSON.stringify(response, null, 2)

    if (response.success) {
      addLog(`API连接成功: ${response.data}`, 'success')
    } else {
      addLog(`API连接测试失败: ${response.message}`, 'error')
    }
  } catch (error) {
    testResult.value = error.toString()
    addLog(`API连接测试异常: ${error.message}`, 'error')
  } finally {
    testing.test = false
  }
}

// 测试登录
const testLogin = async () => {
  testing.login = true
  addLog('开始测试登录...')

  try {
    // 使用测试账号
    const credentials = {
      username: 'admin',
      password: 'admin123'
    }

    const response = await login(credentials)
    testResult.value = JSON.stringify(response, null, 2)

    if (response.success) {
      addLog('登录测试成功', 'success')
    } else {
      addLog(`登录测试失败: ${response.message}`, 'error')
    }
  } catch (error) {
    testResult.value = error.toString()
    addLog(`登录测试异常: ${error.message}`, 'error')
  } finally {
    testing.login = false
  }
}

// 测试用户信息
const testUserInfo = async () => {
  testing.userInfo = true
  addLog('开始测试用户信息接口...')

  try {
    const response = await getUserInfo()
    testResult.value = JSON.stringify(response, null, 2)

    if (response.success) {
      addLog('用户信息接口测试成功', 'success')
    } else {
      addLog(`用户信息接口测试失败: ${response.message}`, 'error')
    }
  } catch (error) {
    testResult.value = error.toString()
    addLog(`用户信息接口测试异常: ${error.message}`, 'error')
  } finally {
    testing.userInfo = false
  }
}

// 清除本地存储
const clearLocalStorage = () => {
  localStorage.clear()
  authStore.clearAuth()
  addLog('已清除本地存储', 'warning')
}

// 模拟登录成功
const simulateLoginSuccess = () => {
  const mockData = {
    token: 'mock-jwt-token-' + Date.now(),
    user: {
      id: 1,
      username: 'admin',
      realName: '管理员',
      email: 'admin@example.com',
      role: 'admin',
      companyName: '测试公司',
      department: '管理部',
      position: '管理员',
      status: 'active'
    }
  }

  authStore.token = mockData.token
  authStore.user = mockData.user
  localStorage.setItem('token', mockData.token)
  localStorage.setItem('user', JSON.stringify(mockData.user))

  addLog('模拟登录成功', 'success')
  testResult.value = JSON.stringify(mockData, null, 2)
}

// 模拟登录失败
const simulateLoginError = () => {
  addLog('模拟登录失败', 'error')
  testResult.value = JSON.stringify({
    success: false,
    message: '用户名或密码错误',
    data: null
  }, null, 2)
}

// 查看网络日志
const viewNetworkLogs = () => {
  addLog('查看网络日志 - 请检查浏览器控制台的Network标签页', 'info')
}

// 清空控制台
const clearConsole = () => {
  consoleLogs.value = []
  addLog('已清空日志', 'info')
}

onMounted(() => {
  // 添加初始日志
  addLog('调试页面已加载', 'info')
  addLog(`API基础URL: ${apiBaseUrl.value}`, 'info')
  addLog(`环境模式: ${envMode.value}`, 'info')
})
</script>

<style scoped>
.debug-container {
  padding: 20px;
}

.debug-content {
  max-width: 1200px;
  margin: 0 auto;
}

.api-status,
.test-section,
.test-results,
.debug-tools,
.log-output {
  margin-bottom: 30px;
}

h3 {
  margin-bottom: 15px;
  color: #333;
  border-left: 4px solid #409EFF;
  padding-left: 10px;
}

.test-buttons,
.tool-buttons {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 15px;
}

.result-display {
  background: #f5f5f5;
  border-radius: 4px;
  padding: 10px;
}

.log-output {
  border: 1px solid #e6e6e6;
  border-radius: 4px;
  padding: 15px;
}

.log-controls {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.log-content {
  height: 300px;
  overflow-y: auto;
  background: #1e1e1e;
  color: #d4d4d4;
  padding: 10px;
  border-radius: 4px;
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 12px;
}

.log-item {
  padding: 2px 0;
  border-bottom: 1px solid #333;
}

.log-item.error {
  color: #f56c6c;
}

.log-item.warning {
  color: #e6a23c;
}

.log-item.success {
  color: #67c23a;
}

.log-time {
  color: #888;
  margin-right: 10px;
}

.log-message {
  word-break: break-all;
}
</style>