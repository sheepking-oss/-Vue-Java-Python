package com.school.portfolio.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.portfolio.entity.Portfolio;
import com.school.portfolio.entity.SemesterArchive;
import com.school.portfolio.mapper.PortfolioMapper;
import com.school.portfolio.mapper.SemesterArchiveMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SemesterArchiveService {

    private final SemesterArchiveMapper archiveMapper;
    private final PortfolioMapper portfolioMapper;
    private final PortfolioService portfolioService;

    @Transactional
    public SemesterArchive createArchive(Long studentId, String academicYear, Integer semester, Long userId) {
        SemesterArchive existing = archiveMapper.selectOne(
            new LambdaQueryWrapper<SemesterArchive>()
                .eq(SemesterArchive::getStudentId, studentId)
                .eq(SemesterArchive::getAcademicYear, academicYear)
                .eq(SemesterArchive::getSemester, semester)
        );
        
        if (existing != null) {
            return existing;
        }

        List<Portfolio> portfolios = portfolioMapper.selectList(
            new LambdaQueryWrapper<Portfolio>()
                .eq(Portfolio::getStudentId, studentId)
                .eq(Portfolio::getAcademicYear, academicYear)
                .eq(Portfolio::getSemester, semester)
                .eq(Portfolio::getStatus, Portfolio.Status.APPROVED)
        );

        int portfolioCount = portfolios.size();
        int materialCount = 0;
        int commentCount = 0;
        int feedbackCount = 0;

        for (Portfolio p : portfolios) {
            portfolioService.archivePortfolio(p.getId());
        }

        SemesterArchive archive = new SemesterArchive();
        archive.setStudentId(studentId);
        archive.setAcademicYear(academicYear);
        archive.setSemester(semester);
        archive.setArchiveName(academicYear + "学年第" + semester + "学期档案");
        archive.setArchiveDescription("学生" + academicYear + "学年第" + semester + "学期成长档案归档");
        archive.setPortfolioCount(portfolioCount);
        archive.setMaterialCount(materialCount);
        archive.setCommentCount(commentCount);
        archive.setFeedbackCount(feedbackCount);
        archive.setCreateUserId(userId);
        archive.setStatus(SemesterArchive.Status.COMPLETED);
        archive.setDeleted(0);
        
        archiveMapper.insert(archive);
        return archive;
    }

    public SemesterArchive getById(Long id) {
        return archiveMapper.selectById(id);
    }

    public List<SemesterArchive> getByStudentId(Long studentId) {
        return archiveMapper.selectList(
            new LambdaQueryWrapper<SemesterArchive>()
                .eq(SemesterArchive::getStudentId, studentId)
                .orderByDesc(SemesterArchive::getAcademicYear)
                .orderByDesc(SemesterArchive::getSemester)
        );
    }

    public Page<SemesterArchive> getArchivePage(int page, int size, Long studentId, String academicYear) {
        Page<SemesterArchive> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SemesterArchive> wrapper = new LambdaQueryWrapper<>();
        
        if (studentId != null) {
            wrapper.eq(SemesterArchive::getStudentId, studentId);
        }
        if (academicYear != null && !academicYear.isEmpty()) {
            wrapper.eq(SemesterArchive::getAcademicYear, academicYear);
        }
        
        wrapper.orderByDesc(SemesterArchive::getAcademicYear)
               .orderByDesc(SemesterArchive::getSemester);
        
        return archiveMapper.selectPage(pageParam, wrapper);
    }

    @Transactional
    public boolean lockArchive(Long id) {
        SemesterArchive archive = archiveMapper.selectById(id);
        if (archive == null || archive.getStatus() == SemesterArchive.Status.LOCKED) {
            return false;
        }
        
        archive.setStatus(SemesterArchive.Status.LOCKED);
        return archiveMapper.updateById(archive) > 0;
    }

    @Transactional
    public boolean unlockArchive(Long id) {
        SemesterArchive archive = archiveMapper.selectById(id);
        if (archive == null || archive.getStatus() != SemesterArchive.Status.LOCKED) {
            return false;
        }
        
        archive.setStatus(SemesterArchive.Status.COMPLETED);
        return archiveMapper.updateById(archive) > 0;
    }

    public boolean deleteArchive(Long id) {
        SemesterArchive archive = archiveMapper.selectById(id);
        if (archive == null || archive.getStatus() == SemesterArchive.Status.LOCKED) {
            throw new RuntimeException("已锁定的归档无法删除");
        }
        return archiveMapper.deleteById(id) > 0;
    }
}
