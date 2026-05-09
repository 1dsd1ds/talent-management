<template>
  <div class="employee-edit-container">
    <!-- 无权限提示 -->
    <div v-if="!hasPermission" class="permission-denied">
      <el-result
          icon="warning"
          title="权限不足"
          sub-title="您没有权限编辑员工档案"
      >
        <template #extra>
          <el-button type="primary" @click="goBack">
            返回
          </el-button>
        </template>
      </el-result>
    </div>

    <!-- 非本部门员工提示 -->
    <el-alert
        v-if="!isSameDepartment && userRole === 'department_manager'"
        title="您只能编辑本部门的员工"
        type="warning"
        :closable="false"
        show-icon
        style="margin-bottom: 20px;"
    />

    <el-card v-if="hasPermission">
      <template #header>
        <div class="header">
          <h2>编辑员工档案</h2>
          <div class="header-actions">
            <el-button @click="goBack">
              <el-icon><ArrowLeft /></el-icon>
              返回
            </el-button>
          </div>
        </div>
      </template>

      <!-- 离职状态警告 -->
      <el-alert
          v-if="employeeForm.employmentStatus === '离职'"
          title="该员工已离职，无法编辑信息"
          type="warning"
          :closable="false"
          show-icon
          style="margin-bottom: 20px;"
      />

      <el-form
          ref="employeeFormRef"
          :model="employeeForm"
          :rules="employeeRules"
          label-width="120px"
          :disabled="isFormDisabled"
      >
        <el-divider>
          <el-icon><User /></el-icon>
          基本信息
        </el-divider>

        <el-row :gutter="20">
          <el-col :xs="24" :md="12">
            <el-form-item label="员工编号" prop="employeeId">
              <el-input
                  v-model="employeeForm.employeeId"
                  placeholder="请输入员工编号"
                  clearable
                  disabled
              />
            </el-form-item>
          </el-col>

          <el-col :xs="24" :md="12">
            <el-form-item label="姓名" prop="name">
              <el-input
                  v-model="employeeForm.name"
                  placeholder="请输入员工姓名"
                  clearable
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :xs="24" :md="12">
            <el-form-item label="身份证号" prop="idCard">
              <el-input
                  v-model="employeeForm.idCard"
                  placeholder="请输入身份证号"
                  clearable
                  disabled
              />
            </el-form-item>
          </el-col>

          <el-col :xs="24" :md="12">
            <el-form-item label="手机号" prop="phone">
              <el-input
                  v-model="employeeForm.phone"
                  placeholder="请输入手机号"
                  clearable
                  disabled
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :xs="24" :md="12">
            <el-form-item label="邮箱" prop="email">
              <el-input
                  v-model="employeeForm.email"
                  placeholder="请输入邮箱"
                  clearable
              />
            </el-form-item>
          </el-col>

          <el-col :xs="24" :md="12">
            <el-form-item label="部门" prop="department">
              <!-- 部门主管不能修改部门 -->
              <el-input
                  v-model="employeeForm.department"
                  placeholder="请输入部门"
                  clearable
                  :disabled="userRole === 'department_manager'"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :xs="24" :md="12">
            <el-form-item label="职位" prop="position">
              <el-input
                  v-model="employeeForm.position"
                  placeholder="请输入职位"
                  clearable
              />
            </el-form-item>
          </el-col>

          <el-col :xs="24" :md="12">
            <el-form-item label="入职日期" prop="entryDate">
              <el-date-picker
                  v-model="employeeForm.entryDate"
                  type="date"
                  placeholder="选择入职日期"
                  value-format="YYYY-MM-DD"
                  style="width: 100%;"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :xs="24" :md="12">
            <el-form-item label="离职日期" prop="departureDate">
              <el-date-picker
                  v-model="employeeForm.departureDate"
                  type="date"
                  placeholder="选择离职日期（在职可不填）"
                  value-format="YYYY-MM-DD"
                  style="width: 100%;"
              />
            </el-form-item>
          </el-col>

          <el-col :xs="24" :md="12">
            <el-form-item label="在职状态" prop="employmentStatus">
              <!-- 部门主管不能修改在职状态 -->
              <el-select
                  v-model="employeeForm.employmentStatus"
                  placeholder="请选择在职状态"
                  style="width: 100%;"
                  :disabled="userRole === 'department_manager'"
              >
                <el-option label="在职" value="在职" />
                <el-option label="离职" value="离职" />
                <el-option label="试用期" value="试用期" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :xs="24" :md="24">
            <el-form-item label="备注" prop="notes">
              <el-input
                  v-model="employeeForm.notes"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入备注信息（可选）"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 表单操作 -->
        <el-form-item>
          <div class="form-actions">
            <el-button
                type="primary"
                @click="handleSubmit"
                :loading="submitting"
                :disabled="isFormDisabled"
            >
              保存修改
            </el-button>
            <el-button
                @click="resetForm"
                :disabled="isFormDisabled"
            >
              重置
            </el-button>
            <el-button @click="goBack">取消</el-button>
          </div>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { getEmployeeProfileById, updateEmployeeProfile } from '@/api/employee'
