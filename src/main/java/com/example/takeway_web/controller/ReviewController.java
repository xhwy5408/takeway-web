package com.example.takeway_web.controller;

import com.example.takeway_web.model.Review;
import com.example.takeway_web.model.User;
import com.example.takeway_web.service.ReviewService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@Validated
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @GetMapping("/")
    public String index(Model model,
                        @RequestParam(required = false) String keyword,
                        @RequestParam(required = false) String orderBy,
                        @RequestParam(defaultValue = "1") int page) {

        List<Review> list = reviewService.searchReviews(keyword, orderBy, page);

        model.addAttribute("reviews", list);
        model.addAttribute("currentPage", page);

        return "index";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id) {
        reviewService.deleteReview(id);
        return "redirect:/";
    }

    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable int id, Model model) {
        Review review = reviewService.getReviewById(id);
        model.addAttribute("review", review);
        return "edit";
    }

    @PostMapping("/update")
    public String update(@RequestParam int id,
                         @RequestParam @NotBlank String name,
                         @RequestParam @Min(1) @Max(5) int score,
                         @RequestParam @NotBlank String content) {
        reviewService.updateReview(id, name, score, content);
        return "redirect:/";
    }

    @PostMapping("/add")
    public String add(@RequestParam @NotBlank String name,
                      @RequestParam @Min(1) @Max(5) int score,
                      @RequestParam @NotBlank String content,
                      HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        reviewService.addReview(name, score, content, user.getId());
        return "redirect:/";
    }
}
