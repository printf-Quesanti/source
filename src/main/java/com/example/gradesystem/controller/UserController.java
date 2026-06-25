package com.example.gradesystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.gradesystem.common.PageResult;
import com.example.gradesystem.common.Result;
import com.example.gradesystem.entity.User;
import com.example.gradesystem.enums.RoleEnum;
import com.example.gradesystem.mapper.UserMapper;
import com.example.gradesystem.vo.UserVO;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public Result<PageResult<User>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(role)) {
            wrapper.eq(User::getRole, role);
        }
        if (collegeId != null) {
            wrapper.eq(User::getCollegeId, collegeId);
        }
        if (classId != null) {
            wrapper.eq(User::getClassId, classId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getRealName, keyword)
                    .or().like(User::getPhone, keyword));
        }
        wrapper.orderByDesc(User::getCreateTime);
        Page<User> result = userMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(result));
    }

    @GetMapping("/teachers")
    public Result<?> teachers() {
        return Result.ok(userMapper.selectList(
                new LambdaQueryWrapper<User>().eq(User::getRole, RoleEnum.TEACHER.getCode())
                        .eq(User::getStatus, 1)));
    }

    @PostMapping
    public Result<?> create(@RequestBody User user) {
        // 检查用户名唯一性
        if (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, user.getUsername())) > 0) {
            return Result.error("用户名已存在");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword() != null ? user.getPassword() : "123456"));
        user.setStatus(user.getStatus() != null ? user.getStatus() : 1);
        userMapper.insert(user);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        user.setPassword(null); // 不修改密码
        userMapper.updateById(user);
        return Result.ok();
    }

    @PutMapping("/{id}/reset-pwd")
    public Result<?> resetPwd(@PathVariable Long id, @RequestBody Map<String, String> body) {
        User user = new User();
        user.setId(id);
        String pwd = body.getOrDefault("password", "123456");
        user.setPassword(passwordEncoder.encode(pwd));
        userMapper.updateById(user);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        userMapper.deleteById(id);
        return Result.ok();
    }
}
