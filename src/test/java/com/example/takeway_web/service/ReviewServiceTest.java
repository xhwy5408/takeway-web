package com.example.takeway_web.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.takeway_web.model.Review;
import com.example.takeway_web.model.User;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ReviewServiceTest {

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private UserService userService;

    private static int testUserId;
    private static int reviewId;

    @Test
    @Order(1)
    @DisplayName("添加评价")
    void testAddReview() {
        userService.register("testuser", "123456");
        User testUser = (User) userService.loadUserByUsername("testuser");
        testUserId = testUser.getId();

        reviewService.addReview("测试餐厅", 5, "非常好吃！", testUserId);

        IPage<Review> page = reviewService.searchReviews(null, null, 1);
        assertEquals(1, page.getTotal());
        Review r = page.getRecords().get(0);
        assertEquals("测试餐厅", r.getRestaurantName());
        assertEquals(5, r.getScore());
        assertEquals("testuser", r.getUsername());
        reviewId = r.getId();
    }

    @Test
    @Order(2)
    @DisplayName("关键字搜索")
    void testSearchByKeyword() {
        reviewService.addReview("海底捞", 4, "服务好", testUserId);
        reviewService.addReview("小龙坎", 3, "还行", testUserId);

        IPage<Review> result = reviewService.searchReviews("海底", null, 1);
        assertEquals(1, result.getTotal());
        assertEquals("海底捞", result.getRecords().get(0).getRestaurantName());
    }

    @Test
    @Order(3)
    @DisplayName("排序：按评分降序")
    void testSortByScoreDesc() {
        IPage<Review> result = reviewService.searchReviews(null, "scoreDesc", 1);
        assertEquals(3, result.getTotal());
        assertEquals(5, result.getRecords().get(0).getScore()); // 第一条是最高分
    }

    @Test
    @Order(4)
    @DisplayName("排序：按 ID 降序")
    void testSortByIdDesc() {
        IPage<Review> result = reviewService.searchReviews(null, "idDesc", 1);
        // 最新的评价排最前面（小火锅的 ID 最大）
        assertTrue(result.getRecords().get(0).getId() > result.getRecords().get(1).getId());
    }

    @Test
    @Order(5)
    @DisplayName("根据 ID 查询评价")
    void testGetReviewById() {
        Review review = reviewService.getReviewById(reviewId);
        assertNotNull(review);
        assertEquals("测试餐厅", review.getRestaurantName());
        assertEquals("testuser", review.getUsername());
    }

    @Test
    @Order(6)
    @DisplayName("更新评价")
    void testUpdateReview() {
        reviewService.updateReview(reviewId, "修改后的餐厅", 3, "改口了");
        Review updated = reviewService.getReviewById(reviewId);
        assertEquals("修改后的餐厅", updated.getRestaurantName());
        assertEquals(3, updated.getScore());
    }

    @Test
    @Order(7)
    @DisplayName("删除评价")
    void testDeleteReview() {
        reviewService.deleteReview(reviewId);
        Review deleted = reviewService.getReviewById(reviewId);
        assertNull(deleted);
    }

    @Test
    @Order(8)
    @DisplayName("空关键字返回全部")
    void testEmptyKeyword() {
        IPage<Review> result = reviewService.searchReviews("", null, 1);
        assertTrue(result.getTotal() > 0);
    }
}
