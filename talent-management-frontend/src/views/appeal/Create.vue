<template>
  <div class="appeal-create-container">
    <el-card>
      <template #header>
        <div class="header">
          <h2>提交申诉</h2>
          <div class="header-actions">
            <el-button @click="goBack">
              <el-icon><ArrowLeft /></el-icon>
              返回
            </el-button>
          </div>
        </div>
      </template>

      <el-alert
          v-if="myEvaluations?.length === 0"
          title="您暂无可申诉的工作评价"
          type="warning"
          show-icon
          :closable="false"
      >
        <div>只有已创建评价的员工才能提交申诉</div>
      </el-alert>

      <el-form
          v-else
          ref="appealFormRef"
          :model="appealForm"
          :rules="appealRules"
          label-width="120px"
      >
        <!-- 选择要申诉的评价 -->
        <el-form-item label="选择评价" prop="evaluationId" required>
          <el-select
              v-model="appealForm.evaluationId"
              placeholder="请选择要申诉的工作评价"
              filterable
              style="width: 100%;"
          >
            <el-option
                v-for="evaluation in myEvaluations"
                :key="evaluation.id"
                :label="`${evaluation.evaluationType} - ${formatDate(evaluation.evaluationPeriod, true)} - ${evaluation.score}分`"
                :value="evaluation.id"
            >
              <div class="evaluation-option">
                <span>{{ evaluation.evaluationType }}</span>
                <span class="option-period">{{ formatDate(evaluation.evaluationPeriod, true) }}</span>
                <el-rate
                    v-model="evaluation.score"
                    disabled
                    show-score
                    score-template="{value}"
                    style="display: inline-block;"
                />
              </div>
            </el-option>
          </el-select>
        </el-form-item>

        <!-- 申诉理由 -->
        <el-form-item label="申诉理由" prop="appealReason" required>
          <el-input
              v-model="appealForm.appealReason"
              type="textarea"
              :rows="6"
              placeholder="请详细说明申诉理由，例如：评价标准不明确 / 评价结果与事实不符 / 评价过程存在偏见 / 其他原因..."
              maxlength="500"
              show-word-limit
          />
        </el-form-item>

        <!-- 证据材料 -->
        <el-form-item label="证据材料" prop="appealEvidence">
          <div class="evidence-upload-container">

            <!--材料类型选择 -->
            <el-radio-group v-model="currentEvidenceType" style="margin-bottom: 15px;">
              <el-radio label="text">📝 文本材料</el-radio>
              <el-radio label="image">📷 图片材料</el-radio>
              <el-radio label="file">📎 文件材料</el-radio>
            </el-radio-group>

            <!-- 文本材料输入 -->
            <div v-if="currentEvidenceType === 'text'" class="evidence-input">
              <el-input
                  v-model="currentTextEvidence"
                  type="textarea"
                  :rows="4"
                  placeholder="请输入文本证据材料"
                  maxlength="1000"
                  show-word-limit
              />
            </div>

            <!-- 图片/文件上传 -->
            <div v-else class="evidence-upload">
              <el-upload
                  ref="uploadRef"
                  action="#"
                  :http-request="customUpload"
                  :on-remove="handleRemoveFile"
                  :before-upload="beforeUpload"
                  :file-list="uploadedFiles"
                  :limit="5"
                  :multiple="true"
                  accept=".jpg,.jpeg,.png,.pdf,.doc,.docx"
                  list-type="picture"
              >
                <template #trigger>
                  <el-button type="primary" :icon="Upload">
                    {{ currentEvidenceType === 'image' ? '选择图片' : '选择文件' }}
                  </el-button>
                </template>
                <template #tip>
                  <div class="el-upload__tip">
                    {{ currentEvidenceType === 'image'
                      ? '支持 JPG/PNG 格式，单个文件不超过 5MB，最多5个'
                      : '支持 PDF/DOC/DOCX 格式，单个文件不超过 10MB，最多5个'
                    }}
                  </div>
                </template>
              </el-upload>
            </div>

            <!-- 统一添加按钮 -->
            <el-button
                type="success"
                @click="addEvidence"
                :disabled="!canAddEvidence"
                style="margin-top: 15px;"
                :icon="Plus"
            >
              添加材料到列表
            </el-button>

            <!-- 已添加材料列表 -->
            <div v-if="appealForm.appealEvidence.length > 0" class="evidence-list">
              <h4>📋 已添加材料 ({{ appealForm.appealEvidence.length }}/5)</h4>
              <div v-for="(item, index) in appealForm.appealEvidence" :key="index" class="evidence-item">
                <div class="evidence-info">
                  <el-tag size="small" :type="getEvidenceTagType(item.type)" class="evidence-tag">
                    {{ getEvidenceTypeText(item.type) }}
                  </el-tag>
                  <span class="evidence-content" :title="item.fileName || item.content">
                    {{ truncateText(item.fileName || item.content, 50) }}
                  </span>
                  <span v-if="item.fileSize" class="evidence-size">
                    ({{ formatFileSize(item.fileSize) }})
                  </span>
                </div>
                <el-button type="danger" size="small" @click="removeEvidence(index)" :icon="Delete">
                  删除
                </el-button>
              </div>
            </div>

          </div>
        </el-form-item>

        <el-form-item>
          <div class="form-actions">
            <el-button
                type="primary"
                @click="submitAppeal"
                :loading="submitting"
                :disabled="myEvaluations.length === 0"
            >
              提交申诉
            </el-button>
            <el-button @click="resetForm">重置</el-button>
            <el-button @click="goBack">取消</el-button>
          </div>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { createAppeal } from '@/api/appeal'
