package com.school.portfolio.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("review_record")
public class ReviewRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long portfolioId;
    
    private Long reviewerId;
    
    private String reviewerName;
    
    private Integer reviewLevel;
    
    private Integer reviewResult;
    
    private String reviewComment;
    
    private Integer status;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    public static class ReviewLevel {
        public static final int FIRST = 1;
        public static final int SECOND = 2;
        public static final int FINAL = 3;
    }
    
    public static class ReviewResult {
        public static final int PENDING = 0;
        public static final int APPROVED = 1;
        public static final int REJECTED = 2;
        public static final int NEED_MODIFY = 3;
    }
    
    public static class Status {
        public static final int PENDING = 0;
        public static final int COMPLETED = 1;
    }
}
