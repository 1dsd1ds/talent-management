package cn.edu.zjut.controller;

import cn.edu.zjut.bean.WorkEvaluation;
import cn.edu.zjut.entity.User;
import cn.edu.zjut.service.DashboardService;
import cn.edu.zjut.service.dto.response.ApiResponse;
import cn.edu.zjut.util.JwtUtil;
import cn.edu.zjut.repository.UserRepository;
import cn.edu.zjut.repository.WorkEvaluationRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "仪表板管理", description = "用户仪表板相关接口")
public class DashboardController {

    private final DashboardService dashboardService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    /**
     * 从请求中提取用户ID
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        try {
            String token = extractToken(request);
            if (token == null) {
                log.warn("请求中未找到Token");
                return null;
            }

            // 验证Token
            if (!jwtUtil.validateToken(token)) {
                log.warn("Token验证失败");
                return null;
            }

            // 从Token中获取用户ID（如果JwtUtil支持）
            // 假设JwtUtil有getUserIdFromToken方法
            Long userId = jwtUtil.getUserIdFromToken(token);

            if (userId != null) {
                return userId;
            }

            // 备选方案：从Token中获取用户名，然后查询数据库
            String username = jwtUtil.getUsernameFromToken(token);
            if (username == null) {
                log.warn("无法从Token中获取用户名");
                return null;
            }

            // 使用注入的userRepository查询用户
            User user = userRepository.findByUsername(username).orElse(null);
            if (user != null) {
                log.info("从Token获取用户: ID={}, 用户名={}, 公司={}",
                        user.getId(), user.getUsername(), user.getCompanyName());
                return user.getId();
            }
            log.warn("找不到用户: {}", username);
            return null;

        } catch (Exception e) {
            log.error("获取用户ID失败: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 从请求头中提取Token
     */
    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

    @GetMapping("/stats")
    @Operation(summary = "获取仪表板统计信息", description = "根据用户角色返回不同的统计信息")
    public ResponseEntity<ApiResponse<Object>> getDashboardStats(HttpServletRequest request) {
        try {
            Long userId = getUserIdFromRequest(request);
            if (userId == null) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("用户未认证或认证失败")
                        .data(null)
                        .build());
            }

            ApiResponse<Object> response = dashboardService.getDashboardStats(userId);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("获取统计信息失败: {}", e.getMessage(), e);
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("获取统计信息失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    @GetMapping("/activities")
    @Operation(summary = "获取最近活动", description = "分页获取用户最近操作记录，支持操作类型和用户名筛选")
    public ResponseEntity<ApiResponse<Object>> getRecentActivities(
            HttpServletRequest request,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {

        try {
            Long userId = getUserIdFromRequest(request);
            if (userId == null) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("用户未认证或认证失败")
                        .data(null)
                        .build());
            }

            ApiResponse<Object> response = dashboardService.getRecentActivities(
                    userId, operationType, userName, startTime, endTime, page, size);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("获取活动记录失败: {}", e.getMessage(), e);
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("获取活动记录失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }
    @GetMapping("/operation-logs")
    @Operation(summary = "获取操作日志列表", description = "分页获取操作日志，支持筛选和排序")
    public ResponseEntity<ApiResponse<Object>> getOperationLogs(
            HttpServletRequest request,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {

        try {
            Long userId = getUserIdFromRequest(request);
            if (userId == null) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("用户未认证或认证失败")
                        .data(null)
                        .build());
            }

            // 调用DashboardService获取日志
            ApiResponse<Object> response = dashboardService.getOperationLogs(
                    userId, operationType, userName, status, startTime, endTime, page, size);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("获取操作日志失败: {}", e.getMessage(), e);
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("获取操作日志失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }
}