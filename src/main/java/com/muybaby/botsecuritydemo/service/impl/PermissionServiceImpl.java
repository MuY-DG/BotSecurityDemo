package com.muybaby.botsecuritydemo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.muybaby.botsecuritydemo.dto.PermissionDTO;
import com.muybaby.botsecuritydemo.entity.Permission;
import com.muybaby.botsecuritydemo.entity.RolePermission;
import com.muybaby.botsecuritydemo.mapper.PermissionMapper;
import com.muybaby.botsecuritydemo.mapper.RolePermissionMapper;
import com.muybaby.botsecuritydemo.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 权限服务实现类
 */
@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {
    
    private final PermissionMapper permissionMapper;
    private final RolePermissionMapper rolePermissionMapper;
    
    @Override
    public Permission getPermissionById(Long id) {
        return permissionMapper.selectById(id);
    }
    
    @Override
    public Page<Permission> getPermissionPage(Integer pageNum, Integer pageSize, String keyword) {
        Page<Permission> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Permission::getPermissionName, keyword)
                    .or().like(Permission::getPermissionCode, keyword);
        }
        
        wrapper.orderByAsc(Permission::getSortOrder);
        return permissionMapper.selectPage(page, wrapper);
    }
    
    @Override
    public List<Permission> getAllPermissions() {
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Permission::getStatus, 1);
        wrapper.orderByAsc(Permission::getSortOrder);
        return permissionMapper.selectList(wrapper);
    }
    
    @Override
    public List<Permission> getPermissionTree() {
        List<Permission> allPermissions = getAllPermissions();
        // 这里可以构建树形结构,简单起见返回所有权限
        return allPermissions;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPermission(PermissionDTO permissionDTO) {
        // 检查权限编码是否已存在
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Permission::getPermissionCode, permissionDTO.getPermissionCode());
        Permission existPermission = permissionMapper.selectOne(wrapper);
        if (existPermission != null) {
            throw new RuntimeException("权限编码已存在");
        }
        
        Permission permission = new Permission();
        permission.setPermissionName(permissionDTO.getPermissionName());
        permission.setPermissionCode(permissionDTO.getPermissionCode());
        permission.setResourceType(permissionDTO.getResourceType());
        permission.setUrl(permissionDTO.getUrl());
        permission.setMethod(permissionDTO.getMethod());
        permission.setParentId(permissionDTO.getParentId() != null ? permissionDTO.getParentId() : 0L);
        permission.setSortOrder(permissionDTO.getSortOrder() != null ? permissionDTO.getSortOrder() : 0);
        permission.setIcon(permissionDTO.getIcon());
        permission.setDescription(permissionDTO.getDescription());
        permission.setStatus(permissionDTO.getStatus() != null ? permissionDTO.getStatus() : 1);
        
        permissionMapper.insert(permission);
        return permission.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePermission(Long id, PermissionDTO permissionDTO) {
        Permission permission = permissionMapper.selectById(id);
        if (permission == null) {
            throw new RuntimeException("权限不存在");
        }
        
        // 检查权限编码是否被其他权限使用
        if (StringUtils.hasText(permissionDTO.getPermissionCode()) 
                && !permission.getPermissionCode().equals(permissionDTO.getPermissionCode())) {
            LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Permission::getPermissionCode, permissionDTO.getPermissionCode());
            Permission existPermission = permissionMapper.selectOne(wrapper);
            if (existPermission != null) {
                throw new RuntimeException("权限编码已存在");
            }
            permission.setPermissionCode(permissionDTO.getPermissionCode());
        }
        
        if (StringUtils.hasText(permissionDTO.getPermissionName())) {
            permission.setPermissionName(permissionDTO.getPermissionName());
        }
        if (StringUtils.hasText(permissionDTO.getResourceType())) {
            permission.setResourceType(permissionDTO.getResourceType());
        }
        if (StringUtils.hasText(permissionDTO.getUrl())) {
            permission.setUrl(permissionDTO.getUrl());
        }
        if (StringUtils.hasText(permissionDTO.getMethod())) {
            permission.setMethod(permissionDTO.getMethod());
        }
        if (permissionDTO.getParentId() != null) {
            permission.setParentId(permissionDTO.getParentId());
        }
        if (permissionDTO.getSortOrder() != null) {
            permission.setSortOrder(permissionDTO.getSortOrder());
        }
        if (StringUtils.hasText(permissionDTO.getIcon())) {
            permission.setIcon(permissionDTO.getIcon());
        }
        if (StringUtils.hasText(permissionDTO.getDescription())) {
            permission.setDescription(permissionDTO.getDescription());
        }
        if (permissionDTO.getStatus() != null) {
            permission.setStatus(permissionDTO.getStatus());
        }
        
        permissionMapper.updateById(permission);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePermission(Long id) {
        // 检查是否有子权限
        LambdaQueryWrapper<Permission> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(Permission::getParentId, id);
        Long childCount = permissionMapper.selectCount(childWrapper);
        if (childCount > 0) {
            throw new RuntimeException("存在子权限,无法删除");
        }
        
        // 检查是否有角色使用该权限
        LambdaQueryWrapper<RolePermission> rpWrapper = new LambdaQueryWrapper<>();
        rpWrapper.eq(RolePermission::getPermissionId, id);
        Long count = rolePermissionMapper.selectCount(rpWrapper);
        if (count > 0) {
            throw new RuntimeException("该权限已被使用,无法删除");
        }
        
        // 删除权限
        permissionMapper.deleteById(id);
    }
}
