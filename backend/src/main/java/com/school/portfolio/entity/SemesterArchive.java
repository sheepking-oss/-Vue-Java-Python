package com.school.portfolio.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("semester_archive")
public class SemesterArchive {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long studentId;
    
    private String academicYear;
    
    private Integer semester;
    
    private String archiveName;
    
    private String archiveDescription;
    
    private Integer portfolioCount;
    
    private Integer materialCount;
    
    private Integer commentCount;
    
    private Integer feedbackCount;
    
    private String archivePath;
    
    private Long createUserId;
    
    private Integer status;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    public static class Status {
        public static final int ARCHIVING = 0;
        public static final int COMPLETED = 1;
        public static final int LOCKED = 2;
    }
}
