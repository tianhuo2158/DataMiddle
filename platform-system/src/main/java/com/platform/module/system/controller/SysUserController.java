package com.platform.module.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.system.dto.AssignRolesRequest;
import com.platform.module.system.dto.ResetPasswordRequest;
import com.platform.module.system.entity.SysUser;
import com.platform.module.system.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统用户管理 Controller
 */
@Slf4j
@Tag(name = "系统用户管理")
@RestController
@RequestMapping("/system/user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    @Operation(summary = "创建用户")
    @PostMapping
    public Result<Void> create(@RequestBody SysUser user) {
        sysUserService.create(user);
        Result<Void> result = Result.success();
        result.setMessage("创建成功");
        return result;
    }

    @Operation(summary = "更新用户")
    @PutMapping
    public Result<Void> update(@RequestBody SysUser user) {
        sysUserService.update(user);
        Result<Void> result = Result.success();
        result.setMessage("更新成功");
        return result;
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysUserService.delete(id);
        Result<Void> result = Result.success();
        result.setMessage("删除成功");
        return result;
    }

    @Operation(summary = "根据ID查询")
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        SysUser user = sysUserService.getById(id);
        return Result.success("查询成功", user);
    }

    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public Result<Page<SysUser>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long deptId) {
        Page<SysUser> page = sysUserService.page(current, size, username, realName, status, deptId);
        return Result.success("查询成功", page);
    }

    @Operation(summary = "重置密码")
    @PutMapping("/reset-password")
    public Result<Void> resetPassword(@RequestBody ResetPasswordRequest request) {
        sysUserService.resetPassword(request.getUserId(), request.getNewPassword());
        Result<Void> result = Result.success();
        result.setMessage("重置成功");
        return result;
    }

    @Operation(summary = "启用/禁用用户")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        sysUserService.updateStatus(id, status);
        Result<Void> result = Result.success();
        result.setMessage("操作成功");
        return result;
    }

    @Operation(summary = "分配角色")
    @PostMapping("/assign-roles")
    public Result<Void> assignRoles(@RequestBody AssignRolesRequest request) {
        sysUserService.assignRoles(request.getUserId(), request.getRoleIds());
        Result<Void> result = Result.success();
        result.setMessage("分配成功");
        return result;
    }

    @Operation(summary = "获取用户的角色ID列表")
    @GetMapping("/role-ids/{userId}")
    public Result<List<Long>> getUserRoleIds(@PathVariable Long userId) {
        List<Long> roleIds = sysUserService.getUserRoleIds(userId);
        return Result.success("查询成功", roleIds);
    }
}
