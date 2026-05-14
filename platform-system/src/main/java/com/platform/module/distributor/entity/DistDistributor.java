package com.platform.module.distributor.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("dist_distributor")
@Schema(description = "分销商实体")
public class DistDistributor {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "分销商编码")
    private String distributorCode;

    @Schema(description = "分销商名称")
    private String distributorName;

    @Schema(description = "类型:1-一级代理 2-二级代理 3-零售商")
    private Integer distributorType;

    @Schema(description = "联系人")
    private String contactPerson;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "邮箱")
    private String contactEmail;

    @Schema(description = "省")
    private String province;

    @Schema(description = "市")
    private String city;

    @Schema(description = "区")
    private String district;

    @Schema(description = "详细地址")
    private String address;

    @Schema(description = "纳税人识别号")
    private String taxNo;

    @Schema(description = "开户行")
    private String bankName;

    @Schema(description = "银行账号")
    private String bankAccount;

    @Schema(description = "信用额度")
    private BigDecimal creditLimit;

    @Schema(description = "已用额度")
    private BigDecimal usedCredit;

    @Schema(description = "可用额度")
    private BigDecimal availableCredit;

    @Schema(description = "账期:1-15天 2-30天 3-60天")
    private Integer paymentTerm;

    @Schema(description = "账期天数")
    private Integer paymentTermDays;

    @Schema(description = "价格等级:1-一级价 2-二级价 3-三级价")
    private Integer priceLevel;

    @Schema(description = "订单总数")
    private Integer totalOrders;

    @Schema(description = "累计采购金额")
    private BigDecimal totalAmount;

    @Schema(description = "应收账款总额")
    private BigDecimal totalReceivable;

    @Schema(description = "登录账号")
    private String username;

    @TableField(select = false)
    @Schema(description = "登录密码(BCrypt加密)", accessMode = Schema.AccessMode.WRITE_ONLY)
    private String password;

    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;

    @Schema(description = "状态:1-正常 0-停用")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    private String createBy;
    private String updateBy;

    @TableLogic
    private Integer isDeleted;
}
