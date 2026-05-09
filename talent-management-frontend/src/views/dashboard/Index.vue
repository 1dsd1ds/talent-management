<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <!-- 欢迎卡片 -->
      <el-col :span="24">
        <el-card class="welcome-card">
          <template #header>
            <div class="card-header">
              <h2>欢迎回来，{{ userName }}</h2>
              <div class="role-tags">
                <el-tag :type="getRoleTagType(userRole)">
                  {{ userRoleName }}
                </el-tag>
                <el-tag v-if="companyName" type="info">
                  {{ companyName }}
                </el-tag>
              </div>
            </div>
          </template>
          <div class="welcome-content">
            <div class="info-item">
              <span class="label">用户ID:</span>
              <span class="value">{{ userInfo.id || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">用户名:</span>
              <span class="value">{{ userInfo.username || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">邮箱:</span>
              <span class="value">{{ userInfo.email || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">部门:</span>
              <span class="value">{{ userInfo.department || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">职位:</span>
              <span class="value">{{ userInfo.position || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">手机号:</span>
              <span class="value">{{ userInfo.phone || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">上次登录:</span>
              <span class="value">{{ formatDate(userInfo.lastLoginAt) }}</span>
            </div>
            <div class="info-item">
              <span class="label">注册时间:</span>
              <span class="value">{{ formatDate(userInfo.createdAt) }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 统计卡片 - 管理员隐藏 -->
    <el-row
        :gutter="20"
        class="statistics-section"
        v-if="!isAdmin"
    >
      <!-- 管理员/HR统计卡片 -->
      <template v-if="isAdminOrHR && !isAdmin">
        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stat-card" shadow="hover" @click="handleStatClick('employees')">
            <div class="stat-content">
              <div class="stat-icon" style="background-color: #409EFF;">
                <el-icon :size="24"><UserFilled /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.employeeCount || '0' }}</div>
                <div class="stat-title">员工总数</div>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stat-card" shadow="hover" @click="handleStatClick('evaluations')">
            <div class="stat-content">
              <div class="stat-icon" style="background-color: #67C23A;">
                <el-icon :size="24"><Document /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.evaluationCount || '0' }}</div>
                <div class="stat-title">评价总数</div>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stat-card" shadow="hover" @click="handleStatClick('appeals')">
            <div class="stat-content">
              <div class="stat-icon" style="background-color: #E6A23C;">
                <el-icon :size="24"><Collection /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.pendingAppeals || '0' }}</div>
                <div class="stat-title">待处理申诉</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </template>

      <!-- 部门经理统计卡片 -->
      <template v-else-if="authStore.hasRole('department_manager')">
        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stat-card" shadow="hover" @click="handleStatClick('departmentEmployees')">
            <div class="stat-content">
              <div class="stat-icon" style="background-color: #409EFF;">
                <el-icon :size="24"><UserFilled /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.departmentEmployeeCount || '0' }}</div>
                <div class="stat-title">部门员工</div>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stat-card" shadow="hover" @click="handleStatClick('departmentEvaluations')">
            <div class="stat-content">
              <div class="stat-icon" style="background-color: #67C23A;">
                <el-icon :size="24"><Document /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.departmentEvaluationCount || '0' }}</div>
                <div class="stat-title">部门评价</div>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stat-card" shadow="hover" @click="handleStatClick('departmentAppeals')">
            <div class="stat-content">
              <div class="stat-icon" style="background-color: #E6A23C;">
                <el-icon :size="24"><Collection /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.departmentPendingAppeals || '0' }}</div>
                <div class="stat-title">部门申诉</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </template>

      <!-- 员工统计卡片 -->
      <template v-else-if="authStore.hasRole('employee')">
        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stat-card" shadow="hover" @click="handleStatClick('myEvaluations')">
            <div class="stat-content">
              <div class="stat-icon" style="background-color: #409EFF;">
                <el-icon :size="24"><Document /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.myEvaluationCount || '0' }}</div>
                <div class="stat-title">我的评价</div>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stat-card" shadow="hover" @click="handleStatClick('myAppeals')">
            <div class="stat-content">
              <div class="stat-icon" style="background-color: #E6A23C;">
                <el-icon :size="24"><Collection /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.myAppealCount || '0' }}</div>
                <div class="stat-title">我的申诉</div>
              </div>
            </div>
          </el-card>
        </el-col>
    </template>
    </el-row>
    <!-- 快速操作 -->
    <el-row :gutter="20" class="quick-actions-row">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <h3>快速操作</h3>
            </div>
          </template>
          <div class="quick-actions">
            <!-- 管理员操作 -->
            <template v-if="authStore.hasRole('admin')">
              <el-button
                  type="primary"
                  :icon="User"
                  @click="navigateTo('/system/users')"
                  class="action-button"
              >
                用户管理
              </el-button>

              <el-button
                  type="success"
                  :icon="Document"
                  @click="navigateTo('/system/logs')"
                  class="action-button"
              >
                操作日志
              </el-button>
            </template>
            <!-- HR操作 -->
            <template v-else-if="authStore.hasRole('hr')">
              <el-button
                  v-if="authStore.hasPermission('employee', 'create')"
                  type="primary"
                  :icon="UserFilled"
                  @click="navigateTo('/employees/create')"
                  class="action-button"
              >
                创建员工
              </el-button>

              <el-button
                  v-if="authStore.hasPermission('employee', 'read')"
                  type="success"
                  :icon="User"
                  @click="navigateTo('/employees')"
                  class="action-button"
              >
                查看员工
              </el-button>

              <el-button
                  v-if="authStore.hasPermission('evaluation', 'create')"
                  type="warning"
                  :icon="DocumentAdd"
                  @click="navigateTo('/evaluations/create')"
                  class="action-button"
              >
                创建评价
              </el-button>

              <el-button
                  v-if="authStore.hasPermission('appeal', 'process')"
                  type="danger"
                  :icon="ChatDotRound"
                  @click="navigateTo('/appeals')"
                  class="action-button"
              >
                处理申诉
              </el-button>

              <el-button
                  type="info"
                  :icon="Setting"
                  @click="navigateTo('/settings')"
                  class="action-button"
              >
                个人设置
              </el-button>
            </template>
            <!-- 部门经理操作 -->
            <template v-else-if="authStore.hasRole('department_manager')">
              <el-button
                  v-if="authStore.hasPermission('employee', 'read')"
                  type="primary"
                  :icon="User"
                  @click="navigateTo('/employees')"
                  class="action-button"
              >
                查看员工
              </el-button>

              <el-button
                  v-if="authStore.hasPermission('evaluation', 'create')"
                  type="success"
                  :icon="DocumentAdd"
                  @click="navigateTo('/evaluations/create')"
                  class="action-button"
              >
                创建评价
              </el-button>

              <el-button
                  v-if="authStore.hasPermission('appeal', 'create')"
                  type="warning"
                  :icon="ChatDotRound"
                  @click="navigateTo('/appeals/create')"
                  class="action-button"
              >
                提交申诉
              </el-button>

              <el-button
                  type="info"
                  :icon="Setting"
                  @click="navigateTo('/settings')"
                  class="action-button"
              >
                个人设置
              </el-button>
            </template>
            <!-- 员工操作 -->
            <template v-else-if="authStore.hasRole('employee')">
              <el-button
                  v-if="authStore.hasPermission('employee', 'read_self')"
                  type="primary"
                  :icon="User"
                  @click="navigateTo(`/employees/${authStore.user?.employeeProfileId}`)"
                  class="action-button"
              >
                我的档案
              </el-button>

              <el-button
                  v-if="authStore.hasPermission('evaluation', 'read_self')"
                  type="success"
                  :icon="Document"
                  @click="navigateTo('/evaluations')"
                  class="action-button"
              >
                我的评价
              </el-button>

              <el-button
                  v-if="authStore.hasPermission('appeal', 'create')"
                  type="warning"
                  :icon="ChatDotRound"
                  @click="navigateTo('/appeals/create')"
                  class="action-button"
              >
                提交申诉
              </el-button>

              <el-button
                  type="info"
                  :icon="Setting"
                  @click="navigateTo('/settings')"
                  class="action-button"
              >
                个人设置
              </el-button>
            </template>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 主要内容区域  -->
    <template v-if="isAdmin">
      <el-row :gutter="20" class="content-section">
        <el-col :xs="24" :md="16">
          <el-card class="activities-card">
            <template #header>
              <div class="card-title-with-filter">
                <h3>{{ getActivityTitle() }}</h3>
                <el-button
                    type="primary"
                    link
                    @click="navigateTo('/system/logs')"
                >
                  查看全部
                </el-button>
              </div>
            </template>
            <el-table
                :data="filteredActivities"
                style="width: 100%"
                v-loading="loading"
                @row-click="handleActivityClick"
            >
              <el-table-column prop="time" label="时间" width="180" />
              <el-table-column prop="action" label="操作" />
              <el-table-column prop="target" label="目标" />
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="getStatusType(scope.row.status)" size="small">
                    {{ scope.row.status }}
                  </el-tag>
                </template>
              </el-table-column>

            </el-table>
            <div class="empty-state" v-if="filteredActivities.length === 0 && !loading">
              <el-empty :description="getEmptyDescription()" :image-size="80" />
            </div>
          </el-card>
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'  // ✅ 添加 reactive
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'
import { getDashboardStats, getRecentActivities } from '@/api/dashboard'
import { getUserInfo } from "@/api/user"
import { getWorkEvaluations } from '@/api/evaluation'
import { getEmployeeProfiles } from '@/api/employee'  // ✅ 添加
import {
  User, Document, Setting, Bell, UserFilled, DocumentAdd,
  Collection, ChatDotRound, Histogram, Clock
} from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()
const statistics = reactive({
  myEvaluationCount: 0,
  myAppealCount: 0,
  pendingEvaluationCount: 0,
  performanceScore: 0,
  employeeCount: 0,
  evaluationCount: 0,
  pendingAppeals: 0,
  accessRequests: 0,
  departmentEmployeeCount: 0,
  departmentEvaluationCount: 0,
  departmentPendingAppeals: 0,
  unreadNotifications: 0
})

