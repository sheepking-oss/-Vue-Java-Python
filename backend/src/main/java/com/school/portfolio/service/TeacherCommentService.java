package com.school.portfolio.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.portfolio.entity.TeacherComment;
import com.school.portfolio.mapper.TeacherCommentMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TeacherCommentService {

    private final TeacherCommentMapper commentMapper;
    private final RestTemplate restTemplate;
    private final PermanentLockProtectionService lockProtectionService;

    public TeacherComment createComment(TeacherComment comment) {
        return createComment(comment, null);
    }

    public TeacherComment createComment(TeacherComment comment, Integer userRole) {
        if (comment.getPortfolioId() != null) {
            lockProtectionService.checkPortfolioModifyPermission(
                comment.getPortfolioId(), userRole, PermanentLockProtectionService.Operation.COMMENT
            );
        }
        
        comment.setStatus(TeacherComment.Status.DRAFT);
        comment.setDeleted(0);
        commentMapper.insert(comment);
        log.info("创建教师评语: id={}, teacherId={}", comment.getId(), comment.getTeacherId());
        return comment;
    }

    public TeacherComment getById(Long id) {
        return commentMapper.selectById(id);
    }

    public List<TeacherComment> getByStudentId(Long studentId) {
        return commentMapper.selectList(
            new LambdaQueryWrapper<TeacherComment>()
                .eq(TeacherComment::getStudentId, studentId)
                .eq(TeacherComment::getIsPublic, true)
                .orderByDesc(TeacherComment::getCreateTime)
        );
    }

    public List<TeacherComment> getByTeacherId(Long teacherId) {
        return commentMapper.selectList(
            new LambdaQueryWrapper<TeacherComment>()
                .eq(TeacherComment::getTeacherId, teacherId)
                .orderByDesc(TeacherComment::getCreateTime)
        );
    }

    public Page<TeacherComment> getCommentPage(int page, int size, Long studentId, Long teacherId, Integer status) {
        Page<TeacherComment> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<TeacherComment> wrapper = new LambdaQueryWrapper<>();
        
        if (studentId != null) {
            wrapper.eq(TeacherComment::getStudentId, studentId);
        }
        if (teacherId != null) {
            wrapper.eq(TeacherComment::getTeacherId, teacherId);
        }
        if (status != null) {
            wrapper.eq(TeacherComment::getStatus, status);
        }
        
        wrapper.orderByDesc(TeacherComment::getCreateTime);
        return commentMapper.selectPage(pageParam, wrapper);
    }

    public boolean publishComment(Long id) {
        return publishComment(id, null);
    }

    public boolean publishComment(Long id, Integer userRole) {
        lockProtectionService.checkCommentModifyPermission(
            id, userRole, PermanentLockProtectionService.Operation.UPDATE
        );
        
        TeacherComment comment = commentMapper.selectById(id);
        if (comment == null || comment.getStatus() != TeacherComment.Status.DRAFT) {
            return false;
        }
        
        analyzeCommentWithPython(id);
        
        comment.setStatus(TeacherComment.Status.PUBLISHED);
        boolean result = commentMapper.updateById(comment) > 0;
        if (result) {
            log.info("发布教师评语: id={}", id);
        }
        return result;
    }

    private void analyzeCommentWithPython(Long commentId) {
        TeacherComment comment = commentMapper.selectById(commentId);
        if (comment == null || comment.getContent() == null) {
            return;
        }

        try {
            Map<String, Object> request = new HashMap<>();
            request.put("text", comment.getContent());

            String sentimentUrl = "http://localhost:5000/api/nlp/sentiment";
            @SuppressWarnings("unchecked")
            Map<String, Object> sentimentResult = restTemplate.postForObject(sentimentUrl, request, Map.class);

            if (sentimentResult != null && sentimentResult.containsKey("sentiment")) {
                comment.setSentiment((String) sentimentResult.get("sentiment"));
            }

            String keywordsUrl = "http://localhost:5000/api/nlp/keywords";
            @SuppressWarnings("unchecked")
            Map<String, Object> keywordsResult = restTemplate.postForObject(keywordsUrl, request, Map.class);

            if (keywordsResult != null && keywordsResult.containsKey("keywords")) {
                Object keywords = keywordsResult.get("keywords");
                if (keywords instanceof List) {
                    comment.setKeywords(String.join(",", (List<String>) keywords));
                } else if (keywords instanceof String) {
                    comment.setKeywords((String) keywords);
                }
            }

            commentMapper.updateById(comment);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean updateComment(TeacherComment comment) {
        return commentMapper.updateById(comment) > 0;
    }

    public boolean updateComment(TeacherComment comment, Integer userRole) {
        if (comment.getId() != null) {
            lockProtectionService.checkCommentModifyPermission(
                comment.getId(), userRole, PermanentLockProtectionService.Operation.UPDATE
            );
        }
        return commentMapper.updateById(comment) > 0;
    }

    public boolean deleteComment(Long id) {
        return commentMapper.deleteById(id) > 0;
    }

    public boolean deleteComment(Long id, Integer userRole) {
        lockProtectionService.checkCommentModifyPermission(
            id, userRole, PermanentLockProtectionService.Operation.DELETE
        );
        boolean result = commentMapper.deleteById(id) > 0;
        if (result) {
            log.info("删除教师评语: id={}", id);
        }
        return result;
    }

    public long countByStatus(Integer status) {
        return commentMapper.selectCount(
            new LambdaQueryWrapper<TeacherComment>().eq(TeacherComment::getStatus, status)
        );
    }
}
