package com.platform.module.integration.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.common.exception.BusinessException;
import com.platform.common.util.HttpClientUtil;
import com.platform.module.integration.dto.wdt.WdtProductSyncDTO;
import com.platform.module.integration.dto.wdt.WdtSalesOrderDTO;
import com.platform.module.integration.dto.wdt.WdtSalesOrderDetailDTO;
import com.platform.module.integration.entity.SyncTask;
import com.platform.module.integration.enums.SyncTaskType;
import com.platform.module.integration.enums.TargetSystem;
import com.platform.module.integration.service.SyncTaskService;
import com.platform.module.integration.service.WdtIntegrationService;
import com.platform.module.inventory.service.InventoryService;
import com.platform.module.masterdata.dto.CustomerDTO;
import com.platform.module.masterdata.entity.Customer;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.service.CustomerService;
import com.platform.module.masterdata.service.ProductService;
import com.platform.module.masterdata.vo.CustomerVO;
import com.platform.module.sales.dto.SalesOrderDTO;
import com.platform.module.sales.dto.SalesOrderItemDTO;
import com.platform.module.sales.service.SalesOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 旺店通集成服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WdtIntegrationServiceImpl implements WdtIntegrationService {

    private final ProductService productService;
    private final CustomerService customerService;
    private final SalesOrderService salesOrderService;
    private final InventoryService inventoryService;
    private final SyncTaskService syncTaskService;
    private final HttpClientUtil httpClientUtil;

    @Value("${integration.wdt.base-url:http://wdt-api.example.com}")
    private String wdtBaseUrl;

    @Value("${integration.wdt.product-sync-url:/api/product/sync}")
    private String productSyncUrl;
    
    @Value("${integration.wdt.default-warehouse-id:1}")
    private Long defaultWarehouseId;
    
    @Value("${integration.wdt.default-legal-entity-id:1}")
    private Long defaultLegalEntityId;
    
    @Value("${integration.wdt.auto-delivery:true}")
    private Boolean autoDelivery;

    @Override
    public void syncProduct(Long productId) {
        long startTime = System.currentTimeMillis();
        
        // 查询商品信息
        Product product = productService.getById(productId);
        if (product == null) {
            throw new BusinessException(1001, "商品不存在");
        }

        // 构建同步DTO
        WdtProductSyncDTO syncDTO = new WdtProductSyncDTO();
        BeanUtil.copyProperties(product, syncDTO);
        syncDTO.setPlatformProductCode(product.getProductCode());

        String requestData = JSON.toJSONString(syncDTO);

        // 创建同步任务
        SyncTask task = syncTaskService.createTask(
            SyncTaskType.MASTER_DATA.getCode(),
            TargetSystem.WDT.getCode(),
            "product",
            productId,
            product.getProductCode(),
            requestData
        );

        try {
            // 开始同步
            syncTaskService.startSync(task.getId());
            syncTaskService.addLog(task.getId(), task.getTaskNo(), 2, 
                "开始同步商品到旺店通: " + product.getProductCode(), null);

            // 调用旺店通接口
            String url = wdtBaseUrl + productSyncUrl;
            String response = httpClientUtil.post(url, syncDTO);

            long duration = System.currentTimeMillis() - startTime;

            // 同步成功
            syncTaskService.syncSuccess(task.getId(), response, duration);
            syncTaskService.addLog(task.getId(), task.getTaskNo(), 2, 
                "同步成功,耗时: " + duration + "ms", null);

            log.info("商品同步到旺店通成功: ProductCode={}, Duration={}ms", product.getProductCode(), duration);

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            
            // 同步失败
            syncTaskService.syncFailed(task.getId(), e.getMessage(), duration);
            syncTaskService.addLog(task.getId(), task.getTaskNo(), 4, 
                "同步失败: " + e.getMessage(), getStackTrace(e));

            log.error("商品同步到旺店通失败: ProductCode={}, Error={}", product.getProductCode(), e.getMessage(), e);
            throw new BusinessException(5002, "旺店通接口调用失败: " + e.getMessage());
        }
    }

    @Override
    public void batchSyncProducts() {
        log.info("开始批量同步商品到旺店通");

        // 查询所有启用的商品（TODO: syncToWdt字段已删除，改为查询所有启用商品）
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);
        List<Product> products = productService.list(wrapper);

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

        log.info("批量同步商品完成: 总数={}, 成功={}, 失败={}", products.size(), successCount, failCount);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void receiveSalesOrder(WdtSalesOrderDTO orderDTO) {
        long startTime = System.currentTimeMillis();
        log.info("接收旺店通销售订单: {}", orderDTO.getWdtOrderNo());

        // 创建同步任务
        SyncTask task = syncTaskService.createTask(
            SyncTaskType.BUSINESS_DOC.getCode(),
            TargetSystem.WDT.getCode(),
            "sales_order",
            null,
            orderDTO.getWdtOrderNo(),
            JSON.toJSONString(orderDTO)
        );

        try {
            // 开始同步
            syncTaskService.startSync(task.getId());
            syncTaskService.addLog(task.getId(), task.getTaskNo(), 2, 
                "开始处理旺店通销售订单: " + orderDTO.getWdtOrderNo(), null);

            // 1. 验证订单数据
            validateSalesOrder(orderDTO);
            syncTaskService.addLog(task.getId(), task.getTaskNo(), 2, 
                "订单数据验证通过", null);

            // 2. 获取或创建客户
            Long customerId = getOrCreateCustomer(orderDTO);
            syncTaskService.addLog(task.getId(), task.getTaskNo(), 2, 
                "客户处理完成: CustomerId=" + customerId, null);

            // 3. 转换为中台销售订单
            SalesOrderDTO salesOrderDTO = convertToSalesOrder(orderDTO, customerId);
            
            // 4. 创建销售订单
            Long orderId = salesOrderService.create(salesOrderDTO);
            syncTaskService.addLog(task.getId(), task.getTaskNo(), 2, 
                "销售订单创建成功: OrderId=" + orderId, null);

            // 5. 自动提交审核
            salesOrderService.submit(orderId);
            syncTaskService.addLog(task.getId(), task.getTaskNo(), 2, 
                "订单已提交审核", null);

            // 6. 自动审核通过
            salesOrderService.approve(orderId);
            syncTaskService.addLog(task.getId(), task.getTaskNo(), 2, 
                "订单审核通过", null);

            // 7. 自动出库（如果配置了自动出库）
            if (autoDelivery) {
                try {
                    inventoryService.salesDelivery(orderId);
                    syncTaskService.addLog(task.getId(), task.getTaskNo(), 2, 
                        "销售出库完成", null);
                } catch (Exception e) {
                    // 出库失败不影响订单创建
                    syncTaskService.addLog(task.getId(), task.getTaskNo(), 3, 
                        "自动出库失败，需手动处理: " + e.getMessage(), null);
                    log.warn("自动出库失败: OrderId={}, Error={}", orderId, e.getMessage());
                }
            }

            long duration = System.currentTimeMillis() - startTime;
            
            // 同步成功
            String successMsg = String.format("订单处理成功: OrderId=%d, Duration=%dms", orderId, duration);
            syncTaskService.syncSuccess(task.getId(), successMsg, duration);
            syncTaskService.addLog(task.getId(), task.getTaskNo(), 2, successMsg, null);

            log.info("旺店通销售订单处理完成: WdtOrderNo={}, OrderId={}, Duration={}ms", 
                orderDTO.getWdtOrderNo(), orderId, duration);

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            
            // 同步失败
            syncTaskService.syncFailed(task.getId(), e.getMessage(), duration);
            syncTaskService.addLog(task.getId(), task.getTaskNo(), 4, 
                "订单处理失败: " + e.getMessage(), getStackTrace(e));

            log.error("旺店通销售订单处理失败: WdtOrderNo={}, Error={}", 
                orderDTO.getWdtOrderNo(), e.getMessage(), e);
            
            throw new BusinessException(5003, "旺店通订单处理失败: " + e.getMessage());
        }
    }

    /**
     * 验证销售订单数据
     */
    private void validateSalesOrder(WdtSalesOrderDTO orderDTO) {
        if (StrUtil.isBlank(orderDTO.getWdtOrderNo())) {
            throw new BusinessException(4001, "旺店通订单号不能为空");
        }
        
        if (orderDTO.getDetails() == null || orderDTO.getDetails().isEmpty()) {
            throw new BusinessException(4002, "订单明细不能为空");
        }
        
        // 验证商品是否存在
        for (WdtSalesOrderDetailDTO detail : orderDTO.getDetails()) {
            if (StrUtil.isBlank(detail.getPlatformProductCode())) {
                throw new BusinessException(4003, "商品编码不能为空");
            }
            
            LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Product::getProductCode, detail.getPlatformProductCode());
            Product product = productService.getOne(wrapper);
            
            if (product == null) {
                throw new BusinessException(4004, "商品不存在: " + detail.getPlatformProductCode());
            }
            
            if (product.getStatus() != 1) {
                throw new BusinessException(4005, "商品已停用: " + detail.getPlatformProductCode());
            }
        }
    }

    /**
     * 获取或创建客户
     */
    private Long getOrCreateCustomer(WdtSalesOrderDTO orderDTO) {
        // 生成客户编码（基于门店编码或客户电话）
        String customerCode;
        if (StrUtil.isNotBlank(orderDTO.getShopCode())) {
            customerCode = "WDT_SHOP_" + orderDTO.getShopCode();
        } else if (StrUtil.isNotBlank(orderDTO.getCustomerPhone())) {
            customerCode = "WDT_CUST_" + orderDTO.getCustomerPhone();
        } else {
            customerCode = "WDT_CUST_" + System.currentTimeMillis();
        }
        
        // 查询客户是否已存在
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Customer::getCustomerCode, customerCode);
        Customer existingCustomer = customerService.getOne(wrapper);
        
        if (existingCustomer != null) {
            return existingCustomer.getId();
        }
        
        // 创建新客户
        CustomerDTO customerDTO = new CustomerDTO();
        customerDTO.setCustomerCode(customerCode);
        
        // 设置客户名称
        if (StrUtil.isNotBlank(orderDTO.getShopName())) {
            customerDTO.setCustomerName(orderDTO.getShopName());
        } else if (StrUtil.isNotBlank(orderDTO.getCustomerName())) {
            customerDTO.setCustomerName(orderDTO.getCustomerName());
        } else {
            customerDTO.setCustomerName("旺店通客户_" + customerCode);
        }
        
        customerDTO.setCustomerType(1); // 1-线下门店
        customerDTO.setContactPhone(orderDTO.getCustomerPhone());
        customerDTO.setStatus(1); // 启用
        customerDTO.setSyncToWdt(1); // 已同步
        customerDTO.setRemark("旺店通销售订单自动创建");
        
        Long customerId = customerService.createCustomer(customerDTO);
        log.info("自动创建客户成功: CustomerId={}, CustomerCode={}", customerId, customerCode);
        
        return customerId;
    }

    /**
     * 转换为中台销售订单
     */
    private SalesOrderDTO convertToSalesOrder(WdtSalesOrderDTO wdtOrder, Long customerId) {
        SalesOrderDTO salesOrderDTO = new SalesOrderDTO();
        
        // 基本信息
        salesOrderDTO.setCustomerId(customerId);
        salesOrderDTO.setLegalEntityId(defaultLegalEntityId);
        salesOrderDTO.setWarehouseId(defaultWarehouseId);
        
        // 订单日期
        if (wdtOrder.getOrderDate() != null) {
            salesOrderDTO.setOrderDate(wdtOrder.getOrderDate().toLocalDate());
        } else {
            salesOrderDTO.setOrderDate(LocalDate.now());
        }
        
        // 备注（包含旺店通订单号）
        String remark = "旺店通订单: " + wdtOrder.getWdtOrderNo();
        if (StrUtil.isNotBlank(wdtOrder.getRemark())) {
            remark += " | " + wdtOrder.getRemark();
        }
        salesOrderDTO.setRemark(remark);
        
        // 转换订单明细
        List<SalesOrderItemDTO> items = new ArrayList<>();
        for (WdtSalesOrderDetailDTO detail : wdtOrder.getDetails()) {
            // 查询商品ID
            LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Product::getProductCode, detail.getPlatformProductCode());
            Product product = productService.getOne(wrapper);
            
            if (product == null) {
                throw new BusinessException(4004, "商品不存在: " + detail.getPlatformProductCode());
            }
            
            SalesOrderItemDTO item = new SalesOrderItemDTO();
            item.setProductId(product.getId());
            item.setQuantity(detail.getQuantity().intValue());
            item.setUnitPrice(detail.getUnitPrice());
            item.setRemark(detail.getRemark());
            
            items.add(item);
        }
        
        salesOrderDTO.setItems(items);
        
        return salesOrderDTO;
    }

    /**
     * 获取异常堆栈信息
     */
    private String getStackTrace(Exception e) {
        StringBuilder sb = new StringBuilder();
        sb.append(e.getClass().getName()).append(": ").append(e.getMessage()).append("\n");
        for (StackTraceElement element : e.getStackTrace()) {
            sb.append("\tat ").append(element.toString()).append("\n");
            if (sb.length() > 2000) break; // 限制长度
        }
        return sb.toString();
    }
}
