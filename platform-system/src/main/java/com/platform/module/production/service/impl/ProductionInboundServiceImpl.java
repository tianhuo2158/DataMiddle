package com.platform.module.production.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.exception.BusinessException;
import com.platform.module.inventory.entity.BatchInfo;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.mapper.BatchMapper;
import com.platform.module.inventory.mapper.StockMapper;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.mapper.ProductMapper;
import com.platform.module.production.dto.ProductionInboundRequest;
import com.platform.module.production.entity.ProductionInbound;
import com.platform.module.production.entity.ProductionOrder;
import com.platform.module.production.mapper.ProductionInboundMapper;
import com.platform.module.production.mapper.ProductionOrderMapper;
import com.platform.module.production.service.ProductionInboundService;
import com.platform.module.system.entity.Warehouse;
import com.platform.module.system.mapper.WarehouseMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 生产入库服务实现类
 *
 * @author platform
 * @since 2026-01-10
 */
@Slf4j
@Service
public class ProductionInboundServiceImpl implements ProductionInboundService {

    @Autowired
    private ProductionInboundMapper inboundMapper;

    @Autowired
    private ProductionOrderMapper orderMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private WarehouseMapper warehouseMapper;

    @Autowired
    private StockMapper stockMapper;

    @Autowired
    private BatchMapper batchMapper;