import {
  User,
  ArrowLeft
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

// 当前用户角色和部门
const userRole = computed(() => authStore.userRole)
const userDept = computed(() => authStore.user?.department)

// 权限检查
const hasPermission = computed(() => {
  return authStore.hasAnyRole('hr', 'admin', 'department_manager')
})

// 表单引用
const employeeFormRef = ref()

// 存储原始员工数据，用于比较
const originalEmployeeData = ref({})

const employeeForm = reactive({
  employeeId: '',
  name: '',
  idCard: '',
  phone: '',
  email: '',
  department: '',
  position: '',
  entryDate: '',
  departureDate: '',
  employmentStatus: '在职',
  notes: ''
})

const employeeRules = {
  name: [
    { required: true, message: '请输入员工姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在2到20个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  department: [
    { required: true, message: '请输入部门', trigger: 'blur' }
  ],
  position: [
    { required: true, message: '请输入职位', trigger: 'blur' }
  ],
  entryDate: [
    { required: true, message: '请选择入职日期', trigger: 'change' }
  ],
  employmentStatus: [
    { required: true, message: '请选择在职状态', trigger: 'change' }
  ]
}

// 监听员工状态变化
watch(() => employeeForm.employmentStatus, (newStatus) => {
  if (newStatus === '离职' && !employeeForm.departureDate) {
    // 如果状态变为离职且离职日期为空，则自动设置为今天
    employeeForm.departureDate = new Date().toISOString().split('T')[0]
  }
})

// 是否同部门
const isSameDepartment = computed(() => {
  return userRole.value === 'department_manager' &&
      userDept.value === employeeForm.department
})

// 表单是否禁用
const isFormDisabled = computed(() => {
  // 部门主管编辑非本部门员工禁用
  if (userRole.value === 'department_manager' && !isSameDepartment.value) {
    return true
  }

  return false
})

// 加载状态
const submitting = ref(false)

// 加载员工数据
const loadEmployeeData = async () => {
  try {
    const response = await getEmployeeProfileById(route.params.id)

    if (response.success && response.data) {
      const data = response.data
      // 保存原始数据用于后续比较
      originalEmployeeData.value = { ...data }
      
      Object.assign(employeeForm, {
        employeeId: data.employeeId,
        name: data.name,
        idCard: '**************', // 显示掩码
        phone: '***********', // 显示掩码
        email: data.email || '',
        department: data.department || '',
        position: data.position || '',
        entryDate: data.entryDate || '',
        departureDate: data.departureDate || '',
        employmentStatus: data.employmentStatus || '在职',
        notes: data.notes || ''
      })

      // 权限检查
      if (userRole.value === 'department_manager' && !isSameDepartment.value) {
        ElMessage.warning('您只能编辑本部门的员工')
      }

      // 离职检查
      if (data.employmentStatus === '离职') {
        ElMessage.warning('该员工已离职，信息不可编辑')
      }
    } else {
      ElMessage.error(response.message || '加载员工数据失败')
      router.push('/employees')
    }
  } catch (error) {
    console.error('加载员工数据失败:', error)
    ElMessage.error('加载员工数据失败')
    router.push('/employees')
  }
}

// 提交表单
const handleSubmit = async () => {
  // 额外检查：部门主管不能编辑非本部门员工
  if (userRole.value === 'department_manager' && !isSameDepartment.value) {
    ElMessage.warning('您只能编辑本部门的员工')
    return
  }

  // 离职检查 - 只有当员工原本就是离职状态时才阻止编辑
  // 允许将员工从在职改为离职
  if (originalEmployeeData.value.employmentStatus === '离职') {
    ElMessage.warning('该员工已离职，无法编辑信息')
    return
  }

  try {
    await employeeFormRef.value.validate()

    submitting.value = true

    // 构建提交数据（不包含敏感信息）
    const submitData = {
      name: employeeForm.name,
      email: employeeForm.email,
      department: employeeForm.department,
      position: employeeForm.position,
      entryDate: employeeForm.entryDate,
      departureDate: employeeForm.departureDate || null,
      employmentStatus: employeeForm.employmentStatus,
      notes: employeeForm.notes || ''
    }

    const response = await updateEmployeeProfile(route.params.id, submitData)

    if (response.success) {
      ElMessage.success('员工档案更新成功')
      router.push(`/employees/${route.params.id}`)
    } else {
      ElMessage.error(response.message || '更新失败')
    }
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error('更新失败: ' + error.message)
  } finally {
    submitting.value = false
  }
}

// 重置表单
const resetForm = () => {
  loadEmployeeData() // 重新加载数据
}

// 返回上一页
const goBack = () => {
  router.back()
}

onMounted(() => {
  if (!hasPermission.value) {
    ElMessage.warning('您没有权限编辑员工档案')
    router.push('/employees')
  }
  loadEmployeeData()
})
</script>

<style scoped>
.employee-edit-container {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.form-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
}

.permission-denied {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
}
@media (max-width: 768px) {
  .form-actions {
    flex-direction: column;
  }

  .form-actions .el-button {
    width: 100%;
  }
  .header {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>