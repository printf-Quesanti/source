package com.example.gradesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.gradesystem.config.JwtUtil;
import com.example.gradesystem.dto.LoginDTO;
import com.example.gradesystem.entity.*;
import com.example.gradesystem.mapper.*;
import com.example.gradesystem.service.AuthService;
import com.example.gradesystem.vo.UserVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final ClassMapper classMapper;
    private final MajorMapper majorMapper;
    private final CollegeMapper collegeMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(UserMapper userMapper, ClassMapper classMapper,
                           MajorMapper majorMapper, CollegeMapper collegeMapper,
                           PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.classMapper = classMapper;
        this.majorMapper = majorMapper;
        this.collegeMapper = collegeMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public UserVO login(LoginDTO dto) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        UserVO vo = buildUserVO(user);
        vo.setToken(token);
        return vo;
    }

    @Override
    public UserVO getUserInfo(String token) {
        Long userId = jwtUtil.getUserId(token);
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return buildUserVO(user);
    }

    private UserVO buildUserVO(User user) {
        UserVO.UserVOBuilder builder = UserVO.builder()
                .id(user.getId()).username(user.getUsername())
                .realName(user.getRealName()).role(user.getRole())
                .phone(user.getPhone()).email(user.getEmail())
                .status(user.getStatus()).classId(user.getClassId())
                .collegeId(user.getCollegeId());

        if (user.getClassId() != null) {
            Clazz clazz = classMapper.selectById(user.getClassId());
            if (clazz != null) {
                builder.className(clazz.getClassName());
                Major major = majorMapper.selectById(clazz.getMajorId());
                if (major != null) {
                    builder.majorId(major.getId()).majorName(major.getMajorName());
                    College college = collegeMapper.selectById(major.getCollegeId());
                    if (college != null) {
                        builder.collegeId(college.getId()).collegeName(college.getCollegeName());
                    }
                }
            }
        }
        if (user.getCollegeId() != null && builder.build().getCollegeName() == null) {
            College college = collegeMapper.selectById(user.getCollegeId());
            if (college != null) {
                builder.collegeName(college.getCollegeName());
            }
        }
        return builder.build();
    }
}
