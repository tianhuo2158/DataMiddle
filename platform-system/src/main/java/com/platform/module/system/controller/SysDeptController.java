package com.platform.module.system.controller;

import com.platform.common.result.Result;
import com.platform.module.system.entity.SysDept;
import com.platform.module.system.service.SysDeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统部门管理 Controller
 */
@Slf4j
@Tag(name = "系统部门管理")
@RestController
@RequestMapping("/system/dept")
public class SysDeptController {

    @Autowired
    private SysDeptService sysDeptService;

    @Operation(summary = "创建部门")
    @PostMapping("/create")
    public Result<Void> create(@RequestBody SysDept dept) {
        sysDeptService.create(dept);
        Result<Void> result = Result.success();
        result.setMessage("创建成功");
        return result;
    }

    @Operation(summary = "更新部门")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody SysDept dept) {
        sysDeptService.update(dept);
        Result<Void> result = Result.success();
        result.setMessage("更新成功");
        return result;
    }

    @Operation(summary = "删除部门")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysDeptService.delete(id);
        Result<Void> result = Result.success();
        result.setMessage("删除成功");
        return result;
    }

    @Operation(summary = "根据ID查询")
    @GetMapping("/get/{id}")
    public Result<SysDept> getById(@PathVariable Long id) {
        SysDept dept = sysDeptService.getById(id);
        return Result.success("查询成功", dept);
    }

    @Operation(summary = "获取部门树")
    @GetMapping("/tree")
    public Result<List<SysDept>> getDeptTree() {
        List<SysDept> tree = sysDeptService.getDeptTree();
        return Result.success("查询成功", tree);
    }

    @Operation(summary = "获取所有启用的部门列表")
    @GetMapping("/active-list")
    public Result<List<SysDept>> getActiveList() {
        List<SysDept> list = sysDeptService.getActiveList();
        return Result.success("查询成功", list);
    }
}
