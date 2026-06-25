package com.example.gradesystem.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class StudentCourseVO {
    private Long studentCourseId;
    private Long teacherCourseId;
    private Long courseId;
    private String courseName;
    private String courseCode;
    private BigDecimal credit;
    private Integer hours;
    private String courseType;
    private Long teacherId;
    private String teacherName;
    private String semesterName;
    private Boolean selected;
}
