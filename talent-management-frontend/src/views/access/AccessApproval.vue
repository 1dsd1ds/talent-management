<template>
  <div class="approval-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>跨组织访问审批</h2>
          <el-tag type="info">仅目标公司hr可操作</el-tag>
        </div>
      </template>

      <!-- 待审批列表 -->
      <el-table
          v-loading="loading"
          :data="pendingRequests"
          style="width: 100%"
          border
          stripe
      >
        <el-table-column prop="requestingCompanyName" label="请求公司名称" min-width="150" />
        <el-table-column prop="targetEmployeeName" label="目标员工姓名" width="120" />
        <el-table-column prop="targetEmployeeId" label="员工编号" width="120" />
        <el-table-column prop="accessPurpose" label="访问目的" width="120">
          <template #default="scope">
            <el-tag size="small" type="primary">
              {{ formatPurpose(scope.row.accessPurpose) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="jobPosition" label="招聘岗位" min-width="120" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="申请时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column prop="createdBy" label="申请人" width="120" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button
                type="success"
                size="small"
                @click="openApprovalDialog(scope.row, true)"
            >
              批准
            </el-button>
            <el-button
                type="danger"
                size="small"
                @click="openApprovalDialog(scope.row, false)"
            >
              拒绝
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <el-empty
          v-if="!loading && pendingRequests.length === 0"
          description="暂无待审批的访问申请"
      />
    </el-card>

    <!-- 审批对话框 -->
    <el-dialog
        v-model="dialogVisible"
        :title="`${isApproval ? '批准' : '拒绝'}访问申请`"
        width="500px"
        :close-on-click-modal="false"
    >
      <el-form :model="approvalForm" label-width="80px">
        <el-form-item label="请求公司">
          <el-input :value="currentRequest?.requestingCompanyName" readonly />
        </el-form-item>
        <el-form-item label="目标员工">
          <el-input :value="`${currentRequest?.targetEmployeeName} (${currentRequest?.targetEmployeeId})`" readonly />
        </el-form-item>
        <el-form-item label="访问目的">
          <el-input :value="formatPurpose(currentRequest?.accessPurpose)" readonly />
        </el-form-item>
        <el-form-item label="审批备注">
          <el-input
              v-model="approvalForm.notes"
              type="textarea"
              :rows="3"
              placeholder="请输入审批备注（可选）"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button
            :type="isApproval ? 'success' : 'danger'"
            :loading="submitting"
            @click="handleApprove"
        >
          {{ isApproval ? '批准' : '拒绝' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 令牌展示对话框 -->
    <el-dialog
        v-model="tokenDialogVisible"
        title="访问令牌生成成功"
        width="600px"
        :close-on-click-modal="false"
    >
      <el-result icon="success" title="申请已批准">
        <template #sub-title>
          <p>访问令牌已生成，请复制并安全分享给请求方</p>
        </template>
        <template #extra>
          <div class="token-display">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="访问令牌">
                <div class="token-box">
                  <span class="token-text">{{ accessToken }}</span>
                  <el-button
                      type="primary"
                      size="small"
                      @click="copyToken"
                  >
                    复制
                  </el-button>
                </div>
              </el-descriptions-item>
              <el-descriptions-item label="有效期限">
                {{ formatDate(tokenExpiresAt) }}
              </el-descriptions-item>
              <el-descriptions-item label="访问限制">
                仅可查看 {{ currentRequest?.targetEmployeeName }} 的工作评价信息
              </el-descriptions-item>
            </el-descriptions>

            <el-alert
                title="安全提示：访问令牌应在7天内使用，请通过安全渠道分享给请求方，避免泄露。"
                type="warning"
                :closable="false"
                show-icon
                style="margin-top: 20px;"
            />
          </div>
        </template>
      </el-result>

      <template #footer>
        <el-button type="primary" @click="tokenDialogVisible = false">
          关闭
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getPendingAccessRequests,
  approveAccess
} from '@/api/access'

const loading = ref(false)
const submitting = ref(false)
const pendingRequests = ref([])
const dialogVisible = ref(false)
const tokenDialogVisible = ref(false)
const isApproval = ref(true)
const currentRequest = ref(null)
const accessToken = ref('')
const tokenExpiresAt = ref('')

const approvalForm = ref({
  notes: ''
})


// 格式化访问目的
const formatPurpose = (purpose) => {
  const purposeMap = {
    'RECRUITMENT': '招聘背调',
    'PARTNERSHIP': '合作评估',
    'OTHER': '其他'
  }
  return purposeMap[purpose] || purpose || '-'
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN')
}

// 打开审批对话框
const openApprovalDialog = (request, approve) => {
  currentRequest.value = request
  isApproval.value = approve
  approvalForm.value.notes = ''
  dialogVisible.value = true
}

// 处理审批
const handleApprove = async () => {
  if (!currentRequest.value) return

  submitting.value = true
  try {
    const result = await approveAccess(
        currentRequest.value.id,
        isApproval.value,
        approvalForm.value.notes
    )

    if (result.success) {
      ElMessage.success(isApproval.value ? '申请已批准' : '申请已拒绝')
      dialogVisible.value = false

      // 如果批准成功，显示访问令牌
      if (isApproval.value && result.data?.accessToken) {
        accessToken.value = result.data.accessToken
        tokenExpiresAt.value = result.data.tokenExpiresAt
        tokenDialogVisible.value = true
      }

      // 刷新列表
      loadPendingRequests()
    } else {
      ElMessage.error(result.message || '操作失败')
    }
  } catch (error) {
    console.error('审批失败:', error)
    ElMessage.error('审批失败，请重试')
  } finally {
    submitting.value = false
  }
}

// 复制令牌
const copyToken = async () => {
  try {
    await navigator.clipboard.writeText(accessToken.value)
    ElMessage.success('令牌已复制到剪贴板')
  } catch (error) {
    // 降级方案
    const textArea = document.createElement('textarea')
    textArea.value = accessToken.value
    document.body.appendChild(textArea)
    textArea.select()
    document.execCommand('copy')
    document.body.removeChild(textArea)
    ElMessage.success('令牌已复制到剪贴板')
  }
}

// 加载待审批列表
const loadPendingRequests = async () => {
  loading.value = true
  try {
    const result = await getPendingAccessRequests()
    if (result.success) {
      pendingRequests.value = result.data || []
    } else {
      ElMessage.error(result.message || '加载失败')
    }
  } catch (error) {
    console.error('加载待审批列表失败:', error)
    ElMessage.error('加载失败，请重试')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadPendingRequests()
})
</script>

<style scoped>
.approval-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.token-display {
  padding: 20px 0;
}

.token-box {
  display: flex;
  align-items: center;
  gap: 10px;
}

.token-text {
  font-family: monospace;
  font-size: 16px;
  color: #409EFF;
  background-color: #f4f4f5;
  padding: 8px 12px;
  border-radius: 4px;
  flex: 1;
  word-break: break-all;
}
</style>