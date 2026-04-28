package com.school.portfolio.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.portfolio.common.Result;
import com.school.portfolio.entity.Portfolio;
import com.school.portfolio.security.JwtTokenUtil;
import com.school.portfolio.service.ArchiveLockService;
import com.school.portfolio.service.PermanentLockProtectionService;
import com.school.portfolio.service.PermissionService;
import com.school.portfolio.service.PortfolioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/portfolio")
@RequiredArgsConstructor
public class PortfolioController {

    private final PortfolioService portfolioService;
    private final JwtTokenUtil jwtTokenUtil;
    private final PermissionService permissionService;
    private final ArchiveLockService archiveLockService;
    private final PermanentLockProtectionService lockProtectionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    public Result<?> createPortfolio(@RequestBody Portfolio portfolio) {
        Portfolio created = portfolioService.createPortfolio(portfolio);
        return Result.success(created);
    }

    @GetMapping("/{id}")
    public Result<?> getPortfolio(@PathVariable Long id,
                                   @RequestHeader(value = "Authorization", required = false) String token) {
        Portfolio portfolio = portfolioService.getPortfolioById(id);
        if (portfolio == null) {
            return Result.error("档案不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("portfolio", portfolio);
        
        boolean isArchived = portfolio.getStatus() == Portfolio.Status.ARCHIVED;
        result.put("isArchived", isArchived);
        
        PermanentLockProtectionService.LockStatusInfo lockStatus = lockProtectionService.getLockStatusInfo(id);
        result.put("lockStatus", lockStatus);
        
        if (token != null && token.startsWith("Bearer ")) {
            String jwtToken = token.substring(7);
            if (jwtTokenUtil.isTokenValid(jwtToken)) {
                Integer userRole = jwtTokenUtil.getRoleFromToken(jwtToken);
                boolean isAdmin = permissionService.isAdmin(userRole);
                boolean canEdit = (isAdmin || 
                    (portfolio.getStatus() == Portfolio.Status.DRAFT || 
                     portfolio.getStatus() == Portfolio.Status.REJECTED) && 
                    !lockStatus.isInPermanentlyLockedArchive());
                result.put("canEdit", canEdit);
                result.put("isAdmin", isAdmin);
            }
        }
        
        return Result.success(result);
    }

    @GetMapping
    public Result<?> getPortfolioPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) Integer semester,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        Integer userRole = getUserRoleFromToken(token);
        Page<Portfolio> result = portfolioService.getPortfolioPage(page, size, studentId, status, academicYear, semester, userRole);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @GetMapping("/student/{studentId}")
    public Result<?> getPortfoliosByStudent(@PathVariable Long studentId) {
        List<Portfolio> portfolios = portfolioService.getPortfoliosByStudentId(studentId);
        return Result.success(portfolios);
    }

    @PutMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    public Result<?> submitPortfolio(@PathVariable Long id, 
                                      @RequestParam(required = false) Long userId,
                                      @RequestHeader(value = "Authorization", required = false) String token) {
        try {
            Integer userRole = getUserRoleFromToken(token);
            boolean success = portfolioService.submitPortfolio(id, userId, userRole);
            if (success) {
                return Result.success("提交成功");
            }
            return Result.error("提交失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('AUDITOR', 'TEACHER', 'ADMIN')")
    public Result<?> reviewPortfolio(
            @PathVariable Long id,
            @RequestParam Long reviewerId,
            @RequestParam String reviewerName,
            @RequestParam Integer reviewLevel,
            @RequestParam Integer reviewResult,
            @RequestParam(required = false) String comment,
            @RequestHeader(value = "Authorization", required = false) String token) {
        try {
            Integer userRole = getUserRoleFromToken(token);
            boolean success = portfolioService.reviewPortfolio(id, reviewerId, reviewerName, reviewLevel, reviewResult, comment, userRole);
            if (success) {
                return Result.success("审核完成");
            }
            return Result.error("审核失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/archive")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<?> archivePortfolio(@PathVariable Long id) {
        boolean success = portfolioService.archivePortfolio(id);
        if (success) {
            return Result.success("归档成功");
        }
        return Result.error("归档失败");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    public Result<?> updatePortfolio(@PathVariable Long id, 
                                      @RequestBody Portfolio portfolio,
                                      @RequestHeader(value = "Authorization", required = false) String token) {
        try {
            portfolio.setId(id);
            Integer userRole = getUserRoleFromToken(token);
            boolean success = portfolioService.updatePortfolio(portfolio, userRole);
            if (success) {
                return Result.success("更新成功");
            }
            return Result.error("更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'ADMIN')")
    public Result<?> deletePortfolio(@PathVariable Long id,
                                      @RequestHeader(value = "Authorization", required = false) String token) {
        try {
            Integer userRole = getUserRoleFromToken(token);
            boolean success = portfolioService.deletePortfolio(id, userRole);
            if (success) {
                return Result.success("删除成功");
            }
            return Result.error("删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}/lock-status")
    public Result<?> getLockStatus(@PathVariable Long id) {
        PermanentLockProtectionService.LockStatusInfo lockStatus = lockProtectionService.getLockStatusInfo(id);
        return Result.success(lockStatus);
    }

    @GetMapping("/stats")
    public Result<?> getStats() {
        return Result.success("Portfolio stats");
    }

    private Integer getUserRoleFromToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            String jwtToken = token.substring(7);
            if (jwtTokenUtil.isTokenValid(jwtToken)) {
                return jwtTokenUtil.getRoleFromToken(jwtToken);
            }
        }
        return null;
    }
}