const recentActivities = ref([])
const loading = ref(false)
const userInfo = ref({})

// ✅ 定义缺失的函数
const getRoleTagType = (role) => {
  const typeMap = {
    'admin': 'danger',
    'hr': 'warning',
    'department_manager': 'success',
    'employee': 'info'
  }
  return typeMap[role] || 'info'
}

const userName = computed(() => userInfo.value?.realName || userInfo.value?.username || '用户')
const userRole = computed(() => userInfo.value?.role || '')
const userRoleName = computed(() => {
  const roleMap = { admin: '管理员', hr: '人力资源', department_manager: '部门经理', employee: '员工' }
  return roleMap[userInfo.value?.role] || userInfo.value?.role || '未知角色'
})
const companyName = computed(() => userInfo.value?.companyName || '')
const isAdmin = computed(() => authStore.hasRole('admin'))
const isAdminOrHR = computed(() => ['admin', 'hr'].includes(userRole.value))
const isAuthenticated = computed(() => authStore.isAuthenticated)

const filteredActivities = computed(() => {
  const role = authStore.userRole
  if (role === 'employee') return recentActivities.value.filter(a => a.userId === authStore.user?.id)
  if (role === 'department_manager') return recentActivities.value.filter(a => a.department === authStore.user?.department)
  return recentActivities.value
})

