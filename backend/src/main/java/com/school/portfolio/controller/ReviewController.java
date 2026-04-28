package com.school.portfolio.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.portfolio.common.Result;
import com.school.portfolio.entity.ReviewRecord;
import com.school.portfolio.service.ReviewRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewRecordService reviewService;

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('AUDITOR', 'TEACHER', 'ADMIN')")
    public Result<?> getReview(@PathVariable Long id) {
        ReviewRecord record = reviewService.getById(id);
        if (record == null) {
            return Result.error("审核记录不存在");
        }
        return Result.success(record);
    }

    @GetMapping("/portfolio/{portfolioId}")
    public Result<?> getReviewsByPortfolio(@PathVariable Long portfolioId) {
        List<ReviewRecord> records = reviewService.getByPortfolioId(portfolioId);
        return Result.success(records);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('AUDITOR', 'TEACHER', 'ADMIN')")
    public Result<?> getPendingReviews(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer reviewLevel) {
        Page<ReviewRecord> result = reviewService.getPendingReviews(page, size, reviewLevel);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('AUDITOR', 'TEACHER', 'ADMIN')")
    public Result<?> createReview(@RequestBody ReviewRecord record) {
        ReviewRecord created = reviewService.createReviewRecord(record);
        return Result.success(created);
    }

    @GetMapping("/pending/count")
    @PreAuthorize("hasAnyRole('AUDITOR', 'TEACHER', 'ADMIN')")
    public Result<?> getPendingCount() {
        long count = reviewService.countPending();
        return Result.success(count);
    }
}
