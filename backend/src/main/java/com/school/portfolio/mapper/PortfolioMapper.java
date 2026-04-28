package com.school.portfolio.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.school.portfolio.entity.Portfolio;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PortfolioMapper extends BaseMapper<Portfolio> {
}
