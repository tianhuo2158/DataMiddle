package com.platform.module.presale.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.presale.entity.PresaleActivity;
import com.platform.module.presale.service.PresaleActivityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/presale/activity")
@Tag(name = "预售活动管理")
public class PresaleActivityController {

    @Autowired
    private PresaleActivityService presaleActivityService;

    @GetMapping("/page")
    @Operation(summary = "分页查询预售活动")
    public Result<IPage<PresaleActivity>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String festivalTag,
            @RequestParam(required = false) String keyword) {
        try {
            return Result.success("查询成功",
                    presaleActivityService.page(new Page<>(pageNum, pageSize), status, festivalTag, keyword));
        } catch (Exception e) {
            log.error("查询预售活动失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询活动详情")
    public Result<PresaleActivity> getDetail(@PathVariable Long id) {
        try {
            PresaleActivity activity = presaleActivityService.getDetail(id);
            return activity != null ? Result.success("查询成功", activity) : Result.fail("活动不存在");
        } catch (Exception e) {
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}/stats")
    @Operation(summary = "查询活动实时统计")
    public Result<Map<String, Object>> getStats(@PathVariable Long id) {
        try {
            return Result.success("查询成功", presaleActivityService.getActivityStats(id));
        } catch (Exception e) {
            log.error("查询活动统计失败, id={}", id, e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/create")
    @Operation(summary = "创建预售活动")
    public Result<PresaleActivity> create(@RequestBody PresaleActivity activity) {
        try {
            return Result.success("创建成功", presaleActivityService.createActivity(activity));
        } catch (Exception e) {
            log.error("创建预售活动失败", e);
            return Result.fail("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/update")
    @Operation(summary = "更新预售活动")
    public Result<Void> update(@RequestBody PresaleActivity activity) {
        try {
            presaleActivityService.updateActivity(activity);
            Result<Void> r = Result.success(); r.setMessage("更新成功"); return r;
        } catch (Exception e) {
            log.error("更新预售活动失败", e);
            return Result.fail("更新失败: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/activate")
    @Operation(summary = "激活预售活动（DRAFT→ACTIVE）")
    public Result<Void> activate(@PathVariable Long id) {
        try {
            presaleActivityService.activateActivity(id);
            Result<Void> r = Result.success(); r.setMessage("活动已激活"); return r;
        } catch (Exception e) {
            log.error("激活活动失败, id={}", id, e);
            return Result.fail("激活失败: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/advance-balance")
    @Operation(summary = "推进到尾款期")
    public Result<Void> advanceToBalance(@PathVariable Long id) {
        try {
            presaleActivityService.advanceToBalancePhase(id);
            Result<Void> r = Result.success(); r.setMessage("已进入尾款期"); return r;
        } catch (Exception e) {
            return Result.fail("操作失败: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/close")
    @Operation(summary = "关闭活动")
    public Result<Void> close(@PathVariable Long id, @RequestParam(required = false) String reason) {
        try {
            presaleActivityService.closeActivity(id, reason);
            Result<Void> r = Result.success(); r.setMessage("活动已关闭"); return r;
        } catch (Exception e) {
            return Result.fail("关闭失败: " + e.getMessage());
        }
    }

    @GetMapping("/list/festival/{festivalTag}")
    @Operation(summary = "按节日标签查询活动")
    public Result<Object> listByFestival(@PathVariable String festivalTag) {
        try {
            return Result.success("查询成功", presaleActivityService.listByFestivalTag(festivalTag));
        } catch (Exception e) {
            return Result.fail("查询失败: " + e.getMessage());
        }
    }
}
