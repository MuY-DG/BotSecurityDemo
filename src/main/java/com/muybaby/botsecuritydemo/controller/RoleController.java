package com.muybaby.botsecuritydemo.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.muybaby.botsecuritydemo.common.Result;
import com.muybaby.botsecuritydemo.dto.RoleDTO;
import com.muybaby.botsecuritydemo.entity.Role;
import com.muybaby.botsecuritydemo.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 */
@Tag(name = "角色管理", description = "角色CRUD操作接口")
@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {
    
    private final RoleService roleService;
    
    @Operation(summary = "分页查询角色列表", description = "支持关键字搜索")
    @GetMapping
    @PreAuthorize("hasAuthority('system:role:query')")
    public Result<Page<Role>> getRolePage(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "搜索关键字") @RequestParam(required = false) String keyword
    ) {
        Page<Role> page = roleService.getRolePage(pageNum, pageSize, keyword);
        return Result.success(page);
    }
    
    @Operation(summary = "查询所有角色")
    @GetMapping("/all")
    @PreAuthorize("hasAuthority('system:role:query')")
    public Result<List<Role>> getAllRoles() {
        List<Role> roles = roleService.getAllRoles();
        return Result.success(roles);
    }
    
    @Operation(summary = "根据ID查询角色详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:role:query')")
    public Result<Role> getRoleDetail(@PathVariable Long id) {
        Role role = roleService.getRoleById(id);
        return Result.success(role);
    }
    
    @Operation(summary = "创建角色")
    @PostMapping
    @PreAuthorize("hasAuthority('system:role:add')")
    public Result<Long> createRole(@RequestBody RoleDTO roleDTO) {
        Long roleId = roleService.createRole(roleDTO);
        return Result.success("角色创建成功", roleId);
    }
    
    @Operation(summary = "更新角色")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('system:role:edit')")
    public Result<Void> updateRole(@PathVariable Long id, @RequestBody RoleDTO roleDTO) {
        roleService.updateRole(id, roleDTO);
        return Result.success("角色更新成功", null);
    }
    
    @Operation(summary = "删除角色")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:role:delete')")
    public Result<Void> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return Result.success("角色删除成功", null);
    }
    
    @Operation(summary = "分配角色权限")
    @PostMapping("/{id}/permissions")
    @PreAuthorize("hasAuthority('system:role:edit')")
    public Result<Void> assignPermissions(
            @PathVariable Long id,
            @RequestBody List<Long> permissionIds
    ) {
        roleService.assignPermissions(id, permissionIds);
        return Result.success("权限分配成功", null);
    }
    
    @Operation(summary = "获取角色权限")
    @GetMapping("/{id}/permissions")
    @PreAuthorize("hasAuthority('system:role:query')")
    public Result<List<Long>> getRolePermissions(@PathVariable Long id) {
        List<Long> permissionIds = roleService.getRolePermissions(id);
        return Result.success(permissionIds);
    }
}
