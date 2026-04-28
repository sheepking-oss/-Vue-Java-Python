package com.school.portfolio.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.portfolio.common.Result;
import com.school.portfolio.entity.EvaluationDimension;
import com.school.portfolio.entity.StudentEvaluation;
import com.school.portfolio.service.EvaluationDimensionService;
import com.school.portfolio.service.StudentEvaluationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/evaluation")
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationDimensionService dimensionService;
    private final StudentEvaluationService evaluationService;

    @GetMapping("/dimensions")
    public Result<?> getDimensions() {
        List<EvaluationDimension> dimensions = dimensionService.getAllDimensions();
        return Result.success(dimensions);
    }

    @PostMapping("/dimensions")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public Result<?> createDimension(@RequestBody EvaluationDimension dimension) {
        EvaluationDimension created = dimensionService.createDimension(dimension);
        return Result.success(created);
    }

    @GetMapping("/dimensions/{id}")
    public Result<?> getDimension(@PathVariable Long id) {
        EvaluationDimension dimension = dimensionService.getById(id);
        if (dimension == null) {
            return Result.error("评价维度不存在");
        }
        return Result.success(dimension);
    }

    @PutMapping("/dimensions/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public Result<?> updateDimension(@PathVariable Long id, @RequestBody EvaluationDimension dimension) {
        dimension.setId(id);
        boolean success = dimensionService.updateDimension(dimension);
        if (success) {
            return Result.success("更新成功");
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/dimensions/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public Result<?> deleteDimension(@PathVariable Long id) {
        boolean success = dimensionService.deleteDimension(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<?> createEvaluation(@RequestBody StudentEvaluation evaluation) {
        StudentEvaluation created = evaluationService.createEvaluation(evaluation);
        return Result.success(created);
    }

    @GetMapping("/{id}")
    public Result<?> getEvaluation(@PathVariable Long id) {
        StudentEvaluation evaluation = evaluationService.getById(id);
        if (evaluation == null) {
            return Result.error("评价记录不存在");
        }
        return Result.success(evaluation);
    }

    @GetMapping
    public Result<?> getEvaluationPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) Integer semester) {
        Page<StudentEvaluation> result = evaluationService.getEvaluationPage(page, size, studentId, academicYear, semester);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @GetMapping("/student/{studentId}")
    public Result<?> getEvaluationsByStudent(
            @PathVariable Long studentId,
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) Integer semester) {
        List<StudentEvaluation> evaluations = evaluationService.getByStudentId(studentId, academicYear, semester);
        return Result.success(evaluations);
    }

    @GetMapping("/profile/{studentId}")
    public Result<?> getStudentProfile(
            @PathVariable Long studentId,
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) Integer semester) {
        Map<String, Object> profile = evaluationService.getStudentProfile(studentId, academicYear, semester);
        return Result.success(profile);
    }

    @GetMapping("/trend/{studentId}")
    public Result<?> getTrendAnalysis(
            @PathVariable Long studentId,
            @RequestParam(required = false, defaultValue = "5") Integer semesterCount) {
        Map<String, Object> trend = evaluationService.getTrendAnalysis(studentId, semesterCount);
        return Result.success(trend);
    }

    @PutMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<?> publishEvaluation(@PathVariable Long id) {
        boolean success = evaluationService.publishEvaluation(id);
        if (success) {
            return Result.success("发布成功");
        }
        return Result.error("发布失败");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<?> updateEvaluation(@PathVariable Long id, @RequestBody StudentEvaluation evaluation) {
        evaluation.setId(id);
        boolean success = evaluationService.updateEvaluation(evaluation);
        if (success) {
            return Result.success("更新成功");
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public Result<?> deleteEvaluation(@PathVariable Long id) {
        boolean success = evaluationService.deleteEvaluation(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }
}
