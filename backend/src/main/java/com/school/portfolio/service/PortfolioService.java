package com.school.portfolio.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.portfolio.entity.Portfolio;
import com.school.portfolio.entity.ReviewRecord;
import com.school.portfolio.mapper.PortfolioMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class PortfolioService {

    private final PortfolioMapper portfolioMapper;
    private final ReviewRecordService reviewRecordService;
    private final PermanentLockProtectionService lockProtectionService;
    private final ArchiveLockService archiveLockService;
    private final PermissionService permissionService;

    public Portfolio createPortfolio(Portfolio portfolio) {
        portfolio.setStatus(Portfolio.Status.DRAFT);
        portfolio.setLifecycle(Portfolio.Lifecycle.CREATING);
        portfolio.setDeleted(0);
        portfolioMapper.insert(portfolio);
        log.info("创建档案: id={}, title={}", portfolio.getId(), portfolio.getTitle());
        return portfolio;
    }

    public Portfolio getPortfolioById(Long id) {
        return portfolioMapper.selectById(id);
    }

    public Page<Portfolio> getPortfolioPage(int page, int size, Long studentId, Integer status, 
                                               String academicYear, Integer semester, Integer userRole) {
        Page<Portfolio> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Portfolio> wrapper = new LambdaQueryWrapper<>();
        
        if (studentId != null) {
            wrapper.eq(Portfolio::getStudentId, studentId);
        }
        if (status != null) {
            wrapper.eq(Portfolio::getStatus, status);
        } else {
            Set<Integer> visibleStatuses = permissionService.getVisibleStatusesForRole(userRole);
            wrapper.in(Portfolio::getStatus, visibleStatuses);
        }
        if (academicYear != null && !academicYear.isEmpty()) {
            wrapper.eq(Portfolio::getAcademicYear, academicYear);
        }
        if (semester != null) {
            wrapper.eq(Portfolio::getSemester, semester);
        }
        
        wrapper.orderByDesc(Portfolio::getCreateTime);
        return portfolioMapper.selectPage(pageParam, wrapper);
    }

    public Page<Portfolio> getPortfolioPageWithRole(int page, int size, Long studentId, Integer status, 
                                                      String academicYear, Integer semester, Integer userRole) {
        return getPortfolioPage(page, size, studentId, status, academicYear, semester, userRole);
    }

    public java.util.List<Portfolio> getPortfoliosByStudentId(Long studentId) {
        return portfolioMapper.selectList(
            new LambdaQueryWrapper<Portfolio>()
                .eq(Portfolio::getStudentId, studentId)
                .orderByDesc(Portfolio::getCreateTime)
        );
    }

    @Transactional
    public boolean submitPortfolio(Long id, Long userId, Integer userRole) {
        lockProtectionService.checkPortfolioModifyPermission(id, userRole, 
            PermanentLockProtectionService.Operation.SUBMIT);
        
        Portfolio portfolio = portfolioMapper.selectById(id);
        if (portfolio == null) {
            return false;
        }
        if (portfolio.getStatus() != Portfolio.Status.DRAFT) {
            throw new RuntimeException("只有草稿状态才能提交");
        }
        
        portfolio.setStatus(Portfolio.Status.SUBMITTED);
        portfolio.setLifecycle(Portfolio.Lifecycle.SUBMITTING);
        portfolio.setUpdateUserId(userId);
        portfolioMapper.updateById(portfolio);
        
        reviewRecordService.createInitialReviewRecord(id);
        
        log.info("提交档案: id={}, userId={}", id, userId);
        return true;
    }

    @Transactional
    public boolean reviewPortfolio(Long portfolioId, Long reviewerId, String reviewerName, 
                                     Integer reviewLevel, Integer reviewResult, String comment, Integer userRole) {
        lockProtectionService.checkPortfolioModifyPermission(portfolioId, userRole, 
            PermanentLockProtectionService.Operation.REVIEW);
        
        Portfolio portfolio = portfolioMapper.selectById(portfolioId);
        if (portfolio == null) {
            return false;
        }
        
        ReviewRecord reviewRecord = new ReviewRecord();
        reviewRecord.setPortfolioId(portfolioId);
        reviewRecord.setReviewerId(reviewerId);
        reviewRecord.setReviewerName(reviewerName);
        reviewRecord.setReviewLevel(reviewLevel);
        reviewRecord.setReviewResult(reviewResult);
        reviewRecord.setReviewComment(comment);
        reviewRecord.setStatus(ReviewRecord.Status.COMPLETED);
        reviewRecordService.createReviewRecord(reviewRecord);
        
        if (reviewResult == ReviewRecord.ReviewResult.APPROVED) {
            portfolio.setStatus(Portfolio.Status.APPROVED);
            portfolio.setLifecycle(Portfolio.Lifecycle.PUBLISHED);
        } else if (reviewResult == ReviewRecord.ReviewResult.REJECTED) {
            portfolio.setStatus(Portfolio.Status.REJECTED);
        } else if (reviewResult == ReviewRecord.ReviewResult.NEED_MODIFY) {
            portfolio.setStatus(Portfolio.Status.DRAFT);
            portfolio.setLifecycle(Portfolio.Lifecycle.CREATING);
        }
        
        portfolioMapper.updateById(portfolio);
        log.info("审核档案: id={}, result={}", portfolioId, reviewResult);
        return true;
    }

    public boolean updatePortfolio(Portfolio portfolio, Integer userRole) {
        lockProtectionService.checkPortfolioModifyPermission(portfolio.getId(), userRole, 
            PermanentLockProtectionService.Operation.UPDATE);
        return portfolioMapper.updateById(portfolio) > 0;
    }

    public boolean deletePortfolio(Long id, Integer userRole) {
        lockProtectionService.checkPortfolioModifyPermission(id, userRole, 
            PermanentLockProtectionService.Operation.DELETE);
        
        Portfolio portfolio = portfolioMapper.selectById(id);
        if (portfolio == null) {
            return false;
        }
        if (portfolio.getStatus() != Portfolio.Status.DRAFT && portfolio.getStatus() != Portfolio.Status.REJECTED) {
            throw new RuntimeException("只能删除草稿或被拒绝的档案");
        }
        
        boolean result = portfolioMapper.deleteById(id) > 0;
        if (result) {
            log.info("删除档案: id={}", id);
        }
        return result;
    }

    @Transactional
    public boolean archivePortfolio(Long id) {
        Portfolio portfolio = portfolioMapper.selectById(id);
        if (portfolio == null) {
            return false;
        }
        if (portfolio.getStatus() != Portfolio.Status.APPROVED) {
            throw new RuntimeException("只有已通过审核的档案才能归档");
        }
        
        portfolio.setStatus(Portfolio.Status.ARCHIVED);
        portfolio.setLifecycle(Portfolio.Lifecycle.ARCHIVED);
        boolean result = portfolioMapper.updateById(portfolio) > 0;
        
        if (result) {
            log.info("归档档案: id={}", id);
        }
        return result;
    }

    public long countByStatus(Integer status) {
        return portfolioMapper.selectCount(
            new LambdaQueryWrapper<Portfolio>().eq(Portfolio::getStatus, status)
        );
    }

    public boolean isArchived(Long id) {
        Portfolio portfolio = getPortfolioById(id);
        return portfolio != null && portfolio.getStatus() == Portfolio.Status.ARCHIVED;
    }

    public boolean isInLockedArchive(Long id) {
        return archiveLockService.isPortfolioInLockedArchive(id);
    }
}
