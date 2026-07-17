package com.example.takeway_web.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("reviews")
public class Review {

    @TableId(type = IdType.AUTO)
    private Integer id;
    private String restaurantName;
    private Integer score;
    private String content;
    private LocalDateTime createdAt;
    private Integer userId;

    /** 非数据库字段，来自 JOIN users 表 */
    @TableField(exist = false)
    private String username;

    /** AI 情感分析：正面 / 中性 / 负面 */
    private String sentiment;

    /** AI 提取的关键词标签，以逗号分隔存储 */
    private String tags;

    /** AI 生成的一句话摘要 */
    private String aiSummary;

    public Review() {}

    public Review(Integer id, String restaurantName, Integer score, String content,
                  LocalDateTime createdAt, Integer userId, String username) {
        this.id = id;
        this.restaurantName = restaurantName;
        this.score = score;
        this.content = content;
        this.createdAt = createdAt;
        this.userId = userId;
        this.username = username;
    }

    // Getters and Setters (MyBatis-Plus 通过反射也可以工作，但显式写更安全)
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getSentiment() { return sentiment; }
    public void setSentiment(String sentiment) { this.sentiment = sentiment; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    public String getAiSummary() { return aiSummary; }
    public void setAiSummary(String aiSummary) { this.aiSummary = aiSummary; }
}
