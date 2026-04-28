package com.school.portfolio.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("portfolio_material")
public class PortfolioMaterial {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long portfolioId;
    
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
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    public static class Status {
        public static final int UPLOADED = 0;
        public static final int PROCESSED = 1;
    }
}
