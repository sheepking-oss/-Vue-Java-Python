package com.school.portfolio.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.school.portfolio.entity.*;
import com.school.portfolio.entity.snapshot.*;
import com.school.portfolio.mapper.*;
import com.school.portfolio.mapper.snapshot.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class ArchiveSnapshotService {
    
    @Autowired
    private ArchiveSnapshotMapper archiveSnapshotMapper;
    
    @Autowired
    private PortfolioSnapshotMapper portfolioSnapshotMapper;
    
    @Autowired
    private PortfolioMaterialSnapshotMapper materialSnapshotMapper;
    
    @Autowired
    private TeacherCommentSnapshotMapper commentSnapshotMapper;
    
    @Autowired
    private ParentFeedbackSnapshotMapper feedbackSnapshotMapper;
    
    @Autowired
    private ReviewRecordSnapshotMapper reviewRecordSnapshotMapper;
    
    @Autowired
    private SemesterArchiveMapper semesterArchiveMapper;
    
    @Autowired
    private PortfolioMapper portfolioMapper;
    
    @Autowired
    private PortfolioMaterialMapper portfolioMaterialMapper;
    
    @Autowired
    private TeacherCommentMapper teacherCommentMapper;
    
    @Autowired
    private ParentFeedbackMapper parentFeedbackMapper;
    
    @Autowired
    private ReviewRecordMapper reviewRecordMapper;
    
    private final DateTimeFormatter versionFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    
    @Transactional(rollbackFor = Exception.class)
    public String createCompleteArchiveSnapshot(Long archiveId, Long studentId, 
                                                  String academicYear, Integer semester, Long operatorId) {
        log.info("开始创建完整归档快照: archiveId={}, studentId={}", archiveId, studentId);
        
        SemesterArchive archive = semesterArchiveMapper.selectById(archiveId);
        if (archive == null) {
            throw new RuntimeException("归档记录不存在");
        }
        
        String snapshotVersion = "v_" + LocalDateTime.now().format(versionFormatter);
        
        ArchiveSnapshot archiveSnapshot = new ArchiveSnapshot();
        archiveSnapshot.setOriginalArchiveId(archiveId);
        archiveSnapshot.setStudentId(studentId);
        archiveSnapshot.setAcademicYear(academicYear);
        archiveSnapshot.setSemester(semester);
        archiveSnapshot.setSnapshotVersion(snapshotVersion);
        archiveSnapshot.setIsPermanentlyLocked(ArchiveSnapshot.LockStatus.UNLOCKED);
        archiveSnapshot.setArchiveName(archive.getArchiveName());
        archiveSnapshot.setArchiveDescription(archive.getDescription());
        archiveSnapshot.setDeleted(0);
        archiveSnapshot.setCreateTime(LocalDateTime.now());
        archiveSnapshot.setUpdateTime(LocalDateTime.now());
        
        int portfolioCount = 0;
        int materialCount = 0;
        int commentCount = 0;
        int feedbackCount = 0;
        int reviewCount = 0;
        
        List<Portfolio> portfolios = portfolioMapper.selectList(
            new LambdaQueryWrapper<Portfolio>()
                .eq(Portfolio::getStudentId, studentId)
                .eq(Portfolio::getAcademicYear, academicYear)
                .eq(Portfolio::getSemester, semester)
                .eq(Portfolio::getDeleted, 0)
        );
        
        for (Portfolio portfolio : portfolios) {
            portfolioCount++;
            PortfolioSnapshot portfolioSnapshot = createPortfolioSnapshot(
                archiveId, archiveSnapshot, portfolio, snapshotVersion
            );
            
            List<PortfolioMaterial> materials = portfolioMaterialMapper.selectList(
                new LambdaQueryWrapper<PortfolioMaterial>()
                    .eq(PortfolioMaterial::getPortfolioId, portfolio.getId())
                    .eq(PortfolioMaterial::getDeleted, 0)
            );
            materialCount += materials.size();
            for (PortfolioMaterial material : materials) {
                createMaterialSnapshot(archiveId, archiveSnapshot, 
                    portfolioSnapshot, material, snapshotVersion);
            }
            
            List<TeacherComment> comments = teacherCommentMapper.selectList(
                new LambdaQueryWrapper<TeacherComment>()
                    .eq(TeacherComment::getPortfolioId, portfolio.getId())
                    .eq(TeacherComment::getDeleted, 0)
            );
            commentCount += comments.size();
            for (TeacherComment comment : comments) {
                createCommentSnapshot(archiveId, archiveSnapshot, 
                    portfolioSnapshot, comment, snapshotVersion);
            }
            
            List<ParentFeedback> feedbacks = parentFeedbackMapper.selectList(
                new LambdaQueryWrapper<ParentFeedback>()
                    .eq(ParentFeedback::getPortfolioId, portfolio.getId())
                    .eq(ParentFeedback::getDeleted, 0)
            );
            feedbackCount += feedbacks.size();
            for (ParentFeedback feedback : feedbacks) {
                createFeedbackSnapshot(archiveId, archiveSnapshot, 
                    portfolioSnapshot, feedback, snapshotVersion);
            }
            
            List<ReviewRecord> reviews = reviewRecordMapper.selectList(
                new LambdaQueryWrapper<ReviewRecord>()
                    .eq(ReviewRecord::getPortfolioId, portfolio.getId())
                    .eq(ReviewRecord::getDeleted, 0)
            );
            reviewCount += reviews.size();
            for (ReviewRecord review : reviews) {
                createReviewSnapshot(archiveId, archiveSnapshot, 
                    portfolioSnapshot, review, snapshotVersion);
            }
        }
        
        archiveSnapshot.setPortfolioCount(portfolioCount);
        archiveSnapshot.setMaterialCount(materialCount);
        archiveSnapshot.setCommentCount(commentCount);
        archiveSnapshot.setFeedbackCount(feedbackCount);
        archiveSnapshot.setReviewCount(reviewCount);
        
        String archiveHash = generateArchiveSnapshotHash(archiveSnapshot);
        archiveSnapshot.setSnapshotHash(archiveHash);
        
        archiveSnapshotMapper.insert(archiveSnapshot);
        
        log.info("归档快照创建完成: 档案数={}, 材料数={}, 评语数={}, 反馈数={}, 审核数={}",
            portfolioCount, materialCount, commentCount, feedbackCount, reviewCount);
        
        return snapshotVersion;
    }
    
    private PortfolioSnapshot createPortfolioSnapshot(Long archiveId, 
            ArchiveSnapshot archiveSnapshot, Portfolio portfolio, String version) {
        PortfolioSnapshot snapshot = new PortfolioSnapshot();
        snapshot.setArchiveSnapshotId(archiveSnapshot.getId());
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
        snapshot.setIsPermanentlyLocked(0);
        snapshot.setOriginalDataJson(convertToJson(portfolio));
        snapshot.setSnapshotTime(LocalDateTime.now());
        snapshot.setCreateTime(LocalDateTime.now());
        
        String hash = generateDataHash(snapshot);
        snapshot.setSnapshotHash(hash);
        snapshot.setOriginalDataHash(hash);
        
        portfolioSnapshotMapper.insert(snapshot);
        return snapshot;
    }
    
    private void createMaterialSnapshot(Long archiveId, ArchiveSnapshot archiveSnapshot,
            PortfolioSnapshot portfolioSnapshot, PortfolioMaterial material, String version) {
        PortfolioMaterialSnapshot snapshot = new PortfolioMaterialSnapshot();
        snapshot.setArchiveSnapshotId(archiveSnapshot.getId());
        snapshot.setOriginalMaterialId(material.getId());
        snapshot.setPortfolioSnapshotId(portfolioSnapshot.getId());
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
        snapshot.setIsPermanentlyLocked(0);
        snapshot.setOriginalDataJson(convertToJson(material));
        snapshot.setSnapshotTime(LocalDateTime.now());
        snapshot.setCreateTime(LocalDateTime.now());
        
        String hash = generateDataHash(snapshot);
        snapshot.setSnapshotHash(hash);
        snapshot.setOriginalDataHash(hash);
        
        materialSnapshotMapper.insert(snapshot);
    }
    
    private void createCommentSnapshot(Long archiveId, ArchiveSnapshot archiveSnapshot,
            PortfolioSnapshot portfolioSnapshot, TeacherComment comment, String version) {
        TeacherCommentSnapshot snapshot = new TeacherCommentSnapshot();
        snapshot.setArchiveSnapshotId(archiveSnapshot.getId());
        snapshot.setOriginalCommentId(comment.getId());
        snapshot.setPortfolioSnapshotId(portfolioSnapshot.getId());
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
        snapshot.setIsPermanentlyLocked(0);
        snapshot.setOriginalDataJson(convertToJson(comment));
        snapshot.setSnapshotTime(LocalDateTime.now());
        snapshot.setCreateTime(LocalDateTime.now());
        
        String hash = generateDataHash(snapshot);
        snapshot.setSnapshotHash(hash);
        snapshot.setOriginalDataHash(hash);
        
        commentSnapshotMapper.insert(snapshot);
    }
    
    private void createFeedbackSnapshot(Long archiveId, ArchiveSnapshot archiveSnapshot,
            PortfolioSnapshot portfolioSnapshot, ParentFeedback feedback, String version) {
        ParentFeedbackSnapshot snapshot = new ParentFeedbackSnapshot();
        snapshot.setArchiveSnapshotId(archiveSnapshot.getId());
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
        snapshot.setIsPermanentlyLocked(0);
        snapshot.setOriginalDataJson(convertToJson(feedback));
        snapshot.setSnapshotTime(LocalDateTime.now());
        snapshot.setCreateTime(LocalDateTime.now());
        
        String hash = generateDataHash(snapshot);
        snapshot.setSnapshotHash(hash);
        snapshot.setOriginalDataHash(hash);
        
        feedbackSnapshotMapper.insert(snapshot);
    }
    
    private void createReviewSnapshot(Long archiveId, ArchiveSnapshot archiveSnapshot,
            PortfolioSnapshot portfolioSnapshot, ReviewRecord review, String version) {
        ReviewRecordSnapshot snapshot = new ReviewRecordSnapshot();
        snapshot.setArchiveSnapshotId(archiveSnapshot.getId());
        snapshot.setOriginalReviewId(review.getId());
        snapshot.setPortfolioSnapshotId(portfolioSnapshot.getId());
        snapshot.setArchiveId(archiveId);
        snapshot.setPortfolioId(review.getPortfolioId());
        snapshot.setReviewerId(review.getReviewerId());
        snapshot.setReviewerName(review.getReviewerName());
        snapshot.setReviewLevel(review.getReviewLevel());
        snapshot.setReviewResult(review.getReviewResult());
        snapshot.setReviewComment(review.getReviewComment());
        snapshot.setStatus(review.getStatus());
        snapshot.setSnapshotVersion(version);
        snapshot.setIsPermanentlyLocked(0);
        snapshot.setOriginalDataJson(convertToJson(review));
        snapshot.setSnapshotTime(LocalDateTime.now());
        snapshot.setCreateTime(LocalDateTime.now());
        
        String hash = generateDataHash(snapshot);
        snapshot.setSnapshotHash(hash);
        snapshot.setOriginalDataHash(hash);
        
        reviewRecordSnapshotMapper.insert(snapshot);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void permanentlyLockArchive(Long archiveSnapshotId, Long operatorId, String operatorName) {
        log.info("永久锁定归档快照: archiveSnapshotId={}, operator={}", archiveSnapshotId, operatorId);
        
        ArchiveSnapshot archiveSnapshot = archiveSnapshotMapper.selectById(archiveSnapshotId);
        if (archiveSnapshot == null) {
            throw new RuntimeException("归档快照不存在");
        }
        
        if (archiveSnapshot.getIsPermanentlyLocked() == ArchiveSnapshot.LockStatus.PERMANENTLY_LOCKED) {
            throw new RuntimeException("该归档快照已被永久锁定");
        }
        
        if (!verifyArchiveIntegrity(archiveSnapshotId)) {
            throw new RuntimeException("归档快照完整性校验失败，无法锁定");
        }
        
        archiveSnapshot.setIsPermanentlyLocked(ArchiveSnapshot.LockStatus.PERMANENTLY_LOCKED);
        archiveSnapshot.setLockTime(LocalDateTime.now());
        archiveSnapshot.setLockedBy(operatorName);
        archiveSnapshot.setUpdateTime(LocalDateTime.now());
        archiveSnapshotMapper.updateById(archiveSnapshot);
        
        lockAllLinkedSnapshots(archiveSnapshotId, operatorName);
        
        log.info("归档快照已永久锁定: archiveSnapshotId={}", archiveSnapshotId);
    }
    
    private void lockAllLinkedSnapshots(Long archiveSnapshotId, String operatorName) {
        LocalDateTime lockTime = LocalDateTime.now();
        
        List<PortfolioSnapshot> portfolios = portfolioSnapshotMapper.selectList(
            new LambdaQueryWrapper<PortfolioSnapshot>()
                .eq(PortfolioSnapshot::getArchiveSnapshotId, archiveSnapshotId)
        );
        for (PortfolioSnapshot p : portfolios) {
            p.setIsPermanentlyLocked(1);
            p.setLockTime(lockTime);
            portfolioSnapshotMapper.updateById(p);
        }
        
        List<PortfolioMaterialSnapshot> materials = materialSnapshotMapper.selectList(
            new LambdaQueryWrapper<PortfolioMaterialSnapshot>()
                .eq(PortfolioMaterialSnapshot::getArchiveSnapshotId, archiveSnapshotId)
        );
        for (PortfolioMaterialSnapshot m : materials) {
            m.setIsPermanentlyLocked(1);
            m.setLockTime(lockTime);
            materialSnapshotMapper.updateById(m);
        }
        
        List<TeacherCommentSnapshot> comments = commentSnapshotMapper.selectList(
            new LambdaQueryWrapper<TeacherCommentSnapshot>()
                .eq(TeacherCommentSnapshot::getArchiveSnapshotId, archiveSnapshotId)
        );
        for (TeacherCommentSnapshot c : comments) {
            c.setIsPermanentlyLocked(1);
            c.setLockTime(lockTime);
            commentSnapshotMapper.updateById(c);
        }
        
        List<ParentFeedbackSnapshot> feedbacks = feedbackSnapshotMapper.selectList(
            new LambdaQueryWrapper<ParentFeedbackSnapshot>()
                .eq(ParentFeedbackSnapshot::getArchiveSnapshotId, archiveSnapshotId)
        );
        for (ParentFeedbackSnapshot f : feedbacks) {
            f.setIsPermanentlyLocked(1);
            f.setLockTime(lockTime);
            feedbackSnapshotMapper.updateById(f);
        }
        
        List<ReviewRecordSnapshot> reviews = reviewRecordSnapshotMapper.selectList(
            new LambdaQueryWrapper<ReviewRecordSnapshot>()
                .eq(ReviewRecordSnapshot::getArchiveSnapshotId, archiveSnapshotId)
        );
        for (ReviewRecordSnapshot r : reviews) {
            r.setIsPermanentlyLocked(1);
            r.setLockTime(lockTime);
            reviewRecordSnapshotMapper.updateById(r);
        }
    }
    
    public boolean verifyArchiveIntegrity(Long archiveSnapshotId) {
        log.info("校验归档快照完整性: archiveSnapshotId={}", archiveSnapshotId);
        
        ArchiveSnapshot archiveSnapshot = archiveSnapshotMapper.selectById(archiveSnapshotId);
        if (archiveSnapshot == null) {
            return false;
        }
        
        String currentHash = generateArchiveSnapshotHash(archiveSnapshot);
        if (!currentHash.equals(archiveSnapshot.getSnapshotHash())) {
            log.warn("归档快照元数据校验失败: expected={}, actual={}", 
                archiveSnapshot.getSnapshotHash(), currentHash);
            return false;
        }
        
        List<PortfolioSnapshot> portfolios = portfolioSnapshotMapper.selectList(
            new LambdaQueryWrapper<PortfolioSnapshot>()
                .eq(PortfolioSnapshot::getArchiveSnapshotId, archiveSnapshotId)
        );
        
        for (PortfolioSnapshot p : portfolios) {
            if (!verifyDataHash(p)) {
                log.warn("档案快照校验失败: id={}", p.getId());
                return false;
            }
        }
        
        List<PortfolioMaterialSnapshot> materials = materialSnapshotMapper.selectList(
            new LambdaQueryWrapper<PortfolioMaterialSnapshot>()
                .eq(PortfolioMaterialSnapshot::getArchiveSnapshotId, archiveSnapshotId)
        );
        for (PortfolioMaterialSnapshot m : materials) {
            if (!verifyDataHash(m)) {
                log.warn("材料快照校验失败: id={}", m.getId());
                return false;
            }
        }
        
        log.info("归档快照完整性校验通过: archiveSnapshotId={}", archiveSnapshotId);
        return true;
    }
    
    private <T> boolean verifyDataHash(T snapshot) {
        String originalHash;
        String content;
        
        if (snapshot instanceof PortfolioSnapshot) {
            PortfolioSnapshot p = (PortfolioSnapshot) snapshot;
            originalHash = p.getOriginalDataHash();
            content = generateDataHashString(p);
        } else if (snapshot instanceof PortfolioMaterialSnapshot) {
            PortfolioMaterialSnapshot m = (PortfolioMaterialSnapshot) snapshot;
            originalHash = m.getOriginalDataHash();
            content = generateDataHashString(m);
        } else if (snapshot instanceof TeacherCommentSnapshot) {
            TeacherCommentSnapshot c = (TeacherCommentSnapshot) snapshot;
            originalHash = c.getOriginalDataHash();
            content = generateDataHashString(c);
        } else if (snapshot instanceof ParentFeedbackSnapshot) {
            ParentFeedbackSnapshot f = (ParentFeedbackSnapshot) snapshot;
            originalHash = f.getOriginalDataHash();
            content = generateDataHashString(f);
        } else if (snapshot instanceof ReviewRecordSnapshot) {
            ReviewRecordSnapshot r = (ReviewRecordSnapshot) snapshot;
            originalHash = r.getOriginalDataHash();
            content = generateDataHashString(r);
        } else {
            return true;
        }
        
        String currentHash = sha256(content);
        return currentHash.equals(originalHash);
    }
    
    private <T> String generateDataHash(T snapshot) {
        String content = generateDataHashString(snapshot);
        return sha256(content);
    }
    
    private String generateDataHashString(PortfolioSnapshot p) {
        return String.format("PORTFOLIO_%s_%s_%s_%d_%d",
            p.getOriginalPortfolioId(),
            p.getTitle(),
            p.getDescription() != null ? p.getDescription() : "",
            p.getStatus() != null ? p.getStatus() : 0,
            p.getCategory() != null ? p.getCategory() : 0
        );
    }
    
    private String generateDataHashString(PortfolioMaterialSnapshot m) {
        return String.format("MATERIAL_%s_%s_%s_%s",
            m.getOriginalMaterialId(),
            m.getMaterialName(),
            m.getFileUrl() != null ? m.getFileUrl() : "",
            m.getTextContent() != null ? m.getTextContent() : ""
        );
    }
    
    private String generateDataHashString(TeacherCommentSnapshot c) {
        return String.format("COMMENT_%s_%s_%s_%s",
            c.getOriginalCommentId(),
            c.getContent() != null ? c.getContent() : "",
            c.getTeacherId(),
            c.getCommentType()
        );
    }
    
    private String generateDataHashString(ParentFeedbackSnapshot f) {
        return String.format("FEEDBACK_%s_%s_%s_%s",
            f.getOriginalFeedbackId(),
            f.getContent() != null ? f.getContent() : "",
            f.getParentId(),
            f.getReplyContent() != null ? f.getReplyContent() : ""
        );
    }
    
    private String generateDataHashString(ReviewRecordSnapshot r) {
        return String.format("REVIEW_%s_%s_%d_%d",
            r.getOriginalReviewId(),
            r.getReviewComment() != null ? r.getReviewComment() : "",
            r.getReviewResult() != null ? r.getReviewResult() : 0,
            r.getReviewerId()
        );
    }
    
    private String generateArchiveSnapshotHash(ArchiveSnapshot archive) {
        String content = String.format("ARCHIVE_%s_%s_%d_%d_%d_%d_%d_%d_%d_%d",
            archive.getOriginalArchiveId(),
            archive.getSnapshotVersion(),
            archive.getStudentId(),
            archive.getPortfolioCount() != null ? archive.getPortfolioCount() : 0,
            archive.getMaterialCount() != null ? archive.getMaterialCount() : 0,
            archive.getCommentCount() != null ? archive.getCommentCount() : 0,
            archive.getFeedbackCount() != null ? archive.getFeedbackCount() : 0,
            archive.getReviewCount() != null ? archive.getReviewCount() : 0,
            archive.getAcademicYear() != null ? archive.getAcademicYear().hashCode() : 0,
            archive.getSemester() != null ? archive.getSemester() : 0
        );
        return sha256(content);
    }
    
    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256算法不可用", e);
        }
    }
    
    private <T> String convertToJson(T obj) {
        return obj.toString();
    }
    
    public boolean isPermanentlyLocked(Long archiveSnapshotId) {
        ArchiveSnapshot archive = archiveSnapshotMapper.selectById(archiveSnapshotId);
        return archive != null && 
            archive.getIsPermanentlyLocked() == ArchiveSnapshot.LockStatus.PERMANENTLY_LOCKED;
    }
    
    public ArchiveSnapshot getArchiveSnapshot(Long id) {
        return archiveSnapshotMapper.selectById(id);
    }
    
    public List<ArchiveSnapshot> listArchiveSnapshots(Long studentId, String academicYear, Integer semester) {
        LambdaQueryWrapper<ArchiveSnapshot> wrapper = new LambdaQueryWrapper<>();
        if (studentId != null) {
            wrapper.eq(ArchiveSnapshot::getStudentId, studentId);
        }
        if (academicYear != null) {
            wrapper.eq(ArchiveSnapshot::getAcademicYear, academicYear);
        }
        if (semester != null) {
            wrapper.eq(ArchiveSnapshot::getSemester, semester);
        }
        wrapper.eq(ArchiveSnapshot::getDeleted, 0);
        wrapper.orderByDesc(ArchiveSnapshot::getCreateTime);
        return archiveSnapshotMapper.selectList(wrapper);
    }
    
    public List<PortfolioSnapshot> getPortfolioSnapshots(Long archiveSnapshotId) {
        return portfolioSnapshotMapper.selectList(
            new LambdaQueryWrapper<PortfolioSnapshot>()
                .eq(PortfolioSnapshot::getArchiveSnapshotId, archiveSnapshotId)
        );
    }
    
    public List<PortfolioMaterialSnapshot> getMaterialSnapshots(Long portfolioSnapshotId) {
        return materialSnapshotMapper.selectList(
            new LambdaQueryWrapper<PortfolioMaterialSnapshot>()
                .eq(PortfolioMaterialSnapshot::getPortfolioSnapshotId, portfolioSnapshotId)
        );
    }
    
    public List<TeacherCommentSnapshot> getCommentSnapshots(Long portfolioSnapshotId) {
        return commentSnapshotMapper.selectList(
            new LambdaQueryWrapper<TeacherCommentSnapshot>()
                .eq(TeacherCommentSnapshot::getPortfolioSnapshotId, portfolioSnapshotId)
        );
    }
}
