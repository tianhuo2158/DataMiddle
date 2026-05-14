package com.platform.module.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.system.entity.SysPermission;
import com.platform.module.system.service.SysPermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统权限管理 Controller
 */
@Slf4j
@Tag(name = "系统权限管理")
@RestController
@RequestMapping("/system/permission")
public class SysPermissionController {

    @Autowired
    private SysPermissionService sysPermissionService;

    @Operation(summary = "创建权限")
    @PostMapping("/create")
    public Result<Void> create(@RequestBody SysPermission permission) {
        sysPermissionService.create(permission);
        Result<Void> result = Result.success();
        result.setMessage("创建成功");
        return result;
    }

    @Operation(summary = "更新权限")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody SysPermission permission) {
        sysPermissionService.update(permission);
        Result<Void> result = Result.success();
        result.setMessage("更新成功");
        return result;
    }

    @Operation(summary = "删除权限")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysPermissionService.delete(id);
        Result<Void> result = Result.success();
        result.setMessage("删除成功");
        return result;
    }

    @Operation(summary = "根据ID查询")
    @GetMapping("/get/{id}")
    public Result<SysPermission> getById(@PathVariable Long id) {
        SysPermission permission = sysPermissionService.getById(id);
        return Result.success("查询成功", permission);
    }

    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public Result<Page<SysPermission>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String permissionName,
            @RequestParam(required = false) String permissionCode,
            @RequestParam(required = false) Integer status) {
        Page<SysPermission> page = sysPermissionService.page(current, size, permissionName, permissionCode, status);
        return Result.success("查询成功", page);
    }

    @Operation(summary = "获取所有启用的权限列表")
    @GetMapping("/active-list")
    public Result<List<SysPermission>> getActiveList() {
        List<SysPermission> list = sysPermissionService.getActiveList();
        return Result.success("查询成功", list);
    }

    @Operation(summary = "获取所有权限列表（包含禁用）")
    @GetMapping("/list")
    public Result<List<SysPermission>> getAllList() {
        List<SysPermission> list = sysPermissionService.getAllList();
        return Result.success("查询成功", list);
    }
}
