package com.example.takeway_web.service;

import com.example.takeway_web.model.Review;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ReviewService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final int PAGE_SIZE = 5;

    public List<Review> searchReviews(String keyword, String orderBy, int page) {
        int offset = (page - 1) * PAGE_SIZE;

        StringBuilder sql = new StringBuilder(
            "SELECT r.*, u.username FROM reviews r " +
            "LEFT JOIN users u ON r.user_id = u.id " +
            "WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND r.restaurant_name LIKE ?");
            params.add("%" + keyword.trim() + "%");
        }

        // 白名单排序，防止 SQL 注入
        if ("scoreDesc".equals(orderBy)) {
            sql.append(" ORDER BY r.score DESC");
        } else if ("idDesc".equals(orderBy)) {
            sql.append(" ORDER BY r.id DESC");
        } else {
            sql.append(" ORDER BY r.id ASC");
        }

        sql.append(" LIMIT ? OFFSET ?");
        params.add(PAGE_SIZE);
        params.add(offset);

        return jdbcTemplate.query(sql.toString(),
            (rs, rowNum) -> new Review(
                rs.getInt("id"),
                rs.getString("restaurant_name"),
                rs.getInt("score"),
                rs.getString("content"),
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getInt("user_id"),
                rs.getString("username")
            ),
            params.toArray()
        );
    }

    public void addReview(String name, int score, String content, int userId) {
        String sql = "INSERT INTO reviews (restaurant_name, score, content, user_id) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, name, score, content, userId);
    }

    public void deleteReview(int id) {
        String sql = "DELETE FROM reviews WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    public Review getReviewById(int id) {
        String sql = "SELECT r.*, u.username FROM reviews r " +
                     "LEFT JOIN users u ON r.user_id = u.id " +
                     "WHERE r.id = ?";
        return jdbcTemplate.queryForObject(sql,
            (rs, rowNum) -> new Review(
                rs.getInt("id"),
                rs.getString("restaurant_name"),
                rs.getInt("score"),
                rs.getString("content"),
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getInt("user_id"),
                rs.getString("username")
            ),
            id
        );
    }

    public void updateReview(int id, String name, int score, String content) {
        String sql = "UPDATE reviews SET restaurant_name = ?, score = ?, content = ? WHERE id = ?";
        jdbcTemplate.update(sql, name, score, content, id);
    }
}
