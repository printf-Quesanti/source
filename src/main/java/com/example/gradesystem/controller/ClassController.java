package com.example.gradesystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.gradesystem.common.PageResult;
import com.example.gradesystem.common.Result;
import com.example.gradesystem.entity.Clazz;
import com.example.gradesystem.mapper.ClassMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/classes")
@PreAuthorize("hasRole('ADMIN')")
public class ClassController {

    private final ClassMapper classMapper;

    public ClassController(ClassMapper classMapper) {
        this.classMapper = classMapper;
    }

    @GetMapping
    public Result<PageResult<Clazz>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long majorId,
            @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<Clazz> wrapper = new LambdaQueryWrapper<>();
        if (majorId != null) {
            wrapper.eq(Clazz::getMajorId, majorId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Clazz::getClassName, keyword)
                   .or().like(Clazz::getClassCode, keyword);
        }
        wrapper.orderByDesc(Clazz::getGradeYear).orderByAsc(Clazz::getClassName);
        Page<Clazz> result = classMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(result));
    }

    @GetMapping("/all")
    public Result<?> all(@RequestParam(required = false) Long majorId) {
        LambdaQueryWrapper<Clazz> wrapper = new LambdaQueryWrapper<>();
        if (majorId != null) {
            wrapper.eq(Clazz::getMajorId, majorId);
        }
        wrapper.orderByAsc(Clazz::getClassName);
        return Result.ok(classMapper.selectList(wrapper));
    }

    @PostMapping
    public Result<?> create(@RequestBody Clazz clazz) {
        classMapper.insert(clazz);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Clazz clazz) {
        clazz.setId(id);
        classMapper.updateById(clazz);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        classMapper.deleteById(id);
        return Result.ok();
    }
}
