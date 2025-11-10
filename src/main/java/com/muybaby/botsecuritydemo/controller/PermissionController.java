package com.muybaby.botsecuritydemo.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.muybaby.botsecuritydemo.common.Result;
import com.muybaby.botsecuritydemo.dto.PermissionDTO;
import com.muybaby.botsecuritydemo.entity.Permission;
import com.muybaby.botsecuritydemo.service.PermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限管理控制器
 */
@Tag(name = "权限管理", description = "权限CRUD操作接口")
@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
public class PermissionController {
    
    private final PermissionService permissionService;
    
    @Operation(summary = "分页查询权限列表", description = "支持关键字搜索")
    @GetMapping
    @PreAuthorize("hasAuthority('system:permission:query')")
    public Result<Page<Permission>> getPermissionPage(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "搜索关键字") @RequestParam(required = false) String keyword
    ) {
        Page<Permission> page = permissionService.getPermissionPage(pageNum, pageSize, keyword);
        return Result.success(page);
    }
    
    @Operation(summary = "查询所有权限")
    @GetMapping("/all")
    @PreAuthorize("hasAuthority('system:permission:query')")
    public Result<List<Permission>> getAllPermissions() {
        List<Permission> permissions = permissionService.getAllPermissions();
        return Result.success(permissions);
    }
    
    @Operation(summary = "查询权限树")
    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('system:permission:query')")
    public Result<List<Permission>> getPermissionTree() {
        List<Permission> tree = permissionService.getPermissionTree();
        return Result.success(tree);
    }
    
    @Operation(summary = "根据ID查询权限详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:permission:query')")
    public Result<Permission> getPermissionDetail(@PathVariable Long id) {
        Permission permission = permissionService.getPermissionById(id);
        return Result.success(permission);
    }
    
    @Operation(summary = "创建权限")
    @PostMapping
    @PreAuthorize("hasAuthority('system:permission:add')")
    public Result<Long> createPermission(@RequestBody PermissionDTO permissionDTO) {
        Long permissionId = permissionService.createPermission(permissionDTO);
        return Result.success("权限创建成功", permissionId);
    }
    
    @Operation(summary = "更新权限")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('system:permission:edit')")
    public Result<Void> updatePermission(@PathVariable Long id, @RequestBody PermissionDTO permissionDTO) {
        permissionService.updatePermission(id, permissionDTO);
        return Result.success("权限更新成功", null);
    }
    
    @Operation(summary = "删除权限")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:permission:delete')")
    public Result<Void> deletePermission(@PathVariable Long id) {
        permissionService.deletePermission(id);
        return Result.success("权限删除成功", null);
    }
}
