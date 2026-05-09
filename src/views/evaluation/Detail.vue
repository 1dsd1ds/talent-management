<template>
  <div class="evaluation-detail-container">
    <el-card>
      <template #header>
        <div class="detail-header">
          <h2>工作评价详情</h2>
          <div class="header-actions">
            <el-button @click="goBack">
              <el-icon><ArrowLeft /></el-icon>
              返回列表
            </el-button>
            <el-button
                v-if="canEdit"
                type="primary"
                @click="goToEdit"
            >
              <el-icon><Edit /></el-icon>
              编辑评价
            </el-button>
          </div>
        </div>
      </template>

      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="8" animated />
      </div>

      <div v-else-if="!evaluationData" class="error-container">
        <el-result
            icon="warning"
            title="加载失败"
            sub-title="无法加载评价详情"
        >
          <template #extra>
            <el-button type="primary" @click="goBack">返回列表</el-button>
          </template>
        </el-result>
      </div>

      <div v-else class="detail-content">
        <!-- 评价信息 -->
        <div class="section">
          <h3 class="section-title">评价信息</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="评价类型">
              <el-tag>{{ evaluationData.evaluationType }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="评价周期">
              {{ formatDate(evaluationData.evaluationPeriod, true) }}
            </el-descriptions-item>
            <el-descriptions-item label="评价日期">
              {{ formatDate(evaluationData.evaluationDate) }}
            </el-descriptions-item>
            <el-descriptions-item label="评分">
              <el-rate
                  :model-value="Number(evaluationData.score) / 2"
                  :max="5"
                  :allow-half="true"
                  disabled
                  show-score
                  text-color="#ff9900"
                  :score-template="`${evaluationData.score} 分`"
              />
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 评价内容 -->
        <div class="section">
          <h3 class="section-title">评价内容</h3>
          <el-input
              v-model="evaluationData.content"
              type="textarea"
              :rows="6"
              readonly
              resize="none"
          />
        </div>

        <!-- 违纪情况 -->
        <div class="section" v-if="evaluationData.hasMajorViolation">
          <h3 class="section-title">违纪情况</h3>
          <el-alert
              title="该员工存在重大违纪记录"
              type="error"
              :description="evaluationData.violationDetails"
              :closable="false"
          />
        </div>

        <!-- 评价人信息 -->
        <div class="section">
          <h3 class="section-title">评价人信息</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="评价人">
              {{ evaluationData.evaluatorName }}
            </el-descriptions-item>
            <el-descriptions-item label="角色">
              <el-tag :type="getRoleTagType(evaluationData.evaluatorRole)">
                {{ formatRoleName(evaluationData.evaluatorRole) }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { ArrowLeft, Edit } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const evaluationData = ref(null)
const loading = ref(false)

// 权限判断
const canEdit = computed(() => {
  const userRole = authStore.user?.role
  const canEditRoles = ['hr', 'admin']
  return canEditRoles.includes(userRole) &&
      evaluationData.value?.evaluatorId === authStore.user?.id
})

// 格式化日期
const formatDate = (dateString, monthOnly = false) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  if (monthOnly) {
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`
  }
  return date.toLocaleDateString('zh-CN')
}

// 获取角色标签类型
const getRoleTagType = (role) => {
  const typeMap = {
    'admin': 'danger',
    'hr': 'warning',
    'department_manager': 'info',
    'employee': 'success'
  }
  return typeMap[role] || 'info'
}

// 格式化角色名称
const formatRoleName = (role) => {
  const roleMap = {
    'admin': '管理员',
    'hr': 'HR',
    'department_manager': '部门经理',
    'employee': '员工'
  }
  return roleMap[role] || role
}

// 返回列表
const goBack = () => {
  router.back()
}

// 编辑评价
const goToEdit = () => {
  router.push(`/evaluations/${route.params.id}/edit`)
}

// 加载评价详情
const loadEvaluationDetail = async () => {
  loading.value = true
  try {
    const id = route.params.id

    // 构建查询URL
    const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'
    const url = new URL(`${baseUrl}/work-evaluations`)
    url.searchParams.append('id', id)

    const response = await fetch(url, {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`,
        'Content-Type': 'application/json'
      }
    })

    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }

    const result = await response.json()

    if (result.success && result.data) {
      const evaluations = Array.isArray(result.data) ? result.data : result.data.list || []
      evaluationData.value = evaluations.find(e => e.id == id) || evaluations[0]
    } else {
      throw new Error(result.message || '加载失败')
    }
  } catch (error) {
    console.error('加载评价详情失败:', error)
    ElMessage.error(error.message || '加载评价详情失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadEvaluationDetail()
})
</script>

<style scoped>
.evaluation-detail-container {
  padding: 20px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.loading-container,
.error-container {
  padding: 60px 0;
}

.detail-content {
  max-width: 1200px;
  margin: 0 auto;
}

.section {
  margin-bottom: 30px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 2px solid #409EFF;
  color: #333;
  font-size: 16px;
  font-weight: bold;
}

@media (max-width: 768px) {
  .detail-header {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>