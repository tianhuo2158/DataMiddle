package com.platform.module.quality.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.inventory.dto.StockAdjustDTO;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.mapper.StockMapper;
import com.platform.module.inventory.service.InventoryService;
import com.platform.module.quality.entity.UnqualifiedProduct;
import com.platform.module.quality.mapper.UnqualifiedProductMapper;
import com.platform.module.quality.service.IUnqualifiedProductService;
import com.platform.module.sales.dto.SalesReturnDTO;
import com.platform.module.sales.service.SalesReturnService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 不合格品处理Service实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UnqualifiedProductServiceImpl extends ServiceImpl<UnqualifiedProductMapper, UnqualifiedProduct>
        implements IUnqualifiedProductService {

    private final InventoryService inventoryService;
    private final StockMapper stockMapper;
    private final SalesReturnService salesReturnService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UnqualifiedProduct createUnqualifiedProduct(UnqualifiedProduct unqualifiedProduct) {
        log.info("创建不合格品记录: inspectionId={}, productId={}, qty={}",
                unqualifiedProduct.getInspectionId(),
                unqualifiedProduct.getProductId(),
                unqualifiedProduct.getUnqualifiedQty());

        unqualifiedProduct.setHandlingStatus(1); // 待处理
        unqualifiedProduct.setCreateTime(LocalDateTime.now());
        save(unqualifiedProduct);
        log.info("不合格品记录创建成功: unqualifiedId={}", unqualifiedProduct.getUnqualifiedId());
        return unqualifiedProduct;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleUnqualifiedProduct(Long unqualifiedId, Integer handlingMethod,
                                          Long handlerId, String handlerName, String handlingResult) {
        log.info("处理不合格品: unqualifiedId={}, method={}", unqualifiedId, handlingMethod);

        UnqualifiedProduct up = getById(unqualifiedId);
        if (up == null) {
            throw new RuntimeException("不合格品记录不存在");
        }

        // 更新处理信息
        up.setHandlingMethod(handlingMethod);
        up.setHandlingStatus(3); // 已完成
        up.setHandlerId(handlerId);
        up.setHandlerName(handlerName);
        up.setHandlingTime(LocalDateTime.now());
        up.setHandlingResult(handlingResult);
        up.setUpdateTime(LocalDateTime.now());
        updateById(up);

        switch (handlingMethod) {
            case 1: // 返工 — 记录日志，返工任务由生产模块另行创建
                log.info("不合格品返工：已记录，等待生产模块创建返工任务。unqualifiedId={}", unqualifiedId);
                break;

            case 2: // 报废 — 从库存中扣减
                log.info("不合格品报废：扣减库存 productId={}, qty={}", up.getProductId(), up.getUnqualifiedQty());
                if (up.getProductId() != null && up.getUnqualifiedQty() != null
                        && up.getUnqualifiedQty().doubleValue() > 0) {
                    // 查询默认仓库（取第一条有该商品库存的记录）
                    Stock stock = stockMapper.selectOne(
                            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Stock>()
                                    .eq(Stock::getProductId, up.getProductId())
                                    .gt(Stock::getAvailableQuantity, 0)
                                    .last("LIMIT 1")
                    );
                    if (stock != null) {
                        StockAdjustDTO dto = new StockAdjustDTO();
                        dto.setWarehouseId(stock.getWarehouseId());
                        dto.setProductId(up.getProductId());
                        dto.setBatchNo(up.getBatchNo());
                        dto.setLegalEntityId(stock.getLegalEntityId() != null ? stock.getLegalEntityId() : 1L);
                        dto.setAdjustmentType("OUT");
                        dto.setAdjustQuantity(up.getUnqualifiedQty().intValue());
                        dto.setReasonCode(3); // 损耗报废
                        dto.setReasonDesc("不合格品报废: unqualifiedId=" + unqualifiedId);
                        dto.setAdjustedBy(handlerName != null ? handlerName : "system");
                        dto.setRemark("不合格品报废处理");
                        inventoryService.adjustStock(dto);
                        log.info("报废库存扣减完成: productId={}, qty={}", up.getProductId(), up.getUnqualifiedQty());
                    } else {
                        log.warn("未找到可用库存记录，跳过扣减: productId={}", up.getProductId());
                    }
                }
                break;

            case 3: // 让步接收 — 更新库存备注（标记质量状态）
                log.info("不合格品让步接收：更新库存备注 productId={}", up.getProductId());
                if (up.getProductId() != null) {
                    Stock stock = stockMapper.selectOne(
                            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Stock>()
                                    .eq(Stock::getProductId, up.getProductId())
                                    .last("LIMIT 1")
                    );
                    if (stock != null) {
                        // 在备注字段标记让步接收状态（Stock实体若有remark字段则更新）
                        // 这里通过日志记录，实际业务可扩展 quality_status 字段
                        log.info("让步接收已记录，库存stockId={}，商品productId={}，建议后续补充quality_status字段",
                                stock.getId(), up.getProductId());
                    }
                }
                break;

            case 4: // 退货 — 创建销售退货单
                log.info("不合格品退货：创建退货单 productId={}", up.getProductId());
                SalesReturnDTO returnDTO = new SalesReturnDTO();
                returnDTO.setReturnType(1); // 质量问题
                returnDTO.setReturnReason("不合格品退货: " + (up.getUnqualifiedReason() != null
                        ? up.getUnqualifiedReason() : "质量不合格"));
                returnDTO.setReturnDate(LocalDate.now());
                returnDTO.setNeedQualityCheck(0);
                returnDTO.setLegalEntityId(1L);
                returnDTO.setRemark("由不合格品处理自动创建，unqualifiedId=" + unqualifiedId);
                Long returnId = salesReturnService.create(returnDTO);
                log.info("退货单创建成功: returnId={}", returnId);
                break;

            default:
                throw new RuntimeException("不支持的处理方式: " + handlingMethod);
        }

        log.info("不合格品处理完成: unqualifiedId={}, method={}", unqualifiedId, handlingMethod);
    }
}
