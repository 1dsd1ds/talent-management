package cn.edu.zjut.service;

import cn.edu.zjut.bean.EmployeeProfile;
import cn.edu.zjut.bean.OperationLog;
import cn.edu.zjut.entity.User;
import cn.edu.zjut.repository.OperationLogRepository;
import cn.edu.zjut.service.dto.response.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogService {

    private final OperationLogRepository operationLogRepository;
    private final HttpServletRequest httpServletRequest;
    private final ObjectMapper objectMapper;
    public static final String UPDATE_WORK_EVALUATION_FROM_APPEAL = "UPDATE_WORK_EVALUATION_FROM_APPEAL";

    /**
     * 记录员工档案创建操作
     */
    public void logEmployeeProfileCreation(User user, EmployeeProfile profile) {
        try {
            OperationLog log = new OperationLog();
            log.setUser(user);
            log.setCompanyName(user.getCompanyName());
            log.setOperationType("CREATE_EMPLOYEE_PROFILE");
            log.setTargetTable("employee_profiles");
            log.setTargetId(profile.getId());

            // 构建操作详情 Map
            Map<String, Object> details = new HashMap<>();
            details.put("employeeId", profile.getEmployeeId());
            details.put("employeeName", profile.getName());
            details.put("department", profile.getDepartment());
            details.put("position", profile.getPosition());
            details.put("entryDate", profile.getEntryDate());

            // 使用 Jackson 正确序列化为 JSON 字符串
            log.setOperationDetails(objectMapper.writeValueAsString(details));

            log.setIpAddress(getClientIpAddress());
            log.setUserAgent(getUserAgent());
            log.setCreatedAt(LocalDateTime.now());

            operationLogRepository.save(log);
        } catch (Exception e) {
            log.error("记录操作日志失败: {}", e.getMessage(), e);
            // 不要抛出异常，避免影响主业务流程
        }
    }

    /**
     * 记录通用操作日志
     */
    public void logOperation(User user, String operationType, String targetTable, Integer targetId, String details) {
        try {
            OperationLog log = new OperationLog();
            log.setUser(user);
            log.setCompanyName(user.getCompanyName());
            log.setOperationType(operationType);
            log.setTargetTable(targetTable);
            log.setTargetId(targetId);

            // 确保 details 是有效的 JSON 格式
            String jsonDetails;
            if (details == null || details.trim().isEmpty()) {
                jsonDetails = "{}";
            } else if (!details.trim().startsWith("{")) {
                // 如果不是 JSON 对象格式，包装成 JSON
                Map<String, String> wrapper = new HashMap<>();
                wrapper.put("message", details);
                jsonDetails = objectMapper.writeValueAsString(wrapper);
            } else {
                // 已经是 JSON 字符串，验证是否正确
                try {
                    objectMapper.readTree(details);
                    jsonDetails = details;
                } catch (Exception e) {
                    // 无效的 JSON，重新包装
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "Invalid JSON: " + details);
                    jsonDetails = objectMapper.writeValueAsString(error);
                }
            }

            log.setOperationDetails(jsonDetails);
            log.setIpAddress(getClientIpAddress());
            log.setUserAgent(getUserAgent());
            log.setCreatedAt(LocalDateTime.now());

            operationLogRepository.save(log);
        } catch (Exception e) {
            log.error("记录操作日志失败: {}", e.getMessage(), e);
            // 不抛出异常，避免影响主业务流程
        }
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress() {
        String xForwardedFor = httpServletRequest.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = httpServletRequest.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }

        return httpServletRequest.getRemoteAddr();
    }

    /**
     * 获取操作日志列表（分页+筛选）
     */
    public ApiResponse<Object> getOperationLogs(User currentUser, String operationType, String userName,
                                                LocalDateTime startTime, LocalDateTime endTime,
                                                Integer page, Integer size) {
        try {
            String companyName = currentUser.getCompanyName();
            String department = currentUser.getDepartment();
            String role = currentUser.getRole();

            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

            Page<OperationLog> logPage;

            // 根据角色获取不同范围的日志
            if ("employee".equals(role)) {
                logPage = operationLogRepository.findByUserId(currentUser.getId(), pageable);
            } else if ("department_manager".equals(role)) {
                logPage = operationLogRepository.findByCompanyNameAndDepartment(companyName, department, pageable);
            } else {
                logPage = operationLogRepository.findByCompanyName(companyName, pageable);
            }

            // 筛选条件应用
            List<OperationLog> filteredLogs = logPage.getContent().stream()
                    .filter(log -> operationType == null || operationType.isEmpty() || operationType.equals(log.getOperationType()))
                    .filter(log -> {
                        if (userName == null || userName.isEmpty()) return true;
                        return log.getUser().getUsername().contains(userName) ||
                                (log.getUser().getRealName() != null && log.getUser().getRealName().contains(userName));
                    })
                    .filter(log -> {
                        LocalDateTime logTime = log.getCreatedAt();
                        if (startTime != null && logTime.isBefore(startTime)) return false;
                        if (endTime != null && logTime.isAfter(endTime)) return false;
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
                        logMap.put("operationDetails", log.getOperationDetails());
                        logMap.put("ipAddress", log.getIpAddress());
                        logMap.put("createdAt", log.getCreatedAt());
                        logMap.put("user", Map.of(
                                "id", log.getUser().getId(),
                                "username", log.getUser().getUsername(),
                                "realName", log.getUser().getRealName() != null ?
                                        log.getUser().getRealName() : log.getUser().getUsername()
                        ));
                        logMap.put("status", "success");
                        return logMap;
                    })
                    .collect(Collectors.toList());

            // 构建分页结果
            Map<String, Object> result = new HashMap<>();
            result.put("list", logList);
            result.put("total", logList.size());
            result.put("page", page);
            result.put("size", size);
            result.put("pages", (int) Math.ceil((double) logList.size() / size));

            return ApiResponse.builder()
                    .success(true)
                    .message("获取操作日志成功")
                    .data(result)
                    .build();

        } catch (Exception e) {
            log.error("获取操作日志失败: {}", e.getMessage(), e);
            return ApiResponse.builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }
    /**
     * 获取User-Agent
     */
    private String getUserAgent() {
        return httpServletRequest.getHeader("User-Agent");
    }

    public void logOperationFromAppeal(User user, String operationType, String targetTable,
                                       Integer targetId, Integer appealId, String details) {
        try {
            OperationLog log = new OperationLog();
            log.setUser(user);
            log.setCompanyName(user.getCompanyName());
            log.setOperationType(operationType);
            log.setTargetTable(targetTable);
            log.setTargetId(targetId);

            Map<String, Object> logDetails = new HashMap<>();
            logDetails.put("message", details);
            logDetails.put("appealId", appealId);
            logDetails.put("operation", "申诉联动修改");

            log.setOperationDetails(objectMapper.writeValueAsString(logDetails));
            log.setIpAddress(getClientIpAddress());
            log.setCreatedAt(LocalDateTime.now());

            operationLogRepository.save(log);
        } catch (Exception e) {
            log.error("记录操作日志失败: {}", e.getMessage(), e);
        }
    }
}