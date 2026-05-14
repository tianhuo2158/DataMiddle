package com.platform.module.integration.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.common.exception.BusinessException;
import com.platform.common.util.HttpClientUtil;
import com.platform.module.integration.config.IntegrationProperties;
import com.platform.module.integration.dto.wms.WmsCallbackDTO;
import com.platform.module.integration.dto.wms.WmsInboundOrderDTO;
import com.platform.module.integration.dto.wms.WmsOutboundOrderDTO;
import com.platform.module.integration.service.WmsIntegrationService;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.service.ProductService;
import com.platform.module.purchase.entity.PurchaseInbound;
import com.platform.module.purchase.service.PurchaseInboundService;
import com.platform.module.sales.entity.SalesDelivery;
import com.platform.module.sales.service.SalesDeliveryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * WMS集成服务实现
 *
 * @author platform
 * @since 2026-01-03
 */
@Slf4j
@Service
public class WmsIntegrationServiceImpl implements WmsIntegrationService {

    @Autowired
    private IntegrationProperties integrationProperties;
    @Autowired
    private ProductService productService;
    @Autowired
    private HttpClientUtil httpClientUtil;
    @Lazy
    @Autowired
    private PurchaseInboundService purchaseInboundService;
    @Lazy
    @Autowired
    private SalesDeliveryService salesDeliveryService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void syncProduct(Long productId) {
        try {
            // 查询商品信息
            Product product = productService.getById(productId);
            if (product == null) {
                throw new BusinessException("商品不存在");
            }

            String url = integrationProperties.getWms().getApiUrl() + "/api/product/sync";

            Map<String, Object> params = new HashMap<>();
            params.put("productId", product.getId());
            params.put("productCode", product.getProductCode());
            params.put("productName", product.getProductName());
            params.put("productType", product.getProductType());
            params.put("unit", product.getUnit());
            params.put("timestamp", System.currentTimeMillis());

            log.info("同步商品到WMS: productCode={}, url={}", product.getProductCode(), url);

            String response = httpClientUtil.post(url, params);

            log.info("WMS同步响应: {}", response);
        } catch (Exception e) {
            log.error("同步商品到WMS失败: productId={}, error={}", productId, e.getMessage(), e);
            throw new BusinessException("同步商品到WMS失败: " + e.getMessage());
        }
    }

    @Override
    public void batchSyncProducts() {
        log.info("开始批量同步商品到WMS");

        // 查询所有启用的商品
        List<Product> products = productService.list(
            new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1)
        );

        int successCount = 0;
        int failCount = 0;

        for (Product product : products) {
            try {
                syncProduct(product.getId());
                successCount++;
            } catch (Exception e) {
                failCount++;
                log.error("商品同步失败: {}", product.getProductCode(), e);
            }
        }

