package com.example.gradesystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.gradesystem.common.PageResult;
import com.example.gradesystem.common.Result;
import com.example.gradesystem.entity.Major;
import com.example.gradesystem.mapper.MajorMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/majors")
@PreAuthorize("hasRole('ADMIN')")
public class MajorController {

    private final MajorMapper majorMapper;

    public MajorController(MajorMapper majorMapper) {
        this.majorMapper = majorMapper;
    }

    @GetMapping
    public Result<PageResult<Major>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<Major> wrapper = new LambdaQueryWrapper<>();
        if (collegeId != null) {
            wrapper.eq(Major::getCollegeId, collegeId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Major::getMajorName, keyword)
                    .or().like(Major::getMajorCode, keyword));
        }
        wrapper.orderByAsc(Major::getCollegeId, Major::getCreateTime);
        Page<Major> result = majorMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(result));
    }

    @GetMapping("/all")
    public Result<?> all(@RequestParam(required = false) Long collegeId) {
        LambdaQueryWrapper<Major> wrapper = new LambdaQueryWrapper<>();
        if (collegeId != null) {
            wrapper.eq(Major::getCollegeId, collegeId);
        }
        wrapper.orderByAsc(Major::getMajorCode);
        return Result.ok(majorMapper.selectList(wrapper));
    }

    @PostMapping
    public Result<?> create(@RequestBody Major major) {
        majorMapper.insert(major);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Major major) {
        major.setId(id);
        majorMapper.updateById(major);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        majorMapper.deleteById(id);
        return Result.ok();
    }
}
