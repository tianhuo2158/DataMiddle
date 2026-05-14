package com.platform.module.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.inventory.entity.InventoryTransfer;
import com.platform.module.inventory.entity.InventoryTransferItem;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.mapper.InventoryTransferMapper;
import com.platform.module.inventory.mapper.StockMapper;
import com.platform.module.inventory.service.InventoryTransferItemService;
import com.platform.module.inventory.service.InventoryTransferService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 库存调拨Service实现类
 */
@Slf4j
@Service
public class InventoryTransferServiceImpl 
    extends ServiceImpl<InventoryTransferMapper, InventoryTransfer>
    implements InventoryTransferService {
    
    @Autowired
    private InventoryTransferItemService transferItemService;
    
    @Autowired
    private StockMapper stockMapper;
    
    /**
     * 创建调拨单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTransfer(Map<String, Object> params) {
        log.info("创建调拨单，参数：{}", params);
        
        // 1. 创建调拨单主表
        InventoryTransfer transfer = new InventoryTransfer();
        transfer.setLegalEntityId(Long.parseLong(params.get("legalEntityId").toString()));
        transfer.setTransferNo(generateTransferNo());
        transfer.setTransferDate(LocalDate.now());
        transfer.setTransferType(params.get("transferType").toString());
        
        // 调出信息
        transfer.setOutWarehouseId(Long.parseLong(params.get("outWarehouseId").toString()));
        transfer.setOutWarehouseName(params.get("outWarehouseName").toString());
        
        // 调入信息
        transfer.setInWarehouseId(Long.parseLong(params.get("inWarehouseId").toString()));
        transfer.setInWarehouseName(params.get("inWarehouseName").toString());
        
        // 申请信息
        transfer.setApplicantId(params.containsKey("applicantId") ? 
            Long.parseLong(params.get("applicantId").toString()) : null);
        transfer.setApplicantName(params.getOrDefault("applicantName", "系统").toString());
        transfer.setApplyTime(LocalDateTime.now());
        
        transfer.setReason(params.getOrDefault("reason", "").toString());
        transfer.setRemark(params.getOrDefault("remark", "").toString());
        transfer.setStatus(1); // 待审核
        
        this.save(transfer);
        
        // 2. 创建调拨明细
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> itemsList = (List<Map<String, Object>>) params.get("items");
        
        if (itemsList == null || itemsList.isEmpty()) {
            throw new RuntimeException("调拨明细不能为空");
        }
        
        BigDecimal totalQuantity = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (Map<String, Object> itemMap : itemsList) {
            InventoryTransferItem item = new InventoryTransferItem();
            item.setTransferId(transfer.getId());
            item.setLegalEntityId(transfer.getLegalEntityId());
            
            // 商品信息
            item.setProductId(Long.parseLong(itemMap.get("productId").toString()));
            item.setProductCode(itemMap.getOrDefault("productCode", "").toString());
            item.setProductName(itemMap.getOrDefault("productName", "").toString());
            item.setProductSpec(itemMap.getOrDefault("productSpec", "").toString());
            item.setProductUnit(itemMap.getOrDefault("productUnit", "").toString());
            
            // 批次信息（可选）
            if (itemMap.containsKey("batchNo")) {
                item.setBatchNo(itemMap.get("batchNo").toString());
            }
            
            // 调拨数量
            BigDecimal transferQuantity = new BigDecimal(itemMap.get("transferQuantity").toString());
            BigDecimal unitCost = itemMap.containsKey("unitCost") ? 
                new BigDecimal(itemMap.get("unitCost").toString()) : BigDecimal.ZERO;
            BigDecimal transferAmount = transferQuantity.multiply(unitCost);
            
            item.setTransferQuantity(transferQuantity);
            item.setUnitCost(unitCost);
            item.setTransferAmount(transferAmount);
            item.setReceivedQuantity(BigDecimal.ZERO);
            item.setDiffQuantity(BigDecimal.ZERO);
            
            totalQuantity = totalQuantity.add(transferQuantity);
            totalAmount = totalAmount.add(transferAmount);
            
            transferItemService.save(item);
        }
        
        // 3. 更新调拨单统计信息
        transfer.setTotalQuantity(totalQuantity);
        transfer.setTotalAmount(totalAmount);
        this.updateById(transfer);
        
        log.info("创建调拨单成功，调拨单号：{}，ID：{}", transfer.getTransferNo(), transfer.getId());
        return transfer.getId();
    }
    
    /**
     * 分页查询调拨单
     */
    @Override
    public Page<InventoryTransfer> pageTransfers(Map<String, Object> params) {
        int page = Integer.parseInt(params.getOrDefault("page", "1").toString());
        int limit = Integer.parseInt(params.getOrDefault("limit", "10").toString());
        
        LambdaQueryWrapper<InventoryTransfer> wrapper = new LambdaQueryWrapper<>();
        
        if (params.containsKey("legalEntityId")) {
            wrapper.eq(InventoryTransfer::getLegalEntityId, params.get("legalEntityId"));
        }
        if (params.containsKey("transferNo")) {
            wrapper.like(InventoryTransfer::getTransferNo, params.get("transferNo"));
        }
        if (params.containsKey("status")) {
            wrapper.eq(InventoryTransfer::getStatus, params.get("status"));
        }
        if (params.containsKey("outWarehouseId")) {
            wrapper.eq(InventoryTransfer::getOutWarehouseId, params.get("outWarehouseId"));
        }
        if (params.containsKey("inWarehouseId")) {
            wrapper.eq(InventoryTransfer::getInWarehouseId, params.get("inWarehouseId"));
        }
        
        wrapper.orderByDesc(InventoryTransfer::getId);
        
        return this.page(new Page<>(page, limit), wrapper);
    }
    
    /**
     * 获取调拨单详情
     */
    @Override
    public Map<String, Object> getTransferDetail(Long id) {
        InventoryTransfer transfer = this.getById(id);
        if (transfer == null) {
            throw new RuntimeException("调拨单不存在");
        }
        
        // 查询明细
        List<InventoryTransferItem> items = transferItemService.list(
            new LambdaQueryWrapper<InventoryTransferItem>()
                .eq(InventoryTransferItem::getTransferId, id)
        );
        
        Map<String, Object> result = new HashMap<>();
        result.put("transfer", transfer);
        result.put("items", items);
        
        return result;
    }
    
    /**
     * 审核调拨单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean approveTransfer(Long id, Map<String, Object> params) {
        log.info("审核调拨单，ID：{}，参数：{}", id, params);
        
        InventoryTransfer transfer = this.getById(id);
        if (transfer == null) {
            throw new RuntimeException("调拨单不存在");
        }
        
        if (transfer.getStatus() != 1) {
            throw new RuntimeException("只有待审核状态的调拨单才能审核");
        }
        
        String reviewResult = params.get("reviewResult").toString();
        
        transfer.setReviewerId(params.containsKey("reviewerId") ? 
            Long.parseLong(params.get("reviewerId").toString()) : null);
        transfer.setReviewerName(params.getOrDefault("reviewerName", "系统").toString());
        transfer.setReviewTime(LocalDateTime.now());
        transfer.setReviewResult(reviewResult);
        transfer.setReviewRemark(params.getOrDefault("reviewRemark", "").toString());
        
        if ("PASS".equals(reviewResult)) {
            transfer.setStatus(2); // 已审核
        } else {
            transfer.setStatus(7); // 已取消
        }
        
        this.updateById(transfer);
        log.info("审核调拨单成功，结果：{}", reviewResult);
        
        return true;
    }
    
    /**
     * 执行调出（减少调出仓库库存）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean executeOut(Long id) {
        log.info("执行调出，调拨单ID：{}", id);
        
        InventoryTransfer transfer = this.getById(id);
        if (transfer == null) {
            throw new RuntimeException("调拨单不存在");
        }
        
        if (transfer.getStatus() != 2) {
            throw new RuntimeException("只有已审核状态的调拨单才能执行调出");
        }
        
        // 查询调拨明细
        List<InventoryTransferItem> items = transferItemService.list(
            new LambdaQueryWrapper<InventoryTransferItem>()
                .eq(InventoryTransferItem::getTransferId, id)
        );
        
        // 减少调出仓库库存
        for (InventoryTransferItem item : items) {
            LambdaQueryWrapper<Stock> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Stock::getProductId, item.getProductId())
                   .eq(Stock::getWarehouseId, transfer.getOutWarehouseId())
                   .last("LIMIT 1");
            Stock stock = stockMapper.selectOne(wrapper);
            
            if (stock == null) {
                throw new RuntimeException("商品库存不存在：" + item.getProductName());
            }
            
            // 将BigDecimal转换为Integer进行比较
            int transferQty = item.getTransferQuantity().intValue();
            if (stock.getAvailableQuantity() < transferQty) {
                throw new RuntimeException("商品库存不足：" + item.getProductName() + 
                    "，可用库存：" + stock.getAvailableQuantity() + "，调拨数量：" + transferQty);
            }
            
            // 减少可用库存和总库存
            stock.setAvailableQuantity(stock.getAvailableQuantity() - transferQty);
            stock.setTotalQuantity(stock.getTotalQuantity() - transferQty);
            stockMapper.updateById(stock);
            
            log.info("调出库存：商品ID={}, 数量={}", item.getProductId(), transferQty);
        }
        
        // 更新调拨单状态
        transfer.setOutOperatorName("系统");
        transfer.setOutTime(LocalDateTime.now());
        transfer.setStatus(3); // 调出中
        this.updateById(transfer);
        
        log.info("执行调出成功");
        return true;
    }
    
    /**
     * 更新物流信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateLogistics(Long id, Map<String, Object> params) {
        log.info("更新物流信息，调拨单ID：{}，参数：{}", id, params);
        
        InventoryTransfer transfer = this.getById(id);
        if (transfer == null) {
            throw new RuntimeException("调拨单不存在");
        }
        
        transfer.setLogisticsCompany(params.getOrDefault("logisticsCompany", "").toString());
        transfer.setLogisticsNo(params.getOrDefault("logisticsNo", "").toString());
        transfer.setDeliveryTime(LocalDateTime.now());
        transfer.setStatus(4); // 在途
        
        this.updateById(transfer);
        log.info("更新物流信息成功");
        
        return true;
    }
    
    /**
     * 确认到达
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean confirmArrival(Long id) {
        log.info("确认到达，调拨单ID：{}", id);
        
        InventoryTransfer transfer = this.getById(id);
        if (transfer == null) {
            throw new RuntimeException("调拨单不存在");
        }
        
        if (transfer.getStatus() != 4) {
            throw new RuntimeException("只有在途状态的调拨单才能确认到达");
        }
        
        transfer.setArrivalTime(LocalDateTime.now());
        transfer.setStatus(5); // 已到达
        this.updateById(transfer);
        
        log.info("确认到达成功");
        return true;
    }
    
    /**
     * 执行入库（增加调入仓库库存）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean executeIn(Long id, List<Map<String, Object>> items) {
        log.info("执行入库，调拨单ID：{}，明细：{}", id, items);
        
        InventoryTransfer transfer = this.getById(id);
        if (transfer == null) {
            throw new RuntimeException("调拨单不存在");
        }
        
        if (transfer.getStatus() != 5) {
            throw new RuntimeException("只有已到达状态的调拨单才能执行入库");
        }
        
        BigDecimal actualQuantity = BigDecimal.ZERO;
        BigDecimal diffQuantity = BigDecimal.ZERO;
        
        // 处理每个明细的入库
        for (Map<String, Object> itemMap : items) {
            Long itemId = Long.parseLong(itemMap.get("itemId").toString());
            BigDecimal receivedQuantity = new BigDecimal(itemMap.get("receivedQuantity").toString());
            
            InventoryTransferItem item = transferItemService.getById(itemId);
            if (item == null) {
                throw new RuntimeException("调拨明细不存在");
            }
            
            // 更新明细的实收数量和差异
            BigDecimal diff = receivedQuantity.subtract(item.getTransferQuantity());
            item.setReceivedQuantity(receivedQuantity);
            item.setDiffQuantity(diff);
            
            if (itemMap.containsKey("diffReason")) {
                item.setDiffReason(itemMap.get("diffReason").toString());
            }
            
            transferItemService.updateById(item);
            
            actualQuantity = actualQuantity.add(receivedQuantity);
            diffQuantity = diffQuantity.add(diff);
            
            // 增加调入仓库库存
            LambdaQueryWrapper<Stock> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Stock::getProductId, item.getProductId())
                   .eq(Stock::getWarehouseId, transfer.getInWarehouseId())
                   .last("LIMIT 1");
            Stock stock = stockMapper.selectOne(wrapper);
            
            int receivedQty = receivedQuantity.intValue();
            
            if (stock == null) {
                // 如果没有库存记录，创建新的
                stock = new Stock();
                stock.setLegalEntityId(transfer.getLegalEntityId());
                stock.setProductId(item.getProductId());
                stock.setWarehouseId(transfer.getInWarehouseId());
                stock.setTotalQuantity(receivedQty);
                stock.setAvailableQuantity(receivedQty);
                stock.setLockedQuantity(0);
                stock.setInTransitQuantity(0);
                stockMapper.insert(stock);
            } else {
                // 增加库存
                stock.setTotalQuantity(stock.getTotalQuantity() + receivedQty);
                stock.setAvailableQuantity(stock.getAvailableQuantity() + receivedQty);
                stockMapper.updateById(stock);
            }
            
            log.info("入库库存：商品ID={}, 数量={}", item.getProductId(), receivedQty);
        }
        
        // 更新调拨单状态
        transfer.setInOperatorName("系统");
        transfer.setInTime(LocalDateTime.now());
        transfer.setActualQuantity(actualQuantity);
        transfer.setDiffQuantity(diffQuantity);
        transfer.setStatus(6); // 已入库
        this.updateById(transfer);
        
        log.info("执行入库成功");
        return true;
    }
    
    /**
     * 取消调拨单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean cancelTransfer(Long id) {
        log.info("取消调拨单，ID：{}", id);
        
        InventoryTransfer transfer = this.getById(id);
        if (transfer == null) {
            throw new RuntimeException("调拨单不存在");
        }
        
        if (transfer.getStatus() == 6) {
            throw new RuntimeException("已入库的调拨单不能取消");
        }
        
        // 如果已经调出，需要恢复调出仓库库存
        if (transfer.getStatus() >= 3 && transfer.getStatus() < 6) {
            List<InventoryTransferItem> items = transferItemService.list(
                new LambdaQueryWrapper<InventoryTransferItem>()
                    .eq(InventoryTransferItem::getTransferId, id)
            );
            
            for (InventoryTransferItem item : items) {
                LambdaQueryWrapper<Stock> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(Stock::getProductId, item.getProductId())
                       .eq(Stock::getWarehouseId, transfer.getOutWarehouseId())
                       .last("LIMIT 1");
                Stock stock = stockMapper.selectOne(wrapper);
                
                if (stock != null) {
                    // 恢复可用库存和总库存
                    int transferQty = item.getTransferQuantity().intValue();
                    stock.setAvailableQuantity(stock.getAvailableQuantity() + transferQty);
                    stock.setTotalQuantity(stock.getTotalQuantity() + transferQty);
                    stockMapper.updateById(stock);
                    
                    log.info("恢复库存：商品ID={}, 数量={}", item.getProductId(), transferQty);
                }
            }
        }
        
        transfer.setStatus(7); // 已取消
        this.updateById(transfer);
        
        log.info("取消调拨单成功");
        return true;
    }
    
    /**
     * 查询在途库存
     */
    @Override
    public List<Map<String, Object>> getInTransitInventory(Long warehouseId) {
        log.info("查询在途库存，仓库ID：{}", warehouseId);
        
        // 查询所有调入该仓库且在途状态的调拨单
        List<InventoryTransfer> transfers = this.list(
            new LambdaQueryWrapper<InventoryTransfer>()
                .eq(InventoryTransfer::getInWarehouseId, warehouseId)
                .in(InventoryTransfer::getStatus, Arrays.asList(3, 4, 5))
        );
        
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (InventoryTransfer transfer : transfers) {
            // 查询每个调拨单的明细
            List<InventoryTransferItem> items = transferItemService.list(
                new LambdaQueryWrapper<InventoryTransferItem>()
                    .eq(InventoryTransferItem::getTransferId, transfer.getId())
            );
            
            for (InventoryTransferItem item : items) {
                Map<String, Object> map = new HashMap<>();
                map.put("transferNo", transfer.getTransferNo());
                map.put("transferDate", transfer.getTransferDate());
                map.put("status", transfer.getStatus());
                map.put("outWarehouseName", transfer.getOutWarehouseName());
                map.put("productId", item.getProductId());
                map.put("productCode", item.getProductCode());
                map.put("productName", item.getProductName());
                map.put("transferQuantity", item.getTransferQuantity());
                map.put("logisticsCompany", transfer.getLogisticsCompany());
                map.put("logisticsNo", transfer.getLogisticsNo());
                map.put("deliveryTime", transfer.getDeliveryTime());
                map.put("arrivalTime", transfer.getArrivalTime());
                
                result.add(map);
            }
        }
        
        log.info("查询在途库存完成，数量：{}", result.size());
        return result;
    }
    
    /**
     * 生成调拨单号：TF+yyyyMMdd+序号
     */
    private String generateTransferNo() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "TF" + dateStr;
        
        // 查询今天的最大序号
        LambdaQueryWrapper<InventoryTransfer> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(InventoryTransfer::getTransferNo, prefix);
        wrapper.orderByDesc(InventoryTransfer::getTransferNo);
        wrapper.last("LIMIT 1");
        
        InventoryTransfer lastTransfer = this.getOne(wrapper);
        
        int nextSeq = 1;
        if (lastTransfer != null && lastTransfer.getTransferNo() != null) {
            String lastNo = lastTransfer.getTransferNo();
            String seqStr = lastNo.substring(prefix.length());
            try {
                nextSeq = Integer.parseInt(seqStr) + 1;
            } catch (NumberFormatException e) {
                nextSeq = 1;
            }
        }
        
        return prefix + String.format("%03d", nextSeq);
    }
}
