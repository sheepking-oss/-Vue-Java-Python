package com.school.portfolio.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("student_evaluation")
public class StudentEvaluation {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long studentId;
    
    private Long dimensionId;
    
    private String dimensionCode;
    
    private String dimensionName;
    
    private BigDecimal score;
    
    private BigDecimal maxScore;
    
    private String grade;
    
    private String comment;
    
    private String academicYear;
    
    private Integer semester;
    
    private Long evaluatorId;
    
    private String evaluatorName;
    
    private Integer status;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    public static class Status {
        public static final int DRAFT = 0;
        public static final int SUBMITTED = 1;
        public static final int PUBLISHED = 2;
        public static final int ARCHIVED = 3;
    }
}
