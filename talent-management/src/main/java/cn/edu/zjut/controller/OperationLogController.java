package cn.edu.zjut.controller;

import cn.edu.zjut.service.OperationLogService;
import cn.edu.zjut.service.AuthService;
import cn.edu.zjut.service.dto.response.ApiResponse;
import cn.edu.zjut.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Slf4j
@RestController
@RequestMapping("/api/operation-logs")
@RequiredArgsConstructor
@Tag(name = "操作日志管理", description = "操作日志查询接口")
public class OperationLogController {

    private final OperationLogService operationLogService;
    private final AuthService authService;

    private User resolveCurrentUser(String token) {
        try {
            if (token != null && token.startsWith("Bearer ")) {
                String jwtToken = token.substring(7);
                String username = authService.getUsernameFromToken(jwtToken);
                if (username != null) return authService.getUserByUsername(username);
            }
        } catch (Exception ignored) {}
        return null;
    }

    /**
     * 获取操作日志列表
     */
    @GetMapping
    @Operation(summary = "获取操作日志列表", description = "分页获取操作日志，支持按操作类型、用户名、时间范围筛选")
    public ResponseEntity<ApiResponse<?>> getOperationLogs(
            @RequestHeader("Authorization") String token,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {

        try {
            User currentUser = resolveCurrentUser(token);
            if (currentUser == null) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("未认证或用户不存在")
                        .data(null)
                        .build());
            }

            ApiResponse<?> response = operationLogService.getOperationLogs(
                    currentUser, operationType, userName, startTime, endTime, page, size);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("获取操作日志失败: {}", e.getMessage(), e);
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }
}