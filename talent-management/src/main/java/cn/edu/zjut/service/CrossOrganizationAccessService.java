package cn.edu.zjut.service;

import cn.edu.zjut.bean.AccessStatus;
import cn.edu.zjut.bean.EmployeeProfile;
import cn.edu.zjut.bean.WorkEvaluation;
import cn.edu.zjut.constants.PermissionConstants;
import cn.edu.zjut.entity.CrossOrganizationAccess;
import cn.edu.zjut.entity.User;
import cn.edu.zjut.repository.CrossOrganizationAccessRepository;
import cn.edu.zjut.repository.EmployeeProfileRepository;
import cn.edu.zjut.repository.UserRepository;
import cn.edu.zjut.repository.WorkEvaluationRepository;
import cn.edu.zjut.service.dto.request.CrossOrganizationAccessRequest;
import cn.edu.zjut.service.dto.response.ApiResponse;
import cn.edu.zjut.service.dto.response.CrossOrganizationAccessResponse;
import cn.edu.zjut.service.dto.response.EmployeeProfileResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CrossOrganizationAccessService {

    private final CrossOrganizationAccessRepository accessRepository;
    private final EmployeeProfileRepository employeeProfileRepository;
    private final UserRepository userRepository;
    private final OperationLogService operationLogService;
    private final PermissionService permissionService;
    private final WorkEvaluationRepository workEvaluationRepository;
    /**
     * 申请跨组织访问
     */
    @Transactional
    public ApiResponse<CrossOrganizationAccessResponse> requestAccess(
            CrossOrganizationAccessRequest request, User currentUser) {

        try {
            // 权限检查：只有HR和管理员可以申请跨组织访问
            if (!permissionService.hasPermission(currentUser,
                    PermissionConstants.CROSS_ORGANIZATION_ACCESS_REQUEST)) {
                return ApiResponse.<CrossOrganizationAccessResponse>builder()
                        .success(false)
                        .message("权限不足，无法申请跨组织访问")
                        .data(null)
                        .build();
            }

            // 检查目标员工是否存在
            Optional<EmployeeProfile> targetProfileOpt = employeeProfileRepository
                    .findByCompanyNameAndEmployeeId(request.getTargetCompanyName(),
                            request.getTargetEmployeeId());

            if (targetProfileOpt.isEmpty()) {
                return ApiResponse.<CrossOrganizationAccessResponse>builder()
                        .success(false)
                        .message("目标员工不存在")
                        .data(null)
                        .build();
            }

            EmployeeProfile targetProfile = targetProfileOpt.get();

            // 检查是否已有待处理或已批准的申请
            List<CrossOrganizationAccess> existingAccess = accessRepository
                    .findByRequestingCompanyNameAndTargetEmployeeProfileAndStatusIn(
                            currentUser.getCompanyName(),
                            targetProfile,
                            List.of(AccessStatus.PENDING,
                                    AccessStatus.APPROVED)
                    );

            if (!existingAccess.isEmpty()) {
                return ApiResponse.<CrossOrganizationAccessResponse>builder()
                        .success(false)
                        .message("已存在待处理或已批准的申请")
                        .data(null)
                        .build();
            }

            // 创建跨组织访问申请
            CrossOrganizationAccess access = new CrossOrganizationAccess();
            access.setRequestingCompanyName(currentUser.getCompanyName());
            access.setTargetEmployeeProfile(targetProfile);
            access.setAccessPurpose(request.getAccessPurpose());
            access.setJobPosition(request.getJobPosition());
            access.setAccessStatus(AccessStatus.PENDING);
            access.setCreatedBy(currentUser);
            access.setCreatedAt(LocalDateTime.now());
            access.setUpdatedAt(LocalDateTime.now());

            CrossOrganizationAccess savedAccess = accessRepository.save(access);
            // 记录操作日志
            operationLogService.logOperation(currentUser,
                    "REQUEST_CROSS_ORGANIZATION_ACCESS",
                    "cross_organization_access",
                    savedAccess.getId(),
                    "申请访问" + targetProfile.getCompanyName() + "公司的员工：" + targetProfile.getName());

            CrossOrganizationAccessResponse response = buildAccessResponse(savedAccess);

            return ApiResponse.<CrossOrganizationAccessResponse>builder()
                    .success(true)
                    .message("跨组织访问申请已提交，等待审批")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("申请跨组织访问失败: {}", e.getMessage(), e);
            return ApiResponse.<CrossOrganizationAccessResponse>builder()
                    .success(false)
                    .message("申请失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }

    /**
     * 审批跨组织访问申请
     */
    @Transactional
    public ApiResponse<CrossOrganizationAccessResponse> approveAccess(
            Integer accessId, boolean approve, String notes, User approver) {

        try {
            // 权限检查：只有目标公司的HR可以审批跨组织访问
            if (!permissionService.hasPermission(approver, PermissionConstants.CROSS_ORGANIZATION_ACCESS_APPROVE)) {
                return ApiResponse.<CrossOrganizationAccessResponse>builder()
                        .success(false)
                        .message("权限不足，只有HR可以审批跨组织访问申请")
                        .data(null)
                        .build();
            }

            Optional<CrossOrganizationAccess> accessOpt = accessRepository.findById(accessId);

            if (accessOpt.isEmpty()) {
                return ApiResponse.<CrossOrganizationAccessResponse>builder()
                        .success(false)
                        .message("访问申请不存在")
                        .data(null)
                        .build();
            }

            CrossOrganizationAccess access = accessOpt.get();

            // 检查申请状态
            if (access.getAccessStatus() != AccessStatus.PENDING) {
                return ApiResponse.<CrossOrganizationAccessResponse>builder()
                        .success(false)
                        .message("该申请已处理")
                        .data(null)
                        .build();
            }

            //检查审批人是否为目标公司的HR
            if (!access.getTargetEmployeeProfile().getCompanyName()
                    .equals(approver.getCompanyName())) {
                return ApiResponse.<CrossOrganizationAccessResponse>builder()
                        .success(false)
                        .message("只有目标公司的HR可以审批此申请")
                        .data(null)
                        .build();
            }

            if (approve) {
                // 批准申请，生成访问令牌
                access.setAccessStatus(AccessStatus.APPROVED);
                access.setApprovedBy(approver);
                access.setApprovedAt(LocalDateTime.now());
                access.setAccessToken(generateAccessToken());
                access.setTokenExpiresAt(LocalDateTime.now().plusDays(7)); // 7天有效期

                log.info("跨组织访问申请已批准，申请ID: {}, 令牌: {}",
                        accessId, access.getAccessToken());
            } else {
                // 拒绝申请
                access.setAccessStatus(AccessStatus.REJECTED);
                access.setApprovedBy(approver);
                access.setApprovedAt(LocalDateTime.now());
            }

            CrossOrganizationAccess updatedAccess = accessRepository.save(access);
            // 记录操作日志
            String operationType = approve ? "APPROVE_CROSS_ORGANIZATION_ACCESS"
                    : "REJECT_CROSS_ORGANIZATION_ACCESS";
            operationLogService.logOperation(approver,
                    operationType,
                    "cross_organization_access",
                    updatedAccess.getId(),
                    notes);

            CrossOrganizationAccessResponse response = buildAccessResponse(updatedAccess);

            return ApiResponse.<CrossOrganizationAccessResponse>builder()
                    .success(true)
                    .message(approve ? "申请已批准，已生成访问令牌" : "申请已拒绝")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("审批跨组织访问申请失败: {}", e.getMessage(), e);
            return ApiResponse.<CrossOrganizationAccessResponse>builder()
                    .success(false)
                    .message("审批失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }

    /**
     * 通过访问令牌查看员工档案（支持两种方式）
     */
    @Transactional
    public ApiResponse<Map<String, Object>> viewProfileByToken(String accessToken, User viewer) {
        try {
            // 检查访问令牌
            Optional<CrossOrganizationAccess> accessOpt = accessRepository
                    .findByAccessTokenAndAccessStatus(accessToken,
                            AccessStatus.APPROVED);

            if (accessOpt.isEmpty()) {
                return ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("访问令牌无效或申请尚未批准")
                        .data(null)
                        .build();
            }

            CrossOrganizationAccess access = accessOpt.get();

            // 检查令牌是否过期
            if (access.getTokenExpiresAt() != null &&
                    LocalDateTime.now().isAfter(access.getTokenExpiresAt())) {
                access.setAccessStatus(AccessStatus.EXPIRED);
                accessRepository.save(access);

                return ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("访问令牌已过期")
                        .data(null)
                        .build();
            }

            // 如果查看者有用户信息，检查其权限
            if (viewer != null) {
                // 确保查看者是申请公司的用户
                if (!viewer.getCompanyName().equals(access.getRequestingCompanyName())) {
                    return ApiResponse.<Map<String, Object>>builder()
                            .success(false)
                            .message("无权查看此访问令牌对应的档案")
                            .data(null)
                            .build();
                }

                // 检查用户是否有通过访问码查看档案的权限
                if (!permissionService.canViewWithAccessCode(viewer)) {
                    return ApiResponse.<Map<String, Object>>builder()
                            .success(false)
                            .message("您没有通过访问码查看档案的权限")
                            .data(null)
                            .build();
                }
            }

            // 更新查看次数和时间
            access.setViewCount(access.getViewCount() != null ? access.getViewCount() + 1 : 1);
            access.setLastViewedAt(LocalDateTime.now());
            accessRepository.save(access);

            EmployeeProfile profile = access.getTargetEmployeeProfile();

            // ✅ 查询该员工的工作评价列表
            List<WorkEvaluation> evaluations = workEvaluationRepository.findByEmployeeProfileId(profile.getId());

            // ✅ ✅ ✅ 关键修正：第三个参数是 CrossOrganizationAccess.AccessPurpose
            Map<String, Object> profileData = buildProfileResponseWithEvaluations(
                    profile, evaluations, access.getAccessPurpose()
            );

            // ✅ 返回统一的数据结构
            return ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("获取员工档案成功")
                    .data(profileData)
                    .build();

        } catch (Exception e) {
            log.error("通过令牌查看员工档案失败: {}", e.getMessage(), e);
            return ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("查看失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }
    /**
     * 构建包含工作评价的员工档案响应
     */
    private Map<String, Object> buildProfileResponseWithEvaluations(
            EmployeeProfile profile, List<WorkEvaluation> evaluations,
            CrossOrganizationAccess.AccessPurpose accessPurpose) {

        Map<String, Object> profileData = new HashMap<>();
        profileData.put("id", profile.getId());
        profileData.put("employeeId", profile.getEmployeeId());
        profileData.put("name", profile.getName());
        profileData.put("email", profile.getEmail());
        profileData.put("department", profile.getDepartment());
        profileData.put("position", profile.getPosition());
        profileData.put("entryDate", profile.getEntryDate());
        profileData.put("departureDate", profile.getDepartureDate());
        profileData.put("employmentStatus", profile.getEmploymentStatus());
        profileData.put("companyName", profile.getCompanyName());
        profileData.put("createdBy", profile.getCreatedBy() != null ?
                profile.getCreatedBy().getUsername() : "未知");
        profileData.put("createdAt", profile.getCreatedAt());

        // ✅ 添加访问目的（转换为字符串）
        profileData.put("accessPurpose", accessPurpose != null ? accessPurpose.name() : "UNKNOWN");

        // ✅ 添加工作评价列表
        List<Map<String, Object>> evaluationList = evaluations.stream()
                .map(this::buildEvaluationMap)
                .collect(Collectors.toList());

        profileData.put("evaluations", evaluationList);

        return profileData;
    }
    /**
     * 将WorkEvaluation对象转换为Map（适配前端格式）
     */
    private Map<String, Object> buildEvaluationMap(WorkEvaluation evaluation) {
        Map<String, Object> evalMap = new HashMap<>();
        evalMap.put("id", evaluation.getId());
        evalMap.put("evaluationPeriod", evaluation.getEvaluationPeriod());
        evalMap.put("evaluationType", evaluation.getEvaluationType() != null ?
                evaluation.getEvaluationType().name() : null);
        evalMap.put("score", evaluation.getScore() != null ?
                evaluation.getScore().doubleValue() : 0.0);
        evalMap.put("content", evaluation.getContent());
        evalMap.put("hasMajorViolation", evaluation.getHasMajorViolation());
        evalMap.put("violationDetails", evaluation.getViolationDetails());
        evalMap.put("evaluationDate", evaluation.getEvaluationDate());
        evalMap.put("evaluatorName", evaluation.getEvaluator() != null ?
                evaluation.getEvaluator().getRealName() : "未知");
        evalMap.put("department", evaluation.getEmployeeProfile() != null ?
                evaluation.getEmployeeProfile().getDepartment() : null);

        return evalMap;
    }
    /**
     * 获取待审批的访问申请列表
     */
    public ApiResponse<List<CrossOrganizationAccessResponse>> getPendingAccessRequests(User user) {
        try {
            // 权限检查：只有管理员可以查看待审批的申请
            if (!permissionService.hasPermission(user,
                    PermissionConstants.CROSS_ORGANIZATION_ACCESS_APPROVE)) {
                return ApiResponse.<List<CrossOrganizationAccessResponse>>builder()
                        .success(false)
                        .message("权限不足")
                        .data(null)
                        .build();
            }

            List<CrossOrganizationAccess> pendingRequests = accessRepository
                    .findByTargetEmployeeProfile_CompanyNameAndAccessStatus(
                            user.getCompanyName(),
                            AccessStatus.PENDING
                    );

            List<CrossOrganizationAccessResponse> responseList = pendingRequests.stream()
                    .map(this::buildAccessResponse)
                    .collect(Collectors.toList());

            return ApiResponse.<List<CrossOrganizationAccessResponse>>builder()
                    .success(true)
                    .message("获取待审批申请成功")
                    .data(responseList)
                    .build();

        } catch (Exception e) {
            log.error("获取待审批申请失败: {}", e.getMessage(), e);
            return ApiResponse.<List<CrossOrganizationAccessResponse>>builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }

    /**
     * 获取我发起的访问申请列表
     */
    public ApiResponse<List<CrossOrganizationAccessResponse>> getMyAccessRequests(User user) {
        try {
            List<CrossOrganizationAccess> myRequests = accessRepository
                    .findByCreatedByAndRequestingCompanyName(user, user.getCompanyName());

            List<CrossOrganizationAccessResponse> responseList = myRequests.stream()
                    .map(this::buildAccessResponse)
                    .collect(Collectors.toList());

            return ApiResponse.<List<CrossOrganizationAccessResponse>>builder()
                    .success(true)
                    .message("获取我的申请列表成功")
                    .data(responseList)
                    .build();

        } catch (Exception e) {
            log.error("获取我的申请列表失败: {}", e.getMessage(), e);
            return ApiResponse.<List<CrossOrganizationAccessResponse>>builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }

    /**
     * 构建访问申请响应
     */
    private CrossOrganizationAccessResponse buildAccessResponse(CrossOrganizationAccess access) {
        return CrossOrganizationAccessResponse.builder()
                .id(access.getId())
                .requestingCompanyName(access.getRequestingCompanyName())
                .targetCompanyName(access.getTargetEmployeeProfile().getCompanyName())
                .targetEmployeeName(access.getTargetEmployeeProfile().getName())
                .accessPurpose(access.getAccessPurpose().name())
                .accessStatus(access.getAccessStatus().name())
                .approvedBy(access.getApprovedBy() != null ? access.getApprovedBy().getUsername() : null)
                .approvedAt(access.getApprovedAt())
                .accessToken(access.getAccessToken())
                .tokenExpiresAt(access.getTokenExpiresAt())
                .viewCount(access.getViewCount())
                .createdBy(access.getCreatedBy().getUsername())
                .createdAt(access.getCreatedAt())
                .build();
    }

    /**
     * 构建员工档案响应（用于跨组织访问）
     */
    private EmployeeProfileResponse buildProfileResponse(EmployeeProfile profile) {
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
                .createdBy(profile.getCreatedBy().getUsername())
                .createdAt(profile.getCreatedAt())
                .build();
    }

    /**
     * 生成访问令牌
     */
    private String generateAccessToken() {
        return "ACCESS_" + UUID.randomUUID().toString().replace("-", "").substring(0, 20);
    }
}