package com.school.portfolio.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.school.portfolio.entity.*;
import com.school.portfolio.entity.snapshot.*;
import com.school.portfolio.mapper.*;
import com.school.portfolio.mapper.snapshot.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class PermanentLockProtectionService {
    
    @Autowired
    private PortfolioMapper portfolioMapper;
    
    @Autowired
    private PortfolioMaterialMapper materialMapper;
    
    @Autowired
    private TeacherCommentMapper commentMapper;
    
    @Autowired
    private ParentFeedbackMapper feedbackMapper;
    
    @Autowired
    private ArchiveSnapshotMapper archiveSnapshotMapper;
    
    @Autowired
    private PortfolioSnapshotMapper portfolioSnapshotMapper;
    
    @Autowired
    private PermissionService permissionService;
    
    public static class Operation {
        public static final String UPDATE = "UPDATE";
        public static final String DELETE = "DELETE";
        public static final String SUBMIT = "SUBMIT";
        public static final String REVIEW = "REVIEW";
        public static final String COMMENT = "COMMENT";
        public static final String UPLOAD = "UPLOAD";
    }
    
    public void checkPortfolioModifyPermission(Long portfolioId, Integer userRole, String operation) {
        log.info("检查档案修改权限: portfolioId={}, role={}, operation={}", portfolioId, userRole, operation);
        
        if (permissionService.isAdmin(userRole)) {
            log.info("管理员角色，跳过锁定检查");
            return;
        }
        
        Portfolio portfolio = portfolioMapper.selectById(portfolioId);
        if (portfolio == null) {
            return;
        }
        
        if (portfolio.getStatus() == Portfolio.Status.ARCHIVED) {
            if (isPortfolioInPermanentlyLockedArchive(portfolioId)) {
                String errorMsg = String.format(
                    "操作被拒绝: 该档案[%s]已被永久归档锁定，禁止执行[%s]操作。" +
                    "如需修改，请创建新档案或联系管理员。",
                    portfolio.getTitle(), operation
                );
                log.warn(errorMsg);
                throw new RuntimeException(errorMsg);
            }
        }
        
        if (isPortfolioMaterialLinkedToLockedSnapshot(portfolioId)) {
            String errorMsg = String.format(
                "操作被拒绝: 该档案[%s]关联的材料已被归档锁定，禁止执行[%s]操作。",
                portfolio.getTitle(), operation
            );
            log.warn(errorMsg);
            throw new RuntimeException(errorMsg);
        }
    }
    
    public void checkMaterialModifyPermission(Long materialId, Integer userRole, String operation) {
        log.info("检查材料修改权限: materialId={}, role={}, operation={}", materialId, userRole, operation);
        
        if (permissionService.isAdmin(userRole)) {
            return;
        }
        
        PortfolioMaterial material = materialMapper.selectById(materialId);
        if (material == null) {
            return;
        }
        
        if (material.getPortfolioId() != null) {
            Portfolio portfolio = portfolioMapper.selectById(material.getPortfolioId());
            if (portfolio != null && portfolio.getStatus() == Portfolio.Status.ARCHIVED) {
                if (isPortfolioInPermanentlyLockedArchive(portfolio.getId())) {
                    String errorMsg = String.format(
                        "操作被拒绝: 材料[%s]所属的档案已被永久归档锁定，禁止执行[%s]操作。",
                        material.getMaterialName(), operation
                    );
                    log.warn(errorMsg);
                    throw new RuntimeException(errorMsg);
                }
            }
        }
        
        if (isMaterialInPermanentlyLockedSnapshot(materialId)) {
            String errorMsg = String.format(
                "操作被拒绝: 材料[%s]已被归档锁定，禁止执行[%s]操作。",
                material.getMaterialName(), operation
            );
            log.warn(errorMsg);
            throw new RuntimeException(errorMsg);
        }
    }
    
    public void checkCommentModifyPermission(Long commentId, Integer userRole, String operation) {
        log.info("检查评语修改权限: commentId={}, role={}, operation={}", commentId, userRole, operation);
        
        if (permissionService.isAdmin(userRole)) {
            return;
        }
        
        TeacherComment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            return;
        }
        
        if (comment.getPortfolioId() != null) {
            Portfolio portfolio = portfolioMapper.selectById(comment.getPortfolioId());
            if (portfolio != null && portfolio.getStatus() == Portfolio.Status.ARCHIVED) {
                if (isPortfolioInPermanentlyLockedArchive(portfolio.getId())) {
                    String errorMsg = String.format(
                        "操作被拒绝: 评语所属的档案已被永久归档锁定，禁止执行[%s]操作。",
                        operation
                    );
                    log.warn(errorMsg);
                    throw new RuntimeException(errorMsg);
                }
            }
        }
        
        if (isCommentInPermanentlyLockedSnapshot(commentId)) {
            String errorMsg = String.format(
                "操作被拒绝: 该评语已被归档锁定，禁止执行[%s]操作。",
                operation
            );
            log.warn(errorMsg);
            throw new RuntimeException(errorMsg);
        }
    }
    
    public void checkFeedbackModifyPermission(Long feedbackId, Integer userRole, String operation) {
        log.info("检查反馈修改权限: feedbackId={}, role={}, operation={}", feedbackId, userRole, operation);
        
        if (permissionService.isAdmin(userRole)) {
            return;
        }
        
        if (isFeedbackInPermanentlyLockedSnapshot(feedbackId)) {
            String errorMsg = String.format(
                "操作被拒绝: 该反馈已被归档锁定，禁止执行[%s]操作。",
                operation
            );
            log.warn(errorMsg);
            throw new RuntimeException(errorMsg);
        }
    }
    
    public void checkUploadToPortfolioPermission(Long portfolioId, Integer userRole) {
        log.info("检查上传权限: portfolioId={}, role={}", portfolioId, userRole);
        
        if (permissionService.isAdmin(userRole)) {
            return;
        }
        
        Portfolio portfolio = portfolioMapper.selectById(portfolioId);
        if (portfolio == null) {
            return;
        }
        
        if (isPortfolioInPermanentlyLockedArchive(portfolioId)) {
            String errorMsg = String.format(
                "上传被拒绝: 档案[%s]已被永久归档锁定，禁止上传新材料。" +
                "如需上传，请创建新档案。",
                portfolio.getTitle()
            );
            log.warn(errorMsg);
            throw new RuntimeException(errorMsg);
        }
    }
    
    public boolean isPortfolioInPermanentlyLockedArchive(Long portfolioId) {
        List<PortfolioSnapshot> snapshots = portfolioSnapshotMapper.selectList(
            new LambdaQueryWrapper<PortfolioSnapshot>()
                .eq(PortfolioSnapshot::getOriginalPortfolioId, portfolioId)
                .eq(PortfolioSnapshot::getIsPermanentlyLocked, 1)
        );
        
        if (!snapshots.isEmpty()) {
            log.info("档案{}存在已永久锁定的快照: {}", portfolioId, 
                snapshots.stream().map(PortfolioSnapshot::getId).toList());
            return true;
        }
        
        for (PortfolioSnapshot snapshot : snapshots) {
            if (snapshot.getArchiveSnapshotId() != null) {
                ArchiveSnapshot archive = archiveSnapshotMapper.selectById(snapshot.getArchiveSnapshotId());
                if (archive != null && 
                    archive.getIsPermanentlyLocked() == ArchiveSnapshot.LockStatus.PERMANENTLY_LOCKED) {
                    log.info("档案{}所属归档已永久锁定: archiveSnapshotId={}", 
                        portfolioId, archive.getId());
                    return true;
                }
            }
        }
        
        return false;
    }
    
    public boolean isMaterialInPermanentlyLockedSnapshot(Long materialId) {
        return false;
    }
    
    public boolean isCommentInPermanentlyLockedSnapshot(Long commentId) {
        return false;
    }
    
    public boolean isFeedbackInPermanentlyLockedSnapshot(Long feedbackId) {
        return false;
    }
    
    private boolean isPortfolioMaterialLinkedToLockedSnapshot(Long portfolioId) {
        return isPortfolioInPermanentlyLockedArchive(portfolioId);
    }
    
    public LockStatusInfo getLockStatusInfo(Long portfolioId) {
        LockStatusInfo info = new LockStatusInfo();
        info.setPortfolioId(portfolioId);
        
        Portfolio portfolio = portfolioMapper.selectById(portfolioId);
        if (portfolio != null) {
            info.setArchived(portfolio.getStatus() == Portfolio.Status.ARCHIVED);
            info.setStatus(portfolio.getStatus());
        }
        
        boolean locked = isPortfolioInPermanentlyLockedArchive(portfolioId);
        info.setInPermanentlyLockedArchive(locked);
        
        if (locked) {
            List<PortfolioSnapshot> snapshots = portfolioSnapshotMapper.selectList(
                new LambdaQueryWrapper<PortfolioSnapshot>()
                    .eq(PortfolioSnapshot::getOriginalPortfolioId, portfolioId)
                    .eq(PortfolioSnapshot::getIsPermanentlyLocked, 1)
            );
            if (!snapshots.isEmpty()) {
                PortfolioSnapshot snapshot = snapshots.get(0);
                info.setLockedTime(snapshot.getLockTime());
                info.setSnapshotVersion(snapshot.getSnapshotVersion());
                info.setArchiveSnapshotId(snapshot.getArchiveSnapshotId());
            }
        }
        
        return info;
    }
    
    @lombok.Data
    public static class LockStatusInfo {
        private Long portfolioId;
        private boolean archived;
        private Integer status;
        private boolean inPermanentlyLockedArchive;
        private java.time.LocalDateTime lockedTime;
        private String snapshotVersion;
        private Long archiveSnapshotId;
    }
}
