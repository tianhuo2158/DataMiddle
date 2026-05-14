package com.platform.module.sales.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.exception.BusinessException;
import com.platform.module.inventory.entity.BatchInfo;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.mapper.BatchMapper;
import com.platform.module.inventory.mapper.StockMapper;
import com.platform.module.masterdata.entity.Customer;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.mapper.CustomerMapper;
import com.platform.module.masterdata.mapper.ProductMapper;
import com.platform.module.system.entity.Warehouse;
import com.platform.module.system.mapper.WarehouseMapper;
import com.platform.module.sales.dto.SalesReturnDTO;
import com.platform.module.sales.dto.SalesReturnItemDTO;
import com.platform.module.sales.entity.SalesOrder;
import com.platform.module.sales.entity.SalesReturn;
import com.platform.module.sales.entity.SalesReturnInbound;
import com.platform.module.sales.entity.SalesReturnItem;
import com.platform.module.sales.mapper.SalesOrderMapper;
import com.platform.module.sales.mapper.SalesReturnInboundMapper;
import com.platform.module.sales.mapper.SalesReturnItemMapper;
import com.platform.module.sales.mapper.SalesReturnMapper;
import com.platform.module.sales.service.SalesReturnService;
import com.platform.module.sales.vo.SalesReturnItemVO;
import com.platform.module.sales.vo.SalesReturnVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 销售退货服务实现
 *
 * @author system
 * @since 2026-01-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SalesReturnServiceImpl implements SalesReturnService {

    private final SalesReturnMapper salesReturnMapper;
    private final SalesReturnItemMapper salesReturnItemMapper;
    private final SalesReturnInboundMapper salesReturnInboundMapper;
    private final SalesOrderMapper salesOrderMapper;
    private final CustomerMapper customerMapper;
    private final WarehouseMapper warehouseMapper;
    private final ProductMapper productMapper;
    private final StockMapper stockMapper;
    private final BatchMapper batchMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(SalesReturnDTO dto) {
        log.info("创建退货单, orderId={}", dto.getOrderId());

        // 1. 验证订单
        SalesOrder order = salesOrderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() < 2) {
            throw new BusinessException("只有已审核的订单才能退货");
        }

        // 2. 查询客户和仓库信息
        Customer customer = customerMapper.selectById(dto.getCustomerId());
        Warehouse warehouse = warehouseMapper.selectById(dto.getWarehouseId());

        // 3. 创建退货主单
        SalesReturn salesReturn = new SalesReturn();
        salesReturn.setReturnNo(generateReturnNo());
        salesReturn.setOrderId(dto.getOrderId());
        salesReturn.setOrderNo(order.getOrderNo());
        salesReturn.setDeliveryId(dto.getDeliveryId());
        salesReturn.setCustomerId(dto.getCustomerId());
        salesReturn.setCustomerCode(dto.getCustomerCode());
        salesReturn.setCustomerName(customer != null ? customer.getCustomerName() : null);
        salesReturn.setLegalEntityId(dto.getLegalEntityId());
        salesReturn.setReturnType(dto.getReturnType());
        salesReturn.setReturnReason(dto.getReturnReason());
        salesReturn.setReturnDate(dto.getReturnDate());
        salesReturn.setWarehouseId(dto.getWarehouseId());
        salesReturn.setWarehouseName(warehouse != null ? warehouse.getWarehouseName() : null);
        salesReturn.setNeedQualityCheck(dto.getNeedQualityCheck());
        salesReturn.setRemark(dto.getRemark());
        
        if (dto.getAttachmentUrls() != null && !dto.getAttachmentUrls().isEmpty()) {
            salesReturn.setAttachmentUrls(String.join(",", dto.getAttachmentUrls()));
        }
        
        salesReturn.setStatus(0); // 待审核
        salesReturn.setRefundStatus(0); // 未退款
        salesReturn.setCreateTime(LocalDateTime.now());
        salesReturn.setCreateBy("system"); // TODO: 从上下文获取当前用户

        salesReturnMapper.insert(salesReturn);

        // 4. 创建退货明细
        Integer totalQuantity = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (SalesReturnItemDTO itemDTO : dto.getItems()) {
            // 查询商品信息
            Product product = productMapper.selectById(itemDTO.getProductId());
            
            SalesReturnItem item = new SalesReturnItem();
            item.setReturnId(salesReturn.getId());
            item.setOrderItemId(itemDTO.getOrderItemId());
            item.setDeliveryItemId(itemDTO.getDeliveryItemId());
            item.setProductId(itemDTO.getProductId());
            item.setProductCode(itemDTO.getProductCode());
            
            if (product != null) {
                item.setProductName(product.getProductName());
                item.setProductSpec(product.getProductSpec());
                item.setUnit(product.getUnit());
            }
            
            item.setBatchNo(itemDTO.getBatchNo());
            item.setQuantity(itemDTO.getQuantity());
            item.setUnitPrice(itemDTO.getUnitPrice());
            item.setAmount(itemDTO.getUnitPrice().multiply(new BigDecimal(itemDTO.getQuantity())));
            item.setReason(itemDTO.getReason());
            item.setReasonType(itemDTO.getReasonType());
            item.setQualityStatus(itemDTO.getQualityStatus());
            item.setQualityRemark(itemDTO.getQualityRemark());
            item.setInboundQuantity(0);
            item.setCreateTime(LocalDateTime.now());

            salesReturnItemMapper.insert(item);

            totalQuantity += itemDTO.getQuantity();
            totalAmount = totalAmount.add(item.getAmount());
        }

        // 5. 更新退货单汇总信息
        salesReturn.setTotalQuantity(totalQuantity);
        salesReturn.setTotalAmount(totalAmount);
        salesReturnMapper.updateById(salesReturn);

        log.info("退货单创建成功, returnId={}, returnNo={}", salesReturn.getId(), salesReturn.getReturnNo());
        return salesReturn.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id, String approver, String approveRemark) {
        log.info("审核退货单, id={}, approver={}", id, approver);

        SalesReturn salesReturn = salesReturnMapper.selectById(id);
        if (salesReturn == null) {
            throw new BusinessException("退货单不存在");
        }
        if (salesReturn.getStatus() != 0) {
            throw new BusinessException("只有待审核状态才能审核");
        }

        salesReturn.setStatus(1); // 已审核待入库
        salesReturn.setApproveBy(approver);
        salesReturn.setApproveTime(LocalDateTime.now());
        salesReturn.setApproveRemark(approveRemark);
        salesReturn.setUpdateTime(LocalDateTime.now());

        salesReturnMapper.updateById(salesReturn);

        log.info("退货单审核成功, id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long id, String rejectReason) {
        log.info("驳回退货单, id={}, reason={}", id, rejectReason);

        SalesReturn salesReturn = salesReturnMapper.selectById(id);
        if (salesReturn == null) {
            throw new BusinessException("退货单不存在");
        }
        if (salesReturn.getStatus() != 0) {
            throw new BusinessException("只有待审核状态才能驳回");
        }

        salesReturn.setStatus(9); // 已取消
        salesReturn.setApproveRemark(rejectReason);
        salesReturn.setUpdateTime(LocalDateTime.now());

        salesReturnMapper.updateById(salesReturn);

        log.info("退货单驳回成功, id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processInbound(Long id) {
        log.info("处理退货入库, id={}", id);

        SalesReturn salesReturn = salesReturnMapper.selectById(id);
        if (salesReturn == null) {
            throw new BusinessException("退货单不存在");
        }
        if (salesReturn.getStatus() != 1) {
            throw new BusinessException("只有已审核状态才能入库");
        }

        // 查询退货明细
        List<SalesReturnItem> items = salesReturnItemMapper.selectList(
            new LambdaQueryWrapper<SalesReturnItem>()
                .eq(SalesReturnItem::getReturnId, id)
        );

        if (items.isEmpty()) {
            throw new BusinessException("退货明细为空");
        }

        // 处理每个明细的入库
        for (SalesReturnItem item : items) {
            processItemInbound(salesReturn, item);
        }

        // 更新退货单状态
        salesReturn.setStatus(2); // 已入库
        salesReturn.setUpdateTime(LocalDateTime.now());
        salesReturnMapper.updateById(salesReturn);

        log.info("退货入库成功, id={}", id);
    }

    /**
     * 处理单个明细的入库
     */
    private void processItemInbound(SalesReturn salesReturn, SalesReturnItem item) {
        // 1. 根据质量状态决定处理方式
        if (item.getQualityStatus() == null || item.getQualityStatus() == 1) {
            // 合格商品：生成新批次并增加库存
            String newBatchNo = generateBatchNo();
            
            // 创建新批次
            BatchInfo batchInfo = new BatchInfo();
            batchInfo.setBatchNo(newBatchNo);
            batchInfo.setProductId(item.getProductId());
            batchInfo.setWarehouseId(salesReturn.getWarehouseId());
            batchInfo.setInboundQty(new BigDecimal(item.getQuantity()));
            batchInfo.setAvailableQty(new BigDecimal(item.getQuantity()));
            batchInfo.setLockedQty(BigDecimal.ZERO);
            batchInfo.setOutboundQty(BigDecimal.ZERO);
            batchInfo.setInboundDate(LocalDateTime.now());
            batchInfo.setStatus(1); // 正常
            batchInfo.setRemark("销售退货入库: " + salesReturn.getReturnNo());
            batchInfo.setCreateTime(LocalDateTime.now());
            batchMapper.insert(batchInfo);

            // 增加库存
            increaseStock(salesReturn.getWarehouseId(), item.getProductId(), 
                         item.getQuantity(), salesReturn.getLegalEntityId(), newBatchNo);

            // 记录入库
            recordInbound(salesReturn, item, newBatchNo, 1, 1); // 合格入库，上架销售
            
        } else if (item.getQualityStatus() == 2) {
            // 不合格商品：记录为报废，不增加库存
            recordInbound(salesReturn, item, null, 2, 2); // 不合格，报废
            
        } else if (item.getQualityStatus() == 3) {
            // 待返工商品：生成特殊批次
            String newBatchNo = generateBatchNo() + "-RW"; // RW = Rework
            recordInbound(salesReturn, item, newBatchNo, 3, 3); // 待返工
        }

        // 更新明细入库信息
        item.setInboundQuantity(item.getQuantity());
        item.setInboundTime(LocalDateTime.now());
        salesReturnItemMapper.updateById(item);
    }

    /**
     * 增加库存
     */
    private void increaseStock(Long warehouseId, Long productId, Integer quantity, 
                              Long legalEntityId, String batchNo) {
        // 查询库存记录
        List<Stock> stockList = stockMapper.selectList(
            new LambdaQueryWrapper<Stock>()
                .eq(Stock::getWarehouseId, warehouseId)
                .eq(Stock::getProductId, productId)
                .eq(Stock::getLegalEntityId, legalEntityId)
                .last("LIMIT 1")
        );

        Stock stock;
        if (stockList.isEmpty()) {
            // 创建新库存记录
            stock = new Stock();
            stock.setWarehouseId(warehouseId);
            stock.setProductId(productId);
            stock.setLegalEntityId(legalEntityId);
            stock.setTotalQuantity(quantity);
            stock.setAvailableQuantity(quantity);
            stock.setLockedQuantity(0);
            stock.setVersion(1);
            stockMapper.insert(stock);
        } else {
            // 更新现有库存
            stock = stockList.get(0);
            stock.setTotalQuantity(stock.getTotalQuantity() + quantity);
            stock.setAvailableQuantity(stock.getAvailableQuantity() + quantity);
            stock.setUpdateTime(LocalDateTime.now());
            stockMapper.updateById(stock);
        }

        log.info("退货入库增加库存: productId={}, quantity={}, batchNo={}", 
            productId, quantity, batchNo);
    }

    /**
     * 记录入库信息
     */
    private void recordInbound(SalesReturn salesReturn, SalesReturnItem item, 
                              String newBatchNo, Integer qualityStatus, Integer disposalMethod) {
        SalesReturnInbound inbound = new SalesReturnInbound();
        inbound.setReturnId(salesReturn.getId());
        inbound.setReturnNo(salesReturn.getReturnNo());
        inbound.setInboundNo(generateInboundNo());
        inbound.setWarehouseId(salesReturn.getWarehouseId());
        inbound.setBatchNo(newBatchNo);
        inbound.setOriginalBatchNo(item.getBatchNo());
        inbound.setProductId(item.getProductId());
        inbound.setQuantity(item.getQuantity());
        inbound.setQualityStatus(qualityStatus);
        inbound.setDisposalMethod(disposalMethod);
        inbound.setStockUpdated(qualityStatus == 1 ? 1 : 0);
        inbound.setCreateTime(LocalDateTime.now());
        inbound.setCreateBy("system"); // TODO: 从上下文获取

        salesReturnInboundMapper.insert(inbound);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processRefund(Long id, BigDecimal refundAmount) {
        log.info("处理退款, id={}, amount={}", id, refundAmount);

        SalesReturn salesReturn = salesReturnMapper.selectById(id);
        if (salesReturn == null) {
            throw new BusinessException("退货单不存在");
        }
        if (salesReturn.getStatus() != 2) {
            throw new BusinessException("只有已入库状态才能退款");
        }

        // 累加退款金额
        BigDecimal currentRefundAmount = salesReturn.getRefundAmount() != null 
            ? salesReturn.getRefundAmount() : BigDecimal.ZERO;
        BigDecimal totalRefundAmount = currentRefundAmount.add(refundAmount);

        salesReturn.setRefundAmount(totalRefundAmount);
        salesReturn.setRefundTime(LocalDateTime.now());

        // 判断退款状态
        if (totalRefundAmount.compareTo(salesReturn.getTotalAmount()) >= 0) {
            salesReturn.setRefundStatus(2); // 全部退款
        } else if (totalRefundAmount.compareTo(BigDecimal.ZERO) > 0) {
            salesReturn.setRefundStatus(1); // 部分退款
        }

        salesReturn.setUpdateTime(LocalDateTime.now());
        salesReturnMapper.updateById(salesReturn);

        log.info("退款处理成功, id={}, totalRefundAmount={}", id, totalRefundAmount);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id) {
        log.info("取消退货单, id={}", id);

        SalesReturn salesReturn = salesReturnMapper.selectById(id);
        if (salesReturn == null) {
            throw new BusinessException("退货单不存在");
        }
        if (salesReturn.getStatus() >= 2) {
            throw new BusinessException("已入库的退货单不能取消");
        }

        salesReturn.setStatus(9); // 已取消
        salesReturn.setUpdateTime(LocalDateTime.now());
        salesReturnMapper.updateById(salesReturn);

        log.info("退货单取消成功, id={}", id);
    }

    @Override
    public Page<SalesReturnVO> page(Page<SalesReturnVO> page, String returnNo, String orderNo, Long customerId, Integer status) {
        LambdaQueryWrapper<SalesReturn> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(returnNo != null, SalesReturn::getReturnNo, returnNo)
               .eq(orderNo != null, SalesReturn::getOrderNo, orderNo)
               .eq(customerId != null, SalesReturn::getCustomerId, customerId)
               .eq(status != null, SalesReturn::getStatus, status)
               .orderByDesc(SalesReturn::getCreateTime);

        Page<SalesReturn> entityPage = salesReturnMapper.selectPage(
            new Page<>(page.getCurrent(), page.getSize()), wrapper);

        Page<SalesReturnVO> voPage = new Page<>(page.getCurrent(), page.getSize(), entityPage.getTotal());
        List<SalesReturnVO> voList = entityPage.getRecords().stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public SalesReturnVO getById(Long id) {
        SalesReturn salesReturn = salesReturnMapper.selectById(id);
        if (salesReturn == null) {
            throw new BusinessException("退货单不存在");
        }

        SalesReturnVO vo = convertToVO(salesReturn);

        // 查询明细
        List<SalesReturnItem> items = salesReturnItemMapper.selectList(
            new LambdaQueryWrapper<SalesReturnItem>()
                .eq(SalesReturnItem::getReturnId, id)
        );

        List<SalesReturnItemVO> itemVOs = items.stream()
            .map(this::convertItemToVO)
            .collect(Collectors.toList());

        vo.setItems(itemVOs);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void qualityCheckComplete(Long id, Integer qualityCheckResult, String qualityCheckBy) {
        log.info("质检完成, id={}, result={}, by={}", id, qualityCheckResult, qualityCheckBy);

        SalesReturn salesReturn = salesReturnMapper.selectById(id);
        if (salesReturn == null) {
            throw new BusinessException("退货单不存在");
        }

        salesReturn.setQualityCheckStatus(2); // 质检完成
        salesReturn.setQualityCheckResult(qualityCheckResult);
        salesReturn.setQualityCheckBy(qualityCheckBy);
        salesReturn.setQualityCheckTime(LocalDateTime.now());
        salesReturn.setUpdateTime(LocalDateTime.now());

        salesReturnMapper.updateById(salesReturn);

        log.info("质检完成, id={}", id);
    }

    /**
     * 转换为VO
     */
    private SalesReturnVO convertToVO(SalesReturn entity) {
        SalesReturnVO vo = new SalesReturnVO();
        BeanUtils.copyProperties(entity, vo);
        
        // 设置类型名称
        vo.setReturnTypeName(getReturnTypeName(entity.getReturnType()));
        vo.setStatusName(getStatusName(entity.getStatus()));
        vo.setRefundStatusName(getRefundStatusName(entity.getRefundStatus()));
        vo.setQualityCheckStatusName(getQualityCheckStatusName(entity.getQualityCheckStatus()));
        vo.setQualityCheckResultName(getQualityCheckResultName(entity.getQualityCheckResult()));
        
        // 处理附件URL
        if (entity.getAttachmentUrls() != null && !entity.getAttachmentUrls().isEmpty()) {
            vo.setAttachmentUrls(Arrays.asList(entity.getAttachmentUrls().split(",")));
        }
        
        return vo;
    }

    /**
     * 转换明细为VO
     */
    private SalesReturnItemVO convertItemToVO(SalesReturnItem entity) {
        SalesReturnItemVO vo = new SalesReturnItemVO();
        BeanUtils.copyProperties(entity, vo);
        
        vo.setReasonTypeName(getReasonTypeName(entity.getReasonType()));
        vo.setQualityStatusName(getItemQualityStatusName(entity.getQualityStatus()));
        
        return vo;
    }

    /**
     * 生成退货单号
     */
    private String generateReturnNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return "RTN" + dateStr + RandomUtil.randomNumbers(4);
    }

    /**
     * 生成入库单号
     */
    private String generateInboundNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return "RIB" + dateStr + RandomUtil.randomNumbers(4);
    }

    /**
     * 生成批次号
     */
    private String generateBatchNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return "B" + dateStr + RandomUtil.randomNumbers(6);
    }

    // ========== 状态名称转换方法 ==========
    
    private String getReturnTypeName(Integer type) {
        if (type == null) return null;
        switch (type) {
            case 1: return "质量问题";
            case 2: return "订单错误";
            case 3: return "客户原因";
            case 4: return "其他";
            default: return "未知";
        }
    }

    private String getStatusName(Integer status) {
        if (status == null) return null;
        switch (status) {
            case 0: return "待审核";
            case 1: return "已审核待入库";
            case 2: return "已入库";
            case 9: return "已取消";
            default: return "未知";
        }
    }

    private String getRefundStatusName(Integer status) {
        if (status == null) return null;
        switch (status) {
            case 0: return "未退款";
            case 1: return "部分退款";
            case 2: return "全部退款";
            default: return "未知";
        }
    }

    private String getQualityCheckStatusName(Integer status) {
        if (status == null) return null;
        switch (status) {
            case 0: return "待质检";
            case 1: return "质检中";
            case 2: return "质检完成";
            default: return "未知";
        }
    }

    private String getQualityCheckResultName(Integer result) {
        if (result == null) return null;
        switch (result) {
            case 1: return "合格";
            case 2: return "不合格";
            default: return "未知";
        }
    }

    private String getReasonTypeName(Integer type) {
        if (type == null) return null;
        switch (type) {
            case 1: return "质量问题";
            case 2: return "规格错误";
            case 3: return "数量错误";
            case 4: return "破损";
            case 5: return "其他";
            default: return "未知";
        }
    }

    private String getItemQualityStatusName(Integer status) {
        if (status == null) return null;
        switch (status) {
            case 1: return "合格可再销售";
            case 2: return "不合格需报废";
            case 3: return "可返工";
            default: return "未知";
        }
    }
}
