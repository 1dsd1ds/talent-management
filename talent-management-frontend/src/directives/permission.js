import { useAuthStore } from '@/stores/auth'

// 权限指令
export const permissionDirective = {
    mounted(el, binding) {
        const authStore = useAuthStore()
        const { value } = binding

        if (!value) return

        let hasPermission = false

        if (typeof value === 'string') {
            // 检查角色
            hasPermission = authStore.hasRole(value)
        } else if (Array.isArray(value)) {
            // 检查任一角色
            hasPermission = authStore.hasAnyRole(...value)
        } else if (typeof value === 'object') {
            // 检查具体权限
            const { resource, action } = value
            hasPermission = authStore.hasPermission(resource, action)
        }

        if (!hasPermission) {
            el.parentNode?.removeChild(el)
        }
    }
}

// 注册全局指令
export const setupPermissionDirective = (app) => {
    app.directive('permission', permissionDirective)
}