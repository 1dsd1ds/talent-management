<template>
  <div class="user-management-container">
    <el-card>
      <template #header>
        <div class="table-header">
          <h2>用户管理</h2>
          <div class="header-actions">
            <el-button type="primary" @click="handleCreate">
              <el-icon><Plus /></el-icon>
              创建用户
            </el-button>
            <el-button @click="handleRefresh">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
            v-model="searchForm.username"
            placeholder="搜索用户名"
            clearable
            style="width: 200px; margin-right: 10px;"
            @clear="handleSearch"
            @keyup.enter="handleSearch"
        />
        <el-input
            v-model="searchForm.realName"
            placeholder="搜索真实姓名"
            clearable
            style="width: 200px; margin-right: 10px;"
            @clear="handleSearch"
            @keyup.enter="handleSearch"
        />
        <el-select
            v-model="searchForm.role"
            placeholder="选择角色"
            clearable
            style="width: 150px; margin-right: 10px;"
            @change="handleSearch"
        >
          <el-option label="管理员" value="admin" />
          <el-option label="HR" value="hr" />
          <el-option label="部门经理" value="department_manager" />
          <el-option label="员工" value="employee" />
        </el-select>
        <el-select
            v-model="searchForm.status"
            placeholder="选择状态"
            clearable
            style="width: 150px; margin-right: 10px;"
            @change="handleSearch"
        >
          <el-option label="活跃" value="active" />
          <el-option label="禁用" value="inactive" />
        </el-select>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <!-- 用户表格 -->
      <el-table
          :data="userList"
          v-loading="loading"
          style="width: 100%; margin-top: 20px;"
          stripe
          border
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="真实姓名" width="120">
          <template #default="scope">
            {{ scope.row.realName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column prop="phone" label="手机号" width="120">
          <template #default="scope">
            {{ scope.row.phone || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="role" label="角色" width="120">
          <template #default="scope">
            <el-tag :type="getRoleTagType(scope.row.role)">
              {{ getRoleDisplayName(scope.row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="companyName" label="所属公司" min-width="180" />
        <el-table-column prop="department" label="部门" width="120">
          <template #default="scope">
            {{ scope.row.department || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'active' ? 'success' : 'danger'" size="small">
              {{ scope.row.status === 'active' ? '活跃' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="scope">
            <el-button type="text" @click="handleEdit(scope.row)">
              编辑
            </el-button>
            <el-button
                type="text"
                @click="handleResetPassword(scope.row)"
                v-if="scope.row.status === 'active'"
            >
              重置密码
            </el-button>
            <el-button
                type="text"
                style="color: #f56c6c;"
                @click="handleDelete(scope.row)"
                v-if="scope.row.id !== currentUserId"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
            v-model:current-page="pagination.page"
            v-model:page-size="pagination.size"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="pagination.total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 创建/编辑用户对话框 -->
    <UserFormDialog
        v-model:visible="dialogVisible"
        :mode="dialogMode"
        :user-data="currentUserData"
        @submit-success="handleSubmitSuccess"
    />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import {
  getUserList,
  createUser,
  updateUser,
  deleteUser,
  resetUserPassword
} from '@/api/user'
import UserFormDialog from '@/components/system/UserFormDialog.vue'
import {
  Plus,
  Refresh,
  Search
} from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()

// 数据
const loading = ref(false)
const userList = ref([])
const currentUserId = computed(() => authStore.user?.id)

// 搜索表单
const searchForm = reactive({
  username: '',
  realName: '',
  role: '',
  status: ''
})

// 分页
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 对话框
const dialogVisible = ref(false)
const dialogMode = ref('create')
const currentUserData = ref(null)

// 获取用户列表
const loadUserList = async () => {
  try {
    loading.value = true

    const params = {
      page: pagination.page - 1,
      size: pagination.size,
      ...searchForm
    }

    // 移除空值参数
    Object.keys(params).forEach(key => {
      if (!params[key] && params[key] !== 0) delete params[key]
    })

    const response = await getUserList(params)

    if (response.success) {
      userList.value = response.data?.list || []
      pagination.total = response.data?.total || 0
    } else {
      ElMessage.error(response.message || '获取用户列表失败')
      userList.value = []
      pagination.total = 0
    }
  } catch (error) {
    console.error('加载用户列表失败:', error)
    ElMessage.error('加载用户列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadUserList()
}

// 重置搜索
const handleReset = () => {
  searchForm.username = ''
  searchForm.realName = ''
  searchForm.role = ''
  searchForm.status = ''
  pagination.page = 1
  loadUserList()
}

// 刷新
const handleRefresh = () => {
  loadUserList()
  ElMessage.success('已刷新')
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.size = size
  loadUserList()
}

// 页码改变
const handleCurrentChange = (page) => {
  pagination.page = page
  loadUserList()
}

// 创建用户
const handleCreate = () => {
  dialogMode.value = 'create'
  currentUserData.value = null
  dialogVisible.value = true
}

// 编辑用户
const handleEdit = (user) => {
  dialogMode.value = 'edit'
  currentUserData.value = { ...user }
  dialogVisible.value = true
}

// 重置密码
const handleResetPassword = async (user) => {
  try {
    await ElMessageBox.confirm(
        `确定要重置用户 "${user.username}" 的密码吗？`,
        '警告',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    // 生成随机密码
    const randomPassword = Math.random().toString(36).slice(-8)

    const response = await resetUserPassword(user.id, randomPassword)

    if (response.success) {
      ElMessage.success(`密码重置成功！新密码：${randomPassword}`)
      ElMessageBox.alert(
          `用户 "${user.username}" 的新密码已生成：\n\n${randomPassword}\n\n请妥善保管并告知用户！`,
          '新密码',
          {
            confirmButtonText: '我知道了',
            type: 'success'
          }
      )
    } else {
      ElMessage.error(response.message || '重置密码失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('重置密码失败:', error)
      ElMessage.error('重置密码失败')
    }
  }
}

// 删除用户
const handleDelete = async (user) => {
  try {
    await ElMessageBox.confirm(
        `确定要删除用户 "${user.username}" 吗？此操作不可恢复！`,
        '危险操作',
        {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'error'
        }
    )

    const response = await deleteUser(user.id)

    if (response.success) {
      ElMessage.success('用户删除成功')
      loadUserList()
    } else {
      ElMessage.error(response.message || '删除用户失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除用户失败:', error)
      ElMessage.error('删除用户失败')
    }
  }
}

// 对话框提交成功
const handleSubmitSuccess = () => {
  dialogVisible.value = false
  loadUserList()
  ElMessage.success(dialogMode.value === 'create' ? '用户创建成功' : '用户更新成功')
}

// 工具函数
const formatDate = (dateString) => {
  if (!dateString) return '-'
  return new Date(dateString).toLocaleString('zh-CN')
}

const getRoleDisplayName = (role) => {
  const roleMap = {
    'admin': '管理员',
    'hr': 'HR',
    'department_manager': '部门经理',
    'employee': '员工'
  }
  return roleMap[role] || role
}

const getRoleTagType = (role) => {
  const typeMap = {
    'admin': 'danger',
    'hr': 'warning',
    'department_manager': 'info',
    'employee': 'success'
  }
  return typeMap[role] || 'info'
}

// 初始化加载
onMounted(() => {
  loadUserList()
})
</script>

<style scoped>
.user-management-container {
  padding: 20px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.search-bar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

@media (max-width: 768px) {
  .search-bar {
    flex-direction: column;
    align-items: stretch;
  }

  .search-bar > * {
    width: 100% !important;
  }

  .table-header {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }
}
</style>