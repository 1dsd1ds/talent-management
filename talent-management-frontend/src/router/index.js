import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

// 路由配置
const routes = [
    {
        path: '/',
        redirect: '/dashboard',
        meta: { requiresAuth: true }
    },
    {
        path: '/login',
        name: 'Login',
        component: () => import('@/views/auth/Login.vue'),
        meta: { guestOnly: true }
    },
    {
        path: '/register',
        name: 'Register',
        component: () => import('@/views/auth/Register.vue'),
        meta: { guestOnly: true }
    },
    {
        path: '/dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Index.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/profile',
        name: 'Profile',
        component: () => import('@/views/user/Profile.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/settings',
        name: 'Settings',
        component: () => import('@/views/user/Settings.vue'),
        meta: { requiresAuth: true }
    },
    // 员工管理
    {
        path: '/employees',
        name: 'EmployeeList',
        component: () => import('@/views/employee/List.vue'),
        meta: {
            requiresAuth: true,
            roles: ['hr', 'admin', 'department_manager']
        }
    },
    {
        path: '/employees/create',
        name: 'EmployeeCreate',
        component: () => import('@/views/employee/Create.vue'),
        meta: {
            requiresAuth: true,
            roles: ['hr', 'admin']
        }
    },
    {
        path: '/employees/:id',
        name: 'EmployeeDetail',
        component: () => import('@/views/employee/Detail.vue'),
        meta: { requiresAuth: true },
        props: true
    },
    // 评价管理
    {
        path: '/evaluations',
        name: 'EvaluationList',
        component: () => import('@/views/evaluation/List.vue'),
        meta: {
            requiresAuth: true,
            roles: ['hr', 'admin', 'department_manager', 'employee']
        }
    },
    {
        path: '/evaluations/:id',
        name: 'EvaluationDetail',
        component: () => import('@/views/evaluation/Detail.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/evaluations/create',
        name: 'EvaluationCreate',
        component: () => import('@/views/evaluation/Create.vue'),
        meta: {
            requiresAuth: true,
            roles: ['hr', 'department_manager']
        }
    },
    // 确保员工有申诉创建权限
    {
        path: '/appeals/create',
        name: 'AppealCreate',
        component: () => import('@/views/appeal/Create.vue'),
        meta: {
            requiresAuth: true,
            roles: ['employee']
        }
    },
    // 申诉管理
    {
        path: '/appeals/create',
        name: 'AppealCreate',
        component: () => import('@/views/appeal/Create.vue'),
        meta: {
            requiresAuth: true,
            roles: ['employee']
        }
    },
    {
        path: '/appeals/my-appeals',
        name: 'MyAppeals',
        component: () => import('@/views/appeal/List.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/appeals/:id',
        name: 'AppealDetail',
        component: () => import('@/views/appeal/Detail.vue'),
        meta: { requiresAuth: true,
                roles:['hr', 'admin', 'employee']},
        props: true
    },
    {
        path: '/appeals',
        name: 'AppealList',
        component: () => import('@/views/appeal/List.vue'),
        meta: {
            requiresAuth: true,
            roles: ['hr', 'admin', 'employee']
        }
    },
    // 跨组织访问
    {
        path: '/access',
        name: 'AccessView',
        component: () => import('@/views/access/Index.vue'),
        meta: {
            requiresAuth: true,
            roles: ['hr', 'admin', 'employee']
        }
    },
    {
        path: '/access/request',
        name: 'AccessRequest',
        component: () => import('@/views/access/AccessRequest.vue'),
        meta: {
            requiresAuth: true,
            roles: ['hr']
        }
    },
    {
        path:'/access-approval',
        name:'AccesssApproval',
        component:()=>import('@/views/access/AccessApproval.vue'),
        meta:{
            requiresAuth: true,
            roles: ['hr']
        }
    },
    {
        path: '/employees/:id/edit',
        name: 'EmployeeEdit',
        component: () => import('@/views/employee/Edit.vue'),
        meta: {
            requiresAuth: true,
            roles: ['hr', 'department_manager']
        },
        props: true
    },
    {
        path: '/system/users',
        name: 'UserManagement',
        component: () => import('@/views/system/UserManagement.vue'),
        meta: {
            requiresAuth: true,
            roles: ['admin']
        }
    },
    {
        path: '/system/logs',
        name: 'SystemLogs',
        component: () => import('@/views/system/Logs.vue'),
        meta: { requiresAuth: true, roles: ['admin'] }
    },
    // 404页面
    {
        path: '/:pathMatch(.*)*',
        name: 'NotFound',
        component: () => import('@/views/error/404.vue')
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
    const authStore = useAuthStore()

    // 检查是否需要认证
    if (to.meta.requiresAuth && !authStore.isAuthenticated) {
        next('/login')
        return
    }

    // 检查是否只允许未登录用户访问
    if (to.meta.guestOnly && authStore.isAuthenticated) {
        next('/dashboard')
        return
    }

    // 检查角色权限
    if (to.meta.roles) {
        const hasRole = to.meta.roles.some(role => authStore.hasRole(role))
        if (!hasRole) {
            // 显示无权限提示
            next({
                name: 'Dashboard',
                query: { error: 'no_permission' }
            })
            return
        }
    }

    next()
})

export default router