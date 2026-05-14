package com.platform.module.integration.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.integration.dto.yml.YmlCallbackRequest;
import com.platform.module.integration.dto.yml.YmlDocumentRequest;
import com.platform.module.integration.dto.yml.YmlDocumentResult;
import com.platform.module.integration.entity.ProcessTask;
import com.platform.module.integration.mapper.ProcessTaskMapper;
import com.platform.module.integration.service.YmlDocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 云牧联单据对接接口
 * <p>
 * 实现《数据集成（云牧联）蓝图-V1.1》定义的 8 个对接场景：
 * <p>
 * ┌─────────────────────────────────────────────────────────────────────┐
 * │  中台 → 云牧联（主动推送）         /integration/yml/doc/push/**      │
 * ├─────────────────────────────────────────────────────────────────────┤
 * │  云牧联 → 中台（被动接收回调）     /integration/yml/doc/receive/**   │
 * └─────────────────────────────────────────────────────────────────────┘
 * <p>
 * 与 YmlIntegrationController（SOAP直读）的分工：
 *   - YmlIntegrationController：SOAP IHyServer 直读数据库（主数据查询、库存查询）
 *   - YmlDocumentController：REST API 单据推送/接收（业务单据流转）
 */
@Slf4j
@RestController
@RequestMapping("/integration/yml/doc")
@RequiredArgsConstructor
@Tag(name = "云牧联单据对接", description = "云牧联ERP单据推送与接收（蓝图V1.1全8个场景）")
public class YmlDocumentController {

    private final YmlDocumentService ymlDocumentService;
    private final ProcessTaskMapper processTaskMapper;

    // ============================================================
    //  中台 → 云牧联  推送接口
    // ============================================================

    @PostMapping("/push/entrust-inbound")
    @Operation(
        summary = "【场景2.1】推送受托材料入库单（委外）→ 云牧联",
        description = "胴体分配：旺店通胴体出库 → 云牧联牧西原料仓入库。docType=ENTRUST_INBOUND"
    )
    public Result<YmlDocumentResult> pushEntrustInbound(@RequestBody YmlDocumentRequest req) {
        YmlDocumentResult result = ymlDocumentService.pushEntrustInbound(req);
        return result.isSuccess()
                ? Result.success("受托材料入库单推送成功", result)
                : Result.fail("推送失败: " + result.getMessage());
    }

    @PostMapping("/push/transfer-apply")
    @Operation(
        summary = "【场景2.1】推送调拨申请单 → 云牧联",
        description = "胴体回退：中台向云牧联申请归还胴体或八分体。docType=TRANSFER_APPLY"
    )
    public Result<YmlDocumentResult> pushTransferApply(@RequestBody YmlDocumentRequest req) {
        YmlDocumentResult result = ymlDocumentService.pushTransferApply(req);
        return result.isSuccess()
                ? Result.success("调拨申请单推送成功", result)
                : Result.fail("推送失败: " + result.getMessage());
    }

    @PostMapping("/push/material-inbound")
    @Operation(
        summary = "【场景2.3】推送领料入库单 → 云牧联",
        description = "辅料出库后通知云牧联确认包辅材/调料入库。docType=MATERIAL_INBOUND"
    )
    public Result<YmlDocumentResult> pushMaterialInbound(@RequestBody YmlDocumentRequest req) {
        YmlDocumentResult result = ymlDocumentService.pushMaterialInbound(req);
        return result.isSuccess()
                ? Result.success("领料入库单推送成功", result)
                : Result.fail("推送失败: " + result.getMessage());
    }

    @PostMapping("/push/semi-transfer-apply")
    @Operation(
        summary = "【场景2.4】推送半成品调拨申请单 → 云牧联",
        description = "前置仓礼盒组装缺货时，向云牧联半成品库申请调拨。docType=SEMI_TRANSFER"
    )
    public Result<YmlDocumentResult> pushSemiTransferApply(@RequestBody YmlDocumentRequest req) {
        YmlDocumentResult result = ymlDocumentService.pushSemiTransferApply(req);
        return result.isSuccess()
                ? Result.success("半成品调拨申请单推送成功", result)
                : Result.fail("推送失败: " + result.getMessage());
    }

    @PostMapping("/push/master-data")
    @Operation(
        summary = "【场景2.5】推送物料主数据 → 云牧联",
        description = "商品主数据新增或变更时同步至云牧联。docType=MASTER_DATA"
    )
    public Result<YmlDocumentResult> pushMasterData(@RequestBody YmlDocumentRequest req) {
        YmlDocumentResult result = ymlDocumentService.pushMasterData(req);
        return result.isSuccess()
                ? Result.success("物料主数据推送成功", result)
                : Result.fail("推送失败: " + result.getMessage());
    }

