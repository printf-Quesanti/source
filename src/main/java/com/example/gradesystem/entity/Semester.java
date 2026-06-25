package com.example.gradesystem.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("sys_semester")
public class Semester {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String semesterName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer isCurrent;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableLogic
    private Integer deleted;
}
