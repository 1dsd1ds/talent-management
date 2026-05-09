package cn.edu.zjut.controller;

import cn.edu.zjut.entity.User;
import cn.edu.zjut.service.AuthService;
import cn.edu.zjut.service.WorkEvaluationService;
import cn.edu.zjut.service.dto.request.CreateWorkEvaluationRequest;
import cn.edu.zjut.service.dto.request.UpdateWorkEvaluationRequest;
import cn.edu.zjut.service.dto.response.ApiResponse;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
@Slf4j
@RestController
@RequestMapping("/api/work-evaluations")
@RequiredArgsConstructor
@Tag(name = "Work Evaluations 工作评价", description = "工作评价的增删改查与统计")
public class WorkEvaluationController {

    private final WorkEvaluationService workEvaluationService;
    private final AuthService authService;

    private User resolveCurrentUser(String token) {
        try {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof String principal
                    && !"anonymousUser".equals(principal)) {
                return authService.getUserByUsername(principal);
            }
            if (token != null) {
                String t = token;
                if (t.startsWith("Bearer ")) t = t.substring(7);
                String username = authService.getUsernameFromToken(t);
                if (username != null) return authService.getUserByUsername(username);
            }
        } catch (Exception ignored) {}
        return null;
    }

    /**
     * 创建工作评价
     */
    @Operation(summary = "创建工作评价", description = "HR或部门经理为本公司员工创建工作评价")
    @PostMapping
    public ResponseEntity<ApiResponse<?>> createWorkEvaluation(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody CreateWorkEvaluationRequest request) {
        try {
            User currentUser = resolveCurrentUser(token);
            if (currentUser == null) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("未认证或用户不存在")
                        .data(null)
                        .build());
            }

            ApiResponse<?> response = workEvaluationService.createWorkEvaluation(request, currentUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("创建失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 更新工作评价（HR/部门经理）
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateWorkEvaluation(
            @RequestHeader("Authorization") String token,
            @PathVariable Integer id,
            @Valid @RequestBody UpdateWorkEvaluationRequest request) {
        try {
            User currentUser = resolveCurrentUser(token);
            if (currentUser == null) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("未认证或用户不存在")
                        .data(null)
                        .build());
            }

            ApiResponse<?> response = workEvaluationService.updateWorkEvaluation(id, request, currentUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("更新失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 删除工作评价（HR/部门经理）
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteWorkEvaluation(
            @RequestHeader("Authorization") String token,
            @PathVariable Integer id) {
        try {
            User currentUser = resolveCurrentUser(token);
            if (currentUser == null) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("未认证或用户不存在")
                        .data(null)
                        .build());
            }

            ApiResponse<?> response = workEvaluationService.deleteWorkEvaluation(id, currentUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("删除失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }
    /**
     * 获取工作评价列表（分页+筛选）
     */
    @GetMapping
    @Operation(summary = "获取工作评价列表", description = "分页获取工作评价列表，支持筛选和排序")
    public ResponseEntity<ApiResponse<?>> getWorkEvaluations(
            @RequestHeader("Authorization") String token,
            @RequestParam(required = false) String evaluationType,
            @RequestParam(required = false) Integer employeeProfileId,
            @RequestParam(required = false) String evaluationPeriod,
            @RequestParam(required = false) String employeeName,
            @RequestParam(required = false) String evaluatorName,
            @RequestParam(required = false) @Min(0) @Max(10) Double minScore,
            @RequestParam(required = false) @Min(0) @Max(10) Double maxScore,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(defaultValue = "evaluationDate,desc") String[] sort) {
        try {
            User currentUser = resolveCurrentUser(token);
            if (currentUser == null) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("未认证或用户不存在")
                        .data(null)
                        .build());
            }

            // 调用服务层方法
            ApiResponse<?> response = workEvaluationService.getWorkEvaluations(
                    evaluationType, evaluationPeriod, employeeName, evaluatorName,
                    minScore, maxScore, page, size, sort, currentUser,employeeProfileId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取工作评价列表失败: {}", e.getMessage(), e);
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 获取员工评价统计数据
     */
    @GetMapping("/employee/{employeeProfileId}/statistics")
    public ResponseEntity<ApiResponse<?>> getEvaluationStatistics(
            @RequestHeader("Authorization") String token,
            @PathVariable Integer employeeProfileId) {
        try {
            User currentUser = resolveCurrentUser(token);
            if (currentUser == null) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("未认证或用户不存在")
                        .data(null)
                        .build());
            }

            ApiResponse<?> response = workEvaluationService.getEvaluationStatistics(
                    employeeProfileId, currentUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }
}
