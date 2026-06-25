package com.example.gradesystem.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sys_grade_log")
public class GradeLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long gradeId;
    private BigDecimal oldScore;
    private BigDecimal newScore;
    private Long operatorId;
    private String reason;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
