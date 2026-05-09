package cn.edu.zjut.service;

import cn.edu.zjut.config.QwenConfig;
import cn.edu.zjut.service.dto.response.ApiResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiService {

    private final QwenConfig qwenConfig;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 使用通义千问润色评价内容
     */
    public ApiResponse<String> polishEvaluationContent(String content) {
        if (!qwenConfig.isEnabled()) {
            return ApiResponse.<String>builder()
                    .success(false)
                    .message("AI服务未启用，请在配置中设置 ai.qwen.enabled=true")
                    .data(null)
                    .build();
        }

        if (content == null || content.trim().isEmpty()) {
            return ApiResponse.<String>builder()
                    .success(false)
                    .message("评价内容不能为空")
                    .data(null)
                    .build();
        }

        try {
            String prompt = buildPrompt(content);
            Map<String, Object> requestBody = buildRequestBody(prompt);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + qwenConfig.getApiKey());
            headers.set("X-DashScope-SSE", "disable"); // 禁用SSE

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            log.info("开始调用通义千问API进行润色，内容长度: {}", content.length());

            ResponseEntity<String> response = restTemplate.exchange(
                    qwenConfig.getApiUrl(),
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            return parseResponse(response);

        } catch (Exception e) {
            log.error("通义千问API调用失败: {}", e.getMessage(), e);
            return ApiResponse.<String>builder()
                    .success(false)
                    .message("AI润色失败: " + e.getMessage() +
                            "。请检查：1. API密钥是否正确 2. 是否开通了灵积模型服务")
                    .data(null)
                    .build();
        }
    }

    private String buildPrompt(String content) {
        return """
            你是一位专业的人力资源顾问。请帮我润色以下工作评价内容，要求：
            1. 保持专业、客观、建设性的语气
            2. 语句通顺，表达清晰
            3. 避免过于口语化，使用职场专业术语
            4. 保持原意不变，只做语言和结构优化
            5. 评价应该具体、有建设性
            6. 如果是负面评价，请注意措辞，保持专业性
            
            原始内容：
            """ + content + """
            
            请直接返回润色后的内容，不要添加任何解释或说明。
            """;
    }

    private Map<String, Object> buildRequestBody(String prompt) {
        Map<String, Object> requestBody = new HashMap<>();

        Map<String, Object> input = new HashMap<>();
        input.put("messages", Arrays.asList(
                Map.of("role", "system", "content", "You are a professional HR assistant."),
                Map.of("role", "user", "content", prompt)
        ));

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("temperature", qwenConfig.getTemperature());
        parameters.put("max_tokens", qwenConfig.getMaxTokens());
        parameters.put("result_format", "message");
        parameters.put("top_p", 0.8);
        parameters.put("top_k", 50);

        requestBody.put("model", qwenConfig.getModel());
        requestBody.put("input", input);
        requestBody.put("parameters", parameters);

        return requestBody;
    }

    private ApiResponse<String> parseResponse(ResponseEntity<String> response) {
        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            return ApiResponse.<String>builder()
                    .success(false)
                    .message("AI服务返回异常状态: " + response.getStatusCode())
                    .data(null)
                    .build();
        }

        try {
            JsonNode root = objectMapper.readTree(response.getBody());

            // 检查是否有错误
            if (root.has("code") && root.get("code").asText().equals("AccessDenied")) {
                return ApiResponse.<String>builder()
                        .success(false)
                        .message("API访问被拒绝，请检查：1. API密钥是否正确 2. 是否开通了该模型服务")
                        .data(null)
                        .build();
            }

            JsonNode output = root.path("output");
            if (output.isMissingNode()) {
                return ApiResponse.<String>builder()
                        .success(false)
                        .message("AI服务返回格式错误：缺少output字段")
                        .data(null)
                        .build();
            }

            JsonNode choices = output.path("choices");
            if (choices.isMissingNode() || !choices.isArray() || choices.isEmpty()) {
                return ApiResponse.<String>builder()
                        .success(false)
                        .message("AI服务返回格式错误：缺少choices或choices为空")
                        .data(null)
                        .build();
            }

            JsonNode firstChoice = choices.get(0);
            JsonNode message = firstChoice.path("message");

            if (message.isMissingNode()) {
                return ApiResponse.<String>builder()
                        .success(false)
                        .message("AI服务返回格式错误：缺少message字段")
                        .data(null)
                        .build();
            }

            String polishedContent = message.path("content").asText();

            if (polishedContent == null || polishedContent.trim().isEmpty()) {
                return ApiResponse.<String>builder()
                        .success(false)
                        .message("AI返回内容为空")
                        .data(null)
                        .build();
            }

            return ApiResponse.<String>builder()
                    .success(true)
                    .message("润色成功")
                    .data(polishedContent.trim())
                    .build();

        } catch (Exception e) {
            log.error("解析AI响应失败: {}", e.getMessage());
            log.error("原始响应: {}", response.getBody());
            return ApiResponse.<String>builder()
                    .success(false)
                    .message("解析AI响应失败: " + e.getMessage())
                    .data(null)
                    .build();
        }
    }

    public ApiResponse<List<String>> polishBatch(List<String> contents) {
        // 批量处理逻辑（如果需要）
        return ApiResponse.<List<String>>builder()
                .success(false)
                .message("批量功能开发中")
                .data(null)
                .build();
    }
}