/**
 * API响应解析工具
 * 用于标准化处理后端API返回的数据结构
 */

/**
 * 解析API响应
 * @param {Object} response - API响应对象
 * @param {Array} requiredFields - 必需的字段
 * @returns {Object} 解析后的数据
 */
export const parseApiResponse = (response, requiredFields = []) => {
    if (!response) {
        return {
            success: false,
            message: '响应为空',
            data: null
        }
    }

    console.log('解析API响应，原始数据:', response)

    // 检查外层success
    if (response.success === false) {
        return {
            success: false,
            message: response.message || '请求失败',
            data: response.data || null
        }
    }

    // 检查data字段
    if (response.data === undefined) {
        return {
            success: false,
            message: '响应缺少data字段',
            data: null
        }
    }

    // 检查必需的字段
    for (const field of requiredFields) {
        if (response.data[field] === undefined) {
            return {
                success: false,
                message: `响应数据缺少 ${field} 字段`,
                data: null
            }
        }
    }

    return {
        success: true,
        message: response.message || '请求成功',
        data: response.data
    }
}

/**
 * 解析登录响应
 * @param {Object} response - API响应对象
 * @returns {Object} 解析后的登录数据
 */
export const parseLoginResponse = (response) => {
    const parsed = parseApiResponse(response, ['token'])

    if (!parsed.success) {
        return parsed
    }

    const loginData = parsed.data

    // 构建用户信息
    const user = {
        username: loginData.username,
        realName: loginData.realName || loginData.username,
        email: loginData.email,
        phone: loginData.phone,
        role: loginData.role,
        companyName: loginData.companyName,
        status: loginData.status || 'active',
        lastLoginAt: loginData.lastLoginAt,
        createdAt: loginData.createdAt
    }

    return {
        success: true,
        message: loginData.message || '登录成功',
        data: {
            token: loginData.token,
            refreshToken: loginData.refreshToken,
            user: user
        }
    }
}

/**
 * 解析用户信息响应
 * @param {Object} response - API响应对象
 * @returns {Object} 解析后的用户信息
 */
export const parseUserInfoResponse = (response) => {
    const parsed = parseApiResponse(response, ['username'])

    if (!parsed.success) {
        return parsed
    }

    const userData = parsed.data

    return {
        success: true,
        message: parsed.message,
        data: {
            id: userData.id,
            username: userData.username,
            realName: userData.realName,
            email: userData.email,
            phone: userData.phone,
            role: userData.role,
            companyName: userData.companyName,
            department: userData.department,
            position: userData.position,
            status: userData.status,
            lastLoginAt: userData.lastLoginAt,
            createdAt: userData.createdAt,
            companyInfo: userData.companyInfo
        }
    }
}

/**
 * 解析列表数据响应
 * @param {Object} response - API响应对象
 * @returns {Object} 解析后的列表数据
 */
export const parseListResponse = (response) => {
    const parsed = parseApiResponse(response)

    if (!parsed.success) {
        return parsed
    }

    // 确保data是数组
    const data = Array.isArray(parsed.data) ? parsed.data : []

    return {
        success: true,
        message: parsed.message,
        data: data
    }
}

/**
 * 解析分页数据响应
 * @param {Object} response - API响应对象
 * @returns {Object} 解析后的分页数据
 */
export const parsePaginationResponse = (response) => {
    const parsed = parseApiResponse(response, ['list', 'total'])

    if (!parsed.success) {
        return parsed
    }

    const pageData = parsed.data

    return {
        success: true,
        message: parsed.message,
        data: {
            list: pageData.list || [],
            total: pageData.total || 0,
            page: pageData.page || 1,
            size: pageData.size || 20,
            pages: pageData.pages || 1
        }
    }
}

/**
 * 处理API错误
 * @param {Error} error - 错误对象
 * @returns {Object} 错误响应
 */
export const handleApiError = (error, defaultMessage = '请求失败') => {
    console.error('API错误:', error)

    let message = defaultMessage

    if (error.response) {
        // 服务器返回了错误状态码
        switch (error.response.status) {
            case 400:
                message = '请求参数错误'
                break
            case 401:
                message = '登录已过期，请重新登录'
                // 清除本地存储
                localStorage.removeItem('token')
                localStorage.removeItem('user')
                break
            case 403:
                message = '没有权限执行此操作'
                break
            case 404:
                message = '请求的资源不存在'
                break
            case 500:
                message = '服务器内部错误'
                break
            default:
                message = error.response.data?.message || defaultMessage
        }
    } else if (error.request) {
        // 请求已发出但没有收到响应
        message = '网络连接失败，请检查网络设置'
    } else {
        // 请求配置错误
        message = error.message || defaultMessage
    }

    return {
        success: false,
        message: message,
        data: null
    }
}