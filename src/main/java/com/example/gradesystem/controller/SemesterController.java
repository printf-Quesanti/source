package com.example.gradesystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.gradesystem.common.Result;
import com.example.gradesystem.entity.Semester;
import com.example.gradesystem.mapper.SemesterMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/semesters")
public class SemesterController {

    private final SemesterMapper semesterMapper;

    public SemesterController(SemesterMapper semesterMapper) {
        this.semesterMapper = semesterMapper;
    }

    @GetMapping
    public Result<?> list() {
        return Result.ok(semesterMapper.selectList(
                new LambdaQueryWrapper<Semester>().orderByDesc(Semester::getSemesterName)));
    }

    @GetMapping("/current")
    public Result<?> current() {
        Semester semester = semesterMapper.selectOne(
                new LambdaQueryWrapper<Semester>().eq(Semester::getIsCurrent, 1));
        return Result.ok(semester);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> create(@RequestBody Semester semester) {
        semesterMapper.insert(semester);
        return Result.ok();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> update(@PathVariable Long id, @RequestBody Semester semester) {
        semester.setId(id);
        // 如果设为当前学期，取消其他学期
        if (semester.getIsCurrent() != null && semester.getIsCurrent() == 1) {
            Semester resetSemester = new Semester();
            resetSemester.setIsCurrent(0);
            semesterMapper.update(resetSemester, new LambdaQueryWrapper<Semester>());
        }
        semesterMapper.updateById(semester);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> delete(@PathVariable Long id) {
        semesterMapper.deleteById(id);
        return Result.ok();
    }
}
