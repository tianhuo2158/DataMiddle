package com.platform.module.distributor.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.distributor.entity.DistAccountReceivable;
import com.platform.module.distributor.entity.DistOrder;
import com.platform.module.distributor.entity.DistOrderDetail;
import com.platform.module.distributor.mapper.DistAccountReceivableMapper;
import com.platform.module.distributor.mapper.DistDistributorMapper;
import com.platform.module.distributor.mapper.DistOrderDetailMapper;
import com.platform.module.distributor.mapper.DistOrderMapper;
import com.platform.module.distributor.service.IDistOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@RequiredArgsConstructor
public class DistOrderServiceImpl implements IDistOrderService {

    private final DistOrderMapper orderMapper;
    private final DistOrderDetailMapper detailMapper;
    private final DistDistributorMapper distributorMapper;
    private final DistAccountReceivableMapper receivableMapper;

    @Override
    public IPage<DistOrder> page(int pageNum, int pageSize,
                                 Long distributorId, Integer orderStatus,
                                 Integer paymentStatus, String startDate, String endDate) {
        LambdaQueryWrapper<DistOrder> wrapper = new LambdaQueryWrapper<DistOrder>()
                .eq(distributorId != null, DistOrder::getDistributorId, distributorId)
                .eq(orderStatus != null, DistOrder::getOrderStatus, orderStatus)
                .eq(paymentStatus != null, DistOrder::getPaymentStatus, paymentStatus)
                .ge(StringUtils.hasText(startDate), DistOrder::getOrderDate, startDate)
                .le(StringUtils.hasText(endDate), DistOrder::getOrderDate, endDate)
                .orderByDesc(DistOrder::getCreateTime);
        return orderMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public DistOrder getById(Long id) {
        return orderMapper.selectById(id);
    }

    @Override
    public DistOrder getByOrderNo(String orderNo) {
        return orderMapper.selectOne(
                new LambdaQueryWrapper<DistOrder>().eq(DistOrder::getOrderNo, orderNo));
    }

    @Override
    public List<DistOrderDetail> getDetails(Long orderId) {
        return detailMapper.selectList(
                new LambdaQueryWrapper<DistOrderDetail>()
                        .eq(DistOrderDetail::getOrderId, orderId)
                        .orderByAsc(DistOrderDetail::getLineNo));
    }

    @Override
    @Transactional
    public void submit(DistOrder order, List<DistOrderDetail> details) {
        // 生成订单号
        String orderNo = "DO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%03d", (int) (Math.random() * 1000));
        order.setOrderNo(orderNo);
        order.setOrderDate(LocalDate.now());
        order.setOrderStatus(1);   // 待审核
        order.setAuditStatus(1);   // 待审核
        order.setPaymentStatus(1); // 未付款
        order.setPaidAmount(BigDecimal.ZERO);

        // 计算金额汇总
        BigDecimal totalAmount = BigDecimal.ZERO;
        int totalQty = 0;
        AtomicInteger lineNo = new AtomicInteger(1);
        for (DistOrderDetail d : details) {
            d.setOrderNo(orderNo);
            d.setLineNo(lineNo.getAndIncrement());
            d.setAmount(d.getUnitPrice().multiply(BigDecimal.valueOf(d.getOrderQty())));
            d.setDeliveredQty(0);
            totalAmount = totalAmount.add(d.getAmount());
            totalQty += d.getOrderQty();
        }
        order.setTotalQty(totalQty);
        order.setTotalAmount(totalAmount);
        if (order.getFreight() == null) order.setFreight(BigDecimal.ZERO);
        if (order.getDiscountAmount() == null) order.setDiscountAmount(BigDecimal.ZERO);
        order.setPayAmount(totalAmount.add(order.getFreight()).subtract(order.getDiscountAmount()));

        orderMapper.insert(order);

        // 回填 orderId
        for (DistOrderDetail d : details) {
            d.setOrderId(order.getId());
            detailMapper.insert(d);
        }
    }

    @Override
    @Transactional
    public void audit(Long id, Integer auditStatus, String auditReason, String auditBy) {
        DistOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getAuditStatus() != 1) {
            throw new RuntimeException("该订单已审核，无法重复操作");
        }

        DistOrder update = new DistOrder();
        update.setId(id);
        update.setAuditStatus(auditStatus);
        update.setAuditReason(auditReason);
        update.setAuditTime(LocalDateTime.now());
        update.setAuditBy(auditBy);

        if (auditStatus == 2) {
            // 审核通过 → 更新为已审核
            update.setOrderStatus(2);
            // 生成应收账款
            DistAccountReceivable ar = new DistAccountReceivable();
            String receivableNo = "AR" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                    + String.format("%03d", (int) (Math.random() * 1000));
            ar.setReceivableNo(receivableNo);
            ar.setDistributorId(order.getDistributorId());
            ar.setDistributorCode(order.getDistributorCode());
            ar.setDistributorName(order.getDistributorName());
            ar.setReceivableType(1);
            ar.setSourceOrderId(id);
            ar.setSourceOrderNo(order.getOrderNo());
            ar.setReceivableAmount(order.getPayAmount());
            ar.setReceivedAmount(BigDecimal.ZERO);
            ar.setRemainAmount(order.getPayAmount());
            ar.setReceivableDate(LocalDate.now());
            // 按账期天数计算到期日
            int days = order.getPaymentTermDays() != null ? order.getPaymentTermDays() : 30;
            ar.setDueDate(LocalDate.now().plusDays(days));
            ar.setStatus(1);
            receivableMapper.insert(ar);
        } else {
            // 拒绝 → 已取消
            update.setOrderStatus(5);
        }
        orderMapper.updateById(update);
    }

    @Override
    @Transactional
    public void cancel(Long id, String reason) {
        DistOrder order = orderMapper.selectById(id);
        if (order == null) throw new RuntimeException("订单不存在");
        if (order.getOrderStatus() >= 3) {
            throw new RuntimeException("订单已发货，无法取消");
        }
        DistOrder update = new DistOrder();
        update.setId(id);
        update.setOrderStatus(5);
        update.setRemark(reason);
        orderMapper.updateById(update);
    }

    @Override
    public Map<String, Object> statistics(Long distributorId) {
        LambdaQueryWrapper<DistOrder> base = new LambdaQueryWrapper<DistOrder>()
                .eq(distributorId != null, DistOrder::getDistributorId, distributorId);

        long total = orderMapper.selectCount(base.clone());
        long pending = orderMapper.selectCount(base.clone().eq(DistOrder::getOrderStatus, 1));
        long approved = orderMapper.selectCount(base.clone().eq(DistOrder::getOrderStatus, 2));
        long shipped = orderMapper.selectCount(base.clone().eq(DistOrder::getOrderStatus, 3));

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("pending", pending);
        result.put("approved", approved);
        result.put("shipped", shipped);
        return result;
    }
}
