package com.school.portfolio.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("evaluation_dimension")
public class EvaluationDimension {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private String code;
    
    private String description;
    
    private Long parentId;
    
    private Integer level;
    
    private Integer sort;
    
    private Integer weight;
    
    private String indicators;
    
    private Integer status;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    public static class Level {
        public static final int CATEGORY = 1;
        public static final int DIMENSION = 2;
        public static final int INDICATOR = 3;
    }
    
    public static class DimensionCategory {
        public static final String MORAL = "moral";
        public static final String INTELLECTUAL = "intellectual";
        public static final String PHYSICAL = "physical";
        public static final String AESTHETIC = "aesthetic";
        public static final String LABOR = "labor";
    }
}
