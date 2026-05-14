package com.platform.module.sales.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 物流配置实体类
 *
 * @author platform
 * @since 2026-02-10
 */
@Data
@TableName("tb_logistics_config")
@Schema(description = "物流配置")
public class LogisticsConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "配置ID")
    private Long id;

    @Schema(description = "物流公司编码")
    private String logisticsCode;

    @Schema(description = "物流公司名称")
    private String logisticsName;

    @Schema(description = "API地址")
    private String apiUrl;

    @Schema(description = "API密钥")
    private String apiKey;

    @Schema(description = "API秘钥")
    private String apiSecret;

    @Schema(description = "是否启用：1-启用，0-禁用")
    private Integer isEnabled;

    @Schema(description = "排序")
    private Integer sortOrder;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
