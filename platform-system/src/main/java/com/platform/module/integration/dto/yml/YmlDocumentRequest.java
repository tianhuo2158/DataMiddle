package com.platform.module.integration.dto.yml;

import lombok.Data;
import java.util.List;

/**
 * 云牧联单据推送请求（中台 → 云牧联）
 * <p>
 * 涵盖以下单据类型：
 * <ul>
 *   <li>受托材料入库单（委外）- 胴体分配入云牧联</li>
 *   <li>调拨申请单         - 胴体/八分体要回</li>
 *   <li>领料入库单         - 辅料出库后通知云牧联</li>
 *   <li>物料主数据         - 商品主数据同步至云牧联</li>
 *   <li>工序报工单         - 锯骨称重数据回写云牧联</li>
 *   <li>礼盒加工单         - 礼盒装箱数据回写云牧联</li>
 *   <li>半成品调拨申请单   - 中台向云牧联申请半成品调拨</li>
 * </ul>
 */
@Data
public class YmlDocumentRequest {

    /**
     * 单据类型，枚举值：
     * ENTRUST_INBOUND    受托材料入库单（委外）
     * TRANSFER_APPLY     调拨申请单
     * MATERIAL_INBOUND   领料入库单
     * MASTER_DATA        物料主数据同步
     * PROCESS_REPORT     工序报工单
     * GIFT_BOX_REPORT    礼盒加工单
     * SEMI_TRANSFER      半成品调拨申请单
     */
    private String docType;

    /** 数据中心单据号（唯一标识，用于幂等判断） */
    private String srcDocNo;

    /** 云牧联目标单据号（回写时使用） */
    private String ymlDocNo;

    /** 机构编号（云牧联机构，如 "MXYLCK" 牧西原料仓） */
    private String jgbh;

    /** 机构名称 */
    private String jgmc;

    /** 来源仓库编号 */
    private String srcCkbh;

    /** 目标仓库编号 */
    private String destCkbh;

    /** 单据日期（yyyy-MM-dd） */
    private String djrq;

    /** 经手人编号 */
    private String jsr;

    /** 备注 */
    private String bz;

    /** 明细行 */
    private List<YmlDocumentItem> items;

    /** 关联工序任务单号（工序报工单专用） */
    private String taskDocNo;

    /** 关联礼盒工序任务（礼盒加工单专用） */
    private String giftBoxTaskNo;
}
