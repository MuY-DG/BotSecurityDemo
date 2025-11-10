package com.muybaby.botsecuritydemo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 权限实体类
 */
@Data
@TableName("sys_permission")
public class Permission {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String permissionName;
    
    private String permissionCode;
    
    /**
     * 资源类型: menu=菜单, button=按钮, api=接口
     */
    private String resourceType;
    
    private String url;
    
    private String method;
    
    private Long parentId;
    
    private Integer sortOrder;
    
    private String icon;
    
    private String description;
    
    /**
     * 状态: 0=禁用, 1=正常
     */
    private Integer status;
    
    /**
     * 逻辑删除: 0=未删除, 1=已删除
     */
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
