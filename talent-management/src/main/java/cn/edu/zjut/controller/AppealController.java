package cn.edu.zjut.controller;

import cn.edu.zjut.bean.AppealStatus;
import cn.edu.zjut.entity.User;
import cn.edu.zjut.service.AppealService;
import cn.edu.zjut.service.AuthService;
import cn.edu.zjut.service.dto.request.CreateAppealRequest;
import cn.edu.zjut.service.dto.request.UpdateWorkEvaluationRequest;
import cn.edu.zjut.service.dto.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
@Slf4j
@RestController
@RequestMapping("/api/appeals")
@RequiredArgsConstructor
public class AppealController {

    private final AppealService appealService;
    private final AuthService authService;
    @Value("${app.file.upload.base-path:/tmp/uploads}")
    private String uploadBasePath;
    /**
     * 创建申诉
     */
    @PostMapping
    public ResponseEntity<ApiResponse<?>> createAppeal(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody CreateAppealRequest request) {

        try {
            User currentUser = resolveCurrentUser(token);
            if (currentUser == null) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("未认证或用户不存在")
                        .data(null)
                        .build());
            }

            ApiResponse<?> response = appealService.createAppeal(request, currentUser);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("创建失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 处理申诉
     */
    @PostMapping("/{id}/process")
    public ResponseEntity<ApiResponse<?>> processAppeal(
            @RequestHeader("Authorization") String token,
            @PathVariable Integer id,
            @RequestParam String processResult,
            @RequestParam(required = false) String processNotes,
            @RequestParam AppealStatus status,
            @RequestParam(required = false) Integer workEvaluationId,
            @RequestBody(required = false) UpdateWorkEvaluationRequest evaluationUpdateRequest) {
        log.info("=== 处理申诉请求 ===");
        log.info("申诉ID: {}", id);
        log.info("处理结果: {}", processResult);
        log.info("申诉状态: {}", status);
        log.info("工作评价ID: {}", workEvaluationId);  // 检查是否为 null
        log.info("评价更新请求: {}", evaluationUpdateRequest);
        log.info("===================");
        try {
            User currentUser = resolveCurrentUser(token);
            if (currentUser == null) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("未认证或用户不存在")
                        .data(null)
                        .build());
            }

            ApiResponse<?> response = appealService.processAppeal(
                    id, processResult, processNotes, status, currentUser,
                    workEvaluationId, evaluationUpdateRequest);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("处理失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 获取申诉列表
     */
    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAppeals(
            @RequestHeader("Authorization") String token,
            @RequestParam(required = false) String status) {

        try {
            User currentUser = resolveCurrentUser(token);
            if (currentUser == null) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("未认证或用户不存在")
                        .data(null)
                        .build());
            }

            AppealStatus appealStatus = null;
            if (status != null && !status.isEmpty()) {
                try {
                    // 转换为大写匹配枚举值（PENDING, RESOLVED, REJECTED）
                    appealStatus = AppealStatus.valueOf(status.toUpperCase());
                } catch (IllegalArgumentException e) {
                    return ResponseEntity.ok(ApiResponse.builder()
                            .success(false)
                            .message("无效的状态参数: " + status)
                            .data(null)
                            .build());
                }
            }

            ApiResponse<?> response = appealService.getAppeals(appealStatus, currentUser);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }
    /**
     * 上传申诉证据材料
     */
    @PostMapping("/appeal-evidence")
    public ResponseEntity<ApiResponse<Map<String, Object>>> uploadAppealEvidence(
            @RequestHeader("Authorization") String token,
            @RequestParam("file") MultipartFile file) {

        try {
            // 1. 验证用户登录
            User currentUser = resolveCurrentUser(token);
            if (currentUser == null) {
                return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("未认证或用户不存在")
                        .data(null)
                        .build());
            }

            // 2. 验证文件
            if (file == null || file.isEmpty()) {
                return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("文件不能为空")
                        .data(null)
                        .build());
            }

            // 3. 验证文件类型和大小
            String originalFilename = file.getOriginalFilename();
            String contentType = file.getContentType();
            long fileSize = file.getSize();

            // 检查文件类型
            boolean isImage = contentType != null && contentType.startsWith("image/");
            boolean isDoc = contentType != null && (
                    contentType.equals("application/pdf") ||
                            contentType.equals("application/msword") ||
                            contentType.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
            );

            if (!isImage && !isDoc) {
                return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("不支持的文件类型，请上传图片(jpg/png)或文档(pdf/doc/docx)")
                        .data(null)
                        .build());
            }

