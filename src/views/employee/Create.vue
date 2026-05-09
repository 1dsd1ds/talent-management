<template>
  <div class="employee-create-container">
    <el-card v-if="hasPermission">
      <template #header>
        <div class="header">
          <h2>创建员工档案</h2>
          <div class="header-actions">
            <el-button @click="goBack">
              <el-icon><ArrowLeft /></el-icon>
              返回
            </el-button>
          </div>
        </div>
      </template>

      <!-- 修复：确保 ref 正确设置 -->
      <el-form
          ref="employeeFormRef"
          :model="employeeForm"
          :rules="employeeRules"
          label-width="120px"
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
              />
            </el-form-item>
          </el-col>

          <el-col :xs="24" :md="12">
            <el-form-item label="手机号" prop="phone">
              <el-input
                  v-model="employeeForm.phone"
                  placeholder="请输入手机号"
                  clearable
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
              <el-input
                  v-model="employeeForm.department"
                  placeholder="请输入部门"
                  clearable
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
              <el-select
                  v-model="employeeForm.employmentStatus"
                  placeholder="请选择在职状态"
                  style="width: 100%;"
              >
                <el-option label="在职" value="在职" />
                <el-option label="离职" value="离职" />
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
            <el-button type="primary" @click="handleSubmit" :loading="submitting">
              创建档案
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
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { createEmployeeProfile } from '@/api/employee'
import {
  User,
  Briefcase,
  InfoFilled,
  ArrowLeft
} from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()

// 权限检查
const hasPermission = computed(() => {
  return authStore.hasAnyRole('hr', 'admin')
})

// 如果没有权限，自动跳转
onMounted(() => {
  if (!hasPermission.value) {
    ElMessage.warning('您没有权限创建员工档案')
  }
})

// 表单引用
const employeeFormRef = ref()

const employeeForm = reactive({
  employeeId: '',
  name: '',
  idCard: '',
  phone: '',
  email: '',
  department: '',
  position: '',
  entryDate: '',  // 初始为空字符串
  departureDate: '',
  employmentStatus: '在职',
  notes: ''
})

const employeeRules = {
  employeeId: [
    { required: true, message: '请输入员工编号', trigger: 'blur' },
    { min: 3, max: 50, message: '长度在3到50个字符', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入员工姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在2到20个字符', trigger: 'blur' }
  ],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { pattern: /^\d{17}[\dXx]$/, message: '请输入正确的身份证号', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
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

// 加载状态
const submitting = ref(false)

//确保强制验证并正确组装数据
const handleSubmit = async () => {
  try {
    // 强制触发表单验证
    await employeeFormRef.value.validate()

    console.log('表单验证通过')
    console.log('表单数据:', JSON.stringify(employeeForm, null, 2))

    submitting.value = true

    // 正确构建提交数据
    const submitData = {
      employeeId: employeeForm.employeeId,
      name: employeeForm.name,
      idCard: employeeForm.idCard,
      phone: employeeForm.phone,
      email: employeeForm.email,
      department: employeeForm.department,
      position: employeeForm.position,
      entryDate: employeeForm.entryDate,
      departureDate: employeeForm.departureDate || null,
      employmentStatus: employeeForm.employmentStatus,
      notes: employeeForm.notes || ''
    }

    console.log('提交数据:', JSON.stringify(submitData, null, 2))

    const response = await createEmployeeProfile(submitData)

    if (response.success) {
      ElMessage.success('员工档案创建成功')
      resetForm()

      const result = await ElMessageBox.confirm(
          '员工档案创建成功！是否继续创建下一个档案？',
          '操作成功',
          {
            confirmButtonText: '继续创建',
            cancelButtonText: '查看列表',
            type: 'success'
          }
      )

      if (result === 'confirm') {
        resetForm()
      } else {
        router.push('/employees')
      }
    } else {
      ElMessage.error(response.message || '创建失败')
    }
  } catch (error) {
    console.error('提交失败:', error)

    if (error.message?.includes('HTTP error! status: 400')) {
      ElMessage.error('数据验证失败，请检查所有必填字段')
    } else {
      ElMessage.error('创建失败: ' + error.message)
    }
  } finally {
    submitting.value = false
  }
}

// 重置表单
const resetForm = () => {
  employeeFormRef.value?.clearValidate()
  employeeFormRef.value?.resetFields()
  employeeForm.employmentStatus = '在职'
  employeeForm.entryDate = ''  // 清空日期
  employeeForm.departureDate = ''
  employeeForm.notes = ''
  nextTick(() => {
    employeeFormRef.value?.clearValidate()
  })
}

// 返回上一页
const goBack = () => {
  router.back()
}
</script>

<style scoped>
.employee-create-container {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.permission-denied {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
}

.form-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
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