package com.example.gradesystem.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_major")
public class Major {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String majorName;
    private String majorCode;
    private Long collegeId;
    private String description;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableLogic
    private Integer deleted;
}
