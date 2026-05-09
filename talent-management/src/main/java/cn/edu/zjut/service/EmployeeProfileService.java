package cn.edu.zjut.service;

import cn.edu.zjut.bean.EmployeeProfile;
import cn.edu.zjut.bean.EmploymentStatus;
import cn.edu.zjut.constants.PermissionConstants;
import cn.edu.zjut.entity.User;
import cn.edu.zjut.repository.EmployeeProfileRepository;
import cn.edu.zjut.repository.UserRepository;
import cn.edu.zjut.repository.WorkEvaluationRepository;
import cn.edu.zjut.service.dto.request.CreateEmployeeProfileRequest;
import cn.edu.zjut.service.dto.request.UpdateEmployeeProfileRequest;
import cn.edu.zjut.service.dto.response.ApiResponse;
import cn.edu.zjut.service.dto.response.EmployeeProfileResponse;
import cn.edu.zjut.util.DeterministicHashUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeProfileService {

    private final EmployeeProfileRepository employeeProfileRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OperationLogService operationLogService;
    private final HttpServletRequest httpServletRequest;
    private final PermissionService permissionService;
    private final WorkEvaluationRepository workEvaluationRepository;
    private final DeterministicHashUtil deterministicHashUtil;

    /**
     * 创建员工档案
     */
    @Transactional
    public ApiResponse<EmployeeProfileResponse> createEmployeeProfile(CreateEmployeeProfileRequest request, User currentUser) {
        try {
            // 权限检查：只有HR和管理员可以创建员工档案
            if (!hasPermissionToCreate(currentUser)) {
                return ApiResponse.<EmployeeProfileResponse>builder()
                        .success(false)
                        .message("权限不足，只有HR或管理员可以创建员工档案")
                        .data(null)
                        .build();
            }

            // 验证员工ID在同一公司内是否唯一
            Optional<EmployeeProfile> existingProfile = employeeProfileRepository
                    .findByCompanyNameAndEmployeeId(currentUser.getCompanyName(), request.getEmployeeId());
            if (existingProfile.isPresent()) {
                return ApiResponse.<EmployeeProfileResponse>builder()
                        .success(false)
                        .message("员工ID已存在")
                        .data(null)
                        .build();
            }

            // 对敏感信息进行确定性哈希处理（HMAC-SHA256+pepper），用于跨公司去重
            String idCardHash = deterministicHashUtil.hashIdCard(request.getIdCard());
            String phoneHash = deterministicHashUtil.hashPhone(request.getPhone());

            // 验证身份证和手机号是否重复（跨公司也需要验证）
            Optional<EmployeeProfile> idCardProfile = employeeProfileRepository.findByIdCardHash(idCardHash);
            if (idCardProfile.isPresent()) {
                return ApiResponse.<EmployeeProfileResponse>builder()
                        .success(false)
                        .message("身份证号已存在")
                        .data(null)
                        .build();
            }

            Optional<EmployeeProfile> phoneProfile = employeeProfileRepository.findByPhoneHash(phoneHash);
            if (phoneProfile.isPresent()) {
                return ApiResponse.<EmployeeProfileResponse>builder()
                        .success(false)
                        .message("手机号已存在")
                        .data(null)
                        .build();
            }

            // 创建员工档案
            EmployeeProfile profile = new EmployeeProfile();
            profile.setCompanyName(currentUser.getCompanyName());
            profile.setEmployeeId(request.getEmployeeId());
            profile.setName(request.getName());
            profile.setIdCardHash(idCardHash);
            profile.setPhoneHash(phoneHash);
            profile.setEmail(request.getEmail());
            profile.setDepartment(request.getDepartment());
            profile.setPosition(request.getPosition());
            profile.setEntryDate(request.getEntryDate());
            profile.setDepartureDate(request.getDepartureDate());
            profile.setEmploymentStatus(request.getEmploymentStatus());
            profile.setCreatedBy(currentUser);
            profile.setUpdatedBy(currentUser);
            profile.setCreatedAt(LocalDateTime.now());
            profile.setUpdatedAt(LocalDateTime.now());

            EmployeeProfile savedProfile = employeeProfileRepository.save(profile);

            // 记录操作日志
            operationLogService.logEmployeeProfileCreation(currentUser, savedProfile);
            Optional<User> employeeUserOpt = userRepository.findByCompanyNameAndRealName(
                    currentUser.getCompanyName(),
                    request.getName()
            );
            if (employeeUserOpt.isPresent() && employeeUserOpt.get().getEmployeeProfileId() == null) {
                User employeeUser = employeeUserOpt.get();
                employeeUser.setEmployeeProfileId(savedProfile.getId().longValue());
                userRepository.save(employeeUser);
                log.info("自动关联员工档案到用户账号: userId={}, username={}, profileId={}",
                        employeeUser.getId(), employeeUser.getUsername(), savedProfile.getId());
            } else if (employeeUserOpt.isPresent() && employeeUserOpt.get().getEmployeeProfileId() != null) {
                log.warn("用户已关联其他档案: userId={}, profileId={}",
                        employeeUserOpt.get().getId(), employeeUserOpt.get().getEmployeeProfileId());
            } else {
                log.warn("未找到匹配的用户进行自动关联: company={}, realName={}",
                        currentUser.getCompanyName(), request.getName());
            }

            return ApiResponse.<EmployeeProfileResponse>builder()
                    .success(true)
                    .message("员工档案创建成功")
                    .data(buildProfileResponse(savedProfile))
                    .build();
        } catch (Exception e) {
            log.error("创建员工档案失败: {}", e.getMessage(), e);
            return ApiResponse.<EmployeeProfileResponse>builder()
                    .success(false)
                    .message("创建员工档案失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }

    /**
     * 更新员工档案
     */
    @Transactional
    public ApiResponse<EmployeeProfileResponse> updateEmployeeProfile(Integer id,
                                                                      UpdateEmployeeProfileRequest request,
                                                                      User currentUser) {
        try {
            // 权限检查：只有HR和部门主管可以编辑
            boolean isHR = permissionService.hasPermission(currentUser, PermissionConstants.EMPLOYEE_PROFILE_UPDATE);
            boolean isDeptManager = currentUser.getRole().equals("department_manager");

            if (!isHR && !isDeptManager) {
                log.warn("用户 {} (角色: {}) 尝试修改员工档案，但权限不足",
                        currentUser.getUsername(), currentUser.getRole());

                return ApiResponse.<EmployeeProfileResponse>builder()
                        .success(false)
                        .message("权限不足，只有HR或部门主管可修改员工档案")
                        .data(null)
                        .build();
            }

            Optional<EmployeeProfile> optional = employeeProfileRepository.findById(id);
            if (optional.isEmpty()) {
                return ApiResponse.<EmployeeProfileResponse>builder()
                        .success(false)
                        .message("员工档案不存在")
                        .data(null)
                        .build();
            }

            EmployeeProfile profile = optional.get();

            // 只能修改本公司档案
            if (!profile.getCompanyName().equals(currentUser.getCompanyName())) {
                return ApiResponse.<EmployeeProfileResponse>builder()
                        .success(false)
                        .message("无权修改其他公司员工档案")
                        .data(null)
                        .build();
            }

            // ✅ 关键：检查员工是否已离职
            if (profile.getEmploymentStatus() == EmploymentStatus.离职) {
                log.warn("尝试修改离职员工档案，员工ID: {}, 操作人: {}", id, currentUser.getUsername());
                return ApiResponse.<EmployeeProfileResponse>builder()
                        .success(false)
                        .message("该员工已离职，无法修改信息")
                        .data(null)
                        .build();
            }

            // ✅ 关键：部门主管只能编辑本部门员工
            if (isDeptManager && !isHR) {
                // 检查部门主管的部门是否与员工的部门一致
                String managerDept = currentUser.getDepartment();
                String employeeDept = profile.getDepartment();

                if (managerDept == null || employeeDept == null || !managerDept.equals(employeeDept)) {
                    log.warn("部门主管 {} 尝试编辑其他部门员工 {} (主管部门: {}, 员工部门: {})",
                            currentUser.getUsername(), profile.getName(), managerDept, employeeDept);
                    return ApiResponse.<EmployeeProfileResponse>builder()
                            .success(false)
                            .message("您只能编辑本部门的员工")
                            .data(null)
                            .build();
                }
            }

            // 按需更新字段
            if (request.getName() != null) profile.setName(request.getName());
            if (request.getEmail() != null) profile.setEmail(request.getEmail());
            if (request.getDepartment() != null) profile.setDepartment(request.getDepartment());
            if (request.getPosition() != null) profile.setPosition(request.getPosition());
            if (request.getEntryDate() != null) profile.setEntryDate(request.getEntryDate());
            if (request.getDepartureDate() != null) profile.setDepartureDate(request.getDepartureDate());
            if (request.getEmploymentStatus() != null) profile.setEmploymentStatus(request.getEmploymentStatus());

            profile.setUpdatedBy(currentUser);
            profile.setUpdatedAt(LocalDateTime.now());
            EmployeeProfile saved = employeeProfileRepository.save(profile);

            // 记录操作日志
            operationLogService.logOperation(currentUser,
                    "UPDATE_EMPLOYEE_PROFILE",
                    "employee_profiles",
                    saved.getId(),
                    "更新员工档案：" + saved.getEmployeeId() + "-" + saved.getName());

            return ApiResponse.<EmployeeProfileResponse>builder()
                    .success(true)
                    .message("员工档案更新成功")
                    .data(buildProfileResponse(saved))
                    .build();

        } catch (Exception e) {
            log.error("更新员工档案失败: {}", e.getMessage(), e);
            return ApiResponse.<EmployeeProfileResponse>builder()
                    .success(false)
                    .message("更新失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }
    /**
     * 删除员工档案（仅管理员可操作，且需同公司，且无评价引用）
     */
    @Transactional
    public ApiResponse<Object> deleteEmployeeProfile(Integer id, User currentUser) {
        try {
            // 权限：管理员
            if (!permissionService.hasPermission(currentUser, PermissionConstants.EMPLOYEE_PROFILE_DELETE)) {
                return ApiResponse.builder()
                        .success(false)
                        .message("权限不足，只有管理员可删除员工档案")
                        .data(null)
                        .build();
            }

            Optional<EmployeeProfile> optional = employeeProfileRepository.findById(id);
            if (optional.isEmpty()) {
                return ApiResponse.builder()
                        .success(false)
                        .message("员工档案不存在")
                        .data(null)
                        .build();
            }

            EmployeeProfile profile = optional.get();

            // 仅允许删除本公司档案
            if (!profile.getCompanyName().equals(currentUser.getCompanyName())) {
                return ApiResponse.builder()
                        .success(false)
                        .message("无权删除其他公司员工档案")
                        .data(null)
                        .build();
            }

            // 检查是否存在工作评价引用
            Long evalCount = workEvaluationRepository.countByEmployeeProfileId(profile.getId());
            if (evalCount != null && evalCount > 0) {
                return ApiResponse.builder()
                        .success(false)
                        .message("该员工存在工作评价记录，无法删除，请先处理相关评价")
                        .data(null)
                        .build();
            }

            // 删除
            employeeProfileRepository.delete(profile);

            // 操作日志
            operationLogService.logOperation(currentUser,
                    "DELETE_EMPLOYEE_PROFILE",
                    "employee_profiles",
                    profile.getId(),
                    "删除员工档案：" + profile.getEmployeeId() + "-" + profile.getName());

            return ApiResponse.builder()
                    .success(true)
                    .message("员工档案删除成功")
                    .data(null)
                    .build();
        } catch (Exception e) {
            log.error("删除员工档案失败: {}", e.getMessage(), e);
            return ApiResponse.builder()
                    .success(false)
                    .message("删除失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }

    /**
     * 检查用户是否有创建员工档案的权限
     */
    private boolean hasPermissionToCreate(User user) {
        return permissionService.hasPermission(user, PermissionConstants.EMPLOYEE_PROFILE_CREATE);
    }

    /**
     * 添加查看权限检查（当前调用方未使用，保留）
     */
    @SuppressWarnings("unused")
    private boolean hasPermissionToView(User user, EmployeeProfile profile) {
        if (profile.getCompanyName().equals(user.getCompanyName())) {
            return permissionService.hasPermission(user, PermissionConstants.EMPLOYEE_PROFILE_VIEW);
        }
        return permissionService.hasPermission(user, PermissionConstants.EMPLOYEE_PROFILE_VIEW_WITH_ACCESS_CODE);
    }

    /**
     * 员工查看自己档案（示例保留）
     */
    public boolean canEmployeeViewOwnProfile(User user, Integer profileId) {
        if (!permissionService.hasPermission(user, PermissionConstants.EMPLOYEE_PROFILE_VIEW)) {
            return false;
        }
        Optional<EmployeeProfile> profileOptional = employeeProfileRepository.findById(profileId);
        if (profileOptional.isPresent()) {
            // 可在此实现用户与档案关联校验
            EmployeeProfile profile = profileOptional.get();
            // 示例：检查员工ID是否匹配（需要User实体有employeeId字段）
            // 如果User没有employeeId，可能需要其他关联方式
            if (user.getEmployeeProfileId() != null &&
                    user.getEmployeeProfileId().equals(profile.getId().longValue())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 构建员工档案响应
     */
    public EmployeeProfileResponse buildProfileResponse(EmployeeProfile profile) {
        String createdByUsername = profile.getCreatedBy() != null ? profile.getCreatedBy().getUsername() : "未知";

        return EmployeeProfileResponse.builder()
                .id(profile.getId())
                .employeeId(profile.getEmployeeId())
                .name(profile.getName())
                .email(profile.getEmail())
                .department(profile.getDepartment())
                .position(profile.getPosition())
                .entryDate(profile.getEntryDate())
                .departureDate(profile.getDepartureDate())
                .employmentStatus(profile.getEmploymentStatus())
                .companyName(profile.getCompanyName())
                .createdBy(createdByUsername)
                .createdAt(profile.getCreatedAt())
                .build();
    }

    /**
     * 获取当前用户公司的所有员工档案
     */
    public ApiResponse<List<EmployeeProfileResponse>> getEmployeeProfiles(User currentUser) {
        try {
            List<EmployeeProfile> profiles = employeeProfileRepository
                    .findAllByCompanyName(currentUser.getCompanyName());

            List<EmployeeProfileResponse> responseList = profiles.stream()
                    .map(this::buildProfileResponse)
                    .collect(Collectors.toList());

            return ApiResponse.<List<EmployeeProfileResponse>>builder()
                    .success(true)
                    .message("获取员工档案列表成功")
                    .data(responseList)
                    .build();
        } catch (Exception e) {
            log.error("获取员工档案列表失败: {}", e.getMessage(), e);
            return ApiResponse.<List<EmployeeProfileResponse>>builder()
                    .success(false)
                    .message("获取员工档案列表失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }
    /**
     * 根据ID获取员工档案详情
     */
    public ApiResponse<EmployeeProfileResponse> getEmployeeProfileById(Integer id, User currentUser) {
        try {
            Optional<EmployeeProfile> profileOptional = employeeProfileRepository.findById(id);
            if (profileOptional.isEmpty()) {
                return ApiResponse.<EmployeeProfileResponse>builder()
                        .success(false)
                        .message("员工档案不存在")
                        .data(null)
                        .build();
            }

            EmployeeProfile profile = profileOptional.get();

            // 权限检查1：只能查看自己公司的员工档案
            if (!profile.getCompanyName().equals(currentUser.getCompanyName())) {
                return ApiResponse.<EmployeeProfileResponse>builder()
                        .success(false)
                        .message("无权查看该员工档案")
                        .data(null)
                        .build();
            }

            //权限检查2：员工只能查看自己的档案
            if ("employee".equals(currentUser.getRole())) {
                // 检查用户是否已关联员工档案
                if (currentUser.getEmployeeProfileId() == null) {
                    return ApiResponse.<EmployeeProfileResponse>builder()
                            .success(false)
                            .message("您尚未关联员工档案，请联系HR")
                            .data(null)
                            .build();
                }
                // 检查请求的是否是自己的档案
                if (!id.equals(currentUser.getEmployeeProfileId().intValue())) {
                    return ApiResponse.<EmployeeProfileResponse>builder()
                            .success(false)
                            .message("权限不足，您只能查看自己的档案")
                            .data(null)
                            .build();
                }
            }

            return ApiResponse.<EmployeeProfileResponse>builder()
                    .success(true)
                    .message("获取员工档案详情成功")
                    .data(buildProfileResponse(profile))
                    .build();
        } catch (Exception e) {
            log.error("获取员工档案详情失败: {}", e.getMessage(), e);
            return ApiResponse.<EmployeeProfileResponse>builder()
                    .success(false)
                    .message("获取员工档案详情失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }
    /**
     * 获取所有公司名称列表
     */
    public List<String> getAllCompanies() {
        return employeeProfileRepository.findAll()
                .stream()
                .map(EmployeeProfile::getCompanyName)
                .collect(Collectors.toList());
    }

    /**
     * 根据公司名称获取员工列表
     */
    public List<EmployeeProfileResponse> getEmployeesByCompany(String companyName) {
        List<EmployeeProfile> employees = employeeProfileRepository.findAllByCompanyName(companyName);

        return employees.stream()
                .map(this::buildProfileResponse)
                .collect(Collectors.toList());
    }
}