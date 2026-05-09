package cn.edu.zjut.controller;

import cn.edu.zjut.bean.EmployeeProfile;
import cn.edu.zjut.entity.User;
import cn.edu.zjut.repository.EmployeeProfileRepository;
import cn.edu.zjut.service.AuthService;
import cn.edu.zjut.service.EmployeeProfileService;
import cn.edu.zjut.service.dto.request.CreateEmployeeProfileRequest;
import cn.edu.zjut.service.dto.request.UpdateEmployeeProfileRequest;
import cn.edu.zjut.service.dto.response.ApiResponse;
import cn.edu.zjut.service.dto.response.EmployeeProfileResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/employee-profiles")
@RequiredArgsConstructor
@Tag(name = "Employee Profiles 员工档案", description = "员工档案的增删改查")
public class EmployeeProfileController {

    private final EmployeeProfileService employeeProfileService;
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
     * 创建员工档案
     */
    @Operation(summary = "创建员工档案", description = "HR或管理员创建员工档案")
    @PostMapping
    public ResponseEntity<ApiResponse<?>> createEmployeeProfile(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody CreateEmployeeProfileRequest request) {
        try {
            // 从Token中获取当前用户信息
            User currentUser = resolveCurrentUser(token);
            if (currentUser == null) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("用户不存在")
                        .data(null)
                        .build());
            }

            ApiResponse<?> response = employeeProfileService.createEmployeeProfile(request, currentUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("创建员工档案失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 获取员工档案列表
     */
    @Operation(summary = "获取员工档案列表", description = "获取当前用户所在公司的员工档案列表")
    @GetMapping
    public ResponseEntity<ApiResponse<?>> getEmployeeProfiles(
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

            ApiResponse<?> response = employeeProfileService.getEmployeeProfiles(currentUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("获取员工档案列表失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 获取员工档案详情
     */
    @Operation(summary = "获取员工档案详情", description = "按ID获取本公司员工档案详情")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getEmployeeProfileById(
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

            ApiResponse<?> response = employeeProfileService.getEmployeeProfileById(id, currentUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("获取员工档案详情失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 更新员工档案（仅HR）
     */
    @Operation(summary = "更新员工档案", description = "仅HR可修改本公司员工档案的基础信息")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateEmployeeProfile(
            @RequestHeader("Authorization") String token,
            @PathVariable Integer id,
            @Valid @RequestBody UpdateEmployeeProfileRequest request) {
        try {
            User currentUser = resolveCurrentUser(token);
            if (currentUser == null) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("未认证或用户不存在")
                        .data(null)
                        .build());
            }

            ApiResponse<?> response = employeeProfileService.updateEmployeeProfile(id, request, currentUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("更新员工档案失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 删除员工档案（仅管理员）
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteEmployeeProfile(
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

            ApiResponse<?> response = employeeProfileService.deleteEmployeeProfile(id, currentUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("删除员工档案失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }
    private final EmployeeProfileRepository employeeProfileRepository;

    /**
     * 获取所有公司名称列表（排除当前用户所在公司）
     */
    @GetMapping("/companies")
    public ResponseEntity<ApiResponse<List<String>>> getAllCompanies(
            @RequestHeader("Authorization") String token) {
        try {
            User currentUser = resolveCurrentUser(token);
            if (currentUser == null) {
                return ResponseEntity.ok(ApiResponse.<List<String>>builder()
                        .success(false)
                        .message("未认证或用户不存在")
                        .data(null)
                        .build());
            }

            // 从数据库获取所有公司名称并去重
            List<String> companies = employeeProfileService.getAllCompanies()
                    .stream()
                    .distinct()
                    .filter(company -> !company.equals(currentUser.getCompanyName()))
                    .sorted()
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.<List<String>>builder()
                    .success(true)
                    .message("获取公司名称列表成功")
                    .data(companies)
                    .build());

        } catch (Exception e) {
            log.error("获取公司名称列表失败: {}", e.getMessage(), e);
            return ResponseEntity.ok(ApiResponse.<List<String>>builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 根据公司名称获取员工列表
     */
    @GetMapping("/by-company")
    public ResponseEntity<ApiResponse<List<EmployeeProfileResponse>>> getEmployeesByCompany(
            @RequestHeader("Authorization") String token,
            @RequestParam String companyName) {
        try {
            User currentUser = resolveCurrentUser(token);
            if (currentUser == null) {
                return ResponseEntity.ok(ApiResponse.<List<EmployeeProfileResponse>>builder()
                        .success(false)
                        .message("未认证或用户不存在")
                        .data(null)
                        .build());
            }

            if (companyName.equals(currentUser.getCompanyName())) {
                return ResponseEntity.ok(ApiResponse.<List<EmployeeProfileResponse>>builder()
                        .success(false)
                        .message("不能查询本公司的员工")
                        .data(null)
                        .build());
            }

            List<EmployeeProfileResponse> employees = employeeProfileService
                    .getEmployeesByCompany(companyName);

            return ResponseEntity.ok(ApiResponse.<List<EmployeeProfileResponse>>builder()
                    .success(true)
                    .message("获取员工列表成功")
                    .data(employees)
                    .build());

        } catch (Exception e) {
            log.error("获取员工列表失败: {}", e.getMessage(), e);
            return ResponseEntity.ok(ApiResponse.<List<EmployeeProfileResponse>>builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }


}

