package com.example.gradesystem.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TeacherCourseVO {
    private Long id;
    private Long teacherId;
    private String teacherName;
    private Long courseId;
    private String courseName;
    private String courseCode;
    private BigDecimal credit;
    private Long semesterId;
    private String semesterName;
    private String classIds;
    private List<String> classNames;
    private LocalDateTime createTime;
}
