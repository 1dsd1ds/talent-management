const getBaseUrl = () => {
    let baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'
    baseUrl = baseUrl.replace(/\/$/, '')
    return baseUrl
}
// 申请跨组织访问
export const requestAccess = async (data) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const baseUrl = getBaseUrl()
        const response = await fetch(`${baseUrl}/cross-organization-access/request`, {
            method: 'POST',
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
        console.log('申请访问返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('申请访问失败:', error)
        return {
            success: false,
            message: error.message || '申请访问失败',
            data: null
        }
    }
}

// 审批访问申请
export const approveAccess = async (id, approve, notes) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const baseUrl = getBaseUrl()
        const url = new URL(`${baseUrl}/cross-organization-access/${id}/approve`)
        url.searchParams.append('approve', approve)
        if (notes) url.searchParams.append('notes', notes)

        const response = await fetch(url, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            }
        })

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`)
        }

        const result = await response.json()
        console.log('审批访问申请返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('审批访问申请失败:', error)
        return {
            success: false,
            message: error.message || '审批访问申请失败',
            data: null
        }
    }
}

// 获取我的申请列表
export const getMyAccessRequests = async () => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const baseUrl = getBaseUrl()
        const response = await fetch(`${baseUrl}/cross-organization-access/mine`, {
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
        console.log('获取我的申请列表返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('获取申请列表失败:', error)
        return {
            success: false,
            message: error.message || '获取申请列表失败',
            data: null
        }
    }
}

// 获取待审批列表
export const getPendingAccessRequests = async () => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const baseUrl = getBaseUrl()
        const response = await fetch(`${baseUrl}/cross-organization-access/pending`, {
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
        console.log('获取待审批列表返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('获取待审批列表失败:', error)
        return {
            success: false,
            message: error.message || '获取待审批列表失败',
            data: null
        }
    }
}
// 通过令牌查看档案
export const viewProfileByToken = async (token, authToken) => {
    try {
        const baseUrl = getBaseUrl()
        const headers = {}
        if (authToken) {
            headers['Authorization'] = `Bearer ${authToken}`
        }

        const response = await fetch(`${baseUrl}/cross-organization-access/token/${token}`, {
            method: 'GET',
            headers
        })

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`)
        }

        const result = await response.json()
        console.log('通过令牌查看档案返回原始数据:', result)

        return {
            success: result.success,
            message: result.message,
            data: result.data
        };

    } catch (error) {
        console.error('查看档案失败:', error)
        return {
            success: false,
            message: error.message || '查看档案失败',
            data: null
        }
    }
}