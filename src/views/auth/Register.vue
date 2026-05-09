<template>
  <div class="register-page">
    <div class="register-container">
      <!-- 品牌信息（与登录页风格一致） -->
      <section class="register-brand">
        <div class="brand-mark">TM</div>
        <h1 class="brand-title">跨组织人才管理系统</h1>
        <p class="brand-subtitle">创建新账户，完善信息</p>
      </section>

      <el-card class="register-card" shadow="never">
        <template #header>
          <div class="card-header">
            <div class="card-title">用户注册 </div>
            <div class="card-desc">按步骤填写信息</div>
          </div>
        </template>

        <el-steps class="steps" :active="activeStep" finish-status="success">
          <el-step title="账户信息" />
          <el-step title="企业信息" />
          <el-step title="个人资料" />
          <el-step title="完成注册" />
        </el-steps>

        <!-- 步骤1：账户信息 -->
        <div v-if="activeStep === 0">
          <el-form
              ref="accountFormRef"
              :model="accountForm"
              :rules="accountRules"
              label-position="top"
              @submit.prevent
          >
            <el-form-item label="用户名" prop="username">
              <el-input
                  v-model="accountForm.username"
                  placeholder="请输入用户名（4-20位字符）"
                  prefix-icon="User"
                  clearable
              />
            </el-form-item>

            <el-form-item label="密码" prop="password">
              <el-input
                  v-model="accountForm.password"
                  type="password"
                  placeholder="请输入密码（至少6位）"
                  prefix-icon="Lock"
                  show-password
                  clearable
              />
            </el-form-item>

            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                  v-model="accountForm.confirmPassword"
                  type="password"
                  placeholder="请再次输入密码"
                  prefix-icon="Lock"
                  show-password
                  clearable
              />
            </el-form-item>

            <div class="action-row">
              <el-button type="primary" @click="nextStep" class="primary-btn">下一步</el-button>
              <el-button @click="goBack">返回登录</el-button>
            </div>
          </el-form>
        </div>

        <!-- 步骤2：企业信息 -->
        <div v-if="activeStep === 1">
          <el-form
              ref="companyFormRef"
              :model="companyForm"
              :rules="companyRules"
              label-position="top"
              @submit.prevent
          >
            <el-form-item label="企业名称" prop="companyName">
              <el-input
                  v-model="companyForm.companyName"
                  placeholder="请输入企业全称"
                  prefix-icon="OfficeBuilding"
                  clearable
              />
            </el-form-item>

            <el-form-item label="社会信用代码" prop="unifiedSocialCredit">
              <el-input
                  v-model="companyForm.unifiedSocialCredit"
                  placeholder="请输入统一社会信用代码"
                  maxlength="18"
                  clearable
              />
            </el-form-item>

            <el-form-item label="所属行业" prop="industry">
              <el-select v-model="companyForm.industry" placeholder="请选择所属行业" style="width: 100%;">
                <el-option label="互联网/IT" value="互联网/IT" />
                <el-option label="金融" value="金融" />
                <el-option label="制造业" value="制造业" />
                <el-option label="教育" value="教育" />
                <el-option label="医疗" value="医疗" />
                <el-option label="零售" value="零售" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>

            <el-form-item label="企业规模" prop="scale">
              <el-select v-model="companyForm.scale" placeholder="请选择企业规模" style="width: 100%;">
                <el-option label="微型企业" value="微型" />
                <el-option label="小型企业" value="小型" />
                <el-option label="中小型企业" value="中小型" />
                <el-option label="大型企业" value="大型" />
              </el-select>
            </el-form-item>

            <el-form-item label="企业地址" prop="companyAddress">
              <el-input
                  v-model="companyForm.companyAddress"
                  placeholder="请输入详细的企业地址"
                  type="textarea"
                  :rows="3"
                  clearable
              />
            </el-form-item>

            <div class="action-row">
              <el-button @click="prevStep">上一步</el-button>
              <el-button type="primary" @click="nextStep" class="primary-btn">下一步</el-button>
            </div>
          </el-form>
        </div>

        <!-- 步骤3：个人资料 -->
        <div v-if="activeStep === 2">
          <el-form
              ref="personalFormRef"
              :model="personalForm"
              :rules="personalRules"
              label-position="top"
              @submit.prevent
          >
            <el-form-item label="真实姓名" prop="realName">
              <el-input
                  v-model="personalForm.realName"
                  placeholder="请输入真实姓名"
                  prefix-icon="UserFilled"
                  clearable
              />
            </el-form-item>

            <el-form-item label="邮箱" prop="email">
              <el-input
                  v-model="personalForm.email"
                  placeholder="请输入个人邮箱"
                  prefix-icon="Message"
                  clearable
              />
            </el-form-item>

            <el-form-item label="手机号" prop="phone">
              <el-input
                  v-model="personalForm.phone"
                  placeholder="请输入手机号"
                  prefix-icon="Iphone"
                  clearable
              />
            </el-form-item>

            <el-form-item label="部门" prop="department">
              <el-input v-model="personalForm.department" placeholder="请输入所在部门" clearable />
            </el-form-item>

            <el-form-item label="职位" prop="position">
              <el-input v-model="personalForm.position" placeholder="请输入职位" clearable />
            </el-form-item>

            <el-form-item label="角色" prop="role">
              <el-select v-model="personalForm.role" placeholder="请选择用户角色" style="width: 100%;">
                <el-option label="人力资源 (HR)" value="hr" />
                <el-option label="部门经理" value="department_manager" />
                <el-option label="普通员工" value="employee" />
              </el-select>
            </el-form-item>

            <div class="action-row">
              <el-button @click="prevStep">上一步</el-button>
              <el-button type="primary" @click="validateAndNext" class="primary-btn">下一步</el-button>
            </div>
          </el-form>
        </div>

        <!-- 步骤4：完成注册 -->
        <div v-if="activeStep === 3">
          <div class="success-container">
            <el-result
                icon="success"
                title="注册信息已提交"
            >
              <template #extra>
                <el-descriptions :column="2" border class="summary-info">
                  <el-descriptions-item label="用户名">{{ accountForm.username }}</el-descriptions-item>
                  <el-descriptions-item label="真实姓名">{{ personalForm.realName }}</el-descriptions-item>
                  <el-descriptions-item label="企业名称">{{ companyForm.companyName }}</el-descriptions-item>
                  <el-descriptions-item label="所属行业">{{ companyForm.industry }}</el-descriptions-item>
                  <el-descriptions-item label="部门">{{ personalForm.department }}</el-descriptions-item>
                  <el-descriptions-item label="角色">{{ getRoleName(personalForm.role) }}</el-descriptions-item>
                </el-descriptions>

                <div class="action-buttons">
                  <el-button type="primary" @click="goToLogin" class="primary-btn">返回登录</el-button>
                  <el-button @click="printInfo">打印注册信息</el-button>
                  <el-button @click="resetForm">重新注册</el-button>
                </div>
              </template>
            </el-result>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '@/api/auth'

