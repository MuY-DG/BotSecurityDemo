package com.muybaby.botsecuritydemo.dto;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * 角色DTO
 */
@Data
@Schema(description = "角色数据传输对象")
public class RoleDTO {
    
    @Schema(description = "角色ID")
    private Long id;
    
    @Schema(description = "角色名称", required = true)
    private String roleName;
    
    @Schema(description = "角色编码", required = true)
    private String roleCode;
    
    @Schema(description = "角色描述")
    private String description;
    
    @Schema(description = "状态: 0=禁用, 1=正常")
    private Integer status;
    
    @Schema(description = "权限ID列表")
    private List<Long> permissionIds;
}
