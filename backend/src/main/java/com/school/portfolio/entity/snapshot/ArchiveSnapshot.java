package com.school.portfolio.entity.snapshot;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("archive_snapshot")
public class ArchiveSnapshot {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long originalArchiveId;
    
    private Long studentId;
    
    private String academicYear;
    
    private Integer semester;
    
    private String snapshotVersion;
    
    private String snapshotHash;
    
    private String dataHash;
    
    private Integer isPermanentlyLocked;
    
    private LocalDateTime lockTime;
    
    private String lockedBy;
    
    private Integer portfolioCount;
    
    private Integer materialCount;
    
    private Integer commentCount;
    
    private Integer feedbackCount;
    
    private Integer reviewCount;
    
    private String archiveName;
    
    private String archiveDescription;
    
    private String remark;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    public static class LockStatus {
        public static final int UNLOCKED = 0;
        public static final int LOCKED = 1;
        public static final int PERMANENTLY_LOCKED = 2;
    }
}
