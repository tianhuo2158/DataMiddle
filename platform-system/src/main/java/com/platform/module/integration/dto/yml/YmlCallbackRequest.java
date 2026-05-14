package com.platform.module.integration.dto.yml;

import lombok.Data;
import java.util.List;

/**
 * 云牧联推送到数据中心的单据回调请求体
 * <p>
 * 涵盖以下单据类型（云牧联 → 中台）：
 * <ul>
 *   <li>受托材料出库单（委外）- 胴体回退确认</li>
 *   <li>生产入库单             - 礼盒/小产品/调料成品入库</li>
 *   <li>生产领料单             - 生产过程领料（成本计算）</li>
 *   <li>其他入库单             - 调拨/形态转换/盘点</li>
 *   <li>其他出库单             - 调拨/形态转换/盘点</li>
 *   <li>用料申请单             - 包辅材领料申请</li>
 *   <li>材料退库单             - 包辅材退库</li>
 *   <li>分布式调拨单           - 半成品调拨确认</li>
 *   <li>半成品调拨入库单       - 半成品调拨入库确认</li>
 *   <li>工序任务单             - 下发锯骨工序任务</li>
 * </ul>
 */
@Data
public class YmlCallbackRequest {

    /**
     * 单据类型，枚举值：
     * ENTRUST_OUTBOUND      受托材料出库单（委外）
     * PROD_INBOUND          生产入库单
     * PROD_PICKING          生产领料单
     * OTHER_INBOUND         其他入库单
     * OTHER_OUTBOUND        其他出库单
     * MATERIAL_APPLY        用料申请单
     * MATERIAL_RETURN       材料退库单
     * DIST_TRANSFER         分布式调拨单
     * SEMI_INBOUND          半成品调拨入库单
     * PROCESS_TASK          工序任务单
     */
    private String docType;

    /** 云牧联单据号 */
    private String ymlDocNo;

    /** 数据中心关联单据号（可选，回调关联用） */
    private String srcDocNo;

    /** 机构编号 */
    private String jgbh;

    /** 机构名称 */
    private String jgmc;

    /** 仓库编号 */
    private String ckbh;

    /** 仓库名称 */
    private String ckmc;

    /** 单据日期（yyyy-MM-dd） */
    private String djrq;

    /** 单据状态（0-草稿 1-审核通过 2-作废） */
    private Integer status;

    /** 备注 */
    private String bz;

    /** 明细行 */
    private List<YmlDocumentItem> items;

    /** 物料类型（生产单据：FINISHED-成品 WASTE-废料 MATERIAL-原料） */
    private String materialType;

    /** 工序名称（工序任务单专用） */
    private String processName;

    /** 工序任务计划日期（工序任务单专用，yyyy-MM-dd） */
    private String taskDate;
}
