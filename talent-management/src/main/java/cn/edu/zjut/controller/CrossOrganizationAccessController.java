package cn.edu.zjut.controller;

import cn.edu.zjut.entity.User;
import cn.edu.zjut.service.AuthService;
import cn.edu.zjut.service.CrossOrganizationAccessService;
import cn.edu.zjut.service.dto.request.CrossOrganizationAccessRequest;
import cn.edu.zjut.service.dto.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/cross-organization-access")
@RequiredArgsConstructor
@Tag(name = "Cross Organization Access 跨组织访问", description = "跨组织访问申请、审批与令牌查看")
public class CrossOrganizationAccessController {

    private final CrossOrganizationAccessService accessService;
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
     * 通过访问令牌查看员工档案
     */
    @Operation(summary = "通过令牌查看员工档案", description = "公开或携带JWT访问，若已认证将记录查看人操作日志")
    @GetMapping("/token/{token}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> viewProfileByToken(
            @PathVariable String token,
            @RequestHeader(value = "Authorization", required = false) String authToken) {

        try {
            User viewer = null;
            if (authToken != null && authToken.startsWith("Bearer ")) {
                try {
                    String jwtToken = authToken.substring(7);
                    Map<String, Object> userInfo = authService.getUserInfoFromToken(jwtToken);
                    if (Boolean.TRUE.equals(userInfo.get("valid"))) {
                        String username = (String) userInfo.get("username");
                        viewer = authService.getUserByUsername(username);
                    }
                } catch (Exception ignored) { }
            }

            // ✅ 确保返回类型匹配
            ApiResponse<Map<String, Object>> response = accessService.viewProfileByToken(token, viewer);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("查看失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }
    /**
     * 申请跨组织访问（HR/管理员）
     */
    @Operation(summary = "申请跨组织访问", description = "HR或管理员发起跨组织访问申请")
    @PostMapping("/request")
    public ResponseEntity<ApiResponse<?>> requestAccess(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody CrossOrganizationAccessRequest request) {
        try {
            User currentUser = resolveCurrentUser(token);
            if (currentUser == null) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("未认证或用户不存在")
                        .data(null)
                        .build());
            }
            return ResponseEntity.ok(accessService.requestAccess(request, currentUser));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("申请失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 审批跨组织访问（管理员）
     */
    @Operation(summary = "审批跨组织访问", description = "目标公司管理员审批访问申请")
    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<?>> approveAccess(
            @RequestHeader("Authorization") String token,
            @PathVariable Integer id,
            @RequestParam boolean approve,
            @RequestParam(required = false) String notes) {
        try {
            User approver = resolveCurrentUser(token);
            if (approver == null) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("未认证或用户不存在")
                        .data(null)
                        .build());
            }
            return ResponseEntity.ok(accessService.approveAccess(id, approve, notes, approver));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("审批失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 获取待我审批的访问申请（管理员）
     */
    @Operation(summary = "获取待审批列表", description = "目标公司的管理员查看待审批的访问申请")
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<?>> getPendingRequests(
            @RequestHeader("Authorization") String token) {
        try {
            User currentUser = resolveCurrentUser(token);
            if (currentUser == null) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("未认证或用户不存在")
                        .data(null)
                        .build());
            }
            return ResponseEntity.ok(accessService.getPendingAccessRequests(currentUser));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 获取我发起的访问申请列表
     */
    @Operation(summary = "获取我的申请列表", description = "查看我发起的跨组织访问申请")
    @GetMapping("/mine")
    public ResponseEntity<ApiResponse<?>> getMyRequests(
            @RequestHeader("Authorization") String token) {
        try {
            User currentUser = resolveCurrentUser(token);
            if (currentUser == null) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("未认证或用户不存在")
                        .data(null)
                        .build());
            }
            return ResponseEntity.ok(accessService.getMyAccessRequests(currentUser));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }
}
