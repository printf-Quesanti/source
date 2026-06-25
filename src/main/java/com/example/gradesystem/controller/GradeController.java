package com.example.gradesystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.gradesystem.common.Result;
import com.example.gradesystem.entity.*;
import com.example.gradesystem.mapper.*;
import com.example.gradesystem.vo.GradeEntryVO;
import com.example.gradesystem.vo.GradeVO;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/grades")
public class GradeController {

    private final GradeMapper gradeMapper;
    private final GradeLogMapper gradeLogMapper;
    private final TeacherCourseMapper tcMapper;
    private final StudentCourseMapper scMapper;
    private final UserMapper userMapper;
    private final CourseMapper courseMapper;
    private final SemesterMapper semesterMapper;
    private final ClassMapper classMapper;

    public GradeController(GradeMapper gradeMapper, GradeLogMapper gradeLogMapper,
                            TeacherCourseMapper tcMapper, StudentCourseMapper scMapper,
                            UserMapper userMapper, CourseMapper courseMapper,
                            SemesterMapper semesterMapper, ClassMapper classMapper) {
        this.gradeMapper = gradeMapper;
        this.gradeLogMapper = gradeLogMapper;
        this.tcMapper = tcMapper;
        this.scMapper = scMapper;
        this.userMapper = userMapper;
        this.courseMapper = courseMapper;
        this.semesterMapper = semesterMapper;
        this.classMapper = classMapper;
    }

    @GetMapping("/entry")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<?> entryList() {
        Long userId = getCurrentUserId();
        List<TeacherCourse> tcList = tcMapper.selectList(
                new LambdaQueryWrapper<TeacherCourse>().eq(TeacherCourse::getTeacherId, userId));
        List<Map<String, Object>> result = new ArrayList<>();
        for (TeacherCourse tc : tcList) {
            Map<String, Object> item = new HashMap<>();
            item.put("teacherCourseId", tc.getId());
            Course course = courseMapper.selectById(tc.getCourseId());
            item.put("courseName", course != null ? course.getCourseName() : "");
            Semester semester = semesterMapper.selectById(tc.getSemesterId());
            item.put("semesterName", semester != null ? semester.getSemesterName() : "");
            // 获取班级名称
            try {
                List<Long> cids = com.alibaba.fastjson2.JSON.parseArray(tc.getClassIds(), Long.class);
                if (cids != null) {
                    List<Clazz> classes = classMapper.selectBatchIds(cids);
                    item.put("classNames", classes.stream().map(Clazz::getClassName).collect(Collectors.joining(", ")));
                }
            } catch (Exception e) {
                item.put("classNames", "");
            }
            // 统计已录入/总人数
            long totalStudents = scMapper.selectCount(
                    new LambdaQueryWrapper<StudentCourse>().eq(StudentCourse::getTeacherCourseId, tc.getId())
                            .eq(StudentCourse::getStatus, "NORMAL"));
            long gradedCount = gradeMapper.selectCount(
                    new LambdaQueryWrapper<Grade>().eq(Grade::getTeacherCourseId, tc.getId()));
            item.put("totalStudents", totalStudents);
            item.put("gradedCount", gradedCount);
            result.add(item);
        }
        return Result.ok(result);
    }

