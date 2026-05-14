package com.platform.module.crm.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * B2B合同管理实体类
 */
@Data
@TableName("b2b_contract")
public class B2bContract implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 合同编号 */
    private String contractNo;

    /** 关联客户ID */
    private Long customerId;

    /** 客户编码 */
    private String customerCode;

    /** 客户名称 */
    private String customerName;

    /** 合同名称 */
    private String contractName;

    /** 合同类型: 1-年度框架合同 2-项目合同 3-补充协议 */
    private Integer contractType;

    /** 签订日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate signDate;

    /** 合同开始日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    /** 合同到期日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    /** 合同金额 */
    private BigDecimal contractAmount;

    /** 已履约金额 */
    private BigDecimal fulfilledAmount;

    /** 履约率(%) */
    private BigDecimal fulfillRate;

    /** 付款条件 */
    private String paymentTerms;

    /** 交货条件 */
    private String deliveryTerms;

    /** 状态: 1-草稿 2-执行中 3-已完成 4-已到期 5-已终止 */
    private Integer status;

    /** 我方签署人 */
    private String ourSigner;

    /** 对方签署人 */
    private String theirSigner;

    /** 合同文件URL */
    private String fileUrl;

    /** 是否自动续签 */
    private Integer autoRenew;

    /** 续签次数 */
    private Integer renewCount;

    /** 母合同编号 */
    private String parentContractNo;

    /** 备注 */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
