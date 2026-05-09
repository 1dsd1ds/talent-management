<template>
  <div class="recent-activities-container">
    <el-card>
      <!-- 头部 -->
      <template #header>
        <div class="page-header">
          <h2>最近活动</h2>
          <div class="header-actions">
            <el-button type="primary" @click="refreshActivities" :loading="loading">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>
      <!-- 筛选条件 -->
      <div class="filter-section">
        <el-form :model="filterForm" :inline="true">
          <el-form-item label="时间范围">
            <el-date-picker
                v-model="filterForm.dateRange"
                type="datetimerange"
                range-separator="至"
                start-placeholder="开始时间"
                end-placeholder="结束时间"
                format="YYYY-MM-DD HH:mm:ss"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 300px;"
            />
          </el-form-item>
          <el-form-item label="操作类型">
            <el-select v-model="filterForm.operationType" placeholder="全部类型" clearable style="width: 150px;">
              <el-option label="创建员工档案" value="CREATE_EMPLOYEE_PROFILE" />
              <el-option label="更新员工档案" value="UPDATE_EMPLOYEE_PROFILE" />
              <el-option label="创建工作评价" value="CREATE_WORK_EVALUATION" />
              <el-option label="更新工作评价" value="UPDATE_WORK_EVALUATION" />
              <el-option label="删除工作评价" value="DELETE_WORK_EVALUATION" />
              <el-option label="提交申诉" value="CREATE_APPEAL" />
              <el-option label="处理申诉" value="PROCESS_APPEAL" />
              <el-option label="申请跨组织访问" value="REQUEST_CROSS_ORGANIZATION_ACCESS" />
              <el-option label="审批跨组织访问" value="APPROVE_CROSS_ORGANIZATION_ACCESS" />
              <el-option label="用户登录" value="USER_LOGIN" />
              <el-option label="用户登出" value="USER_LOGOUT" />
            </el-select>
          </el-form-item>
          <el-form-item label="操作用户">
            <el-input v-model="filterForm.userName" placeholder="输入用户名" clearable style="width: 150px;" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleFilter" :loading="loading">
              <el-icon><Search /></el-icon>
              筛选
            </el-button>
            <el-button @click="resetFilter">
              <el-icon><Refresh /></el-icon>
              重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 活动时间线 -->
      <div class="timeline-section" v-loading="loading">
        <el-timeline>
          <el-timeline-item
              v-for="activity in activities"
              :key="activity.id"
              :timestamp="formatDateTime(activity.time)"
              :color="getActivityColor(activity.type)"
              placement="top"
          >
            <el-card>
              <div class="activity-content">
                <div class="activity-title">
                  <el-icon :size="16" style="margin-right: 8px;">
                    <component :is="getActivityIcon(activity.type)" />
                  </el-icon>
                  {{ activity.action }}
                </div>
                <div class="activity-description">
                  {{ activity.description || '暂无详细描述' }}
                </div>
                <div class="activity-meta">
                  <span><el-icon><User /></el-icon> 用户: {{ activity.userName || '系统' }}</span>
                  <span><el-icon><Position /></el-icon> IP: {{ activity.ipAddress || '-' }}</span>
                  <span><el-icon><Document /></el-icon> ID: {{ activity.id }}</span>
                  <span v-if="activity.targetTable"><el-icon><Link /></el-icon>
                    目标: {{ getTargetTableText(activity.targetTable) }}{{ activity.targetId ? ' #' + activity.targetId : '' }}
                  </span>
                </div>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>

        <!-- 空状态 -->
        <el-empty v-if="activities.length === 0 && !loading" description="暂无活动数据" />
      </div>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[3,5]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import {
  Refresh,
  Search,
  TrendCharts,
  User,
  Grid,
  List,
  Position,
  Document,
  Link,
  InfoFilled
} from '@element-plus/icons-vue'

const authStore = useAuthStore()

// 状态
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(3)
const total = ref(0)

// 统计数据
const stats = reactive({
  todayCount: 0,
  activeUsers: 0,
  operationTypes: 0,
  totalActivities: 0
})

// 筛选表单
const filterForm = reactive({
  dateRange: [],
  operationType: '',
  userName: ''
})

// 活动列表
const activities = ref([])

