package com.platform.module.integration.adapter.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.common.util.HttpClientUtil;
import com.platform.module.integration.adapter.PosAdapter;
import com.platform.module.integration.adapter.WmsAdapter;
import com.platform.module.integration.config.IntegrationProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 科脉POS适配器（存档兼容实现）
 * 说明：科脉POS原为硬编码，现重构为 PosAdapter 接口实现
 * 状态：存档，当前 status=0 禁用
 * 如需切换回科脉，在 tb_integration_config 中将 kema_pos 的 status 改为 1
 *
 * 新POS供应商接入请参考此文件创建新的 XxxPosAdapter.java
 */
@Slf4j
@Component("kemaPosAdapter")
public class KemaPosAdapter implements PosAdapter {

    @Autowired
    private IntegrationProperties integrationProperties;

    @Autowired
    private HttpClientUtil httpClientUtil;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getProviderCode() {
        return "kema_pos";
    }

    @Override
    public String getProviderName() {
        return "科脉POS（存档）";
    }

    @Override
    public boolean testConnection() {
        try {
            String url = integrationProperties.getPos().getApiUrl();
            if (url == null || url.isEmpty()) {
                log.warn("[科脉POS] API地址未配置");
                return false;
            }
            // 科脉POS心跳接口（根据科脉实际文档调整）
            String response = httpClientUtil.get(url + "/api/ping");
            return response != null && response.contains("ok");
        } catch (Exception e) {
            log.error("[科脉POS] 连通性测试失败: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public List<Map<String, Object>> pullOrders(String storeCode, Date from, Date to) {
        try {
            String url = integrationProperties.getPos().getApiUrl() + "/api/order/query";
            Map<String, Object> params = buildKemaParams();
            params.put("storeNo", storeCode);
            params.put("beginTime", from.getTime() / 1000);  // 科脉使用Unix秒
            params.put("endTime", to.getTime() / 1000);

            log.info("[科脉POS] 拉取门店订单: storeCode={}", storeCode);
            String response = httpClientUtil.post(url, params);
            return parseKemaList(response, "orders");
        } catch (Exception e) {
            log.error("[科脉POS] 拉取订单失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public Map<String, Object> getOrderDetail(String posOrderNo) {
        try {
            String url = integrationProperties.getPos().getApiUrl()
                    + "/api/order/detail?orderNo=" + posOrderNo;
            String response = httpClientUtil.get(url);
            return objectMapper.readValue(response, Map.class);
        } catch (Exception e) {
            log.error("[科脉POS] 查询订单详情失败: {}", e.getMessage());
            return Collections.emptyMap();
        }
    }

    @Override
    public List<Map<String, Object>> pullReturnOrders(String storeCode, Date from, Date to) {
        try {
            String url = integrationProperties.getPos().getApiUrl() + "/api/return/query";
            Map<String, Object> params = buildKemaParams();
            params.put("storeNo", storeCode);
            params.put("beginTime", from.getTime() / 1000);
            params.put("endTime", to.getTime() / 1000);

            String response = httpClientUtil.post(url, params);
            return parseKemaList(response, "returns");
        } catch (Exception e) {
            log.error("[科脉POS] 拉取退货单失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public Map<String, Object> queryMemberByPhone(String phone) {
        try {
            String url = integrationProperties.getPos().getApiUrl()
                    + "/api/member/queryByPhone?phone=" + phone;
            String response = httpClientUtil.get(url);
            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            return (Map<String, Object>) result.getOrDefault("data", Collections.emptyMap());
        } catch (Exception e) {
            log.error("[科脉POS] 查询会员失败: phone={}, error={}", phone, e.getMessage());
            return Collections.emptyMap();
        }
    }

    @Override
    public Map<String, Object> queryMemberByCardNo(String cardNo) {
        try {
            String url = integrationProperties.getPos().getApiUrl()
                    + "/api/member/queryByCard?cardNo=" + cardNo;
            String response = httpClientUtil.get(url);
            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            return (Map<String, Object>) result.getOrDefault("data", Collections.emptyMap());
        } catch (Exception e) {
            log.error("[科脉POS] 查询会员失败: cardNo={}", cardNo);
            return Collections.emptyMap();
        }
    }

    @Override
    public WmsAdapter.AdapterResult pushMember(Map<String, Object> memberInfo) {
        try {
            String url = integrationProperties.getPos().getApiUrl() + "/api/member/sync";
            Map<String, Object> params = buildKemaParams();
            params.putAll(memberInfo);
            String response = httpClientUtil.post(url, params);
            return parseKemaResult(response);
        } catch (Exception e) {
            log.error("[科脉POS] 推送会员失败: {}", e.getMessage());
            return WmsAdapter.AdapterResult.fail(e.getMessage());
        }
    }

    @Override
    public WmsAdapter.AdapterResult pushPointsChange(String phone, int deltaPoints,
                                                      String reason) {
        try {
            String url = integrationProperties.getPos().getApiUrl() + "/api/member/points/adjust";
            Map<String, Object> params = buildKemaParams();
            params.put("phone", phone);
            params.put("points", deltaPoints);
            params.put("remark", reason);
            String response = httpClientUtil.post(url, params);
            return parseKemaResult(response);
        } catch (Exception e) {
            log.error("[科脉POS] 推送积分失败: phone={}, error={}", phone, e.getMessage());
            return WmsAdapter.AdapterResult.fail(e.getMessage());
        }
    }

    @Override
    public WmsAdapter.AdapterResult batchPushMembers(List<Map<String, Object>> members) {
        try {
            String url = integrationProperties.getPos().getApiUrl() + "/api/member/batch-sync";
            Map<String, Object> params = buildKemaParams();
            params.put("members", members);
            String response = httpClientUtil.post(url, params);
            return parseKemaResult(response);
        } catch (Exception e) {
            log.error("[科脉POS] 批量推送会员失败: count={}, error={}", members.size(), e.getMessage());
            return WmsAdapter.AdapterResult.fail(e.getMessage());
        }
    }

    @Override
    public WmsAdapter.AdapterResult syncProduct(String productCode, String productName,
                                                 Double salePrice, Map<String, Object> extraFields) {
        try {
            String url = integrationProperties.getPos().getApiUrl() + "/api/product/sync";
            Map<String, Object> params = buildKemaParams();
            params.put("productNo", productCode);
            params.put("productName", productName);
            params.put("salePrice", salePrice);
            if (extraFields != null) params.putAll(extraFields);
            String response = httpClientUtil.post(url, params);
            return parseKemaResult(response);
        } catch (Exception e) {
            log.error("[科脉POS] 同步商品失败: {}", e.getMessage());
            return WmsAdapter.AdapterResult.fail(e.getMessage());
        }
    }

    @Override
    public WmsAdapter.AdapterResult pushStock(String productCode, String storeCode,
                                               Integer quantity) {
        try {
            String url = integrationProperties.getPos().getApiUrl() + "/api/stock/push";
            Map<String, Object> params = buildKemaParams();
            params.put("productNo", productCode);
            params.put("storeNo", storeCode);
            params.put("qty", quantity);
            String response = httpClientUtil.post(url, params);
            return parseKemaResult(response);
        } catch (Exception e) {
            log.error("[科脉POS] 推送库存失败: {}", e.getMessage());
            return WmsAdapter.AdapterResult.fail(e.getMessage());
        }
    }

    @Override
    public WmsAdapter.AdapterResult pushPrice(String productCode, String priceType,
                                               Double price) {
        try {
            String url = integrationProperties.getPos().getApiUrl() + "/api/price/update";
            Map<String, Object> params = buildKemaParams();
            params.put("productNo", productCode);
            params.put("priceType", priceType);
            params.put("price", price);
            String response = httpClientUtil.post(url, params);
            return parseKemaResult(response);
        } catch (Exception e) {
            log.error("[科脉POS] 推送价格失败: {}", e.getMessage());
            return WmsAdapter.AdapterResult.fail(e.getMessage());
        }
    }

    @Override
    public WmsAdapter.AdapterResult pushCoupon(Map<String, Object> couponInfo) {
        try {
            String url = integrationProperties.getPos().getApiUrl() + "/api/coupon/push";
            Map<String, Object> params = buildKemaParams();
            params.putAll(couponInfo);
            String response = httpClientUtil.post(url, params);
            return parseKemaResult(response);
        } catch (Exception e) {
            log.error("[科脉POS] 推送优惠券失败: {}", e.getMessage());
            return WmsAdapter.AdapterResult.fail(e.getMessage());
        }
    }

    @Override
    public Map<String, Object> queryCouponStatus(String couponCode) {
        try {
            String url = integrationProperties.getPos().getApiUrl()
                    + "/api/coupon/status?couponCode=" + couponCode;
            String response = httpClientUtil.get(url);
            return objectMapper.readValue(response, Map.class);
        } catch (Exception e) {
            log.error("[科脉POS] 查询优惠券状态失败: {}", e.getMessage());
            return Collections.emptyMap();
        }
    }

    @Override
    public List<Map<String, Object>> pullStoreList() {
        try {
            String url = integrationProperties.getPos().getApiUrl() + "/api/store/list";
            String response = httpClientUtil.get(url);
            return parseKemaList(response, "stores");
        } catch (Exception e) {
            log.error("[科脉POS] 拉取门店列表失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    // ==================== 科脉私有方法 ====================

    /** 科脉签名参数构建（根据科脉文档可能需要MD5签名） */
    private Map<String, Object> buildKemaParams() {
        Map<String, Object> params = new HashMap<>();
        params.put("appId", integrationProperties.getPos().getAppKey());
        params.put("timestamp", System.currentTimeMillis() / 1000);
        // TODO: 如科脉要求签名，在此处添加：params.put("sign", computeSign(params));
        return params;
    }

    private WmsAdapter.AdapterResult parseKemaResult(String response) {
        try {
            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            Object code = result.get("errCode");
            boolean success = "0".equals(String.valueOf(code)) || code == null;
            if (success) {
                return WmsAdapter.AdapterResult.ok(result.get("data"));
            } else {
                return WmsAdapter.AdapterResult.fail(String.valueOf(code),
                        String.valueOf(result.getOrDefault("errMsg", response)));
            }
        } catch (Exception e) {
            return WmsAdapter.AdapterResult.fail("PARSE_ERROR", "科脉响应解析失败: " + e.getMessage());
        }
    }

    private List<Map<String, Object>> parseKemaList(String response, String key) {
        try {
            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            Object data = result.get(key);
            return data instanceof List ? (List<Map<String, Object>>) data : Collections.emptyList();
        } catch (Exception e) {
            log.error("[科脉POS] 解析列表响应失败: key={}, error={}", key, e.getMessage());
            return Collections.emptyList();
        }
    }
}
