package com.school.portfolio.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.school.portfolio.entity.EvaluationDimension;
import com.school.portfolio.mapper.EvaluationDimensionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EvaluationDimensionService {

    private final EvaluationDimensionMapper dimensionMapper;

    public EvaluationDimension createDimension(EvaluationDimension dimension) {
        dimension.setStatus(1);
        dimension.setDeleted(0);
        dimensionMapper.insert(dimension);
        return dimension;
    }

    public EvaluationDimension getById(Long id) {
        return dimensionMapper.selectById(id);
    }

    public List<EvaluationDimension> getAllDimensions() {
        return dimensionMapper.selectList(
            new LambdaQueryWrapper<EvaluationDimension>()
                .eq(EvaluationDimension::getStatus, 1)
                .orderByAsc(EvaluationDimension::getSort)
        );
    }

    public List<EvaluationDimension> getByLevel(Integer level) {
        return dimensionMapper.selectList(
            new LambdaQueryWrapper<EvaluationDimension>()
                .eq(EvaluationDimension::getLevel, level)
                .eq(EvaluationDimension::getStatus, 1)
                .orderByAsc(EvaluationDimension::getSort)
        );
    }

    public List<EvaluationDimension> getByParentId(Long parentId) {
        return dimensionMapper.selectList(
            new LambdaQueryWrapper<EvaluationDimension>()
                .eq(EvaluationDimension::getParentId, parentId)
                .eq(EvaluationDimension::getStatus, 1)
                .orderByAsc(EvaluationDimension::getSort)
        );
    }

    public boolean updateDimension(EvaluationDimension dimension) {
        return dimensionMapper.updateById(dimension) > 0;
    }

    public boolean deleteDimension(Long id) {
        return dimensionMapper.deleteById(id) > 0;
    }
}
