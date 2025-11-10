package com.muybaby.botsecuritydemo.service.impl;

import com.muybaby.botsecuritydemo.dto.LoginRequest;
import com.muybaby.botsecuritydemo.entity.User;
import com.muybaby.botsecuritydemo.service.AuthService;
import com.muybaby.botsecuritydemo.service.UserService;
import com.muybaby.botsecuritydemo.util.JwtUtil;
import com.muybaby.botsecuritydemo.vo.LoginResponse;
import com.muybaby.botsecuritydemo.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 认证服务实现类
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserService userService;
    
    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        // 执行认证
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        // 获取用户信息
        User user = userService.getUserByUsername(loginRequest.getUsername());
        List<String> roles = userService.getUserRoles(user.getId());
        List<String> permissions = userService.getUserPermissions(user.getId());
        
        // 生成JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), roles);
        
        // 构建用户信息VO
        UserVO userVO = new UserVO();
        userVO.setId(user.getId());
        userVO.setUsername(user.getUsername());
        userVO.setNickname(user.getNickname());
        userVO.setEmail(user.getEmail());
        userVO.setPhone(user.getPhone());
        userVO.setAvatar(user.getAvatar());
        userVO.setStatus(user.getStatus());
        userVO.setRoles(roles);
        userVO.setPermissions(permissions);
        userVO.setCreateTime(user.getCreateTime());
        userVO.setUpdateTime(user.getUpdateTime());
        
        return new LoginResponse(token, userVO);
    }
    
    @Override
    public void logout() {
        SecurityContextHolder.clearContext();
    }
    
    @Override
    public String refreshToken(String oldToken) {
        if (jwtUtil.validateToken(oldToken)) {
            Long userId = jwtUtil.getUserIdFromToken(oldToken);
            String username = jwtUtil.getUsernameFromToken(oldToken);
            List<String> roles = userService.getUserRoles(userId);
            return jwtUtil.generateToken(userId, username, roles);
        }
        throw new RuntimeException("Token无效");
    }
}
