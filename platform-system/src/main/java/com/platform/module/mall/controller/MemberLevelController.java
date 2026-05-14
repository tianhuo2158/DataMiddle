package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.MemberLevel;
import com.platform.module.mall.service.MemberLevelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 会员等级 Controller
 */
@Slf4j
@Tag(name = "会员等级管理（Phase1）")
@RestController
@RequestMapping("/mall/level-management")
public class MemberLevelController {

    @Autowired
    private MemberLevelService memberLevelService;

    @Operation(summary = "创建会员等级")
    @PostMapping("/create")
    public Result<Void> create(@RequestBody MemberLevel memberLevel) {
        memberLevelService.create(memberLevel);
        Result<Void> result = Result.success();
        result.setMessage("创建成功");
        return result;
    }

    @Operation(summary = "更新会员等级")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody MemberLevel memberLevel) {
        memberLevelService.update(memberLevel);
        Result<Void> result = Result.success();
        result.setMessage("更新成功");
        return result;
    }

    @Operation(summary = "删除会员等级")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        memberLevelService.delete(id);
        Result<Void> result = Result.success();
        result.setMessage("删除成功");
        return result;
    }

    @Operation(summary = "根据ID查询")
    @GetMapping("/get/{id}")
    public Result<MemberLevel> getById(@PathVariable Long id) {
        MemberLevel memberLevel = memberLevelService.getById(id);
        return Result.success("查询成功", memberLevel);
    }

    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public Result<Page<MemberLevel>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String levelName,
            @RequestParam(required = false) Integer status) {
        Page<MemberLevel> page = memberLevelService.page(current, size, levelName, status);
        return Result.success("查询成功", page);
    }

    @Operation(summary = "根据积分查询会员等级")
    @GetMapping("/by-points/{points}")
    public Result<MemberLevel> getByPoints(@PathVariable Integer points) {
        MemberLevel memberLevel = memberLevelService.getLevelByPoints(points);
        return Result.success("查询成功", memberLevel);
    }

    @Operation(summary = "获取所有启用的等级列表")
    @GetMapping("/active-list")
    public Result<List<MemberLevel>> getActiveList() {
        List<MemberLevel> list = memberLevelService.getActiveList();
        return Result.success("查询成功", list);
    }
}
