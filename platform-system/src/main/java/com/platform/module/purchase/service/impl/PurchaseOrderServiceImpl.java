package com.platform.module.purchase.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.exception.BusinessException;
import com.platform.module.purchase.dto.PurchaseOrderApprovalDTO;
import com.platform.module.purchase.dto.PurchaseOrderCreateDTO;
import com.platform.module.purchase.dto.PurchaseOrderItemDTO;
import com.platform.module.purchase.entity.PurchaseOrder;
import com.platform.module.purchase.entity.PurchaseOrderApproval;
import com.platform.module.purchase.entity.PurchaseOrderItem;
import com.platform.module.purchase.mapper.PurchaseOrderApprovalMapper;
import com.platform.module.purchase.mapper.PurchaseOrderItemMapper;
import com.platform.module.purchase.mapper.PurchaseOrderMapper;
import com.platform.module.purchase.service.PurchaseOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 采购订单Service实现类
 */
@Slf4j
@Service
public class PurchaseOrderServiceImpl extends ServiceImpl<PurchaseOrderMapper, PurchaseOrder> implements PurchaseOrderService {

    @Autowired
    private PurchaseOrderItemMapper itemMapper;

    @Autowired
    private PurchaseOrderApprovalMapper approvalMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(PurchaseOrderCreateDTO createDTO) {
        // 生成订单编号
        String orderNo = generateOrderNo();

        // 创建订单主记录
        PurchaseOrder order = new PurchaseOrder();
        order.setOrderNo(orderNo);
        order.setOrderDate(LocalDate.now());
        order.setRequisitionId(createDTO.getRequisitionId());
        order.setRequisitionNo(createDTO.getRequisitionNo());
        order.setSupplierId(createDTO.getSupplierId());
        order.setSupplierName(createDTO.getSupplierName());
        order.setSupplierContact(createDTO.getSupplierContact());
        order.setSupplierPhone(createDTO.getSupplierPhone());
        order.setOrderType(createDTO.getOrderType());
        order.setPaymentMethod(createDTO.getPaymentMethod());
        order.setPaymentTerm(createDTO.getPaymentTerm());
        order.setCurrency(StringUtils.hasText(createDTO.getCurrency()) ? createDTO.getCurrency() : "CNY");
        order.setExchangeRate(createDTO.getExchangeRate() != null ? createDTO.getExchangeRate() : BigDecimal.ONE);
        order.setDiscountAmount(createDTO.getDiscountAmount() != null ? createDTO.getDiscountAmount() : BigDecimal.ZERO);
        order.setFreightAmount(createDTO.getFreightAmount() != null ? createDTO.getFreightAmount() : BigDecimal.ZERO);
        order.setTaxAmount(createDTO.getTaxAmount() != null ? createDTO.getTaxAmount() : BigDecimal.ZERO);
        order.setRequiredDate(createDTO.getRequiredDate());
        order.setStatus(1); // 草稿
        order.setApprovalStatus("PENDING");
        order.setCurrentApprovalLevel(0);
        order.setRequiredApprovalLevel(2);
        order.setSentToSupplier(false);
        order.setConfirmedBySupplier(false);
        order.setBuyer(createDTO.getBuyer());
        order.setBuyerPhone(createDTO.getBuyerPhone());
        order.setDepartment(createDTO.getDepartment());
        order.setDeliveryAddress(createDTO.getDeliveryAddress());
        order.setRemark(createDTO.getRemark());

        // 计算总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (PurchaseOrderItemDTO itemDTO : createDTO.getItems()) {
            BigDecimal subtotal = itemDTO.getQuantity().multiply(itemDTO.getUnitPrice());
            totalAmount = totalAmount.add(subtotal);
        }
        order.setTotalAmount(totalAmount);
        
        // 计算最终金额 = 总金额 - 折扣 + 运费 + 税额
        BigDecimal finalAmount = totalAmount
                .subtract(order.getDiscountAmount())
                .add(order.getFreightAmount())
                .add(order.getTaxAmount());
        order.setFinalAmount(finalAmount);

        this.save(order);

        // 保存订单明细
        int lineNumber = 1;
        for (PurchaseOrderItemDTO itemDTO : createDTO.getItems()) {
            PurchaseOrderItem item = new PurchaseOrderItem();
            item.setOrderId(order.getId());
            item.setOrderNo(orderNo);
            item.setLineNumber(lineNumber++);
            item.setRequisitionItemId(itemDTO.getRequisitionItemId());
            item.setProductId(itemDTO.getProductId());
            item.setProductName(itemDTO.getProductName());
            item.setProductCode(itemDTO.getProductCode());
            item.setSpecification(itemDTO.getSpecification());
            item.setUnit(itemDTO.getUnit());
            item.setQuantity(itemDTO.getQuantity());
            item.setUnitPrice(itemDTO.getUnitPrice());
            item.setDiscountRate(itemDTO.getDiscountRate() != null ? itemDTO.getDiscountRate() : BigDecimal.ZERO);
            item.setTaxRate(itemDTO.getTaxRate() != null ? itemDTO.getTaxRate() : BigDecimal.ZERO);
            item.setSubtotal(itemDTO.getQuantity().multiply(itemDTO.getUnitPrice()));
            item.setReceivedQuantity(BigDecimal.ZERO);
            item.setInvoicedQuantity(BigDecimal.ZERO);
            item.setRequiredDate(itemDTO.getRequiredDate());
            item.setQualityStandard(itemDTO.getQualityStandard());
            item.setRemark(itemDTO.getRemark());

            itemMapper.insert(item);
        }

