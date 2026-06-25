package com.example.gradesystem.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_class")
public class Clazz {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String className;
    private String classCode;
    private Long majorId;
    private Integer gradeYear;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableLogic
    private Integer deleted;
}
