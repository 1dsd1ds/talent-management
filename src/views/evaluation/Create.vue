<template>
  <div class="evaluation-create-container">
    <div v-if="!hasPermission" class="permission-denied">
      <el-result
          icon="warning"
          title="权限不足"
          sub-title="您没有权限创建工作评价"
      >
        <template #extra>
          <el-button type="primary" @click="goBack">
            返回
          </el-button>
        </template>
      </el-result>
    </div>

    <el-card v-else>
      <template #header>
        <div class="header">
          <h2>创建工作评价</h2>
          <div class="header-actions">
            <el-button @click="goBack">
              <el-icon><ArrowLeft /></el-icon>
              返回
            </el-button>
          </div>
        </div>
      </template>

      <el-steps :active="activeStep" finish-status="success" style="margin-bottom: 30px;">
        <el-step title="选择员工" />
        <el-step title="填写评价" />
        <el-step title="确认提交" />
      </el-steps>

      <!-- 步骤1：选择员工 -->
      <div v-if="activeStep === 0" class="step-container">
        <h3>选择员工</h3>

        <el-form :model="step1Form" label-width="100px">
          <el-form-item label="员工选择" required>
            <el-select
                v-model="step1Form.employeeProfileId"
                placeholder="请选择员工"
                filterable
                style="width: 100%;"
                @change="handleEmployeeSelect"
            >
              <el-option
                  v-for="employee in employeeOptions"
                  :key="employee.id"
                  :label="`${employee.name} (${employee.employeeId}) - ${employee.department}`"
                  :value="employee.id"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="员工信息" v-if="selectedEmployee">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="姓名">{{ selectedEmployee.name }}</el-descriptions-item>
              <el-descriptions-item label="员工编号">{{ selectedEmployee.employeeId }}</el-descriptions-item>
              <el-descriptions-item label="部门">{{ selectedEmployee.department }}</el-descriptions-item>
              <el-descriptions-item label="职位">{{ selectedEmployee.position }}</el-descriptions-item>
              <el-descriptions-item label="入职日期">{{ formatDate(selectedEmployee.entryDate) }}</el-descriptions-item>
              <el-descriptions-item label="在职状态">
                <el-tag :type="getStatusTagType(selectedEmployee.employmentStatus)">
                  {{ selectedEmployee.employmentStatus }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="nextStep" :disabled="!step1Form.employeeProfileId">
              下一步
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 步骤2：填写评价 -->
      <div v-if="activeStep === 1" class="step-container">
        <h3>填写评价信息</h3>

        <el-form
            ref="evaluationFormRef"
            :model="evaluationForm"
            :rules="evaluationRules"
            label-width="120px"
        >
          <el-form-item label="评价类型" prop="evaluationType" required>
            <el-select v-model="evaluationForm.evaluationType" placeholder="请选择评价类型" style="width: 100%;">
              <el-option label="绩效" value="绩效" />
              <el-option label="出勤" value="出勤" />
              <el-option label="综合" value="综合" />
              <el-option label="主观评价" value="主观评价" />
            </el-select>
          </el-form-item>

          <el-form-item label="评价周期" prop="evaluationPeriod" required>
            <el-date-picker
                v-model="evaluationForm.evaluationPeriod"
                type="month"
                placeholder="选择评价月份"
                value-format="YYYY-MM-DD"
                style="width: 100%;"
            />
          </el-form-item>

          <el-form-item label="评价日期" prop="evaluationDate" required>
            <el-date-picker
                v-model="evaluationForm.evaluationDate"
                type="date"
                placeholder="选择评价日期"
                value-format="YYYY-MM-DD"
                style="width: 100%;"
            />
          </el-form-item>

          <el-form-item label="评分" prop="score">
            <el-slider
                v-model="evaluationForm.score"
                :min="0"
                :max="10"
                :step="0.5"
                show-input
                :show-input-controls="false"
                style="width: 100%;"
            />
            <div class="score-description">
              <span>0-3分: 不合格</span>
              <span>4-6分: 合格</span>
              <span>7-8分: 良好</span>
              <span>9-10分: 优秀</span>
            </div>
          </el-form-item>

          <el-form-item label="评价内容" prop="content" required>
            <div class="ai-enhanced-textarea">
              <el-input
                  v-model="evaluationForm.content"
                  type="textarea"
                  :rows="6"
                  placeholder="请输入评价内容..."
                  maxlength="1000"
                  show-word-limit
              />
              <div class="ai-toolbar">
                <el-button
                    type="primary"
                    size="small"
                    @click="polishContent"
                    :loading="aiPolishing"
                    :disabled="!evaluationForm.content || evaluationForm.content.length < 10"
                >
                  <el-icon><MagicStick /></el-icon>
                  {{ aiPolishing ? 'AI润色中...' : 'AI润色' }}
                </el-button>
                <el-tooltip
                    content="AI将根据专业HR标准优化您的评价内容"
                    placement="top"
                >
                  <el-icon class="help-icon"><QuestionFilled /></el-icon>
                </el-tooltip>
              </div>
            </div>
          </el-form-item>
          <el-dialog
              v-model="polishDialogVisible"
              title="AI润色结果对比"
              width="70%"
              :close-on-click-modal="false"
          >
            <div class="polish-compare">
              <div class="compare-panel">
                <div class="panel-header">
                  <span>原始内容</span>
                  <el-tag type="info">共 {{ evaluationForm.content.length }} 字</el-tag>
                </div>
                <div class="panel-content original">
                  {{ evaluationForm.content }}
                </div>
              </div>
              <el-icon class="compare-arrow"><Right /></el-icon>
              <div class="compare-panel">
                <div class="panel-header">
                  <span>润色后</span>
                  <el-tag type="success">共 {{ polishedContent.length }} 字</el-tag>
                </div>
                <div class="panel-content polished">
                  {{ polishedContent }}
                </div>
              </div>
            </div>
            <template #footer>
              <el-button @click="polishDialogVisible = false">取消</el-button>
              <el-button type="primary" @click="applyPolishedContent">应用润色结果</el-button>
            </template>
          </el-dialog>

          <el-form-item label="违纪情况">
            <el-switch
                v-model="evaluationForm.hasMajorViolation"
                active-text="有重大违纪"
                inactive-text="无重大违纪"
            />
          </el-form-item>

          <el-form-item
              label="违纪详情"
              prop="violationDetails"
              v-if="evaluationForm.hasMajorViolation"
          >
            <el-input
                v-model="evaluationForm.violationDetails"
                type="textarea"
                :rows="3"
                placeholder="请详细描述违纪情况..."
            />
          </el-form-item>

          <el-form-item>
            <el-button @click="prevStep">上一步</el-button>
            <el-button type="primary" @click="validateAndNext">
              下一步
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 步骤3：确认提交 -->
      <div v-if="activeStep === 2" class="step-container">
        <h3>请确认评价信息</h3>

        <div class="review-container">
          <el-descriptions :column="1" border class="review-info">
            <el-descriptions-item label="员工信息">
              {{ selectedEmployee.name }} ({{ selectedEmployee.employeeId }})
            </el-descriptions-item>
            <el-descriptions-item label="评价类型">
              {{ evaluationForm.evaluationType }}
            </el-descriptions-item>
            <el-descriptions-item label="评价周期">
              {{ formatDate(evaluationForm.evaluationPeriod) }}
            </el-descriptions-item>
            <el-descriptions-item label="评分">
              <el-rate
                  v-model="evaluationForm.score"
                  :max="10"
                  disabled
                  show-score
                  text-color="#ff9900"
                  score-template="{value} 分"
              />
            </el-descriptions-item>
            <el-descriptions-item label="评价内容">
              <div class="review-content">{{ evaluationForm.content }}</div>
            </el-descriptions-item>
            <el-descriptions-item label="违纪情况">
              {{ evaluationForm.hasMajorViolation ? '有' : '无' }}
            </el-descriptions-item>
            <el-descriptions-item
                label="违纪详情"
                v-if="evaluationForm.hasMajorViolation"
            >
              {{ evaluationForm.violationDetails }}
            </el-descriptions-item>
          </el-descriptions>

          <div class="review-actions">
            <el-button @click="prevStep">返回修改</el-button>
            <el-button type="primary" :loading="submitting" @click="submitEvaluation">
              提交评价
            </el-button>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { getEmployeeProfiles } from '@/api/employee'
import { createWorkEvaluation } from '@/api/evaluation'
import { MagicStick, QuestionFilled, Right } from '@element-plus/icons-vue'
const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

// 权限检查
const hasPermission = computed(() => {
  return authStore.hasAnyRole('hr', 'department_manager')
})

// 如果没有权限，自动跳转
onMounted(() => {
  if (!hasPermission.value) {
    ElMessage.warning('您没有权限创建工作评价')
  }
})

// 步骤控制
const activeStep = ref(0)

// 表单数据
const step1Form = reactive({
  employeeProfileId: route.query.employeeId || null
})

const evaluationForm = reactive({
  evaluationType: '',
  evaluationPeriod: '',
  evaluationDate: new Date().toISOString().split('T')[0],
  score: 6,
  content: '',
  hasMajorViolation: false,
  violationDetails: ''
})

// 表单验证规则
const evaluationRules = {
  evaluationType: [
    { required: true, message: '请选择评价类型', trigger: 'change' }
  ],
  evaluationPeriod: [
    { required: true, message: '请选择评价周期', trigger: 'change' }
  ],
  evaluationDate: [
    { required: true, message: '请选择评价日期', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入评价内容', trigger: 'blur' },
    { min: 10, message: '评价内容至少10个字符', trigger: 'blur' }
  ],
  violationDetails: [
    {
      required: true,
      message: '请输入违纪详情',
      trigger: 'blur',
      validator: (rule, value, callback) => {
        if (evaluationForm.hasMajorViolation && !value) {
          callback(new Error('请填写违纪详情'))
        } else {
          callback()
        }
      }
    }
  ]
}

// 员工数据
const employeeOptions = ref([])
const selectedEmployee = ref(null)

// 表单引用
const evaluationFormRef = ref()
const submitting = ref(false)

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '-'
  return new Date(dateString).toLocaleDateString()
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

// 加载员工数据
const loadEmployees = async () => {
  try {
    const response = await getEmployeeProfiles()
    if (response.success) {
      employeeOptions.value = (response.data || []).filter(
          emp => emp.employmentStatus !== '离职'
      )
      // 如果有URL参数中的员工ID，自动选择（前提是该员工未离职）
      if (route.query.employeeId) {
        const selected = employeeOptions.value.find(emp => emp.id == route.query.employeeId)
        if (selected) {
          handleEmployeeSelect(route.query.employeeId)
        } else {
          // 如果URL中的员工已离职，清除选择并提示
          step1Form.employeeProfileId = null
          selectedEmployee.value = null
          ElMessage.warning('该员工已离职，无法创建评价')
        }
      }
    }
  } catch (error) {
    console.error('加载员工数据失败:', error)
    ElMessage.error('加载员工数据失败')
  }
}

// 员工选择处理
const handleEmployeeSelect = (employeeId) => {
  selectedEmployee.value = employeeOptions.value.find(emp => emp.id === employeeId)
  step1Form.employeeProfileId = employeeId
}

// 下一步
const nextStep = () => {
  activeStep.value++
}

// 上一步
const prevStep = () => {
  activeStep.value--
}

// 验证并进入下一步
const validateAndNext = async () => {
  if (!evaluationFormRef.value) return

  try {
    await evaluationFormRef.value.validate()
    nextStep()
  } catch (error) {
    console.error('表单验证失败:', error)
  }
}

// 提交评价
const submitEvaluation = async () => {
  try {
    submitting.value = true

    // 构建提交数据
    const submitData = {
      ...evaluationForm,
      employeeProfileId: step1Form.employeeProfileId,
      score: parseFloat(evaluationForm.score),
      evaluatorId: authStore.user?.id,
      evaluatorName: authStore.userName
    }

    const response = await createWorkEvaluation(submitData)

    if (response.success) {
      ElMessage.success('评价创建成功')
      try {
        await getDashboardData();
      } catch (dashboardError) {
        console.warn('仪表板数据刷新失败:', dashboardError);
      }
      try {
        const action = await ElMessageBox.confirm(
            '评价已成功创建！您希望继续创建下一个评价还是返回列表？',
            '操作成功',
            {
              confirmButtonText: '继续创建',
              cancelButtonText: '返回列表',
              type: 'success',
              distinguishCancelAndClose: true
            }
        );
        if (action === 'confirm') {
          resetForm();
          activeStep.value = 0;
          ElMessage.success('已重置表单，请继续创建新评价');
        }
      } catch (dialogError) {
        // 用户点击"返回列表"或关闭对话框
        if (dialogError === 'cancel') {
          ElMessage.info('正在返回评价列表...');
          router.push('/evaluations');
        } else if (dialogError === 'close') {
          // 关闭对话框，停留在当前页面
          console.log('用户关闭对话框，保持当前状态');
        }
      }
    } else {
      ElMessage.error(response.message || '评价创建失败');

      // 权限相关错误
      if (response.message && response.message.includes('权限')) {
        ElMessage.warning('权限不足，无法创建工作评价');
      }
    }
  } catch (error) {
    console.error('提交评价时发生异常:', error);
    ElMessage.error('提交评价时发生异常: ' + (error.message || '未知错误'));
  } finally {
    submitting.value = false;
  }
}

// 重置表单
const resetForm = () => {
  step1Form.employeeProfileId = null
  selectedEmployee.value = null

  Object.assign(evaluationForm, {
    evaluationType: '',
    evaluationPeriod: '',
    evaluationDate: new Date().toISOString().split('T')[0],
    score: 6,
    content: '',
    hasMajorViolation: false,
    violationDetails: ''
  })

  activeStep.value = 0
}

// 返回上一页
const goBack = () => {
  router.back()
}
// 添加响应式状态
const aiPolishing = ref(false)
const polishDialogVisible = ref(false)
const polishedContent = ref('')

// AI润色方法
const polishContent = async () => {
  if (!evaluationForm.content || evaluationForm.content.length < 10) {
    ElMessage.warning('评价内容至少需要10个字符')
    return
  }

  aiPolishing.value = true
  try {
    const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/ai/polish-evaluation`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`,
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        content: evaluationForm.content
      })
    })

    const result = await response.json()

    if (result.success) {
      polishedContent.value = result.data
      polishDialogVisible.value = true
      ElMessage.success('AI润色完成，请查看对比结果')
    } else {
      // 优化错误提示
      if (result.message && result.message.includes('API密钥')) {
        ElMessage.error('AI服务配置错误：API密钥未正确配置')
        ElMessage.info('请联系系统管理员配置阿里云百炼平台的API密钥')
      } else if (result.message && result.message.includes('开通了该模型服务')) {
        ElMessage.error('AI服务未开通：请先在阿里云开通灵积模型服务')
        ElMessage.info('访问阿里云百炼平台(bailian.aliyun.com)开通服务')
      } else {
        ElMessage.error('AI润色失败：' + result.message)
      }
      console.error('AI润色失败:', result.message)
    }
  } catch (error) {
    console.error('AI润色请求失败:', error)
    ElMessage.error('AI润色请求失败，请稍后重试')
  } finally {
    aiPolishing.value = false
  }
}

