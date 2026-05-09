<template>
  <el-aside class="sidebar" :width="isCollapsed ? '64px' : '200px'">
    <div class="sidebar-header">
      <el-icon v-if="isCollapsed" @click="toggleCollapse">
        <Expand />
      </el-icon>
      <span v-else @click="toggleCollapse" class="collapse-btn">
        <el-icon><Fold /></el-icon>
        收起
      </span>
    </div>

    <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        :collapse="isCollapsed"
        :collapse-transition="false"
        router
    >
      <!-- 首页 -->
      <el-menu-item index="/dashboard">
        <el-icon><DataBoard /></el-icon>
        <template #title>首页</template>
      </el-menu-item>

      <!-- 员工管理 -->
      <el-sub-menu v-if="showEmployeeMenu && !isAdmin" index="/employees">
        <template #title>
          <el-icon><User /></el-icon>
          <span>员工管理</span>
        </template>
        <el-menu-item index="/employees">员工列表</el-menu-item>
        <el-menu-item index="/employees/create" v-if="canCreateEmployee">创建档案</el-menu-item>
      </el-sub-menu>

      <!-- 评价管理 -->
      <el-sub-menu v-if="showEvaluationMenu && !isAdmin" index="/evaluations">
        <template #title>
          <el-icon><Document /></el-icon>
          <span>评价管理</span>
        </template>
        <el-menu-item index="/evaluations">评价记录</el-menu-item>
        <el-menu-item index="/evaluations/create" v-if="canCreateEvaluation">创建评价</el-menu-item>
      </el-sub-menu>

      <!-- 申诉管理 -->
      <el-sub-menu v-if="!isAdmin" index="/appeals">
        <template #title>
          <el-icon><MessageBox /></el-icon>
          <span>申诉管理</span>
        </template>
        <el-menu-item index="/appeals" >申诉列表</el-menu-item>
        <el-menu-item index="/appeals/create" v-if="isEmployee">创建申诉</el-menu-item>
      </el-sub-menu>

      <!-- 跨组织访问 -->
      <el-sub-menu v-if="!isAdmin" index="/access">
        <template #title>
          <el-icon><Connection /></el-icon>
          <span>跨组织访问</span>
        </template>
        <el-menu-item index="/access" v-if="isHRorAdmin">档案访问</el-menu-item>
        <el-menu-item index="/access/request" v-if="isHR">申请访问</el-menu-item>
        <el-menu-item index="/access-approval" v-if="isHR">访问审批</el-menu-item>
      </el-sub-menu>

      <!-- 系统管理 -->
      <el-sub-menu v-if="isAdmin" index="/system">
        <template #title>
          <el-icon><Setting /></el-icon>
          <span>系统管理</span>
        </template>
        <el-menu-item index="/system/users">用户管理</el-menu-item>
        <el-menu-item index="/system/logs">操作日志</el-menu-item>
      </el-sub-menu>

      <!-- 个人中心 -->
      <el-sub-menu index="/profile">
        <template #title>
          <el-icon><UserFilled /></el-icon>
          <span>个人中心</span>
        </template>
        <el-menu-item index="/profile">个人资料</el-menu-item>
        <el-menu-item index="/settings">系统设置</el-menu-item>
      </el-sub-menu>
    </el-menu>

    <div class="sidebar-footer" v-if="!isCollapsed">
      <div class="system-info">
        <p>© 2024 跨组织人才系统</p>
        <p>版本 v1.0.0</p>
      </div>
    </div>
  </el-aside>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import {
  DataBoard,
  User,
  Document,
  MessageBox,
  Connection,
  Setting,
  UserFilled,
  Expand,
  Fold,
  EditPen  // ✅ 添加申诉图标
} from '@element-plus/icons-vue'

const route = useRoute()
const authStore = useAuthStore()

const isCollapsed = ref(false)

// 计算属性
const activeMenu = computed(() => route.path)
const isEmployee = computed(() => authStore.hasRole('employee'))
const isHR = computed(() => authStore.hasRole('hr'))
const isHRorAdmin = computed(() => authStore.hasRole('hr') || authStore.hasRole('admin'))
const isAdmin = computed(() => authStore.hasRole('admin'))

const showEmployeeMenu = computed(() => {
  return authStore.hasRole('hr') || authStore.hasRole('admin') || authStore.hasRole('department_manager')
})

const showEvaluationMenu = computed(() => {
  return authStore.hasRole('hr') || authStore.hasRole('department_manager')
})

const canCreateEmployee = computed(() => {
  return authStore.hasRole('hr') || authStore.hasRole('admin')
})

const canCreateEvaluation = computed(() => {
  return authStore.hasRole('hr') || authStore.hasRole('department_manager')
})

// 切换折叠状态
const toggleCollapse = () => {
  isCollapsed.value = !isCollapsed.value
}
</script>

<style scoped>
.sidebar {
  background: white;
  border-right: 1px solid #e6e6e6;
  height: calc(100vh - 60px);
  transition: width 0.3s;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 1px solid #e6e6e6;
  cursor: pointer;
  padding: 0 20px;
}

.sidebar-header .el-icon {
  font-size: 20px;
  color: #409EFF;
}

.collapse-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #409EFF;
  font-size: 14px;
}

.sidebar-menu {
  flex: 1;
  border: none;
}

:deep(.el-menu--collapse) {
  width: 64px;
}

:deep(.el-menu-item),
:deep(.el-sub-menu__title) {
  height: 50px;
  line-height: 50px;
}

:deep(.el-menu-item.is-active) {
  background-color: #ecf5ff;
  color: #409EFF;
}

:deep(.el-menu-item.is-active:hover) {
  background-color: #d9ecff;
}

.sidebar-footer {
  padding: 20px;
  border-top: 1px solid #e6e6e6;
}

.system-info {
  text-align: center;
  font-size: 12px;
  color: #999;
}

.system-info p {
  margin: 4px 0;
}

@media (max-width: 768px) {
  .sidebar {
    position: fixed;
    left: 0;
    top: 60px;
    z-index: 1000;
    box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
  }
}
</style>