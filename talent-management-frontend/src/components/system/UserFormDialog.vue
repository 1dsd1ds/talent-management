<template>
  <el-dialog
      :title="dialogTitle"
      :model-value="visible"
  width="600px"
  :close-on-click-modal="false"
  @update:modelValue="handleUpdateVisible"
  @close="handleClose"
  >
  <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
  >
    <el-form-item label="用户名" prop="username" required>
      <el-input
          v-model="formData.username"
          :disabled="mode === 'edit'"
          placeholder="请输入用户名"
      />
    </el-form-item>

    <el-form-item label="真实姓名" prop="realName">
      <el-input v-model="formData.realName" placeholder="请输入真实姓名" />
    </el-form-item>

    <el-form-item label="邮箱" prop="email">
      <el-input v-model="formData.email" placeholder="请输入邮箱" />
    </el-form-item>

    <el-form-item label="手机号" prop="phone">
      <el-input v-model="formData.phone" placeholder="请输入手机号" />
    </el-form-item>

    <el-form-item label="所属公司" prop="companyName" required>
      <el-input
          v-model="formData.companyName"
          placeholder="请输入公司名"
      />
    </el-form-item>

    <el-form-item label="部门" prop="department">
      <el-input v-model="formData.department" placeholder="请输入部门" />
    </el-form-item>

    <el-form-item label="职位" prop="position">
      <el-input v-model="formData.position" placeholder="请输入职位" />
    </el-form-item>

    <el-form-item label="用户角色" prop="role" required>
      <el-select v-model="formData.role" placeholder="请选择角色" style="width: 100%;">
        <el-option label="管理员" value="admin" />
        <el-option label="HR" value="hr" />
        <el-option label="部门经理" value="department_manager" />
        <el-option label="员工" value="employee" />
      </el-select>
    </el-form-item>

    <el-form-item label="用户状态" prop="status" required>
      <el-radio-group v-model="formData.status">
        <el-radio label="active">活跃</el-radio>
        <el-radio label="inactive">禁用</el-radio>
      </el-radio-group>
    </el-form-item>

    <!-- 仅在创建时显示密码输入 -->
    <template v-if="mode === 'create'">
      <el-form-item label="初始密码" prop="password" required>
        <el-input
            v-model="formData.password"
            type="password"
            placeholder="请输入初始密码"
            show-password
        />
        <el-button
            type="text"
            size="small"
            @click="generateRandomPassword"
            style="margin-top: 5px;"
        >
          生成随机密码
        </el-button>
      </el-form-item>
    </template>
  </el-form>

  <template #footer>
    <div class="dialog-footer">
      <el-button @click="handleCancel">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">
        {{ mode === 'create' ? '创建' : '保存' }}
      </el-button>
    </div>
  </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { createUser, updateUser } from '@/api/user'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  mode: {
    type: String,
    default: 'create' // 'create' or 'edit'
  },
  userData: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:visible', 'submit-success'])

const authStore = useAuthStore()
const formRef = ref(null)
const submitting = ref(false)

// 表单数据
const defaultForm = {
  username: '',
  realName: '',
  email: '',
  phone: '',
  companyName: authStore.user?.companyName || '',
  department: '',
  position: '',
  role: 'employee',
  status: 'active',
  password: ''
}

const formData = ref({ ...defaultForm })

// 表单验证规则
const formRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 50, message: '长度在3到50个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { max: 50, message: '长度不能超过50个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  companyName: [
    { required: true, message: '请输入公司名', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ],
  password: [
    { required: true, message: '请输入初始密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ]
}

// 对话框标题
const dialogTitle = computed(() => {
  return props.mode === 'create' ? '创建用户' : '编辑用户'
})

// 监听 visible 变化
watch(() => props.visible, (newVal) => {
  if (newVal) {
    if (props.mode === 'edit' && props.userData) {
      formData.value = {
        ...props.userData,
        password: '' // 编辑时不显示密码
      }
    } else {
      formData.value = {
        ...defaultForm,
        companyName: authStore.user?.companyName || ''
      }
    }
  }
})

// ✅ 新增：处理 visible 更新的方法
const handleUpdateVisible = (value) => {
  emit('update:visible', value)
}

// 生成随机密码
const generateRandomPassword = () => {
  const randomPassword = Math.random().toString(36).slice(-8) + 'A1!'
  formData.value.password = randomPassword
  ElMessage.info(`已生成随机密码：${randomPassword}`)
}

// 关闭对话框
const handleClose = () => {
  // 这里不需要 emit，因为 el-dialog 会自动触发 update:modelValue
  formRef.value?.resetFields()
}

// 取消
const handleCancel = () => {
  emit('update:visible', false)
}

// 提交表单
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitting.value = true

    let response
    if (props.mode === 'create') {
      // 创建用户
      response = await createUser(formData.value)
    } else {
      // 编辑用户（不包含密码）
      const { password, ...updateData } = formData.value
      response = await updateUser(props.userData.id, updateData)
    }

    if (response.success) {
      ElMessage.success(props.mode === 'create' ? '用户创建成功' : '用户更新成功')
      emit('submit-success')
      emit('update:visible', false) // ✅ 关闭对话框
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    console.error('提交失败:', error)
    if (error !== false) { // 不是验证错误
      ElMessage.error('操作失败')
    }
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>