package com.example.takeway_web.model;

import java.time.LocalDateTime;

public class Review {
    private int id;
    private String restaurantName;
    private int score;
    private String content;
    private LocalDateTime createdAt;
    private int userId;
    private String username;

    public Review(int id, String restaurantName, int score, String content,
                  LocalDateTime createdAt, int userId, String username) {
        this.id = id;
        this.restaurantName = restaurantName;
        this.score = score;
        this.content = content;
        this.createdAt = createdAt;
        this.userId = userId;
        this.username = username;
    }

    public int getId() { return id; }
    public String getRestaurantName() { return restaurantName; }
    public int getScore() { return score; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public int getUserId() { return userId; }
    public String getUsername() { return username; }
}
