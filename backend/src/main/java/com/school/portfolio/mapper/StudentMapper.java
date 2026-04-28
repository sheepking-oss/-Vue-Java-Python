package com.school.portfolio.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.school.portfolio.entity.Student;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StudentMapper extends BaseMapper<Student> {
}
