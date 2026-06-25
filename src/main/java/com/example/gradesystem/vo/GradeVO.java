package com.example.gradesystem.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class GradeVO {
    private Long id;
    private String courseName;
    private String courseCode;
    private BigDecimal credit;
    private String courseType;
    private String semesterName;
    private BigDecimal usualScore;
    private BigDecimal examScore;
    private BigDecimal finalScore;
    private BigDecimal gpaPoint;
    private String gradeStatus;
}
