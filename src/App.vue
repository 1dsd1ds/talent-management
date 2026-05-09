<template>
  <div class="app-container">
    <!-- 认证状态检查 -->
    <div v-if="checkingAuth" class="auth-loading">
      <el-result icon="info" title="检查登录状态">
        <template #extra>
          <el-icon class="is-loading"><Loading /></el-icon>
        </template>
      </el-result>
    </div>

    <!-- 主布局 -->
    <template v-else>
      <!-- 登录页面不需要布局 -->
      <template v-if="isLoginPage">
        <router-view />
      </template>

      <!-- 其他页面使用完整布局 -->
      <template v-else-if="isAuthenticated">
        <Header />
        <div class="main-content">
          <Sidebar />
          <div class="content-wrapper">
            <router-view v-slot="{ Component }">
              <transition name="fade" mode="out-in">
                <component :is="Component" />
              </transition>
            </router-view>
          </div>
        </div>
        <Footer />
      </template>

      <!-- 未登录且不是登录页 -->
      <template v-else>
        <div class="auth-required">
          <el-result
              icon="warning"
              title="需要登录"
              sub-title="请先登录以访问此页面"
          >
            <template #extra>
              <el-button type="primary" @click="goToLogin">
                前往登录
              </el-button>
            </template>
          </el-result>
        </div>
      </template>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, onErrorCaptured } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import Header from '@/components/layout/Header.vue'
import Sidebar from '@/components/layout/Sidebar.vue'
import Footer from '@/components/layout/Footer.vue'
import { Loading } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const checkingAuth = ref(true)
const authError = ref(null)

// 错误捕获
onErrorCaptured((error) => {
  console.error('应用程序错误:', error)
  authError.value = error

  // 如果是认证相关错误，清除认证信息
  if (error.message?.includes('token') || error.message?.includes('auth')) {
    authStore.clearAuth()
  }

  return false // 阻止错误继续向上传播
})

// 检查是否是登录页面
const isLoginPage = computed(() => {
  return route.path === '/login' || route.path === '/register'
})

const isAuthenticated = computed(() => {
  return authStore.isAuthenticated
})

// 验证认证状态
const validateAuth = async () => {
  if (isLoginPage.value) {
    checkingAuth.value = false
    return
  }

  checkingAuth.value = true

  try {
    // 先检查是否有有效的token
    if (!authStore.token || authStore.token === 'undefined') {
      authStore.clearAuth()
      checkingAuth.value = false
      return
    }

    // 验证token
    const isValid = await authStore.validateToken()

    if (!isValid) {
      // Token无效，清除认证信息
      authStore.clearAuth()

      // 如果不是登录页面，跳转到登录页
      if (!isLoginPage.value) {
        router.push('/login')
      }
    }
  } catch (error) {
    console.error('认证验证失败:', error)

    // 出错时清除认证信息
    authStore.clearAuth()

    if (!isLoginPage.value) {
      router.push('/login')
    }
  } finally {
    checkingAuth.value = false
  }
}

// 前往登录页
const goToLogin = () => {
  router.push('/login')
}

// 监听路由变化
const stopWatch = watch(
    () => route.path,
    (newPath) => {
      // 如果是登录或注册页，直接显示
      if (newPath === '/login' || newPath === '/register') {
        checkingAuth.value = false
        return
      }

      // 其他页面需要验证认证
      validateAuth()
    },
    { immediate: true }
)

// 清理
onMounted(() => {
  // 初始验证
  validateAuth()
})

// 组件卸载时停止监听
onUnmounted(() => {
  stopWatch()
})
</script>

<style scoped>
.app-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.auth-loading {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
}

.auth-required {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.main-content {
  display: flex;
  min-height: calc(100vh - 100px); /* 减去header和footer的高度 */
}

.content-wrapper {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}

/* 页面切换动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 768px) {
  .content-wrapper {
    padding: 10px;
  }
}
</style>