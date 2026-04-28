package com.school.portfolio.entity.snapshot;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("portfolio_material_snapshot")
public class PortfolioMaterialSnapshot {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long archiveSnapshotId;
    
    private Long originalMaterialId;
    
    private Long portfolioSnapshotId;
    
    private Long archiveId;
    
    private String materialName;
    
    private String materialType;
    
    private String fileUrl;
    
    private String fileSize;
    
    private String description;
    
    private Integer status;
    
    private String textContent;
    
    private String categoryPrediction;
    
    private String keywords;
    
    private Long uploadUserId;
    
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
    
    public static class Status {
        public static final int UPLOADED = 0;
        public static final int PROCESSED = 1;
    }
}
