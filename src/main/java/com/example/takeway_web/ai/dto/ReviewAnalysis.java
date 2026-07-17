package com.example.takeway_web.ai.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * LLM 返回的评价分析结果。
 * 由 PromptTemplates 中约定的 JSON Schema 驱动，LlmClient 反序列化此对象。
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ReviewAnalysis {

    /**
     * 情感倾向："正面" / "中性" / "负面"
     */
    private String sentiment;

    /**
     * 关键词标签列表，如 ["服务好", "价格偏高", "环境优雅"]
     */
    private List<String> tags;

    /**
     * 一句话摘要
     */
    private String summary;

    public ReviewAnalysis() {}

    public ReviewAnalysis(String sentiment, List<String> tags, String summary) {
        this.sentiment = sentiment;
        this.tags = tags;
        this.summary = summary;
    }

    public String getSentiment() { return sentiment; }
    public void setSentiment(String sentiment) { this.sentiment = sentiment; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
}
