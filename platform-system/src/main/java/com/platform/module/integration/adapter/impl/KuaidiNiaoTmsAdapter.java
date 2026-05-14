package com.platform.module.integration.adapter.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.common.util.HttpClientUtil;
import com.platform.module.integration.adapter.TmsAdapter;
import com.platform.module.integration.adapter.WmsAdapter;
import com.platform.module.integration.config.IntegrationProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 快递鸟TMS适配器（已有快递鸟集成迁移至此）
 * 快递鸟是聚合快递平台，通过单一接入对接顺丰/圆通/中通/申通等100+快递
 *
 * 原 TmsDeliveryServiceImpl 中的快递鸟调用迁移至此处
 * 如需接入菜鸟/顺丰自有API，可新建对应 Adapter 实现
 */
@Slf4j
@Component("kuaidiNiaoTmsAdapter")
public class KuaidiNiaoTmsAdapter implements TmsAdapter {

    @Autowired
    private IntegrationProperties integrationProperties;

    @Autowired
    private HttpClientUtil httpClientUtil;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // 快递鸟API地址
    private static final String KDN_API_URL = "https://api.kuaidi100.com/";

    @Override
    public String getProviderCode() {
        return "kuaidinian_tms";
    }

    @Override
    public String getProviderName() {
        return "快递鸟（聚合快递）";
    }

