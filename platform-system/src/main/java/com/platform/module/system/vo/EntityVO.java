package com.platform.module.system.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 法人主体视图对象
 *
 * @author platform
 * @since 2026-01-02
 */
@Data
@Schema(description = "法人主体视图对象")
public class EntityVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "法人主体编码")
    private String entityCode;

    @Schema(description = "法人主体名称")
    private String entityName;

    @Schema(description = "主体类型")
    private Integer entityType;

    @Schema(description = "主体类型名称")
    private String entityTypeName;

    @Schema(description = "纳税人识别号")
    private String taxNo;

    @Schema(description = "法定代表人")
    private String legalPerson;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "注册地址")
    private String address;

    @Schema(description = "状态: 0-停用 1-启用")
    private Integer status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "更新人")
    private String updateBy;
}
