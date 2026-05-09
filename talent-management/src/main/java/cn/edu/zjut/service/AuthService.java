package cn.edu.zjut.service;

import cn.edu.zjut.bean.EmployeeProfile;
import cn.edu.zjut.security.config.JwtConfig;
import cn.edu.zjut.service.dto.request.LoginRequest;
import cn.edu.zjut.service.dto.request.RegisterRequest;
import cn.edu.zjut.service.dto.response.LoginResponse;
import cn.edu.zjut.repository.EmployeeProfileRepository;
import cn.edu.zjut.service.dto.request.RefreshTokenRequest;
import cn.edu.zjut.entity.User;
import cn.edu.zjut.repository.UserRepository;
import cn.edu.zjut.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final JwtConfig jwtConfig;
    private final PermissionService permissionService;
    private final EmployeeProfileRepository employeeProfileRepository;
    /**
     * 用户登录
     */
    public LoginResponse login(LoginRequest request) {
        try {
            Optional<User> userOptional = userRepository.findByUsername(request.getUsername());

            if (userOptional.isEmpty()) {
                return LoginResponse.builder()
                        .success(false)
                        .message("用户不存在")
                        .build();
            }

            User user = userOptional.get();

            // 验证密码
            if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
                log.warn("密码验证失败，用户名: {}", request.getUsername());
                return LoginResponse.builder()
                        .success(false)
                        .message("密码错误")
                        .build();
            }

            // 检查用户状态
            if ("inactive".equals(user.getStatus())) {
                return LoginResponse.builder()
                        .success(false)
                        .message("用户已被禁用")
                        .build();
            }
            // 更新最后登录时间
            user.setLastLoginAt(LocalDateTime.now());
            userRepository.save(user);

            // 生成访问令牌
            // 在login方法中修改Token生成
            String accessToken = jwtUtil.generateTokenWithUserInfo(
                    user.getUsername(),
                    user.getRole(),
                    user.getCompanyName(),
                    permissionService.getUserPermissions(user) // 添加权限
            );

            // 生成刷新令牌
            String refreshToken = jwtUtil.generateRefreshToken(user.getUsername());

            log.info("用户登录成功: {}, 角色: {}", user.getUsername(), user.getRole());
            Long employeeProfileId = null;
            // 通过(公司名, 真实姓名)查询
            Optional<EmployeeProfile> profileOpt = employeeProfileRepository
                    .findByCompanyNameAndRealName(user.getCompanyName(), user.getRealName());

            if (profileOpt.isPresent()) {
                employeeProfileId = profileOpt.get().getId().longValue();
                // 如果用户表的 employeeProfileId 为空，自动更新
                if (user.getEmployeeProfileId() == null) {
                    user.setEmployeeProfileId(employeeProfileId);
                    userRepository.save(user);
                    log.info("自动更新用户employeeProfileId: userId={}, profileId={}", user.getId(), employeeProfileId);
                }
            } else {
                log.warn("未找到员工档案: company={}, realName={}, username={}",
                        user.getCompanyName(), user.getRealName(), user.getUsername());
            }
            return LoginResponse.builder()
                    .success(true)
                    .message("登录成功")
                    .token(accessToken)
                    .refreshToken(refreshToken)
                    .username(user.getUsername())
                    .role(user.getRole()) // 直接返回 String
                    .companyName(user.getCompanyName())
                    .employeeProfileId(employeeProfileId)
                    .email(user.getEmail())
                    .build();

        } catch (Exception e) {
            log.error("登录失败: {}", e.getMessage(), e);
            return LoginResponse.builder()
                    .success(false)
                    .message("登录失败: " + e.getMessage())
                    .build();
        }
    }

    /**
     * 用户注册
     */
    public LoginResponse register(RegisterRequest request) {
        try {
            // 检查用户名是否已存在
            if (userRepository.existsByUsername(request.getUsername())) {
                return LoginResponse.builder()
                        .success(false)
                        .message("用户名已存在")
                        .build();
            }

            User user = new User();
            user.setUsername(request.getUsername());
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

            // 设置真实姓名
            if (request.getRealName() != null && !request.getRealName().isEmpty()) {
                user.setRealName(request.getRealName());
            } else {
                user.setRealName(request.getUsername());
            }

            // 设置角色，如果未提供则默认为 employee
            if (request.getRole() != null && !request.getRole().isEmpty()) {
                user.setRole(request.getRole());
            } else {
                user.setRole("employee");
            }

            // 设置公司信息
            user.setCompanyName(request.getCompanyName());
            user.setUnifiedSocialCredit(request.getUnifiedSocialCredit());
            user.setIndustry(request.getIndustry());
            user.setScale(request.getScale());
            user.setCompanyContactPerson(request.getRealName()); // 注册用户作为企业联系人
            user.setCompanyAddress(request.getCompanyAddress());
            user.setStatus("active");

            // 设置可选字段
            if (request.getEmail() != null && !request.getEmail().isEmpty()) {
                user.setEmail(request.getEmail());
            }

            if (request.getPhone() != null && !request.getPhone().isEmpty()) {
                user.setPhone(request.getPhone());
            }

            if (request.getDepartment() != null && !request.getDepartment().isEmpty()) {
                user.setDepartment(request.getDepartment());
            }

            if (request.getPosition() != null && !request.getPosition().isEmpty()) {
                user.setPosition(request.getPosition());
            }

            userRepository.save(user);

            return LoginResponse.builder()
                    .success(true)
                    .message("注册成功")
                    .username(user.getUsername())
                    .role(user.getRole())
                    .companyName(user.getCompanyName())
                    .build();

        } catch (Exception e) {
            log.error("注册失败: {}", e.getMessage(), e);
            return LoginResponse.builder()
                    .success(false)
                    .message("注册失败: " + e.getMessage())
                    .build();
        }
    }

    /**
     * 刷新Token
     */
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        try {
            String refreshToken = request.getRefreshToken();

            if (!jwtUtil.validateToken(refreshToken)) {
                return LoginResponse.builder()
                        .success(false)
                        .message("刷新Token无效或已过期")
                        .build();
            }

            String username = jwtUtil.getUsernameFromToken(refreshToken);

            Optional<User> userOptional = userRepository.findByUsername(username);
            if (userOptional.isEmpty()) {
                return LoginResponse.builder()
                        .success(false)
                        .message("用户不存在")
                        .build();
            }

            User user = userOptional.get();

            if ("inactive".equals(user.getStatus())) {
                return LoginResponse.builder()
                        .success(false)
                        .message("用户已被禁用")
                        .build();
            }

            // 生成新的访问令牌
            // 在login方法中修改Token生成
            String newAccessToken = jwtUtil.generateTokenWithUserInfo(
                    user.getUsername(),
                    user.getRole(),
                    user.getCompanyName(),
                    permissionService.getUserPermissions(user) // 添加权限
            );

            // 生成新的刷新令牌
            String newRefreshToken = jwtUtil.generateRefreshToken(user.getUsername());

            log.info("Token刷新成功，用户: {}", username);

            return LoginResponse.builder()
                    .success(true)
                    .message("Token刷新成功")
                    .token(newAccessToken)
                    .refreshToken(newRefreshToken)
                    .username(user.getUsername())
                    .role(user.getRole())
                    .companyName(user.getCompanyName())
                    .build();

        } catch (Exception e) {
            log.error("刷新Token失败: {}", e.getMessage(), e);
            return LoginResponse.builder()
                    .success(false)
                    .message("刷新Token失败: " + e.getMessage())
                    .build();
        }
    }

    /**
     * 验证Token - 返回Map包含详细验证结果
     */
    public Map<String, Object> validateToken(String token) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean isValid = jwtUtil.validateToken(token);
            result.put("valid", isValid);

            if (isValid) {
                String username = jwtUtil.getUsernameFromToken(token);
                String role = jwtUtil.getUserRoleFromToken(token);
                String company = jwtUtil.getCompanyFromToken(token);
                long remainingTime = jwtUtil.getRemainingTime(token);

                result.put("username", username);
                result.put("role", role);
                result.put("company", company);
                result.put("remainingTime", remainingTime);

                // 检查用户是否存在且状态正常
                Optional<User> userOptional = userRepository.findByUsername(username);
                if (userOptional.isPresent()) {
                    User user = userOptional.get();
                    result.put("userExists", true);
                    result.put("userActive", "active".equals(user.getStatus()));
                    result.put("userDetails", new HashMap<String, Object>() {{
                        put("id", user.getId());
                        put("realName", user.getRealName());
                        put("email", user.getEmail());
                        put("department", user.getDepartment());
                    }});
                } else {
                    result.put("userExists", false);
                    result.put("userActive", false);
                }
            }

            result.put("success", true);
            result.put("message", "Token验证完成");

        } catch (Exception e) {
            result.put("success", false);
            result.put("valid", false);
            result.put("message", "Token验证失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 从Token中获取用户名
     */
    public String getUsernameFromToken(String token) {
        try {
            return jwtUtil.getUsernameFromToken(token);
        } catch (Exception e) {
            log.error("从Token获取用户名失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 从Token中获取用户信息（包含用户名、角色、公司等）
     */
    public Map<String, Object> getUserInfoFromToken(String token) {
        Map<String, Object> userInfo = new HashMap<>();

        try {
            String username = jwtUtil.getUsernameFromToken(token);
            String role = jwtUtil.getUserRoleFromToken(token);
            String company = jwtUtil.getCompanyFromToken(token);

            userInfo.put("username", username);
            userInfo.put("role", role);
            userInfo.put("company", company);
            userInfo.put("valid", true);

            // 从数据库获取更详细的用户信息
            Optional<User> userOptional = userRepository.findByUsername(username);
            if (userOptional.isPresent()) {
                User user = userOptional.get();
                userInfo.put("id", user.getId());
                userInfo.put("realName", user.getRealName());
                userInfo.put("email", user.getEmail());
                userInfo.put("phone", user.getPhone());
                userInfo.put("department", user.getDepartment());
                userInfo.put("position", user.getPosition());
                userInfo.put("status", user.getStatus());
                userInfo.put("lastLoginAt", user.getLastLoginAt());
            }

        } catch (Exception e) {
            userInfo.put("valid", false);
            userInfo.put("error", e.getMessage());
        }

        return userInfo;
    }

    /**
     * 获取JWT配置信息
     */
    public Map<String, Object> getJwtConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("expiration", jwtConfig.getExpiration());
        config.put("refreshExpiration", jwtConfig.getRefreshExpiration());
        config.put("enableRefreshToken", jwtConfig.getEnableRefreshToken());
        config.put("allowMultiDeviceLogin", jwtConfig.getAllowMultiDeviceLogin());
        config.put("issuer", jwtConfig.getIssuer());
        config.put("audience", jwtConfig.getAudience());
        config.put("tokenHeader", jwtConfig.getTokenHeader());
        config.put("tokenPrefix", jwtConfig.getTokenPrefix());
        return config;
    }
    /**
     * 根据用户名获取用户实体
     */
    public User getUserByUsername(String username) {
        Optional<User> userOptional = userRepository.findByUsername(username);
        return userOptional.orElse(null);
    }

    public User getUserByToken(String token) {
        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String username = getUsernameFromToken(token);
            return getUserByUsername(username);
        } catch (Exception e) {
            log.error("从Token获取用户失败: {}", e.getMessage());
            return null;
        }
    }
}