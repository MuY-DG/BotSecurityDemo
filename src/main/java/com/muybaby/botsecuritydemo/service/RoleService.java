package com.muybaby.botsecuritydemo.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.muybaby.botsecuritydemo.dto.RoleDTO;
import com.muybaby.botsecuritydemo.entity.Role;

import java.util.List;

/**
 * 角色服务接口
 */
public interface RoleService {
    
    /**
     * 根据ID查询角色
     */
    Role getRoleById(Long id);
    
    /**
     * 分页查询角色列表
     */
    Page<Role> getRolePage(Integer pageNum, Integer pageSize, String keyword);
    
    /**
     * 查询所有角色
     */
    List<Role> getAllRoles();
    
    /**
     * 创建角色
     */
    Long createRole(RoleDTO roleDTO);
    
    /**
     * 更新角色
     */
    void updateRole(Long id, RoleDTO roleDTO);
    
    /**
     * 删除角色
     */
    void deleteRole(Long id);
    
    /**
     * 获取角色的权限ID列表
     */
    List<Long> getRolePermissions(Long roleId);
    
    /**
     * 分配角色权限
     */
    void assignPermissions(Long roleId, List<Long> permissionIds);
}
