package com.school.portfolio.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.portfolio.entity.StudentEvaluation;
import com.school.portfolio.mapper.StudentEvaluationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StudentEvaluationService {

    private final StudentEvaluationMapper evaluationMapper;

    public StudentEvaluation createEvaluation(StudentEvaluation evaluation) {
        evaluation.setStatus(StudentEvaluation.Status.DRAFT);
        evaluation.setDeleted(0);
        evaluationMapper.insert(evaluation);
        return evaluation;
    }

    public StudentEvaluation getById(Long id) {
        return evaluationMapper.selectById(id);
    }

    public List<StudentEvaluation> getByStudentId(Long studentId, String academicYear, Integer semester) {
        LambdaQueryWrapper<StudentEvaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudentEvaluation::getStudentId, studentId);
        
        if (academicYear != null && !academicYear.isEmpty()) {
            wrapper.eq(StudentEvaluation::getAcademicYear, academicYear);
        }
        if (semester != null) {
            wrapper.eq(StudentEvaluation::getSemester, semester);
        }
        
        wrapper.orderByAsc(StudentEvaluation::getDimensionName);
        return evaluationMapper.selectList(wrapper);
    }

    public Page<StudentEvaluation> getEvaluationPage(int page, int size, Long studentId, String academicYear, Integer semester) {
        Page<StudentEvaluation> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<StudentEvaluation> wrapper = new LambdaQueryWrapper<>();
        
        if (studentId != null) {
            wrapper.eq(StudentEvaluation::getStudentId, studentId);
        }
        if (academicYear != null && !academicYear.isEmpty()) {
            wrapper.eq(StudentEvaluation::getAcademicYear, academicYear);
        }
        if (semester != null) {
            wrapper.eq(StudentEvaluation::getSemester, semester);
        }
        
        wrapper.orderByDesc(StudentEvaluation::getCreateTime);
        return evaluationMapper.selectPage(pageParam, wrapper);
    }

    public Map<String, Object> getStudentProfile(Long studentId, String academicYear, Integer semester) {
        List<StudentEvaluation> evaluations = getByStudentId(studentId, academicYear, semester);
        
        Map<String, Object> profile = new HashMap<>();
        profile.put("studentId", studentId);
        profile.put("academicYear", academicYear);
        profile.put("semester", semester);
        profile.put("evaluations", evaluations);
        
        Map<String, BigDecimal> dimensionScores = new HashMap<>();
        BigDecimal totalScore = BigDecimal.ZERO;
        int count = 0;
        
        for (StudentEvaluation eval : evaluations) {
            if (eval.getScore() != null) {
                dimensionScores.put(eval.getDimensionName(), eval.getScore());
                totalScore = totalScore.add(eval.getScore());
                count++;
            }
        }
        
        profile.put("dimensionScores", dimensionScores);
        profile.put("averageScore", count > 0 ? totalScore.divide(BigDecimal.valueOf(count), 2, BigDecimal.ROUND_HALF_UP) : null);
        
        return profile;
    }

    public Map<String, Object> getTrendAnalysis(Long studentId, Integer semesterCount) {
        Map<String, Object> trend = new HashMap<>();
        
        List<StudentEvaluation> evaluations = evaluationMapper.selectList(
            new LambdaQueryWrapper<StudentEvaluation>()
                .eq(StudentEvaluation::getStudentId, studentId)
                .eq(StudentEvaluation::getStatus, StudentEvaluation.Status.PUBLISHED)
                .orderByDesc(StudentEvaluation::getAcademicYear)
                .orderByDesc(StudentEvaluation::getSemester)
                .last("LIMIT " + (semesterCount != null ? semesterCount : 5) * 5)
        );
        
        trend.put("evaluations", evaluations);
        return trend;
    }

    public boolean publishEvaluation(Long id) {
        StudentEvaluation evaluation = evaluationMapper.selectById(id);
        if (evaluation == null || evaluation.getStatus() != StudentEvaluation.Status.DRAFT) {
            return false;
        }
        
        evaluation.setStatus(StudentEvaluation.Status.PUBLISHED);
        return evaluationMapper.updateById(evaluation) > 0;
    }

    public boolean updateEvaluation(StudentEvaluation evaluation) {
        return evaluationMapper.updateById(evaluation) > 0;
    }

    public boolean deleteEvaluation(Long id) {
        return evaluationMapper.deleteById(id) > 0;
    }
}
