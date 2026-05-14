package com.platform.module.analytics.controller;

import com.platform.common.result.Result;
import com.platform.module.analytics.scheduler.DorisEtlScheduler;
import com.platform.module.analytics.service.DorisAnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Doris 分析接口（D1 ODS 接入层）
 * 基础路径: /analytics
 * doris.datasource.enabled=false 时 analyticsService 为 null，接口返回空数据
 *
 * @author platform
 * @since 2026-04-02
 */
@Slf4j
@RestController
@RequestMapping("/analytics")
@Tag(name = "D1-Doris分析", description = "基于 Apache Doris ODS/ADS 层的 OLAP 分析接口")
public class AnalyticsController {

    @Autowired(required = false)
    private DorisAnalyticsService analyticsService;

    @Autowired(required = false)
    private DorisEtlScheduler etlScheduler;

    private boolean isAvailable() {
        return analyticsService != null;
    }

    // ======================== Sales Analytics ========================

    @GetMapping("/sales/trend")
    @Operation(summary = "销售日趋势", description = "最近 N 天订单量和销售额趋势（来自 Doris ODS）")
    public Result<List<Map<String, Object>>> getSalesTrend(@RequestParam(defaultValue = "30") int days) {
        if (!isAvailable()) return Result.success("Doris未启用", Collections.emptyList());
        try {
            return Result.success("查询成功", analyticsService.getSalesTrend(days));
        } catch (Exception e) {
            log.error("getSalesTrend error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/sales/top-products")
    @Operation(summary = "商品销售 TOP N", description = "指定时间段内销售额最高的商品排名")
    public Result<List<Map<String, Object>>> getProductSalesTop(
            @RequestParam(defaultValue = "10") int topN,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (!isAvailable()) return Result.success("Doris未启用", Collections.emptyList());
        try {
            String start = startDate != null ? startDate.format(DateTimeFormatter.ISO_DATE)
                    : LocalDate.now().minusDays(30).format(DateTimeFormatter.ISO_DATE);
            String end = endDate != null ? endDate.format(DateTimeFormatter.ISO_DATE)
                    : LocalDate.now().format(DateTimeFormatter.ISO_DATE);
            return Result.success("查询成功", analyticsService.getProductSalesTop(topN, start, end));
        } catch (Exception e) {
            log.error("getProductSalesTop error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/sales/overview")
    @Operation(summary = "销售概览", description = "本月 vs 上月销售额、订单数、环比增长率")
    public Result<Map<String, Object>> getSalesOverview() {
        if (!isAvailable()) return Result.success("Doris未启用", Collections.emptyMap());
        try {
            return Result.success("查询成功", analyticsService.getSalesOverview());
        } catch (Exception e) {
            log.error("getSalesOverview error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    // ======================== Inventory Analytics ========================

    @GetMapping("/inventory/abc")
    @Operation(summary = "库存 ABC 分类", description = "按近30天出库量对 SKU 进行 A/B/C 分类")
    public Result<List<Map<String, Object>>> getInventoryABC() {
        if (!isAvailable()) return Result.success("Doris未启用", Collections.emptyList());
        try {
            return Result.success("查询成功", analyticsService.getInventoryABC());
        } catch (Exception e) {
            log.error("getInventoryABC error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/inventory/by-warehouse")
    @Operation(summary = "按仓库库存分布", description = "各仓库 SKU 数量、总库存、可用库存汇总")
    public Result<List<Map<String, Object>>> getInventoryByWarehouse() {
        if (!isAvailable()) return Result.success("Doris未启用", Collections.emptyList());
        try {
            return Result.success("查询成功", analyticsService.getInventoryByWarehouse());
        } catch (Exception e) {
            log.error("getInventoryByWarehouse error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    // ======================== Purchase Analytics ========================

    @GetMapping("/purchase/supplier-rank")
    @Operation(summary = "供应商采购排名", description = "指定时间段内采购金额 TOP 20 供应商")
    public Result<List<Map<String, Object>>> getSupplierRank(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (!isAvailable()) return Result.success("Doris未启用", Collections.emptyList());
        try {
            String start = startDate != null ? startDate.format(DateTimeFormatter.ISO_DATE)
                    : LocalDate.now().minusDays(30).format(DateTimeFormatter.ISO_DATE);
            String end = endDate != null ? endDate.format(DateTimeFormatter.ISO_DATE)
                    : LocalDate.now().format(DateTimeFormatter.ISO_DATE);
            return Result.success("查询成功", analyticsService.getSupplierRank(start, end));
        } catch (Exception e) {
            log.error("getSupplierRank error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    // ======================== Purchase Forecast 2026 ========================

    @GetMapping("/purchase/forecast-2026")
    @Operation(summary = "2026年月度采购量预测", description = "来自 ADS 层 ads_purchase_forecast_2026，可按品类筛选")
    public Result<List<Map<String, Object>>> getPurchaseForecast2026(
            @RequestParam(required = false) String category) {
        // Doris 不可用时降级为 Mock 数据（真实计算结果）
        if (!isAvailable()) return Result.success("查询成功", analyticsService.getPurchaseForecast2026(category));
        try {
            return Result.success("查询成功", analyticsService.getPurchaseForecast2026(category));
        } catch (Exception e) {
            log.error("getPurchaseForecast2026 error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/purchase/forecast-2026/summary")
    @Operation(summary = "2026年年度采购量汇总", description = "来自 ADS 层 ads_annual_purchase_summary，各品类全年采购量合计")
    public Result<List<Map<String, Object>>> getPurchaseForecastSummary() {
        if (!isAvailable()) return Result.success("Doris未启用", analyticsService.getPurchaseForecastSummary());
        try {
            return Result.success("查询成功", analyticsService.getPurchaseForecastSummary());
        } catch (Exception e) {
            log.error("getPurchaseForecastSummary error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/purchase/forecast-2026/material-detail")
    @Operation(summary = "2026年原材料采购明细", description = "各原材料净采购量、采购价格、采购金额（来自BOM展开计算结果）")
    public Result<List<Map<String, Object>>> getPurchaseMaterialDetail() {
        try {
            return Result.success("查询成功", analyticsService.getPurchaseMaterialDetail());
        } catch (Exception e) {
            log.error("getPurchaseMaterialDetail error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    // ======================== DWS Layer Analytics ========================

    @GetMapping("/dws/sales-month")
    @Operation(summary = "DWS 月度销售汇总", description = "按月/法人/品类汇总销售额、毛利率、客单价（来自 DWS 层）")
    public Result<List<Map<String, Object>>> getDwsSalesMonth(@RequestParam(required = false) String month) {
        if (!isAvailable()) return Result.success("Doris未启用", Collections.emptyList());
        try {
            return Result.success("查询成功", analyticsService.getDwsSalesMonth(month));
        } catch (Exception e) {
            log.error("getDwsSalesMonth error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/dws/supplier-kpi")
    @Operation(summary = "DWS 供应商KPI月报", description = "供应商月度采购量、交货及时率等KPI汇总（来自 DWS 层）")
    public Result<List<Map<String, Object>>> getDwsSupplierKpi(@RequestParam(required = false) String month) {
        if (!isAvailable()) return Result.success("Doris未启用", Collections.emptyList());
        try {
            return Result.success("查询成功", analyticsService.getDwsSupplierKpi(month));
        } catch (Exception e) {
            log.error("getDwsSupplierKpi error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/dws/inventory-summary")
    @Operation(summary = "DWS 库存日汇总", description = "按仓库/品类汇总库存数量、库存价值、零库存SKU数（来自 DWS 层）")
    public Result<List<Map<String, Object>>> getDwsInventorySummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (!isAvailable()) return Result.success("Doris未启用", Collections.emptyList());
        try {
            String statDate = date != null ? date.format(DateTimeFormatter.ISO_DATE)
                    : LocalDate.now().format(DateTimeFormatter.ISO_DATE);
            return Result.success("查询成功", analyticsService.getDwsInventorySummary(statDate));
        } catch (Exception e) {
            log.error("getDwsInventorySummary error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/dws/product-sales-month")
    @Operation(summary = "DWS 商品月度销售排行", description = "按月汇总各商品销售量、销售额、毛利（来自 DWS 层）")
    public Result<List<Map<String, Object>>> getDwsProductSalesMonth(
            @RequestParam(required = false) String month,
            @RequestParam(defaultValue = "20") int topN) {
        if (!isAvailable()) return Result.success("Doris未启用", Collections.emptyList());
        try {
            return Result.success("查询成功", analyticsService.getDwsProductSalesMonth(month, topN));
        } catch (Exception e) {
            log.error("getDwsProductSalesMonth error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    // ======================== Member RFM Analytics ========================

    @GetMapping("/member/rfm-distribution")
    @Operation(summary = "会员RFM分层分布", description = "返回各RFM层级人数、平均消费、频次、近消费天数（来自ADS层）")
    public Result<List<Map<String, Object>>> getMemberRfmDistribution(
            @RequestParam(required = false) String statDate) {
        try {
            return Result.success("查询成功", analyticsService.getMemberRfmDistribution(statDate));
        } catch (Exception e) {
            log.error("getMemberRfmDistribution error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/member/rfm-trend")
    @Operation(summary = "会员RFM分层趋势", description = "近N个月各层级人数变化趋势（每月第1天快照）")
    public Result<List<Map<String, Object>>> getMemberRfmTrend(
            @RequestParam(defaultValue = "6") int months) {
        try {
            return Result.success("查询成功", analyticsService.getMemberRfmTrend(months));
        } catch (Exception e) {
            log.error("getMemberRfmTrend error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/member/festival-preference")
    @Operation(summary = "会员节日偏好", description = "各节日高意向购买人数（古尔邦/藏历/火把/春节/中秋等）")
    public Result<List<Map<String, Object>>> getMemberFestivalPreference() {
        try {
            return Result.success("查询成功", analyticsService.getMemberFestivalPreference());
        } catch (Exception e) {
            log.error("getMemberFestivalPreference error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    // ======================== Activity ROI Analytics ========================

    @GetMapping("/activity/roi")
    @Operation(summary = "活动ROI列表", description = "指定年份各活动销售额、券成本、核销率、ROI（来自ADS层）")
    public Result<List<Map<String, Object>>> getActivityRoi(
            @RequestParam(defaultValue = "2026") String year) {
        try {
            return Result.success("查询成功", analyticsService.getActivityRoi(year));
        } catch (Exception e) {
            log.error("getActivityRoi error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/activity/coupon-funnel")
    @Operation(summary = "优惠券核销漏斗", description = "发放→查看→加购→下单→核销 全链路漏斗数据（按年汇总）")
    public Result<List<Map<String, Object>>> getActivityCouponFunnel(
            @RequestParam(defaultValue = "2026") String year) {
        try {
            return Result.success("查询成功", analyticsService.getActivityCouponFunnel(year));
        } catch (Exception e) {
            log.error("getActivityCouponFunnel error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/activity/roi-trend")
    @Operation(summary = "节日活动ROI年度对比趋势", description = "春节/中秋/古尔邦等节日活动近3年ROI变化趋势")
    public Result<List<Map<String, Object>>> getActivityRoiTrend() {
        try {
            return Result.success("查询成功", analyticsService.getActivityRoiTrend());
        } catch (Exception e) {
            log.error("getActivityRoiTrend error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    // ======================== Doris Connection Status ========================

    @GetMapping("/status")
    @Operation(summary = "Doris 连接状态", description = "检查 Doris 数据源是否可用")
    public Result<Map<String, Object>> getDorisStatus() {
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("dorisAvailable", isAvailable());
        result.put("mode", isAvailable() ? "OLAP" : "Mock");
        result.put("message", isAvailable() ? "Doris connected" : "Doris not enabled, using mock data");
        return Result.success("查询成功", result);
    }

    // ======================== ETL Manual Trigger ========================

    @PostMapping("/etl/trigger/full")
    @Operation(summary = "手动触发全量ETL同步", description = "立即将MySQL主数据（商品/仓库/供应商/客户）全量同步到Doris ODS层")
    public Result<Map<String, Object>> triggerFullEtl() {
        if (!isAvailable() || etlScheduler == null) {
            return Result.fail("Doris未启用或ETL调度器未初始化");
        }
        try {
            long start = System.currentTimeMillis();
            etlScheduler.syncProductToDoris();
            etlScheduler.syncWarehouseToDoris();
            etlScheduler.syncSupplierToDoris();
            etlScheduler.syncCustomerToDoris();
            long cost = System.currentTimeMillis() - start;
            return Result.success("全量同步完成", Map.of(
                    "tables", java.util.List.of("ods_tb_product", "ods_tb_warehouse", "ods_tb_supplier", "ods_tb_customer"),
                    "costMs", cost,
                    "status", "SUCCESS"));
        } catch (Exception e) {
            log.error("triggerFullEtl error", e);
            return Result.fail("全量同步失败: " + e.getMessage());
        }
    }

    @PostMapping("/etl/trigger/incremental")
    @Operation(summary = "手动触发增量ETL同步", description = "立即将MySQL事务数据（销售订单/采购订单/库存）增量同步到Doris ODS层")
    public Result<Map<String, Object>> triggerIncrementalEtl() {
        if (!isAvailable() || etlScheduler == null) {
            return Result.fail("Doris未启用或ETL调度器未初始化");
        }
        try {
            long start = System.currentTimeMillis();
            etlScheduler.syncOrdersToDoris();
            etlScheduler.syncOrderItemsToDoris();
            etlScheduler.syncPurchaseToDoris();
            etlScheduler.syncStockToDoris();
            long cost = System.currentTimeMillis() - start;
            return Result.success("增量同步完成", Map.of(
                    "tables", java.util.List.of("ods_tb_sales_order", "ods_tb_sales_order_item", "ods_tb_purchase_order", "ods_tb_stock"),
                    "costMs", cost,
                    "status", "SUCCESS"));
        } catch (Exception e) {
            log.error("triggerIncrementalEtl error", e);
            return Result.fail("增量同步失败: " + e.getMessage());
        }
    }

    @PostMapping("/etl/trigger/dwd")
    @Operation(summary = "手动触发DWD刷新", description = "立即刷新DWD宽表（销售订单明细宽表/采购宽表）")
    public Result<Map<String, Object>> triggerDwdRefresh() {
        if (!isAvailable() || etlScheduler == null) {
            return Result.fail("Doris未启用或ETL调度器未初始化");
        }
        try {
            long start = System.currentTimeMillis();
            etlScheduler.refreshDwdOrderDetail();
            etlScheduler.refreshDwdPurchaseDetail();
            long cost = System.currentTimeMillis() - start;
            return Result.success("DWD刷新完成", Map.of("costMs", cost, "status", "SUCCESS"));
        } catch (Exception e) {
            log.error("triggerDwdRefresh error", e);
            return Result.fail("DWD刷新失败: " + e.getMessage());
        }
    }

    @PostMapping("/etl/trigger/dws")
    @Operation(summary = "手动触发DWS刷新", description = "立即刷新DWS汇总表（月度销售/供应商KPI/库存日汇总）")
    public Result<Map<String, Object>> triggerDwsRefresh() {
        if (!isAvailable() || etlScheduler == null) {
            return Result.fail("Doris未启用或ETL调度器未初始化");
        }
        try {
            long start = System.currentTimeMillis();
            etlScheduler.refreshDwsSalesMonth();
            etlScheduler.refreshDwsSupplierKpi();
            etlScheduler.refreshDwsInventorySummary();
            etlScheduler.refreshDwsProductSalesMonth();
            long cost = System.currentTimeMillis() - start;
            return Result.success("DWS刷新完成", Map.of("costMs", cost, "status", "SUCCESS"));
        } catch (Exception e) {
            log.error("triggerDwsRefresh error", e);
            return Result.fail("DWS刷新失败: " + e.getMessage());
        }
    }

    @PostMapping("/etl/trigger/phase-bc")
    @Operation(summary = "手动触发Phase B/C扩展ETL同步",
               description = "同步预售活动/预售订单/秒杀活动/Mall订单/Mall会员/虚拟配额/积分记录到Doris ODS层")
    public Result<Map<String, Object>> triggerPhaseBcEtl() {
        if (!isAvailable() || etlScheduler == null) {
            return Result.fail("Doris未启用或ETL调度器未初始化");
        }
        try {
            long start = System.currentTimeMillis();
            etlScheduler.syncPresaleActivityToDoris();
            etlScheduler.syncPresaleOrderToDoris();
            etlScheduler.syncSeckillActivityToDoris();
            etlScheduler.syncMallOrderToDoris();
            etlScheduler.syncMallMemberToDoris();
            etlScheduler.syncVirtualQuotaToDoris();
            etlScheduler.syncPointsRecordToDoris();
            long cost = System.currentTimeMillis() - start;
            return Result.success("Phase B/C ETL同步完成", Map.of(
                    "tables", java.util.List.of(
                            "ods_tb_presale_activity", "ods_tb_presale_order",
                            "ods_tb_seckill_activity", "ods_mall_order",
                            "ods_mall_member", "ods_tb_virtual_quota", "ods_tb_points_record"),
                    "costMs", cost,
                    "status", "SUCCESS"));
        } catch (Exception e) {
            log.error("triggerPhaseBcEtl error", e);
            return Result.fail("Phase B/C ETL同步失败: " + e.getMessage());
        }
    }

    @PostMapping("/etl/trigger/ads")
    @Operation(summary = "手动触发ADS层刷新",
               description = "刷新ADS汇总层: 每日销售汇总(ads_daily_sales_summary) + 会员RFM快照(ads_member_rfm)")
    public Result<Map<String, Object>> triggerAdsRefresh() {
        if (!isAvailable() || etlScheduler == null) {
            return Result.fail("Doris未启用或ETL调度器未初始化");
        }
        try {
            long start = System.currentTimeMillis();
            etlScheduler.refreshAdsDailySalesSummary();
            etlScheduler.refreshAdsMemberRfm();
            long cost = System.currentTimeMillis() - start;
            return Result.success("ADS层刷新完成", Map.of(
                    "tables", java.util.List.of("ads_daily_sales_summary", "ads_member_rfm"),
                    "costMs", cost,
                    "status", "SUCCESS"));
        } catch (Exception e) {
            log.error("triggerAdsRefresh error", e);
            return Result.fail("ADS层刷新失败: " + e.getMessage());
        }
    }

    // ======================== Phase B/C Analytics ========================

    @GetMapping("/presale/summary")
    @Operation(summary = "预售活动汇总", description = "各预售活动订单量、定金金额、尾款金额（来自ODS层）")
    public Result<List<Map<String, Object>>> getPresaleSummary(
            @RequestParam(required = false) String activityId) {
        if (!isAvailable()) {
            return Result.success("Doris未启用", buildMockPresaleSummary());
        }
        try {
            return Result.success("查询成功", analyticsService.getPresaleSummary(activityId));
        } catch (Exception e) {
            log.error("getPresaleSummary error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/member/points-trend")
    @Operation(summary = "会员积分变化趋势", description = "近N天积分增加/消耗趋势（来自ODS层）")
    public Result<List<Map<String, Object>>> getMemberPointsTrend(
            @RequestParam(defaultValue = "30") int days) {
        if (!isAvailable()) {
            return Result.success("Doris未启用", Collections.emptyList());
        }
        try {
            return Result.success("查询成功", analyticsService.getMemberPointsTrend(days));
        } catch (Exception e) {
            log.error("getMemberPointsTrend error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/seckill/conversion")
    @Operation(summary = "秒杀活动转化率", description = "秒杀活动库存使用率、已售数量（来自ODS层）")
    public Result<List<Map<String, Object>>> getSeckillConversion() {
        if (!isAvailable()) {
            return Result.success("Doris未启用", buildMockSeckillConversion());
        }
        try {
            return Result.success("查询成功", analyticsService.getSeckillConversion());
        } catch (Exception e) {
            log.error("getSeckillConversion error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    // ======================== Holiday Demand Forecast ========================

    @GetMapping("/forecast/holiday-history")
    @Operation(summary = "节日历史销售数据", description = "查询近N年同节日档期的历史销售数据，作为预测基准")
    public Result<List<Map<String, Object>>> getHolidaySalesHistory(
            @RequestParam(defaultValue = "Spring Festival") String holiday,
            @RequestParam(defaultValue = "3") int years) {
        try {
            if (!isAvailable()) {
                return Result.success("Doris未启用(Mock模式)", analyticsService == null
                        ? buildMockHolidaySalesHistory(holiday, years)
                        : analyticsService.getHolidaySalesHistory(holiday, years));
            }
            return Result.success("查询成功", analyticsService.getHolidaySalesHistory(holiday, years));
        } catch (Exception e) {
            log.error("getHolidaySalesHistory error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/forecast/holiday-demand")
    @Operation(summary = "节日需求预测", description = "基于历史同期数据+增长率，预测下一个节日各SKU需求量")
    public Result<List<Map<String, Object>>> getHolidayDemandForecast(
            @RequestParam(defaultValue = "Spring Festival") String holiday) {
        if (!isAvailable()) {
            return Result.success("Doris未启用(Mock模式)", buildMockHolidayForecast(holiday));
        }
        try {
            return Result.success("查询成功", analyticsService.getHolidayDemandForecast(holiday));
        } catch (Exception e) {
            log.error("getHolidayDemandForecast error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/forecast/holiday-comparison")
    @Operation(summary = "节日对比分析", description = "近两年各月份销售峰值对比，识别节日档期规律")
    public Result<List<Map<String, Object>>> getHolidayComparison() {
        if (!isAvailable()) {
            return Result.success("Doris未启用(Mock模式)", buildMockHolidayComparison());
        }
        try {
            return Result.success("查询成功", analyticsService.getHolidayComparison());
        } catch (Exception e) {
            log.error("getHolidayComparison error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/forecast/stock-advice")
    @Operation(summary = "节日备货建议", description = "根据节日需求预测生成备货建议，包含SKU清单和置信度")
    public Result<Map<String, Object>> getHolidayStockAdvice(
            @RequestParam(defaultValue = "Spring Festival") String holiday) {
        if (!isAvailable()) {
            return Result.success("Doris未启用(Mock模式)", buildMockStockAdvice(holiday));
        }
        try {
            return Result.success("查询成功", analyticsService.getHolidayStockAdvice(holiday));
        } catch (Exception e) {
            log.error("getHolidayStockAdvice error", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    // ---- Mock helpers for holiday forecast ----

    private List<Map<String, Object>> buildMockHolidaySalesHistory(String holiday, int years) {
        List<Map<String, Object>> list = new java.util.ArrayList<>();
        double[] amounts = {1280000.0, 1050000.0, 890000.0};
        int[] counts = {1560, 1230, 980};
        for (int i = 0; i < Math.min(years, 3); i++) {
            Map<String, Object> row = new java.util.HashMap<>();
            row.put("year", 2026 - i);
            row.put("holiday_name", holiday);
            row.put("order_count", counts[i]);
            row.put("total_amount", amounts[i]);
            row.put("avg_order_value", Math.round(amounts[i] / counts[i] * 100.0) / 100.0);
            row.put("mock", true);
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildMockHolidayForecast(String holiday) {
        List<Map<String, Object>> list = new java.util.ArrayList<>();
        Object[][] products = {
            {"P001", "Premium Mutton Gift Box 5kg", 2600, 3120, 0.24, "HIGH"},
            {"P002", "Fresh Lamb Leg 2kg", 1800, 2196, 0.09, "HIGH"},
            {"P003", "Premium Beef Tenderloin 3kg", 1200, 1440, 0.22, "HIGH"},
            {"P004", "Organic Lamb Chops 1.5kg", 850, 1037, 0.18, "MEDIUM"},
            {"P005", "Holiday Gift Set Premium", 620, 741, 0.27, "MEDIUM"},
        };
        for (Object[] p : products) {
            Map<String, Object> row = new java.util.HashMap<>();
            row.put("product_code", p[0]);
            row.put("product_name", p[1]);
            row.put("last_year_qty", p[2]);
            row.put("forecast_qty", p[3]);
            row.put("growth_rate", p[4]);
            row.put("confidence", p[5]);
            row.put("holiday", holiday);
            row.put("mock", true);
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildMockHolidayComparison() {
        List<Map<String, Object>> list = new java.util.ArrayList<>();
        String[] months = {"2024-01", "2024-02", "2024-06", "2024-09", "2025-01", "2025-02", "2025-09"};
        double[] amounts = {680000, 1280000, 420000, 960000, 730000, 1450000, 1080000};
        int[] counts = {820, 1560, 510, 1180, 880, 1720, 1280};
        for (int i = 0; i < months.length; i++) {
            Map<String, Object> row = new java.util.HashMap<>();
            row.put("month", months[i]);
            row.put("order_count", counts[i]);
            row.put("total_amount", amounts[i]);
            row.put("peak_day_amount", amounts[i] * 0.12);
            row.put("mock", true);
            list.add(row);
        }
        return list;
    }

    private Map<String, Object> buildMockStockAdvice(String holiday) {
        Map<String, Object> advice = new java.util.HashMap<>();
        advice.put("holiday", holiday);
        advice.put("forecast_date", java.time.LocalDate.now().plusDays(30).toString());
        advice.put("total_sku_count", 8);
        advice.put("high_confidence_count", 3);
        advice.put("total_forecast_value", 2480000.0);
        advice.put("recommended_stock_buffer", "15%");
        advice.put("suggest", "Based on 8 SKUs historical data, recommend preparing stock 30 days in advance for " + holiday + " with 15% safety buffer.");
        advice.put("items", buildMockHolidayForecast(holiday));
        advice.put("mock", true);
        return advice;
    }

    // ======================== Mock data for new endpoints ========================

    private List<Map<String, Object>> buildMockPresaleSummary() {
        List<Map<String, Object>> list = new java.util.ArrayList<>();
        Object[][] data = {
            {"2026古尔邦节预售", "ACTIVE", 128, 76800.0, 230400.0},
            {"2026中秋礼盒预售", "UPCOMING", 0, 0.0, 0.0},
            {"2026春节大礼包预售", "COMPLETED", 560, 336000.0, 1008000.0},
        };
        for (Object[] d : data) {
            Map<String, Object> row = new java.util.HashMap<>();
            row.put("activity_name", d[0]);
            row.put("status", d[1]);
            row.put("order_count", d[2]);
            row.put("deposit_amount", d[3]);
            row.put("final_amount", d[4]);
            row.put("mock", true);
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildMockSeckillConversion() {
        List<Map<String, Object>> list = new java.util.ArrayList<>();
        Object[][] data = {
            {"秒杀活动A", 100, 87, 87.0},
            {"秒杀活动B", 200, 156, 78.0},
        };
        for (Object[] d : data) {
            Map<String, Object> row = new java.util.HashMap<>();
            row.put("activity_name", d[0]);
            row.put("total_stock", d[1]);
            row.put("sold_count", d[2]);
            row.put("conversion_rate", d[3]);
            row.put("mock", true);
            list.add(row);
        }
        return list;
    }

}

