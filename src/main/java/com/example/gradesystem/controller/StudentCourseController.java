package com.example.gradesystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.gradesystem.common.Result;
import com.example.gradesystem.entity.*;
import com.example.gradesystem.mapper.*;
import com.example.gradesystem.vo.StudentCourseVO;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/student-courses")
public class StudentCourseController {

    private final StudentCourseMapper scMapper;
    private final TeacherCourseMapper tcMapper;
    private final UserMapper userMapper;
    private final CourseMapper courseMapper;
    private final SemesterMapper semesterMapper;
    private final ClassMapper classMapper;

    public StudentCourseController(StudentCourseMapper scMapper, TeacherCourseMapper tcMapper,
                                    UserMapper userMapper, CourseMapper courseMapper,
                                    SemesterMapper semesterMapper, ClassMapper classMapper) {
        this.scMapper = scMapper;
        this.tcMapper = tcMapper;
        this.userMapper = userMapper;
        this.courseMapper = courseMapper;
        this.semesterMapper = semesterMapper;
        this.classMapper = classMapper;
    }

    @GetMapping("/available")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<?> available() {
        Long userId = getCurrentUserId();
        User student = userMapper.selectById(userId);
        if (student == null || student.getClassId() == null) {
            return Result.ok(List.of());
        }

        // 获取当前学期
        Semester currentSemester = semesterMapper.selectOne(
                new LambdaQueryWrapper<Semester>().eq(Semester::getIsCurrent, 1));
        if (currentSemester == null) {
            return Result.ok(List.of());
        }

        // 获取该学期的所有授课安排
        List<TeacherCourse> allTC = tcMapper.selectList(
                new LambdaQueryWrapper<TeacherCourse>()
                        .eq(TeacherCourse::getSemesterId, currentSemester.getId()));

        // 过滤：只显示该学生班级所在的课程
        List<TeacherCourse> availableTC = allTC.stream()
                .filter(tc -> classIdsContains(tc.getClassIds(), student.getClassId()))
                .collect(Collectors.toList());

        // 获取学生已选课程
        List<StudentCourse> mySelections = scMapper.selectList(
                new LambdaQueryWrapper<StudentCourse>()
                        .eq(StudentCourse::getStudentId, userId)
                        .eq(StudentCourse::getStatus, "NORMAL"));
        List<Long> selectedTcIds = mySelections.stream()
                .map(StudentCourse::getTeacherCourseId).toList();

        // 构建VO
        List<StudentCourseVO> voList = new ArrayList<>();
        for (TeacherCourse tc : availableTC) {
            StudentCourseVO vo = new StudentCourseVO();
            vo.setTeacherCourseId(tc.getId());
            vo.setCourseId(tc.getCourseId());
            vo.setTeacherId(tc.getTeacherId());

            Course course = courseMapper.selectById(tc.getCourseId());
            if (course != null) {
                vo.setCourseName(course.getCourseName());
                vo.setCourseCode(course.getCourseCode());
                vo.setCredit(course.getCredit());
                vo.setCourseType(course.getCourseType());
                vo.setHours(course.getHours());
            }

            User teacher = userMapper.selectById(tc.getTeacherId());
            if (teacher != null) vo.setTeacherName(teacher.getRealName());

            vo.setSemesterName(currentSemester.getSemesterName());
            vo.setSelected(selectedTcIds.contains(tc.getId()));

            if (selectedTcIds.contains(tc.getId())) {
                StudentCourse sc = mySelections.stream()
                        .filter(s -> s.getTeacherCourseId().equals(tc.getId()))
                        .findFirst().orElse(null);
                if (sc != null) vo.setStudentCourseId(sc.getId());
            }
            voList.add(vo);
        }
        return Result.ok(voList);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<?> myCourses() {
        Long userId = getCurrentUserId();
        List<StudentCourse> selections = scMapper.selectList(
                new LambdaQueryWrapper<StudentCourse>()
                        .eq(StudentCourse::getStudentId, userId)
                        .eq(StudentCourse::getStatus, "NORMAL"));

        List<StudentCourseVO> voList = new ArrayList<>();
        for (StudentCourse sc : selections) {
            TeacherCourse tc = tcMapper.selectById(sc.getTeacherCourseId());
            if (tc == null) continue;
            StudentCourseVO vo = new StudentCourseVO();
            vo.setStudentCourseId(sc.getId());
            vo.setTeacherCourseId(tc.getId());
            vo.setCourseId(tc.getCourseId());
            vo.setTeacherId(tc.getTeacherId());

            Course course = courseMapper.selectById(tc.getCourseId());
            if (course != null) {
                vo.setCourseName(course.getCourseName());
                vo.setCourseCode(course.getCourseCode());
                vo.setCredit(course.getCredit());
                vo.setCourseType(course.getCourseType());
            }
            User teacher = userMapper.selectById(tc.getTeacherId());
            if (teacher != null) vo.setTeacherName(teacher.getRealName());

            Semester semester = semesterMapper.selectById(tc.getSemesterId());
            if (semester != null) vo.setSemesterName(semester.getSemesterName());

            vo.setSelected(true);
            voList.add(vo);
        }
        return Result.ok(voList);
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public Result<?> select(@RequestBody StudentCourse sc) {
        Long userId = getCurrentUserId();
        // 检查是否已选
        long count = scMapper.selectCount(new LambdaQueryWrapper<StudentCourse>()
                .eq(StudentCourse::getStudentId, userId)
                .eq(StudentCourse::getTeacherCourseId, sc.getTeacherCourseId())
                .eq(StudentCourse::getStatus, "NORMAL"));
        if (count > 0) {
            return Result.error("已选此课程");
        }
        sc.setStudentId(userId);
        sc.setStatus("NORMAL");
        scMapper.insert(sc);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<?> drop(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        StudentCourse sc = scMapper.selectById(id);
        if (sc == null || !sc.getStudentId().equals(userId)) {
            return Result.error("无权操作");
        }
        sc.setStatus("DROPPED");
        scMapper.updateById(sc);
        return Result.ok();
    }

    private boolean classIdsContains(String classIds, Long classId) {
        try {
            List<Long> ids = com.alibaba.fastjson2.JSON.parseArray(classIds, Long.class);
            return ids != null && ids.contains(classId);
        } catch (Exception e) {
            return false;
        }
    }

    private Long getCurrentUserId() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        return user != null ? user.getId() : null;
    }
}
