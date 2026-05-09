import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import { setupPermissionDirective } from '@/directives/permission'

import App from './App.vue'
import router from './router'

import './assets/main.css'

const app = createApp(App)

// 注册Element Plus图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}

// 设置权限指令
setupPermissionDirective(app)

app.use(createPinia())
app.use(router)
app.use(ElementPlus, {
    locale: zhCn,
})

if (import.meta.env.DEV) {
    // 添加模拟用户功能到window对象
    window.mockUsers = async () => {
        const { useAuthStore } = await import('@/stores/auth')
        const authStore = useAuthStore()
        window.mockAdmin = () => {
            authStore.mockUser('admin')
            console.log('已切换为管理员，刷新页面生效')
            setTimeout(() => location.reload(), 1000)
        }

        window.mockHR = () => {
            authStore.mockUser('hr')
            console.log('已切换为HR用户，刷新页面生效')
            setTimeout(() => location.reload(), 1000)
        }

        window.mockManager = () => {
            authStore.mockUser('department_manager')
            console.log('已切换为部门经理，刷新页面生效')
            setTimeout(() => location.reload(), 1000)
        }

        window.mockEmployee = () => {
            authStore.mockUser('employee')
            console.log('已切换为普通员工，刷新页面生效')
            setTimeout(() => location.reload(), 1000)
        }

        window.getCurrentUser = () => {
            console.log('当前用户信息:', authStore.user)
            console.log('当前角色:', authStore.userRole)
            console.log('当前权限:', authStore.getUserPermissions())
            return authStore.user
        }
    }

    // 自动执行mockUsers
    setTimeout(() => {
        window.mockUsers()
    }, 1000)
}

app.mount('#app')