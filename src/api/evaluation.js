// 创建工作评价
export const createWorkEvaluation = async (data) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/work-evaluations`, {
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
        console.log('创建工作评价返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('创建工作评价失败:', error)
        return {
            success: false,
            message: error.message || '创建工作评价失败',
            data: null
        }
    }
}

// 获取工作评价列表
export const getWorkEvaluations = async (params = {}) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        // 构建查询参数
        const url = new URL(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/work-evaluations`)

        // 添加筛选条件
        if (params.evaluationType) {
            url.searchParams.append('evaluationType', params.evaluationType)
        }
        if (params.evaluationPeriod) {
            url.searchParams.append('evaluationPeriod', params.evaluationPeriod)
        }
        if (params.employeeName) {
            url.searchParams.append('employeeName', params.employeeName)
        }
        if (params.evaluatorName) {
            url.searchParams.append('evaluatorName', params.evaluatorName)
        }
        if (params.minScore) {
            url.searchParams.append('minScore', params.minScore)
        }
        if (params.maxScore) {
            url.searchParams.append('maxScore', params.maxScore)
        }
        url.searchParams.append('page', params.page || 0)
        url.searchParams.append('size', params.size || 20)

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
        console.log('获取评价列表返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('获取评价列表失败:', error)
        return {
            success: false,
            message: error.message || '获取评价列表失败',
            data: null
        }
    }
}
// 获取指定员工的评价
// 获取指定员工的评价
export const getEmployeeEvaluations = async (employeeProfileId) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: []
            }
        }

        const url = new URL(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/work-evaluations`)
        url.searchParams.append('employeeProfileId', employeeProfileId) // ✅ 传递档案ID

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
        console.log('获取员工评价列表返回的原始数据:', result)

        // 关键修复：确保返回的是数组
        if (result.success && result.data) {
            if (result.data.list && Array.isArray(result.data.list)) {
                return {
                    success: true,
                    message: result.message,
                    data: result.data.list
                }
            }
            if (Array.isArray(result.data)) {
                return result
            }
            if (typeof result.data === 'object' && result.data !== null) {
                return {
                    success: true,
                    message: result.message,
                    data: [result.data]
                }
            }
        }

        return {
            success: result.success || false,
            message: result.message || '获取失败',
            data: []
        }

    } catch (error) {
        console.error('获取员工评价列表失败:', error)
        return {
            success: false,
            message: error.message || '获取失败',
            data: []
        }
    }
}

// 获取员工评价统计数据
export const getEvaluationStatistics = async (employeeProfileId) => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/work-evaluations/employee/${employeeProfileId}/statistics`, {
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
        console.log('获取评价统计返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('获取评价统计失败:', error)
        return {
            success: false,
            message: error.message || '获取评价统计失败',
            data: null
        }
    }
}