        log.info("创建采购订单成功，订单号: {}, ID: {}", orderNo, order.getId());
        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitForApproval(Long orderId) {
        PurchaseOrder order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("采购订单不存在");
        }

        if (order.getStatus() != 1) {
            throw new BusinessException("只有草稿状态的订单才能提交审批");
        }

        // 更新状态为待审批
        order.setStatus(2);
        order.setApprovalStatus("PENDING");
        this.updateById(order);

        // 创建一级审批记录
        PurchaseOrderApproval approval = new PurchaseOrderApproval();
        approval.setOrderId(orderId);
        approval.setOrderNo(order.getOrderNo());
        approval.setApprovalLevel(1);
        approval.setApprover("manager1");
        approval.setApprovalStatus("PENDING");
        approvalMapper.insert(approval);

        log.info("提交采购订单审批成功，订单ID: {}", orderId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approveOrder(PurchaseOrderApprovalDTO approvalDTO) {
        PurchaseOrder order = this.getById(approvalDTO.getOrderId());
        if (order == null) {
            throw new BusinessException("采购订单不存在");
        }

        if (order.getStatus() != 2 && order.getStatus() != 3) {
            throw new BusinessException("只有待审批或审批中的订单才能审批");
        }

        // 查询当前待审批记录
        LambdaQueryWrapper<PurchaseOrderApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PurchaseOrderApproval::getOrderId, approvalDTO.getOrderId())
                .eq(PurchaseOrderApproval::getApprovalStatus, "PENDING")
                .orderByAsc(PurchaseOrderApproval::getApprovalLevel);
        
        PurchaseOrderApproval approval = approvalMapper.selectOne(queryWrapper);
        if (approval == null) {
            throw new BusinessException("未找到待审批记录");
        }

        // 更新审批记录
        approval.setApprovalStatus("APPROVED");
        approval.setApprovalTime(LocalDateTime.now());
        approval.setApprovalComment(approvalDTO.getApprovalComment());
        approvalMapper.updateById(approval);

        // 检查是否还有下一级审批
        boolean hasNextLevel = approval.getApprovalLevel() < 2;

        if (hasNextLevel) {
            // 创建下一级审批记录
            PurchaseOrderApproval nextApproval = new PurchaseOrderApproval();
            nextApproval.setOrderId(order.getId());
            nextApproval.setOrderNo(order.getOrderNo());
            nextApproval.setApprovalLevel(approval.getApprovalLevel() + 1);
            nextApproval.setApprover("director1");
            nextApproval.setApprovalStatus("PENDING");
            approvalMapper.insert(nextApproval);

            // 更新订单状态为审批中
            order.setStatus(3);
            order.setCurrentApprovalLevel(approval.getApprovalLevel());
        } else {
            // 全部审批通过，更新订单状态为已审批
            order.setStatus(4);
            order.setApprovalStatus("APPROVED");
            order.setCurrentApprovalLevel(2);
        }

        this.updateById(order);

        log.info("审批采购订单成功，订单ID: {}, 审批级别: {}", approvalDTO.getOrderId(), approval.getApprovalLevel());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean rejectOrder(PurchaseOrderApprovalDTO approvalDTO) {
        PurchaseOrder order = this.getById(approvalDTO.getOrderId());
        if (order == null) {
            throw new BusinessException("采购订单不存在");
        }

        if (order.getStatus() != 2 && order.getStatus() != 3) {
            throw new BusinessException("只有待审批或审批中的订单才能拒绝");
        }

        // 查询当前待审批记录
        LambdaQueryWrapper<PurchaseOrderApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PurchaseOrderApproval::getOrderId, approvalDTO.getOrderId())
                .eq(PurchaseOrderApproval::getApprovalStatus, "PENDING")
                .orderByAsc(PurchaseOrderApproval::getApprovalLevel);
        
        PurchaseOrderApproval approval = approvalMapper.selectOne(queryWrapper);
        if (approval == null) {
            throw new BusinessException("未找到待审批记录");
        }

        // 更新审批记录
        approval.setApprovalStatus("REJECTED");
        approval.setApprovalTime(LocalDateTime.now());
        approval.setApprovalComment(approvalDTO.getApprovalComment());
        approvalMapper.updateById(approval);

        // 更新订单状态为已拒绝（回退到草稿）
        order.setStatus(1);
        order.setApprovalStatus("REJECTED");
        this.updateById(order);

        log.info("拒绝采购订单成功，订单ID: {}", approvalDTO.getOrderId());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean sendToSupplier(Long orderId) {
        PurchaseOrder order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("采购订单不存在");
        }

        if (order.getStatus() != 4) {
            throw new BusinessException("只有已审批的订单才能发送给供应商");
        }

        order.setStatus(5); // 已发送
        order.setSentToSupplier(true);
        order.setSentTime(LocalDateTime.now());
        this.updateById(order);

        log.info("发送采购订单给供应商成功，订单ID: {}", orderId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean supplierConfirm(Long orderId, String promisedDate) {
        PurchaseOrder order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("采购订单不存在");
        }

        if (order.getStatus() != 5) {
            throw new BusinessException("只有已发送的订单才能由供应商确认");
        }

        order.setConfirmedBySupplier(true);
        order.setConfirmTime(LocalDateTime.now());
        if (StringUtils.hasText(promisedDate)) {
            order.setPromisedDate(LocalDate.parse(promisedDate));
        }
        this.updateById(order);

        log.info("供应商确认采购订单成功，订单ID: {}", orderId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long orderId, String reason) {
        PurchaseOrder order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("采购订单不存在");
        }

        if (order.getStatus() >= 6) {
            throw new BusinessException("已收货的订单不能取消");
        }

        order.setStatus(8); // 已取消
        order.setRemark(order.getRemark() + " [取消原因: " + reason + "]");
        this.updateById(order);

        log.info("取消采购订单成功，订单ID: {}, 原因: {}", orderId, reason);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteOrder(Long orderId) {
        PurchaseOrder order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("采购订单不存在");
        }

        if (order.getStatus() != 1) {
            throw new BusinessException("只有草稿状态的订单才能删除");
        }

        // 删除明细
        LambdaQueryWrapper<PurchaseOrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(PurchaseOrderItem::getOrderId, orderId);
        itemMapper.delete(itemWrapper);

        // 删除主记录
        this.removeById(orderId);

        log.info("删除采购订单成功，订单ID: {}", orderId);
        return true;
    }

    @Override
    public PurchaseOrder getOrderDetail(Long orderId) {
        return this.getById(orderId);
    }

    @Override
    public Page<PurchaseOrder> queryOrders(int page, int pageSize, Integer status, String orderNo, Long supplierId) {
        LambdaQueryWrapper<PurchaseOrder> queryWrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            queryWrapper.eq(PurchaseOrder::getStatus, status);
        }
        if (StringUtils.hasText(orderNo)) {
            queryWrapper.like(PurchaseOrder::getOrderNo, orderNo);
        }
        if (supplierId != null) {
            queryWrapper.eq(PurchaseOrder::getSupplierId, supplierId);
        }
        
        queryWrapper.orderByDesc(PurchaseOrder::getOrderDate);
        
        return this.page(new Page<>(page, pageSize), queryWrapper);
    }