    @PostMapping("/push/process-report")
    @Operation(
        summary = "【场景2.6】推送工序报工单 → 云牧联",
        description = "锯骨称重计数完成后，将部位-数量-重量信息回写云牧联工序报工单。docType=PROCESS_REPORT，需填 taskDocNo"
    )
    public Result<YmlDocumentResult> pushProcessReport(@RequestBody YmlDocumentRequest req) {
        YmlDocumentResult result = ymlDocumentService.pushProcessReport(req);
        return result.isSuccess()
                ? Result.success("工序报工单推送成功", result)
                : Result.fail("推送失败: " + result.getMessage());
    }

    @PostMapping("/push/giftbox-report")
    @Operation(
        summary = "【场景2.7】推送礼盒加工单 → 云牧联",
        description = "礼盒装箱分部位称重完成后，将数据回写云牧联礼盒加工单。docType=GIFT_BOX_REPORT，需填 giftBoxTaskNo"
    )
    public Result<YmlDocumentResult> pushGiftBoxReport(@RequestBody YmlDocumentRequest req) {
        YmlDocumentResult result = ymlDocumentService.pushGiftBoxReport(req);
        return result.isSuccess()
                ? Result.success("礼盒加工单推送成功", result)
                : Result.fail("推送失败: " + result.getMessage());
    }

    // ============================================================
    //  云牧联 → 中台  接收端点（云牧联主动回调）
    // ============================================================

    @PostMapping("/receive/entrust-outbound")
    @Operation(
        summary = "【场景2.1】接收受托材料出库单（委外）← 云牧联",
        description = "胴体回退确认：云牧联确认出库后推送至中台，中台执行委外成品入库流程"
    )
    public Result<YmlDocumentResult> receiveEntrustOutbound(@RequestBody YmlCallbackRequest req) {
        log.info("[YML接收] 受托材料出库单 ymlDocNo={}", req.getYmlDocNo());
        YmlDocumentResult result = ymlDocumentService.receiveEntrustOutbound(req);
        return Result.success("接收成功", result);
    }

    @PostMapping("/receive/production-inbound")
    @Operation(
        summary = "【场景2.2 & 2.8】接收生产入库单 ← 云牧联",
        description = "礼盒/小产品/调料成品入库（materialType=FINISHED 成品 / WASTE 废料）。触发成品仓入库与生产成本核算"
    )
    public Result<YmlDocumentResult> receiveProductionInbound(@RequestBody YmlCallbackRequest req) {
        log.info("[YML接收] 生产入库单 ymlDocNo={} materialType={}", req.getYmlDocNo(), req.getMaterialType());
        YmlDocumentResult result = ymlDocumentService.receiveProductionInbound(req);
        return Result.success("接收成功", result);
    }

    @PostMapping("/receive/production-picking")
    @Operation(
        summary = "【场景2.2 & 2.8】接收生产领料单 ← 云牧联",
        description = "生产过程领料单，用于创建生产物料投入单和计算生产成本"
    )
    public Result<YmlDocumentResult> receiveProductionPicking(@RequestBody YmlCallbackRequest req) {
        log.info("[YML接收] 生产领料单 ymlDocNo={}", req.getYmlDocNo());
        YmlDocumentResult result = ymlDocumentService.receiveProductionPicking(req);
        return Result.success("接收成功", result);
    }

    @PostMapping("/receive/other-inbound")
    @Operation(
        summary = "【场景2.2】接收其他入库单 ← 云牧联",
        description = "成品仓调拨/形态转换/盘点/组装入库"
    )
    public Result<YmlDocumentResult> receiveOtherInbound(@RequestBody YmlCallbackRequest req) {
        log.info("[YML接收] 其他入库单 ymlDocNo={}", req.getYmlDocNo());
        YmlDocumentResult result = ymlDocumentService.receiveOtherInbound(req);
        return Result.success("接收成功", result);
    }

    @PostMapping("/receive/other-outbound")
    @Operation(
        summary = "【场景2.2】接收其他出库单 ← 云牧联",
        description = "成品仓调拨/形态转换/盘点/拆卸出库"
    )
    public Result<YmlDocumentResult> receiveOtherOutbound(@RequestBody YmlCallbackRequest req) {
        log.info("[YML接收] 其他出库单 ymlDocNo={}", req.getYmlDocNo());
        YmlDocumentResult result = ymlDocumentService.receiveOtherOutbound(req);
        return Result.success("接收成功", result);
    }

    @PostMapping("/receive/material-apply")
    @Operation(
        summary = "【场景2.3】接收用料申请单 ← 云牧联",
        description = "云牧联生产过程申请包辅材/调料，中台在行政仓执行出库"
    )
    public Result<YmlDocumentResult> receiveMaterialApply(@RequestBody YmlCallbackRequest req) {
        log.info("[YML接收] 用料申请单 ymlDocNo={}", req.getYmlDocNo());
        YmlDocumentResult result = ymlDocumentService.receiveMaterialApply(req);
        return Result.success("接收成功", result);
    }

