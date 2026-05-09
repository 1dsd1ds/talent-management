// 登录API - 修复数据结构
export const login = async (data) => {
    try {
        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/auth/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(data)
        })

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`)
        }

        const result = await response.json()
        console.log('登录API返回的原始数据:', result)

        // 检查外层success
        if (!result.success) {
            return {
                success: false,
                message: result.message || '登录失败',
                data: null
            }
        }

        // 内层的LoginResponse对象在result.data中
        const loginResponse = result.data

        // 验证LoginResponse的success字段
        if (!loginResponse || loginResponse.success === false) {
            return {
                success: false,
                message: loginResponse?.message || '登录失败',
                data: null
            }
        }

        // 确保有token
        if (!loginResponse.token) {
            return {
                success: false,
                message: '登录成功但未返回Token',
                data: null
            }
        }

        return {
            success: true,
            message: loginResponse.message || '登录成功',
            data: loginResponse  // 返回完整的LoginResponse
        }

    } catch (error) {
        console.error('登录请求失败:', error)
        return {
            success: false,
            message: error.message || '网络请求失败',
            data: null
        }
    }
}

// 注册API - 修复数据结构
export const register = async (data) => {
    try {
        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/auth/register`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(data)
        })

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`)
        }

        const result = await response.json()
        console.log('注册API返回的原始数据:', result)

        // 检查外层success
        if (!result.success) {
            return {
                success: false,
                message: result.message || '注册失败',
                data: null
            }
        }

        // 内层的LoginResponse对象在result.data中
        const registerResponse = result.data

        // 验证LoginResponse的success字段
        if (!registerResponse || registerResponse.success === false) {
            return {
                success: false,
                message: registerResponse?.message || '注册失败',
                data: null
            }
        }

        return {
            success: true,
            message: registerResponse.message || '注册成功',
            data: registerResponse
        }

    } catch (error) {
        console.error('注册请求失败:', error)
        return {
            success: false,
            message: error.message || '网络请求失败',
            data: null
        }
    }
}

// Token验证API - 修复数据结构
export const validateToken = async () => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: 'Token不存在',
                data: { valid: false }
            }
        }

        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/auth/validate`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            }
        })

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`)
        }

        const result = await response.json()
        console.log('Token验证返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('Token验证失败:', error)
        return {
            success: false,
            message: error.message || 'Token验证失败',
            data: { valid: false }
        }
    }
}

// 登出API
export const logout = async () => {
    try {
        const token = localStorage.getItem('token')
        if (!token) return

        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/auth/logout`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            }
        })

        return await response.json()
    } catch (error) {
        console.error('登出失败:', error)
        throw error
    }
}

// 刷新Token API
export const refreshToken = async (data) => {
    try {
        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/auth/refresh-token`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(data)
        })

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`)
        }

        const result = await response.json()
        console.log('刷新Token返回的原始数据:', result)

        return result
    } catch (error) {
        console.error('刷新Token失败:', error)
        throw error
    }
}

// 测试API连接
export const testConnection = async () => {
    try {
        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/auth/test`)
        const data = await response.json()
        console.log('测试连接返回的原始数据:', data)

        return {
            success: true,
            message: data.message || '连接测试成功',
            data: data
        }
    } catch (error) {
        console.error('测试连接失败:', error)
        return {
            success: false,
            message: error.message || '连接测试失败',
            data: null
        }
    }
}