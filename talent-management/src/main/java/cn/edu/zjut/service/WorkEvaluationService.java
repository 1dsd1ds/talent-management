package cn.edu.zjut.service;

import cn.edu.zjut.bean.EmployeeProfile;
import cn.edu.zjut.bean.WorkEvaluation;
import cn.edu.zjut.constants.PermissionConstants;
import cn.edu.zjut.entity.User;
import cn.edu.zjut.repository.EmployeeProfileRepository;
import cn.edu.zjut.repository.WorkEvaluationRepository;
import cn.edu.zjut.service.dto.request.CreateWorkEvaluationRequest;
import cn.edu.zjut.service.dto.response.ApiResponse;
import cn.edu.zjut.service.dto.response.WorkEvaluationResponse;
import cn.edu.zjut.service.dto.request.UpdateWorkEvaluationRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.*;
import java.util.Optional;
import java.util.stream.Collectors;



@Slf4j
@Service
@RequiredArgsConstructor
public class WorkEvaluationService {

    private final WorkEvaluationRepository workEvaluationRepository;
    private final EmployeeProfileRepository employeeProfileRepository;
    private final PermissionService permissionService;
    private final OperationLogService operationLogService;
    /**
     * 创建工作评价
     */
    @Transactional
    public ApiResponse<WorkEvaluationResponse> createWorkEvaluation(
            CreateWorkEvaluationRequest request, User evaluator) {

        try {
            // 权限检查
            if (!permissionService.hasPermission(evaluator, PermissionConstants.EVALUATION_CREATE)) {
                return ApiResponse.<WorkEvaluationResponse>builder()
                        .success(false)
                        .message("权限不足，无法创建工作评价")
                        .data(null)
                        .build();
            }

            // 检查员工档案是否存在
            Optional<EmployeeProfile> profileOptional = employeeProfileRepository
                    .findById(request.getEmployeeProfileId());

            if (profileOptional.isEmpty()) {
                return ApiResponse.<WorkEvaluationResponse>builder()
                        .success(false)
                        .message("员工档案不存在")
                        .data(null)
                        .build();
            }

            EmployeeProfile employeeProfile = profileOptional.get();

            // 检查评价人是否与员工在同一公司
            if (!employeeProfile.getCompanyName().equals(evaluator.getCompanyName())) {
                return ApiResponse.<WorkEvaluationResponse>builder()
                        .success(false)
                        .message("只能评价本公司员工")
                        .data(null)
                        .build();
            }

            // 检查同一评价周期内是否已存在评价
            List<WorkEvaluation> existingEvaluations = workEvaluationRepository
                    .findByEmployeeProfileAndPeriod(
                            employeeProfile.getId(),
                            request.getEvaluationPeriod()
                    );

            if (!existingEvaluations.isEmpty()) {
                return ApiResponse.<WorkEvaluationResponse>builder()
                        .success(false)
                        .message("该员工在此评价周期内已有评价")
                        .data(null)
                        .build();
            }

            // 创建评价
            WorkEvaluation evaluation = new WorkEvaluation();
            evaluation.setEmployeeProfile(employeeProfile);
            evaluation.setEvaluator(evaluator);
            evaluation.setEvaluationType(request.getEvaluationType());
            evaluation.setEvaluationPeriod(request.getEvaluationPeriod());
            evaluation.setScore(request.getScore());
            evaluation.setContent(request.getContent());
            evaluation.setHasMajorViolation(request.getHasMajorViolation());
            evaluation.setViolationDetails(request.getViolationDetails());
            evaluation.setEvaluationDate(request.getEvaluationDate());
            evaluation.setCreatedAt(LocalDateTime.now());
            evaluation.setUpdatedAt(LocalDateTime.now());

            WorkEvaluation savedEvaluation = workEvaluationRepository.save(evaluation);

            try {
                operationLogService.logOperation(evaluator,
                        "CREATE_WORK_EVALUATION",
                        "work_evaluations",
                        savedEvaluation.getId(),
                        String.format("为员工%s创建%s评价，评分：%s",
                                employeeProfile.getName(),
                                request.getEvaluationType(),
                                request.getScore()));
            } catch (Exception logError) {
                log.error("记录操作日志失败，但不影响主业务: {}", logError.getMessage());
            }

            WorkEvaluationResponse response = buildEvaluationResponse(savedEvaluation);

            return ApiResponse.<WorkEvaluationResponse>builder()
                    .success(true)
                    .message("工作评价创建成功")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("创建工作评价失败: {}", e.getMessage(), e);
            return ApiResponse.<WorkEvaluationResponse>builder()
                    .success(false)
                    .message("创建失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }

    /**
     * 获取员工的工作评价列表
     */
    public ApiResponse<List<WorkEvaluationResponse>> getWorkEvaluationsByEmployee(
            Integer employeeProfileId, User currentUser) {

        try {
            // 权限检查：需要查看评价的权限
            if (!permissionService.hasPermission(currentUser, PermissionConstants.EVALUATION_VIEW)) {
                return ApiResponse.<List<WorkEvaluationResponse>>builder()
                        .success(false)
                        .message("权限不足，无法查看工作评价")
                        .data(null)
                        .build();
            }

            Optional<EmployeeProfile> profileOptional = employeeProfileRepository
                    .findById(employeeProfileId);

            if (profileOptional.isEmpty()) {
                return ApiResponse.<List<WorkEvaluationResponse>>builder()
                        .success(false)
                        .message("员工档案不存在")
                        .data(null)
                        .build();
            }

            EmployeeProfile employeeProfile = profileOptional.get();

            // 权限检查：只能查看本公司员工评价
            if (!employeeProfile.getCompanyName().equals(currentUser.getCompanyName())) {
                // 需要特殊权限才能查看其他公司员工评价
                if (!permissionService.canViewWithAccessCode(currentUser)) {
                    return ApiResponse.<List<WorkEvaluationResponse>>builder()
                            .success(false)
                            .message("无权查看其他公司员工评价")
                            .data(null)
                            .build();
                }
            }

            List<WorkEvaluation> evaluations = workEvaluationRepository
                    .findByEmployeeProfileId(employeeProfileId);

            List<WorkEvaluationResponse> responseList = evaluations.stream()
                    .map(this::buildEvaluationResponse)
                    .collect(Collectors.toList());

            return ApiResponse.<List<WorkEvaluationResponse>>builder()
                    .success(true)
                    .message("获取工作评价列表成功")
                    .data(responseList)
                    .build();

        } catch (Exception e) {
            log.error("获取工作评价列表失败: {}", e.getMessage(), e);
            return ApiResponse.<List<WorkEvaluationResponse>>builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }

    /**
     * 获取员工评价统计数据
     */
    public ApiResponse<Map<String, Object>> getEvaluationStatistics(Integer employeeProfileId, User currentUser) {
        try {
            // 权限检查
            if (!permissionService.hasPermission(currentUser, PermissionConstants.EVALUATION_VIEW)) {
                return ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("权限不足")
                        .data(null)
                        .build();
            }

            // 获取评价数量
            Long evaluationCount = workEvaluationRepository
                    .countByEmployeeProfile_Id(employeeProfileId);

            // 获取平均分
            Double averageScoreResult = workEvaluationRepository
                    .calculateAverageScoreByEmployeeProfile(employeeProfileId);

            // 获取评价类型分布
            List<WorkEvaluation> evaluations = workEvaluationRepository
                    .findByEmployeeProfileId(employeeProfileId);

            long performanceCount = evaluations.stream()
                    .filter(e -> e.getEvaluationType() != null && "绩效".equals(e.getEvaluationType().name()))
                    .count();

            long attendanceCount = evaluations.stream()
                    .filter(e -> e.getEvaluationType() != null && "出勤".equals(e.getEvaluationType().name()))
                    .count();

            long comprehensiveCount = evaluations.stream()
                    .filter(e -> e.getEvaluationType() != null && "综合".equals(e.getEvaluationType().name()))
                    .count();

            long subjectiveCount = evaluations.stream()
                    .filter(e -> e.getEvaluationType() != null && "主观评价".equals(e.getEvaluationType().name()))
                    .count();

            // 构建统计数据 Map，而不是匿名内部类
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalEvaluations", evaluationCount);
            statistics.put("averageScore", averageScoreResult != null ? averageScoreResult : 0.0);
            statistics.put("performanceEvaluations", performanceCount);
            statistics.put("attendanceEvaluations", attendanceCount);
            statistics.put("comprehensiveEvaluations", comprehensiveCount);
            statistics.put("subjectiveEvaluations", subjectiveCount);

            return ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("获取评价统计成功")
                    .data(statistics)
                    .build();

        } catch (Exception e) {
            log.error("获取评价统计失败: {}", e.getMessage(), e);
            return ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }
    /**
     * 获取工作评价列表（分页+筛选+权限控制）
     */
    public ApiResponse<Object> getWorkEvaluations(
            String evaluationType, String evaluationPeriod, String employeeName,
            String evaluatorName, Double minScore, Double maxScore,
            Integer page, Integer size, String[] sort, User currentUser,Integer employeeProfileId) {

        try {
            // 权限检查
            if (!permissionService.hasPermission(currentUser, PermissionConstants.EVALUATION_VIEW)) {
                return ApiResponse.builder()
                        .success(false)
                        .message("权限不足，无法查看工作评价")
                        .data(null)
                        .build();
            }

            List<WorkEvaluation> allEvaluations;
            if (employeeProfileId != null) {
                allEvaluations = workEvaluationRepository.findByEmployeeProfileId(employeeProfileId);
            } else {
                allEvaluations = workEvaluationRepository.findAll();
            }

            // 2. 根据权限过滤数据（保持原有逻辑）
            List<WorkEvaluation> filteredEvaluations = allEvaluations.stream()
                    .filter(e -> e.getEmployeeProfile() != null)
                    .filter(e -> {
                        // admin/hr 可以看到本公司所有评价
                        if (currentUser.getRole().equals("admin") || currentUser.getRole().equals("hr")) {
                            return e.getEmployeeProfile().getCompanyName().equals(currentUser.getCompanyName());
                        }
                        // 部门经理看到本部门评价
                        else if (currentUser.getRole().equals("department_manager")) {
                            return e.getEmployeeProfile().getCompanyName().equals(currentUser.getCompanyName()) &&
                                    e.getEmployeeProfile().getDepartment().equals(currentUser.getDepartment());
                        }
                        // 员工只能看到自己的评价
                        else {
                            if (currentUser.getRealName() == null ||
                                    e.getEmployeeProfile().getName() == null ||
                                    currentUser.getCompanyName() == null) {
                                log.warn("员工 {} 信息不完整（姓名或公司名为空）", currentUser.getId());
                                return false;
                            }

                            // ✅ 使用 姓名 + 公司 双重匹配
                            boolean nameMatch = currentUser.getRealName().equals(e.getEmployeeProfile().getName());
                            boolean companyMatch = currentUser.getCompanyName().equals(e.getEmployeeProfile().getCompanyName());

                            log.debug("员工权限过滤 - 姓名匹配: {}, 公司匹配: {}, User: {} - {}",
                                    nameMatch, companyMatch, currentUser.getRealName(), currentUser.getCompanyName());

                            return nameMatch && companyMatch;
                        }
                    })
                    .collect(Collectors.toList());

            // 3. 应用筛选条件
            if (evaluationType != null && !evaluationType.isEmpty()) {
                filteredEvaluations = filteredEvaluations.stream()
                        .filter(e -> e.getEvaluationType() != null &&
                                e.getEvaluationType().name().equals(evaluationType))
                        .collect(Collectors.toList());
            }

            if (evaluationPeriod != null && !evaluationPeriod.isEmpty()) {
                filteredEvaluations = filteredEvaluations.stream()
                        .filter(e -> e.getEvaluationPeriod() != null &&
                                e.getEvaluationPeriod().toString().contains(evaluationPeriod))
                        .collect(Collectors.toList());
            }

            if (employeeName != null && !employeeName.isEmpty()) {
                filteredEvaluations = filteredEvaluations.stream()
                        .filter(e -> e.getEmployeeProfile().getName().contains(employeeName))
                        .collect(Collectors.toList());
            }

            if (evaluatorName != null && !evaluatorName.isEmpty()) {
                filteredEvaluations = filteredEvaluations.stream()
                        .filter(e -> e.getEvaluator() != null &&
                                e.getEvaluator().getRealName().contains(evaluatorName))
                        .collect(Collectors.toList());
            }

            if (minScore != null) {
                filteredEvaluations = filteredEvaluations.stream()
                        .filter(e -> e.getScore().compareTo(BigDecimal.valueOf(minScore)) >= 0)
                        .collect(Collectors.toList());
            }

            if (maxScore != null) {
                filteredEvaluations = filteredEvaluations.stream()
                        .filter(e -> e.getScore().compareTo(BigDecimal.valueOf(maxScore)) <= 0)
                        .collect(Collectors.toList());
            }

            // 4. 排序
            String sortField = sort[0];
            String sortDirection = sort[1];

            filteredEvaluations.sort((e1, e2) -> {
                int comparison = 0;
                switch (sortField) {
                    case "evaluationDate":
                        comparison = e2.getEvaluationDate().compareTo(e1.getEvaluationDate());
                        break;
                    case "evaluationPeriod":
                        comparison = e2.getEvaluationPeriod().compareTo(e1.getEvaluationPeriod());
                        break;
                    case "score":
                        comparison = e2.getScore().compareTo(e1.getScore());
                        break;
                    case "employeeName":
                        comparison = e1.getEmployeeProfile().getName().compareTo(e2.getEmployeeProfile().getName());
                        break;
                    default:
                        comparison = e2.getCreatedAt().compareTo(e1.getCreatedAt());
                }
                return sortDirection.equalsIgnoreCase("asc") ? -comparison : comparison;
            });

            // 5. 分页
            int total = filteredEvaluations.size();
            int start = page * size;
            int end = Math.min(start + size, total);

            if (start >= total) {
                start = 0;
                end = 0;
            }

            List<WorkEvaluation> pageData = start >= end ?
                    new ArrayList<>() :
                    filteredEvaluations.subList(start, end);

            // 6. 转换为响应格式
            List<WorkEvaluationResponse> responseList = pageData.stream()
                    .map(this::buildEvaluationResponse)
                    .collect(Collectors.toList());

            // 7. 构建分页结果
            Map<String, Object> result = new HashMap<>();
            result.put("list", responseList);
            result.put("total", total);
            result.put("page", page);
            result.put("size", size);
            result.put("pages", (int) Math.ceil((double) total / size));

            return ApiResponse.builder()
                    .success(true)
                    .message("获取工作评价列表成功")
                    .data(result)
                    .build();

        } catch (Exception e) {
            log.error("获取工作评价列表失败: {}", e.getMessage(), e);
            return ApiResponse.builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }
    /**
     * 更新工作评价（HR/部门经理）
     */
    @Transactional
    public ApiResponse<WorkEvaluationResponse> updateWorkEvaluation(Integer id,
                                                                    UpdateWorkEvaluationRequest request,
                                                                    User operator) {
        try {
            // 权限检查
            if (!permissionService.hasPermission(operator, PermissionConstants.EVALUATION_UPDATE)) {
                return ApiResponse.<WorkEvaluationResponse>builder()
                        .success(false)
                        .message("权限不足，无法修改工作评价")
                        .data(null)
                        .build();
            }

            Optional<WorkEvaluation> optional = workEvaluationRepository.findById(id);
            if (optional.isEmpty()) {
                return ApiResponse.<WorkEvaluationResponse>builder()
                        .success(false)
                        .message("工作评价不存在")
                        .data(null)
                        .build();
            }

            WorkEvaluation evaluation = optional.get();

            // 公司一致性校验
            if (!evaluation.getEmployeeProfile().getCompanyName().equals(operator.getCompanyName())) {
                return ApiResponse.<WorkEvaluationResponse>builder()
                        .success(false)
                        .message("无权修改其他公司员工的评价")
                        .data(null)
                        .build();
            }

            // 按需更新
            if (request.getEvaluationType() != null) evaluation.setEvaluationType(request.getEvaluationType());
            if (request.getEvaluationPeriod() != null) evaluation.setEvaluationPeriod(request.getEvaluationPeriod());
            if (request.getScore() != null) evaluation.setScore(request.getScore());
            if (request.getContent() != null) evaluation.setContent(request.getContent());
            if (request.getHasMajorViolation() != null) evaluation.setHasMajorViolation(request.getHasMajorViolation());
            if (request.getViolationDetails() != null) evaluation.setViolationDetails(request.getViolationDetails());
            if (request.getEvaluationDate() != null) evaluation.setEvaluationDate(request.getEvaluationDate());

            evaluation.setUpdatedAt(java.time.LocalDateTime.now());
            WorkEvaluation saved = workEvaluationRepository.save(evaluation);

            // 日志
            operationLogService.logOperation(operator,
                    "UPDATE_WORK_EVALUATION",
                    "work_evaluations",
                    saved.getId(),
                    "修改工作评价：" + saved.getId());

            return ApiResponse.<WorkEvaluationResponse>builder()
                    .success(true)
                    .message("工作评价更新成功")
                    .data(buildEvaluationResponse(saved))
                    .build();
        } catch (Exception e) {
            log.error("更新工作评价失败: {}", e.getMessage(), e);
            return ApiResponse.<WorkEvaluationResponse>builder()
                    .success(false)
                    .message("更新失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }

    /**
     * 删除工作评价（HR/部门经理）
     */
    @Transactional
    public ApiResponse<Object> deleteWorkEvaluation(Integer id, User operator) {
        try {
            if (!permissionService.hasPermission(operator, PermissionConstants.EVALUATION_DELETE)) {
                return ApiResponse.builder()
                        .success(false)
                        .message("权限不足，无法删除工作评价")
                        .data(null)
                        .build();
            }

            Optional<WorkEvaluation> optional = workEvaluationRepository.findById(id);
            if (optional.isEmpty()) {
                return ApiResponse.builder()
                        .success(false)
                        .message("工作评价不存在")
                        .data(null)
                        .build();
            }

            WorkEvaluation evaluation = optional.get();
            if (!evaluation.getEmployeeProfile().getCompanyName().equals(operator.getCompanyName())) {
                return ApiResponse.builder()
                        .success(false)
                        .message("无权删除其他公司员工的评价")
                        .data(null)
                        .build();
            }

            workEvaluationRepository.delete(evaluation);

            operationLogService.logOperation(operator,
                    "DELETE_WORK_EVALUATION",
                    "work_evaluations",
                    evaluation.getId(),
                    "删除工作评价：" + evaluation.getId());

            return ApiResponse.builder()
                    .success(true)
                    .message("工作评价删除成功")
                    .data(null)
                    .build();
        } catch (Exception e) {
            log.error("删除工作评价失败: {}", e.getMessage(), e);
            return ApiResponse.builder()
                    .success(false)
                    .message("删除失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }

    /**
     * 构建评价响应
     */
    private WorkEvaluationResponse buildEvaluationResponse(WorkEvaluation evaluation) {
        return WorkEvaluationResponse.builder()
                .id(evaluation.getId())
                .employeeProfileId(evaluation.getEmployeeProfile().getId())
                .employeeName(evaluation.getEmployeeProfile().getName())
                .evaluatorName(evaluation.getEvaluator().getRealName())
                .evaluatorRole(evaluation.getEvaluator().getRole())
                .evaluationType(evaluation.getEvaluationType())
                .evaluationPeriod(evaluation.getEvaluationPeriod())
                .score(evaluation.getScore())
                .content(evaluation.getContent())
                .hasMajorViolation(evaluation.getHasMajorViolation())
                .violationDetails(evaluation.getViolationDetails())
                .evaluationDate(evaluation.getEvaluationDate())
                .createdAt(evaluation.getCreatedAt())
                .updatedAt(evaluation.getUpdatedAt())
                .build();
    }
}