package com.platform.module.integration.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 集成系统配置属性
 * 重构说明（2026-03-31）：
 *   - 原 WdtConfig 已废弃（旺店通合作终止），保留存档兼容
 *   - 新增 OmsConfig / PosConfig / TmsConfig 通用配置
 *   - 实际生产环境推荐通过 tb_integration_config 数据库表管理，
 *     此处的 application.yml 配置作为默认值/测试环境快捷配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "integration")
public class IntegrationProperties {

    /**
     * WMS 通用配置（适配任意 WMS 供应商）
     */
    private AdapterConfig wms = new AdapterConfig();

    /**
     * OMS 通用配置（适配马帮/旺店通/店小秘等）
     */
    private AdapterConfig oms = new AdapterConfig();

    /**
     * POS 通用配置（适配有赞/科脉/客如云等，原科脉硬编码已废弃）
     */
    private AdapterConfig pos = new AdapterConfig();

    /**
     * TMS 通用配置（快递鸟聚合/顺丰/菜鸟等）
     */
    private AdapterConfig tms = new AdapterConfig();

    /**
     * 云牧联配置（保持原有逻辑，内部自研对接）
     */
    private YmlConfig yml = new YmlConfig();

    /**
     * 旺店通配置（已废弃，存档兼容，勿新增使用）
     * @deprecated 旺店通合作终止，请使用 oms 配置接入新 OMS
     */
    @Deprecated
    private WdtConfig wdt = new WdtConfig();

    // ==================== 通用 Adapter 配置 ====================

    /**
     * 通用适配器配置（WMS / OMS / POS / TMS 共用此结构）
     */
    @Data
    public static class AdapterConfig {
        /** 当前启用的供应商编码（对应 Adapter.getProviderCode()） */
        private String providerCode;
        /** API 基础地址 */
        private String baseUrl;
        /** AppKey */
        private String appKey;
        /** AppSecret */
        private String appSecret;
        /** 是否启用 */
        private Boolean enabled = false;
        /** 同步间隔（分钟），0=仅回调 */
        private Integer syncInterval = 5;

        /** 兼容旧代码的 getApiUrl() 方法 */
        public String getApiUrl() {
            return baseUrl;
        }
    }

    // ==================== 原有配置保留（兼容旧代码）====================

    /**
     * 云牧联配置（内部自研屠宰ERP，继续使用）
     */
    @Data
    public static class YmlConfig {
        private String baseUrl;
        private String productSyncUrl;
        private String productionTaskUrl;
        private String appKey;
        private String appSecret;
        private Boolean enabled = true;

        public String getApiUrl() {
            return baseUrl;
        }
    }

    /**
     * 旺店通配置（已废弃，仅存档）
     * @deprecated
     */
    @Deprecated
    @Data
    public static class WdtConfig {
        private String baseUrl;
        private String productSyncUrl;
        private String appKey;
        private String appSecret;
        private Boolean enabled = false;   // 默认禁用

        public String getApiUrl() {
            return baseUrl;
        }
    }

    // ==================== 向下兼容方法 ====================

    /**
     * 向下兼容：旧代码调用 getWms() 时返回原 WmsConfig 结构
     * WmsIntegrationServiceImpl 中的 integrationProperties.getWms().getApiUrl() 仍然有效
     */
    public AdapterConfig getWms() {
        return wms;
    }
}
