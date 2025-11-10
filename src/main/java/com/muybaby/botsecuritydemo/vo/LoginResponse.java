package com.muybaby.botsecuritydemo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 登录响应VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "登录响应")
public class LoginResponse {
    
    @Schema(description = "JWT令牌")
    private String token;
    
    @Schema(description = "令牌类型")
    private String tokenType = "Bearer";
    
    @Schema(description = "用户信息")
    private UserVO userInfo;
    
    public LoginResponse(String token, UserVO userInfo) {
        this.token = token;
        this.userInfo = userInfo;
    }
}
