<template>
  <div class="evaluation-list-container">
    <el-card>
      <template #header>
        <div class="table-header">
          <h2>工作评价记录</h2>
          <div class="header-actions">
            <el-button type="primary" @click="goToCreate">
              <el-icon><Plus /></el-icon>
              创建评价
            </el-button>
            <el-button @click="exportData">
              <el-icon><Download /></el-icon>
              导出数据
            </el-button>
            <el-button @click="refreshList">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>

      <!-- 筛选条件 -->
      <div class="filter-section">
        <el-form :model="filterForm" label-width="80px">
          <el-row :gutter="20">
            <el-col :xs="24" :md="8">
              <el-form-item label="评价类型">
                <el-select
                    v-model="filterForm.evaluationType"
                    placeholder="全部类型"
                    clearable
                    style="width: 100%;"
                >
                  <el-option label="绩效" value="绩效" />
                  <el-option label="出勤" value="出勤" />
                  <el-option label="综合" value="综合" />
                  <el-option label="主观评价" value="主观评价" />
                </el-select>
              </el-form-item>
            </el-col>

            <el-col :xs="24" :md="8">
              <el-form-item label="评价周期">
                <el-date-picker
                    v-model="filterForm.evaluationPeriod"
                    type="month"
                    placeholder="选择月份"
                    value-format="YYYY-MM"
                    style="width: 100%;"
                    clearable
                />
              </el-form-item>
            </el-col>

            <el-col :xs="24" :md="8">
              <el-form-item label="评价人">
                <el-input
                    v-model="filterForm.evaluatorName"
                    placeholder="输入评价人姓名"
                    clearable
                    style="width: 100%;"
                >
                  <template #prefix>
                    <el-icon><Search /></el-icon>
                  </template>
                </el-input>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :xs="24" :md="8">
              <el-form-item label="员工姓名">
                <el-input
                    v-model="filterForm.employeeName"
                    placeholder="输入员工姓名"
                    clearable
                    style="width: 100%;"
                />
              </el-form-item>
            </el-col>

            <el-col :xs="24" :md="8">
              <el-form-item label="评分范围">
                <el-slider
                    v-model="filterForm.scoreRange"
                    range
                    :min="0"
                    :max="10"
                    :step="0.5"
                    style="width: 100%;"
                />
              </el-form-item>
            </el-col>

            <el-col :xs="24" :md="8">
              <el-form-item>
                <el-button type="primary" @click="handleFilter">
                  筛选
                </el-button>
                <el-button @click="resetFilter">
                  重置
                </el-button>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </div>

      <!-- 统计信息 -->
      <div class="statistics-section">
        <el-row :gutter="20">
          <el-col :xs="12" :md="6">
            <div class="stat-card">
              <div class="stat-icon success">
                <el-icon><Document /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.total }}</div>
                <div class="stat-label">总评价数</div>
              </div>
            </div>
          </el-col>

          <el-col :xs="12" :md="6">
            <div class="stat-card">
              <div class="stat-icon primary">
                <el-icon><Star /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.avgScore }}</div>
                <div class="stat-label">平均分</div>
              </div>
            </div>
          </el-col>

          <el-col :xs="12" :md="6">
            <div class="stat-card">
              <div class="stat-icon warning">
                <el-icon><Warning /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.violations }}</div>
                <div class="stat-label">违纪记录</div>
              </div>
            </div>
          </el-col>

          <el-col :xs="12" :md="6">
            <div class="stat-card">
              <div class="stat-icon info">
                <el-icon><Clock /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.monthCount }}</div>
                <div class="stat-label">本月评价</div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 评价表格 -->
      <el-table
          :data="evaluationList"
          v-loading="loading"
          style="width: 100%; margin-top: 20px;"
          stripe
          @sort-change="handleSortChange"
      >
        <el-table-column prop="employeeName" label="员工姓名" sortable width="120" />
        <el-table-column prop="employeeId" label="员工编号" width="120" />
        <el-table-column prop="department" label="部门" width="120" />
        <el-table-column prop="evaluationType" label="评价类型" width="100" />
        <el-table-column prop="evaluationPeriod" label="评价周期" sortable width="120">
          <template #default="scope">
            {{ formatDate(scope.row.evaluationPeriod, true) }}
          </template>
        </el-table-column>
        <el-table-column prop="score" label="评分" sortable width="140">
          <template #default="scope">
            <el-rate
                :model-value="Number(scope.row.score) / 2"
                :max="5"
                :allow-half="true"
            />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="200">
          <template #default="scope">
            <div class="content-preview">{{ scope.row.content }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="evaluatorName" label="评价人" width="120" />
        <el-table-column prop="evaluationDate" label="评价日期" sortable width="120">
          <template #default="scope">
            {{ formatDate(scope.row.evaluationDate) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="text" @click="viewDetail(scope.row)">
              查看
            </el-button>
            <el-button
                v-if="canEdit(scope.row)"
                link
                @click="editEvaluation(scope.row)"
            >
              编辑
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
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
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { getEmployeeProfiles } from '@/api/employee'
import {
  Plus,
  Download,
  Refresh,
  Search,
  Document,
  Star,
  Warning,
  Clock
} from '@element-plus/icons-vue'
import { getWorkEvaluations } from '@/api/evaluation'
const router = useRouter()
const authStore = useAuthStore()

// 筛选表单
const filterForm = reactive({
  evaluationType: '',
  evaluationPeriod: '',
  evaluatorName: '',
  employeeName: '',
  scoreRange: [0, 10]
})

// 分页参数
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

// 数据
const evaluationList = ref([])
const statistics = reactive({
  total: 0,
  avgScore: 0,
  violations: 0,
  monthCount: 0
})

// 加载状态
const loading = ref(false)

// 权限判断
const canEdit = (evaluation) => {
  // 权限判断逻辑
  const userRole = authStore.userRole
  const canEditRoles = ['hr', 'admin']

  // 只有 HR 和管理员可以编辑评价
  if (!canEditRoles.includes(userRole)) {
    return false
  }
  return evaluation.evaluatorId === authStore.user?.id;
}
// 格式化日期
const formatDate = (dateString, monthOnly = false) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  if (monthOnly) {
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`
  }
  return date.toLocaleDateString('zh-CN')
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

// 筛选处理
const handleFilter = () => {
  currentPage.value = 1
  loadEvaluations()
}

// 重置筛选
const resetFilter = () => {
  Object.keys(filterForm).forEach(key => {
    if (key === 'scoreRange') {
      filterForm[key] = [0, 10]
    } else {
      filterForm[key] = ''
    }
  })
  handleFilter()
}

// 排序处理
const handleSortChange = ({ prop, order }) => {
  console.log('排序:', prop, order)
  loadEvaluations()
}

// 分页大小改变
const handleSizeChange = (size) => {
  pageSize.value = size
  loadEvaluations()
}

// 页码改变
const handleCurrentChange = (page) => {
  currentPage.value = page
  loadEvaluations()
}

//从数据库加载评价数据
const loadEvaluations = async () => {
  try {
    loading.value = true

    // 构建查询参数
    const params = {
      page: currentPage.value - 1,
      size: pageSize.value
    }

    // 添加筛选条件
    if (authStore.hasRole('employee')) {
      const profileResponse = await getEmployeeProfiles()
      if (profileResponse.success && profileResponse.data) {
        const myProfile = profileResponse.data.find(emp => {
          // 兼容 createdBy 为对象或ID的情况
          const createdById = emp.createdBy?.id || emp.createdBy;
          return createdById === authStore.user?.id ||
              emp.name === authStore.user?.realName;
        });
        if (myProfile) {
          params.employeeProfileId = myProfile.id;
          console.log('员工模式：只查询自己的评价，employeeProfileId:', myProfile.id);
        } else {
          console.warn('未找到当前用户的员工档案');
          // 如果没有找到档案，不返回任何数据
          return {
            success: true,
            data: { list: [], total: 0 }
          };
        }
      }
    }
    if (filterForm.evaluationType) {
      params.evaluationType = filterForm.evaluationType
    }
    if (filterForm.evaluationPeriod) {
      params.evaluationPeriod = filterForm.evaluationPeriod
    }
    if (filterForm.employeeName) {
      params.employeeName = filterForm.employeeName
    }
    if (filterForm.evaluatorName) {
      params.evaluatorName = filterForm.evaluatorName
    }

    // 评分范围
    if (filterForm.scoreRange && filterForm.scoreRange.length === 2) {
      params.minScore = filterForm.scoreRange[0]
      params.maxScore = filterForm.scoreRange[1]
    }

    const response = await getWorkEvaluations(params)

    if (response.success && response.data) {
      evaluationList.value = response.data.list || []
      total.value = response.data.total || 0
      // 计算统计信息
      calculateStatistics()
    } else {
      ElMessage.error(response.message || '加载评价数据失败')
      evaluationList.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('加载评价数据失败:', error)
    ElMessage.error('加载评价数据失败')
    evaluationList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

// 基于真实数据计算统计
const calculateStatistics = () => {
  if (evaluationList.value.length === 0) {
    statistics.total = 0
    statistics.avgScore = 0
    statistics.violations = 0
    statistics.monthCount = 0
    return
  }

  const totalScore = evaluationList.value.reduce((sum, item) => sum + (item.score || 0), 0)
  const violations = evaluationList.value.filter(item => item.hasMajorViolation).length

  statistics.total = evaluationList.value.length
  statistics.avgScore = (totalScore / evaluationList.value.length).toFixed(1)
  statistics.violations = violations
  statistics.monthCount = evaluationList.value.filter(item => {
    // 统计本月创建的评价
    const evalDate = new Date(item.evaluationDate)
    const now = new Date()
    return evalDate.getFullYear() === now.getFullYear() &&
        evalDate.getMonth() === now.getMonth()
  }).length
}

// 查看详情
const viewDetail = (evaluation) => {
  router.push(`/evaluations/${evaluation.id}`)
}

// 编辑评价
const editEvaluation = (evaluation) => {
  router.push(`/evaluations/${evaluation.id}/edit`)
}

// 创建评价
const goToCreate = () => {
  router.push('/evaluations/create')
}

// 导出数据
const exportData = () => {
  ElMessage.info('导出功能开发中')
}

// 刷新列表
const refreshList = () => {
  loadEvaluations()
}

// 初始化加载
onMounted(() => {
  loadEvaluations()
})
</script>

<style scoped>
.evaluation-list-container {
  padding: 20px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.header-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.filter-section {
  margin-bottom: 30px;
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 4px;
}

.statistics-section {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  font-size: 24px;
  color: white;
}

.stat-icon.success {
  background-color: #67C23A;
}

.stat-icon.primary {
  background-color: #409EFF;
}

.stat-icon.warning {
  background-color: #E6A23C;
}

.stat-icon.info {
  background-color: #909399;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 4px;
}

.stat-label {
  color: #666;
  font-size: 14px;
}

.content-preview {
  max-height: 60px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  line-height: 1.4;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

@media (max-width: 768px) {
  .table-header {
    flex-direction: column;
    align-items: stretch;
  }

  .header-actions {
    justify-content: center;
  }

  .stat-card {
    margin-bottom: 10px;
  }
}
</style>