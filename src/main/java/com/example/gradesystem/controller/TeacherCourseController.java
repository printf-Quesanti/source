package com.example.gradesystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.gradesystem.common.PageResult;
import com.example.gradesystem.common.Result;
import com.example.gradesystem.entity.*;
import com.example.gradesystem.mapper.*;
import com.example.gradesystem.vo.TeacherCourseVO;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/teacher-courses")
public class TeacherCourseController {

    private final TeacherCourseMapper tcMapper;
    private final UserMapper userMapper;
    private final CourseMapper courseMapper;
    private final SemesterMapper semesterMapper;
    private final ClassMapper classMapper;

    public TeacherCourseController(TeacherCourseMapper tcMapper, UserMapper userMapper,
                                    CourseMapper courseMapper, SemesterMapper semesterMapper,
                                    ClassMapper classMapper) {
        this.tcMapper = tcMapper;
        this.userMapper = userMapper;
        this.courseMapper = courseMapper;
        this.semesterMapper = semesterMapper;
        this.classMapper = classMapper;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN')")
    public Result<PageResult<TeacherCourseVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long semesterId,
            @RequestParam(required = false) Long teacherId) {
        LambdaQueryWrapper<TeacherCourse> wrapper = new LambdaQueryWrapper<>();
        if (semesterId != null) {
            wrapper.eq(TeacherCourse::getSemesterId, semesterId);
        }
        if (teacherId != null) {
            wrapper.eq(TeacherCourse::getTeacherId, teacherId);
        }
        wrapper.orderByDesc(TeacherCourse::getCreateTime);
        Page<TeacherCourse> result = tcMapper.selectPage(new Page<>(page, size), wrapper);

        List<TeacherCourseVO> voList = result.getRecords().stream().map(tc -> {
            TeacherCourseVO vo = new TeacherCourseVO();
            vo.setId(tc.getId());
            vo.setTeacherId(tc.getTeacherId());
            vo.setCourseId(tc.getCourseId());
            vo.setSemesterId(tc.getSemesterId());
            vo.setClassIds(tc.getClassIds());
            vo.setCreateTime(tc.getCreateTime());

            User teacher = userMapper.selectById(tc.getTeacherId());
            if (teacher != null) vo.setTeacherName(teacher.getRealName());

            Course course = courseMapper.selectById(tc.getCourseId());
            if (course != null) {
                vo.setCourseName(course.getCourseName());
                vo.setCourseCode(course.getCourseCode());
                vo.setCredit(course.getCredit());
            }

            Semester semester = semesterMapper.selectById(tc.getSemesterId());
            if (semester != null) vo.setSemesterName(semester.getSemesterName());

            // 解析班级ID列表
            try {
                List<Long> classIdList = com.alibaba.fastjson2.JSON.parseArray(tc.getClassIds(), Long.class);
                if (classIdList != null && !classIdList.isEmpty()) {
                    List<Clazz> classes = classMapper.selectBatchIds(classIdList);
                    vo.setClassNames(classes.stream().map(Clazz::getClassName).collect(Collectors.toList()));
                }
            } catch (Exception e) {
                vo.setClassNames(List.of());
            }
            return vo;
        }).collect(Collectors.toList());

        PageResult<TeacherCourseVO> pageResult = new PageResult<>();
        pageResult.setTotal(result.getTotal());
        pageResult.setPage(result.getCurrent());
        pageResult.setSize(result.getSize());
        pageResult.setRows(voList);
        return Result.ok(pageResult);
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('TEACHER')")
    public Result<?> myCourses() {
        // 需要在Controller中通过SecurityContext获取当前用户ID
        return Result.ok("use /entry endpoint");
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> create(@RequestBody TeacherCourse tc) {
        tcMapper.insert(tc);
        return Result.ok();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> update(@PathVariable Long id, @RequestBody TeacherCourse tc) {
        tc.setId(id);
        tcMapper.updateById(tc);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> delete(@PathVariable Long id) {
        tcMapper.deleteById(id);
        return Result.ok();
    }
}
