package com.muybaby.botsecuritydemo.service;

import com.muybaby.botsecuritydemo.dto.LoginRequest;
import com.muybaby.botsecuritydemo.vo.LoginResponse;

/**
 * 认证服务接口
 */
public interface AuthService {
    
    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest loginRequest);
    
    /**
     * 用户登出
     */
    void logout();
    
    /**
     * 刷新Token
     */
    String refreshToken(String oldToken);
}
