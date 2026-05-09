<template>
  <div class="profile-container">
    <el-card>
      <template #header>
        <h2>个人资料</h2>
      </template>

      <div class="profile-content">
        <!-- 基本信息 -->
        <div class="basic-info">
          <el-row :gutter="20">
            <el-col :xs="24" :md="6">
              <div class="avatar-section">
                <div class="avatar-wrapper">
                  <el-avatar :size="120" :src="userInfo.avatarUrl || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'">
                    {{ userInfo.realName?.charAt(0) || userInfo.username?.charAt(0) || 'U' }}
                  </el-avatar>
                  <el-upload
                      class="avatar-upload"
                      action="#"
                      :show-file-list="false"
                      :before-upload="beforeAvatarUpload"
                      :http-request="handleAvatarUpload"
                  >
                  </el-upload>
                </div>
              </div>
            </el-col>

            <el-col :xs="24" :md="18">
              <el-descriptions :column="2" border>
                <el-descriptions-item label="用户名">
                  <span class="info-value">{{ userInfo.username || '-' }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="真实姓名">
                  <span class="info-value">{{ userInfo.realName || '-' }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="邮箱">
                  <span class="info-value">{{ userInfo.email || '-' }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="手机号">
                  <span class="info-value">{{ userInfo.phone || '-' }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="角色">
                  <el-tag :type="getRoleTagType(userInfo.role)">
                    {{ getRoleName(userInfo.role) }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="状态">
                  <el-tag :type="userInfo.status === 'active' ? 'success' : 'danger'">
                    {{ userInfo.status === 'active' ? '活跃' : '已注销' }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="所属公司">
                  <span class="info-value">{{ userInfo.companyName || '-' }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="部门">
                  <span class="info-value">{{ userInfo.department || '-' }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="职位">
                  <span class="info-value">{{ userInfo.position || '-' }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="最后登录">
                  <span class="info-value">{{ formatDate(userInfo.lastLoginAt) }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="注册时间">
                  <span class="info-value">{{ formatDate(userInfo.createdAt) }}</span>
                </el-descriptions-item>
              </el-descriptions>
            </el-col>
          </el-row>
        </div>

        <!-- 企业信息 -->
        <el-divider>
          <el-icon><OfficeBuilding /></el-icon>
          企业信息
        </el-divider>

        <div class="company-info">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="企业名称">
              <span class="info-value">{{ userInfo.companyInfo?.name || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="社会信用代码">
              <span class="info-value">{{ userInfo.companyInfo?.unifiedSocialCredit || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="所属行业">
              <span class="info-value">{{ userInfo.companyInfo?.industry || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="联系人">
              <span class="info-value">{{ userInfo.companyInfo?.contactPerson || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="联系电话">
              <span class="info-value">{{ userInfo.companyInfo?.contactPhone || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="企业邮箱">
              <span class="info-value">{{ userInfo.companyInfo?.email || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="企业地址" :span="2">
              <span class="info-value">{{ userInfo.companyInfo?.address || '-' }}</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 操作按钮 -->
        <div class="action-buttons">
          <el-button type="primary" @click="goToEdit">
            <el-icon><Edit /></el-icon>
            编辑资料
          </el-button>
          <el-button @click="goToSettings">
            <el-icon><Setting /></el-icon>
            系统设置
          </el-button>
          <el-button @click="goToChangePassword">
            <el-icon><Lock /></el-icon>
            修改密码
          </el-button>
          <el-button v-if="canDeactivate" type="danger" @click="showDeactivateDialog">
            <el-icon><Delete /></el-icon>
            注销账号
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 注销账号对话框 -->
    <el-dialog
        v-model="deactivateDialogVisible"
        title="注销账号确认"
        width="500px"
    >
      <div class="deactivate-dialog">
        <el-alert
            title="警告"
            type="warning"
            description="账号注销后，您的个人资料将被停用，无法再登录系统。此操作不可逆，请谨慎操作！"
            show-icon
            style="margin-bottom: 20px;"
        />

        <el-form :model="deactivateForm" label-width="100px">
          <el-form-item label="注销原因" prop="reason">
            <el-select
                v-model="deactivateForm.reason"
                placeholder="请选择注销原因"
                style="width: 100%;"
            >
              <el-option label="不再需要此服务" value="no_need" />
              <el-option label="更换公司" value="change_company" />
              <el-option label="个人原因" value="personal_reason" />
              <el-option label="其他" value="other" />
            </el-select>
          </el-form-item>

          <el-form-item label="备注" prop="notes" v-if="deactivateForm.reason">
            <el-input
                v-model="deactivateForm.notes"
                type="textarea"
                :rows="3"
                placeholder="请输入注销备注（选填）"
            />
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="deactivateDialogVisible = false">取消</el-button>
          <el-button type="danger" @click="handleDeactivate" :loading="deactivating">
            确认注销
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { getUserInfo, deactivateAccount, uploadAvatar } from '@/api/user'
import {
  Camera,
  Edit,
  Setting,
  Lock,
  Delete,
  OfficeBuilding
} from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()

// 用户信息
const userInfo = ref({})
const loading = ref(false)

// 注销账号相关
const deactivateDialogVisible = ref(false)
const deactivating = ref(false)
const deactivateForm = reactive({
  reason: '',
  notes: ''
})

// 权限判断
const canDeactivate = computed(() => {
  return userInfo.value.role !== 'admin' && userInfo.value.status === 'active'
})

// 加载用户信息
const loadUserInfo = async () => {
  try {
    loading.value = true
    const response = await getUserInfo()
    if (response.success) {
      userInfo.value = response.data || {}
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
    ElMessage.error('加载用户信息失败')
  } finally {
    loading.value = false
  }
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '-'
  return new Date(dateString).toLocaleString()
}

// 获取角色名称
const getRoleName = (role) => {
  const roleMap = {
    'hr': '人力资源',
    'department_manager': '部门经理',
    'employee': '普通员工',
    'admin': '管理员'
  }
  return roleMap[role] || role
}

// 获取角色标签类型
const getRoleTagType = (role) => {
  const typeMap = {
    'hr': 'warning',
    'department_manager': 'success',
    'employee': 'info',
    'admin': 'danger'
  }
  return typeMap[role] || 'info'
}

// 头像上传前的验证
const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }

  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }

  return true
}

// 处理头像上传
const handleAvatarUpload = async ({ file }) => {
  try {
    // 在实际项目中，这里应该上传文件到服务器
    // 现在使用模拟数据
    const avatarUrl = URL.createObjectURL(file)

    // 调用API更新头像
    const response = await uploadAvatar(avatarUrl)

    if (response.success) {
      ElMessage.success('头像更新成功')
      userInfo.value.avatarUrl = response.data?.avatarUrl || avatarUrl
    } else {
      ElMessage.error(response.message || '头像更新失败')
    }
  } catch (error) {
    console.error('头像上传失败:', error)
    ElMessage.error('头像上传失败')
  }
}

// 导航函数
const goToEdit = () => {
  router.push('/settings?tab=profile')
}

const goToSettings = () => {
  router.push('/settings')
}

const goToChangePassword = () => {
  router.push('/settings?tab=password')
}

// 显示注销对话框
const showDeactivateDialog = () => {
  if (userInfo.value.role === 'admin') {
    ElMessage.warning('管理员账号不能注销')
    return
  }

  deactivateDialogVisible.value = true
}

// 处理账号注销
const handleDeactivate = async () => {
  if (!deactivateForm.reason) {
    ElMessage.warning('请选择注销原因')
    return
  }

  try {
    deactivating.value = true

    await ElMessageBox.confirm(
        '确定要注销账号吗？此操作不可恢复！',
        '警告',
        {
          confirmButtonText: '确定注销',
          cancelButtonText: '取消',
          type: 'warning',
          confirmButtonClass: 'el-button--danger'
        }
    )

    const response = await deactivateAccount({
      reason: deactivateForm.reason,
      notes: deactivateForm.notes
    })

    if (response.success) {
      ElMessage.success('账号注销成功')

      // 清除认证信息并跳转到登录页
      authStore.logout()
      router.push('/login')
    } else {
      ElMessage.error(response.message || '账号注销失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('账号注销失败:', error)
      ElMessage.error('账号注销失败')
    }
  } finally {
    deactivating.value = false
    deactivateDialogVisible.value = false
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-container {
  padding: 20px;
}

.profile-content {
  max-width: 1200px;
  margin: 0 auto;
}

.basic-info {
  margin-bottom: 30px;
}

.avatar-section {
  display: flex;
  justify-content: center;
  align-items: center;
}

.avatar-wrapper {
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.avatar-upload {
  margin-top: 10px;
}

.info-value {
  font-weight: 500;
  color: #333;
}

.company-info {
  margin-bottom: 30px;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
  flex-wrap: wrap;
}

.deactivate-dialog {
  padding: 10px 0;
}

@media (max-width: 768px) {
  .action-buttons {
    flex-direction: column;
    gap: 10px;
  }

  .action-buttons .el-button {
    width: 100%;
  }

  .avatar-wrapper {
    margin-bottom: 20px;
  }
}
</style>