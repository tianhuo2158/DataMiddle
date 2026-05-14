package com.platform.module.integration.service;

import com.platform.module.integration.dto.yml.YmlCallbackRequest;
import com.platform.module.integration.dto.yml.YmlDocumentRequest;
import com.platform.module.integration.dto.yml.YmlDocumentResult;

/**
 * 云牧联单据对接服务
 * <p>
 * 实现《数据集成（云牧联）蓝图-V1.1》定义的 8 个对接场景：
 * <pre>
 * 场景 2.1 胴体分配/回退：
 *   中台→云牧联: pushEntrustInbound（受托材料入库单）
 *   中台→云牧联: pushTransferApply（调拨申请单）
 *   云牧联→中台: receiveEntrustOutbound（受托材料出库单）
 *
 * 场景 2.2 生产成品入库：
 *   云牧联→中台: receiveProductionInbound（生产入库单）
 *   云牧联→中台: receiveProductionPicking（生产领料单）
 *   云牧联→中台: receiveOtherInbound（其他入库单）
 *   云牧联→中台: receiveOtherOutbound（其他出库单）
 *
 * 场景 2.3 辅料领用：
 *   云牧联→中台: receiveMaterialApply（用料申请单）
 *   云牧联→中台: receiveMaterialReturn（材料退库单）
 *   中台→云牧联: pushMaterialInbound（领料入库单）
 *
 * 场景 2.4 半成品调拨：
 *   中台→云牧联: pushSemiTransferApply（调拨申请单）
 *   云牧联→中台: receiveDistTransfer（分布式调拨单）
 *   云牧联→中台: receiveSemiInbound（半成品调拨入库单）
 *
 * 场景 2.5 主数据：
 *   中台→云牧联: pushMasterData（物料主数据）
 *
 * 场景 2.6 锯骨报工：
 *   云牧联→中台: receiveProcessTask（工序任务单）
 *   中台→云牧联: pushProcessReport（工序报工单）
 *
 * 场景 2.7 礼盒加工：
 *   中台→云牧联: pushGiftBoxReport（礼盒加工单）
 *
 * 场景 2.8 生产过程成本计算（与 2.2 相同接口，仅物料类型不同，复用 receiveProductionPicking/Inbound）
 * </pre>
 */
public interface YmlDocumentService {

    // ======================================================
    //  中台 → 云牧联  推送接口
    // ======================================================

    /**
     * 【场景2.1】推送受托材料入库单（委外）到云牧联
     * <p>胴体分配：旺店通胴体出库 → 云牧联牧西原料仓入库</p>
     *
     * @param req 单据请求，docType=ENTRUST_INBOUND
     * @return 推送结果（含云牧联返回单据号）
     */
    YmlDocumentResult pushEntrustInbound(YmlDocumentRequest req);

    /**
     * 【场景2.1】推送调拨申请单到云牧联
     * <p>胴体回退：中台向云牧联申请归还胴体或八分体</p>
     *
     * @param req 单据请求，docType=TRANSFER_APPLY
     */
    YmlDocumentResult pushTransferApply(YmlDocumentRequest req);

    /**
     * 【场景2.3】推送领料入库单到云牧联
     * <p>辅料出库后，通知云牧联确认包辅材/调料入库</p>
     *
     * @param req 单据请求，docType=MATERIAL_INBOUND
     */
    YmlDocumentResult pushMaterialInbound(YmlDocumentRequest req);

    /**
     * 【场景2.4】推送半成品调拨申请单到云牧联
     * <p>前置仓礼盒组装缺货时，申请从云牧联半成品库调拨</p>
     *
     * @param req 单据请求，docType=SEMI_TRANSFER
     */
    YmlDocumentResult pushSemiTransferApply(YmlDocumentRequest req);

    /**
     * 【场景2.5】推送物料主数据到云牧联
     * <p>商品主数据新增或变更时同步至云牧联</p>
     *
     * @param req 单据请求，docType=MASTER_DATA
     */
    YmlDocumentResult pushMasterData(YmlDocumentRequest req);

