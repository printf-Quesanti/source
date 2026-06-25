package com.example.gradesystem.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_college")
public class College {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String collegeName;
    private String collegeCode;
    private String description;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableLogic
    private Integer deleted;
}
