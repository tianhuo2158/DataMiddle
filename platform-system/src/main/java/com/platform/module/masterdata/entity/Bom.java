package com.platform.module.masterdata.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * BOM物料清单主表实体类
 *
 * @author platform
 * @since 2026-01-02
 */
@Data
@TableName("tb_bom")
public class Bom implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** BOM编码 */
    private String bomCode;

    /** 成品商品ID */
    private Long productId;

    /** 成品商品编码 */
    private String productCode;

    /** 成品商品名称 */
    private String productName;
    
    /** 法人主体编码 */
    private String legalEntityCode;

    /** BOM版本 */
    private String version;
    
    /** BOM版本号（数字） */
    private Integer bomVersion;

    /** 状态: 0-停用 1-启用 */
    private Integer status;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 创建人 */
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    /** 更新人 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    /** 逻辑删除 */
    @TableLogic
    private Integer isDeleted;
}