// 时间格式化
const formatDateTime = (dateString) => {
  if (!dateString) return '-'
  return new Date(dateString).toLocaleString('zh-CN')
}

// 获取活动颜色
const getActivityColor = (type) => {
  const colorMap = {
    'CREATE_EMPLOYEE_PROFILE': '#67C23A',
    'CREATE_WORK_EVALUATION': '#409EFF',
    'CREATE_APPEAL': '#E6A23C',
    'PROCESS_APPEAL': '#F56C6C',
    'USER_LOGIN': '#909399'
  }
  return colorMap[type] || '#409EFF'
}

// 获取活动图标
const getActivityIcon = (type) => {
  const iconMap = {
    'CREATE_EMPLOYEE_PROFILE': 'User',
    'CREATE_WORK_EVALUATION': 'Document',
    'CREATE_APPEAL': 'MessageBox',
    'PROCESS_APPEAL': 'Warning',
    'USER_LOGIN': 'Key'
  }
  return iconMap[type] || 'InfoFilled'
}

// 获取目标表中文名
const getTargetTableText = (table) => {
  const tableMap = {
    'employee_profiles': '员工档案',
    'work_evaluations': '工作评价',
    'appeals': '申诉',
    'cross_organization_access': '跨组织访问'
  }
  return tableMap[table] || table
}

// 加载活动数据
const loadActivities = async () => {
  loading.value = true
  let result = null

  try {
    const params = new URLSearchParams({
      page: currentPage.value - 1,
      size: pageSize.value
    })

    if (filterForm.operationType) params.append('operationType', filterForm.operationType)
    if (filterForm.userName) params.append('userName', filterForm.userName)
    if (filterForm.dateRange?.length === 2) {
      params.append('startTime', filterForm.dateRange[0])
      params.append('endTime', filterForm.dateRange[1])
    }

    const response = await fetch(
        `${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/dashboard/activities?${params}`,
        {
          method: 'GET',
          headers: {
            'Authorization': `Bearer ${authStore.token}`,
            'Content-Type': 'application/json'
          }
        }
    )

    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }

    result = await response.json()

    if (result.success && result.data?.activities) {
      activities.value = result.data.activities
      total.value = result.data.total

      calculateStats()
    } else {
      ElMessage.error(result.message || '加载活动失败')
      activities.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('❌ 加载活动失败:', error)
    ElMessage.error('加载活动失败')
    activities.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

// 计算统计数据
const calculateStats = () => {
  const types = new Set(activities.value.map(a => a.type))
  stats.operationTypes = types.size

  const today = new Date().toDateString()
  stats.todayCount = activities.value.filter(a =>
      new Date(a.time).toDateString() === today
  ).length

  const users = new Set(activities.value.map(a => a.userId))
  stats.activeUsers = users.size

  stats.totalActivities = total.value
}

// 刷新活动
const refreshActivities = () => {
  currentPage.value = 1
  loadActivities()
}

// 筛选处理
const handleFilter = () => {
  currentPage.value = 1
  loadActivities()
}

// 重置筛选
const resetFilter = () => {
  filterForm.dateRange = []
  filterForm.operationType = ''
  filterForm.userName = ''
  handleFilter()
}

// 分页大小改变
const handleSizeChange = (size) => {
  pageSize.value = size
  loadActivities()
}
const handleCurrentChange = (page) => {
  console.log('📄 页码改变:', page)
  currentPage.value = page
  loadActivities()
}
// 初始化加载
onMounted(() => {
  loadActivities()
})
</script>
<style scoped>
.recent-activities-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.stats-section {
  margin-bottom: 30px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 4px;
}

.filter-section {
  margin-bottom: 20px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 4px;
}

.timeline-section {
  min-height: 400px;
}

.activity-content {
  padding: 10px 0;
}

.activity-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
}

.activity-description {
  color: #666;
  margin-bottom: 8px;
}

.activity-meta {
  display: flex;
  gap: 20px;
  font-size: 12px;
  color: #999;
}

.activity-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #e6e6e6;
}

@media (max-width: 768px) {
  .filter-section .el-form-item {
    margin-bottom: 10px;
  }

  .stats-section .el-statistic {
    margin-bottom: 20px;
  }

  .activity-meta {
    flex-direction: column;
    gap: 8px;
  }
}
</style>