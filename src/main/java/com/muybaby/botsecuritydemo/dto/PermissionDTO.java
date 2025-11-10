package com.muybaby.botsecuritydemo.dto;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 权限DTO
 */
@Data
@Schema(description = "权限数据传输对象")
public class PermissionDTO {
    
    @Schema(description = "权限ID")
    private Long id;
    
    @Schema(description = "权限名称", required = true)
    private String permissionName;
    
    @Schema(description = "权限编码", required = true)
    private String permissionCode;
    
    @Schema(description = "资源类型: menu=菜单, button=按钮, api=接口")
    private String resourceType;
    
    @Schema(description = "URL路径")
    private String url;
    
    @Schema(description = "请求方法: GET, POST, PUT, DELETE")
    private String method;
    
    @Schema(description = "父权限ID")
    private Long parentId;
    
    @Schema(description = "排序")
    private Integer sortOrder;
    
    @Schema(description = "图标")
    private String icon;
    
    @Schema(description = "描述")
    private String description;
    
    @Schema(description = "状态: 0=禁用, 1=正常")
    private Integer status;
}
