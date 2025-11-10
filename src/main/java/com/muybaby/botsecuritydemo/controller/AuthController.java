package com.muybaby.botsecuritydemo.controller;

import com.muybaby.botsecuritydemo.common.Result;
import com.muybaby.botsecuritydemo.dto.LoginRequest;
import com.muybaby.botsecuritydemo.service.AuthService;
import com.muybaby.botsecuritydemo.vo.LoginResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@Tag(name = "认证管理", description = "用户登录、登出等认证相关接口")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    
    @Operation(summary = "用户登录", description = "使用用户名和密码登录系统")
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        LoginResponse response = authService.login(loginRequest);
        return Result.success("登录成功", response);
    }
    
    @Operation(summary = "用户登出", description = "退出登录")
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.success("登出成功", null);
    }
    
    @Operation(summary = "刷新Token", description = "使用旧Token刷新获取新Token")
    @PostMapping("/refresh")
    public Result<String> refreshToken(@RequestHeader("Authorization") String authorization) {
        String oldToken = authorization.substring(7); // 去掉 "Bearer "
        String newToken = authService.refreshToken(oldToken);
        return Result.success("Token刷新成功", newToken);
    }
}