const formatDate = d => d ? new Date(d).toLocaleString('zh-CN') : '-'
const getStatusType = s => ({'成功':'success','完成':'success','失败':'danger','待处理':'info'}[s] || 'info')
const getActivityTitle = () => {
  if (authStore.hasRole('employee')) return '我的最近活动'
  if (authStore.hasRole('department_manager')) return '部门最近活动'
  return '系统最近活动'
}
const getEmptyDescription = () => {
  if (authStore.hasRole('employee')) return '暂无您的活动记录'
  if (authStore.hasRole('department_manager')) return '暂无部门活动记录'
  return '暂无活动记录'
}
const navigateTo = path => router.push(path)
const handleStatClick = t => {
  const map = {
    employees:'/employees',
    evaluations:'/evaluations',
    appeals:'/appeals',
    departmentEmployees:'/employees?department=true',
    departmentEvaluations:'/evaluations',
    myEvaluations:'/evaluations',
    myAppeals:'/appeals'
  }
  if (map[t]) router.push(map[t])
}
const handleAppeal = (row) => {
  if (row.id) router.push(`/appeals/process/${row.id}`)
}

onMounted(async () => {
  await loadUserInfo()
  loadDashboardData()
})

async function loadUserInfo() {
  try {
    const response = await getUserInfo()
    if (response.success && response.data) {
      userInfo.value = response.data
      authStore.setUser({
        ...authStore.user,
        ...response.data
      })
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

async function loadDashboardData() {
  loading.value = true
  try {
    await loadUserInfo()
    const dashboardResponse = await getDashboardStats()

    if (dashboardResponse?.success && dashboardResponse.data) {
      Object.keys(statistics).forEach(key => {
        statistics[key] = 0
      })
      Object.assign(statistics, dashboardResponse.data)
    } else {
      console.error('Dashboard接口失败:', dashboardResponse?.message)
    }
    const promises = [
      getDashboardStats()
    ]

    if (isAdmin.value) {
      promises.push(getRecentActivities({ page: 0, size: 10 }))
    }

    const results = await Promise.all(promises)

    if (results[0]?.success) {
      const dashboardData = results[0]?.data || {}
      Object.assign(statistics, dashboardData)
    }
    if (isAdmin.value && results[1]?.success) {
      recentActivities.value = (results[1]?.data?.activities || []).map(activity => ({
        ...activity,
        target: activity.targetTable && activity.targetId
            ? `${activity.targetTable} #${activity.targetId}`
            : '系统操作',
        action: activity.action || activity.type || '未知操作'
      }));
    }
    if (isAdmin.value && results[1]?.success) {
      recentActivities.value = results[1]?.data?.activities || []
    }
  } catch (e) {
    ElMessage.error('加载首页数据失败：' + e.message)
  } finally {
    loading.value = false
  }
}

const loadEvaluationStats = async () => {
  try {
    const params = { page: 0, size: 1 }
    // 根据不同角色设置查询条件
    if (authStore.hasRole('employee')) {
      // 员工：只查询自己的评价
      const profileResponse = await getEmployeeProfiles()
      if (profileResponse.success && profileResponse.data?.length > 0) {
        const myProfile = profileResponse.data.find(emp => {
          const createdById = emp.createdBy?.id || emp.createdBy;
          return createdById === authStore.user?.id || emp.name === authStore.user?.realName;
        });
        if (myProfile) {
          params.employeeProfileId = myProfile.id;
        }
      }
    } else if (authStore.hasRole('department_manager')) {
      // 部门经理：查询本部门评价（需要API支持department参数）
      const userDept = authStore.user?.department;
      if (userDept) {
        params.department = userDept;
      }
    }
    // HR/管理员：不添加筛选条件，查询所有评价

    const response = await getWorkEvaluations(params)

    if (response.success && response.data) {
      const total = response.data.total || 0;

      // 根据角色设置对应的统计字段
      if (authStore.hasRole('employee')) {
        statistics.myEvaluationCount = total;
      } else if (authStore.hasRole('department_manager')) {
        statistics.departmentEvaluationCount = total;
      } else {
        // HR/管理员
        statistics.evaluationCount = total;
      }
    }
  } catch (error) {
    console.error('加载评价统计失败:', error);
  }
}
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
}

.welcome-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.role-tags {
  display: flex;
  gap: 8px;
}

.welcome-content {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-item .label {
  font-size: 12px;
  color: #909399;
}

.info-item .value {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.statistics-section {
  margin-bottom: 20px;
}

.stat-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15) !important;
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  margin-right: 15px;
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
  min-width: 0;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 4px;
  color: #303133;
}

.stat-title {
  color: #666;
  font-size: 14px;
}

.quick-actions-row {
  margin-bottom: 20px;
}
.quick-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.action-button {
  min-width: 120px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.content-section {
  margin-bottom: 20px;
}

.card-title-with-filter {
  display: flex;
  justify-content: space-between;
  align-items: center;
}


.empty-state {
  padding: 40px 0;
  text-align: center;
  color: #909399;
}

.activities-card{
  height: 100%;
  display: flex;
  flex-direction: column;
}


@media (max-width: 768px) {
  .dashboard-container {
    padding: 10px;
  }

  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .role-tags {
    align-self: flex-start;
  }

  .welcome-content {
    grid-template-columns: 1fr;
  }

  .quick-actions {
    flex-direction: column;
  }

  .action-button {
    width: 100%;
  }

  .card-title-with-filter {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .content-section {
    margin-bottom: 20px;
  }
}
</style>