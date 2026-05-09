<template>
  <div class="employee-detail-container">
    <el-card>
      <template #header>
        <div class="detail-header">
          <h2>员工档案详情</h2>
          <div class="header-actions">
            <el-button @click="goBack">
              <el-icon><ArrowLeft /></el-icon>
              返回
            </el-button>
            <el-button v-if="canEdit" type="warning" @click="editEmployee">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button v-if="canDelete" type="danger" @click="confirmDelete">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </div>
        </div>
      </template>

      <div class="employee-detail-content">
        <!-- 基本信息 -->
        <div class="section">
          <h3 class="section-title">
            <el-icon><User /></el-icon>
            基本信息
          </h3>

          <el-row :gutter="20">
            <el-col :xs="24" :md="6">
              <div class="avatar-section">
                <el-avatar :size="120" :src="employeeData.avatarUrl">
                  {{ employeeData.name?.charAt(0) || 'E' }}
                </el-avatar>
              </div>
            </el-col>

            <el-col :xs="24" :md="18">
              <el-descriptions :column="2" border>
                <el-descriptions-item label="员工编号">
                  <span class="info-value">{{ employeeData.employeeId }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="姓名">
                  <span class="info-value">{{ employeeData.name }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="部门">
                  <span class="info-value">{{ employeeData.department }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="职位">
                  <span class="info-value">{{ employeeData.position }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="入职日期">
                  <span class="info-value">{{ formatDate(employeeData.entryDate) }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="离职日期">
                  <span class="info-value">{{ formatDate(employeeData.departureDate) || '-' }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="在职状态">
                  <el-tag :type="getStatusTagType(employeeData.employmentStatus)">
                    {{ employeeData.employmentStatus }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="邮箱">
                  <span class="info-value">{{ employeeData.email || '-' }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="所属公司">
                  <span class="info-value">{{ employeeData.companyName || '-'  }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="创建人">
                  <span class="info-value">{{ employeeData.createdBy || '-'  }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="创建时间">
                  <span class="info-value">{{ formatDate(employeeData.createdAt) }}</span>
                </el-descriptions-item>
              </el-descriptions>
            </el-col>
          </el-row>
        </div>

        <!-- 工作评价 -->
        <div class="section">
          <h3 class="section-title">
            <el-icon><Document /></el-icon>
            工作评价
            <el-tag type="info" size="small">{{ evaluations.length }} 条记录</el-tag>
          </h3>

          <div class="evaluation-stats">
            <el-row :gutter="20">
              <el-col :span="6">
                <div class="stat-card">
                  <div class="stat-value">{{ averageScore }}</div>
                  <div class="stat-label">平均评分</div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="stat-card">
                  <div class="stat-value">{{ evaluations.length }}</div>
                  <div class="stat-label">总评价数</div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="stat-card">
                  <div class="stat-value">{{ majorViolations }}</div>
                  <div class="stat-label">重大违纪</div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="stat-card">
                  <div class="stat-value">{{ recentEvaluationTime }}</div>
                  <div class="stat-label">最近评价</div>
                </div>
              </el-col>
            </el-row>
          </div>

          <el-table
              :data="evaluations"
              style="width: 100%; margin-top: 20px;"
              v-loading="loadingEvaluations"
              stripe
          >
            <el-table-column prop="evaluationPeriod" label="评价周期" width="120">
              <template #default="scope">
                {{ formatDate(scope.row.evaluationPeriod, true) }}
              </template>
            </el-table-column>
            <el-table-column prop="evaluationType" label="评价类型" width="100" />
            <el-table-column prop="score" label="评分" width="100">
              <template #default="scope">
                <el-rate
                    v-model="scope.row.score"
                    :max="10"
                    disabled
                    show-score
                    text-color="#ff9900"
                    score-template="{value}"
                />
              </template>
            </el-table-column>
            <el-table-column prop="content" label="评价内容" />
            <el-table-column prop="hasMajorViolation" label="违纪" width="80">
              <template #default="scope">
                <el-tag v-if="scope.row.hasMajorViolation" type="danger" size="small">是</el-tag>
                <el-tag v-else type="success" size="small">否</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="evaluatorName" label="评价人" width="120" />
            <el-table-column prop="evaluationDate" label="评价日期" width="120">
              <template #default="scope">
                {{ formatDate(scope.row.evaluationDate) }}
              </template>
            </el-table-column>
          </el-table>

          <div class="evaluation-actions" v-if="canCreateEvaluation">
            <el-button type="primary" @click="createEvaluation">
              <el-icon><Plus /></el-icon>
              添加评价
            </el-button>
          </div>
        </div>

        <!-- 申诉记录 -->
        <div class="section" v-if="appeals.length > 0">
          <h3 class="section-title">
            <el-icon><MessageBox /></el-icon>
            申诉记录
            <el-tag type="info" size="small">{{ appeals.length }} 条记录</el-tag>
          </h3>

          <el-table :data="appeals" style="width: 100%;" stripe>
            <el-table-column prop="id" label="申诉ID" width="100" />
            <el-table-column prop="appealReason" label="申诉理由" />
            <el-table-column prop="appealStatus" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getAppealStatusTagType(scope.row.appealStatus)" size="small">
                  {{ getAppealStatusText(scope.row.appealStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="appealedAt" label="申诉时间" width="150">
              <template #default="scope">
                {{ formatDate(scope.row.appealedAt) }}
              </template>
            </el-table-column>
            <el-table-column prop="processorName" label="处理人" width="120" />
            <el-table-column label="操作" width="120">
              <template #default="scope">
                <el-button type="text" @click="viewAppeal(scope.row)">
                  查看
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 跨组织访问记录 -->
        <div class="section" v-if="accessRecords.length > 0 && canViewAccess">
          <h3 class="section-title">
            <el-icon><Connection /></el-icon>
            跨组织访问记录
            <el-tag type="info" size="small">{{ accessRecords.length }} 条记录</el-tag>
          </h3>

          <el-table :data="accessRecords" style="width: 100%;" stripe>
            <el-table-column prop="requestingCompanyName" label="请求公司" />
            <el-table-column prop="accessPurpose" label="访问目的" width="120" />
            <el-table-column prop="accessStatus" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getAccessStatusTagType(scope.row.accessStatus)" size="small">
                  {{ scope.row.accessStatus }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="viewCount" label="查看次数" width="100" />
            <el-table-column prop="lastViewedAt" label="最后查看" width="150">
              <template #default="scope">
                {{ formatDate(scope.row.lastViewedAt) }}
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="创建时间" width="150">
              <template #default="scope">
                {{ formatDate(scope.row.createdAt) }}
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted,watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { getEmployeeProfileById } from '@/api/employee'
import { getEmployeeEvaluations } from '@/api/evaluation'
import {
  User,
  Document,
  MessageBox,
  Connection,
  ArrowLeft,
  Edit,
  Delete,
  Plus
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const props = defineProps({
  id: {
    type: [String, Number],
    required: true
  }
})

// 数据
const employeeData = ref({})
const evaluations = ref([])
const appeals = ref([])
const accessRecords = ref([])

// 加载状态
const loading = ref(false)
const loadingEvaluations = ref(false)
const loadingAccess = ref(false)
// 计算属性
// 判断是否可以编辑（HR可编辑所有，部门主管可编辑本部门在职员工）
const canEdit = computed(() => {
  const userRole = authStore.userRole
  const userDept = authStore.user?.department
  const employeeStatus = employeeData.value.employmentStatus
  // 离职员工不可编辑
  if (employeeStatus === '离职') {
    return false
  }
  // HR和管理员可以编辑所有在职员工
  if (userRole === 'hr' || userRole === 'admin') {
    return true
  }
  // 部门主管只能编辑本部门的在职员工
  if (userRole === 'department_manager') {
    return userDept === employeeData.value.department
  }
  return false
})

// 判断是否可以删除（仅管理员）
const canDelete = computed(() => {
  return authStore.hasRole('admin')
})
// 编辑员工
const editEmployee = () => {
  router.push(`/employees/${props.id}/edit`)
}

const canCreateEvaluation = computed(() => {
  return authStore.hasRole('hr') || authStore.hasRole('department_manager')
})

const canViewAccess = computed(() => {
  return authStore.hasRole('hr') || authStore.hasRole('admin')
})

const averageScore = computed(() => {
  if (evaluations.value.length === 0) return 0
  const sum = evaluations.value.reduce((acc, evaluationItem) => acc + (evaluationItem.score || 0), 0)
  return (sum / evaluations.value.length).toFixed(1)
})

const majorViolations = computed(() => {
  return evaluations.value.filter(evaluationItem => evaluationItem.hasMajorViolation).length
})

const recentEvaluationTime = computed(() => {
  if (evaluations.value.length === 0) return '-'
  const recent = evaluations.value[0]
  return formatDate(recent.evaluationDate, true)
})

// 加载员工详情
const loadEmployeeDetail = async () => {
  try {
    loading.value = true
    const response = await getEmployeeProfileById(props.id)

    if (response.success) {
      employeeData.value = response.data || {}
      loadEvaluations()
      loadAppeals()
      loadAccessRecords()
    } else {
      ElMessage.error(response.message || '加载员工详情失败')
    }
  } catch (error) {
    console.error('加载员工详情失败:', error)
    ElMessage.error('加载员工详情失败')
  } finally {
    loading.value = false
  }
}

// 加载评价数据
const loadEvaluations = async () => {
  try {
    loadingEvaluations.value = true
    const response = await getEmployeeEvaluations(props.id)

    if (response.success) {
      evaluations.value = response.data || []
    }
  } catch (error) {
    console.error('加载评价数据失败:', error)
  } finally {
    loadingEvaluations.value = false
  }
}

// 加载申诉数据（模拟）
const loadAppeals = async () => {
  // 实际项目中应该调用API
  appeals.value = []
}

// 格式化日期
const formatDate = (dateString, monthOnly = false) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  if (monthOnly) {
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`
  }
  return date.toLocaleDateString()
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const typeMap = {
    '在职': 'success',
    '离职': 'danger',
    '试用期': 'warning'
  }
  return typeMap[status] || 'info'
}

// 获取申诉状态文本
const getAppealStatusText = (status) => {
  const statusMap = {
    'pending': '待处理',
    'processing': '处理中',
    'resolved': '已处理',
    'rejected': '已拒绝'
  }
  return statusMap[status] || status
}

// 获取申诉状态标签类型
const getAppealStatusTagType = (status) => {
  const typeMap = {
    'pending': 'warning',
    'processing': 'info',
    'resolved': 'success',
    'rejected': 'danger'
  }
  return typeMap[status] || 'info'
}

// 获取访问状态标签类型
const getAccessStatusTagType = (status) => {
  const typeMap = {
    'pending': 'warning',
    'approved': 'success',
    'rejected': 'danger',
    'expired': 'info'
  }
  return typeMap[status] || 'info'
}

// 返回上一页
const goBack = () => {
  router.back()
}
// 确认删除
const confirmDelete = async () => {
  try {
    await ElMessageBox.confirm(
        '确定要删除该员工档案吗？此操作不可恢复！',
        '警告',
        {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'warning',
          confirmButtonClass: 'el-button--danger'
        }
    )

    // 实际项目中应该调用API删除
    ElMessage.success('员工档案删除成功')
    router.push('/employees')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 创建评价
const createEvaluation = () => {
  router.push({
    path: '/evaluations/create',
    query: { employeeId: props.id }
  })
}
const loadAccessRecords = async () => {
  try {
    loadingAccess.value = true
    // 实际项目中应该调用API
    // const response = await getCrossOrganizationAccessRecords(props.id)
    // if (response.success) {
    //   accessRecords.value = response.data || []
    // }
    accessRecords.value = []  // 临时空数据
  } catch (error) {
    console.error('加载访问记录失败:', error)
  } finally {
    loadingAccess.value = false
  }
}
// 查看申诉
const viewAppeal = (appeal) => {
  router.push(`/appeals/${appeal.id}`)
}

onMounted(() => {
  loadEmployeeDetail()
})

// ✅ 添加 watch 监听 employeeData 变化
watch(employeeData, (newProfile) => {
  if (!newProfile || !newProfile.id) return

  // 员工权限检查：只能查看自己的档案
  if (authStore.hasRole('employee')) {
    const profileIdFromRoute = parseInt(route.params.id)
    const userProfileId = authStore.user?.employeeProfileId

    console.log('权限检查:', {
      routeId: profileIdFromRoute,
      userProfileId: userProfileId,
      是否匹配: profileIdFromRoute === userProfileId
    })

    if (!userProfileId) {
      ElMessage.error('您尚未关联员工档案，请联系HR')
      router.push('/dashboard')
      return
    }

    // ✅ 使用 employeeProfileId 进行匹配
    if (profileIdFromRoute !== userProfileId) {
      ElMessage.warning('您只能查看自己的档案')
      // 自动跳转到自己的档案
      router.replace(`/employees/${userProfileId}`)
    }
  }
}, { immediate: true })

// 还需要一个 watch 监听 user 数据加载
watch(() => authStore.user, (user) => {
  if (user && user.role === 'employee' && !user.employeeProfileId) {
    ElMessage.error('员工档案ID未找到，请联系HR确认档案是否已创建并关联')
  }
}, { immediate: true })
</script>

<style scoped>
.employee-detail-container {
  padding: 20px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.employee-detail-content {
  max-width: 1200px;
  margin: 0 auto;
}

.section {
  margin-bottom: 40px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #409EFF;
  color: #333;
}

.avatar-section {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 20px;
}

.info-value {
  font-weight: 500;
  color: #333;
}

.evaluation-stats {
  margin-bottom: 20px;
}

.stat-card {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.evaluation-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

@media (max-width: 768px) {
  .detail-header {
    flex-direction: column;
    align-items: stretch;
  }

  .header-actions {
    justify-content: center;
  }

  .evaluation-stats .el-col {
    margin-bottom: 10px;
  }
}
</style>