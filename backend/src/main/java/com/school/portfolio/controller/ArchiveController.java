package com.school.portfolio.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.portfolio.common.Result;
import com.school.portfolio.entity.SemesterArchive;
import com.school.portfolio.service.SemesterArchiveService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/archive")
@RequiredArgsConstructor
public class ArchiveController {

    private final SemesterArchiveService archiveService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<?> createArchive(
            @RequestParam Long studentId,
            @RequestParam String academicYear,
            @RequestParam Integer semester,
            @RequestParam(required = false) Long userId) {
        SemesterArchive archive = archiveService.createArchive(studentId, academicYear, semester, userId);
        return Result.success(archive);
    }

    @GetMapping("/{id}")
    public Result<?> getArchive(@PathVariable Long id) {
        SemesterArchive archive = archiveService.getById(id);
        if (archive == null) {
            return Result.error("归档记录不存在");
        }
        return Result.success(archive);
    }

    @GetMapping
    public Result<?> getArchivePage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) String academicYear) {
        Page<SemesterArchive> result = archiveService.getArchivePage(page, size, studentId, academicYear);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @GetMapping("/student/{studentId}")
    public Result<?> getArchivesByStudent(@PathVariable Long studentId) {
        List<SemesterArchive> archives = archiveService.getByStudentId(studentId);
        return Result.success(archives);
    }

    @PutMapping("/{id}/lock")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public Result<?> lockArchive(@PathVariable Long id) {
        boolean success = archiveService.lockArchive(id);
        if (success) {
            return Result.success("锁定成功");
        }
        return Result.error("锁定失败");
    }

    @PutMapping("/{id}/unlock")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public Result<?> unlockArchive(@PathVariable Long id) {
        boolean success = archiveService.unlockArchive(id);
        if (success) {
            return Result.success("解锁成功");
        }
        return Result.error("解锁失败");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public Result<?> deleteArchive(@PathVariable Long id) {
        try {
            boolean success = archiveService.deleteArchive(id);
            if (success) {
                return Result.success("删除成功");
            }
            return Result.error("删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
