package com.school.portfolio.controller;

import com.school.portfolio.common.Result;
import com.school.portfolio.entity.snapshot.*;
import com.school.portfolio.security.JwtTokenUtil;
import com.school.portfolio.service.ArchiveSnapshotService;
import com.school.portfolio.service.PermissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/archive-snapshot")
@RequiredArgsConstructor
public class ArchiveSnapshotController {

    private final ArchiveSnapshotService archiveSnapshotService;
    private final JwtTokenUtil jwtTokenUtil;
    private final PermissionService permissionService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'AUDITOR')")
    public Result<?> listSnapshots(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) Integer semester) {
        List<ArchiveSnapshot> snapshots = archiveSnapshotService.listArchiveSnapshots(
            studentId, academicYear, semester
        );
        return Result.success(snapshots);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'AUDITOR', 'STUDENT', 'PARENT')")
    public Result<?> getSnapshotDetail(@PathVariable Long id,
                                        @RequestHeader(value = "Authorization", required = false) String token) {
        ArchiveSnapshot snapshot = archiveSnapshotService.getArchiveSnapshot(id);
        if (snapshot == null) {
            return Result.error("归档快照不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("archiveSnapshot", snapshot);
        
        boolean isIntegrityValid = archiveSnapshotService.verifyArchiveIntegrity(id);
        result.put("integrityValid", isIntegrityValid);
        
        boolean isPermanentlyLocked = archiveSnapshotService.isPermanentlyLocked(id);
        result.put("isPermanentlyLocked", isPermanentlyLocked);
        
        List<PortfolioSnapshot> portfolioSnapshots = archiveSnapshotService.getPortfolioSnapshots(id);
        result.put("portfolioSnapshots", portfolioSnapshots);
        
        return Result.success(result);
    }

    @PostMapping("/{id}/lock")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> permanentlyLockArchive(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization") String token) {
        try {
            Long operatorId = getUserIdFromToken(token);
            String operatorName = getUserNameFromToken(token);
            
            boolean isIntegrityValid = archiveSnapshotService.verifyArchiveIntegrity(id);
            if (!isIntegrityValid) {
                return Result.error("归档快照完整性校验失败，无法锁定");
            }
            
            archiveSnapshotService.permanentlyLockArchive(id, operatorId, operatorName);
            log.info("管理员{}永久锁定了归档快照: id={}", operatorName, id);
            
            return Result.success("归档已永久锁定，数据不可篡改");
        } catch (Exception e) {
            log.error("锁定归档快照失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}/verify-integrity")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'AUDITOR')")
    public Result<?> verifyIntegrity(@PathVariable Long id) {
        boolean isValid = archiveSnapshotService.verifyArchiveIntegrity(id);
        Map<String, Object> result = new HashMap<>();
        result.put("archiveSnapshotId", id);
        result.put("integrityValid", isValid);
        result.put("verifyTime", java.time.LocalDateTime.now());
        
        if (isValid) {
            result.put("message", "数据完整性校验通过，归档数据未被篡改");
        } else {
            result.put("message", "数据完整性校验失败，归档数据可能被篡改");
        }
        
        return Result.success(result);
    }

    @GetMapping("/portfolio/{portfolioSnapshotId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'AUDITOR', 'STUDENT', 'PARENT')")
    public Result<?> getPortfolioSnapshotDetail(@PathVariable Long portfolioSnapshotId) {
        List<PortfolioMaterialSnapshot> materials = archiveSnapshotService.getMaterialSnapshots(portfolioSnapshotId);
        List<TeacherCommentSnapshot> comments = archiveSnapshotService.getCommentSnapshots(portfolioSnapshotId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("materials", materials);
        result.put("comments", comments);
        
        return Result.success(result);
    }

    private Long getUserIdFromToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            String jwtToken = token.substring(7);
            if (jwtTokenUtil.isTokenValid(jwtToken)) {
                return jwtTokenUtil.getUserIdFromToken(jwtToken);
            }
        }
        return null;
    }

    private String getUserNameFromToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            String jwtToken = token.substring(7);
            if (jwtTokenUtil.isTokenValid(jwtToken)) {
                return jwtTokenUtil.getUsernameFromToken(jwtToken);
            }
        }
        return "unknown";
    }
}
