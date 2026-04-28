package com.school.portfolio.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.portfolio.common.Result;
import com.school.portfolio.entity.ParentFeedback;
import com.school.portfolio.service.ParentFeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final ParentFeedbackService feedbackService;

    @PostMapping
    @PreAuthorize("hasAnyRole('PARENT', 'STUDENT')")
    public Result<?> createFeedback(@RequestBody ParentFeedback feedback) {
        ParentFeedback created = feedbackService.createFeedback(feedback);
        return Result.success(created);
    }

    @GetMapping("/{id}")
    public Result<?> getFeedback(@PathVariable Long id) {
        ParentFeedback feedback = feedbackService.getById(id);
        if (feedback == null) {
            return Result.error("反馈不存在");
        }
        return Result.success(feedback);
    }

    @GetMapping
    public Result<?> getFeedbackPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long parentId,
            @RequestParam(required = false) Integer status) {
        Page<ParentFeedback> result = feedbackService.getFeedbackPage(page, size, studentId, parentId, status);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @GetMapping("/student/{studentId}")
    public Result<?> getFeedbacksByStudent(@PathVariable Long studentId) {
        List<ParentFeedback> feedbacks = feedbackService.getByStudentId(studentId);
        return Result.success(feedbacks);
    }

    @GetMapping("/parent/{parentId}")
    public Result<?> getFeedbacksByParent(@PathVariable Long parentId) {
        List<ParentFeedback> feedbacks = feedbackService.getByParentId(parentId);
        return Result.success(feedbacks);
    }

    @PostMapping("/{id}/reply")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<?> replyFeedback(
            @PathVariable Long id,
            @RequestParam Long teacherId,
            @RequestBody(required = false) String replyContent) {
        ParentFeedback feedback = feedbackService.replyFeedback(id, teacherId, replyContent);
        if (feedback != null) {
            return Result.success(feedback);
        }
        return Result.error("回复失败");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PARENT', 'STUDENT')")
    public Result<?> updateFeedback(@PathVariable Long id, @RequestBody ParentFeedback feedback) {
        feedback.setId(id);
        boolean success = feedbackService.updateFeedback(feedback);
        if (success) {
            return Result.success("更新成功");
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PARENT', 'STUDENT', 'ADMIN')")
    public Result<?> deleteFeedback(@PathVariable Long id) {
        boolean success = feedbackService.deleteFeedback(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    @GetMapping("/pending/count")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<?> getPendingCount() {
        long count = feedbackService.countPending();
        return Result.success(count);
    }
}