import { getEmployeeEvaluations } from '@/api/evaluation'
import { getEmployeeProfiles } from '@/api/employee'
import { ArrowLeft, Upload, Plus, Delete } from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()
const uploadRef = ref()

// 表单引用
const appealFormRef = ref()

// 我的可申诉评价列表
const myEvaluations = ref([])

// 申诉表单
const appealForm = reactive({
  evaluationId: '',
  appealReason: '',
  appealEvidence: []
})

// 材料相关状态
const currentEvidenceType = ref('text')
const currentTextEvidence = ref('')
const uploadedFiles = ref([])

// 表单验证规则
const appealRules = {
  evaluationId: [
    { required: true, message: '请选择要申诉的工作评价', trigger: 'change' }
  ],
  appealReason: [
    { required: true, message: '请输入申诉理由', trigger: 'blur' },
    { min: 10, message: '申诉理由至少10个字符', trigger: 'blur' }
  ]
}

// 加载状态
const submitting = ref(false)

// 是否可以添加材料
const canAddEvidence = computed(() => {
  if (appealForm.appealEvidence.length >= 5) return false

  if (currentEvidenceType.value === 'text') {
    return currentTextEvidence.value.trim().length > 0
  } else {
    return uploadedFiles.value.length > 0
  }
})

//添加材料
const addEvidence = () => {
  try {
    if (appealForm.appealEvidence.length >= 5) {
      ElMessage.warning('最多只能添加5份材料')
      return
    }

    if (currentEvidenceType.value === 'text') {
      // 添加文本材料
      if (!currentTextEvidence.value.trim()) {
        ElMessage.warning('请输入文本内容')
        return
      }

      appealForm.appealEvidence.push({
        type: 'text',
        content: currentTextEvidence.value.trim(),
        fileName: null,
        mimeType: null,
        fileSize: null
      })

      // 清空输入框
      currentTextEvidence.value = ''
      console.log('文本材料已添加，当前总数:', appealForm.appealEvidence.length)

    } else {
      // 添加文件/图片材料
      const successFiles = uploadedFiles.value.filter(file =>
          file.status === 'success' && file.response && file.response.success
      )
      if (successFiles.length === 0) {
        ElMessage.warning('没有上传成功的文件')
        return
      }
      successFiles.forEach(file => {
        const data = file.response.data
        appealForm.appealEvidence.push({
          type: data.type || currentEvidenceType.value,
          content: data.url,
          fileName: data.filename || file.name,
          mimeType: data.mimeType || file.raw?.type,
          fileSize: data.size || file.size
        })
      })

      // 清空上传列表
      uploadedFiles.value = []
      uploadRef.value?.clearFiles()
      console.log('文件材料已添加，当前总数:', appealForm.appealEvidence.length)
    }

    ElMessage.success(`材料已添加到列表`)
  } catch (error) {
    console.error('添加材料失败:', error)
    ElMessage.error('添加材料失败')
  }
}

