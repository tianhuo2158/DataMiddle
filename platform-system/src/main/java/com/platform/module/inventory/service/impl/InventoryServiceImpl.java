package com.platform.module.inventory.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.exception.BusinessException;
import com.platform.module.integration.service.WmsIntegrationService;
import com.platform.module.inventory.dto.StockAdjustDTO;
import com.platform.module.inventory.dto.StockQueryDTO;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.entity.StockAdjustmentRecord;
import com.platform.module.inventory.entity.Transaction;
import com.platform.module.inventory.enums.AdjustmentReason;
import com.platform.module.inventory.enums.AdjustmentType;
import com.platform.module.inventory.mapper.StockAdjustmentMapper;
import com.platform.module.inventory.mapper.StockMapper;
import com.platform.module.inventory.mapper.TransactionMapper;
import com.platform.module.inventory.service.InventoryService;
import com.platform.module.inventory.vo.StockAdjustmentVO;
import com.platform.module.inventory.vo.StockStatisticsVO;
import com.platform.module.inventory.vo.StockVO;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.mapper.ProductMapper;
import com.platform.module.purchase.entity.PurchaseOrder;
import com.platform.module.purchase.entity.PurchaseOrderItem;
import com.platform.module.purchase.mapper.PurchaseOrderItemMapper;
import com.platform.module.purchase.mapper.PurchaseOrderMapper;
import com.platform.module.sales.entity.SalesOrder;
import com.platform.module.sales.entity.SalesOrderItem;
import com.platform.module.sales.mapper.SalesOrderItemMapper;
import com.platform.module.sales.mapper.SalesOrderMapper;
import com.platform.module.system.entity.Warehouse;
import com.platform.module.system.mapper.WarehouseMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 库存服务实现
 *
 * @author platform
 * @since 2026-01-03
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final StockMapper stockMapper;
    private final TransactionMapper transactionMapper;
    private final PurchaseOrderMapper purchaseOrderMapper;
    private final PurchaseOrderItemMapper purchaseOrderItemMapper;
    private final SalesOrderMapper salesOrderMapper;
    private final SalesOrderItemMapper salesOrderItemMapper;
    private final WmsIntegrationService wmsIntegrationService;
    private final StockAdjustmentMapper adjustmentMapper;
    private final ProductMapper productMapper;
    private final WarehouseMapper warehouseMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void purchaseReceipt(Long orderId) {
        log.info("开始处理采购入库, orderId={}", orderId);

        // 1. 查询采购订单
        PurchaseOrder order = purchaseOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("采购订单不存在");
        }

        // 2. 验证订单状态（只有已审核的订单才能入库）
        if (order.getStatus() != 2) {
            throw new BusinessException("只有已审核的订单才能入库");
        }

        // 3. 查询订单明细
        List<PurchaseOrderItem> items = purchaseOrderItemMapper.selectList(
            new LambdaQueryWrapper<PurchaseOrderItem>()
                .eq(PurchaseOrderItem::getOrderId, orderId)
                .orderByAsc(PurchaseOrderItem::getId)
        );

        if (items.isEmpty()) {
            throw new BusinessException("采购订单明细为空");
        }

        // 4. 逐个处理入库
        for (PurchaseOrderItem item : items) {
            processReceiptItem(order, item);
        }

        // 5. 更新订单状态为已入库（假设添加了这个状态）
        log.info("采购入库完成, orderId={}, 明细数量={}", orderId, items.size());

        // 6. 推送WMS（异步，失败不影响入库）
        try {
            wmsIntegrationService.pushReceipt(order.getOrderNo());
            log.info("推送WMS成功, orderNo={}", order.getOrderNo());
        } catch (Exception e) {
            log.error("推送WMS失败, orderNo={}, error={}", order.getOrderNo(), e.getMessage());
            // 不抛出异常，不影响入库事务
        }
    }

    /**
     * 处理单个入库明细
     */
    private void processReceiptItem(PurchaseOrder order, PurchaseOrderItem item) {
        Long warehouseId = order.getWarehouseId();
        Long productId = item.getProductId();
        Long legalEntityId = order.getLegalEntityId();
        // 将BigDecimal数量转换为Integer（库存表用Integer存储）
        Integer quantity = item.getQuantity() == null ? 0 : item.getQuantity().intValue();

        // 1. 查询或创建库存记录
        Stock stock = getOrCreateStock(warehouseId, productId, legalEntityId);

        // 2. 更新库存（使用乐观锁）
        int maxRetry = 3;
        boolean success = false;
        List<Stock> stockList; // 声明变量用于重试时查询

        for (int i = 0; i < maxRetry; i++) {
            int rows = stockMapper.increaseStock(
                warehouseId,
                productId,
                legalEntityId,
                quantity,
                stock.getVersion()
            );

            if (rows > 0) {
                success = true;
                break;
            }

            // 乐观锁冲突，重新查询
            stockList = stockMapper.selectList(
                new LambdaQueryWrapper<Stock>()
                    .eq(Stock::getWarehouseId, warehouseId)
                    .eq(Stock::getProductId, productId)
                    .eq(Stock::getLegalEntityId, legalEntityId)
                    .last("LIMIT 1")
            );
            stock = stockList.isEmpty() ? null : stockList.get(0);
        }

        if (!success) {
            throw new BusinessException("更新库存失败，请重试");
        }

        // 3. 记录库存流水
        Transaction transaction = new Transaction();
        transaction.setTransactionNo(generateTransactionNo());
        transaction.setWarehouseId(warehouseId);
        transaction.setProductId(productId);
        transaction.setTransactionType(1); // 1-入库
        transaction.setQuantity(quantity);
        transaction.setBeforeQuantity(stock.getTotalQuantity());
        transaction.setAfterQuantity(stock.getTotalQuantity() + quantity);
        transaction.setBusinessType("PURCHASE");
        transaction.setBusinessNo(order.getOrderNo());
        transaction.setRemark("采购入库");
        transaction.setCreateTime(LocalDateTime.now());
        transaction.setCreateBy("system");

        transactionMapper.insert(transaction);

        log.info("入库成功: warehouseId={}, productId={}, quantity={}", 
            warehouseId, productId, quantity);
    }

    /**
     * 获取或创建库存记录
     */
    private Stock getOrCreateStock(Long warehouseId, Long productId, Long legalEntityId) {
        List<Stock> stockList = stockMapper.selectList(
            new LambdaQueryWrapper<Stock>()
                .eq(Stock::getWarehouseId, warehouseId)
                .eq(Stock::getProductId, productId)
                .eq(Stock::getLegalEntityId, legalEntityId)
                .last("LIMIT 1")
        );
        Stock stock = stockList.isEmpty() ? null : stockList.get(0);

        if (stock == null) {
            // 创建新库存记录
            stock = new Stock();
            stock.setWarehouseId(warehouseId);
            stock.setProductId(productId);
            stock.setLegalEntityId(legalEntityId);
            stock.setAvailableQuantity(0);
            stock.setLockedQuantity(0);
            stock.setInTransitQuantity(0);
            stock.setTotalQuantity(0);
            stock.setVersion(0);
            stock.setUpdateTime(LocalDateTime.now());

            stockMapper.insert(stock);
            log.info("创建库存记录: warehouseId={}, productId={}", warehouseId, productId);
        }

        return stock;
    }

    /**
     * 生成流水号
     */
    private String generateTransactionNo() {
        return "TRX" + System.currentTimeMillis();
    }

    @Override
    public Integer queryStock(Long warehouseId, Long productId, Long legalEntityId) {
        List<Stock> stockList = stockMapper.selectList(
            new LambdaQueryWrapper<Stock>()
                .eq(Stock::getWarehouseId, warehouseId)
                .eq(Stock::getProductId, productId)
                .eq(Stock::getLegalEntityId, legalEntityId)
                .last("LIMIT 1")
        );
        Stock stock = stockList.isEmpty() ? null : stockList.get(0);

        return stock != null ? stock.getAvailableQuantity() : 0;
    }

    @Override
    public Integer getAvailableStock(String productCode) {
        log.debug("查询商品可用库存: productCode={}", productCode);
        
        // 1. 根据商品编码查询商品ID
        Product product = productMapper.selectOne(
            new LambdaQueryWrapper<Product>()
                .eq(Product::getProductCode, productCode)
                .last("LIMIT 1")
        );
        
        if (product == null) {
            log.warn("商品不存在: productCode={}", productCode);
            return 0;
        }
        
        // 2. 查询该商品在所有仓库的可用库存总和
        List<Stock> stockList = stockMapper.selectList(
            new LambdaQueryWrapper<Stock>()
                .eq(Stock::getProductId, product.getId())
        );
        
        if (stockList.isEmpty()) {
            log.debug("商品暂无库存: productCode={}, productId={}", productCode, product.getId());
            return 0;
        }
        
        // 3. 计算可用库存总和
        int totalAvailable = stockList.stream()
            .mapToInt(Stock::getAvailableQuantity)
            .sum();
        
        log.debug("商品可用库存: productCode={}, totalAvailable={}", productCode, totalAvailable);
        return totalAvailable;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void salesDelivery(Long orderId) {
        log.info("开始处理销售出库, orderId={}", orderId);

        // 1. 查询销售订单
        SalesOrder order = salesOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("销售订单不存在");
        }

        // 2. 验证订单状态（只有已审核的订单才能出库）
        if (order.getStatus() != 2) {
            throw new BusinessException("只有已审核的订单才能出库");
        }

        // 3. 查询订单明细
        List<SalesOrderItem> items = salesOrderItemMapper.selectList(
            new LambdaQueryWrapper<SalesOrderItem>()
                .eq(SalesOrderItem::getOrderId, orderId)
                .orderByAsc(SalesOrderItem::getId)
        );

        if (items.isEmpty()) {
            throw new BusinessException("销售订单明细为空");
        }

        // 4. 逐个处理出库
        for (SalesOrderItem item : items) {
            processDeliveryItem(order, item);
        }

        // 5. 更新订单明细的已出库数量
        for (SalesOrderItem item : items) {
            item.setDeliveredQuantity(item.getQuantity());
            salesOrderItemMapper.updateById(item);
        }

        // 6. 更新订单状态为已出库
        order.setStatus(4); // 4-全部出库
        salesOrderMapper.updateById(order);

        log.info("销售出库完成, orderId={}, 明细数量={}", orderId, items.size());

        // 7. 推送WMS（异步，失败不影响出库）
        try {
            wmsIntegrationService.pushDelivery(order.getOrderNo());
            log.info("推送WMS成功, orderNo={}", order.getOrderNo());
        } catch (Exception e) {
            log.error("推送WMS失败, orderNo={}, error={}", order.getOrderNo(), e.getMessage());
            // 不抛出异常，不影响出库事务
        }
    }

    /**
     * 处理单个出库明细
     */
    private void processDeliveryItem(SalesOrder order, SalesOrderItem item) {
        Long warehouseId = order.getWarehouseId();
        Long productId = item.getProductId();
        Long legalEntityId = order.getLegalEntityId();
        Integer quantity = item.getQuantity();


        // 1. 查询库存记录
        List<Stock> stockList = stockMapper.selectList(
            new LambdaQueryWrapper<Stock>()
                .eq(Stock::getWarehouseId, warehouseId)
                .eq(Stock::getProductId, productId)
                .eq(Stock::getLegalEntityId, legalEntityId)
                .last("LIMIT 1")
        );
        Stock stock = stockList.isEmpty() ? null : stockList.get(0);

        if (stock == null) {
            throw new BusinessException("库存记录不存在, productId=" + productId);
        }

        // 2. 检查库存是否充足
        if (stock.getAvailableQuantity() < quantity) {
            throw new BusinessException(
                String.format("库存不足, 商品ID=%d, 需要数量=%d, 可用库存=%d", 
                    productId, quantity, stock.getAvailableQuantity())
            );
        }

        // 3. 更新库存（使用乐观锁）
        int maxRetry = 3;
        boolean success = false;

        for (int i = 0; i < maxRetry; i++) {
            int rows = stockMapper.decreaseStock(
                warehouseId,
                productId,
                legalEntityId,
                quantity,
                stock.getVersion()
            );

            if (rows > 0) {
                success = true;
                break;
            }

            // 乐观锁冲突，重新查询
            stockList = stockMapper.selectList(
                new LambdaQueryWrapper<Stock>()
                    .eq(Stock::getWarehouseId, warehouseId)
                    .eq(Stock::getProductId, productId)
                    .eq(Stock::getLegalEntityId, legalEntityId)
                    .last("LIMIT 1")
            );
            stock = stockList.isEmpty() ? null : stockList.get(0);

            // 再次检查库存
            if (stock == null || stock.getAvailableQuantity() < quantity) {
                throw new BusinessException("库存不足，请重试");
            }
        }

        if (!success) {
            throw new BusinessException("更新库存失败，请重试");
        }

        // 4. 记录库存流水
        Transaction transaction = new Transaction();
        transaction.setTransactionNo(generateTransactionNo());
        transaction.setWarehouseId(warehouseId);
        transaction.setProductId(productId);
        transaction.setTransactionType(2); // 2-出库
        transaction.setQuantity(quantity);
        transaction.setBeforeQuantity(stock.getTotalQuantity());
        transaction.setAfterQuantity(stock.getTotalQuantity() - quantity);
        transaction.setBusinessType("SALES");
        transaction.setBusinessNo(order.getOrderNo());
        transaction.setRemark("销售出库");
        transaction.setCreateTime(LocalDateTime.now());
        transaction.setCreateBy("system");

        transactionMapper.insert(transaction);

        log.info("出库成功: warehouseId={}, productId={}, quantity={}", 
            warehouseId, productId, quantity);
    }

    @Override
    public IPage<StockVO> pageList(Page<StockVO> page, StockQueryDTO query) {
        return stockMapper.selectStockPage(page, query);
    }

    @Override
    public StockStatisticsVO getStatistics(StockQueryDTO query) {
        return stockMapper.selectStockStatistics(query);
    }

    @Override
    public List<StockVO> getAlertStocks(StockQueryDTO query) {
        return stockMapper.selectAlertStocks(query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer adjustStock(StockAdjustDTO dto) {
        log.info("开始库存调整: {}", dto);

        // 1. 查询仓库信息并设置legalEntityId（必须在参数校验之前）
        Warehouse warehouse = null;
        if (dto.getWarehouseId() != null) {
            warehouse = warehouseMapper.selectById(dto.getWarehouseId());
            if (warehouse == null) {
                throw new BusinessException("仓库不存在, warehouseId=" + dto.getWarehouseId());
            }
            
            // 如果DTO中没有传legalEntityId，从仓库获取
            if (dto.getLegalEntityId() == null) {
                Long legalEntityId = warehouse.getLegalEntityId();
                if (legalEntityId == null) {
                    throw new BusinessException("仓库未关联法人主体, warehouseId=" + dto.getWarehouseId());
                }
                dto.setLegalEntityId(legalEntityId);
                log.info("从仓库获取法人主体ID: {}", legalEntityId);
            }
        }

        // 2. 参数校验
        validateAdjustRequest(dto);

        // 3. 查询商品信息
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null) {
            throw new BusinessException("商品不存在, productId=" + dto.getProductId());
        }

        Long legalEntityId = dto.getLegalEntityId();

        // 4. 查询当前库存（防止重复数据，使用 selectList + LIMIT 1）
        List<Stock> stockList = stockMapper.selectList(
            new LambdaQueryWrapper<Stock>()
                .eq(Stock::getWarehouseId, dto.getWarehouseId())
                .eq(Stock::getProductId, dto.getProductId())
                .eq(Stock::getLegalEntityId, legalEntityId)
                .last("LIMIT 1")
        );
        Stock stock = stockList.isEmpty() ? null : stockList.get(0);

        // 如果库存不存在且是增加操作，则创建新库存
        if (stock == null) {
            if ("OUT".equals(dto.getAdjustmentType())) {
                throw new BusinessException("库存不存在，无法减少");
            }
            stock = getOrCreateStock(dto.getWarehouseId(), dto.getProductId(), legalEntityId);
        }

        // 5. 记录调整前数量
        Integer beforeQuantity = stock.getTotalQuantity();

        // 6. 检查库存是否充足（减少时）
        if ("OUT".equals(dto.getAdjustmentType())) {
            if (stock.getTotalQuantity() < dto.getAdjustQuantity()) {
                throw new BusinessException(
                    String.format("库存不足，当前库存=%d，调整数量=%d", 
                        stock.getTotalQuantity(), dto.getAdjustQuantity())
                );
            }
        }

        // 7. 计算调整后数量
        Integer afterQuantity;
        Integer adjustQuantity; // 带符号的调整数量
        if ("IN".equals(dto.getAdjustmentType())) {
            // 增加库存
            adjustQuantity = dto.getAdjustQuantity();
            afterQuantity = beforeQuantity + dto.getAdjustQuantity();
        } else {
            // 减少库存
            adjustQuantity = -dto.getAdjustQuantity();
            afterQuantity = beforeQuantity - dto.getAdjustQuantity();
        }

        // 8. 更新库存（使用乐观锁）
        boolean success = updateStockWithRetry(
            dto.getWarehouseId(), 
            dto.getProductId(), 
            dto.getLegalEntityId(),
            adjustQuantity,
            stock
        );

        if (!success) {
            throw new BusinessException("库存调整失败，请重试");
        }

        // 9. 创建调整记录
        StockAdjustmentRecord record = new StockAdjustmentRecord();
        record.setAdjustmentNo(generateAdjustmentNo());
        record.setWarehouseId(dto.getWarehouseId());
        record.setWarehouseName(warehouse != null ? warehouse.getWarehouseName() : "");
        record.setProductId(dto.getProductId());
        record.setProductCode(product != null ? product.getProductCode() : "");
        record.setProductName(product != null ? product.getProductName() : "");
        record.setBatchNo(dto.getBatchNo());
        record.setLegalEntityId(dto.getLegalEntityId());
        record.setAdjustmentType(dto.getAdjustmentType());
        record.setReasonCode(dto.getReasonCode());
        record.setReasonDesc(dto.getReasonDesc());
        record.setBeforeQuantity(beforeQuantity);
        record.setAdjustQuantity(adjustQuantity);
        record.setAfterQuantity(afterQuantity);
        record.setUnitCost(dto.getUnitCost() != null ? dto.getUnitCost() : BigDecimal.ZERO);
        record.setAmount(dto.getUnitCost() != null ? 
            dto.getUnitCost().multiply(new BigDecimal(Math.abs(adjustQuantity))) : BigDecimal.ZERO);
        record.setAdjustedBy(dto.getAdjustedBy());
        record.setAdjustedTime(LocalDateTime.now());
        record.setRemark(dto.getRemark());
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());

        adjustmentMapper.insert(record);

        // 10. 记录库存流水
        Transaction transaction = new Transaction();
        transaction.setTransactionNo(generateTransactionNo());
        transaction.setWarehouseId(dto.getWarehouseId());
        transaction.setProductId(dto.getProductId());
        transaction.setTransactionType("IN".equals(dto.getAdjustmentType()) ? 1 : 2);
        transaction.setQuantity(dto.getAdjustQuantity());
        transaction.setBeforeQuantity(beforeQuantity);
        transaction.setAfterQuantity(afterQuantity);
        transaction.setBusinessType("ADJUSTMENT");
        transaction.setBusinessNo(record.getAdjustmentNo());
        transaction.setRemark("库存调整: " + AdjustmentReason.getByCode(dto.getReasonCode()).getName());
        transaction.setCreateTime(LocalDateTime.now());
        transaction.setCreateBy(dto.getAdjustedBy());

        transactionMapper.insert(transaction);

        log.info("库存调整成功: adjustmentNo={}, 调整前={}, 调整数量={}, 调整后={}", 
            record.getAdjustmentNo(), beforeQuantity, adjustQuantity, afterQuantity);

        return afterQuantity;
    }

    /**
     * 校验调整请求
     */
    private void validateAdjustRequest(StockAdjustDTO dto) {
        if (dto.getWarehouseId() == null) {
            throw new BusinessException("仓库ID不能为空");
        }
        if (dto.getProductId() == null) {
            throw new BusinessException("商品ID不能为空");
        }
        // legalEntityId在adjustStock方法中已经处理，这里不再验证
        if (dto.getLegalEntityId() == null) {
            throw new BusinessException("法人主体ID不能为空");
        }
        if (StrUtil.isBlank(dto.getAdjustmentType())) {
            throw new BusinessException("调整类型不能为空");
        }
        if (!"IN".equals(dto.getAdjustmentType()) && !"OUT".equals(dto.getAdjustmentType())) {
            throw new BusinessException("调整类型只能是IN或OUT");
        }
        if (dto.getAdjustQuantity() == null || dto.getAdjustQuantity() <= 0) {
            throw new BusinessException("调整数量必须大于0");
        }
        if (dto.getReasonCode() == null) {
            throw new BusinessException("调整原因不能为空");
        }
        // reasonCode是Integer类型，使用getByCode验证
        if (AdjustmentReason.getByCode(dto.getReasonCode()) == null) {
            throw new BusinessException("调整原因代码无效，请使用1-盘盈,2-盘亏,3-损耗报废,4-质量问题,5-系统调整,99-其他");
        }
        // adjustedBy字段可选，如果为空则设置为"系统"
        if (StrUtil.isBlank(dto.getAdjustedBy())) {
            dto.setAdjustedBy("系统");
        }
    }

    /**
     * 使用乐观锁更新库存（带重试）
     */
    private boolean updateStockWithRetry(Long warehouseId, Long productId, Long legalEntityId, 
                                          Integer quantity, Stock stock) {
        int maxRetry = 3;
        List<Stock> stockList; // 声明变量用于重试时查询
        
        for (int i = 0; i < maxRetry; i++) {
            int rows;
            if (quantity > 0) {
                rows = stockMapper.increaseStock(warehouseId, productId, legalEntityId, quantity, stock.getVersion());
            } else {
                rows = stockMapper.decreaseStock(warehouseId, productId, legalEntityId, -quantity, stock.getVersion());
            }

            if (rows > 0) {
                return true;
            }

            // 乐观锁冲突，重新查询
            stockList = stockMapper.selectList(
                new LambdaQueryWrapper<Stock>()
                    .eq(Stock::getWarehouseId, warehouseId)
                    .eq(Stock::getProductId, productId)
                    .eq(Stock::getLegalEntityId, legalEntityId)
                    .last("LIMIT 1")
            );
            stock = stockList.isEmpty() ? null : stockList.get(0);

            if (stock == null) {
                throw new BusinessException("库存记录不存在");
            }
        }
        return false;
    }

    /**
     * 生成调整单号
     */
    private String generateAdjustmentNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return "ADJ" + dateStr + System.currentTimeMillis() % 1000000;
    }

    @Override
    public IPage<StockAdjustmentVO> pageAdjustmentRecords(Page<StockAdjustmentVO> page, 
                                                           Long warehouseId, 
                                                           Long productId, 
                                                           String adjustmentType, 
                                                           Integer reasonCode) {
        LambdaQueryWrapper<StockAdjustmentRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (warehouseId != null) {
            wrapper.eq(StockAdjustmentRecord::getWarehouseId, warehouseId);
        }
        if (productId != null) {
            wrapper.eq(StockAdjustmentRecord::getProductId, productId);
        }
        if (StrUtil.isNotBlank(adjustmentType)) {
            wrapper.eq(StockAdjustmentRecord::getAdjustmentType, adjustmentType);
        }
        if (reasonCode != null) {
            wrapper.eq(StockAdjustmentRecord::getReasonCode, reasonCode);
        }
        
        wrapper.orderByDesc(StockAdjustmentRecord::getAdjustedTime);
        
        // 创建正确的分页对象
        Page<StockAdjustmentRecord> recordPage = new Page<>(page.getCurrent(), page.getSize());
        IPage<StockAdjustmentRecord> result = adjustmentMapper.selectPage(recordPage, wrapper);
        
        // 转换为VO
        IPage<StockAdjustmentVO> voPage = new Page<>(page.getCurrent(), page.getSize(), result.getTotal());
        List<StockAdjustmentVO> voList = result.getRecords().stream().map(record -> {
            StockAdjustmentVO vo = new StockAdjustmentVO();
            BeanUtil.copyProperties(record, vo);
            
            // 设置调整类型名称
            AdjustmentType type = AdjustmentType.getByCode(record.getAdjustmentType());
            if (type != null) {
                vo.setAdjustmentTypeName(type.getName());
            }
            
            // 设置调整原因名称
            AdjustmentReason reason = AdjustmentReason.getByCode(record.getReasonCode());
            if (reason != null) {
                vo.setReasonName(reason.getName());
            }
            
            return vo;
        }).collect(Collectors.toList());
        
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void decreaseStock(Long warehouseId, Long productId, Integer quantity, Long legalEntityId, String remark) {
        log.info("开始扣减库存: warehouseId={}, productId={}, quantity={}, legalEntityId={}", 
            warehouseId, productId, quantity, legalEntityId);

        // 1. 查询库存记录
        List<Stock> stockList = stockMapper.selectList(
            new LambdaQueryWrapper<Stock>()
                .eq(Stock::getWarehouseId, warehouseId)
                .eq(Stock::getProductId, productId)
                .eq(Stock::getLegalEntityId, legalEntityId)
                .last("LIMIT 1")
        );
        Stock stock = stockList.isEmpty() ? null : stockList.get(0);

        if (stock == null) {
            throw new BusinessException("库存记录不存在, productId=" + productId);
        }

        // 2. 检查库存是否充足
        if (stock.getAvailableQuantity() < quantity) {
            throw new BusinessException(
                String.format("库存不足, 商品ID=%d, 需要数量=%d, 可用库存=%d", 
                    productId, quantity, stock.getAvailableQuantity())
            );
        }

        // 3. 更新库存（使用乐观锁）
        int maxRetry = 3;
        boolean success = false;

        for (int i = 0; i < maxRetry; i++) {
            int rows = stockMapper.decreaseStock(
                warehouseId,
                productId,
                legalEntityId,
                quantity,
                stock.getVersion()
            );

            if (rows > 0) {
                success = true;
                break;
            }

            // 乐观锁冲突，重新查询
            stockList = stockMapper.selectList(
                new LambdaQueryWrapper<Stock>()
                    .eq(Stock::getWarehouseId, warehouseId)
                    .eq(Stock::getProductId, productId)
                    .eq(Stock::getLegalEntityId, legalEntityId)
                    .last("LIMIT 1")
            );
            stock = stockList.isEmpty() ? null : stockList.get(0);

            // 再次检查库存
            if (stock == null || stock.getAvailableQuantity() < quantity) {
                throw new BusinessException("库存不足，请重试");
            }
        }

        if (!success) {
            throw new BusinessException("更新库存失败，请重试");
        }

        // 4. 记录库存流水
        Transaction transaction = new Transaction();
        transaction.setTransactionNo(generateTransactionNo());
        transaction.setWarehouseId(warehouseId);
        transaction.setProductId(productId);
        transaction.setTransactionType(2); // 2-出库
        transaction.setQuantity(quantity);
        transaction.setBeforeQuantity(stock.getTotalQuantity());
        transaction.setAfterQuantity(stock.getTotalQuantity() - quantity);
        transaction.setBusinessType("STOCK_DECREASE");
        transaction.setBusinessNo(generateTransactionNo());
        transaction.setRemark(remark);
        transaction.setCreateTime(LocalDateTime.now());
        transaction.setCreateBy("system");

        transactionMapper.insert(transaction);

        log.info("扣减库存成功: warehouseId={}, productId={}, quantity={}", 
            warehouseId, productId, quantity);
    }
}
