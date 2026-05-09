import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, logout as logoutApi, validateToken as validateTokenApi } from '@/api/auth'
import { PERMISSIONS, ROLE_MAP } from '@/utils/auth'

export const useAuthStore = defineStore('auth', () => {
    const token = ref(localStorage.getItem('token') || '')
    const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

    const isAuthenticated = computed(() => !!token.value && token.value !== 'undefined')
    const userRole = computed(() => user.value?.role || '')
    const userName = computed(() => user.value?.realName || user.value?.username || '')
    const companyName = computed(() => user.value?.companyName || '')

    // 登录方法
    const login = async (credentials) => {
        try {
            console.log('开始登录，请求数据:', credentials)

            const response = await loginApi(credentials)
            console.log('API返回结果:', response)

            if (!response.success) {
                return {
                    success: false,
                    message: response.message || '登录失败'
                }
            }

            const loginData = response.data
            console.log('LoginResponse数据:', loginData)

            if (!loginData || !loginData.token) {
                return {
                    success: false,
                    message: loginData?.message || '登录返回数据不完整'
                }
            }

            // 构建用户信息对象
            const userData = {
                id: loginData.id,
                username: loginData.username,
                realName: loginData.realName || loginData.username,
                email: loginData.email,
                phone: loginData.phone,
                role: loginData.role || 'employee',
                companyName: loginData.companyName,
                department: loginData.department,
                position: loginData.position,
                status: loginData.status || 'active',
                lastLoginAt: loginData.lastLoginAt,
                createdAt: loginData.createdAt,
                employeeProfileId: loginData.employeeProfileId
            }

            console.log('提取的用户信息:', userData)
            console.log('Token:', loginData.token.substring(0, 20) + '...')

            // 保存到store和localStorage
            token.value = loginData.token
            user.value = userData

            localStorage.setItem('token', loginData.token)
            localStorage.setItem('user', JSON.stringify(userData))

            return {
                success: true,
                message: loginData.message || '登录成功',
                data: userData
            }

        } catch (error) {
            console.error('登录错误详情:', error)
            return {
                success: false,
                message: error.message || '网络请求失败'
            }
        }
    }

    // 登出
    const logout = async () => {
        try {
            await logoutApi()
        } catch (error) {
            console.error('登出失败:', error)
        } finally {
            clearAuth()
        }
    }

    // 清除认证信息
    const clearAuth = () => {
        token.value = ''
        user.value = null

        localStorage.removeItem('token')
        localStorage.removeItem('user')
        localStorage.removeItem('refreshToken')
    }

    // 验证Token
    const validateToken = async () => {
        if (!token.value || token.value === 'undefined') {
            clearAuth()
            return false
        }

        try {
            const response = await validateTokenApi()
            console.log('Token验证结果:', response)

            if (!response.success) {
                clearAuth()
                return false
            }

            const isValid = response.data?.valid === true
            if (!isValid) {
                clearAuth()
            }
            return isValid
        } catch (error) {
            console.error('Token验证失败:', error)
            clearAuth()
            return false
        }
    }

    // 检查角色
    const hasRole = (role) => {
        return userRole.value === role
    }

    // 检查是否有任何角色
    const hasAnyRole = (...roles) => {
        return roles.includes(userRole.value)
    }
    const setUser = (userData) => {
        console.log('🔧 setUser called:', userData)
        user.value = { ...user.value, ...userData }
        localStorage.setItem('user', JSON.stringify(user.value))
    }
    // 检查权限
    const hasPermission = (resource, action) => {
        if (!PERMISSIONS[userRole.value]) return false
        if (!PERMISSIONS[userRole.value][resource]) return false
        return PERMISSIONS[userRole.value][resource].includes(action)
    }

    // 获取用户显示名称
    const getDisplayName = () => {
        return user.value?.realName || user.value?.username || '用户'
    }

    // 获取用户角色名称
    const getRoleName = () => {
        return ROLE_MAP[userRole.value] || userRole.value
    }

    // 获取用户权限
    const getUserPermissions = () => {
        return PERMISSIONS[userRole.value] || {}
    }

    // 模拟用户数据（用于开发测试）
    const mockUser = (role = 'admin') => {
        const mockUsers = {
            admin: {
                id: 1,
                username: 'admin',
                realName: '系统管理员',
                role: 'admin',
                companyName: '测试公司',
                email: 'admin@example.com',
                phone: '13800138000',
                department: '管理部',
                position: '管理员',
                status: 'active'
            },
            hr: {
                id: 2,
                username: 'hr_user',
                realName: '人力资源专员',
                role: 'hr',
                companyName: '测试公司',
                email: 'hr@example.com',
                phone: '13800138001',
                department: '人力资源部',
                position: 'HR专员',
                status: 'active'
            },
            department_manager: {
                id: 3,
                username: 'manager',
                realName: '技术部经理',
                role: 'department_manager',
                companyName: '测试公司',
                email: 'manager@example.com',
                phone: '13800138002',
                department: '技术部',
                position: '部门经理',
                status: 'active'
            },
            employee: {
                id: 4,
                username: 'employee',
                realName: '普通员工',
                role: 'employee',
                companyName: '测试公司',
                email: 'employee@example.com',
                phone: '13800138003',
                department: '技术部',
                position: '工程师',
                status: 'active'
            }
        }

        const userData = mockUsers[role] || mockUsers.employee
        const token = `mock-jwt-token-${role}-${Date.now()}`

        // 保存模拟数据
        token.value = token
        user.value = userData

        localStorage.setItem('token', token)
        localStorage.setItem('user', JSON.stringify(userData))

        console.log(`已切换为${ROLE_MAP[role] || role}角色`)
        return userData
    }

    return {
        token,
        user,
        isAuthenticated,
        userRole,
        userName,
        companyName,
        login,
        logout,
        clearAuth,
        validateToken,
        hasRole,
        hasAnyRole,
        hasPermission,
        getDisplayName,
        getRoleName,
        getUserPermissions,
        mockUser,
        setUser
    }
})