// 删除材料
const removeEvidence = (index) => {
  ElMessageBox.confirm('确定删除这份材料吗？', '确认删除', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    appealForm.appealEvidence.splice(index, 1)
    ElMessage.success('材料已删除')
  }).catch(() => {})
}

// 自定义上传方法
const customUpload = async (options) => {
  const { file, onSuccess, onError, onProgress } = options

  try {
    // 检查文件大小
    const maxSize = currentEvidenceType.value === 'image' ? 5 * 1024 * 1024 : 10 * 1024 * 1024
    if (file.size > maxSize) {
      throw new Error(`文件大小不能超过 ${formatFileSize(maxSize)}`)
    }

    // 调用文件上传API
    const formData = new FormData()
    formData.append('file', file)
    formData.append('type', currentEvidenceType.value)

    const token = localStorage.getItem('token')
    const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/appeals/appeal-evidence`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`
      },
      body: formData
    })

    if (!response.ok) {
      throw new Error(`上传失败: ${response.status}`)
    }

    const result = await response.json()

    if (result.success) {
// ✅ 手动将响应数据绑定到文件对象
      file.response = result
      file.status = 'success'
      onSuccess(result)
      const existingIndex = uploadedFiles.value.findIndex(f => f.uid === file.uid)
      if (existingIndex !== -1) {
        uploadedFiles.value[existingIndex] = file
      } else {
        uploadedFiles.value.push(file)
      }
      return result
    } else {
      throw new Error(result.message || '上传失败')
    }

  } catch (error) {
    console.error('文件上传失败:', error)
    onError(error)
    ElMessage.error(error.message || '文件上传失败')
    throw error
  }
}

// 上传前校验
const beforeUpload = (file) => {
  const type = currentEvidenceType.value

  // 检查文件类型
  if (type === 'image') {
    const isImage = ['image/jpeg', 'image/jpg', 'image/png'].includes(file.type)
    if (!isImage) {
      ElMessage.error('只能上传 JPG/PNG 格式的图片')
      return false
    }
  } else {
    const isDoc = [
      'application/pdf',
      'application/msword',
      'application/vnd.openxmlformats-officedocument.wordprocessingml.document'
    ].includes(file.type)
    if (!isDoc) {
      ElMessage.error('只能上传 PDF/DOC/DOCX 格式的文件')
      return false
    }
  }

  return true
}

// 处理文件列表变化
const handleUploadChange = (uploadFile, uploadFiles) => {
  uploadedFiles.value = [...uploadFiles]
}

// 删除上传的文件
const handleRemoveFile = (file, fileList) => {
  uploadedFiles.value = fileList
}

// 工具函数：格式化文件大小
const formatFileSize = (bytes) => {
  if (!bytes) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(1)) + ' ' + sizes[i]
}

// 工具函数：文本截断
const truncateText = (text, maxLength) => {
  if (!text) return ''
  return text.length > maxLength ? text.substring(0, maxLength) + '...' : text
}

// 工具函数：材料类型标签
const getEvidenceTagType = (type) => {
  const map = { text: 'info', image: 'success', file: 'warning' }
  return map[type] || 'info'
}

const getEvidenceTypeText = (type) => {
  const map = { text: '文本', image: '图片', file: '文件' }
  return map[type] || type
}

