<template>
  <div class="login-page">
    <div class="login-container">
      <!-- 品牌信息 -->
      <section class="login-brand">
        <div class="brand-mark">TM</div>
        <h1 class="brand-title">跨组织人才管理系统</h1>
      </section>

      <!-- 登录表单卡片 -->
      <el-card class="login-card" shadow="never">
        <template #header>
          <div class="card-header">
            <div class="card-title">欢迎回来</div>
            <div class="card-desc">请输入账号与密码继续</div>
          </div>
        </template>

        <!-- 错误提示 -->
        <el-alert
            v-if="loginError"
            :title="loginError"
            type="error"
            show-icon
            closable
            class="login-alert"
            @close="loginError = ''"
        />

        <el-form
            ref="loginFormRef"
            :model="loginForm"
            :rules="loginRules"
            label-position="top"
            @submit.prevent="handleLogin"
        >
          <el-form-item label="用户名" prop="username">
            <el-input
                v-model="loginForm.username"
                placeholder="请输入用户名"
                prefix-icon="User"
                clearable
                @input="clearError"
            />
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                prefix-icon="Lock"
                show-password
                @input="clearError"
            />
          </el-form-item>

          <el-form-item class="btn-row">
            <el-button
                type="primary"
                :loading="loading"
                class="login-button"
                @click="handleLogin"
            >
              登录
            </el-button>
          </el-form-item>
        </el-form>

        <div class="login-footer">
          <el-link type="primary" :underline="false" @click="goToRegister">注册新账户</el-link>
          <span class="footer-split">·</span>
          <el-link type="info" :underline="false" @click="goToTest">测试接口</el-link>
          <span class="footer-split">·</span>
          <el-link type="info" :underline="false" @click="showApiInfo">API信息</el-link>
        </div>
      </el-card>
    </div>

    <!-- API信息对话框 -->
    <el-dialog v-model="apiInfoVisible" title="API接口信息" width="600px">
      <div class="api-info">
        <h3>当前API配置</h3>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="API基础URL">
            {{ apiBaseUrl }}
          </el-descriptions-item>
          <el-descriptions-item label="登录接口">
            {{ apiBaseUrl }}/auth/login
          </el-descriptions-item>
          <el-descriptions-item label="环境">
            {{ envMode }}
          </el-descriptions-item>
        </el-descriptions>

        <h3 style="margin-top: 20px;">调试建议</h3>
        <ol>
          <li>确保后端服务在 <code>http://localhost:8080</code> 运行</li>
          <li>检查浏览器控制台的 Network 标签页</li>
          <li>查看请求和响应的详细信息</li>
          <li>检查 CORS 配置是否正确</li>
        </ol>

        <div style="margin-top: 20px;">
          <el-button type="primary" @click="testApiConnection">测试API连接</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const loginFormRef = ref()
const loading = ref(false)
const loginError = ref('')
const apiInfoVisible = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, message: '用户名至少3个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ]
}

// 使用计算属性来访问环境变量
const apiBaseUrl = computed(() => {
  return import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'
})

const envMode = computed(() => {
  return import.meta.env.MODE || 'development'
})

const clearError = () => {
  loginError.value = ''
}

const handleLogin = async () => {
  try {
    await loginFormRef.value.validate()

    loading.value = true
    loginError.value = ''

    const result = await authStore.login(loginForm)

    if (result.success) {
      ElMessage.success('登录成功')
      router.push('/dashboard')
    } else {
      loginError.value = result.message || '登录失败'
      ElMessage.error(loginError.value)
    }
  } catch (error) {
    console.error('登录错误:', error)
    loginError.value = error.message || '登录过程中发生错误'
    ElMessage.error(loginError.value)
  } finally {
    loading.value = false
  }
}

const goToRegister = () => {
  router.push('/register')
}

const goToTest = () => {
  // 如果/test路由存在，跳转到测试页面
  // 否则显示信息
  ElMessage.info('测试接口')
}

const showApiInfo = () => {
  apiInfoVisible.value = true
}

const testApiConnection = async () => {
  try {
    const response = await test()
    if (response.success) {
      ElMessage.success('API连接成功: ' + response.data)
    } else {
      ElMessage.warning('API连接测试失败: ' + response.message)
    }
  } catch (error) {
    ElMessage.error('API连接测试失败: ' + error.message)
  }
}
</script>

<style scoped>
/* 页面整体：明亮、简洁的背景 */
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background-color: #f3f4f6; /* 更换为柔和的浅灰色 */
}

/* 内容容器：垂直居中，有最大宽度限制 */
.login-container {
  width: 100%;
  max-width: 420px;
  display: flex;
  flex-direction: column;
  gap: 28px;
}

/* 品牌区域：居中显示 */
.login-brand {
  text-align: center;
  color: #1f2937;
}

.brand-mark {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: grid;
  place-items: center;
  font-weight: 800;
  letter-spacing: 0.5px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: white;
  box-shadow: 0 10px 20px rgba(99, 102, 241, 0.25);
  margin: 0 auto 14px;
}

.brand-title {
  margin: 0 0 8px;
  font-size: 26px;
  font-weight: 700;
}

.brand-subtitle {
  margin: 0;
  color: #6b7280;
  font-size: 15px;
}

/* 卡片：更柔和的阴影和边框 */
.login-card {
  border-radius: 16px;
  border: 1px solid #e5e7eb;
  background: #ffffff;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05), 0 2px 4px -2px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.card-header {
  padding: 4px 0;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #111827;
}

.card-desc {
  margin-top: 4px;
  font-size: 14px;
  color: #6b7280;
}

.login-alert {
  margin-bottom: 16px;
}

.btn-row :deep(.el-form-item__content) {
  margin-top: 8px;
}

.login-button {
  width: 100%;
  height: 40px;
  border-radius: 10px;
}

.login-footer {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-top: 16px;
  padding-bottom: 4px;
}

.footer-split {
  color: #d1d5db;
  user-select: none;
}

/* 适配 Element Plus 内部样式 */
.login-card :deep(.el-card__header) {
  border-bottom: 1px solid #f3f4f6;
}

.login-card :deep(.el-form-item__label) {
  font-weight: 500;
  color: #374151;
  padding-bottom: 2px !important;
}

.login-card :deep(.el-input__wrapper) {
  border-radius: 10px;
  background-color: #f9fafb;
  box-shadow: none;
}

.login-card :deep(.el-input__wrapper.is-focus) {
  background-color: #fff;
  border-color: #6366f1;
  box-shadow: 0 0 0 1px #6366f1;
}

/* API信息区域保持原有等宽风格 */
.api-info {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono", "Courier New",
  monospace;
}

.api-info code {
  background: #f3f4f6;
  padding: 2px 6px;
  border-radius: 4px;
  color: #4f46e5;
}

.api-info ol {
  margin-left: 20px;
  line-height: 1.6;
}

.api-info li {
  margin-bottom: 8px;
}
</style>
