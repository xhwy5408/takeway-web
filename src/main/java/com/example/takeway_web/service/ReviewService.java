package com.example.takeway_web.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.takeway_web.mapper.ReviewMapper;
import com.example.takeway_web.model.Review;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;

    private static final int PAGE_SIZE = 5;

    /**
     * 分页搜索评价
     */
    public IPage<Review> searchReviews(String keyword, String orderBy, int pageNum) {
        Page<Review> page = new Page<>(pageNum, PAGE_SIZE);
        return reviewMapper.selectPageWithUser(page, keyword, orderBy);
    }

    /**
     * 添加评价
     */
    public void addReview(String name, int score, String content, int userId) {
        Review review = new Review();
        review.setRestaurantName(name);
        review.setScore(score);
        review.setContent(content);
        review.setUserId(userId);
        reviewMapper.insert(review);
    }

    /**
     * 删除评价
     */
    public void deleteReview(int id) {
        reviewMapper.deleteById(id);
    }

    /**
     * 根据 ID 查询评价（含用户名）
     */
    public Review getReviewById(int id) {
        return reviewMapper.selectByIdWithUser(id);
    }

    /**
     * 更新评价
     */
    public void updateReview(int id, String name, int score, String content) {
        Review review = new Review();
        review.setId(id);
        review.setRestaurantName(name);
        review.setScore(score);
        review.setContent(content);
        reviewMapper.updateById(review);
    }
}
