package com.muybaby.botsecuritydemo.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.muybaby.botsecuritydemo.dto.PermissionDTO;
import com.muybaby.botsecuritydemo.entity.Permission;

import java.util.List;

/**
 * 权限服务接口
 */
public interface PermissionService {
    
    /**
     * 根据ID查询权限
     */
    Permission getPermissionById(Long id);
    
    /**
     * 分页查询权限列表
     */
    Page<Permission> getPermissionPage(Integer pageNum, Integer pageSize, String keyword);
    
    /**
     * 查询所有权限
     */
    List<Permission> getAllPermissions();
    
    /**
     * 获取权限树
     */
    List<Permission> getPermissionTree();
    
    /**
     * 创建权限
     */
    Long createPermission(PermissionDTO permissionDTO);
    
    /**
     * 更新权限
     */
    void updatePermission(Long id, PermissionDTO permissionDTO);
    
    /**
     * 删除权限
     */
    void deletePermission(Long id);
}
