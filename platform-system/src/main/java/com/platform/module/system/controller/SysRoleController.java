package com.platform.module.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.system.dto.AssignPermissionsRequest;
import com.platform.module.system.entity.SysRole;
import com.platform.module.system.service.SysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统角色管理 Controller
 */
@Slf4j
@Tag(name = "系统角色管理")
@RestController
@RequestMapping("/system/role")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    @Operation(summary = "创建角色")
    @PostMapping("/create")
    public Result<Void> create(@RequestBody SysRole role) {
        sysRoleService.create(role);
        Result<Void> result = Result.success();
        result.setMessage("创建成功");
        return result;
    }

    @Operation(summary = "更新角色")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody SysRole role) {
        sysRoleService.update(role);
        Result<Void> result = Result.success();
        result.setMessage("更新成功");
        return result;
    }

    @Operation(summary = "删除角色")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysRoleService.delete(id);
        Result<Void> result = Result.success();
        result.setMessage("删除成功");
        return result;
    }

    @Operation(summary = "根据ID查询")
    @GetMapping("/get/{id}")
    public Result<SysRole> getById(@PathVariable Long id) {
        SysRole role = sysRoleService.getById(id);
        return Result.success("查询成功", role);
    }

    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public Result<Page<SysRole>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) String roleCode,
            @RequestParam(required = false) Integer status) {
        Page<SysRole> page = sysRoleService.page(current, size, roleName, roleCode, status);
        return Result.success("查询成功", page);
    }

    @Operation(summary = "获取所有启用的角色列表")
    @GetMapping("/active-list")
    public Result<List<SysRole>> getActiveList() {
        List<SysRole> list = sysRoleService.getActiveList();
        return Result.success("查询成功", list);
    }

    @Operation(summary = "分配权限")
    @PostMapping("/assign-permissions")
    public Result<Void> assignPermissions(@RequestBody AssignPermissionsRequest request) {
        sysRoleService.assignPermissions(request.getRoleId(), request.getPermissionIds());
        Result<Void> result = Result.success();
        result.setMessage("分配成功");
        return result;
    }

    @Operation(summary = "获取角色的权限ID列表")
    @GetMapping("/permission-ids/{roleId}")
    public Result<List<Long>> getRolePermissionIds(@PathVariable Long roleId) {
        List<Long> permissionIds = sysRoleService.getRolePermissionIds(roleId);
        return Result.success("查询成功", permissionIds);
    }
}
