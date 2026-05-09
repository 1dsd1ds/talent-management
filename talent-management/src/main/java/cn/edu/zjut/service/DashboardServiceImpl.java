package cn.edu.zjut.service;

import cn.edu.zjut.bean.*;
import cn.edu.zjut.entity.*;
import cn.edu.zjut.repository.*;
import cn.edu.zjut.service.dto.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final UserRepository userRepository;
    private final EmployeeProfileRepository employeeProfileRepository;
    private final WorkEvaluationRepository workEvaluationRepository;
    private final AppealRepository appealRepository;
    private final OperationLogRepository operationLogRepository;
    private final CrossOrganizationAccessRepository crossOrganizationAccessRepository;


    @Override
    public ApiResponse<Object> getDashboardStats(Long userId) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            Map<String, Object> stats = new HashMap<>();
            String companyName = user.getCompanyName();
            String department = user.getDepartment();
            String role = user.getRole(); // 这里是字符串类型

            switch (role) {
                case "admin":
                    // 管理员统计
                    stats.put("employeeCount", employeeProfileRepository.countByCompanyNameAndEmploymentStatus(
                            companyName, EmploymentStatus.在职));
                    stats.put("evaluationCount", countEvaluationsByCompany(companyName));
                    stats.put("pendingAppeals", countPendingAppealsByCompany(companyName));
                    stats.put("accessRequests", countPendingAccessRequestsByTargetCompany(companyName));
                    break;
                case "hr":
                    log.info("HR统计 - 当前用户公司: '{}', 用户ID: {}", companyName, userId);

                    // 1. 员工数（在职）
                    long employeeCount = employeeProfileRepository
                            .countByCompanyNameAndEmploymentStatus(companyName, EmploymentStatus.在职);
                    stats.put("employeeCount", employeeCount);

                    // 2. 评价数：使用Repository提供的查询方法，与评价列表保持一致
                    long evaluationCount = workEvaluationRepository
                            .countByCompanyName(companyName);
                    stats.put("evaluationCount", evaluationCount);

                    // 3. 待处理申诉
                    long pendingAppeals = appealRepository
                            .countByAppealStatusAndCompanyName(AppealStatus.PENDING, companyName);
                    stats.put("pendingAppeals", pendingAppeals);

                    // 4. 访问请求
                    long accessRequests = crossOrganizationAccessRepository
                            .CountByCompanyNameAndAccessStatus(companyName, AccessStatus.PENDING);
                    stats.put("accessRequests", accessRequests);

                    // 其他字段清零
                    stats.put("unreadNotifications", 0);
                    stats.put("departmentEmployeeCount", 0);
                    stats.put("departmentEvaluationCount", 0);
                    stats.put("departmentPendingAppeals", 0);
                    stats.put("myEvaluationCount", 0);
                    stats.put("myAppealCount", 0);
                    stats.put("pendingEvaluationCount", 0);
                    stats.put("performanceScore", 0);

                    // 添加调试日志：验证统计结果
                    log.info("HR评价统计 - 公司: {}, 员工数: {}, 评价数: {}",
                            companyName, employeeCount, evaluationCount);
                    break;
                    case "department_manager":
                    // 部门经理统计
                    List<EmployeeProfile> departmentEmployees = employeeProfileRepository
                            .findAllByCompanyName(companyName)
                            .stream()
                            .filter(ep -> ep.getDepartment() != null &&
                                    ep.getDepartment().equals(department))
                            .collect(Collectors.toList());

                    stats.put("departmentEmployeeCount", (long) departmentEmployees.size());

                    // 获取部门员工ID列表
                    List<Integer> departmentEmployeeIds = departmentEmployees.stream()
                            .map(EmployeeProfile::getId)
                            .collect(Collectors.toList());

                    // 统计部门评价数量
                    long departmentEvaluationCount = workEvaluationRepository
                            .findAll()
                            .stream()
                            .filter(e -> departmentEmployeeIds.contains(e.getEmployeeProfile().getId()))
                            .count();
                    stats.put("departmentEvaluationCount", departmentEvaluationCount);

                    // 统计部门待处理申诉
                    long departmentPendingAppeals = appealRepository
                            .findAll()
                            .stream()
                            .filter(a -> a.getWorkEvaluation() != null &&
                                    a.getWorkEvaluation().getEmployeeProfile() != null &&
                                    departmentEmployeeIds.contains(a.getWorkEvaluation().getEmployeeProfile().getId()) &&
                                    a.getAppealStatus() == AppealStatus.PENDING)
                            .count();
                    stats.put("departmentPendingAppeals", departmentPendingAppeals);
                    break;

                case "employee":
                    // 员工统计
                    // 获取员工档案
                    EmployeeProfile employeeProfile = null;
                    try {
                        // 尝试通过创建人直接查询
                        Optional<EmployeeProfile> profileOpt = employeeProfileRepository
                                .findTopByCreatedBy_Id(userId);
                        if (profileOpt.isPresent()) {
                            employeeProfile = profileOpt.get();
                        } else {
                            // 备选：通过员工姓名和公司匹配
                            User currentUser = userRepository.findById(userId)
                                    .orElse(null);
                            if (currentUser != null) {
                                profileOpt = employeeProfileRepository
                                        .findByCompanyNameAndRealName(currentUser.getCompanyName(), currentUser.getRealName());
                                employeeProfile = profileOpt.orElse(null);
                            }
                        }
                    } catch (Exception e) {
                        log.warn("查找员工档案失败: {}", e.getMessage());
                    }

                    if (employeeProfile != null) {
                        Integer employeeProfileId = employeeProfile.getId();

                        // 统计我的评价数量
                        long myEvaluationCount = workEvaluationRepository
                                .countByEmployeeProfileId(employeeProfileId);
                        stats.put("myEvaluationCount", myEvaluationCount);

                        // ✅ ✅ ✅ 修复：改用明确的查询方式统计我的申诉数量
                        try {
                            // 先查询我的申诉列表，再取数量
                            List<Appeal> myAppeals = appealRepository.findByEmployeeUserId(userId);
                            long myAppealCount = myAppeals != null ? myAppeals.size() : 0;
                            stats.put("myAppealCount", myAppealCount);
                            log.info("员工 {} 的申诉数量: {}", userId, myAppealCount);
                        } catch (Exception e) {
                            log.error("统计员工申诉数量失败: {}", e.getMessage());
                            stats.put("myAppealCount", 0L);
                        }

                        // ✅ 统计待处理的评价（最近一个月的评价）
                        long pendingEvaluationCount = workEvaluationRepository
                                .findByEmployeeProfileId(employeeProfileId)
                                .stream()
                                .filter(e -> e.getEvaluationDate() != null &&
                                        e.getEvaluationDate().isAfter(LocalDateTime.now().minusMonths(1).toLocalDate()))
                                .count();
                        stats.put("pendingEvaluationCount", pendingEvaluationCount);

                        // 获取最新评价的分数作为绩效分数
                        workEvaluationRepository
                                .findByEmployeeProfileId(employeeProfileId)
                                .stream()
                                .filter(e -> e.getScore() != null)
                                .max(Comparator.comparing(WorkEvaluation::getEvaluationDate))
                                .ifPresentOrElse(
                                        latestEval -> stats.put("performanceScore",
                                                latestEval.getScore().doubleValue()),
                                        () -> stats.put("performanceScore", 0.0)
                                );
                    } else {
                        // 如果没有员工档案，设置默认值
                        stats.put("myEvaluationCount", 0);
                        stats.put("myAppealCount", 0);  // ✅ 明确设为0
                        stats.put("pendingEvaluationCount", 0);
                        stats.put("performanceScore", 0.0);
                    }
                    break;

                default:
                    log.warn("未知用户角色: {}", role);
                    // 设置默认统计值
                    stats.put("employeeCount", 0);
                    stats.put("evaluationCount", 0);
                    stats.put("pendingAppeals", 0);
                    break;
            }

            return ApiResponse.builder()
                    .success(true)
                    .message("获取统计信息成功")
                    .data(stats)
                    .build();

        } catch (Exception e) {
            log.error("获取统计信息失败: {}", e.getMessage(), e);
            return ApiResponse.builder()
                    .success(false)
                    .message("获取统计信息失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }
    /**
     * 获取操作日志列表（分页+筛选）
     */
    @Override
    public ApiResponse<Object> getOperationLogs(Long userId, String operationType, String userName,
                                                String status, LocalDateTime startTime, LocalDateTime endTime,
                                                Integer page, Integer size) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

            Page<OperationLog> logPage;
            String companyName = user.getCompanyName();
            String department = user.getDepartment(); // 用户的部门
            String role = user.getRole();

            // 根据角色决定查询范围
            if ("employee".equals(role)) {
                // 员工只能看到自己的日志
                logPage = operationLogRepository.findByUserId(userId, pageable);
            } else if ("department_manager".equals(role)) {
                // 部门经理：查询本公司所有日志，但后续通过用户部门过滤
                logPage = operationLogRepository.findByCompanyName(companyName, pageable);

                // 手动过滤出本部门用户的操作日志
                List<OperationLog> departmentLogs = logPage.getContent().stream()
                        .filter(log -> {
                            User logUser = log.getUser();
                            if (logUser == null) return false;

                            // 检查日志用户的部门是否与当前用户的部门匹配
                            String logUserDept = logUser.getDepartment();
                            return logUserDept != null && logUserDept.equals(department);
                        })
                        .collect(Collectors.toList());

                // 重新分页
                int start = (int) pageable.getOffset();
                int end = Math.min((start + pageable.getPageSize()), departmentLogs.size());
                List<OperationLog> pageContent = start < end ?
                        departmentLogs.subList(start, end) : new ArrayList<>();

                logPage = new PageImpl<>(pageContent, pageable, departmentLogs.size());
            } else {
                // 管理员/HR看到所有日志
                logPage = operationLogRepository.findByCompanyName(companyName, pageable);
            }

            // 筛选条件处理
            List<OperationLog> filteredLogs = logPage.getContent().stream()
                    .filter(log -> {
                        if (operationType != null && !operationType.isEmpty()) {
                            return operationType.equals(log.getOperationType());
                        }
                        return true;
                    })
                    .filter(log -> {
                        if (userName != null && !userName.isEmpty()) {
                            User logUser = log.getUser();
                            if (logUser != null) {
                                return (logUser.getUsername() != null &&
                                        logUser.getUsername().contains(userName)) ||
                                        (logUser.getRealName() != null &&
                                                logUser.getRealName().contains(userName));
                            }
                        }
                        return true;
                    })
                    .filter(log -> {
                        LocalDateTime logTime = log.getCreatedAt();
                        if (startTime != null && logTime.isBefore(startTime)) {
                            return false;
                        }
                        if (endTime != null && logTime.isAfter(endTime)) {
                            return false;
                        }
                        return true;
                    })
                    .collect(Collectors.toList());

            // 转换为响应格式
            List<Map<String, Object>> logList = filteredLogs.stream()
                    .map(log -> {
                        Map<String, Object> logMap = new HashMap<>();
                        logMap.put("id", log.getId());
                        logMap.put("operationType", log.getOperationType());
                        logMap.put("targetTable", log.getTargetTable());
                        logMap.put("targetId", log.getTargetId());
                        logMap.put("target", getActivityTarget(log));
                        logMap.put("operationDetails", log.getOperationDetails());
                        logMap.put("ipAddress", log.getIpAddress());
                        logMap.put("createdAt", log.getCreatedAt());

                        User logUser = log.getUser();
                        if (logUser != null) {
                            logMap.put("user", Map.of(
                                    "id", logUser.getId(),
                                    "username", logUser.getUsername(),
                                    "realName", logUser.getRealName() != null ?
                                            logUser.getRealName() : logUser.getUsername(),
                                    "department", logUser.getDepartment() // 从User获取部门
                            ));
                        } else {
                            logMap.put("user", null);
                        }

                        logMap.put("status", "success");
                        logMap.put("companyName", log.getCompanyName());
                        return logMap;
                    })
                    .collect(Collectors.toList());

            // 构建分页结果
            Map<String, Object> result = new HashMap<>();
            result.put("list", logList);
            result.put("total", filteredLogs.size());
            result.put("page", page);
            result.put("size", size);
            result.put("pages", (int) Math.ceil((double) filteredLogs.size() / size));

            return ApiResponse.builder()
                    .success(true)
                    .message("获取操作日志成功")
                    .data(result)
                    .build();

        } catch (Exception e) {
            log.error("获取操作日志失败: {}", e.getMessage(), e);
            return ApiResponse.builder()
                    .success(false)
                    .message("获取操作日志失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }
    @Override
    public ApiResponse<Object> getRecentActivities(Long userId, String operationType, String userName,
                                                   LocalDateTime startTime, LocalDateTime endTime,
                                                   Integer page, Integer size) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            // ✅ 第一步：先全量查询（不分页），保持Admin全权限
            List<OperationLog> allLogs = List.of();
            String role = user.getRole();

            if ("admin".equals(role)) {
                allLogs = operationLogRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
                log.info("管理员查询（所有公司）- 共 {} 条日志", allLogs.size());
            }
            // ✅ 第二步：应用筛选条件（内存筛选）
            List<OperationLog> filteredLogs = allLogs.stream()
                    .filter(log -> operationType == null || operationType.isEmpty() ||
                            operationType.equals(log.getOperationType()))
                    .filter(log -> {
                        if (userName != null && !userName.isEmpty()) {
                            User logUser = log.getUser();
                            if (logUser != null) {
                                String logUserName = logUser.getUsername();
                                String logRealName = logUser.getRealName();
                                return (logUserName != null && logUserName.contains(userName)) ||
                                        (logRealName != null && logRealName.contains(userName));
                            }
                            return false;
                        }
                        return true;
                    })
                    .filter(log -> {
                        LocalDateTime logTime = log.getCreatedAt();
                        if (startTime != null && logTime.isBefore(startTime)) return false;
                        if (endTime != null && logTime.isAfter(endTime)) return false;
                        return true;
                    })
                    .collect(Collectors.toList());

            // ✅ 第三步：内存分页（关键修复）
            int total = filteredLogs.size(); // 筛选后的总数
            int start = page * size;
            int end = Math.min(start + size, total);

            // 防止越界
            if (start > total) {
                start = 0;
                end = 0;
            }

            List<OperationLog> pageData = start >= end ? new ArrayList<>() :
                    filteredLogs.subList(start, end);

            // ✅ 第四步：转换为前端格式，添加target字段
            List<Map<String, Object>> activities = pageData.stream()
                    .map(log -> {
                        Map<String, Object> activity = new HashMap<>();
                        activity.put("id", log.getId());
                        activity.put("time", log.getCreatedAt());
                        activity.put("type", log.getOperationType());
                        activity.put("action", getOperationTypeText(log.getOperationType()));
                        activity.put("description", log.getOperationDetails());

                        // ✅ 添加目标字段
                        activity.put("targetTable", log.getTargetTable());
                        activity.put("targetId", log.getTargetId());
                        activity.put("target", getActivityTarget(log)); // 关键修复

                        // 用户信息
                        User logUser = log.getUser();
                        if (logUser != null) {
                            activity.put("userId", logUser.getId());
                            activity.put("userName", logUser.getRealName() != null &&
                                    !logUser.getRealName().trim().isEmpty() ?
                                    logUser.getRealName() : logUser.getUsername());
                            activity.put("userDepartment", logUser.getDepartment());
                        }

                        activity.put("ipAddress", log.getIpAddress());
                        activity.put("status", "success");
                        activity.put("companyName", log.getCompanyName());
                        return activity;
                    })
                    .collect(Collectors.toList());

            // ✅ 第五步：构建正确分页结果
            Map<String, Object> result = new HashMap<>();
            result.put("activities", activities);
            result.put("total", total); // ✅ 筛选后的总数
            result.put("page", page);
            result.put("size", size);
            result.put("pages", (int) Math.ceil((double) total / size));

            log.info("返回活动记录: {} 条，筛选后总数: {}, 总页数: {}",
                    activities.size(), total, result.get("pages"));

            return ApiResponse.builder()
                    .success(true)
                    .message("获取活动记录成功")
                    .data(result)
                    .build();

        } catch (Exception e) {
            log.error("获取活动记录失败: {}", e.getMessage(), e);
            return ApiResponse.builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }
    /**
     * 完整的操作类型映射（补充所有缺失类型）
     */
    private String getOperationTypeText(String operationType) {
        Map<String, String> typeMap = new HashMap<>();

        // 员工档案相关
        typeMap.put("CREATE_EMPLOYEE_PROFILE", "创建员工档案");
        typeMap.put("UPDATE_EMPLOYEE_PROFILE", "更新员工档案");
        typeMap.put("DELETE_EMPLOYEE_PROFILE", "删除员工档案");
        typeMap.put("VIEW_EMPLOYEE_PROFILE", "查看员工档案");

        // 工作评价相关
        typeMap.put("CREATE_WORK_EVALUATION", "创建工作评价");
        typeMap.put("UPDATE_WORK_EVALUATION", "更新工作评价");
        typeMap.put("DELETE_WORK_EVALUATION", "删除工作评价");
        typeMap.put("VIEW_WORK_EVALUATION", "查看工作评价");

        // 申诉相关
        typeMap.put("CREATE_APPEAL", "提交申诉");
        typeMap.put("PROCESS_APPEAL", "处理申诉");
        typeMap.put("VIEW_APPEAL", "查看申诉");

        // 跨组织访问
        typeMap.put("REQUEST_CROSS_ORGANIZATION_ACCESS", "申请跨组织访问");
        typeMap.put("APPROVE_CROSS_ORGANIZATION_ACCESS", "审批跨组织访问");
        typeMap.put("VIEW_CROSS_ORGANIZATION_PROFILE", "查看跨组织档案");
        typeMap.put("REJECT_CROSS_ORGANIZATION_ACCESS", "拒绝跨组织访问");

        // 用户认证
        typeMap.put("USER_LOGIN", "用户登录");
        typeMap.put("USER_LOGOUT", "用户登出");
        typeMap.put("UPDATE_USER_INFO", "更新用户信息");

        // 默认返回原始值 + "操作"
        return typeMap.getOrDefault(operationType, operationType + "操作");
    }
    /**
     * 根据操作生成链接
     */
    private String getActivityLink(OperationLog log) {
        if (log.getTargetTable() == null || log.getTargetId() == null) {
            return null;
        }

        switch (log.getTargetTable()) {
            case "employee_profiles":
                return "/employees/" + log.getTargetId();
            case "work_evaluations":
                return "/evaluations/" + log.getTargetId();
            case "appeals":
                return "/appeals/" + log.getTargetId();
            case "cross_organization_access":
                return "/access-requests/" + log.getTargetId();
            default:
                return null;
        }
    }
    /**
     * 转换OperationLog为Map
     */
    private Map<String, Object> convertOperationLogToMap(OperationLog log) {
        Map<String, Object> logMap = new HashMap<>();
        logMap.put("id", log.getId());
        logMap.put("operationType", log.getOperationType());
        logMap.put("targetTable", log.getTargetTable());
        logMap.put("targetId", log.getTargetId());
        logMap.put("operationDetails", log.getOperationDetails());
        logMap.put("ipAddress", log.getIpAddress());
        logMap.put("createdAt", log.getCreatedAt());
        logMap.put("user", Map.of(
                "id", log.getUser().getId(),
                "username", log.getUser().getUsername(),
                "realName", log.getUser().getRealName() != null ? log.getUser().getRealName() : log.getUser().getUsername()
        ));
        logMap.put("status", "success"); // 默认成功，可扩展错误状态
        return logMap;
    }

    // 私有辅助方法
    private Long countEvaluationsByCompany(String companyName) {
        if (companyName == null || companyName.isEmpty()) {
            log.warn("公司名称为空，返回0");
            return 0L;
        }
        return workEvaluationRepository.countByCompanyName(companyName);
    }
    private Long countPendingAppealsByCompany(String companyName) {
        return appealRepository.findAll()
                .stream()
                .filter(a -> a.getWorkEvaluation() != null &&
                        a.getWorkEvaluation().getEmployeeProfile() != null &&
                        companyName.equals(a.getWorkEvaluation().getEmployeeProfile().getCompanyName()) &&
                        a.getAppealStatus() == AppealStatus.PENDING)
                .count();
    }
    private Long countPendingAccessRequestsByTargetCompany(String companyName) {
        return crossOrganizationAccessRepository.findAll()
                .stream()
                .filter(access -> access.getTargetEmployeeProfile() != null &&
                        companyName.equals(access.getTargetEmployeeProfile().getCompanyName()) &&
                        access.getAccessStatus() == AccessStatus.PENDING)
                .count();
    }
    private Map<String, Object> convertActivityToMap(OperationLog activity) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", activity.getId());
        map.put("time", activity.getCreatedAt());
        map.put("action", getOperationTypeDescription(activity.getOperationType()));
        map.put("target", getActivityTarget(activity));
        map.put("status", "成功");
        map.put("type", activity.getOperationType());
        // 获取用户ID - 通过User对象获取
        if (activity.getUser() != null) {
            map.put("userId", activity.getUser().getId());
        } else {
            map.put("userId", null);
        }
        map.put("link", getActivityLink(activity));
        return map;
    }
    private String getOperationTypeDescription(String operationType) {
        Map<String, String> typeMap = new HashMap<>();
        typeMap.put("CREATE_EMPLOYEE_PROFILE", "创建员工档案");
        typeMap.put("UPDATE_EMPLOYEE_PROFILE", "更新员工档案");
        typeMap.put("CREATE_WORK_EVALUATION", "创建工作评价");
        typeMap.put("UPDATE_WORK_EVALUATION", "更新工作评价");
        typeMap.put("CREATE_APPEAL", "提交申诉");
        typeMap.put("PROCESS_APPEAL", "处理申诉");
        typeMap.put("CREATE_ACCESS_REQUEST", "创建访问请求");
        typeMap.put("APPROVE_ACCESS_REQUEST", "审批访问请求");
        typeMap.put("USER_LOGIN", "用户登录");
        typeMap.put("USER_LOGOUT", "用户登出");

        return typeMap.getOrDefault(operationType, operationType);
    }
    private String getActivityTarget(OperationLog activity) {
        if (activity.getTargetTable() != null && activity.getTargetId() != null) {
            return activity.getTargetTable() + " #" + activity.getTargetId();
        }
        return "系统操作";
    }

}