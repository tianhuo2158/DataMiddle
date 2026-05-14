package com.platform.module.mall.controller;

import com.platform.common.result.Result;
import com.platform.module.mall.entity.GroupActivity;
import com.platform.module.mall.entity.GroupOrder;
import com.platform.module.mall.service.GroupActivityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 拼团活动 Controller
 */
@Slf4j
@RestController
@RequestMapping("/mall/group")
@Tag(name = "拼团活动管理", description = "拼团活动、开团、参团")
public class GroupActivityController {

    @Autowired
    private GroupActivityService groupActivityService;

    @GetMapping("/active")
    @Operation(summary = "查询进行中的拼团活动")
    public Result<List<GroupActivity>> getActive() {
        try {
            List<GroupActivity> data = groupActivityService.getActiveGroups();
            return Result.success("查询成功", data);
        } catch (Exception e) {
            log.error("查询拼团活动失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询拼团活动（管理端）")
    public Result<com.baomidou.mybatisplus.core.metadata.IPage<GroupActivity>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            com.baomidou.mybatisplus.core.metadata.IPage<GroupActivity> data =
                groupActivityService.page(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize));
            return Result.success("查询成功", data);
        } catch (Exception e) {
            log.error("分页查询拼团失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询拼团活动详情")
    public Result<GroupActivity> getById(@PathVariable Long id) {
        try {
            GroupActivity data = groupActivityService.getById(id);
            if (data == null) return Result.fail("拼团活动不存在");
            return Result.success("查询成功", data);
        } catch (Exception e) {
            log.error("查询拼团详情失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/create")
    @Operation(summary = "创建拼团活动（管理端）")
    public Result<GroupActivity> create(@RequestBody GroupActivity groupActivity) {
        try {
            if (groupActivity.getGroupCount() == null) groupActivity.setGroupCount(0);
            if (groupActivity.getSuccessCount() == null) groupActivity.setSuccessCount(0);
            groupActivityService.save(groupActivity);
            return Result.success("创建成功", groupActivity);
        } catch (Exception e) {
            log.error("创建拼团活动失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @PutMapping("/update")
    @Operation(summary = "更新拼团活动")
    public Result<Void> update(@RequestBody GroupActivity groupActivity) {
        try {
            groupActivityService.updateById(groupActivity);
            return Result.success("更新成功", null);
        } catch (Exception e) {
            log.error("更新拼团活动失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/open")
    @Operation(summary = "开团（用户发起拼团）")
    public Result<GroupOrder> openGroup(@RequestBody Map<String, Object> params,
                                         @RequestAttribute("userId") Long userId) {
        try {
            Long groupActivityId = Long.valueOf(params.get("groupActivityId").toString());
            String orderNo = params.get("orderNo").toString();
            BigDecimal payAmount = new BigDecimal(params.get("payAmount").toString());
            GroupOrder result = groupActivityService.openGroup(groupActivityId, userId, orderNo, payAmount);
            return Result.success("开团成功", result);
        } catch (Exception e) {
            log.error("开团失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/join")
    @Operation(summary = "参团（用户加入已有拼团）")
    public Result<GroupOrder> joinGroup(@RequestBody Map<String, Object> params,
                                         @RequestAttribute("userId") Long userId) {
        try {
            String groupNo = params.get("groupNo").toString();
            String orderNo = params.get("orderNo").toString();
            BigDecimal payAmount = new BigDecimal(params.get("payAmount").toString());
            GroupOrder result = groupActivityService.joinGroup(groupNo, userId, orderNo, payAmount);
            return Result.success("参团成功", result);
        } catch (Exception e) {
            log.error("参团失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping("/detail/{groupNo}")
    @Operation(summary = "查询拼团详情（含成员列表）")
    public Result<Map<String, Object>> getGroupDetail(@PathVariable String groupNo) {
        try {
            Map<String, Object> data = groupActivityService.getGroupDetail(groupNo);
            return Result.success("查询成功", data);
        } catch (Exception e) {
            log.error("查询拼团详情失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping("/my-groups")
    @Operation(summary = "我的拼团列表")
    public Result<List<GroupOrder>> myGroups(@RequestAttribute("userId") Long userId) {
        try {
            List<GroupOrder> data = groupActivityService.myGroupOrders(userId);
            return Result.success("查询成功", data);
        } catch (Exception e) {
            log.error("查询我的拼团失败", e);
            return Result.fail(e.getMessage());
        }
    }

    // ===== 小程序兼容别名接口 =====

    /**
     * 小程序端：分页查询（兼容 /mall/group/activity/page 路径）
     */
    @GetMapping("/activity/page")
    @Operation(summary = "小程序-拼团活动分页查询（兼容路径）")
    public Result<com.baomidou.mybatisplus.core.metadata.IPage<GroupActivity>> activityPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status) {
        try {
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<GroupActivity> wrapper =
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
            if (status != null && !status.isBlank()) {
                wrapper.eq(GroupActivity::getStatus, status);
            }
            com.baomidou.mybatisplus.core.metadata.IPage<GroupActivity> data =
                groupActivityService.page(
                    new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize), wrapper);
            return Result.success("查询成功", data);
        } catch (Exception e) {
            log.error("分页查询拼团失败", e);
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 小程序端：我的拼团（兼容 /mall/group/my?userId=xxx 路径）
     */
    @GetMapping("/my")
    @Operation(summary = "小程序-我的拼团（兼容路径）")
    public Result<List<GroupOrder>> myGroupsAlias(
            @RequestParam(required = false) Long userId,
            @RequestAttribute(value = "userId", required = false) Long authUserId) {
        try {
            Long uid = authUserId != null ? authUserId : userId;
            if (uid == null) return Result.fail("用户未登录");
            List<GroupOrder> data = groupActivityService.myGroupOrders(uid);
            return Result.success("查询成功", data);
        } catch (Exception e) {
            log.error("查询我的拼团失败", e);
            return Result.fail(e.getMessage());
        }
    }
}