            // 检查文件大小 (图片5MB，文档10MB)
            long maxSize = isImage ? 5 * 1024 * 1024 : 10 * 1024 * 1024;
            if (fileSize > maxSize) {
                return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("文件大小超过限制，" + (isImage ? "图片" : "文档") + "最大" + (isImage ? "5MB" : "10MB"))
                        .data(null)
                        .build());
            }

            // 4. 使用配置的路径
            String uploadDir = uploadBasePath;
            if (!uploadDir.endsWith("/") && !uploadDir.endsWith("\\")) {
                uploadDir += "/";
            }
            uploadDir += "appeal-evidence/";

            File destDir = new File(uploadDir);
            if (!destDir.exists()) {
                boolean created = destDir.mkdirs();
                if (!created) {
                    return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                            .success(false)
                            .message("无法创建存储目录")
                            .data(null)
                            .build());
                }
            }

            // 5. 保存文件
            String storedFilename = generateStoredFilename(file.getOriginalFilename());
            File destFile = new File(uploadDir + storedFilename);
            file.transferTo(destFile);

            // 6. 返回可访问的URL（关键点）
            String fileUrl = "/uploads/appeal-evidence/" + storedFilename;

            Map<String, Object> result = new HashMap<>();
            result.put("url", fileUrl);  // 返回相对URL路径
            result.put("filename", file.getOriginalFilename());
            result.put("size", fileSize);
            result.put("mimeType", contentType);
            result.put("type", isImage ? "image" : "file");


            return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("上传成功")
                    .data(result)
                    .build());

        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("上传失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 生成安全的存储文件名
     */
    private String generateStoredFilename(String originalFilename) {
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        return "appeal_" + System.currentTimeMillis() + "_" +
                UUID.randomUUID().toString().replace("-", "").substring(0, 8) +
                fileExtension;
    }

    /**
     * 从Token解析当前用户
     */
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
     * 获取申诉详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getAppealById(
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

            ApiResponse<?> response = appealService.getAppealById(id, currentUser);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 获取我的申诉列表
     */
    @GetMapping("/my-appeals")
    public ResponseEntity<ApiResponse<?>> getMyAppeals(
            @RequestHeader("Authorization") String token,
            @RequestParam(required = false) AppealStatus status) {

        try {
            Map<String, Object> userInfo = authService.getUserInfoFromToken(token);
            if (!Boolean.TRUE.equals(userInfo.get("valid"))) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("Token无效")
                        .data(null)
                        .build());
            }

            String username = (String) userInfo.get("username");
            User currentUser = authService.getUserByUsername(username);

            ApiResponse<?> response = appealService.getMyAppeals(currentUser, status);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

    /**
     * 获取申诉统计
     */
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<?>> getAppealStatistics(
            @RequestHeader("Authorization") String token) {

        try {
            Map<String, Object> userInfo = authService.getUserInfoFromToken(token);
            if (!Boolean.TRUE.equals(userInfo.get("valid"))) {
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(false)
                        .message("Token无效")
                        .data(null)
                        .build());
            }

            String username = (String) userInfo.get("username");
            User currentUser = authService.getUserByUsername(username);

            ApiResponse<?> response = appealService.getAppealStatistics(currentUser);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(false)
                    .message("获取失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }
}