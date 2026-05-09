function getBaseUrl() {
    let baseUrl = import.meta.env.VITE_API_BASE_URL || ''
    baseUrl = baseUrl.replace(/\/$/, '')
    return baseUrl
}
// 获取员工档案列表
export const getEmployeeProfiles = async () => {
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
        const url = `${baseUrl}/employee-profiles`

        console.log('请求URL:', url) // 添加日志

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
        console.log('获取员工列表返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('获取员工列表失败:', error)
        return {
            success: false,
            message: error.message || '获取员工列表失败',
            data: null
        }
    }
}

// 创建员工档案
export const createEmployeeProfile = async (data) => {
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
        const url = `${baseUrl}/employee-profiles`

        console.log('创建员工档案请求URL:', url) // 添加日志
        const formattedData = {
            ...data,
            entryDate: data.entryDate ? new Date(data.entryDate).toISOString().split('T')[0] : null,
            departureDate: data.departureDate ? new Date(data.departureDate).toISOString().split('T')[0] : null
        }
        console.log('格式化后的请求数据:', JSON.stringify(formattedData, null, 2))
        const response = await fetch(url, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(data)
        })
        console.log('响应状态:', response.status)
        if (!response.ok) {
            // 尝试获取更详细的错误信息
            const errorText = await response.text()
            console.error('错误响应:', errorText)
            throw new Error(`HTTP error! status: ${response.status}, message: ${errorText}`)
        }

        const result = await response.json()
        console.log('创建员工档案返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('创建员工档案失败:', error)
        return {
            success: false,
            message: error.message || '创建员工档案失败',
            data: null
        }
    }
}

// 获取员工档案详情
export const getEmployeeProfileById = async (id) => {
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
        const url = `${baseUrl}/employee-profiles/${id}`

        console.log('获取详情请求URL:', url)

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
        console.log('获取员工详情返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('获取员工详情失败:', error)
        return {
            success: false,
            message: error.message || '获取员工详情失败',
            data: null
        }
    }
}
// 获取所有公司名称列表
export const getAllCompanies = async () => {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            return {
                success: false,
                message: '用户未登录',
                data: null
            }
        }

        const response = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/employee-profiles/companies`, {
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
        console.log('获取公司列表返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('获取公司列表失败:', error)
        return {
            success: false,
            message: error.message || '获取公司列表失败',
            data: null
        }
    }
}

// 根据公司名称获取员工列表
export const getEmployeesByCompany = async (companyName) => {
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
        const url = new URL(`${baseUrl}/employee-profiles/by-company`)
        url.searchParams.append('companyName', companyName)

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
        console.log('获取员工列表返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('获取员工列表失败:', error)
        return {
            success: false,
            message: error.message || '获取员工列表失败',
            data: null
        }
    }
}
// 更新员工档案
export const updateEmployeeProfile = async (id, data) => {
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
        const url = `${baseUrl}/employee-profiles/${id}`

        console.log('更新员工档案请求URL:', url)
        console.log('更新数据:', JSON.stringify(data, null, 2))

        const response = await fetch(url, {
            method: 'PUT',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(data)
        })

        if (!response.ok) {
            const errorText = await response.text()
            console.error('错误响应:', errorText)
            throw new Error(`HTTP error! status: ${response.status}, message: ${errorText}`)
        }

        const result = await response.json()
        console.log('更新员工档案返回的原始数据:', result)

        return result

    } catch (error) {
        console.error('更新员工档案失败:', error)
        return {
            success: false,
            message: error.message || '更新员工档案失败',
            data: null
        }
    }
}