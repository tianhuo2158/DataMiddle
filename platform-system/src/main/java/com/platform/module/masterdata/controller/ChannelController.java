package com.platform.module.masterdata.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.masterdata.entity.Channel;
import com.platform.module.masterdata.service.ChannelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 渠道主数据管理控制器
 *
 * @author platform
 * @since 2026-04-13
 */
@Tag(name = "渠道主数据管理")
@RestController
@RequestMapping("/masterdata/channel")
@RequiredArgsConstructor
public class ChannelController {

    private final ChannelService channelService;

    @Operation(summary = "分页查询渠道列表")
    @GetMapping("/page")
    public Result<IPage<Channel>> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "渠道编码") @RequestParam(required = false) String channelCode,
            @Parameter(description = "渠道名称") @RequestParam(required = false) String channelName,
            @Parameter(description = "渠道类型 OFFLINE/ONLINE") @RequestParam(required = false) String channelType,
            @Parameter(description = "对接状态 0-未对接 1-已对接") @RequestParam(required = false) Integer dockingStatus,
            @Parameter(description = "状态 0-停用 1-启用") @RequestParam(required = false) Integer status
    ) {
        Page<Channel> page = new Page<>(current, size);
        IPage<Channel> result = channelService.pageList(page, channelCode, channelName, channelType, dockingStatus, status);
        return Result.success("查询成功", result);
    }

    @Operation(summary = "查询渠道详情")
    @GetMapping("/{id}")
    public Result<Channel> getById(@Parameter(description = "渠道ID") @PathVariable Long id) {
        Channel channel = channelService.getById(id);
        return channel != null ? Result.success("查询成功", channel) : Result.fail("渠道不存在");
    }

    @Operation(summary = "查询所有启用渠道（下拉）")
    @GetMapping("/list")
    public Result<List<Channel>> listEnabled() {
        return Result.success("查询成功", channelService.listEnabled());
    }

    @Operation(summary = "创建渠道")
    @PostMapping
    public Result<Long> create(@RequestBody Channel channel) {
        if (channelService.existsByCode(channel.getChannelCode(), null)) {
            return Result.fail("渠道编码已存在：" + channel.getChannelCode());
        }
        channelService.save(channel);
        return Result.success("创建成功", channel.getId());
    }

    @Operation(summary = "更新渠道")
    @PutMapping
    public Result<Boolean> update(@RequestBody Channel channel) {
        if (channel.getId() == null) return Result.fail("ID不能为空");
        if (channelService.existsByCode(channel.getChannelCode(), channel.getId())) {
            return Result.fail("渠道编码已存在：" + channel.getChannelCode());
        }
        boolean success = channelService.updateById(channel);
        return success ? Result.success("更新成功", true) : Result.fail("更新失败");
    }

    @Operation(summary = "删除渠道")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@Parameter(description = "渠道ID") @PathVariable Long id) {
        boolean success = channelService.removeById(id);
        return success ? Result.success("删除成功", true) : Result.fail("删除失败");
    }

    @Operation(summary = "批量删除渠道")
    @DeleteMapping("/batch")
    public Result<Boolean> batchDelete(@RequestBody List<Long> ids) {
        boolean success = channelService.removeBatchByIds(ids);
        return success ? Result.success("批量删除成功", true) : Result.fail("批量删除失败");
    }

    @Operation(summary = "批量修改状态")
    @PutMapping("/batch/status")
    public Result<Boolean> batchUpdateStatus(@RequestBody List<Long> ids,
                                              @RequestParam Integer status) {
        boolean success = channelService.batchUpdateStatus(ids, status);
        return success ? Result.success("批量修改状态成功", true) : Result.fail("修改失败");
    }

    @Operation(summary = "批量修改对接状态")
    @PutMapping("/batch/docking-status")
    public Result<Boolean> batchUpdateDockingStatus(@RequestBody List<Long> ids,
                                                     @RequestParam Integer dockingStatus) {
        boolean success = channelService.batchUpdateDockingStatus(ids, dockingStatus);
        return success ? Result.success("修改成功", true) : Result.fail("修改失败");
    }

    @Operation(summary = "按类型统计渠道数量")
    @GetMapping("/statistics/type")
    public Result<Map<String, Long>> statisticsByType() {
        return Result.success(channelService.countByType());
    }

    @Operation(summary = "按对接状态统计")
    @GetMapping("/statistics/docking")
    public Result<Map<String, Long>> statisticsByDocking() {
        return Result.success(channelService.countByDockingStatus());
    }
}