    @Override
    public List<PurchaseOrderItem> getOrderItems(Long orderId) {
        LambdaQueryWrapper<PurchaseOrderItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PurchaseOrderItem::getOrderId, orderId)
                .orderByAsc(PurchaseOrderItem::getLineNumber);
        return itemMapper.selectList(queryWrapper);
    }

    @Override
    public List<PurchaseOrderApproval> getOrderApprovals(Long orderId) {
        LambdaQueryWrapper<PurchaseOrderApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PurchaseOrderApproval::getOrderId, orderId)
                .orderByAsc(PurchaseOrderApproval::getApprovalLevel);
        return approvalMapper.selectList(queryWrapper);
    }

    @Override
    public List<Object> countOrdersByStatus(Long legalEntityId) {
        // 简化实现：返回状态统计
        LambdaQueryWrapper<PurchaseOrder> queryWrapper = new LambdaQueryWrapper<>();
        if (legalEntityId != null) {
            queryWrapper.eq(PurchaseOrder::getLegalEntityId, legalEntityId);
        }
        
        List<PurchaseOrder> orders = this.list(queryWrapper);
        Map<Integer, Long> statusMap = orders.stream()
                .collect(Collectors.groupingBy(PurchaseOrder::getStatus, Collectors.counting()));
        
        return statusMap.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> stat = new HashMap<>();
                    stat.put("status", entry.getKey());
                    stat.put("count", entry.getValue());
                    return stat;
                })
                .collect(Collectors.toList());
    }

    /**
     * 生成订单编号
     */
    private String generateOrderNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // 查询今天最大的订单号
        LambdaQueryWrapper<PurchaseOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.likeRight(PurchaseOrder::getOrderNo, "PO" + date)
                .orderByDesc(PurchaseOrder::getOrderNo)
                .last("LIMIT 1");
        
        PurchaseOrder lastOrder = this.getOne(queryWrapper);
        int sequence = 1;
        if (lastOrder != null) {
            String lastNo = lastOrder.getOrderNo();
            sequence = Integer.parseInt(lastNo.substring(lastNo.length() - 5)) + 1;
        }
        
        return String.format("PO%s%05d", date, sequence);
    }
}
