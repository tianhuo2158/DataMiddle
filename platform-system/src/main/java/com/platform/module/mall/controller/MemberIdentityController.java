package com.platform.module.mall.controller;

import com.platform.common.result.Result;
import com.platform.module.mall.entity.MemberIdentity;
import com.platform.module.mall.entity.MemberIdentityMergeLog;
import com.platform.module.mall.service.IMemberIdentityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 统一身份识别 Controller（后台管理）
 */
@Slf4j
@RestController
@RequestMapping("/mall/identity")
@RequiredArgsConstructor
@Tag(name = "统一身份识别", description = "跨渠道会员身份识别、绑定、合并")
public class MemberIdentityController {

    private final IMemberIdentityService identityService;

    // ==================== 核心识别接口 ====================

    /**
     * 多标识查询会员（核心OneID接口）
     */
    @Operation(summary = "多标识查询会员", description = "通过手机号/openId/unionId/会员卡/设备指纹识别会员，优先级：phone > unionId > openId > cardNo > deviceId")
    @GetMapping("/lookup")
    public Result<Long> lookup(
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String openId,
            @RequestParam(required = false) String unionId,
            @RequestParam(required = false) String cardNo,
            @RequestParam(required = false) String deviceId) {
        try {
            Long memberId = identityService.identify(phone, openId, unionId, cardNo, deviceId);
            if (memberId == null) {
                return Result.fail(404, "No member found for the given identifiers");
            }
            return Result.success(memberId);
        } catch (Exception e) {
            log.error("Identity lookup failed", e);
            return Result.fail("Lookup failed: " + e.getMessage());
        }
    }

    // ==================== 绑定/解绑接口 ====================

    /**
     * 绑定身份标识
     */
    @Operation(summary = "绑定身份标识", description = "将新标识绑定到会员，支持类型: PHONE/WECHAT_OPENID/WECHAT_UNIONID/MEMBER_CARD/DEVICE/ALIPAY")
    @PostMapping("/bind")
    public Result<Void> bind(@RequestBody Map<String, String> req) {
        try {
            Long memberId = Long.parseLong(req.get("memberId"));
            String identityType = req.get("identityType");
            String identityValue = req.get("identityValue");
            String channel = req.get("channel");
            identityService.bind(memberId, identityType, identityValue, channel);
            return Result.success();
        } catch (Exception e) {
            log.error("Identity bind failed", e);
            return Result.fail("Bind failed: " + e.getMessage());
        }
    }

    /**
     * 解绑身份标识
     */
    @Operation(summary = "解绑身份标识")
    @DeleteMapping("/unbind")
    public Result<Void> unbind(
            @RequestParam Long memberId,
            @RequestParam String identityType) {
        try {
            identityService.unbind(memberId, identityType);
            return Result.success();
        } catch (Exception e) {
            log.error("Identity unbind failed", e);
            return Result.fail("Unbind failed: " + e.getMessage());
        }
    }

    // ==================== 合并接口 ====================

    /**
     * 合并会员账号
     */
    @Operation(summary = "合并会员账号", description = "将sourceMemberId的所有标识合并到targetMemberId，不可逆操作")
    @PostMapping("/merge")
    public Result<Void> merge(@RequestBody Map<String, Object> req) {
        try {
            Long sourceMemberId = Long.parseLong(req.get("sourceMemberId").toString());
            Long targetMemberId = Long.parseLong(req.get("targetMemberId").toString());
            String reason = (String) req.getOrDefault("reason", "MANUAL");
            String operator = (String) req.getOrDefault("operator", "admin");
            identityService.merge(sourceMemberId, targetMemberId, reason, operator);
            return Result.success();
        } catch (Exception e) {
            log.error("Identity merge failed", e);
            return Result.fail("Merge failed: " + e.getMessage());
        }
    }

    /**
     * 查询合并日志
     */
    @Operation(summary = "查询合并日志", description = "查看会员合并历史记录")
    @GetMapping("/merge-log")
    public Result<List<MemberIdentityMergeLog>> mergeLog(
            @RequestParam(required = false) Long memberId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        try {
            List<MemberIdentityMergeLog> logs = identityService.getMergeLogs(memberId, page, size);
            return Result.success(logs);
        } catch (Exception e) {
            log.error("Query merge log failed", e);
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    // ==================== 查询接口 ====================

    /**
     * 查询会员的所有标识
     */
    @Operation(summary = "查询会员所有标识")
    @GetMapping("/{memberId}/list")
    public Result<List<MemberIdentity>> list(@PathVariable Long memberId) {
        return Result.success(identityService.getIdentities(memberId));
    }

    /**
     * 后台分页查询（管理员用）
     */
    @Operation(summary = "后台分页查询身份标识", description = "支持按memberId或identityValue模糊搜索")
    @GetMapping("/admin/list")
    public Result<List<MemberIdentity>> adminList(
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) String identityValue,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        try {
            List<MemberIdentity> list = identityService.adminQuery(memberId, identityValue, page, size);
            return Result.success(list);
        } catch (Exception e) {
            log.error("Admin list query failed", e);
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    // ==================== 统计接口 ====================

    /**
     * 渠道分布统计
     */
    @Operation(summary = "渠道分布统计", description = "统计各渠道的身份标识数量")
    @GetMapping("/stats/channel")
    public Result<List<Map<String, Object>>> channelStats() {
        try {
            List<Map<String, Object>> stats = identityService.getChannelStats();
            return Result.success(stats);
        } catch (Exception e) {
            log.error("Channel stats query failed", e);
            return Result.fail("Stats failed: " + e.getMessage());
        }
    }

    /**
     * 标识类型分布统计
     */
    @Operation(summary = "标识类型分布统计", description = "统计各类型标识的数量")
    @GetMapping("/stats/type")
    public Result<List<Map<String, Object>>> typeStats() {
        try {
            List<Map<String, Object>> stats = identityService.getTypeStats();
            return Result.success(stats);
        } catch (Exception e) {
            log.error("Type stats query failed", e);
            return Result.fail("Stats failed: " + e.getMessage());
        }
    }

    // ==================== 批量导入接口 ====================

    /**
     * 从已有 mall_user 数据批量生成身份标识
     */
    @Operation(summary = "批量生成身份标识", description = "扫描mall_user表，自动为有phone/openid/unionId的用户生成identity记录")
    @PostMapping("/batch-import")
    public Result<Map<String, Object>> batchImport() {
        try {
            Map<String, Object> result = identityService.batchImportFromMallUser();
            return Result.success(result);
        } catch (Exception e) {
            log.error("Batch import failed", e);
            return Result.fail("Import failed: " + e.getMessage());
        }
    }
}
