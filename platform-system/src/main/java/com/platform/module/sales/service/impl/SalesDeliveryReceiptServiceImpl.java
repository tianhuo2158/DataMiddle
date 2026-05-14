package com.platform.module.sales.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.sales.dto.ReceiptDTO;
import com.platform.module.sales.entity.SalesDelivery;
import com.platform.module.sales.entity.SalesDeliveryReceipt;
import com.platform.module.sales.mapper.SalesDeliveryMapper;
import com.platform.module.sales.mapper.SalesDeliveryReceiptMapper;
import com.platform.module.sales.service.SalesDeliveryReceiptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 销售发货签收Service实现
 *
 * @author Platform
 * @date 2026-01-26
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SalesDeliveryReceiptServiceImpl extends ServiceImpl<SalesDeliveryReceiptMapper, SalesDeliveryReceipt>
        implements SalesDeliveryReceiptService {

    private final SalesDeliveryMapper salesDeliveryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmReceipt(ReceiptDTO receiptDTO) {
        log.info("确认签收，发货单ID: {}", receiptDTO.getDeliveryId());

        // 1. 查询发货单
        SalesDelivery delivery = salesDeliveryMapper.selectById(receiptDTO.getDeliveryId());
        if (delivery == null) {
            log.error("发货单不存在，ID: {}", receiptDTO.getDeliveryId());
            throw new RuntimeException("发货单不存在");
        }

        // 2. 检查状态（必须是已发货状态：1-已发货，2-运输中）
        if (delivery.getStatus() == null || (delivery.getStatus() != 1 && delivery.getStatus() != 2)) {
            log.error("发货单状态不正确，当前状态: {}", delivery.getStatus());
            throw new RuntimeException("发货单状态不正确，只能对已发货的单据进行签收");
        }

        // 3. 创建签收记录
        SalesDeliveryReceipt receipt = new SalesDeliveryReceipt();
        receipt.setDeliveryId(receiptDTO.getDeliveryId());
        receipt.setOrderId(delivery.getOrderId());
        receipt.setDeliveryNo(delivery.getDeliveryNo());
        receipt.setOrderNo(delivery.getOrderNo());
        receipt.setReceiptStatus(receiptDTO.getReceiptStatus());
        receipt.setReceiptTime(receiptDTO.getReceiptTime() != null ? receiptDTO.getReceiptTime() : LocalDateTime.now());
        receipt.setReceiptPerson(receiptDTO.getReceiptPerson());
        receipt.setReceiptPhone(receiptDTO.getReceiptPhone());
        receipt.setReceiptPhoto(receiptDTO.getReceiptPhoto());
        receipt.setReceiptRemark(receiptDTO.getReceiptRemark());
        receipt.setGpsLocation(receiptDTO.getGpsLocation());
        // delivery表中没有legalEntityId字段，可以从订单表获取或设置为null
        receipt.setLegalEntityId(null);
        receipt.setWarehouseId(delivery.getWarehouseId());
        
        baseMapper.insert(receipt);

        // 4. 更新发货单状态
        if (receiptDTO.getReceiptStatus() == 1) {
            // 已签收 -> 完成订单
            delivery.setStatus(5); // 5-已完成
        } else if (receiptDTO.getReceiptStatus() == 2) {
            // 拒收 -> 可能需要退回
            delivery.setStatus(6); // 6-已拒收
        }
        
        salesDeliveryMapper.updateById(delivery);

        log.info("签收成功，签收记录ID: {}", receipt.getId());
        return true;
    }

    @Override
    public SalesDeliveryReceipt getByDeliveryId(Long deliveryId) {
        return baseMapper.selectOne(
                new LambdaQueryWrapper<SalesDeliveryReceipt>()
                        .eq(SalesDeliveryReceipt::getDeliveryId, deliveryId)
                        .orderByDesc(SalesDeliveryReceipt::getCreateTime)
                        .last("LIMIT 1")
        );
    }
}
