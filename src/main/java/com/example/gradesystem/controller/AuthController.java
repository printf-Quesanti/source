package com.example.gradesystem.controller;

import com.example.gradesystem.common.Result;
import com.example.gradesystem.dto.LoginDTO;
import com.example.gradesystem.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody LoginDTO dto) {
        return Result.ok(authService.login(dto));
    }

    @PostMapping("/logout")
    public Result<?> logout() {
        return Result.ok();
    }

    @GetMapping("/userinfo")
    public Result<?> userinfo(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        return Result.ok(authService.getUserInfo(token));
    }
}
