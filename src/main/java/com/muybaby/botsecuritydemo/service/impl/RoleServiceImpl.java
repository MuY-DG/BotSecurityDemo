package com.muybaby.botsecuritydemo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.muybaby.botsecuritydemo.dto.RoleDTO;
import com.muybaby.botsecuritydemo.entity.Role;
import com.muybaby.botsecuritydemo.entity.RolePermission;
import com.muybaby.botsecuritydemo.entity.UserRole;
import com.muybaby.botsecuritydemo.mapper.RoleMapper;
import com.muybaby.botsecuritydemo.mapper.RolePermissionMapper;
import com.muybaby.botsecuritydemo.mapper.UserRoleMapper;
import com.muybaby.botsecuritydemo.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 角色服务实现类
 */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {
    
    private final RoleMapper roleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final UserRoleMapper userRoleMapper;
    
    @Override
    public Role getRoleById(Long id) {
        return roleMapper.selectById(id);
    }
    
    @Override
    public Page<Role> getRolePage(Integer pageNum, Integer pageSize, String keyword) {
        Page<Role> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Role::getRoleName, keyword)
                    .or().like(Role::getRoleCode, keyword);
        }
        
        return roleMapper.selectPage(page, wrapper);
    }
    
    @Override
    public List<Role> getAllRoles() {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getStatus, 1);
        return roleMapper.selectList(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createRole(RoleDTO roleDTO) {
        // 检查角色编码是否已存在
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getRoleCode, roleDTO.getRoleCode());
        Role existRole = roleMapper.selectOne(wrapper);
        if (existRole != null) {
            throw new RuntimeException("角色编码已存在");
        }
        
        Role role = new Role();
        role.setRoleName(roleDTO.getRoleName());
        role.setRoleCode(roleDTO.getRoleCode());
        role.setDescription(roleDTO.getDescription());
        role.setStatus(roleDTO.getStatus() != null ? roleDTO.getStatus() : 1);
        
        roleMapper.insert(role);
        
        // 分配权限
        if (roleDTO.getPermissionIds() != null && !roleDTO.getPermissionIds().isEmpty()) {
            assignPermissions(role.getId(), roleDTO.getPermissionIds());
        }
        
        return role.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(Long id, RoleDTO roleDTO) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new RuntimeException("角色不存在");
        }
        
        // 检查角色编码是否被其他角色使用
        if (StringUtils.hasText(roleDTO.getRoleCode()) && !role.getRoleCode().equals(roleDTO.getRoleCode())) {
            LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Role::getRoleCode, roleDTO.getRoleCode());
            Role existRole = roleMapper.selectOne(wrapper);
            if (existRole != null) {
                throw new RuntimeException("角色编码已存在");
            }
            role.setRoleCode(roleDTO.getRoleCode());
        }
        
        if (StringUtils.hasText(roleDTO.getRoleName())) {
            role.setRoleName(roleDTO.getRoleName());
        }
        if (StringUtils.hasText(roleDTO.getDescription())) {
            role.setDescription(roleDTO.getDescription());
        }
        if (roleDTO.getStatus() != null) {
            role.setStatus(roleDTO.getStatus());
        }
        
        roleMapper.updateById(role);
        
        // 更新权限
        if (roleDTO.getPermissionIds() != null) {
            assignPermissions(id, roleDTO.getPermissionIds());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id) {
        // 检查是否有用户使用该角色
        LambdaQueryWrapper<UserRole> urWrapper = new LambdaQueryWrapper<>();
        urWrapper.eq(UserRole::getRoleId, id);
        Long count = userRoleMapper.selectCount(urWrapper);
        if (count > 0) {
            throw new RuntimeException("该角色已被使用,无法删除");
        }
        
        // 删除角色
        roleMapper.deleteById(id);
        
        // 删除角色权限关联
        LambdaQueryWrapper<RolePermission> rpWrapper = new LambdaQueryWrapper<>();
        rpWrapper.eq(RolePermission::getRoleId, id);
        rolePermissionMapper.delete(rpWrapper);
    }
    
    @Override
    public List<Long> getRolePermissions(Long roleId) {
        return roleMapper.selectPermissionIdsByRoleId(roleId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        // 删除原有权限
        LambdaQueryWrapper<RolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RolePermission::getRoleId, roleId);
        rolePermissionMapper.delete(wrapper);
        
        // 添加新权限
        if (permissionIds != null && !permissionIds.isEmpty()) {
            for (Long permissionId : permissionIds) {
                RolePermission rolePermission = new RolePermission();
                rolePermission.setRoleId(roleId);
                rolePermission.setPermissionId(permissionId);
                rolePermissionMapper.insert(rolePermission);
            }
        }
    }
}
