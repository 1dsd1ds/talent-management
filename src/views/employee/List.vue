<template>
  <div class="employee-list-container">
    <el-card>
      <template #header>
        <div class="table-header">
          <h2>员工档案管理</h2>
          <div class="header-actions">
            <el-button
                type="primary"
                @click="handleCreate"
                v-if="canCreateEmployee"
                v-permission="['hr', 'admin','department_manager']"
            >
              <el-icon><Plus /></el-icon>
              创建员工档案
            </el-button>
          </div>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
            v-model="searchQuery"
            placeholder="搜索员工姓名、编号或部门"
            clearable
            style="width: 300px; margin-right: 10px;"
            @clear="handleSearch"
            @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>

        <el-select
            v-model="filterStatus"
            placeholder="在职状态"
            clearable
            @change="handleSearch"
            v-if="canFilter"
        >
          <el-option label="在职" value="在职" />
          <el-option label="离职" value="离职" />
          <el-option label="试用期" value="试用期" />
        </el-select>

        <el-select
            v-model="filterDepartment"
            placeholder="部门筛选"
            clearable
            @change="handleSearch"
            style="margin-left: 10px;"
            v-if="canFilter"
        >
          <el-option
              v-for="dept in departments"
              :key="dept"
              :label="dept"
              :value="dept"
          />
        </el-select>

        <el-button type="primary" @click="handleSearch" style="margin-left: 10px;">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
      </div>

      <!-- 员工表格 -->
      <el-table
          :data="filteredEmployeeList"
          v-loading="loading"
          style="width: 100%; margin-top: 20px;"
          stripe
          @sort-change="handleSortChange"
      >
        <el-table-column prop="employeeId" label="员工编号" sortable width="120" />
        <el-table-column prop="name" label="姓名" sortable width="120" />
        <el-table-column prop="department" label="部门" width="120" />
        <el-table-column prop="position" label="职位" width="120" />
        <el-table-column prop="entryDate" label="入职日期" sortable width="120">
          <template #default="scope">
            {{ formatDate(scope.row.entryDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="employmentStatus" label="在职状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.employmentStatus)">
              {{ scope.row.employmentStatus }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" sortable width="150">
          <template #default="scope">
            {{ formatDate(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewDetail(scope.row)">
              查看
            </el-button>
            <el-button
                type="success"
                size="small"
                @click="viewEvaluations(scope.row)"
                v-permission="['hr', 'department_manager']"
            >
              评价
            </el-button>
            <el-button
                v-if="canEditEmployee(scope.row)"
                type="warning"
                size="small"
                @click="editEmployee(scope.row)"
            >
              编辑
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { getEmployeeProfiles } from '@/api/employee'
import {
  Search,
  Plus,
  Download
} from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()

// 搜索和筛选条件
const searchQuery = ref('')
const filterStatus = ref('')
const filterDepartment = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

// 数据
const employeeList = ref([])
const departments = ref([])
const loading = ref(false)

// 权限计算属性
const canCreateEmployee = computed(() => {
  return authStore.hasAnyRole('hr', 'admin')
})

//判断是否有编辑权限（HR或部门主管）
const canEditEmployee = (employee) => {
  const userRole = authStore.userRole
  const userDept = authStore.user?.department

  // HR可以编辑所有
  if (userRole === 'hr' || userRole === 'admin') {
    return true
  }

  // 部门主管只能编辑本部门且在职的员工
  if (userRole === 'department_manager') {
    return employee.department === userDept &&
        employee.employmentStatus !== '离职'
  }

  return false
}

const canFilter = computed(() => {
  return authStore.hasAnyRole('hr', 'admin', 'department_manager')
})

const isEmployee = computed(() => {
  return authStore.hasRole('employee')
})

// 过滤后的员工列表
const filteredEmployeeList = computed(() => {
  let filtered = employeeList.value

  // 如果是员工角色，只能看到自己的信息
  if (isEmployee.value) {
    filtered = filtered.filter(emp =>
        emp.name === authStore.userName ||
        emp.employeeId === authStore.user?.username
    )
  }

  // 搜索过滤
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    filtered = filtered.filter(emp =>
        emp.name?.toLowerCase().includes(query) ||
        emp.employeeId?.toLowerCase().includes(query) ||
        emp.department?.toLowerCase().includes(query)
    )
  }

  // 状态过滤
  if (filterStatus.value) {
    filtered = filtered.filter(emp => emp.employmentStatus === filterStatus.value)
  }

  // 部门过滤
  if (filterDepartment.value) {
    filtered = filtered.filter(emp => emp.department === filterDepartment.value)
  }

  // 分页
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value

  total.value = filtered.length
  return filtered.slice(start, end)
})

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
  }
  return typeMap[status] || 'info'
}

// 搜索员工
const handleSearch = () => {
  currentPage.value = 1
}

// 排序处理
const handleSortChange = ({ prop, order }) => {
  console.log('排序:', prop, order)
}

// 分页大小改变
const handleSizeChange = (size) => {
  pageSize.value = size
}

// 页码改变
const handleCurrentChange = (page) => {
  currentPage.value = page
}

// 加载员工数据
const loadEmployeeData = async () => {
  try {
    loading.value = true
    const response = await getEmployeeProfiles()

    if (response.success) {
      let employees = response.data || []
      if (isEmployee.value) {
        employees = employees.filter(emp =>
            emp.name === authStore.userName ||
            emp.createdBy?.id === authStore.user?.id
        )
      }

      employeeList.value = employees

      // 提取部门列表
      const deptSet = new Set()
      employeeList.value.forEach(emp => {
        if (emp.department) deptSet.add(emp.department)
      })
      departments.value = Array.from(deptSet)
    }
  } catch (error) {
    console.error('加载员工数据失败:', error)
    ElMessage.error('加载员工数据失败')
  } finally {
    loading.value = false
  }
}

// 创建员工
const handleCreate = () => {
  router.push('/employees/create')
}

// 查看详情
const viewDetail = (employee) => {
  router.push(`/employees/${employee.id}`)
}

// 查看评价
const viewEvaluations = (employee) => {
  router.push({
    path: '/evaluations/create',
    query: { employeeId: employee.id }
  })
}

// 编辑员工
const editEmployee = (employee) => {
  router.push(`/employees/${employee.id}/edit`)
}

onMounted(() => {
  loadEmployeeData()
})
</script>
<style scoped>
.employee-list-container {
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
  margin-bottom: 20px;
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
    margin-bottom: 10px;
    margin-left: 0 !important;
  }

  .header-actions {
    flex-wrap: wrap;
  }
}
</style>