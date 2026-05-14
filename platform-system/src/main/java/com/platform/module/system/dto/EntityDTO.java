package com.platform.module.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 法人主体数据传输对象
 *
 * @author platform
 * @since 2026-01-02
 */
@Data
@Schema(description = "法人主体数据传输对象")
public class EntityDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID(更新时必填)")
    private Long id;

    @Schema(description = "法人主体编码", required = true, example = "ENTITY001")
    private String entityCode;

    @Schema(description = "法人主体名称", required = true, example = "北京XX食品有限公司")
    private String entityName;

    @Schema(description = "主体类型: 1-生产型 2-贸易型", required = true, example = "1")
    private Integer entityType;

    @Schema(description = "纳税人识别号", example = "91110000MA001234XX")
    private String taxNo;

    @Schema(description = "法定代表人", example = "张三")
    private String legalPerson;

    @Schema(description = "联系电话", example = "010-12345678")
    private String contactPhone;

    @Schema(description = "注册地址", example = "北京市朝阳区XX路XX号")
    private String address;

    @Schema(description = "状态: 0-停用 1-启用", example = "1")
    private Integer status;
}
