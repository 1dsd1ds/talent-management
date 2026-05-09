package cn.edu.zjut.service;

import cn.edu.zjut.bean.AppealStatus;
import cn.edu.zjut.bean.EmployeeProfile;
import cn.edu.zjut.bean.WorkEvaluation;
import cn.edu.zjut.constants.PermissionConstants;
import cn.edu.zjut.entity.Appeal;
import cn.edu.zjut.entity.User;
import cn.edu.zjut.repository.AppealRepository;
import cn.edu.zjut.repository.WorkEvaluationRepository;
import cn.edu.zjut.service.dto.request.CreateAppealRequest;
import cn.edu.zjut.service.dto.request.UpdateWorkEvaluationRequest;
import cn.edu.zjut.service.dto.response.ApiResponse;
import cn.edu.zjut.service.dto.response.AppealResponse;
import cn.edu.zjut.service.dto.AppealEvidenceItem;
import java.util.ArrayList;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppealService {

    private final AppealRepository appealRepository;
    private final WorkEvaluationRepository workEvaluationRepository;
    private final PermissionService permissionService;
    private final OperationLogService operationLogService;
    /**
     * 创建申诉
     */
    @Transactional
    public ApiResponse<AppealResponse> createAppeal(CreateAppealRequest request, User employeeUser) {

        try {
            // 权限检查：只有员工可以创建申诉
            if (!permissionService.hasPermission(employeeUser, PermissionConstants.APPEAL_CREATE)) {
                return ApiResponse.<AppealResponse>builder()
                        .success(false)
                        .message("权限不足，无法创建申诉")
                        .data(null)
                        .build();
            }

            // 检查工作评价是否存在
            Optional<WorkEvaluation> evaluationOptional = workEvaluationRepository
                    .findById(request.getWorkEvaluationId());

            if (evaluationOptional.isEmpty()) {
                return ApiResponse.<AppealResponse>builder()
                        .success(false)
                        .message("工作评价不存在")
                        .data(null)
                        .build();
            }

            WorkEvaluation workEvaluation = evaluationOptional.get();

            // 检查员工是否有权申诉此评价
            // 这里需要根据业务逻辑判断，例如员工只能申诉自己的评价
            EmployeeProfile evaluationProfile = workEvaluation.getEmployeeProfile();
            if (evaluationProfile == null) {
                return ApiResponse.<AppealResponse>builder()
                        .success(false)
                        .message("评价数据异常，未关联员工档案")
                        .data(null)
                        .build();
            }
            //安全判断：防止空指针
            if (employeeUser.getRealName() == null || employeeUser.getCompanyName() == null) {
                log.warn("员工 {} 信息不完整（姓名或公司名为空）", employeeUser.getId());
                return ApiResponse.<AppealResponse>builder()
                        .success(false)
                        .message("用户信息不完整，无法提交申诉")
                        .data(null)
                        .build();
            }

            // 比较员工档案的姓名和公司是否与当前用户匹配
            boolean isOwnEvaluation = evaluationProfile.getName().equals(employeeUser.getRealName())
                    && evaluationProfile.getCompanyName().equals(employeeUser.getCompanyName());

            if (!isOwnEvaluation) {
                log.warn("员工 {} 尝试申诉不属于自己的评价 {} - 档案姓名: {}, 用户姓名: {}, 公司: {}",
                        employeeUser.getId(),
                        workEvaluation.getId(),
                        evaluationProfile.getName(),
                        employeeUser.getRealName(),
                        employeeUser.getCompanyName());
                return ApiResponse.<AppealResponse>builder()
                        .success(false)
                        .message("只能申诉自己的评价")
                        .data(null)
                        .build();
            }
            // 检查是否已存在待处理的申诉
            List<Appeal> existingAppeals = appealRepository
                    .findByWorkEvaluationIdAndAppealStatus(
                            workEvaluation.getId(),
                            AppealStatus.PENDING
                    );

            if (!existingAppeals.isEmpty()) {
                return ApiResponse.<AppealResponse>builder()
                        .success(false)
                        .message("该评价已存在待处理的申诉")
                        .data(null)
                        .build();
            }

            // 创建申诉
            Appeal appeal = new Appeal();
            appeal.setEmployeeUser(employeeUser);
            appeal.setWorkEvaluation(workEvaluation);
            appeal.setAppealReason(request.getAppealReason());
            appeal.setAppealEvidence(request.getAppealEvidence() != null ?
                    request.getAppealEvidence() : new ArrayList<>());
            appeal.setAppealStatus(AppealStatus.PENDING);
            appeal.setAppealedAt(LocalDateTime.now());
            appeal.setCreatedAt(LocalDateTime.now());
            appeal.setUpdatedAt(LocalDateTime.now());

            Appeal savedAppeal = appealRepository.save(appeal);
            // 记录操作日志
            operationLogService.logOperation(employeeUser,
                    "CREATE_APPEAL",
                    "appeals",
                    savedAppeal.getId(),
                    "对评价" + workEvaluation.getId() + "提出申诉");

            AppealResponse response = buildAppealResponse(savedAppeal);

            return ApiResponse.<AppealResponse>builder()
                    .success(true)
                    .message("申诉提交成功，等待处理")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("创建申诉失败: {}", e.getMessage(), e);
            return ApiResponse.<AppealResponse>builder()
                    .success(false)
                    .message("创建失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }

    /**
     * 处理申诉
     */
    @Transactional
    public ApiResponse<AppealResponse> processAppeal(
            Integer appealId,
            String processResult,
            String processNotes,
            AppealStatus status,
            User processor,
            Integer workEvaluationId,
            UpdateWorkEvaluationRequest evaluationUpdateRequest) {

        try {
            log.info("====== processAppeal 开始执行 ======");

            // 权限检查...
            Optional<Appeal> appealOptional = appealRepository.findById(appealId);
            if (appealOptional.isEmpty()) {
                return ApiResponse.<AppealResponse>builder()
                        .success(false)
                        .message("申诉不存在")
                        .data(null)
                        .build();
            }

            Appeal appeal = appealOptional.get();

            // 检查申诉状态...
            if (appeal.getAppealStatus() != AppealStatus.PENDING) {
                return ApiResponse.<AppealResponse>builder()
                        .success(false)
                        .message("该申诉已处理")
                        .data(null)
                        .build();
            }

            // ✅ 检查是否满足修改评价条件
            log.info("检查修改评价条件 - processResult: [{}]", processResult);
            log.info("workEvaluationId: {}", workEvaluationId);
            log.info("evaluationUpdateRequest: {}", evaluationUpdateRequest);

            boolean shouldUpdate = "修改评价".equals(processResult) &&
                    workEvaluationId != null &&
                    evaluationUpdateRequest != null;
            log.info("是否满足修改条件: {}", shouldUpdate);

            if (shouldUpdate) {
                log.info("✅ 开始调用 updateWorkEvaluationFromAppeal");
                ApiResponse<?> updateResponse = updateWorkEvaluationFromAppeal(
                        workEvaluationId, evaluationUpdateRequest, processor, appealId);

                if (!updateResponse.isSuccess()) {
                    log.error("❌ updateWorkEvaluationFromAppeal 返回失败: {}", updateResponse.getMessage());
                    return ApiResponse.<AppealResponse>builder()
                            .success(false)
                            .message("修改评价失败: " + updateResponse.getMessage())
                            .data(null)
                            .build();
                }
                log.info("✅ updateWorkEvaluationFromAppeal 执行成功");
            }

            // 处理申诉
            appeal.setProcessor(processor);
            appeal.setProcessResult(processResult);
            appeal.setProcessNotes(processNotes);
            appeal.setAppealStatus(status);
            appeal.setProcessedAt(LocalDateTime.now());
            appeal.setUpdatedAt(LocalDateTime.now());

            log.info("准备保存申诉数据...");
            Appeal updatedAppeal = appealRepository.save(appeal);
            log.info("✅ 申诉数据已保存，ID: {}", updatedAppeal.getId());

            // 记录操作日志
            operationLogService.logOperation(processor,
                    "PROCESS_APPEAL",
                    "appeals",
                    updatedAppeal.getId(),
                    "处理申诉，结果：" + status);

            AppealResponse response = buildAppealResponse(updatedAppeal);
            log.info("====== processAppeal 执行完成 ======");

            return ApiResponse.<AppealResponse>builder()
                    .success(true)
                    .message("申诉处理成功")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("processAppeal 发生异常: {}", e.getMessage(), e);
            return ApiResponse.<AppealResponse>builder()
                    .success(false)
                    .message("处理失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }

    /**
     * 获取申诉列表
     */
    public ApiResponse<List<AppealResponse>> getAppeals(AppealStatus status, User user) {
        try {
            List<Appeal> appeals;
            String companyName = user.getCompanyName();
            boolean canViewAll = permissionService.hasPermission(user, PermissionConstants.APPEAL_REVIEW);

            // ✅ 使用正确的关联查询
            if (status != null) {
                appeals = appealRepository.findByCompanyNameAndAppealStatus(companyName, status);
            } else {
                appeals = appealRepository.findByCompanyName(companyName);
            }

            // 普通员工只能看到自己的申诉
            if (!canViewAll) {
                appeals = appeals.stream()
                        .filter(a -> a.getEmployeeUser().getId().equals(user.getId()))
                        .collect(Collectors.toList());
            }

            List<AppealResponse> responseList = appeals.stream()
                    .map(this::buildAppealResponse)
                    .collect(Collectors.toList());

            log.info("用户 {} (角色: {}) 获取申诉列表: 共 {} 条",
                    user.getId(), user.getRole(), responseList.size()); // ✅ 添加日志

            return ApiResponse.<List<AppealResponse>>builder()
                    .success(true)
                    .message("获取申诉列表成功")
                    .data(responseList)
                    .build();

        } catch (Exception e) {
            log.error("获取申诉列表失败: {}", e.getMessage(), e);
            return ApiResponse.<List<AppealResponse>>builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }
    /**
     * 获取申诉详情
     */
    public ApiResponse<AppealResponse> getAppealById(Integer id, User user) {
        try {
            Optional<Appeal> appealOptional = appealRepository.findById(id);

            if (appealOptional.isEmpty()) {
                return ApiResponse.<AppealResponse>builder()
                        .success(false)
                        .message("申诉不存在")
                        .data(null)
                        .build();
            }

            Appeal appeal = appealOptional.get();

            // 权限检查：普通员工只能查看自己的申诉
            if (!permissionService.hasPermission(user, PermissionConstants.APPEAL_REVIEW) &&
                    !appeal.getEmployeeUser().getId().equals(user.getId())) {
                return ApiResponse.<AppealResponse>builder()
                        .success(false)
                        .message("无权查看此申诉")
                        .data(null)
                        .build();
            }

            AppealResponse response = buildAppealResponse(appeal);

            return ApiResponse.<AppealResponse>builder()
                    .success(true)
                    .message("获取申诉详情成功")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("获取申诉详情失败: {}", e.getMessage(), e);
            return ApiResponse.<AppealResponse>builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }

    /**
     * 获取我的申诉列表
     */
    public ApiResponse<List<AppealResponse>> getMyAppeals(User user, AppealStatus status) {
        try {
            List<Appeal> appeals;

            if (status != null) {
                // 获取用户特定状态的申诉
                appeals = appealRepository.findByEmployeeUserIdAndAppealStatus(user.getId(), status);
            } else {
                // 获取用户所有申诉
                appeals = appealRepository.findByEmployeeUserId(user.getId());
            }

            List<AppealResponse> responseList = appeals.stream()
                    .map(this::buildAppealResponse)
                    .collect(Collectors.toList());

            return ApiResponse.<List<AppealResponse>>builder()
                    .success(true)
                    .message("获取我的申诉列表成功")
                    .data(responseList)
                    .build();

        } catch (Exception e) {
            log.error("获取我的申诉列表失败: {}", e.getMessage(), e);
            return ApiResponse.<List<AppealResponse>>builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }

    /**
     * 统计申诉数量
     */
    public ApiResponse<Object> getAppealStatistics(User user) {
        try {
            // 权限检查：只有管理员可以查看统计
            if (!permissionService.hasPermission(user, PermissionConstants.APPEAL_REVIEW)) {
                return ApiResponse.builder()
                        .success(false)
                        .message("权限不足")
                        .data(null)
                        .build();
            }
            String companyName = user.getCompanyName();
            Long totalAppeals = appealRepository.countByCompanyName(companyName);
            Long pendingAppeals = appealRepository.countByCompanyNameAndAppealStatus(companyName, AppealStatus.PENDING);
            Long resolvedAppeals = appealRepository.countByCompanyNameAndAppealStatus(companyName, AppealStatus.RESOLVED);
            Long rejectedAppeals = appealRepository.countByCompanyNameAndAppealStatus(companyName, AppealStatus.REJECTED);

            // 构建统计数据
            var statistics = new Object() {
                public final Long total = totalAppeals;
                public final Long pending = pendingAppeals;
                public final Long resolved = resolvedAppeals;
                public final Long rejected = rejectedAppeals;
                public final Double resolutionRate = totalAppeals > 0 ?
                        (resolvedAppeals + rejectedAppeals) * 100.0 / totalAppeals : 0.0;
            };

            return ApiResponse.builder()
                    .success(true)
                    .message("获取申诉统计成功")
                    .data(statistics)
                    .build();

        } catch (Exception e) {
            log.error("获取申诉统计失败: {}", e.getMessage(), e);
            return ApiResponse.builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }

    /**
     * 构建申诉响应
     */
    private AppealResponse buildAppealResponse(Appeal appeal) {
        String employeeRealName = appeal.getEmployeeUser().getRealName();
        String employeeDisplayName = (employeeRealName != null && !employeeRealName.trim().isEmpty())
                ? employeeRealName
                : appeal.getEmployeeUser().getUsername();

        //获取处理人姓名，同样添加空值保护
        String processorDisplayName = null;
        if (appeal.getProcessor() != null) {
            String processorRealName = appeal.getProcessor().getRealName();
            processorDisplayName = (processorRealName != null && !processorRealName.trim().isEmpty())
                    ? processorRealName
                    : appeal.getProcessor().getUsername();
        }

        return AppealResponse.builder()
                .id(appeal.getId())
                .workEvaluationId(appeal.getWorkEvaluation().getId())
                .employeeName(employeeDisplayName)  // 使用处理后的姓名
                .evaluationType(appeal.getWorkEvaluation().getEvaluationType().name())
                .evaluationPeriod(appeal.getWorkEvaluation().getEvaluationPeriod())
                .appealReason(appeal.getAppealReason())
                .appealStatus(appeal.getAppealStatus())
                .appealEvidence(appeal.getAppealEvidence())
                .processorName(processorDisplayName)  //使用处理后的处理人姓名
                .processResult(appeal.getProcessResult())
                .processNotes(appeal.getProcessNotes())
                .appealedAt(appeal.getAppealedAt())
                .processedAt(appeal.getProcessedAt())
                .createdAt(appeal.getCreatedAt())
                .updatedAt(appeal.getUpdatedAt())
                .build();
    }
    /**
     * 通过申诉修改工作评价（私有方法）
     */
    private ApiResponse<?> updateWorkEvaluationFromAppeal(
            Integer workEvaluationId,
            UpdateWorkEvaluationRequest request,
            User processor,
            Integer appealId) {

        try {
            Optional<WorkEvaluation> evaluationOptional = workEvaluationRepository.findById(workEvaluationId);

            if (evaluationOptional.isEmpty()) {
                return ApiResponse.builder()
                        .success(false)
                        .message("工作评价不存在")
                        .data(null)
                        .build();
            }

            WorkEvaluation evaluation = evaluationOptional.get();

            // 权限检查：只有评价创建人或HR可以修改
            if (!evaluation.getEvaluator().getId().equals(processor.getId()) &&
                    !processor.getRole().equals("hr")) {
                return ApiResponse.builder()
                        .success(false)
                        .message("无权修改此工作评价")
                        .data(null)
                        .build();
            }

            // 更新评价内容
            if (request.getScore() != null) {
                evaluation.setScore(request.getScore());
            }
            if (request.getContent() != null && !request.getContent().trim().isEmpty()) {
                evaluation.setContent(request.getContent().trim());
            }
            if (request.getHasMajorViolation() != null) {
                evaluation.setHasMajorViolation(request.getHasMajorViolation());
            }
            if (request.getViolationDetails() != null) {
                evaluation.setViolationDetails(request.getViolationDetails());
            }

            evaluation.setUpdatedAt(LocalDateTime.now());

            workEvaluationRepository.save(evaluation);

            // 记录特殊日志：通过申诉修改评价
            operationLogService.logOperation(processor,
                    "UPDATE_WORK_EVALUATION_FROM_APPEAL",
                    "work_evaluations",
                    evaluation.getId(),
                    String.format("通过申诉[%d]修改评价: 评分=%s, 内容=%s",
                            appealId,
                            request.getScore(),
                            request.getContent().substring(0, Math.min(50, request.getContent().length()))));

            return ApiResponse.builder()
                    .success(true)
                    .message("工作评价已同步修改")
                    .data(null)
                    .build();

        } catch (Exception e) {
            log.error("通过申诉修改评价失败: {}", e.getMessage(), e);
            return ApiResponse.builder()
                    .success(false)
                    .message("修改评价失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }
}