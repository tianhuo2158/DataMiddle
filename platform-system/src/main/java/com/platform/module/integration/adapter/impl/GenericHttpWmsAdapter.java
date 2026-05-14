package com.platform.module.integration.adapter.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.common.util.HttpClientUtil;
import com.platform.module.integration.adapter.WmsAdapter;
import com.platform.module.integration.config.IntegrationProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 通用HTTP WMS适配器（默认实现）
 * 适用于：任何提供 REST/HTTP API 的 WMS 供应商
 * 接入新供应商只需修改 application.yml 中 integration.wms 配置即可
 *
 * 替换说明：原 WmsIntegrationServiceImpl 中的硬编码HTTP调用已迁移至此处
 * 如供应商有特殊协议（SOAP/定制签名），可新建子类覆盖对应方法
 */
@Slf4j
@Component("genericHttpWmsAdapter")
public class GenericHttpWmsAdapter implements WmsAdapter {

    @Autowired
    private IntegrationProperties integrationProperties;

    @Autowired
    private HttpClientUtil httpClientUtil;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getProviderCode() {
        String code = integrationProperties.getWms().getProviderCode();
        return code != null ? code : "generic_http_wms";
    }

    @Override
    public String getProviderName() {
        return "通用HTTP WMS";
    }

    @Override
    public boolean testConnection() {
        try {
            String url = integrationProperties.getWms().getApiUrl();
            if (url == null || url.isEmpty()) {
                log.warn("[WMS] API地址未配置，跳过连通性测试");
                return false;
            }
            String response = httpClientUtil.get(url + "/health");
            return response != null;
        } catch (Exception e) {
            log.error("[WMS] 连通性测试失败: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public AdapterResult syncProduct(String productCode, String productName,
                                     String unit, Map<String, Object> extraFields) {
        try {
            String url = integrationProperties.getWms().getApiUrl() + "/api/product/sync";
            Map<String, Object> params = buildBaseParams();
            params.put("productCode", productCode);
            params.put("productName", productName);
            params.put("unit", unit);
            if (extraFields != null) params.putAll(extraFields);

            log.info("[WMS] 同步商品: productCode={}", productCode);
            String response = httpClientUtil.post(url, params);
            return parseResult(response);
        } catch (Exception e) {
            log.error("[WMS] 同步商品失败: productCode={}, error={}", productCode, e.getMessage());
            return AdapterResult.fail(e.getMessage());
        }
    }

    @Override
    public AdapterResult batchSyncProducts(List<Map<String, Object>> products) {
        try {
            String url = integrationProperties.getWms().getApiUrl() + "/api/product/batch-sync";
            Map<String, Object> params = buildBaseParams();
            params.put("products", products);

            log.info("[WMS] 批量同步商品: count={}", products.size());
            String response = httpClientUtil.post(url, params);
            return parseResult(response);
        } catch (Exception e) {
            log.error("[WMS] 批量同步商品失败: count={}, error={}", products.size(), e.getMessage());
            return AdapterResult.fail(e.getMessage());
        }
    }

    @Override
    public AdapterResult pushInboundOrder(Map<String, Object> inboundOrder) {
        try {
            String url = integrationProperties.getWms().getApiUrl() + "/api/inbound/create";
            Map<String, Object> params = buildBaseParams();
            params.putAll(inboundOrder);

            log.info("[WMS] 推送入库单: orderNo={}", inboundOrder.get("orderNo"));
            String response = httpClientUtil.post(url, params);
            return parseResult(response);
        } catch (Exception e) {
            log.error("[WMS] 推送入库单失败: {}", e.getMessage());
            return AdapterResult.fail(e.getMessage());
        }
    }

    @Override
    public Map<String, Object> pullInboundResult(String inboundNo) {
        try {
            String url = integrationProperties.getWms().getApiUrl()
                    + "/api/inbound/query?orderNo=" + inboundNo;
            String response = httpClientUtil.get(url);
            return objectMapper.readValue(response, Map.class);
        } catch (Exception e) {
            log.error("[WMS] 查询入库结果失败: inboundNo={}, error={}", inboundNo, e.getMessage());
            return Collections.emptyMap();
        }
    }

    @Override
    public List<Map<String, Object>> pullInboundList(Date from, Date to) {
        try {
            String url = integrationProperties.getWms().getApiUrl()
                    + "/api/inbound/list?from=" + from.getTime() + "&to=" + to.getTime();
            String response = httpClientUtil.get(url);
            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            Object data = result.get("data");
            return data instanceof List ? (List<Map<String, Object>>) data : Collections.emptyList();
        } catch (Exception e) {
            log.error("[WMS] 拉取入库列表失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public AdapterResult pushOutboundOrder(Map<String, Object> outboundOrder) {
        try {
            String url = integrationProperties.getWms().getApiUrl() + "/api/outbound/create";
            Map<String, Object> params = buildBaseParams();
            params.putAll(outboundOrder);

            log.info("[WMS] 推送出库单: orderNo={}", outboundOrder.get("orderNo"));
            String response = httpClientUtil.post(url, params);
            return parseResult(response);
        } catch (Exception e) {
            log.error("[WMS] 推送出库单失败: {}", e.getMessage());
            return AdapterResult.fail(e.getMessage());
        }
    }

    @Override
    public Map<String, Object> pullOutboundResult(String outboundNo) {
        try {
            String url = integrationProperties.getWms().getApiUrl()
                    + "/api/outbound/query?orderNo=" + outboundNo;
            String response = httpClientUtil.get(url);
            return objectMapper.readValue(response, Map.class);
        } catch (Exception e) {
            log.error("[WMS] 查询出库结果失败: outboundNo={}, error={}", outboundNo, e.getMessage());
            return Collections.emptyMap();
        }
    }

    @Override
    public List<Map<String, Object>> pullOutboundList(Date from, Date to) {
        try {
            String url = integrationProperties.getWms().getApiUrl()
                    + "/api/outbound/list?from=" + from.getTime() + "&to=" + to.getTime();
            String response = httpClientUtil.get(url);
            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            Object data = result.get("data");
            return data instanceof List ? (List<Map<String, Object>>) data : Collections.emptyList();
        } catch (Exception e) {
            log.error("[WMS] 拉取出库列表失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public Integer queryStock(String productCode, String warehouseCode) {
        try {
            String url = integrationProperties.getWms().getApiUrl()
                    + "/api/stock/query?productCode=" + productCode
                    + (warehouseCode != null ? "&warehouseCode=" + warehouseCode : "");
            String response = httpClientUtil.get(url);
            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            Object qty = result.get("quantity");
            return qty != null ? Integer.parseInt(qty.toString()) : 0;
        } catch (Exception e) {
            log.error("[WMS] 查询库存失败: productCode={}, error={}", productCode, e.getMessage());
            return 0;
        }
    }

    @Override
    public List<Map<String, Object>> batchQueryStock(List<String> productCodes,
                                                      String warehouseCode) {
        try {
            String url = integrationProperties.getWms().getApiUrl() + "/api/stock/batch-query";
            Map<String, Object> params = buildBaseParams();
            params.put("productCodes", productCodes);
            if (warehouseCode != null) params.put("warehouseCode", warehouseCode);

            String response = httpClientUtil.post(url, params);
            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            Object data = result.get("data");
            return data instanceof List ? (List<Map<String, Object>>) data : Collections.emptyList();
        } catch (Exception e) {
            log.error("[WMS] 批量查询库存失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    // ==================== 私有方法 ====================

    private Map<String, Object> buildBaseParams() {
        Map<String, Object> params = new HashMap<>();
        params.put("appKey", integrationProperties.getWms().getAppKey());
        params.put("timestamp", System.currentTimeMillis());
        return params;
    }

    private AdapterResult parseResult(String response) {
        try {
            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            Object code = result.get("code");
            boolean success = "0".equals(String.valueOf(code))
                    || "200".equals(String.valueOf(code))
                    || "success".equalsIgnoreCase(String.valueOf(result.get("status")));
            if (success) {
                return AdapterResult.ok(result.get("data"));
            } else {
                String msg = String.valueOf(result.getOrDefault("message", response));
                return AdapterResult.fail(String.valueOf(code), msg);
            }
        } catch (Exception e) {
            return AdapterResult.fail("PARSE_ERROR", "响应解析失败: " + e.getMessage());
        }
    }
}
