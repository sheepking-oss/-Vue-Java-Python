package com.school.portfolio.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.portfolio.common.Result;
import com.school.portfolio.entity.PortfolioMaterial;
import com.school.portfolio.service.PortfolioMaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/material")
@RequiredArgsConstructor
public class MaterialController {

    private final PortfolioMaterialService materialService;

    @PostMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    public Result<?> uploadMaterial(@RequestBody PortfolioMaterial material) {
        PortfolioMaterial created = materialService.createMaterial(material);
        return Result.success(created);
    }

    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    public Result<?> uploadFile(@RequestParam("file") MultipartFile file, @RequestParam(required = false) Long portfolioId) {
        PortfolioMaterial material = new PortfolioMaterial();
        material.setPortfolioId(portfolioId);
        material.setMaterialName(file.getOriginalFilename());
        material.setMaterialType(file.getContentType());
        material.setFileSize(String.valueOf(file.getSize()));
        material.setUploadUserId(0L);
        
        PortfolioMaterial created = materialService.createMaterial(material);
        
        Map<String, Object> result = new HashMap<>();
        result.put("material", created);
        result.put("originalFilename", file.getOriginalFilename());
        result.put("size", file.getSize());
        
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<?> getMaterial(@PathVariable Long id) {
        PortfolioMaterial material = materialService.getById(id);
        if (material == null) {
            return Result.error("材料不存在");
        }
        return Result.success(material);
    }

    @GetMapping
    public Result<?> getMaterialPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long portfolioId) {
        Page<PortfolioMaterial> result = materialService.getMaterialPage(page, size, portfolioId);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @GetMapping("/portfolio/{portfolioId}")
    public Result<?> getMaterialsByPortfolio(@PathVariable Long portfolioId) {
        List<PortfolioMaterial> materials = materialService.getByPortfolioId(portfolioId);
        return Result.success(materials);
    }

    @PostMapping("/{id}/process")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<?> processMaterial(@PathVariable Long id) {
        PortfolioMaterial material = materialService.processTextWithPython(id);
        if (material != null) {
            return Result.success(material);
        }
        return Result.error("处理失败");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    public Result<?> updateMaterial(@PathVariable Long id, @RequestBody PortfolioMaterial material) {
        material.setId(id);
        boolean success = materialService.updateMaterial(material);
        if (success) {
            return Result.success("更新成功");
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'ADMIN')")
    public Result<?> deleteMaterial(@PathVariable Long id) {
        boolean success = materialService.deleteMaterial(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    @GetMapping("/stats")
    public Result<?> getStats() {
        Map<String, Integer> stats = materialService.getMaterialStats();
        return Result.success(stats);
    }
}
