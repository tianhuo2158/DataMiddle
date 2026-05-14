package com.platform.module.sales.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售退货VO
 *
 * @author system
 * @since 2026-01-17
 */
@Data
@Schema(description = "销售退货信息")
public class SalesReturnVO {

    @Schema(description = "退货单ID")
    private Long id;

    @Schema(description = "退货单号")
    private String returnNo;

    @Schema(description = "原销售订单ID")
    private Long orderId;

    @Schema(description = "原销售订单号")
    private String orderNo;

    @Schema(description = "原出库单ID")
    private Long deliveryId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户编码")
    private String customerCode;

    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "退货类型: 1-质量问题 2-订单错误 3-客户原因 4-其他")
    private Integer returnType;

    @Schema(description = "退货类型名称")
    private String returnTypeName;

    @Schema(description = "退货原因")
    private String returnReason;

    @Schema(description = "退货日期")
    private LocalDate returnDate;

    @Schema(description = "退货入库仓库ID")
    private Long warehouseId;

    @Schema(description = "仓库名称")
    private String warehouseName;

    @Schema(description = "退货总数量")
    private Integer totalQuantity;

    @Schema(description = "退货总金额")
    private BigDecimal totalAmount;

    @Schema(description = "退货状态: 0-待审核 1-已审核待入库 2-已入库 9-已取消")
    private Integer status;

    @Schema(description = "退货状态名称")
    private String statusName;

    @Schema(description = "审核人")
    private String approveBy;

    @Schema(description = "审核时间")
    private LocalDateTime approveTime;

    @Schema(description = "审核意见")
    private String approveRemark;

    @Schema(description = "退款状态: 0-未退款 1-部分退款 2-全部退款")
    private Integer refundStatus;

    @Schema(description = "退款状态名称")
    private String refundStatusName;

    @Schema(description = "已退款金额")
    private BigDecimal refundAmount;

    @Schema(description = "退款时间")
    private LocalDateTime refundTime;

    @Schema(description = "是否需要质检")
    private Integer needQualityCheck;

    @Schema(description = "质检状态")
    private Integer qualityCheckStatus;

    @Schema(description = "质检状态名称")
    private String qualityCheckStatusName;

    @Schema(description = "质检结果")
    private Integer qualityCheckResult;

    @Schema(description = "质检结果名称")
    private String qualityCheckResultName;

    @Schema(description = "质检人")
    private String qualityCheckBy;

    @Schema(description = "质检时间")
    private LocalDateTime qualityCheckTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "附件URL列表")
    private List<String> attachmentUrls;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "退货明细列表")
    private List<SalesReturnItemVO> items;
}