const router = useRouter()

// 步骤控制
const activeStep = ref(0)

// 表单引用
const accountFormRef = ref()
const companyFormRef = ref()
const personalFormRef = ref()

// 表单数据
const accountForm = reactive({
  username: '',
  password: '',
  confirmPassword: ''
})

const companyForm = reactive({
  companyName: '',
  unifiedSocialCredit: '',
  industry: '',
  scale: '',
  companyAddress: ''
})

const personalForm = reactive({
  realName: '',
  email: '',
  phone: '',
  department: '',
  position: '',
  role: 'employee'
})

// 表单验证规则
const accountRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 4, max: 20, message: '用户名长度在4到20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (!/[A-Za-z]/.test(value) || !/\d/.test(value)) {
          callback(new Error('密码必须包含字母和数字'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== accountForm.password) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const companyRules = {
  companyName: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
  unifiedSocialCredit: [
    { required: true, message: '请输入社会信用代码', trigger: 'blur' },
    { len: 18, message: '社会信用代码为18位', trigger: 'blur' }
  ],
  industry: [{ required: true, message: '请选择所属行业', trigger: 'change' }],
  scale: [{ required: true, message: '请选择企业规模', trigger: 'change' }],
  companyAddress: [{ required: true, message: '请输入企业地址', trigger: 'blur' }]
}

const personalRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

// 获取角色名称
const getRoleName = (role) => {
  const roleMap = {
    hr: '人力资源',
    department_manager: '部门经理',
    employee: '普通员工',
    admin: '管理员'
  }
  return roleMap[role] || role
}

// 下一步
const nextStep = async () => {
  let isValid = false

  switch (activeStep.value) {
    case 0:
      try {
        await accountFormRef.value.validate()
        isValid = true
      } catch (error) {
        console.error('账户信息验证失败:', error)
      }
      break
    case 1:
      try {
        await companyFormRef.value.validate()
        isValid = true
      } catch (error) {
        console.error('企业信息验证失败:', error)
      }
      break
    case 2:
      try {
        await personalFormRef.value.validate()
        isValid = true
      } catch (error) {
        console.error('个人资料验证失败:', error)
      }
      break
  }

  if (isValid) {
    activeStep.value++

    // 如果是最后一步，提交注册
    if (activeStep.value === 3) {
      await submitRegistration()
    }
  }
}

// 上一步
const prevStep = () => {
  if (activeStep.value > 0) {
    activeStep.value--
  }
}

// 验证并下一步
const validateAndNext = () => {
  nextStep()
}

// 提交注册
const submitRegistration = async () => {
  try {
    // 合并所有表单数据
    const registrationData = {
      ...accountForm,
      ...companyForm,
      ...personalForm
    }

    // 移除确认密码字段
    delete registrationData.confirmPassword

    const response = await register(registrationData)

    if (response.success) {
      ElMessage.success('注册成功')
    } else {
      ElMessage.error(response.message || '注册失败')
      // 返回上一步修改
      activeStep.value = 2
    }
  } catch (error) {
    console.error('注册失败:', error)
    ElMessage.error('注册失败，请稍后重试')
    activeStep.value = 2
  }
}

// 返回登录
const goToLogin = () => {
  router.push('/login')
}

// 返回上一步
const goBack = () => {
  router.push('/login')
}

// 打印信息
const printInfo = () => {
  window.print()
}

// 重置表单
const resetForm = () => {
  activeStep.value = 0

  // 重置所有表单
  Object.keys(accountForm).forEach((key) => {
    accountForm[key] = ''
  })

  Object.keys(companyForm).forEach((key) => {
    companyForm[key] = ''
  })

  Object.keys(personalForm).forEach((key) => {
    personalForm[key] = key === 'role' ? 'employee' : ''
  })
}
</script>

<style scoped>
/* 页面整体：与登录页一致的明亮背景 */
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background-color: #f3f4f6;
}