    @Autowired
    private com.platform.module.inventory.service.BatchTraceService batchTraceService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createInbound(ProductionInboundRequest request) {
        log.info("创建生产入库单，工单ID: {}", request.getOrderId());

        // 1. 查询生产工单
        ProductionOrder order = orderMapper.selectById(request.getOrderId());
        if (order == null) {
            throw new BusinessException("生产工单不存在");
        }

        // 2. 校验工单状态
        if (order.getStatus() != 3 && order.getStatus() != 4) {
            throw new BusinessException("工单必须处于生产中或已完成状态才能入库");
        }

        // 3. 查询成品信息
        Product product = productMapper.selectById(order.getProductId());
        if (product == null) {
            throw new BusinessException("成品不存在");
        }

        // 4. 查询仓库信息
        Warehouse warehouse = warehouseMapper.selectById(request.getWarehouseId());
        if (warehouse == null) {
            throw new BusinessException("仓库不存在");
        }

        // 5. 校验数量
        if (request.getUnqualifiedQty() == null) {
            request.setUnqualifiedQty(BigDecimal.ZERO);
        }
        BigDecimal totalQty = request.getQualifiedQty().add(request.getUnqualifiedQty());
        if (totalQty.compareTo(request.getInboundQty()) != 0) {
            throw new BusinessException("合格数量+不合格数量必须等于入库数量");
        }

        // 6. 创建入库单
        ProductionInbound inbound = new ProductionInbound();
        BeanUtils.copyProperties(request, inbound);

        // 生成入库单号: RI + yyyyMMdd + 6位序号
        String inboundNo = generateInboundNo();
        inbound.setInboundNo(inboundNo);
        inbound.setOrderNo(order.getOrderNo());
        inbound.setProductId(product.getId());
        inbound.setProductCode(product.getProductCode());
        inbound.setProductName(product.getProductName());
        inbound.setUnit(product.getUnit());
        inbound.setWarehouseName(warehouse.getWarehouseName());
        inbound.setLegalEntityId(order.getLegalEntityId());
        inbound.setStatus(1); // 待审核

        // 计算成本（简化版：基于BOM成本 * 数量）
        if (order.getTotalCost() != null && order.getPlanQty().compareTo(BigDecimal.ZERO) > 0) {
            inbound.setUnitCost(order.getTotalCost().divide(order.getPlanQty(), 2, BigDecimal.ROUND_HALF_UP));
            inbound.setTotalCost(inbound.getUnitCost().multiply(request.getQualifiedQty()));
        }

        inboundMapper.insert(inbound);
        log.info("生产入库单创建成功，入库单号: {}", inboundNo);

        return inbound.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditAndInbound(Long id, String auditor) {
        log.info("审核入库单并入库，入库单ID: {}, 审核人: {}", id, auditor);

        // 1. 查询入库单
        ProductionInbound inbound = inboundMapper.selectById(id);
        if (inbound == null) {
            throw new BusinessException("入库单不存在");
        }

        // 2. 校验状态
        if (inbound.getStatus() != 1) {
            throw new BusinessException("入库单不是待审核状态");
        }

        // 3. 生成批次号: BATCH + yyyyMMdd + 6位序号
        String batchNo = generateBatchNo();
        inbound.setBatchNo(batchNo);

        // 4. 创建批次信息
        BatchInfo batch = new BatchInfo();
        batch.setBatchNo(batchNo);
        batch.setProductId(inbound.getProductId());
        batch.setProductCode(inbound.getProductCode());
        batch.setProductName(inbound.getProductName());
        batch.setWarehouseId(inbound.getWarehouseId());
        batch.setLegalEntityId(inbound.getLegalEntityId());
        batch.setInboundQty(inbound.getQualifiedQty());
        batch.setAvailableQty(inbound.getQualifiedQty());
        batch.setLockedQty(BigDecimal.ZERO);
        batch.setOutboundQty(BigDecimal.ZERO);
        batch.setInboundDate(LocalDateTime.now());
        batch.setProductionDate(inbound.getProductionDate());
        batch.setExpiryDate(inbound.getExpiryDate());
        batch.setUnitCost(inbound.getUnitCost());
        batch.setStatus(1); // 正常
        batch.setRemark("生产入库-" + inbound.getInboundNo());
        batchMapper.insert(batch);

        // 5. 更新库存（使用乐观锁）
        boolean stockUpdated = false;
        int maxRetry = 3;
        for (int i = 0; i < maxRetry; i++) {
            // 查询当前库存
            LambdaQueryWrapper<Stock> stockQuery = new LambdaQueryWrapper<>();
            stockQuery.eq(Stock::getWarehouseId, inbound.getWarehouseId())
                    .eq(Stock::getProductId, inbound.getProductId())
                    .eq(Stock::getLegalEntityId, inbound.getLegalEntityId());
            Stock stock = stockMapper.selectOne(stockQuery);

            if (stock == null) {
                // 库存不存在，创建新库存
                stock = new Stock();
                stock.setWarehouseId(inbound.getWarehouseId());
                stock.setProductId(inbound.getProductId());
                stock.setLegalEntityId(inbound.getLegalEntityId());
                stock.setAvailableQuantity(inbound.getQualifiedQty().intValue());
                stock.setLockedQuantity(0);
                stock.setInTransitQuantity(0);
                stock.setTotalQuantity(inbound.getQualifiedQty().intValue());
                stock.setVersion(0);
                stockMapper.insert(stock);
                stockUpdated = true;
                break;
            } else {
                // 库存存在，使用乐观锁更新
                int rows = stockMapper.increaseStock(
                        inbound.getWarehouseId(),
                        inbound.getProductId(),
                        inbound.getLegalEntityId(),
                        inbound.getQualifiedQty().intValue(),
                        stock.getVersion()
                );

                if (rows > 0) {
                    stockUpdated = true;
                    break;
                }
            }
        }

        if (!stockUpdated) {
            throw new BusinessException("库存更新失败，请重试");
        }

        // 6. 更新入库单状态
        inbound.setStatus(2); // 已入库
        inbound.setAuditor(auditor);
        inbound.setAuditTime(LocalDateTime.now());
        inboundMapper.updateById(inbound);

        // 7. 更新工单状态为已完成（如果还未完成）
        ProductionOrder order = orderMapper.selectById(inbound.getOrderId());
        if (order != null && order.getStatus() == 3) {
            order.setStatus(4); // 已完成
            order.setActualEndTime(LocalDateTime.now());
            orderMapper.updateById(order);
        }

        // 8. 记录批次追溯信息
        try {
            batchTraceService.addTraceRecord(
                batchNo,
                1, // 入库类型
                "生产入库单",
                inbound.getInboundNo(),
                inbound.getQualifiedQty(),
                auditor,
                "生产入库-工单:" + inbound.getOrderNo()
            );
        } catch (Exception e) {
            log.warn("批次追溯记录失败: {}", e.getMessage());
        }

        log.info("入库成功，批次号: {}, 入库数量: {}", batchNo, inbound.getQualifiedQty());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelInbound(Long id) {
        log.info("取消入库单，ID: {}", id);

        ProductionInbound inbound = inboundMapper.selectById(id);
        if (inbound == null) {
            throw new BusinessException("入库单不存在");
        }

        if (inbound.getStatus() != 1) {
            throw new BusinessException("只能取消待审核的入库单");
        }

        inbound.setStatus(3); // 已取消
        inboundMapper.updateById(inbound);

        log.info("入库单取消成功");
    }

    @Override
    public ProductionInbound getInboundById(Long id) {
        ProductionInbound inbound = inboundMapper.selectById(id);
        if (inbound == null) {
            throw new BusinessException("入库单不存在");
        }
        return inbound;
    }

    @Override
    public IPage<ProductionInbound> listInbounds(int current, int size, String orderNo) {
        Page<ProductionInbound> page = new Page<>(current, size);
        LambdaQueryWrapper<ProductionInbound> wrapper = new LambdaQueryWrapper<>();

        if (orderNo != null && !orderNo.trim().isEmpty()) {
            wrapper.like(ProductionInbound::getOrderNo, orderNo);
        }

        wrapper.orderByDesc(ProductionInbound::getCreateTime);
        return inboundMapper.selectPage(page, wrapper);
    }

    /**
     * 生成入库单号
     */
    private String generateInboundNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = inboundMapper.selectCount(new LambdaQueryWrapper<ProductionInbound>()
                .likeRight(ProductionInbound::getInboundNo, "RI" + dateStr));
        return String.format("RI%s%06d", dateStr, count + 1);
    }

    /**
     * 生成批次号
     */
    private String generateBatchNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = batchMapper.selectCount(new LambdaQueryWrapper<BatchInfo>()
                .likeRight(BatchInfo::getBatchNo, "BATCH" + dateStr));
        return String.format("BATCH%s%06d", dateStr, count + 1);
    }
}