    @PostMapping("/receive/material-return")
    @Operation(
        summary = "【场景2.3】接收材料退库单 ← 云牧联",
        description = "包辅材/调料退库，中台在行政仓执行入库"
    )
    public Result<YmlDocumentResult> receiveMaterialReturn(@RequestBody YmlCallbackRequest req) {
        log.info("[YML接收] 材料退库单 ymlDocNo={}", req.getYmlDocNo());
        YmlDocumentResult result = ymlDocumentService.receiveMaterialReturn(req);
        return Result.success("接收成功", result);
    }

    @PostMapping("/receive/dist-transfer")
    @Operation(
        summary = "【场景2.4】接收分布式调拨单 ← 云牧联",
        description = "半成品调拨确认，中台生成分布式调拨单"
    )
    public Result<YmlDocumentResult> receiveDistTransfer(@RequestBody YmlCallbackRequest req) {
        log.info("[YML接收] 分布式调拨单 ymlDocNo={}", req.getYmlDocNo());
        YmlDocumentResult result = ymlDocumentService.receiveDistTransfer(req);
        return Result.success("接收成功", result);
    }

    @PostMapping("/receive/semi-inbound")
    @Operation(
        summary = "【场景2.4】接收半成品调拨入库单 ← 云牧联",
        description = "半成品到达确认，中台 WMS 原料仓入库"
    )
    public Result<YmlDocumentResult> receiveSemiInbound(@RequestBody YmlCallbackRequest req) {
        log.info("[YML接收] 半成品调拨入库单 ymlDocNo={}", req.getYmlDocNo());
        YmlDocumentResult result = ymlDocumentService.receiveSemiInbound(req);
        return Result.success("接收成功", result);
    }

    @PostMapping("/receive/process-task")
    @Operation(
        summary = "【场景2.6】接收工序任务单 ← 云牧联",
        description = "云牧联下发锯骨工序任务，中台推送至操作终端展示"
    )
    public Result<YmlDocumentResult> receiveProcessTask(@RequestBody YmlCallbackRequest req) {
        log.info("[YML接收] 工序任务单 ymlDocNo={} processName={}", req.getYmlDocNo(), req.getProcessName());
        YmlDocumentResult result = ymlDocumentService.receiveProcessTask(req);
        return Result.success("接收成功", result);
    }

    // ============================================================
    //  工序任务单查询（数据中心展示）
    // ============================================================

    @GetMapping("/process-tasks")
    @Operation(summary = "查询工序任务单列表", description = "分页查询从云牧联接收的工序任务单")
    public Result<IPage<ProcessTask>> getProcessTasks(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String processName,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<ProcessTask> wrapper = new LambdaQueryWrapper<ProcessTask>()
                .eq(ProcessTask::getIsDeleted, 0)
                .like(StringUtils.hasText(processName), ProcessTask::getProcessName, processName)
                .eq(status != null, ProcessTask::getStatus, status)
                .orderByDesc(ProcessTask::getCreateTime);
        IPage<ProcessTask> page = processTaskMapper.selectPage(new Page<>(current, size), wrapper);
        return Result.success(page);
    }

    @GetMapping("/process-tasks/stats")
    @Operation(summary = "工序任务单统计", description = "统计各状态工序任务单数量")
    public Result<java.util.Map<String, Long>> getProcessTaskStats() {
        java.util.Map<String, Long> stats = new java.util.LinkedHashMap<>();
        stats.put("total", processTaskMapper.selectCount(
                new LambdaQueryWrapper<ProcessTask>().eq(ProcessTask::getIsDeleted, 0)));
        stats.put("pending", processTaskMapper.selectCount(
                new LambdaQueryWrapper<ProcessTask>().eq(ProcessTask::getIsDeleted, 0).eq(ProcessTask::getStatus, 0)));
        stats.put("running", processTaskMapper.selectCount(
                new LambdaQueryWrapper<ProcessTask>().eq(ProcessTask::getIsDeleted, 0).eq(ProcessTask::getStatus, 1)));
        stats.put("completed", processTaskMapper.selectCount(
                new LambdaQueryWrapper<ProcessTask>().eq(ProcessTask::getIsDeleted, 0).eq(ProcessTask::getStatus, 2)));
        stats.put("cancelled", processTaskMapper.selectCount(
                new LambdaQueryWrapper<ProcessTask>().eq(ProcessTask::getIsDeleted, 0).eq(ProcessTask::getStatus, 3)));
        return Result.success(stats);
    }
}
