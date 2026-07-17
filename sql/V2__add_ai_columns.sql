-- 为 reviews 表新增 AI 分析字段
-- 执行方式：mysql -u root -p takeaway < sql/V2__add_ai_columns.sql

ALTER TABLE reviews
    ADD COLUMN sentiment  VARCHAR(10)  DEFAULT NULL COMMENT 'AI 情感分析：正面/中性/负面',
    ADD COLUMN tags       VARCHAR(500) DEFAULT NULL COMMENT 'AI 关键词标签，逗号分隔',
    ADD COLUMN ai_summary VARCHAR(500) DEFAULT NULL COMMENT 'AI 生成的一句话摘要';
