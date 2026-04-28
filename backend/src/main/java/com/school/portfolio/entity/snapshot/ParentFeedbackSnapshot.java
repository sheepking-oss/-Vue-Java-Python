package com.school.portfolio.entity.snapshot;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("parent_feedback_snapshot")
public class ParentFeedbackSnapshot {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long archiveSnapshotId;
    
    private Long originalFeedbackId;
    
    private Long archiveId;
    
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
    
    private String snapshotVersion;
    
    private String snapshotHash;
    
    private String originalDataHash;
    
    private Integer isPermanentlyLocked;
    
    private LocalDateTime lockTime;
    
    private String originalDataJson;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime snapshotTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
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
