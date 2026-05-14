package com.platform.module.sales.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 销售退货实体
 *
 * @author system
 * @since 2026-01-17
 */
@Data
@TableName("sales_return")
public class SalesReturn {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 退货单号 (格式: RTN+yyyyMMdd+4位序号)
     */
    private String returnNo;

    /**
     * 原销售订单ID
     */
    private Long orderId;

    /**
     * 原销售订单号
     */
    private String orderNo;

    /**
     * 原出库单ID
     */
    private Long deliveryId;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户编码
     */
    private String customerCode;

    /**
     * 客户名称（冗余）
     */
    private String customerName;

    /**
     * 退货法人主体ID
     */
    private Long legalEntityId;

    /**
     * 退货类型: 1-质量问题 2-订单错误 3-客户原因 4-其他
     */
    private Integer returnType;

    /**
     * 退货原因详细描述
     */
    private String returnReason;

    /**
     * 退货日期
     */
    private LocalDate returnDate;

    /**
     * 退货入库仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称（冗余）
     */
    private String warehouseName;

    /**
     * 退货总数量
     */
    private Integer totalQuantity;

    /**
     * 退货总金额
     */
    private BigDecimal totalAmount;

    /**
     * 退货状态: 0-待审核 1-已审核待入库 2-已入库 9-已取消
     */
    private Integer status;

    /**
     * 审核人
     */
    private String approveBy;

    /**
     * 审核时间
     */
    private LocalDateTime approveTime;

    /**
     * 审核意见
     */
    private String approveRemark;

    /**
     * 退款状态: 0-未退款 1-部分退款 2-全部退款
     */
    private Integer refundStatus;

    /**
     * 已退款金额
     */
    private BigDecimal refundAmount;

    /**
     * 退款时间
     */
    private LocalDateTime refundTime;

    /**
     * 是否需要质检: 0-否 1-是
     */
    private Integer needQualityCheck;

    /**
     * 质检状态: 0-待质检 1-质检中 2-质检完成
     */
    private Integer qualityCheckStatus;

    /**
     * 质检结果: 1-合格 2-不合格
     */
    private Integer qualityCheckResult;

    /**
     * 质检人
     */
    private String qualityCheckBy;

    /**
     * 质检时间
     */
    private LocalDateTime qualityCheckTime;

    /**
     * 备注说明
     */
    private String remark;

    /**
     * 附件URL（多个用逗号分隔）
     */
    @TableField(value = "attachment_urls")
    private String attachmentUrls;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 删除标记: 0-正常 1-已删除
     */
    @TableLogic
    private Integer deleted;
}
