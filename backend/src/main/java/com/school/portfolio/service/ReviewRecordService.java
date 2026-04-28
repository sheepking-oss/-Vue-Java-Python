package com.school.portfolio.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.portfolio.entity.ReviewRecord;
import com.school.portfolio.mapper.ReviewRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewRecordService {

    private final ReviewRecordMapper reviewRecordMapper;

    public ReviewRecord createReviewRecord(ReviewRecord record) {
        record.setDeleted(0);
        reviewRecordMapper.insert(record);
        return record;
    }

    public ReviewRecord createInitialReviewRecord(Long portfolioId) {
        ReviewRecord record = new ReviewRecord();
        record.setPortfolioId(portfolioId);
        record.setReviewLevel(ReviewRecord.ReviewLevel.FIRST);
        record.setReviewResult(ReviewRecord.ReviewResult.PENDING);
        record.setStatus(ReviewRecord.Status.PENDING);
        record.setDeleted(0);
        reviewRecordMapper.insert(record);
        return record;
    }

    public ReviewRecord getById(Long id) {
        return reviewRecordMapper.selectById(id);
    }

    public List<ReviewRecord> getByPortfolioId(Long portfolioId) {
        return reviewRecordMapper.selectList(
            new LambdaQueryWrapper<ReviewRecord>()
                .eq(ReviewRecord::getPortfolioId, portfolioId)
                .orderByDesc(ReviewRecord::getCreateTime)
        );
    }

    public Page<ReviewRecord> getPendingReviews(int page, int size, Integer reviewLevel) {
        Page<ReviewRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ReviewRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReviewRecord::getStatus, ReviewRecord.Status.PENDING);
        if (reviewLevel != null) {
            wrapper.eq(ReviewRecord::getReviewLevel, reviewLevel);
        }
        wrapper.orderByAsc(ReviewRecord::getCreateTime);
        return reviewRecordMapper.selectPage(pageParam, wrapper);
    }

    public boolean updateReviewRecord(ReviewRecord record) {
        return reviewRecordMapper.updateById(record) > 0;
    }

    public long countPending() {
        return reviewRecordMapper.selectCount(
            new LambdaQueryWrapper<ReviewRecord>()
                .eq(ReviewRecord::getStatus, ReviewRecord.Status.PENDING)
        );
    }
}
