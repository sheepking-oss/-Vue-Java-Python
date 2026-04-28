package com.school.portfolio.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.portfolio.entity.Portfolio;
import com.school.portfolio.entity.SemesterArchive;
import com.school.portfolio.entity.snapshot.*;
import com.school.portfolio.mapper.PortfolioMapper;
import com.school.portfolio.mapper.SemesterArchiveMapper;
import com.school.portfolio.service.snapshot.SnapshotService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SemesterArchiveService {

    private final SemesterArchiveMapper archiveMapper;
    private final PortfolioMapper portfolioMapper;
    private final PortfolioService portfolioService;
    private final SnapshotService snapshotService;
    private final ArchiveSnapshotService archiveSnapshotService;
    private final PermanentLockProtectionService lockProtectionService;
    private final PermissionService permissionService;

    @Transactional(rollbackFor = Exception.class)
    public SemesterArchive createArchive(Long studentId, String academicYear, Integer semester, Long userId) {
        log.info("开始创建学期归档, studentId={}, academicYear={}, semester={}", studentId, academicYear, semester);
        
        SemesterArchive existing = archiveMapper.selectOne(
            new LambdaQueryWrapper<SemesterArchive>()
                .eq(SemesterArchive::getStudentId, studentId)
                .eq(SemesterArchive::getAcademicYear, academicYear)
                .eq(SemesterArchive::getSemester, semester)
        );
        
        if (existing != null) {
            log.info("归档已存在, archiveId={}", existing.getId());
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
        log.info("找到 {} 个需要归档的档案", portfolioCount);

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
        archive.setMaterialCount(0);
        archive.setCommentCount(0);
        archive.setFeedbackCount(0);
        archive.setCreateUserId(userId);
        archive.setStatus(SemesterArchive.Status.COMPLETED);
        archive.setDeleted(0);
        
        archiveMapper.insert(archive);
        
        String snapshotVersion = archiveSnapshotService.createCompleteArchiveSnapshot(
            archive.getId(), studentId, academicYear, semester, userId
        );
        log.info("增强归档快照创建完成, version={}", snapshotVersion);
        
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

    public Map<String, Object> getArchiveDetailWithSnapshots(Long archiveId, Integer userRole) {
        SemesterArchive archive = getById(archiveId);
        if (archive == null) {
            return null;
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("archive", archive);
        result.put("isLocked", archive.getStatus() == SemesterArchive.Status.LOCKED);
        
        List<PortfolioSnapshot> portfolioSnapshots = snapshotService.getPortfolioSnapshotsByArchive(archiveId);
        List<PortfolioMaterialSnapshot> materialSnapshots = snapshotService.getMaterialSnapshotsByArchive(archiveId);
        List<TeacherCommentSnapshot> commentSnapshots = snapshotService.getCommentSnapshotsByArchive(archiveId);
        List<ParentFeedbackSnapshot> feedbackSnapshots = snapshotService.getFeedbackSnapshotsByArchive(archiveId);
        List<ReviewRecordSnapshot> reviewSnapshots = snapshotService.getReviewSnapshotsByArchive(archiveId);
        
        result.put("portfolioSnapshots", portfolioSnapshots);
        result.put("materialSnapshots", materialSnapshots);
        result.put("commentSnapshots", commentSnapshots);
        result.put("feedbackSnapshots", feedbackSnapshots);
        result.put("reviewSnapshots", reviewSnapshots);
        
        result.put("portfolioCount", portfolioSnapshots.size());
        result.put("materialCount", materialSnapshots.size());
        result.put("commentCount", commentSnapshots.size());
        result.put("feedbackCount", feedbackSnapshots.size());
        
        return result;
    }

    public boolean isArchiveLocked(Long archiveId) {
        if (archiveId == null) {
            return false;
        }
        SemesterArchive archive = getById(archiveId);
        return archive != null && archive.getStatus() == SemesterArchive.Status.LOCKED;
    }
}