// 加载我的评价列表
const loadMyEvaluations = async () => {
  try {
    if (authStore.hasRole('employee')) {
      const profileResponse = await getEmployeeProfiles()
      if (profileResponse.success && profileResponse.data) {
        const myProfile = profileResponse.data.find(emp =>
            emp.name === authStore.user?.realName &&
            emp.companyName === authStore.user?.companyName
        )

        if (myProfile) {
          console.log('找到我的档案:', myProfile.name, 'ID:', myProfile.id)
          const evalResponse = await getEmployeeEvaluations(myProfile.id)
          if (evalResponse.success && Array.isArray(evalResponse.data)) {
            myEvaluations.value = evalResponse.data.filter(evaluation =>
                evaluation.score !== null && evaluation.score !== undefined
            )
            console.log('可申诉评价数量:', myEvaluations.value.length)
          } else {
            myEvaluations.value = []
          }
        } else {
          myEvaluations.value = []
        }
      } else {
        myEvaluations.value = []
      }
    } else {
      // HR可以看到所有评价
      const response = await getWorkEvaluations({ page: 0, size: 100 })
      if (response.success && response.data) {
        myEvaluations.value = response.data.list || []
      }
    }
  } catch (error) {
    console.error('加载评价列表失败:', error)
    ElMessage.error('加载评价列表失败: ' + error.message)
    myEvaluations.value = []
  }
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

// 提交申诉
const submitAppeal = async () => {
  try {
    await appealFormRef.value.validate()

    if (!appealForm.evaluationId) {
      ElMessage.warning('请选择要申诉的工作评价')
      return
    }

    // ✅ 提交前确认材料数据
    console.log('📤 准备提交的申诉数据:', {
      evaluationId: appealForm.evaluationId,
      appealReason: appealForm.appealReason,
      appealEvidence: appealForm.appealEvidence,
      evidenceCount: appealForm.appealEvidence.length
    })

    if (appealForm.appealEvidence.length === 0) {
      ElMessage.warning('⚠️ 没有添加任何证据材料！')
    }

    await ElMessageBox.confirm(
        `确认提交申诉吗？\n- 申诉评价：${appealForm.evaluationId}\n- 材料数量：${appealForm.appealEvidence.length}份`,
        '确认提交',
        { confirmButtonText: '确认提交', cancelButtonText: '取消', type: 'warning' }
    )

    submitting.value = true

    // 格式化材料数据
    const formattedEvidence = appealForm.appealEvidence.map(item => ({
      type: item.type,
      content: item.content || '',
      fileName: item.fileName || null,
      mimeType: item.mimeType || null,
      fileSize: item.fileSize || null
    }))

    const response = await createAppeal({
      workEvaluationId: parseInt(appealForm.evaluationId),
      appealReason: appealForm.appealReason.trim(),
      appealEvidence: formattedEvidence
    })

    if (response.success) {
      ElMessage.success('申诉提交成功！')
      resetForm()
      router.push('/appeals')
    } else {
      ElMessage.error(response.message || '申诉提交失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('提交申诉失败:', error)
      ElMessage.error(error.message || '提交申诉失败')
    }
  } finally {
    submitting.value = false
  }
}

// 重置表单
const resetForm = () => {
  appealForm.evaluationId = ''
  appealForm.appealReason = ''
  appealForm.appealEvidence = []
  currentTextEvidence.value = ''
  uploadedFiles.value = []
  appealFormRef.value?.clearValidate()
}

// 返回上一页
const goBack = () => {
  router.back()
}

onMounted(() => {
  loadMyEvaluations()
})
</script>

<style scoped>
.appeal-create-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.form-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
  margin-top: 30px;
}

.evaluation-option {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
}

.option-period {
  color: #666;
  font-size: 12px;
}

.evidence-upload-container {
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  padding: 20px;
  background-color: #fafafa;
}

.evidence-input, .evidence-upload {
  margin-top: 10px;
}

.evidence-list {
  margin-top: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.evidence-list h4 {
  margin-bottom: 10px;
  color: #303133;
}

.evidence-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  margin-bottom: 8px;
  background-color: white;
  border-radius: 4px;
  border: 1px solid #e4e7ed;
}

.evidence-info {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 10px;
  overflow: hidden;
}

.evidence-tag {
  flex-shrink: 0;
}

.evidence-content {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 14px;
}

.evidence-size {
  color: #909399;
  font-size: 12px;
  flex-shrink: 0;
}

:deep(.el-upload-list) {
  margin-top: 10px;
}
</style>