/* 内容容器：限制宽度，垂直布局 */
.register-container {
  width: 100%;
  max-width: 760px;
  display: flex;
  flex-direction: column;
  gap: 22px;
}

/* 品牌区 */
.register-brand {
  text-align: center;
  color: #1f2937;
}

.brand-mark {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: grid;
  place-items: center;
  font-weight: 800;
  letter-spacing: 0.5px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: #fff;
  box-shadow: 0 10px 20px rgba(99, 102, 241, 0.25);
  margin: 0 auto 12px;
}

.brand-title {
  margin: 0 0 6px;
  font-size: 24px;
  font-weight: 700;
}

.brand-subtitle {
  margin: 0;
  color: #6b7280;
  font-size: 14px;
}

/* 卡片：更自然的阴影与边框 */
.register-card {
  border-radius: 16px;
  border: 1px solid #e5e7eb;
  background: #ffffff;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05), 0 2px 4px -2px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.card-header {
  padding: 4px 0;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #111827;
}

.card-desc {
  margin-top: 4px;
  font-size: 14px;
  color: #6b7280;
}

.steps {
  margin-bottom: 18px;
}

/* 操作按钮行 */
.action-row {
  display: flex;
  gap: 10px;
}

.primary-btn {
  min-width: 120px;
}

/* 成功页 */
.success-container {
  padding: 10px 0 0;
}

.summary-info {
  margin: 18px auto 0;
  max-width: 640px;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-top: 18px;
  flex-wrap: wrap;
}

/* Element Plus 适配 */
.register-card :deep(.el-card__header) {
  border-bottom: 1px solid #f3f4f6;
}

.register-card :deep(.el-form-item__label) {
  font-weight: 500;
  color: #374151;
  padding-bottom: 2px !important;
}

.register-card :deep(.el-input__wrapper),
.register-card :deep(.el-textarea__inner) {
  border-radius: 10px;
}

.register-card :deep(.el-input__wrapper) {
  background-color: #f9fafb;
  box-shadow: none;
}

.register-card :deep(.el-input__wrapper.is-focus) {
  background-color: #fff;
  border-color: #6366f1;
  box-shadow: 0 0 0 1px #6366f1;
}

@media (max-width: 768px) {
  .register-container {
    max-width: 420px;
  }

  .action-row {
    flex-direction: column;
  }

  .primary-btn {
    width: 100%;
  }

  .summary-info {
    font-size: 12px;
  }

  .action-buttons {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
