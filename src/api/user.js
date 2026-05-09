// 获取当前用户信息 - 根据后端UserController的getCurrentUser方法
export const getUserInfo = async () => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/user/me`, {
            method: 'GET',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            }
        })

        if (!response.ok) {
            if (response.status === 401) {
                localStorage.removeItem('token')
                localStorage.removeItem('user')
                return {
                    success: false,
                    message: '登录已过期，请重新登录',
                    data: null
                }
            }
            throw new Error(`HTTP error! status: ${response.status}`)
        }

        const result = await response.json()
        console.log('获取用户信息返回的原始数据:', result)

        // 检查外层success
        if (!result.success) {
            return {
                success: false,
                message: result.message || '获取用户信息失败',
                data: null
            }
        }

        // 用户信息在result.data中
        return {
            success: true,
            message: result.message || '获取用户信息成功',
            data: result.data  // 这是buildUserInfo返回的Map<String, Object>
        }

    } catch (error) {
        console.error('获取用户信息失败:', error)
        return {
            success: false,
            message: error.message || '获取用户信息失败',
            data: null
        }
    }
}

// 更新用户信息 - 根据后端UserController的updateUserInfo方法
export const updateUserInfo = async (data) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/user/update`, {
            method: 'PUT',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(data)
        })

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`)
        }

        const result = await response.json()
        console.log('更新用户信息返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('更新用户信息失败:', error)
        return {
            success: false,
            message: error.message || '更新用户信息失败',
            data: null
        }
    }
}

// 获取用户配置 - 根据后端UserController的getUserConfig方法
export const getUserConfig = async () => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/user/config`, {
            method: 'GET',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            }
        })

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`)
        }

        const result = await response.json()
        console.log('获取用户配置返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('获取用户配置失败:', error)
        return {
            success: false,
            message: error.message || '获取用户配置失败',
            data: null
        }
    }
}

// 更新用户配置 - 根据后端UserController的updateUserConfig方法
export const updateUserConfig = async (data) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/user/config`, {
            method: 'PUT',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(data)
        })

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`)
        }

        const result = await response.json()
        console.log('更新用户配置返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('更新用户配置失败:', error)
        return {
            success: false,
            message: error.message || '更新用户配置失败',
            data: null
        }
    }
}

// 注销账号 - 根据后端UserController的deactivateAccount方法
export const deactivateAccount = async (data) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/user/deactivate`, {
            method: 'DELETE',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(data)
        })

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`)
        }

        const result = await response.json()
        console.log('注销账号返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('注销账号失败:', error)
        return {
            success: false,
            message: error.message || '注销账号失败',
            data: null
        }
    }
}

// 上传头像 - 根据后端UserController的uploadAvatar方法
export const uploadAvatar = async (avatarUrl) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/user/avatar`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: avatarUrl
        })

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`)
        }

        const result = await response.json()
        console.log('上传头像返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('上传头像失败:', error)
        return {
            success: false,
            message: error.message || '上传头像失败',
            data: null
        }
    }
}
// 获取用户列表（系统管理）
export const getUserList = async (params = {}) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const url = new URL(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/user/users`)

        // 添加查询参数
        if (params.page !== undefined) url.searchParams.append('page', params.page)
        if (params.size !== undefined) url.searchParams.append('size', params.size)
        if (params.username) url.searchParams.append('username', params.username)
        if (params.realName) url.searchParams.append('realName', params.realName)
        if (params.role) url.searchParams.append('role', params.role)
        if (params.status) url.searchParams.append('status', params.status)

        const response = await fetch(url, {
            method: 'GET',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            }
        })

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`)
        }

        const result = await response.json()
        console.log('获取用户列表返回的原始数据:', result)
        return result

    } catch (error) {
        console.error('获取用户列表失败:', error)
        return {
            success: false,
            message: error.message || '获取用户列表失败',
            data: null
        }
    }
}

// 创建用户（系统管理）
export const createUser = async (userData) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/user/users`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(userData)
        })

        if (!response.ok) {
            const errorText = await response.text()
            throw new Error(`HTTP error! status: ${response.status}, message: ${errorText}`)
        }

        const result = await response.json()
        console.log('创建用户返回的原始数据:', result)
        return result

    } catch (error) {
        console.error('创建用户失败:', error)
        return {
            success: false,
            message: error.message || '创建用户失败',
            data: null
        }
    }
}

// 更新用户（系统管理）
export const updateUser = async (id, userData) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/user/users/${id}`, {            method: 'PUT',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(userData)
        })

        if (!response.ok) {
            const errorText = await response.text()
            throw new Error(`HTTP error! status: ${response.status}, message: ${errorText}`)
        }

        const result = await response.json()
        console.log('更新用户返回的原始数据:', result)
        return result

    } catch (error) {
        console.error('更新用户失败:', error)
        return {
            success: false,
            message: error.message || '更新用户失败',
            data: null
        }
    }
}

// 删除用户（系统管理）
export const deleteUser = async (id) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/user/users/${id}`, {            method: 'DELETE',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            }
        })

        if (!response.ok) {
            const errorText = await response.text()
            throw new Error(`HTTP error! status: ${response.status}, message: ${errorText}`)
        }

        const result = await response.json()
        console.log('删除用户返回的原始数据:', result)
        return result

    } catch (error) {
        console.error('删除用户失败:', error)
        return {
            success: false,
            message: error.message || '删除用户失败',
            data: null
        }
    }
}

// 重置用户密码（系统管理）
export const resetUserPassword = async (id, newPassword) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/user/users/${id}/reset-password`, {            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ newPassword })
        })

        if (!response.ok) {
            const errorText = await response.text()
            throw new Error(`HTTP error! status: ${response.status}, message: ${errorText}`)
        }

        const result = await response.json()
        console.log('重置密码返回的原始数据:', result)
        return result

    } catch (error) {
        console.error('重置密码失败:', error)
        return {
            success: false,
            message: error.message || '重置密码失败',
            data: null
        }
    }
}