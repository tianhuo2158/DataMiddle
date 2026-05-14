package com.platform.module.integration.adapter.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.common.util.HttpClientUtil;
import com.platform.module.integration.adapter.OmsAdapter;
import com.platform.module.integration.adapter.WmsAdapter;
import com.platform.module.integration.config.IntegrationProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 通用HTTP OMS适配器（默认实现）
 * 取代旺店通硬编码（WdtIntegrationServiceImpl 中的订单同步逻辑）
 * 适用于：马帮ERP / 旺店通 / 店小秘 / 管易云 等提供 REST API 的 OMS
 *
 * 接入新OMS：修改 application.yml integration.oms 配置 + 如有特殊签名逻辑则继承此类
 */
@Slf4j
@Component("genericHttpOmsAdapter")
public class GenericHttpOmsAdapter implements OmsAdapter {

    @Autowired
    private IntegrationProperties integrationProperties;

    @Autowired
    private HttpClientUtil httpClientUtil;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getProviderCode() {
        String code = integrationProperties.getOms().getProviderCode();
        return code != null ? code : "generic_http_oms";
    }

    @Override
    public String getProviderName() {
        return "通用HTTP OMS";
    }

    @Override
    public boolean testConnection() {
        try {
            String url = integrationProperties.getOms().getApiUrl();
            if (url == null || url.isEmpty()) {
                log.warn("[OMS] API地址未配置，跳过连通性测试");
                return false;
            }
            String response = httpClientUtil.get(url + "/health");
            return response != null;
        } catch (Exception e) {
            log.error("[OMS] 连通性测试失败: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public List<Map<String, Object>> pullOrders(Date from, Date to) {
        try {
            String url = integrationProperties.getOms().getApiUrl()
                    + "/api/order/list?from=" + from.getTime() + "&to=" + to.getTime();
            String response = httpClientUtil.get(url);
            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            Object data = result.get("data");
            List<Map<String, Object>> orders =
                    data instanceof List ? (List<Map<String, Object>>) data : Collections.emptyList();
            log.info("[OMS] 拉取订单: count={}, from={}, to={}", orders.size(), from, to);
            return orders;
        } catch (Exception e) {
            log.error("[OMS] 拉取订单失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public Map<String, Object> getOrderDetail(String orderNo) {
        try {
            String url = integrationProperties.getOms().getApiUrl()
                    + "/api/order/detail?orderNo=" + orderNo;
            String response = httpClientUtil.get(url);
            return objectMapper.readValue(response, Map.class);
        } catch (Exception e) {
            log.error("[OMS] 查询订单详情失败: orderNo={}, error={}", orderNo, e.getMessage());
            return Collections.emptyMap();
        }
    }

    @Override
    public List<Map<String, Object>> pullPendingOrders(int pageNum, int pageSize) {
        try {
            String url = integrationProperties.getOms().getApiUrl()
                    + "/api/order/pending?pageNum=" + pageNum + "&pageSize=" + pageSize;
            String response = httpClientUtil.get(url);
            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            Object data = result.get("data");
            return data instanceof List ? (List<Map<String, Object>>) data : Collections.emptyList();
        } catch (Exception e) {
            log.error("[OMS] 拉取待审订单失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public WmsAdapter.AdapterResult pushShipStatus(String orderNo, String waybillNo,
                                                    String carrierCode, Date shipTime) {
        try {
            String url = integrationProperties.getOms().getApiUrl() + "/api/order/ship";
            Map<String, Object> params = buildBaseParams();
            params.put("orderNo", orderNo);
            params.put("waybillNo", waybillNo);
            params.put("carrierCode", carrierCode);
            params.put("shipTime", shipTime != null ? shipTime.getTime() : System.currentTimeMillis());

            log.info("[OMS] 推送发货状态: orderNo={}, waybillNo={}", orderNo, waybillNo);
            String response = httpClientUtil.post(url, params);
            return parseResult(response);
        } catch (Exception e) {
            log.error("[OMS] 推送发货状态失败: orderNo={}, error={}", orderNo, e.getMessage());
            return WmsAdapter.AdapterResult.fail(e.getMessage());
        }
    }

    @Override
    public WmsAdapter.AdapterResult pushCancelStatus(String orderNo, String reason) {
        try {
            String url = integrationProperties.getOms().getApiUrl() + "/api/order/cancel";
            Map<String, Object> params = buildBaseParams();
            params.put("orderNo", orderNo);
            params.put("reason", reason);

            log.info("[OMS] 推送取消状态: orderNo={}", orderNo);
            String response = httpClientUtil.post(url, params);
            return parseResult(response);
        } catch (Exception e) {
            log.error("[OMS] 推送取消状态失败: orderNo={}, error={}", orderNo, e.getMessage());
            return WmsAdapter.AdapterResult.fail(e.getMessage());
        }
    }

    @Override
    public WmsAdapter.AdapterResult pushRefundStatus(String orderNo, String refundNo,
                                                      String status) {
        try {
            String url = integrationProperties.getOms().getApiUrl() + "/api/order/refund";
            Map<String, Object> params = buildBaseParams();
            params.put("orderNo", orderNo);
            params.put("refundNo", refundNo);
            params.put("status", status);

            log.info("[OMS] 推送退款状态: orderNo={}, refundNo={}", orderNo, refundNo);
            String response = httpClientUtil.post(url, params);
            return parseResult(response);
        } catch (Exception e) {
            log.error("[OMS] 推送退款失败: {}", e.getMessage());
            return WmsAdapter.AdapterResult.fail(e.getMessage());
        }
    }

    @Override
    public WmsAdapter.AdapterResult pushStock(String skuCode, Integer quantity) {
        try {
            String url = integrationProperties.getOms().getApiUrl() + "/api/stock/push";
            Map<String, Object> params = buildBaseParams();
            params.put("skuCode", skuCode);
            params.put("quantity", quantity);

            String response = httpClientUtil.post(url, params);
            return parseResult(response);
        } catch (Exception e) {
            log.error("[OMS] 推送库存失败: skuCode={}, error={}", skuCode, e.getMessage());
            return WmsAdapter.AdapterResult.fail(e.getMessage());
        }
    }

    @Override
    public WmsAdapter.AdapterResult batchPushStock(Map<String, Integer> stockList) {
        try {
            String url = integrationProperties.getOms().getApiUrl() + "/api/stock/batch-push";
            Map<String, Object> params = buildBaseParams();
            List<Map<String, Object>> items = new ArrayList<>();
            stockList.forEach((sku, qty) -> {
                Map<String, Object> item = new HashMap<>();
                item.put("skuCode", sku);
                item.put("quantity", qty);
                items.add(item);
            });
            params.put("items", items);

            log.info("[OMS] 批量推送库存: count={}", stockList.size());
            String response = httpClientUtil.post(url, params);
            return parseResult(response);
        } catch (Exception e) {
            log.error("[OMS] 批量推送库存失败: {}", e.getMessage());
            return WmsAdapter.AdapterResult.fail(e.getMessage());
        }
    }

    @Override
    public WmsAdapter.AdapterResult syncProduct(String productCode, String productName,
                                                 Map<String, Object> extraFields) {
        try {
            String url = integrationProperties.getOms().getApiUrl() + "/api/product/sync";
            Map<String, Object> params = buildBaseParams();
            params.put("productCode", productCode);
            params.put("productName", productName);
            if (extraFields != null) params.putAll(extraFields);

            String response = httpClientUtil.post(url, params);
            return parseResult(response);
        } catch (Exception e) {
            log.error("[OMS] 同步商品失败: productCode={}, error={}", productCode, e.getMessage());
            return WmsAdapter.AdapterResult.fail(e.getMessage());
        }
    }

    @Override
    public WmsAdapter.AdapterResult registerWebhook(String callbackUrl, List<String> events) {
        try {
            String url = integrationProperties.getOms().getApiUrl() + "/api/webhook/register";
            Map<String, Object> params = buildBaseParams();
            params.put("callbackUrl", callbackUrl);
            params.put("events", events);

            log.info("[OMS] 注册Webhook: callbackUrl={}, events={}", callbackUrl, events);
            String response = httpClientUtil.post(url, params);
            return parseResult(response);
        } catch (Exception e) {
            log.error("[OMS] 注册Webhook失败: {}", e.getMessage());
            return WmsAdapter.AdapterResult.fail(e.getMessage());
        }
    }

    // ==================== 私有方法 ====================

    private Map<String, Object> buildBaseParams() {
        Map<String, Object> params = new HashMap<>();
        params.put("appKey", integrationProperties.getOms().getAppKey());
        params.put("timestamp", System.currentTimeMillis());
        return params;
    }

    private WmsAdapter.AdapterResult parseResult(String response) {
        try {
            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            Object code = result.get("code");
            boolean success = "0".equals(String.valueOf(code))
                    || "200".equals(String.valueOf(code))
                    || "success".equalsIgnoreCase(String.valueOf(result.get("status")));
            if (success) {
                return WmsAdapter.AdapterResult.ok(result.get("data"));
            } else {
                String msg = String.valueOf(result.getOrDefault("message", response));
                return WmsAdapter.AdapterResult.fail(String.valueOf(code), msg);
            }
        } catch (Exception e) {
            return WmsAdapter.AdapterResult.fail("PARSE_ERROR", "响应解析失败: " + e.getMessage());
        }
    }
}
