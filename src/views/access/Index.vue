<template>
  <div class="access-container">
    <el-card>
      <template #header>
        <h2>跨组织人才档案访问</h2>
      </template>

      <div class="access-main">
        <!-- 访问令牌输入 -->
        <div class="token-input-section">
          <el-alert
              title="通过访问令牌查看员工档案"
              type="info"
              description="请输入其他公司分享的访问令牌，查看员工工作评价信息"
              show-icon
              style="margin-bottom: 20px;"
          />

          <el-form :model="tokenForm" label-width="100px">
            <el-form-item label="访问令牌" required>
              <el-input
                  v-model="tokenForm.token"
                  placeholder="请输入访问令牌"
                  clearable
                  style="width: 400px; margin-right: 10px;"
              />
              <el-button type="primary" @click="handleViewProfile" :loading="viewLoading">
                查看档案
              </el-button>
            </el-form-item>
          </el-form>

          <div class="token-help">
            <p><strong>使用说明：</strong></p>
            <ul>
              <li>访问令牌由其他公司HR或管理员生成并分享给您</li>
              <li>令牌通常有时间限制，请在有效期内使用</li>
              <li>访问记录会被记录，请合法合规使用</li>
            </ul>
          </div>
        </div>


        <!-- 访问结果 -->
        <div class="access-result" v-if="accessResult">
          <el-dialog
              v-model="resultDialogVisible"
              title="员工档案信息"
              width="80%"
              :before-close="handleDialogClose"
          >
            <div v-if="accessResult.success">
              <el-descriptions :column="2" border>
                <el-descriptions-item label="员工姓名">{{ accessResult.data.name }}</el-descriptions-item>
                <el-descriptions-item label="员工编号">{{ accessResult.data.employeeId }}</el-descriptions-item>
                <el-descriptions-item label="所属公司">{{ accessResult.data.companyName }}</el-descriptions-item>
                 <el-descriptions-item label="访问目的">{{ accessResult.data.accessPurpose }}</el-descriptions-item>
              </el-descriptions>

              <h4 style="margin-top: 20px; margin-bottom: 10px;">工作评价记录</h4>
              <el-table
                  :data="accessResult.data.evaluations"
                  style="width: 100%;"
                  v-if="accessResult.data.evaluations"
              >
                <el-table-column prop="evaluationPeriod" label="评价周期" width="120">
                  <template #default="scope">
                    {{ formatDate(scope.row.evaluationPeriod, true) }}
                  </template>
                </el-table-column>
                <el-table-column prop="evaluationType" label="评价类型" width="100" />
                <el-table-column prop="score" label="评分" width="100">
                  <template #default="scope">
                    <el-rate
                        v-model="scope.row.score"
                        :max="10"
                        disabled
                        show-score
                        text-color="#ff9900"
                        score-template="{value}"
                    />
                  </template>
                </el-table-column>
                <el-table-column prop="content" label="评价内容" />
                <el-table-column prop="hasMajorViolation" label="违纪情况" width="100">
                  <template #default="scope">
                    <el-tag v-if="scope.row.hasMajorViolation" type="danger">有</el-tag>
                    <el-tag v-else type="success">无</el-tag>
                  </template>
                </el-table-column>
              </el-table>
              <el-empty v-else description="暂无评价记录" />

              <div class="result-footer">
                <el-alert
                    title="隐私提示"
                    type="warning"
                    description="此信息仅用于招聘背调或合作评估，请遵守相关法律法规和隐私政策。"
                    show-icon
                    style="margin-top: 20px;"
                />
              </div>
            </div>
            <div v-else>
              <el-result
                  icon="error"
                  title="访问失败"
                  :sub-title="accessResult.message"
              >
                <template #extra>
                  <el-button type="primary" @click="retryAccess">重试</el-button>
                </template>
              </el-result>
            </div>
          </el-dialog>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { viewProfileByToken } from '@/api/access'

