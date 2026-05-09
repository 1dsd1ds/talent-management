package cn.edu.zjut.controller;

import cn.edu.zjut.service.AuthService;
import cn.edu.zjut.service.dto.request.LoginRequest;
import cn.edu.zjut.service.dto.request.RegisterRequest;
import cn.edu.zjut.service.dto.request.RefreshTokenRequest;
import cn.edu.zjut.service.dto.response.ApiResponse;
import cn.edu.zjut.service.dto.response.LoginResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth 认证", description = "登录/注册、Token校验与刷新")
public class AuthController {

    private final AuthService authService;

    /**
     * 用户登录
     */
    @Operation(summary = "用户登录", description = "使用用户名/密码登录，返回JWT与刷新令牌")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        ApiResponse<LoginResponse> apiResponse = ApiResponse.<LoginResponse>builder()
                .success(response.isSuccess())
                .message(response.getMessage())
                .data(response)
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    @Operation(summary = "用户注册", description = "创建新用户账户，包含企业信息")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<LoginResponse>> register(@Valid @RequestBody RegisterRequest request) {
        LoginResponse response = authService.register(request);
        ApiResponse<LoginResponse> apiResponse = ApiResponse.<LoginResponse>builder()
                .success(response.isSuccess())
                .message(response.getMessage())
                .data(response)
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    /**
     * 验证Token
     */
    @Operation(summary = "校验Token", description = "校验JWT有效性并返回载荷信息")
    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<Map<String, Object>>> validateToken(@RequestHeader("Authorization") String token) {
        try {
            // 移除Bearer前缀
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            // 调用authService.validateToken，现在它返回Map<String, Object>
            Map<String, Object> validateResult = authService.validateToken(token);

            ApiResponse<Map<String, Object>> response = ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Token验证完成")
                    .data(validateResult)
                    .build();

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> errorData = new HashMap<>();
            errorData.put("valid", false);
            errorData.put("error", e.getMessage());

            ApiResponse<Map<String, Object>> response = ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Token验证失败")
                    .data(errorData)
                    .build();

            return ResponseEntity.status(401).body(response);
        }
    }

    /**
     * 刷新Token
     */
    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<LoginResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        LoginResponse response = authService.refreshToken(request);
        ApiResponse<LoginResponse> apiResponse = ApiResponse.<LoginResponse>builder()
                .success(response.isSuccess())
                .message(response.getMessage())
                .data(response)
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    /**
     * 获取JWT配置信息
     */
    @GetMapping("/config")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getJwtConfig() {
        Map<String, Object> config = authService.getJwtConfig();
        ApiResponse<Map<String, Object>> response = ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("获取JWT配置成功")
                .data(config)
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * 测试接口 - 无需认证
     */
    @GetMapping("/test")
    public ResponseEntity<ApiResponse<String>> test() {
        ApiResponse<String> response = ApiResponse.<String>builder()
                .success(true)
                .message("测试接口访问成功")
                .data("欢迎使用跨组织人才管理系统！")
                .build();
        return ResponseEntity.ok(response);
    }
    @GetMapping("/")
    public ResponseEntity<ApiResponse<Map<String, Object>>> home() {
        Map<String, Object> data = new HashMap<>();
        data.put("service", "跨组织人才管理系统");
        data.put("status", "运行正常");
        data.put("version", "1.0.0");
        data.put("time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        ApiResponse<Map<String, Object>> response = ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("欢迎使用跨组织人才管理系统")
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }
}