package com.school.portfolio.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("student")
public class Student {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private String studentNo;
    
    private String name;
    
    private Integer gender;
    
    private LocalDate birthday;
    
    private String idCard;
    
    private Long classId;
    
    private Long gradeId;
    
    private String address;
    
    private Long parentId;
    
    private String emergencyContact;
    
    private String emergencyPhone;
    
    private String enrollmentDate;
    
    private Integer status;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    public static class Gender {
        public static final int MALE = 1;
        public static final int FEMALE = 2;
    }
    
    public static class Status {
        public static final int ACTIVE = 1;
        public static final int TRANSFERRED = 2;
        public static final int GRADUATED = 3;
    }
}
