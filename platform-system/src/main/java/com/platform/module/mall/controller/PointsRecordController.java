package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.PointsRecord;
import com.platform.module.mall.service.PointsRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 积分明细 Controller
 */
@Slf4j
@Tag(name = "积分明细管理")
@RestController
@RequestMapping("/mall/points-record")
public class PointsRecordController {

    @Autowired
    private PointsRecordService pointsRecordService;

    @Operation(summary = "根据ID查询")
    @GetMapping("/get/{id}")
    public Result<PointsRecord> getById(@PathVariable Long id) {
        PointsRecord pointsRecord = pointsRecordService.getById(id);
        return Result.success("查询成功", pointsRecord);
    }

    @Operation(summary = "分页查询用户积分记录")
    @GetMapping("/page/user/{userId}")
    public Result<Page<PointsRecord>> pageByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String changeType) {
        Page<PointsRecord> page = pointsRecordService.pageByUserId(current, size, userId, changeType);
        return Result.success("查询成功", page);
    }

    @Operation(summary = "分页查询所有记录")
    @GetMapping("/page")
    public Result<Page<PointsRecord>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String changeType) {
        Page<PointsRecord> page = pointsRecordService.page(current, size, userId, changeType);
        return Result.success("查询成功", page);
    }
}
