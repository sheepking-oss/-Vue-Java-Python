package com.school.portfolio.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("parent_feedback")
public class ParentFeedback {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long portfolioId;
    
    private Long studentId;
    
    private Long parentId;
    
    private String parentName;
    
    private String feedbackType;
    
    private String content;
    
    private String sentiment;
    
    private String keywords;
    
    private Long replyTeacherId;
    
    private String replyContent;
    
    private LocalDateTime replyTime;
    
    private Integer status;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    public static class FeedbackType {
        public static final String COMMENT = "comment";
        public static final String QUESTION = "question";
        public static final String SUGGESTION = "suggestion";
        public static final String ACKNOWLEDGMENT = "acknowledgment";
    }
    
    public static class Status {
        public static final int SUBMITTED = 0;
        public static final int REPLIED = 1;
        public static final int RESOLVED = 2;
    }
}
