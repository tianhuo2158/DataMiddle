package com.platform.module.purchase.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.inventory.dto.StockAdjustDTO;
import com.platform.module.inventory.service.InventoryService;
import com.platform.module.purchase.entity.PurchaseInbound;
import com.platform.module.purchase.entity.PurchaseInboundItem;
import com.platform.module.purchase.mapper.PurchaseInboundMapper;
import com.platform.module.purchase.service.PurchaseInboundItemService;
import com.platform.module.purchase.service.PurchaseInboundService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 采购入库服务实现类
 */
@Slf4j
@Service
public class PurchaseInboundServiceImpl extends ServiceImpl<PurchaseInboundMapper, PurchaseInbound> 
        implements PurchaseInboundService {

    @Lazy
    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private PurchaseInboundItemService purchaseInboundItemService;
    
    @Override
    public IPage<PurchaseInbound> pageQuery(int page, int size) {
        Page<PurchaseInbound> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<PurchaseInbound> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(PurchaseInbound::getCreatedTime);
        return page(pageParam, wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PurchaseInbound createFromInspection(Long inspectionId) {
        // 此方法通过质检单创建入库单，当前版本请使用 createManually
        throw new RuntimeException("此方法暂未实现，请使用createManually手动创建入库单");
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PurchaseInbound createManually(PurchaseInbound inbound) {
        // 生成入库单号
        String inboundNo = generateInboundNo();
        inbound.setInboundNo(inboundNo);
        
        // 设置默认值
        if (inbound.getInboundDate() == null) {
            inbound.setInboundDate(LocalDateTime.now());
        }
        if (inbound.getStatus() == null) {
            inbound.setStatus("PENDING");
        }
        if (inbound.getLegalEntityId() == null) {
            inbound.setLegalEntityId(1L);
        }
        if (inbound.getCreatedBy() == null) {
            inbound.setCreatedBy("system");
        }
        
        // 保存
        save(inbound);
        return inbound;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long inboundId, String auditorName, String remark) {
        PurchaseInbound inbound = getById(inboundId);
        if (inbound == null) {
            throw new RuntimeException("入库单不存在");
        }
        
        if (!"PENDING".equals(inbound.getStatus())) {
            throw new RuntimeException("只有待审核状态的入库单才能审核");
        }
        
        inbound.setStatus("APPROVED");
        inbound.setAuditorName(auditorName);
        inbound.setAuditTime(LocalDateTime.now());
        inbound.setAuditRemark(remark);
        inbound.setUpdatedBy(auditorName);
        
        updateById(inbound);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeInbound(Long inboundId) {
        PurchaseInbound inbound = getById(inboundId);
        if (inbound == null) {
            throw new RuntimeException("入库单不存在");
        }

        if (!"APPROVED".equals(inbound.getStatus())) {
            throw new RuntimeException("只有已审核状态的入库单才能执行入库");
        }

        // 查询入库明细
        List<PurchaseInboundItem> items = purchaseInboundItemService.list(
                new LambdaQueryWrapper<PurchaseInboundItem>()
                        .eq(PurchaseInboundItem::getInboundId, inboundId)
        );

        if (CollectionUtils.isEmpty(items)) {
            log.warn("入库单无明细，跳过库存更新: inboundId={}", inboundId);
        } else {
            // 逐行更新库存（IN：采购入库）
            for (PurchaseInboundItem item : items) {
                if (item.getProductId() == null || inbound.getWarehouseId() == null) {
                    log.warn("明细缺少商品ID或仓库ID，跳过: itemId={}", item.getId());
                    continue;
                }
                BigDecimal qty = item.getQualifiedQuantity() != null
                        ? item.getQualifiedQuantity() : item.getInboundQuantity();
                if (qty == null || qty.compareTo(BigDecimal.ZERO) <= 0) {
                    log.warn("合格数量为0，跳过库存更新: itemId={}", item.getId());
                    continue;
                }
                StockAdjustDTO dto = new StockAdjustDTO();
                dto.setWarehouseId(inbound.getWarehouseId());
                dto.setProductId(item.getProductId());
                dto.setBatchNo(item.getBatchNo());
                dto.setLegalEntityId(inbound.getLegalEntityId() != null ? inbound.getLegalEntityId() : 1L);
                dto.setAdjustmentType("IN");
                dto.setAdjustQuantity(qty.intValue());
                dto.setReasonCode(99);
                dto.setReasonDesc("采购入库: " + inbound.getInboundNo());
                dto.setUnitCost(item.getUnitCost());
                dto.setAdjustedBy(inbound.getOperatorName() != null ? inbound.getOperatorName() : "system");
                dto.setRemark("采购入库单: " + inbound.getInboundNo());
                try {
                    inventoryService.adjustStock(dto);
                    log.info("库存已增加: productId={}, qty={}, warehouse={}",
                            item.getProductId(), qty, inbound.getWarehouseId());
                } catch (Exception e) {
                    log.error("库存更新失败: productId={}, error={}", item.getProductId(), e.getMessage(), e);
                    throw new RuntimeException("库存更新失败: " + e.getMessage());
                }
            }
        }

        inbound.setStatus("INBOUNDED");
        inbound.setUpdatedBy("system");
        updateById(inbound);
        log.info("采购入库执行完成: inboundNo={}", inbound.getInboundNo());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long inboundId, String reason) {
        PurchaseInbound inbound = getById(inboundId);
        if (inbound == null) {
            throw new RuntimeException("入库单不存在");
        }
        
        if ("INBOUNDED".equals(inbound.getStatus())) {
            throw new RuntimeException("已入库的单据不能取消");
        }
        
        inbound.setStatus("CANCELLED");
        inbound.setRemark(reason);
        inbound.setUpdatedBy("system");
        updateById(inbound);
    }
    
    /**
     * 生成入库单号：IB + yyyyMMdd + 4位序号
     */
    private String generateInboundNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "IB" + dateStr;
        
        // 查询当天最大序号
        LambdaQueryWrapper<PurchaseInbound> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(PurchaseInbound::getInboundNo, prefix)
               .orderByDesc(PurchaseInbound::getInboundNo)
               .last("LIMIT 1");
        
        PurchaseInbound lastInbound = getOne(wrapper);
        int sequence = 1;
        
        if (lastInbound != null) {
            String lastNo = lastInbound.getInboundNo();
            String lastSeq = lastNo.substring(lastNo.length() - 4);
            sequence = Integer.parseInt(lastSeq) + 1;
        }
        
        return prefix + String.format("%04d", sequence);
    }
}
