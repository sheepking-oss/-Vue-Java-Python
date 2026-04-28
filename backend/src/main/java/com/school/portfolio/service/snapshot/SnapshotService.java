package com.school.portfolio.service.snapshot;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.school.portfolio.entity.*;
import com.school.portfolio.entity.snapshot.*;
import com.school.portfolio.mapper.*;
import com.school.portfolio.mapper.snapshot.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SnapshotService {

    private final PortfolioMapper portfolioMapper;
    private final PortfolioMaterialMapper materialMapper;
    private final TeacherCommentMapper commentMapper;
    private final ParentFeedbackMapper feedbackMapper;
    private final ReviewRecordMapper reviewMapper;
    
    private final PortfolioSnapshotMapper portfolioSnapshotMapper;
    private final PortfolioMaterialSnapshotMapper materialSnapshotMapper;
    private final TeacherCommentSnapshotMapper commentSnapshotMapper;
    private final ParentFeedbackSnapshotMapper feedbackSnapshotMapper;
    private final ReviewRecordSnapshotMapper reviewSnapshotMapper;

    private static final DateTimeFormatter VERSION_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Transactional
    public String createArchiveSnapshots(Long archiveId, Long studentId, String academicYear, Integer semester) {
        String snapshotVersion = "v_" + LocalDateTime.now().format(VERSION_FORMATTER);
        
        log.info("开始创建归档快照, archiveId: {}, version: {}", archiveId, snapshotVersion);
        
        List<Portfolio> portfolios = portfolioMapper.selectList(
            new LambdaQueryWrapper<Portfolio>()
                .eq(Portfolio::getStudentId, studentId)
                .eq(Portfolio::getAcademicYear, academicYear)
                .eq(Portfolio::getSemester, semester)
        );
        
        int portfolioCount = 0;
        int materialCount = 0;
        int commentCount = 0;
        int feedbackCount = 0;
        int reviewCount = 0;
        
        for (Portfolio portfolio : portfolios) {
            PortfolioSnapshot portfolioSnapshot = createPortfolioSnapshot(portfolio, archiveId, snapshotVersion);
            portfolioCount++;
            
            List<PortfolioMaterial> materials = materialMapper.selectList(
                new LambdaQueryWrapper<PortfolioMaterial>()
                    .eq(PortfolioMaterial::getPortfolioId, portfolio.getId())
            );
            for (PortfolioMaterial material : materials) {
                createMaterialSnapshot(material, portfolioSnapshot.getId(), archiveId, snapshotVersion);
                materialCount++;
            }
            
            List<TeacherComment> comments = commentMapper.selectList(
                new LambdaQueryWrapper<TeacherComment>()
                    .eq(TeacherComment::getStudentId, studentId)
                    .eq(TeacherComment::getStatus, TeacherComment.Status.PUBLISHED)
            );
            for (TeacherComment comment : comments) {
                createCommentSnapshot(comment, portfolioSnapshot.getId(), archiveId, snapshotVersion);
                commentCount++;
            }
            
            List<ParentFeedback> feedbacks = feedbackMapper.selectList(
                new LambdaQueryWrapper<ParentFeedback>()
                    .eq(ParentFeedback::getStudentId, studentId)
            );
            for (ParentFeedback feedback : feedbacks) {
                createFeedbackSnapshot(feedback, archiveId, snapshotVersion);
                feedbackCount++;
            }
            
            List<ReviewRecord> reviews = reviewMapper.selectList(
                new LambdaQueryWrapper<ReviewRecord>()
                    .eq(ReviewRecord::getPortfolioId, portfolio.getId())
                    .eq(ReviewRecord::getStatus, ReviewRecord.Status.COMPLETED)
            );
            for (ReviewRecord review : reviews) {
                createReviewSnapshot(review, portfolioSnapshot.getId(), archiveId, snapshotVersion);
                reviewCount++;
            }
        }
        
        log.info("归档快照创建完成, version: {}, 档案: {}, 材料: {}, 评语: {}, 反馈: {}, 审核: {}", 
            snapshotVersion, portfolioCount, materialCount, commentCount, feedbackCount, reviewCount);
        
        return snapshotVersion;
    }

    private PortfolioSnapshot createPortfolioSnapshot(Portfolio portfolio, Long archiveId, String version) {
        PortfolioSnapshot snapshot = new PortfolioSnapshot();
        snapshot.setOriginalPortfolioId(portfolio.getId());
        snapshot.setArchiveId(archiveId);
        snapshot.setStudentId(portfolio.getStudentId());
        snapshot.setTitle(portfolio.getTitle());
        snapshot.setDescription(portfolio.getDescription());
        snapshot.setCategory(portfolio.getCategory());
        snapshot.setAcademicYear(portfolio.getAcademicYear());
        snapshot.setSemester(portfolio.getSemester());
        snapshot.setStatus(portfolio.getStatus());
        snapshot.setLifecycle(portfolio.getLifecycle());
        snapshot.setCreateUserId(portfolio.getCreateUserId());
        snapshot.setUpdateUserId(portfolio.getUpdateUserId());
        snapshot.setSnapshotVersion(version);
        snapshot.setSnapshotTime(LocalDateTime.now());
        snapshot.setCreateTime(LocalDateTime.now());
        
        portfolioSnapshotMapper.insert(snapshot);
        log.debug("创建档案快照: originalId={}, snapshotId={}", portfolio.getId(), snapshot.getId());
        return snapshot;
    }

    private void createMaterialSnapshot(PortfolioMaterial material, Long portfolioSnapshotId, 
                                          Long archiveId, String version) {
        PortfolioMaterialSnapshot snapshot = new PortfolioMaterialSnapshot();
        snapshot.setOriginalMaterialId(material.getId());
        snapshot.setPortfolioSnapshotId(portfolioSnapshotId);
        snapshot.setArchiveId(archiveId);
        snapshot.setMaterialName(material.getMaterialName());
        snapshot.setMaterialType(material.getMaterialType());
        snapshot.setFileUrl(material.getFileUrl());
        snapshot.setFileSize(material.getFileSize());
        snapshot.setDescription(material.getDescription());
        snapshot.setStatus(material.getStatus());
        snapshot.setTextContent(material.getTextContent());
        snapshot.setCategoryPrediction(material.getCategoryPrediction());
        snapshot.setKeywords(material.getKeywords());
        snapshot.setUploadUserId(material.getUploadUserId());
        snapshot.setSnapshotVersion(version);
        snapshot.setSnapshotTime(LocalDateTime.now());
        snapshot.setCreateTime(LocalDateTime.now());
        
        materialSnapshotMapper.insert(snapshot);
    }

    private void createCommentSnapshot(TeacherComment comment, Long portfolioSnapshotId, 
                                         Long archiveId, String version) {
        TeacherCommentSnapshot snapshot = new TeacherCommentSnapshot();
        snapshot.setOriginalCommentId(comment.getId());
        snapshot.setPortfolioSnapshotId(portfolioSnapshotId);
        snapshot.setArchiveId(archiveId);
        snapshot.setPortfolioId(comment.getPortfolioId());
        snapshot.setStudentId(comment.getStudentId());
        snapshot.setTeacherId(comment.getTeacherId());
        snapshot.setTeacherName(comment.getTeacherName());
        snapshot.setCommentType(comment.getCommentType());
        snapshot.setContent(comment.getContent());
        snapshot.setSentiment(comment.getSentiment());
        snapshot.setKeywords(comment.getKeywords());
        snapshot.setCategory(comment.getCategory());
        snapshot.setStatus(comment.getStatus());
        snapshot.setIsPublic(comment.getIsPublic());
        snapshot.setSnapshotVersion(version);
        snapshot.setSnapshotTime(LocalDateTime.now());
        snapshot.setCreateTime(LocalDateTime.now());
        
        commentSnapshotMapper.insert(snapshot);
    }

    private void createFeedbackSnapshot(ParentFeedback feedback, Long archiveId, String version) {
        ParentFeedbackSnapshot snapshot = new ParentFeedbackSnapshot();
        snapshot.setOriginalFeedbackId(feedback.getId());
        snapshot.setArchiveId(archiveId);
        snapshot.setPortfolioId(feedback.getPortfolioId());
        snapshot.setStudentId(feedback.getStudentId());
        snapshot.setParentId(feedback.getParentId());
        snapshot.setParentName(feedback.getParentName());
        snapshot.setFeedbackType(feedback.getFeedbackType());
        snapshot.setContent(feedback.getContent());
        snapshot.setSentiment(feedback.getSentiment());
        snapshot.setKeywords(feedback.getKeywords());
        snapshot.setReplyTeacherId(feedback.getReplyTeacherId());
        snapshot.setReplyContent(feedback.getReplyContent());
        snapshot.setReplyTime(feedback.getReplyTime());
        snapshot.setStatus(feedback.getStatus());
        snapshot.setSnapshotVersion(version);
        snapshot.setSnapshotTime(LocalDateTime.now());
        snapshot.setCreateTime(LocalDateTime.now());
        
        feedbackSnapshotMapper.insert(snapshot);
    }

    private void createReviewSnapshot(ReviewRecord review, Long portfolioSnapshotId, 
                                        Long archiveId, String version) {
        ReviewRecordSnapshot snapshot = new ReviewRecordSnapshot();
        snapshot.setOriginalReviewId(review.getId());
        snapshot.setPortfolioSnapshotId(portfolioSnapshotId);
        snapshot.setArchiveId(archiveId);
        snapshot.setPortfolioId(review.getPortfolioId());
        snapshot.setReviewerId(review.getReviewerId());
        snapshot.setReviewerName(review.getReviewerName());
        snapshot.setReviewLevel(review.getReviewLevel());
        snapshot.setReviewResult(review.getReviewResult());
        snapshot.setReviewComment(review.getReviewComment());
        snapshot.setStatus(review.getStatus());
        snapshot.setSnapshotVersion(version);
        snapshot.setSnapshotTime(LocalDateTime.now());
        snapshot.setCreateTime(LocalDateTime.now());
        
        reviewSnapshotMapper.insert(snapshot);
    }

    public List<PortfolioSnapshot> getPortfolioSnapshotsByArchive(Long archiveId) {
        return portfolioSnapshotMapper.selectList(
            new LambdaQueryWrapper<PortfolioSnapshot>()
                .eq(PortfolioSnapshot::getArchiveId, archiveId)
                .orderByDesc(PortfolioSnapshot::getSnapshotTime)
        );
    }

    public List<PortfolioMaterialSnapshot> getMaterialSnapshotsByArchive(Long archiveId) {
        return materialSnapshotMapper.selectList(
            new LambdaQueryWrapper<PortfolioMaterialSnapshot>()
                .eq(PortfolioMaterialSnapshot::getArchiveId, archiveId)
        );
    }

    public List<TeacherCommentSnapshot> getCommentSnapshotsByArchive(Long archiveId) {
        return commentSnapshotMapper.selectList(
            new LambdaQueryWrapper<TeacherCommentSnapshot>()
                .eq(TeacherCommentSnapshot::getArchiveId, archiveId)
        );
    }

    public List<ParentFeedbackSnapshot> getFeedbackSnapshotsByArchive(Long archiveId) {
        return feedbackSnapshotMapper.selectList(
            new LambdaQueryWrapper<ParentFeedbackSnapshot>()
                .eq(ParentFeedbackSnapshot::getArchiveId, archiveId)
        );
    }

    public List<ReviewRecordSnapshot> getReviewSnapshotsByArchive(Long archiveId) {
        return reviewSnapshotMapper.selectList(
            new LambdaQueryWrapper<ReviewRecordSnapshot>()
                .eq(ReviewRecordSnapshot::getArchiveId, archiveId)
        );
    }
}
