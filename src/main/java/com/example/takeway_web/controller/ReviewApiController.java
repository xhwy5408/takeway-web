package com.example.takeway_web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.takeway_web.model.Review;
import com.example.takeway_web.model.User;
import com.example.takeway_web.service.ReviewService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@Validated
public class ReviewApiController {

    @Autowired
    private ReviewService reviewService;

    /**
     * GET /api/reviews?keyword=&orderBy=idDesc&page=1
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String orderBy,
            @RequestParam(defaultValue = "1") int page) {

        IPage<Review> result = reviewService.searchReviews(keyword, orderBy, page);

        return ResponseEntity.ok(Map.of(
            "data", result.getRecords(),
            "total", result.getTotal(),
            "currentPage", page,
            "totalPages", (int) Math.ceil((double) result.getTotal() / 5)
        ));
    }

    /**
     * GET /api/reviews/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Review> getById(@PathVariable int id) {
        Review review = reviewService.getReviewById(id);
        if (review == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(review);
    }

    /**
     * POST /api/reviews
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> create(
            @RequestParam @NotBlank String name,
            @RequestParam @Min(1) @Max(5) int score,
            @RequestParam @NotBlank String content,
            @AuthenticationPrincipal User user) {

        reviewService.addReview(name, score, content, user.getId());
        return ResponseEntity.ok(Map.of("message", "评价成功"));
    }

    /**
     * PUT /api/reviews/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable int id,
            @RequestParam @NotBlank String name,
            @RequestParam @Min(1) @Max(5) int score,
            @RequestParam @NotBlank String content) {

        reviewService.updateReview(id, name, score, content);
        return ResponseEntity.ok(Map.of("message", "修改成功"));
    }

    /**
     * DELETE /api/reviews/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable int id) {
        reviewService.deleteReview(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }
}
