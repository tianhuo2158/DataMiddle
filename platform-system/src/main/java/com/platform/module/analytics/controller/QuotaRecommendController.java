package com.platform.module.analytics.controller;

import com.platform.common.result.Result;
import com.platform.module.analytics.entity.AnalyticsQuotaRecommend;
import com.platform.module.analytics.service.QuotaRecommendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * D4 配额智能推荐接口
 * 基础路径: /analytics/quota
 */
@Slf4j
@RestController
@RequestMapping("/analytics/quota")
@RequiredArgsConstructor
@Tag(name = "D4-配额智能推荐", description = "数据中心建议 → 运营确认 → 系统执行")
public class QuotaRecommendController {

    private final QuotaRecommendService service;

    /**
     * 查询推荐列表
     * GET /analytics/quota/recommend?status=PENDING&festivalCode=GURBAN_2026
     */
    @GetMapping("/recommend")
    @Operation(summary = "查询配额推荐列表", description = "支持按状态（PENDING/APPROVED/REJECTED）和节日代码过滤")
    public Result<List<AnalyticsQuotaRecommend>> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String festivalCode) {
        try {
            List<AnalyticsQuotaRecommend> list = service.list(status, festivalCode);
            return Result.success("查询成功", list);
        } catch (Exception e) {
            log.error("quota recommend list error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    /**
     * 确认执行推荐
     * PUT /analytics/quota/recommend/{id}/approve
     * Body: {"operatorName":"运营: 张三","remark":"同意"}
     */
    @PutMapping("/recommend/{id}/approve")
    @Operation(summary = "确认执行推荐", description = "将推荐状态改为 APPROVED，记录操作人")
    public Result<Void> approve(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        try {
            String operatorName = body != null ? body.getOrDefault("operatorName", "运营人员") : "运营人员";
            String remark = body != null ? body.getOrDefault("remark", "") : "";
            service.approve(id, operatorName, remark);
            Result<Void> result = Result.success();
            result.setMessage("配额推荐已确认执行");
            return result;
        } catch (Exception e) {
            log.error("quota recommend approve error, id={}", id, e);
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 拒绝推荐
     * PUT /analytics/quota/recommend/{id}/reject
     * Body: {"operatorName":"运营: 李四","remark":"市场有变化"}
     */
    @PutMapping("/recommend/{id}/reject")
    @Operation(summary = "拒绝推荐", description = "将推荐状态改为 REJECTED，记录操作人")
    public Result<Void> reject(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        try {
            String operatorName = body != null ? body.getOrDefault("operatorName", "运营人员") : "运营人员";
            String remark = body != null ? body.getOrDefault("remark", "") : "";
            service.reject(id, operatorName, remark);
            Result<Void> result = Result.success();
            result.setMessage("已拒绝该配额推荐");
            return result;
        } catch (Exception e) {
            log.error("quota recommend reject error, id={}", id, e);
            return Result.fail(e.getMessage());
        }
    }
}
