package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.GuideStaff;
import com.platform.module.mall.service.GuideStaffService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 导购员管理Controller（管理后台使用，无需小程序Token）
 */
@Slf4j
@RestController
@RequestMapping("/mall/guide-staff")
@Tag(name = "导购员管理", description = "导购员增删查改、业绩统计、分享链接生成")
public class GuideStaffController {

    @Autowired
    private GuideStaffService guideStaffService;

    /**
     * 分页查询导购员（含业绩统计）
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询导购员")
    public Result<IPage<Map<String, Object>>> page(
            @RequestParam(defaultValue = "1") Long pageNum,
            @RequestParam(defaultValue = "10") Long pageSize,
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        try {
            IPage<Map<String, Object>> page = guideStaffService.pageWithStats(pageNum, pageSize, storeId, name, status);
            return Result.success("查询成功", page);
        } catch (Exception e) {
            log.error("查询导购员失败", e);
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 查询导购员详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询导购员详情")
    public Result<GuideStaff> getById(@PathVariable Long id) {
        GuideStaff staff = guideStaffService.getById(id);
        if (staff == null) return Result.fail("导购员不存在");
        return Result.success("查询成功", staff);
    }

    /**
     * 新增导购员
     */
    @PostMapping("/add")
    @Operation(summary = "新增导购员")
    public Result<GuideStaff> add(@RequestBody GuideStaff staff) {
        try {
            GuideStaff result = guideStaffService.addStaff(staff);
            return Result.success("添加成功", result);
        } catch (Exception e) {
            log.error("新增导购员失败", e);
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 修改导购员信息
     */
    @PutMapping("/update")
    @Operation(summary = "修改导购员信息")
    public Result<Void> update(@RequestBody GuideStaff staff) {
        try {
            guideStaffService.updateStaff(staff);
            Result<Void> result = Result.success();
            result.setMessage("修改成功");
            return result;
        } catch (Exception e) {
            log.error("修改导购员失败", e);
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 启用/禁用导购员
     */
    @PutMapping("/toggle/{id}")
    @Operation(summary = "启用/禁用导购员")
    public Result<Void> toggle(@PathVariable Long id) {
        try {
            guideStaffService.toggleStatus(id);
            Result<Void> result = Result.success();
            result.setMessage("操作成功");
            return result;
        } catch (Exception e) {
            log.error("切换导购员状态失败", e);
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 删除导购员
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除导购员")
    public Result<Void> remove(@PathVariable Long id) {
        try {
            guideStaffService.removeStaff(id);
            Result<Void> result = Result.success();
            result.setMessage("删除成功");
            return result;
        } catch (Exception e) {
            log.error("删除导购员失败", e);
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 导购员业绩详情
     */
    @GetMapping("/stats/{staffId}")
    @Operation(summary = "导购员业绩统计")
    public Result<Map<String, Object>> stats(@PathVariable Long staffId) {
        try {
            Map<String, Object> stats = guideStaffService.getStaffStats(staffId);
            return Result.success("查询成功", stats);
        } catch (Exception e) {
            log.error("查询导购员业绩失败", e);
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 门店业绩排行榜
     */
    @GetMapping("/rank")
    @Operation(summary = "门店导购员业绩排行")
    public Result<List<Map<String, Object>>> rank(@RequestParam Long storeId) {
        try {
            List<Map<String, Object>> rank = guideStaffService.rankByStore(storeId);
            return Result.success("查询成功", rank);
        } catch (Exception e) {
            log.error("查询排行榜失败", e);
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 生成分享链接参数（导购员扫码/分享商品给顾客）
     */
    @GetMapping("/share-params")
    @Operation(summary = "生成代客下单分享参数")
    public Result<Map<String, String>> shareParams(
            @RequestParam Long staffId,
            @RequestParam Long productId) {
        try {
            Map<String, String> params = guideStaffService.generateShareParams(staffId, productId);
            return Result.success("生成成功", params);
        } catch (Exception e) {
            log.error("生成分享参数失败", e);
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 小程序端：通过手机号检查导购员身份（登录后调用）
     * 用于判断当前用户是否是导购员，决定是否显示工作台入口
     */
    @GetMapping("/check-identity")
    @Operation(summary = "小程序端检查导购员身份")
    public Result<Map<String, Object>> checkIdentity(@RequestParam(required = false) String phone) {
        try {
            Map<String, Object> identity = guideStaffService.checkIdentityByPhone(phone);
            return Result.success("查询成功", identity);
        } catch (Exception e) {
            log.error("检查导购员身份失败", e);
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 小程序端：获取导购员工作台数据（今日订单数、本月业绩）
     */
    @GetMapping("/workbench/{staffId}")
    @Operation(summary = "导购员工作台数据")
    public Result<Map<String, Object>> workbench(@PathVariable Long staffId) {
        try {
            Map<String, Object> stats = guideStaffService.getStaffStats(staffId);
            return Result.success("查询成功", stats);
        } catch (Exception e) {
            log.error("查询工作台数据失败", e);
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 小程序端：获取导购员详细业绩（趋势图 + 商品排行 + 近期订单）
     */
    @GetMapping("/performance/{staffId}")
    @Operation(summary = "导购员详细业绩统计")
    public Result<Map<String, Object>> performance(@PathVariable Long staffId) {
        try {
            Map<String, Object> data = guideStaffService.getStaffPerformance(staffId);
            return Result.success("查询成功", data);
        } catch (Exception e) {
            log.error("查询业绩详情失败", e);
            return Result.fail(e.getMessage());
        }
    }
}
