package com.example.gradesystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.gradesystem.common.PageResult;
import com.example.gradesystem.common.Result;
import com.example.gradesystem.entity.Course;
import com.example.gradesystem.mapper.CourseMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseMapper courseMapper;

    public CourseController(CourseMapper courseMapper) {
        this.courseMapper = courseMapper;
    }

    @GetMapping
    public Result<PageResult<Course>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) String courseType,
            @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        if (collegeId != null) {
            wrapper.eq(Course::getCollegeId, collegeId);
        }
        if (StringUtils.hasText(courseType)) {
            wrapper.eq(Course::getCourseType, courseType);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Course::getCourseName, keyword)
                    .or().like(Course::getCourseCode, keyword));
        }
        wrapper.orderByAsc(Course::getCourseCode);
        Page<Course> result = courseMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(result));
    }

    @GetMapping("/all")
    public Result<?> all() {
        return Result.ok(courseMapper.selectList(
                new LambdaQueryWrapper<Course>().orderByAsc(Course::getCourseCode)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> create(@RequestBody Course course) {
        courseMapper.insert(course);
        return Result.ok();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> update(@PathVariable Long id, @RequestBody Course course) {
        course.setId(id);
        courseMapper.updateById(course);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> delete(@PathVariable Long id) {
        courseMapper.deleteById(id);
        return Result.ok();
    }
}
