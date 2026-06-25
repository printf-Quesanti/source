package com.example.gradesystem.service;

import com.example.gradesystem.dto.LoginDTO;
import com.example.gradesystem.vo.UserVO;

public interface AuthService {
    UserVO login(LoginDTO dto);
    UserVO getUserInfo(String token);
}
