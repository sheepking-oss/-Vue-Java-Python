package com.school.portfolio.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String username;
    
    private String password;
    
    private String realName;
    
    private String phone;
    
    private String email;
    
    private String avatar;
    
    private Integer role;
    
    private Long classId;
    
    private Long gradeId;
    
    private Integer status;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    public static class Role {
        public static final int ADMIN = 1;
        public static final int TEACHER = 2;
        public static final int STUDENT = 3;
        public static final int PARENT = 4;
        public static final int AUDITOR = 5;
    }
    
    public static class Status {
        public static final int ACTIVE = 1;
        public static final int INACTIVE = 0;
    }
}