    @Override
    public boolean testConnection() {
        try {
            // 快递鸟无独立心跳接口，调用承运商列表验证
            List<Map<String, Object>> carriers = getSupportedCarriers();
            return !carriers.isEmpty();
        } catch (Exception e) {
            log.error("[快递鸟] 连通性测试失败: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public WaybillResult createWaybill(Map<String, Object> waybillRequest) {
        try {
            String url = getApiUrl() + "/order";
            Map<String, Object> params = buildKdnParams("order");
            params.put("param", waybillRequest);

            log.info("[快递鸟] 创建运单: receiver={}", waybillRequest.get("receiverName"));
            String response = httpClientUtil.post(url, params);

            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            if (Boolean.TRUE.equals(result.get("success")) || "true".equals(String.valueOf(result.get("result")))) {
                Map<String, Object> data = (Map<String, Object>) result.get("data");
                return WaybillResult.ok(
                        String.valueOf(data.get("kuaidiNum")),
                        String.valueOf(data.get("com")),
                        String.valueOf(data.getOrDefault("printUrl", ""))
                );
            } else {
                return WaybillResult.fail(String.valueOf(result.get("returnCode")),
                        String.valueOf(result.get("message")));
            }
        } catch (Exception e) {
            log.error("[快递鸟] 创建运单失败: {}", e.getMessage());
            return WaybillResult.fail("ERROR", e.getMessage());
        }
    }

    @Override
    public List<WaybillResult> batchCreateWaybill(List<Map<String, Object>> waybillRequests) {
        List<WaybillResult> results = new ArrayList<>();
        for (Map<String, Object> req : waybillRequests) {
            results.add(createWaybill(req));
        }
        return results;
    }

    @Override
    public WmsAdapter.AdapterResult cancelWaybill(String waybillNo, String reason) {
        try {
            String url = getApiUrl() + "/order/cancel";
            Map<String, Object> params = buildKdnParams("cancel");
            Map<String, Object> param = new HashMap<>();
            param.put("kuaidiNum", waybillNo);
            param.put("reason", reason);
            params.put("param", param);

            log.info("[快递鸟] 取消运单: waybillNo={}", waybillNo);
            String response = httpClientUtil.post(url, params);
            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            boolean success = Boolean.TRUE.equals(result.get("success"));
            return success ? WmsAdapter.AdapterResult.ok()
                    : WmsAdapter.AdapterResult.fail(String.valueOf(result.get("message")));
        } catch (Exception e) {
            log.error("[快递鸟] 取消运单失败: {}", e.getMessage());
            return WmsAdapter.AdapterResult.fail(e.getMessage());
        }
    }

    @Override
    public String getPrintUrl(String waybillNo) {
        try {
            String url = getApiUrl() + "/print?kuaidiNum=" + waybillNo;
            String response = httpClientUtil.get(url);
            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            return String.valueOf(result.getOrDefault("printUrl", ""));
        } catch (Exception e) {
            log.error("[快递鸟] 获取面单URL失败: waybillNo={}", waybillNo);
            return "";
        }
    }

    @Override
    public List<Map<String, Object>> queryTrace(String waybillNo) {
        try {
            String url = getApiUrl() + "/query";
            Map<String, Object> params = buildKdnParams("query");
            Map<String, Object> param = new HashMap<>();
            param.put("num", waybillNo);
            params.put("param", objectMapper.writeValueAsString(param));

            String response = httpClientUtil.post(url, params);
            Map<String, Object> result = objectMapper.readValue(response, Map.class);

            Object data = result.get("data");
            return data instanceof List ? (List<Map<String, Object>>) data : Collections.emptyList();
        } catch (Exception e) {
            log.error("[快递鸟] 查询轨迹失败: waybillNo={}, error={}", waybillNo, e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public Map<String, List<Map<String, Object>>> batchQueryTrace(List<String> waybillNos) {
        Map<String, List<Map<String, Object>>> results = new HashMap<>();
        for (String waybillNo : waybillNos) {
            results.put(waybillNo, queryTrace(waybillNo));
        }
        return results;
    }

    @Override
    public String queryStatus(String waybillNo) {
        List<Map<String, Object>> traces = queryTrace(waybillNo);
        if (traces.isEmpty()) return "UNKNOWN";
        // 取最新一条轨迹的状态
        Map<String, Object> latest = traces.get(0);
        String status = String.valueOf(latest.getOrDefault("status", "IN_TRANSIT"));
        // 快递鸟状态映射到标准状态
        switch (status) {
            case "0": return "CREATED";
            case "1": return "IN_TRANSIT";
            case "2": return "PICKED_UP";
            case "3": return "DELIVERING";
            case "4": return "DELIVERED";
            case "5": return "FAILED";
            default: return status;
        }
    }

    @Override
    public List<Map<String, Object>> getSupportedCarriers() {
        try {
            String url = getApiUrl() + "/company/list";
            String response = httpClientUtil.get(url);
            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            Object data = result.get("data");
            return data instanceof List ? (List<Map<String, Object>>) data : Collections.emptyList();
        } catch (Exception e) {
            log.error("[快递鸟] 获取承运商列表失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public List<Map<String, Object>> estimateFreight(String fromCity, String toCity,
                                                      Double weight, String carrierCode) {
        try {
            String url = getApiUrl() + "/freight/estimate";
            Map<String, Object> params = buildKdnParams("freight");
            Map<String, Object> param = new HashMap<>();
            param.put("from", fromCity);
            param.put("to", toCity);
            param.put("weight", weight);
            if (carrierCode != null) param.put("com", carrierCode);
            params.put("param", param);

            String response = httpClientUtil.post(url, params);
            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            Object data = result.get("data");
            return data instanceof List ? (List<Map<String, Object>>) data : Collections.emptyList();
        } catch (Exception e) {
            log.error("[快递鸟] 运费估算失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    // ==================== 快递鸟私有方法 ====================

    private String getApiUrl() {
        String url = integrationProperties.getTms().getApiUrl();
        return url != null ? url : KDN_API_URL;
    }

    private Map<String, Object> buildKdnParams(String method) {
        Map<String, Object> params = new HashMap<>();
        params.put("EBusinessID", integrationProperties.getTms().getAppKey());
        params.put("RequestType", method);
        params.put("DataSign", "");  // TODO: 实际使用时需要签名
        params.put("DataType", "2");
        return params;
    }
}
