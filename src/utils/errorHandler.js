/**
 * 全局错误处理器
 */

// 处理本地存储错误
export const handleLocalStorageError = (error) => {
    console.error('本地存储错误:', error)

    // 如果是存储空间不足，清理一些数据
    if (error.name === 'QuotaExceededError') {
        clearNonEssentialStorage()
        return true
    }

    return false
}

// 清理非必要的本地存储数据
export const clearNonEssentialStorage = () => {
    const essentialKeys = ['token', 'user']
    Object.keys(localStorage).forEach(key => {
        if (!essentialKeys.includes(key)) {
            localStorage.removeItem(key)
        }
    })
}

// 安全的本地存储操作
export const safeLocalStorage = {
    getItem: (key) => {
        try {
            const value = localStorage.getItem(key)
            return value === 'undefined' || value === 'null' ? null : value
        } catch (error) {
            console.error(`获取 ${key} 失败:`, error)
            return null
        }
    },

    setItem: (key, value) => {
        try {
            localStorage.setItem(key, value)
            return true
        } catch (error) {
            console.error(`设置 ${key} 失败:`, error)
            handleLocalStorageError(error)
            return false
        }
    },

    removeItem: (key) => {
        try {
            localStorage.removeItem(key)
            return true
        } catch (error) {
            console.error(`删除 ${key} 失败:`, error)
            return false
        }
    },

    clear: () => {
        try {
            localStorage.clear()
            return true
        } catch (error) {
            console.error('清空本地存储失败:', error)
            return false
        }
    }
}

// 安全的 JSON 操作
export const safeJson = {
    parse: (str, defaultValue = null) => {
        if (!str || str === 'undefined' || str === 'null') {
            return defaultValue
        }

        try {
            return JSON.parse(str)
        } catch (error) {
            console.error('JSON 解析错误:', error)
            return defaultValue
        }
    },

    stringify: (obj) => {
        try {
            return JSON.stringify(obj)
        } catch (error) {
            console.error('JSON 序列化错误:', error)
            return null
        }
    }
}

// 初始化清理
export const initCleanup = () => {
    // 清理无效的本地存储数据
    Object.keys(localStorage).forEach(key => {
        const value = localStorage.getItem(key)
        if (value === 'undefined' || value === 'null') {
            localStorage.removeItem(key)
        }
    })
}