package com.example.gradesystem.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class GradeEntryVO {
    private Long studentId;
    private String studentName;
    private String studentNo;
    private String className;
    private Long gradeId;
    private BigDecimal usualScore;
    private BigDecimal examScore;
    private BigDecimal finalScore;
}
