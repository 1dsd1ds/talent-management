import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import router from '@/router'

// 创建axios实例
const request = axios.create({
    baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
    timeout: 15000,
    headers: {
        'Content-Type': 'application/json',
    },
    withCredentials: false
})

// 请求拦截器
request.interceptors.request.use(
    (config) => {
        const authStore = useAuthStore()
        const token = authStore.token

        if (token && token !== 'undefined') {
            config.headers.Authorization = `Bearer ${token}`
        }

        // 添加请求时间戳，避免缓存
        if (config.method === 'get') {
            config.params = {
                ...config.params,
                _t: Date.now()
            }
        }

        return config
    },
    (error) => {
        console.error('请求拦截器错误:', error)
        return Promise.reject(error)
    }
)

// 响应拦截器
request.interceptors.response.use(
    (response) => {
        const res = response.data

        // 如果后端返回了success字段，根据它判断
        if (res.success !== undefined && res.success !== true) {
            const errorMsg = res.message || '请求失败'

            // 权限相关错误
            if (errorMsg.includes('权限') || errorMsg.includes('role') || errorMsg.includes('permission')) {
                ElMessage.warning(errorMsg)
                return Promise.reject(new Error(errorMsg))
            }

            // 登录相关错误
            if (response.status === 401 || errorMsg.includes('登录') || errorMsg.includes('token')) {
                const authStore = useAuthStore()
                authStore.clearAuth()
                router.push('/login')
                ElMessage.error('登录已过期，请重新登录')
                return Promise.reject(new Error(errorMsg))
            }

            ElMessage.error(errorMsg)
            return Promise.reject(new Error(errorMsg))
        }

        return res
    },
    (error) => {
        const { response, code, message } = error

        if (code === 'ECONNABORTED') {
            ElMessage.error('请求超时，请检查网络连接')
        } else if (code === 'ERR_NETWORK') {
            ElMessage.error('网络连接失败，请检查后端服务是否启动')
        } else if (response) {
            switch (response.status) {
                case 400:
                    ElMessage.error('请求参数错误')
                    break
                case 401:
                {
                    const authStore = useAuthStore()
                    authStore.clearAuth()
                    router.push('/login')
                    ElMessage.error('登录已过期，请重新登录')
                }
                    break
                case 403:
                    ElMessage.warning('权限不足，无法访问该资源')
                    break
                case 404:
                    ElMessage.error('请求的资源不存在')
                    break
                case 422:
                    ElMessage.error('数据验证失败')
                    break
                case 500:
                    ElMessage.error('服务器内部错误')
                    break
                default:
                    ElMessage.error(`请求失败: ${response.status} ${response.statusText}`)
            }
        } else {
            ElMessage.error('网络连接失败: ' + (message || '请检查网络设置'))
        }

        return Promise.reject(error)
    }
)

export default request