    @GetMapping("/entry/{teacherCourseId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<?> entryDetail(@PathVariable Long teacherCourseId) {
        // 获取选课学生
        List<StudentCourse> scList = scMapper.selectList(
                new LambdaQueryWrapper<StudentCourse>()
                        .eq(StudentCourse::getTeacherCourseId, teacherCourseId)
                        .eq(StudentCourse::getStatus, "NORMAL"));

        List<Long> studentIds = scList.stream().map(StudentCourse::getStudentId).toList();
        List<User> students = studentIds.isEmpty() ? List.of() : userMapper.selectBatchIds(studentIds);

        // 获取已有成绩
        List<Grade> existingGrades = gradeMapper.selectList(
                new LambdaQueryWrapper<Grade>().eq(Grade::getTeacherCourseId, teacherCourseId));
        Map<Long, Grade> gradeMap = existingGrades.stream()
                .collect(Collectors.toMap(Grade::getStudentId, g -> g, (a, b) -> a));

        // 获取班级信息
        Map<Long, String> classMap = new HashMap<>();
        for (User s : students) {
            if (s.getClassId() != null) {
                Clazz clazz = classMapper.selectById(s.getClassId());
                if (clazz != null) classMap.put(s.getId(), clazz.getClassName());
            }
        }

        List<GradeEntryVO> voList = students.stream().map(s -> {
            GradeEntryVO vo = new GradeEntryVO();
            vo.setStudentId(s.getId());
            vo.setStudentName(s.getRealName());
            vo.setStudentNo(s.getUsername());
            vo.setClassName(classMap.getOrDefault(s.getId(), ""));
            Grade g = gradeMap.get(s.getId());
            if (g != null) {
                vo.setGradeId(g.getId());
                vo.setUsualScore(g.getUsualScore());
                vo.setExamScore(g.getExamScore());
                vo.setFinalScore(g.getFinalScore());
            }
            return vo;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        TeacherCourse tc = tcMapper.selectById(teacherCourseId);
        Course course = courseMapper.selectById(tc.getCourseId());
        result.put("courseName", course != null ? course.getCourseName() : "");
        result.put("students", voList);
        return Result.ok(result);
    }

    @PostMapping("/batch")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<?> batchSave(@RequestBody Map<String, Object> body) {
        Long teacherCourseId = Long.valueOf(body.get("teacherCourseId").toString());
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> scores = (List<Map<String, Object>>) body.get("scores");

        for (Map<String, Object> item : scores) {
            Long studentId = Long.valueOf(item.get("studentId").toString());
            BigDecimal usualScore = item.get("usualScore") != null ?
                    new BigDecimal(item.get("usualScore").toString()) : null;
            BigDecimal examScore = item.get("examScore") != null ?
                    new BigDecimal(item.get("examScore").toString()) : null;
            BigDecimal finalScore = item.get("finalScore") != null ?
                    new BigDecimal(item.get("finalScore").toString()) : null;

            // 计算总评（平时30% + 考试70%）
            if (finalScore == null && usualScore != null && examScore != null) {
                finalScore = usualScore.multiply(new BigDecimal("0.3"))
                        .add(examScore.multiply(new BigDecimal("0.7")))
                        .setScale(1, RoundingMode.HALF_UP);
            }
            // 计算绩点
            BigDecimal gpaPoint = calcGpa(finalScore);

            // 查是否已有成绩
            Grade grade = gradeMapper.selectOne(new LambdaQueryWrapper<Grade>()
                    .eq(Grade::getStudentId, studentId)
                    .eq(Grade::getTeacherCourseId, teacherCourseId));

            if (grade != null) {
                grade.setUsualScore(usualScore);
                grade.setExamScore(examScore);
                grade.setFinalScore(finalScore);
                grade.setGpaPoint(gpaPoint);
                grade.setUpdateTime(LocalDateTime.now());
                gradeMapper.updateById(grade);
            } else {
                grade = new Grade();
                grade.setStudentId(studentId);
                grade.setTeacherCourseId(teacherCourseId);
                grade.setUsualScore(usualScore);
                grade.setExamScore(examScore);
                grade.setFinalScore(finalScore);
                grade.setGpaPoint(gpaPoint);
                grade.setGradeStatus("NORMAL");
                gradeMapper.insert(grade);
            }
        }
        return Result.ok("保存成功");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<?> updateGrade(@PathVariable Long id, @RequestBody Grade grade) {
        Long userId = getCurrentUserId();
        Grade oldGrade = gradeMapper.selectById(id);
        if (oldGrade == null) {
            return Result.error("成绩不存在");
        }
        // 记录修改日志
        if (oldGrade.getFinalScore() != null) {
            GradeLog log = new GradeLog();
            log.setGradeId(id);
            log.setOldScore(oldGrade.getFinalScore());
            log.setNewScore(grade.getFinalScore());
            log.setOperatorId(userId);
            log.setReason(grade.getRemarks());
            gradeLogMapper.insert(log);
        }
        if (grade.getFinalScore() != null) {
            grade.setGpaPoint(calcGpa(grade.getFinalScore()));
        }
        grade.setId(id);
        grade.setUpdateTime(LocalDateTime.now());
        gradeMapper.updateById(grade);
        return Result.ok();
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<?> myGrades() {
        Long userId = getCurrentUserId();
        List<Grade> grades = gradeMapper.selectList(
                new LambdaQueryWrapper<Grade>().eq(Grade::getStudentId, userId));

        List<GradeVO> voList = new ArrayList<>();
        for (Grade g : grades) {
            GradeVO vo = buildGradeVO(g);
            voList.add(vo);
        }
        return Result.ok(voList);
    }

    @GetMapping("/transcript")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<?> transcript() {
        Long userId = getCurrentUserId();
        List<Grade> grades = gradeMapper.selectList(
                new LambdaQueryWrapper<Grade>().eq(Grade::getStudentId, userId));

        // 按学期分组
        Map<Long, List<GradeVO>> semesterMap = new LinkedHashMap<>();
        Map<Long, String> semesterNames = new LinkedHashMap<>();

        for (Grade g : grades) {
            TeacherCourse tc = tcMapper.selectById(g.getTeacherCourseId());
            if (tc == null) continue;
            Long semId = tc.getSemesterId();
            Semester sem = semesterMapper.selectById(semId);
            if (sem != null) {
                semesterNames.putIfAbsent(semId, sem.getSemesterName());
            }
            GradeVO vo = buildGradeVO(g);
            semesterMap.computeIfAbsent(semId, k -> new ArrayList<>()).add(vo);
        }

        // 计算总GPA
        BigDecimal totalCredits = BigDecimal.ZERO;
        BigDecimal totalGradePoints = BigDecimal.ZERO;
        for (List<GradeVO> vos : semesterMap.values()) {
            for (GradeVO vo : vos) {
                if (vo.getCredit() != null && vo.getFinalScore() != null) {
                    totalCredits = totalCredits.add(vo.getCredit());
                    totalGradePoints = totalGradePoints.add(
                            vo.getCredit().multiply(vo.getGpaPoint() != null ? vo.getGpaPoint() : BigDecimal.ZERO));
                }
            }
        }

        List<Map<String, Object>> semesterList = new ArrayList<>();
        BigDecimal overallGpa = totalCredits.compareTo(BigDecimal.ZERO) > 0 ?
                totalGradePoints.divide(totalCredits, 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;

        for (Map.Entry<Long, List<GradeVO>> entry : semesterMap.entrySet()) {
            Map<String, Object> semData = new HashMap<>();
            semData.put("semesterName", semesterNames.get(entry.getKey()));
            semData.put("grades", entry.getValue());

            // 计算学期GPA
            BigDecimal semCredits = BigDecimal.ZERO;
            BigDecimal semPoints = BigDecimal.ZERO;
            for (GradeVO vo : entry.getValue()) {
                if (vo.getCredit() != null && vo.getFinalScore() != null) {
                    semCredits = semCredits.add(vo.getCredit());
                    semPoints = semPoints.add(vo.getCredit().multiply(
                            vo.getGpaPoint() != null ? vo.getGpaPoint() : BigDecimal.ZERO));
                }
            }
            BigDecimal semGpa = semCredits.compareTo(BigDecimal.ZERO) > 0 ?
                    semPoints.divide(semCredits, 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            semData.put("semesterGpa", semGpa);
            semData.put("totalCredits", semCredits);
            semesterList.add(semData);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("semesters", semesterList);
        result.put("overallGpa", overallGpa);
        result.put("totalCredits", totalCredits);
        return Result.ok(result);
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<?> statistics(@RequestParam Long teacherCourseId) {
        List<Grade> grades = gradeMapper.selectList(
                new LambdaQueryWrapper<Grade>().eq(Grade::getTeacherCourseId, teacherCourseId));

        int total = grades.size();
        long excellent = grades.stream().filter(g -> g.getFinalScore() != null && g.getFinalScore().compareTo(new BigDecimal("90")) >= 0).count();
        long good = grades.stream().filter(g -> g.getFinalScore() != null && g.getFinalScore().compareTo(new BigDecimal("80")) >= 0 && g.getFinalScore().compareTo(new BigDecimal("90")) < 0).count();
        long medium = grades.stream().filter(g -> g.getFinalScore() != null && g.getFinalScore().compareTo(new BigDecimal("70")) >= 0 && g.getFinalScore().compareTo(new BigDecimal("80")) < 0).count();
        long pass = grades.stream().filter(g -> g.getFinalScore() != null && g.getFinalScore().compareTo(new BigDecimal("60")) >= 0 && g.getFinalScore().compareTo(new BigDecimal("70")) < 0).count();
        long fail = grades.stream().filter(g -> g.getFinalScore() != null && g.getFinalScore().compareTo(new BigDecimal("60")) < 0).count();

        // 分数段分布
        Map<String, Long> distribution = new LinkedHashMap<>();
        distribution.put("90-100", excellent);
        distribution.put("80-89", good);
        distribution.put("70-79", medium);
        distribution.put("60-69", pass);
        distribution.put("0-59", fail);

        BigDecimal avgScore = BigDecimal.ZERO;
        if (total > 0) {
            avgScore = grades.stream()
                    .filter(g -> g.getFinalScore() != null)
                    .map(Grade::getFinalScore)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(new BigDecimal(total), 2, RoundingMode.HALF_UP);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("avgScore", avgScore);
        result.put("passRate", total > 0 ? ((total - fail) * 100.0 / total) : 0);
        result.put("distribution", distribution);
        return Result.ok(result);
    }

    private GradeVO buildGradeVO(Grade g) {
        GradeVO vo = new GradeVO();
        vo.setId(g.getId());
        vo.setUsualScore(g.getUsualScore());
        vo.setExamScore(g.getExamScore());
        vo.setFinalScore(g.getFinalScore());
        vo.setGpaPoint(g.getGpaPoint());
        vo.setGradeStatus(g.getGradeStatus());

        TeacherCourse tc = tcMapper.selectById(g.getTeacherCourseId());
        if (tc != null) {
            Course course = courseMapper.selectById(tc.getCourseId());
            if (course != null) {
                vo.setCourseName(course.getCourseName());
                vo.setCourseCode(course.getCourseCode());
                vo.setCredit(course.getCredit());
                vo.setCourseType(course.getCourseType());
            }
            Semester semester = semesterMapper.selectById(tc.getSemesterId());
            if (semester != null) vo.setSemesterName(semester.getSemesterName());
        }
        return vo;
    }

    private BigDecimal calcGpa(BigDecimal score) {
        if (score == null) return BigDecimal.ZERO;
        double s = score.doubleValue();
        if (s >= 95) return new BigDecimal("4.0");
        if (s >= 90) return new BigDecimal("3.7");
        if (s >= 85) return new BigDecimal("3.3");
        if (s >= 80) return new BigDecimal("3.0");
        if (s >= 75) return new BigDecimal("2.7");
        if (s >= 70) return new BigDecimal("2.3");
        if (s >= 65) return new BigDecimal("2.0");
        if (s >= 60) return new BigDecimal("1.0");
        return BigDecimal.ZERO;
    }

    private Long getCurrentUserId() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        return user != null ? user.getId() : null;
    }
}
