<template>
  <div class="settings-container">
    <el-card>
      <template #header>
        <h2>系统设置</h2>
      </template>

      <div class="settings-content">
        <!-- 左侧导航 -->
        <div class="settings-nav">
          <el-menu
              :default-active="activeTab"
              class="settings-menu"
              @select="handleTabSelect"
          >
            <el-menu-item index="profile">
              <el-icon><UserFilled /></el-icon>
              个人资料
            </el-menu-item>
            <el-menu-item index="password">
              <el-icon><Lock /></el-icon>
              修改密码
            </el-menu-item>
          </el-menu>
        </div>

        <!-- 右侧内容 -->
        <div class="settings-main">
          <!-- 个人资料设置 -->
          <div v-if="activeTab === 'profile'" class="settings-tab">
            <h3 class="tab-title">个人资料设置</h3>

            <el-form
                ref="profileFormRef"
                :model="profileForm"
                :rules="profileRules"
                label-width="100px"
            >
              <el-form-item label="真实姓名" prop="realName">
                <el-input
                    v-model="profileForm.realName"
                    placeholder="请输入真实姓名"
                    style="width: 300px;"
                />
              </el-form-item>

              <el-form-item label="邮箱" prop="email">
                <el-input
                    v-model="profileForm.email"
                    placeholder="请输入邮箱"
                    style="width: 300px;"
                />
              </el-form-item>

              <el-form-item label="手机号" prop="phone">
                <el-input
                    v-model="profileForm.phone"
                    placeholder="请输入手机号"
                    style="width: 300px;"
                />
              </el-form-item>

              <el-form-item label="部门" prop="department">
                <el-input
                    v-model="profileForm.department"
                    placeholder="请输入部门"
                    style="width: 300px;"
                />
              </el-form-item>

              <el-form-item label="职位" prop="position">
                <el-input
                    v-model="profileForm.position"
                    placeholder="请输入职位"
                    style="width: 300px;"
                />
              </el-form-item>

              <el-form-item>
                <el-button type="primary" @click="updateProfile" :loading="profileSaving">
                  保存修改
                </el-button>
                <el-button @click="resetProfileForm">重置</el-button>
              </el-form-item>
            </el-form>
          </div>

          <!-- 修改密码 -->
          <div v-if="activeTab === 'password'" class="settings-tab">
            <h3 class="tab-title">修改密码</h3>

            <el-form
                ref="passwordFormRef"
                :model="passwordForm"
                :rules="passwordRules"
                label-width="120px"
            >
              <el-form-item label="原密码" prop="oldPassword">
                <el-input
                    v-model="passwordForm.oldPassword"
                    type="password"
                    placeholder="请输入原密码"
                    show-password
                    style="width: 300px;"
                />
              </el-form-item>

              <el-form-item label="新密码" prop="newPassword">
                <el-input
                    v-model="passwordForm.newPassword"
                    type="password"
                    placeholder="请输入新密码（至少6位）"
                    show-password
                    style="width: 300px;"
                />
                <div class="password-strength">
                  <el-progress
                      :percentage="passwordStrength.percentage"
                      :status="passwordStrength.status"
                      :show-text="false"
                      style="width: 300px; margin-top: 8px;"
                  />
                  <span class="strength-text">{{ passwordStrength.text }}</span>
                </div>
              </el-form-item>

              <el-form-item label="确认新密码" prop="confirmPassword">
                <el-input
                    v-model="passwordForm.confirmPassword"
                    type="password"
                    placeholder="请再次输入新密码"
                    show-password
                    style="width: 300px;"
                />
              </el-form-item>

              <el-form-item>
                <el-button type="primary" @click="updatePassword" :loading="passwordSaving">
                  修改密码
                </el-button>
                <el-button @click="resetPasswordForm">重置</el-button>
              </el-form-item>
            </el-form>

            <div class="password-tips">
              <h4>密码安全建议：</h4>
              <ul>
                <li>密码长度至少6位</li>
                <li>包含字母和数字的组合</li>
                <li>避免使用生日、电话号码等简单密码</li>
                <li>定期更换密码以提高安全性</li>
              </ul>
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { getUserInfo, updateUserInfo, updateUserConfig } from '@/api/user'
import {
  UserFilled,
  Lock,
  Bell,
  View,
  Brush,
  Key,
  Check
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

// 活动标签页
const activeTab = ref('profile')

// 表单引用
const profileFormRef = ref()
const passwordFormRef = ref()

// 表单数据
const profileForm = reactive({
  realName: '',
  email: '',
  phone: '',
  department: '',
  position: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const notificationForm = reactive({
  system: true,
  evaluation: true,
  appeal: true,
  access: true,
  email: true,
  sms: false
})

const privacyForm = reactive({
  showProfile: true,
  showEvaluations: true,
  allowCrossAccess: true,
  showContact: false
})

const appearanceForm = reactive({
  theme: 'light',
  primaryColor: 'blue',
  language: 'zh-CN',
  fontSize: 14,
  layout: 'default'
})

const securityForm = reactive({
  twoFactorAuth: false,
  autoLogout: '60'
})

// 主题颜色选项
const themeColors = [
  { value: 'blue', color: '#409EFF', name: '蓝色' },
  { value: 'green', color: '#67C23A', name: '绿色' },
  { value: 'orange', color: '#E6A23C', name: '橙色' },
  { value: 'red', color: '#F56C6C', name: '红色' },
  { value: 'purple', color: '#8A2BE2', name: '紫色' }
]

// 密码强度计算
const passwordStrength = computed(() => {
  const password = passwordForm.newPassword
  if (!password) return { percentage: 0, status: null, text: '未输入' }

  let strength = 0
  let text = '弱'
  let status = 'exception'

  if (password.length >= 6) strength += 25
  if (password.length >= 8) strength += 25
  if (/[A-Z]/.test(password) && /[a-z]/.test(password)) strength += 25
  if (/[0-9]/.test(password) && /[^A-Za-z0-9]/.test(password)) strength += 25

  if (strength >= 75) {
    text = '强'
    status = 'success'
  } else if (strength >= 50) {
    text = '中'
    status = 'warning'
  }

  return { percentage: strength, status, text }
})

// 表单验证规则
const profileRules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value && !/(?=.*[a-zA-Z])(?=.*\d)/.test(value)) {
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
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 加载状态
const profileSaving = ref(false)
const passwordSaving = ref(false)
const notificationSaving = ref(false)
const privacySaving = ref(false)
const appearanceSaving = ref(false)
const securitySaving = ref(false)

// 加载用户信息
const loadUserInfo = async () => {
  try {
    const response = await getUserInfo()
    if (response.success && response.data) {
      const userData = response.data

      // 填充个人资料表单
      profileForm.realName = userData.realName || ''
      profileForm.email = userData.email || ''
      profileForm.phone = userData.phone || ''
      profileForm.department = userData.department || ''
      profileForm.position = userData.position || ''

      // 加载用户配置
      loadUserConfig()
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

// 加载用户配置
const loadUserConfig = async () => {
  try {
    // 这里应该调用API获取用户配置
    const config = {
      notifications: notificationForm,
      privacy: privacyForm,
      appearance: appearanceForm,
      security: securityForm
    }

    // 应用配置
    Object.assign(notificationForm, config.notifications || {})
    Object.assign(privacyForm, config.privacy || {})
    Object.assign(appearanceForm, config.appearance || {})
    Object.assign(securityForm, config.security || {})
  } catch (error) {
    console.error('加载用户配置失败:', error)
  }
}

// 标签页切换
const handleTabSelect = (index) => {
  activeTab.value = index
  router.push({ query: { tab: index } })
}

// 从路由参数设置活动标签页
const setActiveTabFromRoute = () => {
  const tab = route.query.tab
  if (tab && ['profile', 'password', 'notifications', 'privacy', 'appearance', 'security'].includes(tab)) {
    activeTab.value = tab
  }
}

// 更新个人资料
const updateProfile = async () => {
  try {
    await profileFormRef.value.validate()

    profileSaving.value = true

    const response = await updateUserInfo(profileForm)

    if (response.success) {
      ElMessage.success('个人资料更新成功')
      // 更新store中的用户信息
      authStore.user = { ...authStore.user, ...profileForm }
    } else {
      ElMessage.error(response.message || '更新失败')
    }
  } catch (error) {
    console.error('更新个人资料失败:', error)
  } finally {
    profileSaving.value = false
  }
}

// 重置个人资料表单
const resetProfileForm = () => {
  profileFormRef.value?.resetFields()
  loadUserInfo()
}

// 更新密码
const updatePassword = async () => {
  try {
    await passwordFormRef.value.validate()

    passwordSaving.value = true

    const data = {
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    }
    const response = await updateUserInfo(data)

    if (response.success) {
      ElMessage.success('密码修改成功')
      resetPasswordForm()
    } else {
      ElMessage.error(response.message || '密码修改失败')
    }
  } catch (error) {
    console.error('修改密码失败:', error)
  } finally {
    passwordSaving.value = false
  }
}

// 重置密码表单
const resetPasswordForm = () => {
  passwordFormRef.value?.resetFields()
}


// 监听路由变化
watch(() => route.query.tab, (newTab) => {
  if (newTab && ['profile', 'password'].includes(newTab)) {
    activeTab.value = newTab
  }
})

onMounted(() => {
  setActiveTabFromRoute()
  loadUserInfo()
})
</script>

<style scoped>
.settings-container {
  padding: 20px;
}

.settings-content {
  display: flex;
  min-height: 600px;
}

.settings-nav {
  width: 200px;
  border-right: 1px solid #e6e6e6;
  margin-right: 30px;
}

.settings-menu {
  border: none;
}

.settings-main {
  flex: 1;
  min-width: 0;
}

.settings-tab {
  padding: 20px;
}

.tab-title {
  margin-bottom: 30px;
  padding-bottom: 10px;
  border-bottom: 1px solid #e6e6e6;
  color: #333;
}

.password-strength {
  display: flex;
  align-items: center;
  gap: 10px;
}

.strength-text {
  font-size: 12px;
  color: #666;
}

.password-tips {
  margin-top: 30px;
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 4px;
  border-left: 4px solid #409EFF;
}

.password-tips h4 {
  margin-top: 0;
  color: #333;
}

.password-tips ul {
  margin: 10px 0 0 0;
  padding-left: 20px;
  color: #666;
}

.password-tips li {
  margin-bottom: 5px;
}

.color-item .el-icon {
  color: white;
  font-size: 16px;
}

@media (max-width: 768px) {
  .settings-content {
    flex-direction: column;
  }

  .settings-nav {
    width: 100%;
    margin-right: 0;
    margin-bottom: 20px;
    border-right: none;
    border-bottom: 1px solid #e6e6e6;
  }

  .settings-menu {
    display: flex;
    overflow-x: auto;
  }

  .settings-menu .el-menu-item {
    white-space: nowrap;
  }
}
</style>