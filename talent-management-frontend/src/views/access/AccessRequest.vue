<template>
  <div class="access-request-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>申请跨组织访问</h2>
          <el-tag type="info">仅HR可申请</el-tag>
        </div>
      </template>

      <el-form
          :model="requestForm"
          :rules="rules"
          ref="requestFormRef"
          label-width="120px"
          class="request-form"
      >
        <el-alert
            title="申请访问其他公司的员工档案，用于招聘背调或合作评估"
            type="info"
            show-icon
            :closable="false"
            style="margin-bottom: 20px;"
        />

        <!-- 目标公司名称-->
        <el-form-item label="目标公司名称" prop="targetCompanyName" required>
          <el-select
              v-model="requestForm.targetCompanyName"
              placeholder="请选择目标公司"
              clearable
              filterable
              :loading="loadingCompanies"
              @change="onCompanyChange"
              style="width: 100%; max-width: 400px;"
          >
            <el-option
                v-for="company in companies"
                :key="company"
                :label="company"
                :value="company"
            />
          </el-select>
          <el-tooltip content="员工所属的公司，从列表中选择" placement="right">
            <el-icon style="margin-left: 8px; color: #909399;"><QuestionFilled /></el-icon>
          </el-tooltip>
        </el-form-item>

        <!-- 目标员工-->
        <el-form-item label="目标员工" prop="targetEmployeeId" required>
          <el-select
              v-model="requestForm.targetEmployeeId"
              placeholder="请先选择目标公司"
              clearable
              filterable
              :loading="loadingEmployees"
              :disabled="!requestForm.targetCompanyName || employees.length === 0"
              style="width: 100%; max-width: 400px;"
          >
            <el-option
                v-for="employee in employees"
                :key="employee.id"
                :label="`${employee.name} (${employee.employeeId})`"
                :value="employee.id"
            >
              <span style="float: left">{{ employee.name }}</span>
              <span style="float: right; color: #909399; font-size: 13px">
                {{ employee.employeeId }}
              </span>
            </el-option>
          </el-select>
          <el-tooltip content="选择要访问的员工" placement="right">
            <el-icon style="margin-left: 8px; color: #909399;"><QuestionFilled /></el-icon>
          </el-tooltip>
        </el-form-item>

        <!-- 访问目的 -->
        <el-form-item label="访问目的" prop="accessPurpose" required>
          <el-select
              v-model="requestForm.accessPurpose"
              placeholder="请选择访问目的"
              style="width: 100%; max-width: 400px;"
          >
            <el-option label="招聘背调" value="RECRUITMENT" />
            <el-option label="合作评估" value="PARTNERSHIP" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>

        <!-- 招聘岗位（仅招聘背调时显示） -->
        <el-form-item label="招聘岗位" prop="jobPosition" v-if="requestForm.accessPurpose === 'RECRUITMENT'">
          <el-input
              v-model="requestForm.jobPosition"
              placeholder="请输入招聘岗位名称"
              clearable
              style="width: 100%; max-width: 400px;"
          >
            <template #prefix>
              <el-icon><Briefcase /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <!-- 申请备注 -->
        <el-form-item label="申请备注" prop="notes">
          <el-input
              v-model="requestForm.notes"
              type="textarea"
              :rows="3"
              placeholder="请输入申请备注（可选）"
              style="width: 100%; max-width: 500px;"
          />
        </el-form-item>

        <!-- 操作按钮 -->
        <el-form-item>
          <el-button
              type="primary"
              @click="submitRequest"
              :loading="submitting"
              size="large"
          >
            提交申请
          </el-button>
          <el-button @click="resetForm" size="large">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 我的申请记录 -->
    <el-card style="margin-top: 20px;">
      <template #header>
        <h3>我的申请记录</h3>
      </template>

      <el-table
          :data="myRequests"
          v-loading="loadingRequests"
          style="width: 100%"
          border
          stripe
      >
        <el-table-column prop="targetCompanyName" label="目标公司" min-width="150" show-overflow-tooltip />
        <el-table-column prop="targetEmployeeName" label="目标员工" width="120" />
        <el-table-column prop="accessPurpose" label="访问目的" width="120">
          <template #default="scope">
            <el-tag size="small" type="primary">
              {{ formatPurpose(scope.row.accessPurpose) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="accessStatus" label="申请状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.accessStatus)" size="small">
              {{ formatStatus(scope.row.accessStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="申请时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <el-button
                v-if="scope.row.accessStatus === 'APPROVED' && scope.row.accessToken"
                type="success"
                size="small"
                @click="copyAccessToken(scope.row)"
            >
              复制令牌
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty
          v-if="!loadingRequests && myRequests.length === 0"
          description="暂无申请记录"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { requestAccess, getMyAccessRequests } from '@/api/access'
import { getAllCompanies, getEmployeesByCompany } from '@/api/employee'
import {
  QuestionFilled,
  Briefcase
} from '@element-plus/icons-vue'

// 表单引用
const requestFormRef = ref(null)

// 加载状态
const submitting = ref(false)
const loadingRequests = ref(false)
const loadingCompanies = ref(false)
const loadingEmployees = ref(false)

// 数据列表
const myRequests = ref([])
const companies = ref([])
const employees = ref([])

// 表单数据
const requestForm = ref({
  targetCompanyName: '',
  targetEmployeeId: '',
  accessPurpose: '',
  jobPosition: '',
  notes: ''
})

// 表单验证规则
const rules = {
  targetCompanyName: [
    { required: true, message: '请选择目标公司', trigger: 'change' }
  ],
  targetEmployeeId: [
    { required: true, message: '请选择目标员工', trigger: 'change' }
  ],
  accessPurpose: [
    { required: true, message: '请选择访问目的', trigger: 'change' }
  ]
}

// 格式化函数
const formatPurpose = (purpose) => {
  const map = {
    'RECRUITMENT': '招聘背调',
    'PARTNERSHIP': '合作评估',
    'OTHER': '其他'
  }
  return map[purpose] || purpose
}

const formatStatus = (status) => {
  const map = {
    'PENDING': '待审批',
    'APPROVED': '已批准',
    'REJECTED': '已拒绝',
    'EXPIRED': '已过期'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    'PENDING': 'info',
    'APPROVED': 'success',
    'REJECTED': 'danger',
    'EXPIRED': 'warning'
  }
  return map[status] || 'info'
}

const formatDate = (dateString) => {
  if (!dateString) return '-'
  return new Date(dateString).toLocaleString('zh-CN')
}

// 加载公司列表
const loadCompanies = async () => {
  loadingCompanies.value = true
  try {
    const result = await getAllCompanies()
    if (result.success) {
      companies.value = result.data || []
    } else {
      ElMessage.error(result.message || '加载公司列表失败')
    }
  } catch (error) {
    console.error('加载公司列表失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loadingCompanies.value = false
  }
}

// 公司选择变化时加载员工
const onCompanyChange = async (companyName) => {
  // 清空员工选择
  requestForm.value.targetEmployeeId = ''
  employees.value = []

  if (!companyName) return

  loadingEmployees.value = true
  try {
    const result = await getEmployeesByCompany(companyName)
    if (result.success) {
      employees.value = result.data || []
    } else {
      ElMessage.error(result.message || '加载员工列表失败')
    }
  } catch (error) {
    console.error('加载员工列表失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loadingEmployees.value = false
  }
}

// 提交申请
const submitRequest = async () => {
  // 先验证表单
  const valid = await requestFormRef.value.validate()
  if (!valid) {
    ElMessage.warning('请检查表单填写')
    return
  }

  submitting.value = true
  try {
    const selectedEmployee = employees.value.find(
        emp => emp.id === requestForm.value.targetEmployeeId
    )

    if (!selectedEmployee) {
      ElMessage.error('未找到选中的员工')
      return
    }
    const requestData = {
      targetCompanyName: requestForm.value.targetCompanyName,
      targetEmployeeId: selectedEmployee.employeeId,
      accessPurpose: formatPurpose(requestForm.value.accessPurpose),
      jobPosition: requestForm.value.jobPosition,
      notes: requestForm.value.notes
    }

    const result = await requestAccess(requestData)

    if (result.success) {
      ElMessage.success('申请提交成功，等待目标公司HR审批')
      resetForm()
      loadMyRequests()
    } else {
      ElMessage.error(result.message || '提交失败')
    }
  } catch (error) {
    console.error('申请失败:', error)
    ElMessage.error('申请失败，请重试')
  } finally {
    submitting.value = false
  }
}

// 重置表单
const resetForm = () => {
  requestForm.value = {
    targetCompanyName: '',
    targetEmployeeId: '',
    accessPurpose: '',
    jobPosition: '',
    notes: ''
  }
  employees.value = []
  requestFormRef.value?.clearValidate()
}

// 加载我的申请列表
const loadMyRequests = async () => {
  loadingRequests.value = true
  try {
    const result = await getMyAccessRequests()
    if (result.success) {
      myRequests.value = result.data || []
    } else {
      ElMessage.error(result.message || '加载失败')
    }
  } catch (error) {
    console.error('加载申请列表失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loadingRequests.value = false
  }
}

// 复制访问令牌
const copyAccessToken = async (row) => {
  try {
    await navigator.clipboard.writeText(row.accessToken)
    ElMessage.success('访问令牌已复制到剪贴板')
  } catch (error) {
    console.error('复制失败:', error)
    ElMessage.error('复制失败，请手动复制')
  }
}

// 生命周期
onMounted(() => {
  loadCompanies()
  loadMyRequests()
})
</script>

<style scoped>
.access-request-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.request-form {
  max-width: 600px;
}
</style>