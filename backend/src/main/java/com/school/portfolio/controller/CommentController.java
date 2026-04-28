package com.school.portfolio.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.portfolio.common.Result;
import com.school.portfolio.entity.TeacherComment;
import com.school.portfolio.service.TeacherCommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comment")
@RequiredArgsConstructor
public class CommentController {

    private final TeacherCommentService commentService;

    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<?> createComment(@RequestBody TeacherComment comment) {
        TeacherComment created = commentService.createComment(comment);
        return Result.success(created);
    }

    @GetMapping("/{id}")
    public Result<?> getComment(@PathVariable Long id) {
        TeacherComment comment = commentService.getById(id);
        if (comment == null) {
            return Result.error("评语不存在");
        }
        return Result.success(comment);
    }

    @GetMapping
    public Result<?> getCommentPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) Integer status) {
        Page<TeacherComment> result = commentService.getCommentPage(page, size, studentId, teacherId, status);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @GetMapping("/student/{studentId}")
    public Result<?> getCommentsByStudent(@PathVariable Long studentId) {
        List<TeacherComment> comments = commentService.getByStudentId(studentId);
        return Result.success(comments);
    }

    @GetMapping("/teacher/{teacherId}")
    public Result<?> getCommentsByTeacher(@PathVariable Long teacherId) {
        List<TeacherComment> comments = commentService.getByTeacherId(teacherId);
        return Result.success(comments);
    }

    @PutMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<?> publishComment(@PathVariable Long id) {
        boolean success = commentService.publishComment(id);
        if (success) {
            return Result.success("发布成功");
        }
        return Result.error("发布失败");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<?> updateComment(@PathVariable Long id, @RequestBody TeacherComment comment) {
        comment.setId(id);
        boolean success = commentService.updateComment(comment);
        if (success) {
            return Result.success("更新成功");
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<?> deleteComment(@PathVariable Long id) {
        boolean success = commentService.deleteComment(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }
}
