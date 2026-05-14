package com.platform.module.integration.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 外部系统集成配置表实体
 * 对应数据库表：tb_integration_config
 * 每行代表一个接入的外部系统（一个WMS供应商、一个OMS等）
 */
@Data
@TableName("tb_integration_config")
public class IntegrationConfig {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 系统类型：WMS / OMS / POS / TMS
     */
    private String systemType;

    /**
     * 供应商编码（唯一标识适配器实现）
     * 示例：generic_wms / yiwei_wms / mabang_oms / kema_pos / kuaidi100
     */
    private String providerCode;

    /**
     * 供应商名称（展示用）
     * 示例：通用HTTP WMS / 易微WMS / 马帮ERP / 科脉POS / 快递100
     */
    private String providerName;

    /**
     * API基础地址
     */
    private String apiBaseUrl;

    /**
     * AppKey / ClientId
     */
    private String appKey;

    /**
     * AppSecret / ClientSecret（加密存储）
     */
    private String appSecret;

    /**
     * 扩展配置（JSON格式，各供应商自定义参数）
     * 示例：{"shopId":"123","version":"v2","signType":"MD5","callbackToken":"abc"}
     */
    private String extraConfig;

    /**
     * 启用状态：0禁用 1启用
     */
    private Integer status;

    /**
     * 自动同步间隔（分钟），0表示不自动同步只接收回调
     */
    private Integer syncInterval;

    /**
     * 最后一次同步时间
     */
    private LocalDateTime lastSyncTime;

    /**
     * 最后一次同步结果：SUCCESS / FAILED / PARTIAL
     */
    private String lastSyncResult;

    /**
     * 备注（记录接入的具体供应商联系人、合同编号等）
     */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
