/**
 * 权限验证工具函数
 */

// 权限配置
export const PERMISSIONS = {
    // 管理员权限
    admin: {
        employee: ['create', 'read', 'update', 'delete', 'export'],
        evaluation: ['create', 'read', 'update', 'delete'],
        appeal: ['create', 'read', 'update', 'delete', 'process'],
        access: ['create', 'read', 'update', 'delete'],
        user: ['manage']
    },
    // HR权限
    hr: {
        employee: ['create', 'read', 'update', 'export'],
        evaluation: ['create', 'read', 'update'],
        appeal: ['create', 'read', 'process'],
        access: ['create', 'read'],
        user: ['read']
    },
    // 部门经理权限
    department_manager: {
        employee: ['read'],
        evaluation: ['create', 'read'],
        appeal: ['create', 'read'],
        access: ['read'],
        user: ['read']
    },
    // 员工权限
    employee: {
        employee: ['read_self'],
        evaluation: ['read_self'],
        appeal: ['create', 'read_self'],
        access: [],
        user: ['read_self']
    }
}

// 角色映射
export const ROLE_MAP = {
    'admin': '管理员',
    'hr': '人力资源',
    'department_manager': '部门经理',
    'employee': '普通员工'
}

// 检查Token是否有效
export const isTokenValid = (token) => {
    if (!token) return false

    try {
        const payload = JSON.parse(atob(token.split('.')[1]))
        const expiresAt = payload.exp * 1000
        return Date.now() < expiresAt
    } catch (error) {
        console.error('解析Token失败:', error)
        return false
    }
}

// 从Token中获取用户信息
export const getUserFromToken = (token) => {
    if (!token) return null

    try {
        const payload = JSON.parse(atob(token.split('.')[1]))
        return {
            id: payload.userId,
            username: payload.username,
            role: payload.role,
            companyName: payload.companyName
        }
    } catch (error) {
        console.error('从Token中获取用户信息失败:', error)
        return null
    }
}

// 权限检查
export const checkPermission = (userRole, requiredRoles) => {
    if (!requiredRoles || requiredRoles.length === 0) return true
    return requiredRoles.includes(userRole)
}

// 检查是否有具体权限
export const hasPermission = (userRole, resource, action) => {
    if (!PERMISSIONS[userRole]) return false
    if (!PERMISSIONS[userRole][resource]) return false
    return PERMISSIONS[userRole][resource].includes(action)
}

// 验证密码强度
export const validatePassword = (password) => {
    if (!password) return { valid: false, message: '密码不能为空' }

    if (password.length < 6) {
        return { valid: false, message: '密码长度至少6位' }
    }

    if (!/(?=.*[a-zA-Z])(?=.*\d)/.test(password)) {
        return { valid: false, message: '密码必须包含字母和数字' }
    }

    return { valid: true, message: '密码强度足够' }
}

// 生成头像URL
export const generateAvatarUrl = (name, size = 200) => {
    const initials = name?.charAt(0)?.toUpperCase() || 'U'
    const colors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#8A2BE2']
    const color = colors[initials.charCodeAt(0) % colors.length]

    return `https://ui-avatars.com/api/?name=${initials}&background=${color.substring(1)}&color=fff&size=${size}`
}