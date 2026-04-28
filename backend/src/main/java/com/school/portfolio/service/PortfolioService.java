package com.school.portfolio.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.portfolio.entity.Portfolio;
import com.school.portfolio.entity.ReviewRecord;
import com.school.portfolio.mapper.PortfolioMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PortfolioService {

    private final PortfolioMapper portfolioMapper;
    private final ReviewRecordService reviewRecordService;

    public Portfolio createPortfolio(Portfolio portfolio) {
        portfolio.setStatus(Portfolio.Status.DRAFT);
        portfolio.setLifecycle(Portfolio.Lifecycle.CREATING);
        portfolio.setDeleted(0);
        portfolioMapper.insert(portfolio);
        return portfolio;
    }

    public Portfolio getPortfolioById(Long id) {
        return portfolioMapper.selectById(id);
    }

    public Page<Portfolio> getPortfolioPage(int page, int size, Long studentId, Integer status, String academicYear, Integer semester) {
        Page<Portfolio> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Portfolio> wrapper = new LambdaQueryWrapper<>();
        
        if (studentId != null) {
            wrapper.eq(Portfolio::getStudentId, studentId);
        }
        if (status != null) {
            wrapper.eq(Portfolio::getStatus, status);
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

    public List<Portfolio> getPortfoliosByStudentId(Long studentId) {
        return portfolioMapper.selectList(
            new LambdaQueryWrapper<Portfolio>()
                .eq(Portfolio::getStudentId, studentId)
                .orderByDesc(Portfolio::getCreateTime)
        );
    }

    @Transactional
    public boolean submitPortfolio(Long id, Long userId) {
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
        
        return true;
    }

    @Transactional
    public boolean reviewPortfolio(Long portfolioId, Long reviewerId, String reviewerName, 
                                     Integer reviewLevel, Integer reviewResult, String comment) {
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
        return true;
    }

    public boolean updatePortfolio(Portfolio portfolio) {
        return portfolioMapper.updateById(portfolio) > 0;
    }

    public boolean deletePortfolio(Long id) {
        Portfolio portfolio = portfolioMapper.selectById(id);
        if (portfolio == null) {
            return false;
        }
        if (portfolio.getStatus() != Portfolio.Status.DRAFT && portfolio.getStatus() != Portfolio.Status.REJECTED) {
            throw new RuntimeException("只能删除草稿或被拒绝的档案");
        }
        return portfolioMapper.deleteById(id) > 0;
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
        return portfolioMapper.updateById(portfolio) > 0;
    }

    public long countByStatus(Integer status) {
        return portfolioMapper.selectCount(
            new LambdaQueryWrapper<Portfolio>().eq(Portfolio::getStatus, status)
        );
    }
}
