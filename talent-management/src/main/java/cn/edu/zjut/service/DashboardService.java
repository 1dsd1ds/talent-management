package cn.edu.zjut.service;

import cn.edu.zjut.service.dto.response.ApiResponse;

import java.time.LocalDateTime;

public interface DashboardService {

    /**
     * 获取仪表板统计信息
     * @param userId 用户ID
     * @return 统计信息
     */
    ApiResponse<Object> getDashboardStats(Long userId);

    /**
     * 获取最近活动
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @return 活动列表
     */
    ApiResponse<Object> getRecentActivities(Long userId, String operationType, String userName,
                                            LocalDateTime startTime, LocalDateTime endTime,
                                            Integer page, Integer size);
    ApiResponse<Object> getOperationLogs(Long userId, String operationType, String userName, String status, LocalDateTime startTime, LocalDateTime endTime, Integer page, Integer size);


}