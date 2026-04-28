package com.school.portfolio.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("portfolio")
public class Portfolio {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long studentId;
    
    private String title;
    
    private String description;
    
    private Integer category;
    
    private String academicYear;
    
    private Integer semester;
    
    private Integer status;
    
    private Integer lifecycle;
    
    private Long createUserId;
    
    private Long updateUserId;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    public static class Category {
        public static final int ACADEMIC = 1;
        public static final int MORAL = 2;
        public static final int ART = 3;
        public static final int SPORTS = 4;
        public static final int SOCIAL = 5;
        public static final int OTHER = 6;
    }
    
    public static class Status {
        public static final int DRAFT = 0;
        public static final int SUBMITTED = 1;
        public static final int UNDER_REVIEW = 2;
        public static final int APPROVED = 3;
        public static final int REJECTED = 4;
        public static final int ARCHIVED = 5;
    }
    
    public static class Lifecycle {
        public static final int CREATING = 1;
        public static final int SUBMITTING = 2;
        public static final int REVIEWING = 3;
        public static final int PUBLISHED = 4;
        public static final int ARCHIVED = 5;
    }
}
