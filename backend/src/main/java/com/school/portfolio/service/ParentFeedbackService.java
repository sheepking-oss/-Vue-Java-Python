package com.school.portfolio.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.portfolio.entity.ParentFeedback;
import com.school.portfolio.mapper.ParentFeedbackMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ParentFeedbackService {

    private final ParentFeedbackMapper feedbackMapper;
    private final RestTemplate restTemplate;

    public ParentFeedback createFeedback(ParentFeedback feedback) {
        feedback.setStatus(ParentFeedback.Status.SUBMITTED);
        feedback.setDeleted(0);
        feedbackMapper.insert(feedback);
        
        analyzeFeedbackWithPython(feedback.getId());
        
        return feedback;
    }

    public ParentFeedback getById(Long id) {
        return feedbackMapper.selectById(id);
    }

    public List<ParentFeedback> getByStudentId(Long studentId) {
        return feedbackMapper.selectList(
            new LambdaQueryWrapper<ParentFeedback>()
                .eq(ParentFeedback::getStudentId, studentId)
                .orderByDesc(ParentFeedback::getCreateTime)
        );
    }

    public List<ParentFeedback> getByParentId(Long parentId) {
        return feedbackMapper.selectList(
            new LambdaQueryWrapper<ParentFeedback>()
                .eq(ParentFeedback::getParentId, parentId)
                .orderByDesc(ParentFeedback::getCreateTime)
        );
    }

    public Page<ParentFeedback> getFeedbackPage(int page, int size, Long studentId, Long parentId, Integer status) {
        Page<ParentFeedback> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ParentFeedback> wrapper = new LambdaQueryWrapper<>();
        
        if (studentId != null) {
            wrapper.eq(ParentFeedback::getStudentId, studentId);
        }
        if (parentId != null) {
            wrapper.eq(ParentFeedback::getParentId, parentId);
        }
        if (status != null) {
            wrapper.eq(ParentFeedback::getStatus, status);
        }
        
        wrapper.orderByDesc(ParentFeedback::getCreateTime);
        return feedbackMapper.selectPage(pageParam, wrapper);
    }

    public ParentFeedback replyFeedback(Long id, Long teacherId, String replyContent) {
        ParentFeedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) {
            return null;
        }
        
        feedback.setReplyTeacherId(teacherId);
        feedback.setReplyContent(replyContent);
        feedback.setReplyTime(LocalDateTime.now());
        feedback.setStatus(ParentFeedback.Status.REPLIED);
        
        feedbackMapper.updateById(feedback);
        return feedback;
    }

    private void analyzeFeedbackWithPython(Long feedbackId) {
        ParentFeedback feedback = feedbackMapper.selectById(feedbackId);
        if (feedback == null || feedback.getContent() == null) {
            return;
        }

        try {
            Map<String, Object> request = new HashMap<>();
            request.put("text", feedback.getContent());

            String sentimentUrl = "http://localhost:5000/api/nlp/sentiment";
            @SuppressWarnings("unchecked")
            Map<String, Object> sentimentResult = restTemplate.postForObject(sentimentUrl, request, Map.class);

            if (sentimentResult != null && sentimentResult.containsKey("sentiment")) {
                feedback.setSentiment((String) sentimentResult.get("sentiment"));
            }

            String keywordsUrl = "http://localhost:5000/api/nlp/keywords";
            @SuppressWarnings("unchecked")
            Map<String, Object> keywordsResult = restTemplate.postForObject(keywordsUrl, request, Map.class);

            if (keywordsResult != null && keywordsResult.containsKey("keywords")) {
                Object keywords = keywordsResult.get("keywords");
                if (keywords instanceof List) {
                    feedback.setKeywords(String.join(",", (List<String>) keywords));
                } else if (keywords instanceof String) {
                    feedback.setKeywords((String) keywords);
                }
            }

            feedbackMapper.updateById(feedback);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean updateFeedback(ParentFeedback feedback) {
        return feedbackMapper.updateById(feedback) > 0;
    }

    public boolean deleteFeedback(Long id) {
        return feedbackMapper.deleteById(id) > 0;
    }

    public long countByStatus(Integer status) {
        return feedbackMapper.selectCount(
            new LambdaQueryWrapper<ParentFeedback>().eq(ParentFeedback::getStatus, status)
        );
    }

    public long countPending() {
        return feedbackMapper.selectCount(
            new LambdaQueryWrapper<ParentFeedback>().eq(ParentFeedback::getStatus, ParentFeedback.Status.SUBMITTED)
        );
    }
}