const authStore = useAuthStore()

// 表单数据
const tokenForm = reactive({
  token: ''
})

// 访问结果
const accessResult = ref(null)
const resultDialogVisible = ref(false)

// 访问历史
const accessHistory = ref([])

// 加载状态
const viewLoading = ref(false)


// 格式化日期
const formatDate = (dateString, monthOnly = false) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  if (monthOnly) {
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`
  }
  return date.toLocaleString()
}

// 查看档案
const handleViewProfile = async () => {
  if (!tokenForm.token.trim()) {
    ElMessage.warning('请输入访问令牌')
    return
  }

  try {
    viewLoading.value = true

    const token = authStore.token // 获取认证token

    const response = await viewProfileByToken(
        tokenForm.token,
        token
    )

    accessResult.value = response

    if (response.success) {
      // 添加到访问历史
      addToHistory(response.data)

      // 显示结果对话框
      resultDialogVisible.value = true
    } else {
      // 根据错误类型显示更具体的错误信息
      const errorMessage = getSpecificErrorMessage(response.message)
      ElMessage.error(errorMessage)
    }
  } catch (error) {
    console.error('访问失败:', error)
    const errorMessage = getSpecificErrorMessage(error.message || '访问失败')
    ElMessage.error(errorMessage)
  } finally {
    viewLoading.value = false
  }
}

// 根据错误消息返回更具体的错误信息
const getSpecificErrorMessage = (message) => {
  if (!message) {
    return '访问失败'
  }
  
  // 检查是否包含特定的错误关键词
  if (message.toLowerCase().includes('expired') || message.toLowerCase().includes('过期')) {
    return '访问令牌已过期，请联系请求方重新生成'
  } else if (message.toLowerCase().includes('used') || message.toLowerCase().includes('viewed') || message.toLowerCase().includes('已使用') || message.toLowerCase().includes('访问次数')) {
    return '访问令牌已被使用，每个令牌只能访问一次'
  } else if (message.toLowerCase().includes('invalid') || message.toLowerCase().includes('无效')) {
    return '无效的访问令牌，请检查令牌是否正确'
  } else if (message.toLowerCase().includes('not found') || message.toLowerCase().includes('不存在')) {
    return '未找到对应的访问令牌，请检查令牌是否正确'
  } else {
    return message
  }
}

// 添加到访问历史
const addToHistory = (data) => {
  // 这里可以实现将访问记录添加到历史的功能
  // 暂时留空，可根据需要实现
  console.log('添加访问记录到历史:', data)
}

// 加载访问历史
const loadAccessHistory = () => {
  // 这里可以实现从本地存储或服务器加载访问历史的功能
  // 暂时留空，可根据需要实现
  console.log('加载访问历史')
}

// 复用令牌
const reuseToken = (historyItem) => {
  tokenForm.token = historyItem.token
  handleViewProfile()
}

// 重试访问
const retryAccess = () => {
  handleViewProfile()
}

// 对话框关闭处理
const handleDialogClose = () => {
  resultDialogVisible.value = false
  tokenForm.token = '' // 清空令牌输入
}

onMounted(() => {
  loadAccessHistory()
})
</script>

<style scoped>
.access-container {
  padding: 20px;
}

.access-main {
  max-width: 1200px;
  margin: 0 auto;
}

.token-input-section {
  margin-bottom: 40px;
}

.token-help {
  margin-top: 20px;
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 4px;
  border-left: 4px solid #409EFF;
}

.token-help ul {
  margin: 10px 0;
  padding-left: 20px;
  color: #666;
}

.token-help li {
  margin-bottom: 5px;
  line-height: 1.5;
}

.access-history {
  margin-top: 40px;
}

.result-footer {
  margin-top: 20px;
}

@media (max-width: 768px) {
  .token-input-section .el-input {
    width: 100% !important;
    margin-bottom: 10px;
  }
}
</style>