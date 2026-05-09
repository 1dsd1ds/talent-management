<template>
  <div class="main-footer">
    <div class="footer-content">
      <div class="footer-links">
        <el-link type="info" underline="never" @click="goToHelp">
          <el-icon><QuestionFilled /></el-icon>
          帮助中心
        </el-link>
        <el-divider direction="vertical" />
        <el-link type="info" underline="never" @click="goToAbout">
          <el-icon><InfoFilled /></el-icon>
          关于我们
        </el-link>
        <el-divider direction="vertical" />
        <el-link type="info" underline="never" @click="goToPrivacy">
          <el-icon><Lock /></el-icon>
          隐私政策
        </el-link>
        <el-divider direction="vertical" />
        <el-link type="info" underline="never" @click="goToTerms">
          <el-icon><Document /></el-icon>
          服务条款
        </el-link>
      </div>
      <div class="footer-copyright">
        <p>© 2025 跨组织人才管理系统 版权所有</p>
        <p class="version">版本号：v1.0.0 | 技术支持：技术支持团队</p>
      </div>
      <div class="footer-status">
        <el-tag v-if="systemStatus === 'normal'" type="success" size="small">
          <el-icon><SuccessFilled /></el-icon>
          系统正常
        </el-tag>
        <el-tag v-else-if="systemStatus === 'warning'" type="warning" size="small">
          <el-icon><WarningFilled /></el-icon>
          部分异常
        </el-tag>
        <el-tag v-else type="danger" size="small">
          <el-icon><CircleCloseFilled /></el-icon>
          系统异常
        </el-tag>
        <span class="update-time">最后更新：{{ updateTime }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  QuestionFilled,
  InfoFilled,
  Lock,
  Document,
  SuccessFilled,
  WarningFilled,
  CircleCloseFilled
} from '@element-plus/icons-vue'

// 系统状态
const systemStatus = ref('normal')
const updateTime = ref('')

// 更新时间格式
const formatTime = () => {
  const now = new Date()
  return now.toLocaleString()
}

// 检查系统状态（模拟）
const checkSystemStatus = () => {
  // 实际项目中应该调用API检查系统状态
  systemStatus.value = 'normal'
  updateTime.value = formatTime()
}

// 导航函数
const goToHelp = () => {
  ElMessage.info('帮助中心')
  window.open('/help', '_blank')
}

const goToAbout = () => {
  ElMessage.info('关于我们')
  window.open('/about', '_blank')
}

const goToPrivacy = () => {
  ElMessage.info('隐私政策')
  window.open('/privacy', '_blank')
}

const goToTerms = () => {
  ElMessage.info('服务条款')
  window.open('/terms', '_blank')
}

// 定时更新状态
let timer

onMounted(() => {
  checkSystemStatus()

  // 每分钟更新一次时间
  timer = setInterval(() => {
    updateTime.value = formatTime()
  }, 60000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.main-footer {
  background: white;
  border-top: 1px solid #e6e6e6;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 20px;
}

.footer-content {
  width: 100%;
  max-width: 1200px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.footer-links {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
}

:deep(.el-divider--vertical) {
  height: 16px;
  margin: 0;
}

.footer-copyright {
  text-align: center;
  color: #999;
  font-size: 12px;
}

.footer-copyright p {
  margin: 0;
}

.version {
  font-size: 11px;
}

.footer-status {
  display: flex;
  align-items: center;
  gap: 16px;
}

.update-time {
  font-size: 12px;
  color: #666;
}

@media (max-width: 768px) {
  .main-footer {
    height: auto;
    padding: 20px 10px;
  }

  .footer-links {
    flex-wrap: wrap;
    gap: 8px;
  }

  .footer-content {
    gap: 12px;
  }
}
</style>