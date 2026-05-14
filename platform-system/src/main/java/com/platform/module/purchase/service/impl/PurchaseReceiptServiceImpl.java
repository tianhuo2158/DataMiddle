package com.platform.module.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.module.purchase.entity.*;
import com.platform.module.purchase.mapper.*;
import com.platform.module.purchase.service.PurchaseReceiptService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * 采购收货单Service实现
 */
@Service
@RequiredArgsConstructor
public class PurchaseReceiptServiceImpl extends ServiceImpl<PurchaseReceiptMapper, PurchaseReceipt> 
        implements PurchaseReceiptService {

    private final PurchaseReceiptItemMapper receiptItemMapper;
    private final PurchaseOrderMapper purchaseOrderMapper;
    private final PurchaseOrderItemMapper purchaseOrderItemMapper;
    private final PurchaseInboundMapper inboundMapper;
    private final PurchaseInboundItemMapper inboundItemMapper;

    @Override
    public Page<PurchaseReceipt> pageReceipts(Page<PurchaseReceipt> page, PurchaseReceipt query) {
        LambdaQueryWrapper<PurchaseReceipt> wrapper = new LambdaQueryWrapper<>();
        
        if (query != null) {
            wrapper.eq(query.getOrderId() != null, PurchaseReceipt::getOrderId, query.getOrderId())
                   .eq(query.getSupplierId() != null, PurchaseReceipt::getSupplierId, query.getSupplierId())
                   .eq(query.getWarehouseId() != null, PurchaseReceipt::getWarehouseId, query.getWarehouseId())
                   .eq(query.getStatus() != null, PurchaseReceipt::getStatus, query.getStatus())
                   .like(query.getReceiptNo() != null, PurchaseReceipt::getReceiptNo, query.getReceiptNo())
                   .like(query.getSupplierName() != null, PurchaseReceipt::getSupplierName, query.getSupplierName());
        }
        
        wrapper.orderByDesc(PurchaseReceipt::getReceiptDate);
        return this.page(page, wrapper);
    }

    @Override
    public PurchaseReceipt getReceiptWithItems(Long id) {
        PurchaseReceipt receipt = this.getById(id);
        if (receipt == null) {
            throw new RuntimeException("收货单不存在");
        }
        return receipt;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PurchaseReceipt createReceipt(Long orderId) {
        // 查询采购订单
        PurchaseOrder order = purchaseOrderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("采购订单不存在");
        }

        // 查询订单明细
        List<PurchaseOrderItem> orderItems = purchaseOrderItemMapper.selectList(
            new LambdaQueryWrapper<PurchaseOrderItem>().eq(PurchaseOrderItem::getOrderId, orderId)
        );
        if (orderItems.isEmpty()) {
            throw new RuntimeException("订单明细不存在");
        }

        // 创建收货单
        PurchaseReceipt receipt = new PurchaseReceipt();
        receipt.setLegalEntityId(order.getLegalEntityId()); // 设置法人主体ID
        receipt.setReceiptNo(generateReceiptNo());
        receipt.setReceiptDate(LocalDate.now());
        receipt.setOrderId(order.getId());
        receipt.setOrderNo(order.getOrderNo());
        receipt.setSupplierId(order.getSupplierId());
        receipt.setSupplierName(order.getSupplierName());
        receipt.setWarehouseId(order.getWarehouseId());
        receipt.setWarehouseName(order.getWarehouseName());
        receipt.setReceiptType("NORMAL");
        receipt.setStatus(1); // 待收货
        receipt.setQualityCheckRequired(true);
        
        // 计算总数量和总金额
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalAmt = BigDecimal.ZERO;
        for (PurchaseOrderItem item : orderItems) {
            totalQty = totalQty.add(item.getQuantity());
            totalAmt = totalAmt.add(item.getSubtotal());
        }
        receipt.setTotalQuantity(totalQty);
        receipt.setTotalAmount(totalAmt);
        
        this.save(receipt);

        // 创建收货明细
        int lineNumber = 1;
        for (PurchaseOrderItem orderItem : orderItems) {
            PurchaseReceiptItem receiptItem = new PurchaseReceiptItem();
            receiptItem.setReceiptId(receipt.getId());
            receiptItem.setReceiptNo(receipt.getReceiptNo());
            receiptItem.setLineNumber(lineNumber++);
            receiptItem.setOrderItemId(orderItem.getId());
            receiptItem.setProductId(orderItem.getProductId());
            receiptItem.setProductName(orderItem.getProductName());
            receiptItem.setProductCode(orderItem.getProductCode());
            receiptItem.setSpecification(orderItem.getSpecification());
            receiptItem.setUnit(orderItem.getUnit());
            receiptItem.setOrderQuantity(orderItem.getQuantity());
            receiptItem.setReceivedQuantity(BigDecimal.ZERO);
            receiptItem.setCurrentQuantity(orderItem.getQuantity());
            receiptItem.setUnitPrice(orderItem.getUnitPrice());
            receiptItem.setSubtotal(orderItem.getSubtotal());
            receiptItem.setQualityStatus("PENDING");
            receiptItemMapper.insert(receiptItem);
        }

        return receipt;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean receiveGoods(Long receiptId, List<Long> itemIds) {
        // 查询收货单
        PurchaseReceipt receipt = this.getById(receiptId);
        if (receipt == null) {
            throw new RuntimeException("收货单不存在");
        }
        if (receipt.getStatus() != 1 && receipt.getStatus() != 2) {
            throw new RuntimeException("收货单状态不正确");
        }

        // 更新明细为已收货
        for (Long itemId : itemIds) {
            PurchaseReceiptItem item = receiptItemMapper.selectById(itemId);
            if (item != null) {
                item.setReceivedQuantity(item.getCurrentQuantity());
                item.setQualityStatus("PENDING");
                receiptItemMapper.updateById(item);
            }
        }

        // 更新收货单状态
        receipt.setStatus(3); // 收货完成
        receipt.setReceiptTime(LocalDateTime.now());
        this.updateById(receipt);

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean submitQualityCheck(Long receiptId) {
        PurchaseReceipt receipt = this.getById(receiptId);
        if (receipt == null) {
            throw new RuntimeException("收货单不存在");
        }
        
        receipt.setStatus(4); // 待质检
        receipt.setQualityCheckStatus("PENDING");
        return this.updateById(receipt);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long generateInbound(Long receiptId) {
        // 查询收货单
        PurchaseReceipt receipt = this.getById(receiptId);
        if (receipt == null) {
            throw new RuntimeException("收货单不存在");
        }
        if (receipt.getStatus() < 6) {
            throw new RuntimeException("收货单未完成质检");
        }

        // 查询收货明细（只入库合格品）
        List<PurchaseReceiptItem> receiptItems = receiptItemMapper.selectList(
            new LambdaQueryWrapper<PurchaseReceiptItem>()
                .eq(PurchaseReceiptItem::getReceiptId, receiptId)
                .eq(PurchaseReceiptItem::getQualityStatus, "PASSED")
        );

        if (receiptItems.isEmpty()) {
            throw new RuntimeException("没有合格的收货明细");
        }

        // 创建入库单
        PurchaseInbound inbound = new PurchaseInbound();
        inbound.setInboundNo(generateInboundNo());
        inbound.setInboundDate(LocalDate.now().atStartOfDay());
        inbound.setReceiptId(receipt.getId());
        inbound.setOrderId(receipt.getOrderId());
        inbound.setSupplierId(receipt.getSupplierId());
        inbound.setSupplierName(receipt.getSupplierName());
        inbound.setWarehouseId(receipt.getWarehouseId());
        inbound.setWarehouseName(receipt.getWarehouseName());
        inbound.setInboundType("PURCHASE");
        inbound.setStatus("PENDING"); // 待审核

        // 计算总数量和总金额
        BigDecimal totalAmt = BigDecimal.ZERO;
        for (PurchaseReceiptItem item : receiptItems) {
            totalAmt = totalAmt.add(item.getQualifiedQuantity().multiply(item.getUnitPrice()));
        }
        inbound.setTotalAmount(totalAmt);
        inbound.setFreightAmount(BigDecimal.ZERO);
        inbound.setOtherAmount(BigDecimal.ZERO);
        inbound.setTotalCost(totalAmt);
        inbound.setLegalEntityId(1L);
        inbound.setCreatedBy("system");

        inboundMapper.insert(inbound);

        // 创建入库明细
        for (PurchaseReceiptItem receiptItem : receiptItems) {
            PurchaseInboundItem inboundItem = new PurchaseInboundItem();
            inboundItem.setInboundId(inbound.getId());
            inboundItem.setInboundNo(inbound.getInboundNo());
            inboundItem.setProductId(receiptItem.getProductId());
            inboundItem.setProductName(receiptItem.getProductName());
            inboundItem.setProductCode(receiptItem.getProductCode());
            inboundItem.setSpecification(receiptItem.getSpecification());
            inboundItem.setUnit(receiptItem.getUnit());
            inboundItem.setInboundQuantity(receiptItem.getQualifiedQuantity());
            inboundItem.setQualifiedQuantity(receiptItem.getQualifiedQuantity());
            inboundItem.setUnqualifiedQuantity(BigDecimal.ZERO);
            inboundItem.setUnitPrice(receiptItem.getUnitPrice());
            inboundItem.setTotalAmount(receiptItem.getQualifiedQuantity().multiply(receiptItem.getUnitPrice()));
            inboundItem.setUnitCost(receiptItem.getUnitPrice());
            inboundItem.setTotalCost(receiptItem.getQualifiedQuantity().multiply(receiptItem.getUnitPrice()));
            inboundItem.setBatchNo(receiptItem.getBatchNo());
            inboundItem.setProductionDate(receiptItem.getProductionDate());
            inboundItem.setExpireDate(receiptItem.getExpiryDate());
            inboundItem.setLocationCode(receiptItem.getLocationCode());
            inboundItem.setLegalEntityId(1L);
            inboundItem.setCreatedBy("system");
            inboundItemMapper.insert(inboundItem);
        }

        // 更新收货单状态
        receipt.setStatus(7); // 待入库
        receipt.setInboundStatus("PENDING");
        this.updateById(receipt);

        return inbound.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean cancelReceipt(Long receiptId, String reason) {
        PurchaseReceipt receipt = this.getById(receiptId);
        if (receipt == null) {
            throw new RuntimeException("收货单不存在");
        }
        
        receipt.setStatus(9); // 已取消
        receipt.setRemark(reason);
        return this.updateById(receipt);
    }

    @Override
    public List<PurchaseReceipt> listByOrderId(Long orderId) {
        return baseMapper.selectByOrderId(orderId);
    }

    @Override
    public Object getReceiptStatistics(Long orderId) {
        Map<String, Object> stats = new HashMap<>();
        
        // 查询订单的所有收货单
        List<PurchaseReceipt> receipts = this.listByOrderId(orderId);
        
        stats.put("totalReceipts", receipts.size());
        stats.put("receivedQuantity", receipts.stream()
            .map(PurchaseReceipt::getReceivedQuantity)
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        stats.put("qualifiedQuantity", receipts.stream()
            .map(PurchaseReceipt::getQualifiedQuantity)
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        
        return stats;
    }

    /**
     * 生成收货单号
     */
    private String generateReceiptNo() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "PR" + date;
        
        // 查询今天已有的最大单号
        LambdaQueryWrapper<PurchaseReceipt> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(PurchaseReceipt::getReceiptNo, prefix)
               .orderByDesc(PurchaseReceipt::getReceiptNo)
               .last("LIMIT 1");
        
        PurchaseReceipt lastReceipt = this.getOne(wrapper);
        if (lastReceipt != null) {
            try {
                String lastNo = lastReceipt.getReceiptNo();
                // 确保单号格式正确：PR + 8位日期 + 5位流水号
                if (lastNo != null && lastNo.length() >= 5) {
                    String lastSeqStr = lastNo.substring(lastNo.length() - 5);
                    int seq = Integer.parseInt(lastSeqStr) + 1;
                    return prefix + String.format("%05d", seq);
                }
            } catch (Exception e) {
                // MyBatis Log不支持占位符，使用简单字符串
                log.warn("解析收货单号失败，使用默认序号");
            }
        }
        
        return prefix + "00001";
    }

    /**
     * 生成入库单号
     */
    private String generateInboundNo() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "IB" + date;
        
        LambdaQueryWrapper<PurchaseInbound> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(PurchaseInbound::getInboundNo, prefix)
               .orderByDesc(PurchaseInbound::getInboundNo)
               .last("LIMIT 1");
        
        PurchaseInbound lastInbound = inboundMapper.selectOne(wrapper);
        if (lastInbound != null) {
            String lastNo = lastInbound.getInboundNo();
            int seq = Integer.parseInt(lastNo.substring(lastNo.length() - 5)) + 1;
            return prefix + String.format("%05d", seq);
        }
        
        return prefix + "00001";
    }
}
