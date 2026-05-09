<template>
  <el-header class="main-header">
    <div class="header-left">
      <div class="logo" @click="navigateTo('/dashboard')">
        <span class="logo-text">跨组织人才系统</span>
      </div>
      <div class="nav-menu">
        <el-menu
            mode="horizontal"
            :default-active="activeMenu"
            :ellipsis="false"
            router
        >
        <el-menu-item index="/dashboard">
          <el-icon><House /></el-icon>
          首页
        </el-menu-item>
        <el-menu-item index="/employees" v-if="showEmployeeMenu">
          <el-icon><User /></el-icon>
          员工档案
        </el-menu-item>
        <el-menu-item index="/evaluations" v-if="showEvaluationMenu">
          <el-icon><Document /></el-icon>
          工作评价
        </el-menu-item>
        <el-menu-item index="/appeals">
          <el-icon><MessageBox /></el-icon>
          申诉管理
        </el-menu-item>
        <el-menu-item index="/access">
          <el-icon><Connection /></el-icon>
          跨组织访问
        </el-menu-item>
        </el-menu>
      </div>
    </div>

    <div class="header-right">
      <!-- 用户信息 -->
      <el-dropdown @command="handleUserCommand">
        <div class="user-info">
          <el-avatar :size="32" :src="userAvatar" />
          <span class="user-name">{{ userName }}</span>
          <el-icon><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">
              <el-icon><User /></el-icon>
              个人中心
            </el-dropdown-item>
            <el-dropdown-item command="settings">
              <el-icon><Setting /></el-icon>
              系统设置
            </el-dropdown-item>
            <el-dropdown-item divided command="logout">
              <el-icon><SwitchButton /></el-icon>
              退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </el-header>
</template>

<script setup>
import { ref, computed, } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import {
  House,
  User,
  Document,
  MessageBox,
  Connection,
  Setting,
  SwitchButton,
  ArrowDown
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const userAvatar = ref('https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png')
// 计算属性
const userName = computed(() => authStore.userName)
const activeMenu = computed(() => route.path)
const showEmployeeMenu = computed(() => {
  return authStore.hasRole('hr') || authStore.hasRole('admin') || authStore.hasRole('department_manager')
})

const showEvaluationMenu = computed(() => {
  return authStore.hasRole('hr') || authStore.hasRole('department_manager')
})

// 用户命令处理
const handleUserCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'settings':
      router.push('/settings')
      break
    case 'logout':
      handleLogout()
      break
  }
}

// 导航到指定路径
const navigateTo = (path) => {
  router.push(path)
}

// 登出
const handleLogout = async () => {
  try {
    await authStore.logout()
    router.push('/login')
    ElMessage.success('已退出登录')
  } catch (error) {
    console.error('登出失败:', error)
    ElMessage.error('登出失败')
  }
}
</script>

<style scoped>
.main-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  border-bottom: 1px solid #e6e6e6;
  height: 60px;
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
}

.logo {
  margin-right: 30px;
  cursor: pointer;
}

.logo-text {
  font-size: 18px;
  font-weight: bold;
  color: #409EFF;
}

.nav-menu {
  flex: 1;
}

:deep(.el-menu--horizontal) {
  border-bottom: none;
}

:deep(.el-menu--horizontal > .el-menu-item) {
  height: 59px;
  line-height: 59px;
  border-bottom: 2px solid transparent;
}

:deep(.el-menu--horizontal > .el-menu-item.is-active) {
  border-bottom-color: #409EFF;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: #f5f5f5;
}

.user-name {
  margin: 0 8px;
  font-size: 14px;
  color: #333;
}

.notification-item {
  min-width: 200px;
  padding: 5px 0;
}

.notification-title {
  font-size: 14px;
  color: #333;
  margin-bottom: 2px;
}

.notification-time {
  font-size: 12px;
  color: #999;
}

.notification-view-all {
  text-align: center;
}

@media (max-width: 768px) {
  .nav-menu {
    display: none;
  }

  .user-name {
    display: none;
  }
}
</style>