    /**
     * 【场景2.6】推送工序报工单到云牧联
     * <p>锯骨称重计数完成后，将部位-数量-重量信息回写云牧联</p>
     *
     * @param req 单据请求，docType=PROCESS_REPORT，含 taskDocNo
     */
    YmlDocumentResult pushProcessReport(YmlDocumentRequest req);

    /**
     * 【场景2.7】推送礼盒加工单到云牧联
     * <p>礼盒装箱分部位称重完成后，将数据回写云牧联礼盒加工单</p>
     *
     * @param req 单据请求，docType=GIFT_BOX_REPORT，含 giftBoxTaskNo
     */
    YmlDocumentResult pushGiftBoxReport(YmlDocumentRequest req);

    // ======================================================
    //  云牧联 → 中台  接收接口
    // ======================================================

    /**
     * 【场景2.1】接收云牧联推送的受托材料出库单（委外）
     * <p>胴体回退确认：云牧联确认出库 → 中台执行委外成品入库</p>
     *
     * @param req 回调请求，docType=ENTRUST_OUTBOUND
     */
    YmlDocumentResult receiveEntrustOutbound(YmlCallbackRequest req);

    /**
     * 【场景2.2】接收云牧联推送的生产入库单
     * <p>礼盒/小产品/调料成品入库，materialType=FINISHED/WASTE</p>
     *
     * @param req 回调请求，docType=PROD_INBOUND
     */
    YmlDocumentResult receiveProductionInbound(YmlCallbackRequest req);

    /**
     * 【场景2.2 & 2.8】接收云牧联推送的生产领料单
     * <p>生产过程领料，用于计算生产成本投入</p>
     *
     * @param req 回调请求，docType=PROD_PICKING
     */
    YmlDocumentResult receiveProductionPicking(YmlCallbackRequest req);

    /**
     * 【场景2.2】接收云牧联推送的其他入库单
     * <p>调拨/形态转换/盘点/组装-拆卸入库</p>
     *
     * @param req 回调请求，docType=OTHER_INBOUND
     */
    YmlDocumentResult receiveOtherInbound(YmlCallbackRequest req);

    /**
     * 【场景2.2】接收云牧联推送的其他出库单
     * <p>调拨/形态转换/盘点/组装-拆卸出库</p>
     *
     * @param req 回调请求，docType=OTHER_OUTBOUND
     */
    YmlDocumentResult receiveOtherOutbound(YmlCallbackRequest req);

    /**
     * 【场景2.3】接收云牧联推送的用料申请单
     * <p>云牧联生产过程包辅材/调料领料申请 → 中台执行出库</p>
     *
     * @param req 回调请求，docType=MATERIAL_APPLY
     */
    YmlDocumentResult receiveMaterialApply(YmlCallbackRequest req);

    /**
     * 【场景2.3】接收云牧联推送的材料退库单
     * <p>包辅材/调料退库 → 中台执行行政仓入库</p>
     *
     * @param req 回调请求，docType=MATERIAL_RETURN
     */
    YmlDocumentResult receiveMaterialReturn(YmlCallbackRequest req);

    /**
     * 【场景2.4】接收云牧联推送的分布式调拨单
     * <p>半成品调拨确认 → 中台生成分布式调拨单</p>
     *
     * @param req 回调请求，docType=DIST_TRANSFER
     */
    YmlDocumentResult receiveDistTransfer(YmlCallbackRequest req);

    /**
     * 【场景2.4】接收云牧联推送的半成品调拨入库单
     * <p>半成品到达确认 → 中台WMS原料仓入库</p>
     *
     * @param req 回调请求，docType=SEMI_INBOUND
     */
    YmlDocumentResult receiveSemiInbound(YmlCallbackRequest req);

    /**
     * 【场景2.6】接收云牧联推送的工序任务单
     * <p>下发锯骨工序任务 → 中台终端展示任务信息</p>
     *
     * @param req 回调请求，docType=PROCESS_TASK
     */
    YmlDocumentResult receiveProcessTask(YmlCallbackRequest req);
}