        log.info("批量同步完成: 总数={}, 成功={}, 失败={}", products.size(), successCount, failCount);
    }

    @Override
    public void createInboundOrder(WmsInboundOrderDTO orderDTO) {
        try {
            String url = integrationProperties.getWms().getApiUrl() + "/api/inbound/create";

            log.info("创建入库单并推送到WMS: orderNo={}, url={}", orderDTO.getPlatformInboundNo(), url);

            String response = httpClientUtil.post(url, orderDTO);

            log.info("WMS入库单创建响应: {}", response);
        } catch (Exception e) {
            log.error("创建入库单失败: orderNo={}, error={}", orderDTO.getPlatformInboundNo(), e.getMessage(), e);
            throw new BusinessException("创建入库单失败: " + e.getMessage());
        }
    }

    @Override
    public void createOutboundOrder(WmsOutboundOrderDTO orderDTO) {
        try {
            String url = integrationProperties.getWms().getApiUrl() + "/api/outbound/create";

            log.info("创建出库单并推送到WMS: orderNo={}, url={}", orderDTO.getPlatformOutboundNo(), url);

            String response = httpClientUtil.post(url, orderDTO);

            log.info("WMS出库单创建响应: {}", response);
        } catch (Exception e) {
            log.error("创建出库单失败: orderNo={}, error={}", orderDTO.getPlatformOutboundNo(), e.getMessage(), e);
            throw new BusinessException("创建出库单失败: " + e.getMessage());
        }
    }

    @Override
    public void receiveInboundCallback(WmsCallbackDTO callbackDTO) {
        try {
            log.info("接收WMS入库回调: orderNo={}, status={}",
                    callbackDTO.getPlatformOrderNo(), callbackDTO.getStatus());

            if (callbackDTO.getPlatformOrderNo() == null) {
                log.warn("WMS入库回调缺少platformOrderNo，忽略");
                return;
            }

            // 查询对应的采购入库单
            PurchaseInbound inbound = purchaseInboundService.getOne(
                    new LambdaQueryWrapper<PurchaseInbound>()
                            .eq(PurchaseInbound::getInboundNo, callbackDTO.getPlatformOrderNo())
                            .last("LIMIT 1")
            );

            if (inbound == null) {
                log.warn("未找到对应采购入库单: inboundNo={}", callbackDTO.getPlatformOrderNo());
                return;
            }

            // 根据WMS状态映射本地状态
            // WMS: 1-已接收 2-执行中 3-执行完成 4-执行失败
            if (callbackDTO.getStatus() != null) {
                switch (callbackDTO.getStatus()) {
                    case 3: // 执行完成 → INBOUNDED
                        if (!"INBOUNDED".equals(inbound.getStatus())) {
                            inbound.setStatus("INBOUNDED");
                            inbound.setUpdatedBy("wms-callback");
                            purchaseInboundService.updateById(inbound);
                            log.info("入库单状态已更新为INBOUNDED: inboundNo={}", callbackDTO.getPlatformOrderNo());
                        }
                        break;
                    case 4: // 执行失败 → CANCELLED
                        if (!"INBOUNDED".equals(inbound.getStatus())) {
                            inbound.setStatus("CANCELLED");
                            inbound.setRemark("WMS执行失败: " + callbackDTO.getErrorMessage());
                            inbound.setUpdatedBy("wms-callback");
                            purchaseInboundService.updateById(inbound);
                            log.warn("入库单因WMS失败已取消: inboundNo={}", callbackDTO.getPlatformOrderNo());
                        }
                        break;
                    default:
                        log.info("WMS入库状态更新（无需变更本地状态）: status={}", callbackDTO.getStatus());
                }
            }

            log.info("WMS入库回调处理完成: orderNo={}", callbackDTO.getPlatformOrderNo());
        } catch (Exception e) {
            log.error("处理WMS入库回调失败: orderNo={}, error={}",
                    callbackDTO.getPlatformOrderNo(), e.getMessage(), e);
            throw new BusinessException("处理WMS入库回调失败: " + e.getMessage());
        }
    }

    @Override
    public void receiveOutboundCallback(WmsCallbackDTO callbackDTO) {
        try {
            log.info("接收WMS出库回调: orderNo={}, status={}",
                    callbackDTO.getPlatformOrderNo(), callbackDTO.getStatus());

            if (callbackDTO.getPlatformOrderNo() == null) {
                log.warn("WMS出库回调缺少platformOrderNo，忽略");
                return;
            }

            // 查询对应的销售出库单（发货单）
            SalesDelivery delivery = salesDeliveryService.getOne(
                    new LambdaQueryWrapper<SalesDelivery>()
                            .eq(SalesDelivery::getDeliveryNo, callbackDTO.getPlatformOrderNo())
                            .last("LIMIT 1")
            );

            if (delivery == null) {
                log.warn("未找到对应发货单: deliveryNo={}", callbackDTO.getPlatformOrderNo());
                return;
            }

            // WMS: 1-已接收 2-执行中 3-执行完成 4-执行失败
            if (callbackDTO.getStatus() != null) {
                switch (callbackDTO.getStatus()) {
                    case 3: // 执行完成 → 已发货（status=2）
                        if (delivery.getStatus() != null && delivery.getStatus() < 2) {
                            delivery.setStatus(2);
                            salesDeliveryService.updateById(delivery);
                            log.info("发货单状态已更新为已发货: deliveryNo={}", callbackDTO.getPlatformOrderNo());
                        }
                        break;
                    case 4: // 执行失败
                        log.warn("WMS出库执行失败: deliveryNo={}, error={}",
                                callbackDTO.getPlatformOrderNo(), callbackDTO.getErrorMessage());
                        break;
                    default:
                        log.info("WMS出库状态更新（无需变更本地状态）: status={}", callbackDTO.getStatus());
                }
            }

            log.info("WMS出库回调处理完成: orderNo={}", callbackDTO.getPlatformOrderNo());
        } catch (Exception e) {
            log.error("处理WMS出库回调失败: orderNo={}, error={}",
                    callbackDTO.getPlatformOrderNo(), e.getMessage(), e);
            throw new BusinessException("处理WMS出库回调失败: " + e.getMessage());
        }
    }

    @Override
    public void pushReceipt(String orderNo) {
        try {
            String url = integrationProperties.getWms().getApiUrl() + "/api/receipt/push";

            Map<String, Object> params = new HashMap<>();
            params.put("orderNo", orderNo);
            params.put("timestamp", System.currentTimeMillis());

            log.info("推送入库单到WMS: orderNo={}, url={}", orderNo, url);

            String response = httpClientUtil.post(url, params);

            log.info("WMS响应: {}", response);
        } catch (Exception e) {
            log.error("推送WMS失败: orderNo={}, error={}", orderNo, e.getMessage(), e);
            throw new BusinessException("推送WMS失败: " + e.getMessage());
        }
    }

    @Override
    public void pushDelivery(String orderNo) {
        try {
            String url = integrationProperties.getWms().getApiUrl() + "/api/delivery/push";

            Map<String, Object> params = new HashMap<>();
            params.put("orderNo", orderNo);
            params.put("timestamp", System.currentTimeMillis());

            log.info("推送出库单到WMS: orderNo={}, url={}", orderNo, url);

            String response = httpClientUtil.post(url, params);

            log.info("WMS响应: {}", response);
        } catch (Exception e) {
            log.error("推送WMS失败: orderNo={}, error={}", orderNo, e.getMessage(), e);
            throw new BusinessException("推送WMS失败: " + e.getMessage());
        }
    }

    @Override
    public Integer queryStock(String productCode) {
        try {
            String url = integrationProperties.getWms().getApiUrl() + "/api/stock/query?productCode=" + productCode;

            log.info("查询WMS库存: productCode={}, url={}", productCode, url);

            String response = httpClientUtil.get(url);

            log.info("WMS库存响应: {}", response);

            // 解析响应 JSON，支持格式：{"data":{"quantity":100}} 或 {"quantity":100} 或直接数字
            if (response == null || response.isBlank()) {
                return 0;
            }
            try {
                JsonNode root = objectMapper.readTree(response.trim());
                // 尝试 data.quantity
                if (root.has("data") && root.get("data").has("quantity")) {
                    return root.get("data").get("quantity").asInt(0);
                }
                // 尝试顶层 quantity
                if (root.has("quantity")) {
                    return root.get("quantity").asInt(0);
                }
                // 尝试顶层 stock
                if (root.has("stock")) {
                    return root.get("stock").asInt(0);
                }
                // 如果是纯数字
                if (root.isInt() || root.isLong()) {
                    return root.asInt(0);
                }
            } catch (Exception parseEx) {
                log.warn("WMS库存响应解析失败，尝试直接转换: response={}", response);
                try {
                    return Integer.parseInt(response.trim());
                } catch (NumberFormatException ignore) {
                    // ignore
                }
            }
            return 0;
        } catch (Exception e) {
            log.error("查询WMS库存失败: productCode={}, error={}", productCode, e.getMessage(), e);
            throw new BusinessException("查询WMS库存失败: " + e.getMessage());
        }
    }
}

