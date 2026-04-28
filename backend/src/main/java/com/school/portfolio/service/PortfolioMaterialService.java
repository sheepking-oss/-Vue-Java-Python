package com.school.portfolio.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.portfolio.entity.PortfolioMaterial;
import com.school.portfolio.mapper.PortfolioMaterialMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PortfolioMaterialService {

    private final PortfolioMaterialMapper materialMapper;
    private final RestTemplate restTemplate;

    public PortfolioMaterial createMaterial(PortfolioMaterial material) {
        material.setStatus(PortfolioMaterial.Status.UPLOADED);
        material.setDeleted(0);
        materialMapper.insert(material);
        return material;
    }

    public PortfolioMaterial getById(Long id) {
        return materialMapper.selectById(id);
    }

    public List<PortfolioMaterial> getByPortfolioId(Long portfolioId) {
        return materialMapper.selectList(
            new LambdaQueryWrapper<PortfolioMaterial>()
                .eq(PortfolioMaterial::getPortfolioId, portfolioId)
                .orderByAsc(PortfolioMaterial::getCreateTime)
        );
    }

    public Page<PortfolioMaterial> getMaterialPage(int page, int size, Long portfolioId) {
        Page<PortfolioMaterial> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<PortfolioMaterial> wrapper = new LambdaQueryWrapper<>();
        if (portfolioId != null) {
            wrapper.eq(PortfolioMaterial::getPortfolioId, portfolioId);
        }
        wrapper.orderByDesc(PortfolioMaterial::getCreateTime);
        return materialMapper.selectPage(pageParam, wrapper);
    }

    public boolean updateMaterial(PortfolioMaterial material) {
        return materialMapper.updateById(material) > 0;
    }

    public boolean deleteMaterial(Long id) {
        return materialMapper.deleteById(id) > 0;
    }

    public PortfolioMaterial processTextWithPython(Long materialId) {
        PortfolioMaterial material = materialMapper.selectById(materialId);
        if (material == null || material.getTextContent() == null) {
            return null;
        }

        try {
            Map<String, Object> request = new HashMap<>();
            request.put("text", material.getTextContent());

            String pythonUrl = "http://localhost:5000/api/nlp/classify";
            @SuppressWarnings("unchecked")
            Map<String, Object> result = restTemplate.postForObject(pythonUrl, request, Map.class);

            if (result != null) {
                if (result.containsKey("category")) {
                    material.setCategoryPrediction((String) result.get("category"));
                }
                if (result.containsKey("keywords")) {
                    Object keywords = result.get("keywords");
                    if (keywords instanceof List) {
                        material.setKeywords(String.join(",", (List<String>) keywords));
                    } else if (keywords instanceof String) {
                        material.setKeywords((String) keywords);
                    }
                }
                material.setStatus(PortfolioMaterial.Status.PROCESSED);
                materialMapper.updateById(material);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return material;
    }

    public Map<String, Integer> getMaterialStats() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("total", materialMapper.selectCount(null).intValue());
        stats.put("processed", materialMapper.selectCount(
            new LambdaQueryWrapper<PortfolioMaterial>().eq(PortfolioMaterial::getStatus, PortfolioMaterial.Status.PROCESSED)
        ).intValue());
        return stats;
    }
}
