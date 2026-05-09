// 创建申诉
export const createAppeal = async (data) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }
        const requestData = {
            workEvaluationId: data.workEvaluationId,
            appealReason: data.appealReason,
            appealEvidence: Array.isArray(data.appealEvidence) ? data.appealEvidence : []
        }
        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/appeals`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(requestData)
        })

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`)
        }

        const result = await response.json()
        console.log('创建申诉返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('创建申诉失败:', error)
        return {
            success: false,
            message: error.message || '创建申诉失败',
            data: null
        }
    }
}

// 处理申诉
export const processAppeal = async (id, data) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }
        const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'
        const url = new URL(`${baseUrl}/appeals/${id}/process`)

        url.searchParams.append('processResult', data.processResult)
        url.searchParams.append('status', data.status)
        if (data.processNotes) url.searchParams.append('processNotes', data.processNotes)
        if (data.workEvaluationId) {
            url.searchParams.append('workEvaluationId', data.workEvaluationId.toString())
        }


        const response = await fetch(url.toString(), {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(data.evaluationUpdateRequest || {})
        })

        if (!response.ok) {
            const errorText = await response.text()
            console.error('后端错误:', response.status, errorText)
            throw new Error(`HTTP error! status: ${response.status}, message: ${errorText}`)
        }

        const result = await response.json()
        console.log('处理申诉成功:', result)

        return result

    } catch (error) {
        console.error('处理申诉失败:', error)
        return {
            success: false,
            message: error.message || '处理申诉失败',
            data: null
        }
    }
}
// 获取申诉列表
export const getAppeals = async (status) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: []
            }
        }

        const url = new URL(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/appeals`)

        if (status) {
            url.searchParams.append('status', status)
        }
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
        console.log('获取申诉列表返回的原始数据:', result)

        // ✅ 验证数据格式
        if (result.success && result.data) {
            const data = Array.isArray(result.data) ? result.data : (result.data.list || [])

            // 检查每个申诉的ID
            data.forEach(item => {
                if (item.id === 'process') {
                    console.error('❌ 发现无效ID:', item)
                }
            })

            return {
                ...result,
                data: data
            }
        }

        return result

    } catch (error) {
        console.error('获取申诉列表失败:', error)
        return {
            success: false,
            message: error.message || '获取申诉列表失败',
            data: []
        }
    }
}

// 获取申诉统计
export const getAppealStatistics = async (companyName) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const url = new URL(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/appeals/statistics`)

        // 添加公司过滤参数
        if (companyName) {
            url.searchParams.append('companyName', companyName)
        }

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
        console.log('获取申诉统计返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('获取申诉统计失败:', error)
        return {
            success: false,
            message: error.message || '获取申诉统计失败',
            data: null
        }
    }
}
// 获取我的申诉列表
export const getMyAppeals = async (status) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const url = new URL(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/appeals/my-appeals`)
        if (status) {
            url.searchParams.append('status', status)
        }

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
        console.log('获取我的申诉列表返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('获取我的申诉列表失败:', error)
        return {
            success: false,
            message: error.message || '获取我的申诉列表失败',
            data: null
        }
    }
}
// 获取申诉详情
export const getAppealById = async (id) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/appeals/${id}`, {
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
        console.log('获取申诉详情返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('获取申诉详情失败:', error)
        return {
            success: false,
            message: error.message || '获取申诉详情失败',
            data: null
        }
    }
}