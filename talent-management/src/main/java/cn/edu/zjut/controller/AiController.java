package cn.edu.zjut.controller;

import cn.edu.zjut.service.AiService;
import cn.edu.zjut.service.dto.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@Tag(name = "AI助手", description = "AI智能助手相关接口")
public class AiController {

    private final AiService aiService;

    /**
     * 润色工作评价内容
     */
    @PostMapping("/polish-evaluation")
    @Operation(summary = "润色评价内容", description = "使用AI对工作评价内容进行专业润色")
    public ResponseEntity<ApiResponse<String>> polishEvaluationContent(
            @RequestBody Map<String, String> request) {

        try {
            String content = request.get("content");
            if (content == null || content.trim().isEmpty()) {
                return ResponseEntity.ok(ApiResponse.<String>builder()
                        .success(false)
                        .message("评价内容不能为空")
                        .data(null)
                        .build());
            }

            // 调用AI服务
            ApiResponse<String> response = aiService.polishEvaluationContent(content);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("调用AI润色接口失败: {}", e.getMessage(), e);
            return ResponseEntity.ok(ApiResponse.<String>builder()
                    .success(false)
                    .message("调用失败: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }
}