import request from '@/utils/request'   // 你的 axios 实例

/* 统计数据 */
export const getDashboardStats = () => request.get('/dashboard/stats')

/* 最近活动 */
export const getRecentActivities = (params = {}) =>
    request.get('/dashboard/activities', { params })
