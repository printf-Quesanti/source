package com.example.gradesystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.gradesystem.common.PageResult;
import com.example.gradesystem.common.Result;
import com.example.gradesystem.entity.College;
import com.example.gradesystem.mapper.CollegeMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/colleges")
@PreAuthorize("hasRole('ADMIN')")
public class CollegeController {

    private final CollegeMapper collegeMapper;

    public CollegeController(CollegeMapper collegeMapper) {
        this.collegeMapper = collegeMapper;
    }

    @GetMapping
    public Result<PageResult<College>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<College> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(College::getCollegeName, keyword)
                   .or().like(College::getCollegeCode, keyword);
        }
        wrapper.orderByAsc(College::getCreateTime);
        Page<College> result = collegeMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(result));
    }

    @GetMapping("/all")
    public Result<?> all() {
        return Result.ok(collegeMapper.selectList(
                new LambdaQueryWrapper<College>().orderByAsc(College::getCollegeCode)));
    }

    @PostMapping
    public Result<?> create(@RequestBody College college) {
        collegeMapper.insert(college);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody College college) {
        college.setId(id);
        collegeMapper.updateById(college);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        collegeMapper.deleteById(id);
        return Result.ok();
    }
}
