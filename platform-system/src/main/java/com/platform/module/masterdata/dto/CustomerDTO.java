package com.platform.module.masterdata.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 客户数据传输对象
 *
 * @author platform
 * @since 2026-01-02
 */
@Data
@Schema(description = "客户数据传输对象")
public class CustomerDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID(更新时必填)")
    private Long id;

    @Schema(description = "客户编码", required = true, example = "CUS001")
    private String customerCode;

    @Schema(description = "客户名称", required = true, example = "张三的店")
    private String customerName;

    @Schema(description = "客户类型: 1-线下门店 2-线上客户 3-经销商 4-其他", required = true, example = "1")
    private Integer customerType;

    @Schema(description = "联系人", example = "张三")
    private String contactPerson;

    @Schema(description = "联系电话", example = "13800138000")
    private String contactPhone;

    @Schema(description = "联系地址", example = "北京市朝阳区XX路XX号")
    private String contactAddress;

    @Schema(description = "省", example = "北京")
    private String province;

    @Schema(description = "市", example = "北京")
    private String city;

    @Schema(description = "区", example = "朝阳区")
    private String district;

    @Schema(description = "信用额度", example = "100000.00")
    private BigDecimal creditLimit;

    @Schema(description = "状态: 0-停用 1-启用", example = "1")
    private Integer status;

    @Schema(description = "同步到旺店通: 0-否 1-是", example = "0")
    private Integer syncToWdt;

    @Schema(description = "同步到WMS: 0-否 1-是", example = "0")
    private Integer syncToWms;

    @Schema(description = "备注")
    private String remark;
}
