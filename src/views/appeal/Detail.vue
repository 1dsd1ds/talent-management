<template>
  <div class="appeal-detail-container">
    <el-card>
      <template #header>
        <div class="detail-header">
          <h2>申诉详情</h2>
          <div class="header-actions">
            <el-button @click="goBack">
              <el-icon><ArrowLeft /></el-icon>
              返回列表
            </el-button>
            <el-button
                v-if="canProcess"
                type="primary"
                @click="showProcessDialog"
            >
              <el-icon><Check /></el-icon>
              处理申诉
            </el-button>
          </div>
        </div>
      </template>

      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="5" animated />
      </div>

      <!-- 错误提示 -->
      <div v-else-if="!appealData" class="error-container">
        <el-result
            icon="warning"
            title="加载失败"
            sub-title="无法加载申诉详情数据"
        >
          <template #extra>
            <el-button type="primary" @click="goBack">
              返回列表
            </el-button>
          </template>
        </el-result>
      </div>

      <!-- 申诉详情内容 -->
      <div v-else class="appeal-detail-content">
        <!-- 基本信息 -->
        <div class="section">
          <h3 class="section-title">申诉信息</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="申诉ID">
              <span class="info-value">{{ appealData.id }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="申诉状态">
              <el-tag :type="getStatusTagType(appealData.appealStatus)" size="large">
                {{ getStatusText(appealData.appealStatus) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="申诉员工">
              <span class="info-value">{{ appealData.employeeName || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="申诉时间">
              <span class="info-value">{{ formatDate(appealData.appealedAt) }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="处理人">
              <span class="info-value">{{ appealData.processorName || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="处理时间">
              <span class="info-value">{{ formatDate(appealData.processedAt) || '-' }}</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 申诉理由 -->
        <div class="section">
          <h3 class="section-title">申诉理由</h3>
          <div class="appeal-reason">
            <el-input
                v-model="appealData.appealReason"
                type="textarea"
                rows="4"
                readonly
                resize="none"
            />
          </div>
        </div>

        <!-- 证据材料 -->
        <div v-if="appealData.appealEvidence && appealData.appealEvidence.length > 0" class="section">
          <h3 class="section-title">📎 证据材料 ({{ appealData.appealEvidence.length }}份)</h3>
          <div class="evidence-content">

            <div v-for="(evidence, index) in appealData.appealEvidence" :key="index" class="evidence-item">

              <!-- 材料头部信息 -->
              <div class="evidence-header">
                <el-tag size="small" :type="getEvidenceTagType(evidence.type)" class="evidence-tag">
                  {{ getEvidenceTypeText(evidence.type) }}
                </el-tag>
                <span class="evidence-name" v-if="evidence.fileName">
          {{ evidence.fileName }}
        </span>
                <span class="evidence-size" v-if="evidence.fileSize">
          ({{ formatFileSize(evidence.fileSize) }})
        </span>
              </div>

              <!-- 材料内容 -->
              <div class="evidence-body">
                <!-- 文本材料 -->
                <div v-if="evidence.type === 'text'" class="text-evidence">
                  <pre>{{ evidence.content }}</pre>
                </div>

                <!-- 图片材料 -->
                <div v-else-if="evidence.type === 'image'" class="image-evidence">
                  <el-image
                      :src="getFullImageUrl(evidence.content)"
                      :preview-src-list="[getFullImageUrl(evidence.content)]"
                  />
                </div>

                <!-- 文件材料 -->
                <div v-else-if="evidence.type === 'file'" class="file-evidence">
                  <el-link
                      :href="evidence.content"
                      target="_blank"
                      type="primary"
                      :icon="Document"
                  >
                    下载文件：{{ evidence.fileName }}
                  </el-link>
                  <div class="file-info">
                    文件类型：{{ evidence.mimeType || '未知' }}
                  </div>
                </div>
              </div>

            </div>

          </div>
        </div>

        <!-- 如果没有材料 -->
        <div v-else class="section">
          <h3 class="section-title">📎 证据材料</h3>
          <el-alert title="未提交任何证据材料" type="info" :closable="false" />
        </div>

        <!-- 处理结果 -->
        <div v-if="appealData.processResult" class="section">
          <h3 class="section-title">处理结果</h3>
          <div class="process-result">
            <el-input
                v-model="appealData.processResult"
                type="textarea"
                rows="3"
                readonly
                resize="none"
            />
          </div>
        </div>

        <!-- 处理备注 -->
        <div v-if="appealData.processNotes" class="section">
          <h3 class="section-title">处理备注</h3>
          <div class="process-notes">
            <el-input
                v-model="appealData.processNotes"
                type="textarea"
                rows="3"
                readonly
                resize="none"
            />
          </div>
        </div>

        <!-- 关联的工作评价 -->
        <div v-if="evaluationData" class="section">
          <h3 class="section-title">关联的工作评价</h3>
          <el-card shadow="never">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="评价类型">
                <span class="info-value">{{ evaluationData.evaluationType }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="评价周期">
                <span class="info-value">{{ formatDate(evaluationData.evaluationPeriod, true) }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="评分">
                <el-rate
                    v-model="evaluationData.score"
                    :max="10"
                    disabled
                    show-score
                    text-color="#ff9900"
                    score-template="{value} 分"
                />
              </el-descriptions-item>
              <el-descriptions-item label="评价人">
                <span class="info-value">{{ evaluationData.evaluatorName || '-' }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="违纪情况">
                <el-tag v-if="evaluationData.hasMajorViolation" type="danger">有</el-tag>
                <el-tag v-else type="success">无</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="评价日期">
                <span class="info-value">{{ formatDate(evaluationData.evaluationDate) }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="评价内容" :span="2">
                <span class="info-value">{{ evaluationData.content }}</span>
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </div>

        <!-- 操作日志 -->
        <div v-if="operationLogs.length > 0" class="section">
          <h3 class="section-title">操作日志</h3>
          <el-timeline>
            <el-timeline-item
                v-for="log in operationLogs"
                :key="log.id"
                :timestamp="formatDate(log.createdAt)"
                placement="top"
            >
              <el-card>
                <h4>{{ log.operationType }}</h4>
                <p>{{ log.operationDetails }}</p>
                <p class="log-user">操作人：{{ log.userName }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </div>
      </div>
    </el-card>

    <!-- 处理申诉对话框 -->
    <el-dialog
        v-model="processDialogVisible"
        title="处理申诉"
        width="600px"
        :close-on-click-modal="false"
    >
      <el-form
          ref="processFormRef"
          :model="processForm"
          :rules="processRules"
          label-width="100px"
      >
        <el-form-item label="处理结果" prop="processResult" required>
          <el-select
              v-model="processForm.processResult"
              placeholder="请选择处理结果"
              style="width: 100%;"
          >
            <el-option label="维持原评价" value="维持原评价" />
            <el-option label="修改评价" value="修改评价" />
            <el-option label="撤销评价" value="撤销评价" />
          </el-select>
        </el-form-item>
        <!--显示评价编辑表单 -->
        <div v-if="processForm.processResult === '修改评价'" class="evaluation-edit-section">
          <el-divider content-position="left">修改评价内容</el-divider>

          <el-form-item label="新评分" prop="newScore">
            <el-slider
                v-model="processForm.newScore"
                :min="0"
                :max="10"
                :step="0.5"
                show-input
                :show-input-controls="false"
            />
            <div class="score-description">
              <span>0-3分: 不合格</span>
              <span>4-6分: 合格</span>
              <span>7-8分: 良好</span>
              <span>9-10分: 优秀</span>
            </div>
          </el-form-item>

          <el-form-item label="新评价内容" prop="newContent" required>
            <el-input
                v-model="processForm.newContent"
                type="textarea"
                :rows="4"
                placeholder="请输入修改后的评价内容..."
                maxlength="500"
                show-word-limit
            />
          </el-form-item>

          <el-alert
              title="警告：修改评价将同时更新员工档案中的评价记录，请谨慎操作！"
              type="warning"
              :closable="false"
              show-icon
          />
        </div>
        <el-form-item label="处理备注" prop="processNotes">
          <el-input
              v-model="processForm.processNotes"
              type="textarea"
              :rows="4"
              placeholder="请输入处理备注（可选）"
          />
        </el-form-item>

        <el-form-item label="申诉状态" prop="status" required>
          <el-select
              v-model="processForm.status"
              placeholder="请选择申诉状态"
              style="width: 100%;"
          >
            <el-option label="处理中" value="PROCESSING" />
            <el-option label="已处理" value="RESOLVED" />
            <el-option label="已拒绝" value="REJECTED" />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="processDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="processAppeal" :loading="processing">
            确认处理
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { getAppealById, processAppeal as processAppealApi } from '@/api/appeal'
import { getEmployeeEvaluations } from '@/api/evaluation'
import {ArrowLeft, Check, Document} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const props = defineProps({
  id: {
    type: [String, Number],
    required: true
  }
})

// 数据
const appealData = ref(null)
const evaluationData = ref(null)
const operationLogs = ref([])

// 加载状态
const loading = ref(false)
const loadError = ref(null)

// 处理申诉对话框
const processDialogVisible = ref(false)
const processing = ref(false)
const processFormRef = ref()

const processForm = ref({
  processResult: '',
  processNotes: '',
  status: 'RESOLVED',
  newScore: 6.0,
  newContent: ''
})

const processRules = {
  processResult: [{ required: true, message: '请选择处理结果', trigger: 'change' }],
  status: [{ required: true, message: '请选择申诉状态', trigger: 'change' }],
}

// 权限判断
const canProcess = computed(() => {
  if (!appealData.value) {
    console.log('❌ canProcess: 申诉数据为空')
    return false
  }


  const userRole = authStore.user?.role
  console.log('当前用户角色:', userRole)
  console.log('申诉状态:', appealData.value.appealStatus)

  // 检查是否有权限（HR或管理员）
  const hasPermission = authStore.hasRole('hr') || authStore.hasRole('admin')
  console.log('是否有HR/Admin权限:', hasPermission)

  // 检查申诉是否为待处理状态
  const isPending = computed(() => {
    const status = String(appealData.value?.appealStatus || '').toLowerCase()
    return status === 'pending'
  })
  const result = hasPermission && isPending
  return result
})

// 格式化日期
const formatDate = (dateString, monthOnly = false) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  if (monthOnly) {
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`
  }
  return date.toLocaleString('zh-CN')
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    'pending': '待处理',
    'processing': '处理中',
    'resolved': '已处理',
    'rejected': '已拒绝'
  }
  return statusMap[status] || status
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const typeMap = {
    'pending': 'warning',
    'processing': 'info',
    'resolved': 'success',
    'rejected': 'danger'
  }
  return typeMap[status] || 'info'
}

// 加载申诉详情
const loadAppealDetail = async () => {
  loading.value = true
  loadError.value = null

  try {
    const response = await getAppealById(props.id)

    if (!response.success) {
      throw new Error(response.message || '加载申诉详情失败')
    }

    if (!response.data) {
      throw new Error('申诉数据不存在')
    }

    appealData.value = response.data
    if (response.data.workEvaluationId) {
      await loadEvaluationData(response.data.workEvaluationId)
    }

  } catch (error) {
    console.error('加载申诉详情失败:', error)
    loadError.value = error.message
    ElMessage.error(error.message || '加载申诉详情失败')
  } finally {
    loading.value = false
  }
}

// 加载关联的工作评价
const loadEvaluationData = async (evaluationId) => {
  try {
    // 使用查询参数方式获取评价详情
    const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'
    const url = new URL(`${baseUrl}/work-evaluations`)
    url.searchParams.append('id', evaluationId)

    const response = await fetch(url, {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      }
    })

    if (response.ok) {
      const result = await response.json()
      if (result.success && result.data) {
        const evaluations = Array.isArray(result.data) ? result.data : result.data.list || []
        evaluationData.value = evaluations.find(e => e.id === evaluationId) || evaluations[0]
      }
    }
  } catch (error) {
    console.error('加载评价数据失败:', error)
  }
}

// 加载操作日志
const loadOperationLogs = async () => {
  try {
    // 需要后端提供操作日志API
    // 示例：假设有 /api/operation-logs?targetTable=appeals&targetId=${id}
    const response = await fetch(
        `${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/operation-logs?targetTable=appeals&targetId=${props.id}`,
        {
          headers: {
            'Authorization': `Bearer ${localStorage.getItem('token')}`
          }
        }
    )

    if (response.ok) {
      const result = await response.json()
      if (result.success && Array.isArray(result.data)) {
        operationLogs.value = result.data
      }
    }
  } catch (error) {
    console.error('加载操作日志失败:', error)
    operationLogs.value = []
  }
}

const getFullImageUrl = (relativeUrl) => {
  if (!relativeUrl) return '';
  const baseUrl = import.meta.env.VITE_API_BASE_URL?.replace('/api', '') || 'http://localhost:8080';
  if (relativeUrl.startsWith('http')) return relativeUrl;

  // 拼接基础URL
  return baseUrl.replace(/\/$/, '') + '/' + relativeUrl.replace(/^\//, '');
}

// 返回上一页
const goBack = () => {
  router.back()
}

// 显示处理对话框
const showProcessDialog = () => {
  processDialogVisible.value = true
  // 重置表单
  processForm.value = {
    processResult: '',
    processNotes: '',
    status: 'RESOLVED',
    newScore: 6.0,
    newContent: ''
  }
}

// 处理申诉
const processAppeal = async () => {
  try {
    await processFormRef.value.validate()

    const requestData = {
      processResult: processForm.value.processResult,
      processNotes: processForm.value.processNotes,
      status: processForm.value.status
    }

    if (processForm.value.processResult === '修改评价') {
      if (!appealData.value?.workEvaluationId) {
        ElMessage.error('申诉数据异常：缺少工作评价ID')
        return
      }
      requestData.workEvaluationId = appealData.value.workEvaluationId
      requestData.evaluationUpdateRequest = {
        score: processForm.value.newScore,
        content: processForm.value.newContent?.trim()
      }
    }

    processing.value = true
    console.log('📤 准备提交的完整数据:', {
      appealId: props.id,
      requestData: {
        ...requestData,
        evaluationUpdateRequest: requestData.evaluationUpdateRequest
      }
    })
    const response = await processAppealApi(props.id, requestData)

    if (response.success) {
      ElMessage.success('申诉处理成功！')
      processDialogVisible.value = false
      await loadAppealDetail() // 刷新详情
    } else {
      ElMessage.error(response.message || '处理失败')
      console.error('处理申诉失败:', response.message)
    }
  } catch (error) {
    console.error('处理申诉异常:', error)
    if (error?.message?.includes('validation')) {
      ElMessage.warning('请检查表单数据是否完整')
    } else {
      ElMessage.error(error.message || '处理申诉失败')
    }
  } finally {
    processing.value = false
  }
}

// 处理结果变化
const onProcessResultChange = (value) => {
  if (value === '修改评价') {
    // 加载当前评价内容作为默认值
    if (evaluationData.value) {
      processForm.newScore = evaluationData.value.score || 6.0
      processForm.newContent = evaluationData.value.content || ''
    }
  }
}

//格式化文件大小
const formatFileSize = (bytes) => {
  if (!bytes) return ''
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(1)) + ' ' + sizes[i]
}

// 获取材料类型标签
const getEvidenceTagType = (type) => {
  const map = { text: 'info', image: 'success', file: 'warning' }
  return map[type] || 'info'
}

const getEvidenceTypeText = (type) => {
  const map = { text: '文本', image: '图片', file: '文件' }
  return map[type] || type
}

onMounted(() => {
  console.error('📌 Detail.vue 加载, props.id:', props.id, '类型:', typeof props.id)

  // 如果ID是 "process"，立即停止
  if (String(props.id) === 'process') {
    ElMessage.error('路由参数错误：ID 不能是 "process"')
    loadError.value = '路由参数错误：ID 不能是 "process"'
    loading.value = false
    console.error('❌ 路由参数致命错误：id = "process"')
    return
  }

  loadAppealDetail()
})
</script>

<style scoped>
.appeal-detail-container {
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

.loading-container {
  padding: 40px 0;
}

.error-container {
  padding: 60px 0;
}

.appeal-detail-content {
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
.evaluation-edit-section {
  margin-top: 20px;
  padding: 20px;
  background-color: #fff3e0;
  border-radius: 4px;
  border: 1px solid #ff9800;
}

.score-description {
  display: flex;
  justify-content: space-between;
  margin-top: 8px;
  color: #666;
  font-size: 12px;
}
.info-value {
  font-weight: 500;
  color: #303133;
}

.log-user {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

.appeal-reason,
.evidence-content,
.process-result,
.process-notes {
  background-color: #f8f9fa;
  border-radius: 4px;
  padding: 20px;
  line-height: 1.6;
}

.evidence-content,
.process-result,
.process-notes {
  margin-top: 10px;
}
.evidence-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.evidence-tag {
  flex-shrink: 0;
}

.evidence-name {
  font-weight: 500;
  color: #303133;
}

.evidence-size {
  color: #909399;
  font-size: 12px;
}

.evidence-body {
  margin-left: 60px;
  padding: 10px;
  background-color: #f8f9fa;
  border-radius: 4px;
}

.text-evidence pre {
  margin: 0;
  white-space: pre-wrap;
  word-wrap: break-word;
  font-family: inherit;
  line-height: 1.6;
}

.image-evidence {
  display: inline-block;
}

.evidence-image {
  max-width: 300px;
  max-height: 200px;
  border-radius: 4px;
}

.file-evidence .file-info {
  margin-top: 5px;
  font-size: 12px;
  color: #909399;
}

.evidence-item {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px dashed #e4e7ed;
}

.evidence-item:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}
@media (max-width: 768px) {
  .detail-header {
    flex-direction: column;
    align-items: stretch;
  }

  .header-actions {
    justify-content: center;
  }
}
</style>