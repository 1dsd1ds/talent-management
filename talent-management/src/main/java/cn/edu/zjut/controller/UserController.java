package cn.edu.zjut.controller;

import cn.edu.zjut.service.dto.request.CreateUserRequest;
import cn.edu.zjut.service.dto.request.SystemManageUserRequest;
import cn.edu.zjut.service.dto.request.UpdateUserRequest;
import cn.edu.zjut.service.dto.response.ApiResponse;
import cn.edu.zjut.entity.User;
import cn.edu.zjut.repository.UserRepository;
import cn.edu.zjut.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final AuthService authService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * 获取当前用户的完整信息
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCurrentUser(
            @RequestHeader("Authorization") String token) {

        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            String username = authService.getUsernameFromToken(token);

            if (username == null) {
                return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("无法从Token中获取用户名")
                        .data(null)
                        .build());
            }

            // 从数据库查询完整用户信息
            Optional<User> userOptional = userRepository.findByUsername(username);

            if (userOptional.isEmpty()) {
                return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("用户不存在")
                        .data(null)
                        .build());
            }

            User user = userOptional.get();

            // 构建完整的用户信息
            Map<String, Object> userInfo = buildUserInfo(user);

            return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("获取用户信息成功")
                    .data(userInfo)
                    .build());

        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("获取用户信息失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/update")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateUserInfo(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody UpdateUserRequest request) {

        try {
            // 提取并验证Token
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            String username = authService.getUsernameFromToken(token);

            if (username == null) {
                return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("无法从Token中获取用户名")
                        .data(null)
                        .build());
            }

            Optional<User> userOptional = userRepository.findByUsername(username);

            if (userOptional.isEmpty()) {
                return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("用户不存在")
                        .data(null)
                        .build());
            }

            User user = userOptional.get();

            boolean hasChanges = false;
            Map<String, String> updatedFields = new HashMap<>();

            // 更新基本信息
            if (request.getRealName() != null && !request.getRealName().equals(user.getRealName())) {
                user.setRealName(request.getRealName());
                updatedFields.put("realName", request.getRealName());
                hasChanges = true;
            }

            if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
                // 检查邮箱是否已被其他用户使用
                Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
                if (existingUser.isPresent() && !existingUser.get().getId().equals(user.getId())) {
                    return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                            .success(false)
                            .message("邮箱已被其他用户使用")
                            .data(null)
                            .build());
                }
                user.setEmail(request.getEmail());
                updatedFields.put("email", request.getEmail());
                hasChanges = true;
            }

            if (request.getPhone() != null && !request.getPhone().equals(user.getPhone())) {
                user.setPhone(request.getPhone());
                updatedFields.put("phone", request.getPhone());
                hasChanges = true;
            }

            if (request.getDepartment() != null && !request.getDepartment().equals(user.getDepartment())) {
                user.setDepartment(request.getDepartment());
                updatedFields.put("department", request.getDepartment());
                hasChanges = true;
            }

            if (request.getPosition() != null && !request.getPosition().equals(user.getPosition())) {
                user.setPosition(request.getPosition());
                updatedFields.put("position", request.getPosition());
                hasChanges = true;
            }

            // 处理密码修改
            if (request.getNewPassword() != null && !request.getNewPassword().isEmpty()) {
                if (request.getOldPassword() == null || request.getOldPassword().isEmpty()) {
                    return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                            .success(false)
                            .message("修改密码需要提供原密码")
                            .data(null)
                            .build());
                }

                // 验证原密码
                if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
                    return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                            .success(false)
                            .message("原密码错误")
                            .data(null)
                            .build());
                }

                // 验证新密码强度（可选）
                if (request.getNewPassword().length() < 6) {
                    return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                            .success(false)
                            .message("新密码至少需要6位")
                            .data(null)
                            .build());
                }

                // 更新密码
                user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
                updatedFields.put("password", "已修改");
                hasChanges = true;
            }

            if (!hasChanges) {
                return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                        .success(true)
                        .message("未检测到任何修改")
                        .data(null)
                        .build());
            }

            // 保存更新
            userRepository.save(user);

            // 构建响应
            Map<String, Object> result = new HashMap<>();
            result.put("message", "用户信息更新成功");
            result.put("updatedFields", updatedFields.keySet());
            result.put("userInfo", buildUserInfo(user));

            return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("更新成功")
                    .data(result)
                    .build());

        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("更新失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 构建用户信息响应
     */
    private Map<String, Object> buildUserInfo(User user) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("realName", user.getRealName());
        userInfo.put("email", user.getEmail());
        userInfo.put("phone", user.getPhone());
        userInfo.put("role", user.getRole());
        userInfo.put("companyName", user.getCompanyName());
        userInfo.put("department", user.getDepartment());
        userInfo.put("position", user.getPosition());
        userInfo.put("status", user.getStatus());
        userInfo.put("lastLoginAt", user.getLastLoginAt());
        userInfo.put("createdAt", user.getCreatedAt());

        // 企业详细信息
        Map<String, Object> companyInfo = new HashMap<>();
        companyInfo.put("name", user.getCompanyName());
        companyInfo.put("unifiedSocialCredit", user.getUnifiedSocialCredit());
        companyInfo.put("industry", user.getIndustry());
        companyInfo.put("contactPerson", user.getCompanyContactPerson());
        companyInfo.put("contactPhone", user.getCompanyContactPhone());
        companyInfo.put("email", user.getCompanyEmail());
        companyInfo.put("address", user.getCompanyAddress());

        userInfo.put("companyInfo", companyInfo);

        return userInfo;
    }

    /**
     * 获取用户配置信息
     */
    @GetMapping("/config")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserConfig(
            @RequestHeader("Authorization") String token) {

        try {
            Map<String, Object> config = new HashMap<>();

            config.put("theme", "light");
            config.put("language", "zh-CN");
            config.put("notifications", true);
            config.put("autoSave", true);
            config.put("pageSize", 20);

            return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("获取用户配置成功")
                    .data(config)
                    .build());

        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("获取用户配置失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 更新用户配置信息
     */
    @PutMapping("/config")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateUserConfig(
            @RequestHeader("Authorization") String token,
            @RequestBody Map<String, Object> configData) {

        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            String username = authService.getUsernameFromToken(token);

            if (username == null) {
                return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("无法从Token中获取用户名")
                        .data(null)
                        .build());
            }

            // 这里可以保存用户配置到数据库，目前只返回接收到的配置
            Map<String, Object> result = new HashMap<>();
            result.put("message", "用户配置已更新");
            result.put("updatedConfig", configData);

            return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("更新成功")
                    .data(result)
                    .build());

        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("更新配置失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 注销用户账号（软删除）
     */
    @DeleteMapping("/deactivate")
    public ResponseEntity<ApiResponse<Map<String, Object>>> deactivateAccount(
            @RequestHeader("Authorization") String token,
            @RequestBody(required = false) Map<String, String> requestData) {

        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            String username = authService.getUsernameFromToken(token);

            if (username == null) {
                return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("无法从Token中获取用户名")
                        .data(null)
                        .build());
            }

            Optional<User> userOptional = userRepository.findByUsername(username);

            if (userOptional.isEmpty()) {
                return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("用户不存在")
                        .data(null)
                        .build());
            }
            User user = userOptional.get();

            // 如果是管理员用户，不能注销（或者需要特殊处理）
            if ("admin".equals(user.getRole())) {
                return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("管理员账号不能注销")
                        .data(null)
                        .build());
            }

            // 软删除：将用户状态设为inactive
            user.setStatus("inactive");
            userRepository.save(user);

            Map<String, Object> result = new HashMap<>();
            result.put("message", "账号已注销成功");
            result.put("username", user.getUsername());
            result.put("deactivatedAt", System.currentTimeMillis());

            return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("账号注销成功")
                    .data(result)
                    .build());

        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("注销失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 上传用户头像（简化版，返回URL）
     */
    @PostMapping("/avatar")
    public ResponseEntity<ApiResponse<Map<String, Object>>> uploadAvatar(
            @RequestHeader("Authorization") String token,
            @RequestBody(required = false) String avatarUrl) {

        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            String username = authService.getUsernameFromToken(token);

            if (username == null) {
                return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("无法从Token中获取用户名")
                        .data(null)
                        .build());
            }

            // 在实际应用中，这里应该处理文件上传，返回文件URL
            // 这里简化为返回接收到的URL
            Map<String, Object> result = new HashMap<>();
            result.put("avatarUrl", avatarUrl != null ? avatarUrl : "https://example.com/default-avatar.png");
            result.put("message", "头像更新成功");

            return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("头像上传成功")
                    .data(result)
                    .build());

        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("头像上传失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }
    /**
     * 获取用户列表（系统管理） - 仅限管理员
     */
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<?>> getUserList(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status) {

        try {
            // 验证管理员权限
            if (!isAdmin(token)) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("权限不足，只有管理员可以访问")
                        .data(null)
                        .build());
            }

            // 获取所有用户
            List<User> allUsers = userRepository.findAll();

            // 过滤条件
            List<User> filteredUsers = allUsers.stream()
                    .filter(user -> username == null || user.getUsername().contains(username))
                    .filter(user -> realName == null || (user.getRealName() != null && user.getRealName().contains(realName)))
                    .filter(user -> role == null || user.getRole().equals(role))
                    .filter(user -> status == null || user.getStatus().equals(status))
                    .collect(Collectors.toList());

            // 分页处理
            int total = filteredUsers.size();
            int start = page * size;
            int end = Math.min(start + size, total);

            List<User> pageData = start >= end ? List.of() :
                    filteredUsers.subList(start, end);

            // 转换为DTO格式
            List<Map<String, Object>> userList = pageData.stream()
                    .map(this::convertToUserDTO)
                    .collect(Collectors.toList());

            // 构建分页结果
            Map<String, Object> result = new HashMap<>();
            result.put("list", userList);
            result.put("total", total);
            result.put("page", page);
            result.put("size", size);
            result.put("pages", (int) Math.ceil((double) total / size));

            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .message("获取用户列表成功")
                    .data(result)
                    .build());

        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 创建用户（系统管理） - 仅限管理员
     */
    @PostMapping("/users")
    public ResponseEntity<ApiResponse<?>> createUser(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody CreateUserRequest request) {

        try {
            // 验证管理员权限
            if (!isAdmin(token)) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("权限不足")
                        .data(null)
                        .build());
            }

            // 检查用户名是否已存在
            if (userRepository.existsByUsername(request.getUsername())) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("用户名已存在")
                        .data(null)
                        .build());
            }

            // 创建新用户实体
            User user = new User();
            user.setUsername(request.getUsername());
            user.setRealName(request.getRealName());
            user.setEmail(request.getEmail());
            user.setPhone(request.getPhone());
            user.setCompanyName(request.getCompanyName());
            user.setDepartment(request.getDepartment());
            user.setPosition(request.getPosition());
            user.setRole(request.getRole());
            user.setStatus("active");

            // 密码加密存储
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
            user.setCreatedAt(java.time.LocalDateTime.now());

            User savedUser = userRepository.save(user);

            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .message("用户创建成功")
                    .data(convertToUserDTO(savedUser))
                    .build());

        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("创建失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 更新用户（系统管理） - 仅限管理员
     */
    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponse<?>> updateUser(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id,
            @Valid @RequestBody SystemManageUserRequest request) {

        try {
            // 验证管理员权限
            if (!isAdmin(token)) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("权限不足")
                        .data(null)
                        .build());
            }

            // 检查用户是否存在
            User existingUser = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            // 更新字段（不更新密码）
            existingUser.setRealName(request.getRealName());
            existingUser.setEmail(request.getEmail());
            existingUser.setPhone(request.getPhone());
            existingUser.setCompanyName(request.getCompanyName());
            existingUser.setDepartment(request.getDepartment());
            existingUser.setPosition(request.getPosition());
            existingUser.setRole(request.getRole());
            existingUser.setStatus(request.getStatus());
            existingUser.setUpdatedAt(java.time.LocalDateTime.now());

            User savedUser = userRepository.save(existingUser);

            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .message("用户更新成功")
                    .data(convertToUserDTO(savedUser))
                    .build());

        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("更新失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 删除用户（系统管理） - 仅限管理员
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<?>> deleteUser(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id) {

        try {
            // 验证管理员权限
            if (!isAdmin(token)) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("权限不足")
                        .data(null)
                        .build());
            }

            // 不能删除自己
            String currentUsername = authService.getUsernameFromToken(
                    token.startsWith("Bearer ") ? token.substring(7) : token);
            User currentUser = userRepository.findByUsername(currentUsername)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            if (currentUser.getId().equals(id)) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("不能删除自己")
                        .data(null)
                        .build());
            }

            // 检查用户是否存在
            if (!userRepository.existsById(id)) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("用户不存在")
                        .data(null)
                        .build());
            }

            userRepository.deleteById(id);

            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .message("用户删除成功")
                    .data(null)
                    .build());

        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("删除失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 重置密码（系统管理） - 仅限管理员
     */
    @PostMapping("/users/{id}/reset-password")
    public ResponseEntity<ApiResponse<?>> resetPassword(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        try {
            // 验证管理员权限
            if (!isAdmin(token)) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("权限不足")
                        .data(null)
                        .build());
            }

            String newPassword = request.get("newPassword");
            if (newPassword == null || newPassword.isEmpty()) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("新密码不能为空")
                        .data(null)
                        .build());
            }

            // 检查用户是否存在
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            // 密码加密
            user.setPasswordHash(passwordEncoder.encode(newPassword));
            userRepository.save(user);

            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .message("密码重置成功")
                    .data(null)
                    .build());

        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("重置失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }
    /**
     * 验证当前用户是否为管理员
     */
    private boolean isAdmin(String token) {
        try {
            String jwtToken = token.startsWith("Bearer ") ? token.substring(7) : token;
            String username = authService.getUsernameFromToken(jwtToken);
            if (username == null) return false;

            User user = userRepository.findByUsername(username).orElse(null);
            return user != null && "admin".equals(user.getRole());
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 将User实体转换为DTO
     */
    private Map<String, Object> convertToUserDTO(User user) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("id", user.getId());
        dto.put("username", user.getUsername());
        dto.put("realName", user.getRealName());
        dto.put("email", user.getEmail());
        dto.put("phone", user.getPhone());
        dto.put("role", user.getRole());
        dto.put("companyName", user.getCompanyName());
        dto.put("department", user.getDepartment());
        dto.put("position", user.getPosition());
        dto.put("status", user.getStatus());
        dto.put("createdAt", user.getCreatedAt());
        dto.put("updatedAt", user.getUpdatedAt());
        return dto;
    }
}