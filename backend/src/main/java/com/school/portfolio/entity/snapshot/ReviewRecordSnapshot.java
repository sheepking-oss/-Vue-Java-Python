package com.school.portfolio.entity.snapshot;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("review_record_snapshot")
public class ReviewRecordSnapshot {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long archiveSnapshotId;
    
    private Long originalReviewId;
    
    private Long portfolioSnapshotId;
    
    private Long archiveId;
    
    private Long portfolioId;
    
    private Long reviewerId;
    
    private String reviewerName;
    
    private Integer reviewLevel;
    
    private Integer reviewResult;
    
    private String reviewComment;
    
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
