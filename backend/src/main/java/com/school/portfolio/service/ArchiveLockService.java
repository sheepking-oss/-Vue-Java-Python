package com.school.portfolio.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.school.portfolio.entity.*;
import com.school.portfolio.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ArchiveLockService {

    private final SemesterArchiveMapper archiveMapper;
    private final PortfolioMapper portfolioMapper;
    private final PortfolioMaterialMapper materialMapper;
    private final TeacherCommentMapper commentMapper;
    private final ParentFeedbackMapper feedbackMapper;
    private final PermissionService permissionService;

    public boolean isArchiveLocked(Long archiveId) {
        if (archiveId == null) {
            return false;
        }
        SemesterArchive archive = archiveMapper.selectById(archiveId);
        return archive != null && archive.getStatus() == SemesterArchive.Status.LOCKED;
    }

    public boolean isPortfolioArchived(Long portfolioId) {
        if (portfolioId == null) {
            return false;
        }
        Portfolio portfolio = portfolioMapper.selectById(portfolioId);
        return portfolio != null && portfolio.getStatus() == Portfolio.Status.ARCHIVED;
    }

    public boolean isPortfolioInLockedArchive(Long portfolioId) {
        if (portfolioId == null) {
            return false;
        }
        
        Portfolio portfolio = portfolioMapper.selectById(portfolioId);
        if (portfolio == null) {
            return false;
        }
        
        if (portfolio.getStatus() != Portfolio.Status.ARCHIVED) {
            return false;
        }
        
        List<SemesterArchive> archives = archiveMapper.selectList(
            new LambdaQueryWrapper<SemesterArchive>()
                .eq(SemesterArchive::getStudentId, portfolio.getStudentId())
                .eq(SemesterArchive::getAcademicYear, portfolio.getAcademicYear())
                .eq(SemesterArchive::getSemester, portfolio.getSemester())
        );
        
        for (SemesterArchive archive : archives) {
            if (archive.getStatus() == SemesterArchive.Status.LOCKED) {
                log.info("档案 {} 在已锁定的归档 {} 中", portfolioId, archive.getId());
                return true;
            }
        }
        
        return false;
    }

    public void checkModifyPermission(Long portfolioId, Integer userRole, String operation) {
        if (permissionService.isAdmin(userRole)) {
            return;
        }
        
        if (isPortfolioInLockedArchive(portfolioId)) {
            log.warn("用户尝试修改已锁定归档中的档案, portfolioId={}, operation={}", portfolioId, operation);
            throw new RuntimeException("该档案已归档并锁定，无法进行修改操作");
        }
        
        if (isPortfolioArchived(portfolioId)) {
            log.warn("用户尝试修改已归档的档案, portfolioId={}, operation={}", portfolioId, operation);
            throw new RuntimeException("该档案已归档，如需修改请联系管理员解锁归档");
        }
    }

    public void checkMaterialModifyPermission(Long materialId, Integer userRole, String operation) {
        if (permissionService.isAdmin(userRole)) {
            return;
        }
        
        if (materialId == null) {
            return;
        }
        
        PortfolioMaterial material = materialMapper.selectById(materialId);
        if (material == null) {
            return;
        }
        
        checkModifyPermission(material.getPortfolioId(), userRole, operation);
    }

    public void checkCommentModifyPermission(Long commentId, Integer userRole, String operation) {
        if (permissionService.isAdmin(userRole)) {
            return;
        }
        
        if (commentId == null) {
            return;
        }
        
        TeacherComment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            return;
        }
        
        if (comment.getStatus() == TeacherComment.Status.ARCHIVED) {
            log.warn("用户尝试修改已归档的评语, commentId={}, operation={}", commentId, operation);
            throw new RuntimeException("该评语已归档，无法进行修改操作");
        }
        
        if (comment.getPortfolioId() != null) {
            checkModifyPermission(comment.getPortfolioId(), userRole, operation);
        }
    }

    public void checkFeedbackModifyPermission(Long feedbackId, Integer userRole, String operation) {
        if (permissionService.isAdmin(userRole)) {
            return;
        }
        
        if (feedbackId == null) {
            return;
        }
        
        ParentFeedback feedback = feedbackMapper.selectById(feedbackId);
        if (feedback == null) {
            return;
        }
        
        if (feedback.getPortfolioId() != null) {
            checkModifyPermission(feedback.getPortfolioId(), userRole, operation);
        }
    }

    public boolean canViewArchivedPortfolio(Long portfolioId, Integer userRole) {
        return true;
    }

    public String getLockStatusText(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case SemesterArchive.Status.ARCHIVING:
                return "归档中";
            case SemesterArchive.Status.COMPLETED:
                return "已完成";
            case SemesterArchive.Status.LOCKED:
                return "已锁定";
            default:
                return "未知";
        }
    }

    public String getLockStatusType(Integer status) {
        if (status == null) {
            return "info";
        }
        switch (status) {
            case SemesterArchive.Status.ARCHIVING:
                return "warning";
            case SemesterArchive.Status.COMPLETED:
                return "success";
            case SemesterArchive.Status.LOCKED:
                return "danger";
            default:
                return "info";
        }
    }
}
