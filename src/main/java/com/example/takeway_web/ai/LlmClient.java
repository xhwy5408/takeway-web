package com.example.takeway_web.ai;

import com.example.takeway_web.ai.dto.ChatRequest;
import com.example.takeway_web.ai.dto.ChatResponse;
import com.example.takeway_web.ai.dto.ReviewAnalysis;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

/**
 * LLM API 调用客户端。
 * 兼容 OpenAI / DeepSeek / 通义千问等兼容 OpenAI 接口格式的服务。
 * 仅当 ai.llm.enabled=true 时创建。
 */
@Component
@ConditionalOnProperty(name = "ai.llm.enabled", havingValue = "true")
public class LlmClient {

    private static final Logger log = LoggerFactory.getLogger(LlmClient.class);

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String baseUrl;
    private final String model;
    private final int timeoutMs;

    public LlmClient(RestTemplate restTemplate,
                     ObjectMapper objectMapper,
                     @Value("${ai.llm.api-key:}") String apiKey,
                     @Value("${ai.llm.base-url:https://api.deepseek.com/v1}") String baseUrl,
                     @Value("${ai.llm.model:deepseek-chat}") String model,
                     @Value("${ai.llm.timeout:15000}") int timeoutMs) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.model = model;
        this.timeoutMs = timeoutMs;
    }

    /**
     * 对一条评价进行 AI 分析。
     *
     * @param restaurantName 餐厅名
     * @param score          评分 1-5
     * @param content        评价正文
     * @return 分析结果；调用失败时返回 null（上层做好降级处理）
     */
    public ReviewAnalysis analyze(String restaurantName, int score, String content) {
        String systemPrompt = PromptTemplates.SYSTEM_PROMPT;
        String userMessage = PromptTemplates.buildUserMessage(restaurantName, score, content);

        ChatRequest request = new ChatRequest(
            model,
            List.of(
                new ChatRequest.Message("system", systemPrompt),
                new ChatRequest.Message("user", userMessage)
            ),
            0.3,   // 低温度降低随机性，保证 JSON 格式稳定
            512     // max_tokens，分析结果一般不超过 200 tokens
        );

        // 部分模型支持 response_format，设置 json_object 模式
        request.setResponseFormat(new ChatRequest.ResponseFormat("json_object"));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        // 重试最多 2 次：第 1 次失败可能是网络抖动，第 2 次仍然失败则放弃
        Exception lastException = null;
        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                log.info("LLM API 调用 (第 {} 次), 餐厅: {}", attempt, restaurantName);
                HttpEntity<ChatRequest> entity = new HttpEntity<>(request, headers);
                ResponseEntity<ChatResponse> response = restTemplate.exchange(
                    baseUrl + "/chat/completions",
                    HttpMethod.POST,
                    entity,
                    ChatResponse.class
                );

                ChatResponse body = response.getBody();
                if (body == null || body.getChoices() == null || body.getChoices().isEmpty()) {
                    log.warn("LLM 返回空响应 (第 {} 次)", attempt);
                    continue;
                }

                String rawJson = body.getChoices().get(0).getMessage().getContent();
                log.info("LLM 返回内容: {}", rawJson);

                return parseAnalysis(rawJson);

            } catch (RestClientException e) {
                lastException = e;
                log.warn("LLM API 网络异常 (第 {} 次): {}", attempt, e.getMessage());
            } catch (JsonProcessingException e) {
                lastException = e;
                log.warn("LLM 返回 JSON 解析失败 (第 {} 次): {}", attempt, e.getMessage());
            }
        }

        log.error("LLM 分析失败，已重试 2 次，返回 null。最后异常: {}",
            lastException != null ? lastException.getMessage() : "unknown");
        return null;
    }

    /**
     * 解析 LLM 返回的 JSON 字符串为 ReviewAnalysis。
     * 做一层容错：如果 LLM 返回的内容被 markdown code block 包裹，去掉包裹符再解析。
     */
    ReviewAnalysis parseAnalysis(String rawJson) throws JsonProcessingException {
        if (rawJson == null || rawJson.isBlank()) {
            throw new JsonProcessingException("LLM 返回空内容") {};
        }

        String json = rawJson.trim();

        // 容错：去掉可能的 markdown 代码块包裹 ```json ... ```
        if (json.startsWith("```")) {
            json = json.replaceAll("^```(?:json)?\\s*", "")
                       .replaceAll("\\s*```$", "");
        }

        return objectMapper.readValue(json, ReviewAnalysis.class);
    }
}
