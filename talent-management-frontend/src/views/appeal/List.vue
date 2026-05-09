<template>
  <div class="appeal-list-container">
    <el-card>
      <template #header>
        <div class="table-header">
          <h2>申诉管理</h2>
          <el-button type="primary" @click="refreshList">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>

      <!-- 筛选和统计 -->
      <div class="filter-section">
        <el-tabs v-model="activeTab" @tab-change="handleTabChange">
          <el-tab-pane label="全部申诉" name="all" />
          <el-tab-pane label="待处理" name="pending" />
          <el-tab-pane label="处理中" name="processing" />
          <el-tab-pane label="已处理" name="resolved" />
          <el-tab-pane label="已拒绝" name="rejected" />
        </el-tabs>
      </div>

      <!-- 申诉表格 -->
      <el-table
          :data="appealList"
          v-loading="loading"
          style="width: 100%; margin-top: 20px;"
          stripe
          row-key="id"
      >
        <el-table-column prop="id" label="申诉ID" width="100" />
        <el-table-column prop="employeeName" label="申诉人" width="120" />
        <el-table-column prop="appealReason" label="申诉理由" min-width="200">
          <template #default="scope">
            <div class="reason-text">{{ scope.row.appealReason }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="appealStatus" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.appealStatus)"
            :class="getStatusClass(scope.row.appealStatus)"
                    effect="dark">
              {{ getStatusText(scope.row.appealStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="appealedAt" label="申诉时间" width="150">
          <template #default="scope">
            {{ formatDate(scope.row.appealedAt) }}
          </template>
        </el-table-column>
        <el-table-column prop="processorName" label="处理人" width="120" />
        <el-table-column prop="processedAt" label="处理时间" width="150">
          <template #default="scope">
            {{ formatDate(scope.row.processedAt) || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewDetail(scope.row)">
              查看
            </el-button>
            <el-button
                v-if="canProcess(scope.row)"
                type="success"
                size="small"
                @click="processAppeal(scope.row)"
            >
              处理
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container" v-if="total > 0">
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

      <!-- 空状态 -->
      <div v-if="!loading && appealList.length === 0" class="empty-state">
        <el-empty :description="getEmptyDescription()" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { getAppeals, getMyAppeals, getAppealStatistics } from '@/api/appeal'
import { Refresh } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

// 标签页和筛选
const activeTab = ref('all')
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

// 数据
const appealList = ref([])
const appealStats = ref([])
const loading = ref(false)

// 权限判断
const isEmployee = computed(() => authStore.hasRole('employee'))

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '-'
  return new Date(dateString).toLocaleString()
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    'PENDING': '待处理',
    'PROCESSING': '处理中',
    'RESOLVED': '已处理',
    'REJECTED': '已拒绝'
  }
  return statusMap[status] || status
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const normalizedStatus = String(status || '').toLowerCase()
  const typeMap = {
    'pending': 'warning',
    'processing': 'info',
    'resolved': 'success',
    'rejected': 'danger'
  }
  return typeMap[normalizedStatus] || 'info'
}
const getStatusClass = (status) => {
  const normalizedStatus = String(status || '').toLowerCase()

  const classMap = {
    'pending': 'status-pending',
    'processing': 'status-processing',
    'resolved': 'status-resolved',
    'rejected': 'status-rejected'
  }

  return classMap[normalizedStatus] || 'status-default'
}
// 判断是否可以处理申诉
const canProcess = (appeal) => {
  if (!authStore.hasRole('hr') && !authStore.hasRole('admin')) {
    return false
  }
  return appeal.appealStatus === 'pending'
}

// 标签页切换
const handleTabChange = (tabName) => {
  currentPage.value = 1
  loadAppealData(tabName)
}

// 按状态筛选
const filterByStatus = (status) => {
  if (status === 'my') {
    activeTab.value = 'my'
  } else {
    activeTab.value = status
  }
  handleTabChange(activeTab.value)
}

// 分页大小改变
const handleSizeChange = (size) => {
  pageSize.value = size
  loadAppealData(activeTab.value)
}

// 页码改变
const handleCurrentChange = (page) => {
  currentPage.value = page
  loadAppealData(activeTab.value)
}


// 加载申诉数据
const loadAppealData = async (tabName) => {
  try {
    loading.value = true

    let response

    // 根据标签页调用不同API
    switch (tabName) {
      case 'my':
        response = await getMyAppeals()
        break
      default: // 'all', 'pending', 'processing', 'resolved', 'rejected'
        const status = tabName === 'all' ? undefined : tabName.toUpperCase()
        response = await getAppeals(status) // ✅ 只传status，不传companyName
        break
    }

    if (response.success) {
      const data = response.data || []
      const list = Array.isArray(data) ? data : (data.list || [])

      // ✅ ✅ ✅ 移除下面这段多余的双重过滤代码
      // if (userCompany && !isEmployee.value) {
      //   list = list.filter(item => {
      //     const itemCompany = item.companyName ||
      //         item.employeeProfile?.companyName ||
      //         item.employee?.companyName
      //     return itemCompany === userCompany
      //   })
      // }

      appealList.value = list
      total.value = list.length || (data.total || 0)

      console.log(`加载申诉数据成功: ${list.length}条`)
    } else {
      ElMessage.error(response.message || '加载申诉数据失败')
      appealList.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('加载申诉数据失败:', error)
    ElMessage.error('加载申诉数据失败: ' + error.message)
    appealList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

// 加载统计信息
const loadStatistics = async () => {
  try {
    // 获取当前用户公司
    const userCompany = authStore.user?.companyName

    // 尝试调用带公司参数的统计接口
    const response = await getAppealStatistics(userCompany)

    if (response.success && response.data) {
      const stats = response.data
      appealStats.value = [
        { status: 'pending', label: '待处理', count: stats.pending || 0 },
        { status: 'processing', label: '处理中', count: stats.processing || 0 },
        { status: 'resolved', label: '已处理', count: stats.resolved || 0 },
        { status: 'rejected', label: '已拒绝', count: stats.rejected || 0 }
      ]
    } else {
      console.log('统计接口失败，从前端数据计算')
      await calculateStatisticsFromFrontend()
    }

    // 如果是员工，添加"我的申诉"统计
    if (isEmployee.value) {
      const myResponse = await getMyAppeals()
      if (myResponse.success) {
        const myAppeals = Array.isArray(myResponse.data)
            ? myResponse.data
            : (myResponse.data?.list || [])

        appealStats.value.push({
          status: 'my',
          label: '我的申诉',
          count: myAppeals.length
        })
      }
    }
  } catch (error) {
    console.error('加载统计信息失败:', error)
    // 从前端数据计算统计
    await calculateStatisticsFromFrontend()
  }
}

// 从前端数据计算统计信息
const calculateStatisticsFromFrontend = async () => {
  try {
    const userCompany = authStore.user?.companyName
    const response = await getAppeals(undefined)

    if (response.success) {
      const data = response.data || []
      const allAppeals = Array.isArray(data) ? data : (data.list || [])

      // 过滤本公司数据
      const companyAppeals = allAppeals.filter(item => {
        const itemCompany = item.companyName ||
            item.employeeProfile?.companyName ||
            item.employee?.companyName
        return itemCompany === userCompany
      })

      const pending = companyAppeals.filter(a => a.appealStatus === 'PENDING').length
      const processing = companyAppeals.filter(a => a.appealStatus === 'PROCESSING').length
      const resolved = companyAppeals.filter(a => a.appealStatus === 'RESOLVED').length
      const rejected = companyAppeals.filter(a => a.appealStatus === 'REJECTED').length

      appealStats.value = [
        { status: 'pending', label: '待处理', count: pending },
        { status: 'processing', label: '处理中', count: processing },
        { status: 'resolved', label: '已处理', count: resolved },
        { status: 'rejected', label: '已拒绝', count: rejected }
      ]
    }
  } catch (error) {
    console.error('计算统计信息失败:', error)
    // 设置默认统计值
    appealStats.value = [
      { status: 'pending', label: '待处理', count: 0 },
      { status: 'processing', label: '处理中', count: 0 },
      { status: 'resolved', label: '已处理', count: 0 },
      { status: 'rejected', label: '已拒绝', count: 0 }
    ]
  }
}
// 刷新列表
const refreshList = () => {
  loadAppealData(activeTab.value)
  loadStatistics()
}

// 查看详情
const viewDetail = (appeal) => {
  router.push(`/appeals/${appeal.id}`)
}

// 处理申诉
const processAppeal = (appeal) => {
  if (!appeal || !appeal.id) {
    ElMessage.error('申诉数据不完整')
    console.error('申诉数据为空或没有ID')
    return
  }
  // 确保ID是有效数字
  const id = Number(appeal.id)
  if (!id || isNaN(id)) {
    ElMessage.error(`申诉ID无效: ${appeal.id}`)
    console.error(`无效ID: ${appeal.id}，不执行跳转`)
    return
  }

  const targetUrl = `/appeals/${id}?action=process`
  console.log('即将跳转到:', targetUrl)

  router.push(targetUrl)
}
// 获取空状态描述
const getEmptyDescription = () => {
  switch (activeTab.value) {
    case 'my':
      return '您还没有提交任何申诉'
    case 'pending':
      return '暂无待处理的申诉'
    case 'processing':
      return '暂无处理中的申诉'
    case 'resolved':
      return '暂无已处理的申诉'
    case 'rejected':
      return '暂无已拒绝的申诉'
    default:
      return '暂无申诉记录'
  }
}

onMounted(() => {
  // 从路由参数初始化标签页
  const tabFromRoute = route.query.tab
  if (tabFromRoute && ['all', 'pending', 'processing', 'resolved', 'rejected', 'my'].includes(tabFromRoute)) {
    activeTab.value = tabFromRoute
  }

  loadAppealData(activeTab.value)
  loadStatistics()
})
</script>

<style scoped>
.appeal-list-container {
  padding: 20px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-section {
  margin-bottom: 20px;
}

.statistics {
  margin-top: 20px;
}

.stat-card {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.stat-card:hover {
  background: #e4e7ed;
  transform: translateY(-2px);
}

.stat-count {
  font-size: 28px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.reason-text {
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

.empty-state {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 200px;
  color: #909399;
}
:deep(.status-pending) {
  --el-tag-bg-color: #ff9800;
  --el-tag-border-color: #ff9800;
  --el-tag-text-color: #ffffff;
}

:deep(.status-processing) {
  --el-tag-bg-color: #9c27b0;
  --el-tag-border-color: #9c27b0;
  --el-tag-text-color: #ffffff;
}

:deep(.status-resolved) {
  --el-tag-bg-color: #4caf50;
  --el-tag-border-color: #4caf50;
  --el-tag-text-color: #ffffff;
}

:deep(.status-rejected) {
  --el-tag-bg-color: #f44336;
  --el-tag-border-color: #f44336;
  --el-tag-text-color: #ffffff;
}

:deep(.status-default) {
  --el-tag-bg-color: #909399;
  --el-tag-border-color: #909399;
  --el-tag-text-color: #ffffff;
}
@media (max-width: 768px) {
  .statistics .el-col {
    margin-bottom: 10px;
  }
}
</style>