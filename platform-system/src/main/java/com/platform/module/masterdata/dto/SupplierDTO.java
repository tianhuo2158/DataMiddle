package com.platform.module.masterdata.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 供应商数据传输对象
 *
 * @author platform
 * @since 2026-01-02
 */
@Data
@Schema(description = "供应商数据传输对象")
public class SupplierDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID(更新时必填)")
    private Long id;

    @Schema(description = "供应商编码", required = true, example = "SUP001")
    private String supplierCode;

    @Schema(description = "供应商名称", required = true, example = "XX原料供应商")
    private String supplierName;

    @Schema(description = "供应商类型: 1-原料供应商 2-加工厂 3-其他", required = true, example = "1")
    private Integer supplierType;

    @Schema(description = "联系人", example = "李四")
    private String contactPerson;

    @Schema(description = "联系电话", example = "13900139000")
    private String contactPhone;

    @Schema(description = "联系地址", example = "上海市浦东新区XX路XX号")
    private String contactAddress;

    @Schema(description = "开户行", example = "中国工商银行XX支行")
    private String bankName;

    @Schema(description = "银行账号", example = "6222021234567890")
    private String bankAccount;

    @Schema(description = "付款条款", example = "货到付款")
    private String paymentTerms;

    @Schema(description = "信用等级: 1-优秀 2-良好 3-一般 4-差", example = "3")
    private Integer creditRating;

    @Schema(description = "状态: 0-停用 1-启用", example = "1")
    private Integer status;

    @Schema(description = "备注")
    private String remark;
}
