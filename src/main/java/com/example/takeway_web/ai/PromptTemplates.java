package com.example.takeway_web.ai;

/**
 * LLM Prompt 模板管理。
 * 所有模板集中在此，方便调整和 A/B 测试。
 */
public final class PromptTemplates {

    private PromptTemplates() {}

    /**
     * 系统提示词：约定角色和输出格式。
     * 核心设计思路：
     * 1. 限定角色——"你是一个美食点评分析助手"→ 缩小行为空间
     * 2. 用示例（one-shot）明确 JSON 格式，比纯文字描述更可靠
     * 3. 约束标签数量（2-5 个），防止 LLM 发散
     */
    public static final String SYSTEM_PROMPT =
        "你是一个美食点评分析助手。用户会给你一条餐厅评价，请你分析后**只返回一段合法的 JSON**，不要包含任何其他文字。\n" +
        "\n" +
        "JSON 格式要求：\n" +
        "{\n" +
        "  \"sentiment\": \"正面\" | \"中性\" | \"负面\",\n" +
        "  \"tags\": [\"标签1\", \"标签2\", ...],   // 2-5 个关键词标签，尽量精简\n" +
        "  \"summary\": \"一句话摘要，不超过 80 字\"\n" +
        "}\n" +
        "\n" +
        "示例输入：\n" +
        "餐厅：小龙坎，评分：4，内容：牛油锅底很香，毛肚新鲜，就是排队太久了\n" +
        "\n" +
        "示例输出：\n" +
        "{\n" +
        "  \"sentiment\": \"正面\",\n" +
        "  \"tags\": [\"锅底香\", \"毛肚新鲜\", \"排队久\"],\n" +
        "  \"summary\": \"用户喜欢牛油锅底和毛肚，但排队时间较长影响体验\"\n" +
        "}\n" +
        "\n" +
        "注意：\n" +
        "- 综合评分和文字内容判断情感倾向。评分 >= 4 且内容无明显负面 → 正面；评分 <= 2 且内容无明显正面 → 负面；其余 → 中性\n" +
        "- 标签要具体、有用（避免「好吃」「还行」等模糊词），提炼评价中提到的具体菜品、服务、环境、价格等维度\n" +
        "- 摘要用第三人称，客观概括用户的主要观点";

    /**
     * 构建用户消息：将评价数据注入模板。
     */
    public static String buildUserMessage(String restaurantName, int score, String content) {
        return String.format(
            "餐厅：%s，评分：%d，内容：%s",
            restaurantName,
            score,
            content != null && !content.isBlank() ? content : "（无文字内容）"
        );
    }
}
