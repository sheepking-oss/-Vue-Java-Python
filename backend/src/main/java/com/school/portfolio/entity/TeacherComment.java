package com.school.portfolio.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("teacher_comment")
public class TeacherComment {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long portfolioId;
    
    private Long studentId;
    
    private Long teacherId;
    
    private String teacherName;
    
    private String commentType;
    
    private String content;
    
    private String sentiment;
    
    private String keywords;
    
    private String category;
    
    private Integer status;
    
    private Boolean isPublic;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    public static class CommentType {
        public static final String ACADEMIC = "academic";
        public static final String MORAL = "moral";
        public static final String BEHAVIOR = "behavior";
        public static final String OVERALL = "overall";
    }
    
    public static class Status {
        public static final int DRAFT = 0;
        public static final int PUBLISHED = 1;
        public static final int ARCHIVED = 2;
    }
}
