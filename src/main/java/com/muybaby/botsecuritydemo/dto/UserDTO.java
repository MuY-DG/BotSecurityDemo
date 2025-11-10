package com.muybaby.botsecuritydemo.dto;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * 用户DTO
 */
@Data
@Schema(description = "用户数据传输对象")
public class UserDTO {
    
    @Schema(description = "用户ID")
    private Long id;
    
    @Schema(description = "用户名", required = true)
    private String username;
    
    @Schema(description = "密码")
    private String password;
    
    @Schema(description = "昵称")
    private String nickname;
    
    @Schema(description = "邮箱")
    private String email;
    
    @Schema(description = "手机号")
    private String phone;
    
    @Schema(description = "头像URL")
    private String avatar;
    
    @Schema(description = "状态: 0=禁用, 1=正常")
    private Integer status;
    
    @Schema(description = "角色ID列表")
    private List<Long> roleIds;
}
