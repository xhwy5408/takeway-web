package com.example.takeway_web.ai;

import com.example.takeway_web.ai.dto.ReviewAnalysis;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * AI 分析服务：编排 LLM 调用，处理降级逻辑。
 * 仅当 ai.llm.enabled=true 时创建。
 */
@Service
@ConditionalOnProperty(name = "ai.llm.enabled", havingValue = "true")
public class AiAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(AiAnalysisService.class);

    private final LlmClient llmClient;

    public AiAnalysisService(LlmClient llmClient) {
        this.llmClient = llmClient;
    }

    /**
     * 分析一条评价。
     * LLM 调用失败时返回 null，让调用方（ReviewService）决定是否填充默认值。
     *
     * @param restaurantName 餐厅名
     * @param score          评分
     * @param content        评价内容
     * @return 分析结果，失败时返回 null
     */
    public ReviewAnalysis analyzeReview(String restaurantName, int score, String content) {
        try {
            ReviewAnalysis result = llmClient.analyze(restaurantName, score, content);
            if (result == null) {
                log.warn("LLM 返回 null，评价内容: {}", content);
            }
            return result;
        } catch (Exception e) {
            log.error("AI 分析异常: {}", e.getMessage(), e);
            return null;
        }
    }
}