// 应用润色结果
const applyPolishedContent = () => {
  evaluationForm.content = polishedContent.value
  polishDialogVisible.value = false
  ElMessage.success('已应用润色结果')
}
onMounted(() => {
  if (hasPermission.value) {
    loadEmployees()
  }
})
</script>

<style scoped>
.evaluation-create-container {
  padding: 20px;
}

.permission-denied {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.step-container {
  padding: 20px 0;
}

.step-container h3 {
  margin-bottom: 20px;
  color: #333;
  border-left: 4px solid #409EFF;
  padding-left: 10px;
}

.score-description {
  display: flex;
  justify-content: space-between;
  margin-top: 8px;
  color: #666;
  font-size: 12px;
}

.review-container {
  padding: 20px;
  border: 1px solid #e6e6e6;
  border-radius: 4px;
  background-color: #f8f9fa;
}

.review-info {
  margin: 20px 0;
}

.review-content {
  white-space: pre-wrap;
  line-height: 1.6;
  padding: 10px;
  background-color: white;
  border-radius: 4px;
  border: 1px solid #e6e6e6;
}

.review-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
}
.ai-enhanced-textarea {
  position: relative;
}

.ai-toolbar {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.help-icon {
  color: #909399;
  cursor: help;
}

.polish-compare {
  display: flex;
  gap: 20px;
  align-items: stretch;
}

.compare-panel {
  flex: 1;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
  background: #fff;
}

.panel-header {
  padding: 12px 16px;
  background: #f5f7fa;
  border-bottom: 1px solid #dcdfe6;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 500;
}

.panel-content {
  padding: 16px;
  min-height: 150px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-wrap: break-word;
  max-height: 400px;
  overflow-y: auto;
}

.panel-content.original {
  background: #fafafa;
  color: #606266;
}

.panel-content.polished {
  background: #f0f9ff;
  color: #303133;
}

.compare-arrow {
  font-size: 24px;
  color: #409eff;
  align-self: center;
}

@media (max-width: 768px) {
  .polish-compare {
    flex-direction: column;
  }

  .compare-arrow {
    transform: rotate(90deg);
  }
}
@media (max-width: 768px) {
  .header {
    flex-direction: column;
    align-items: stretch;
  }

  .score-description {
    flex-direction: column;
    gap: 4px;
  }

  .review-actions {
    flex-direction: column;
    gap: 10px;
  }
}
</style>