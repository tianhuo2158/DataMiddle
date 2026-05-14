package com.platform.module.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.inventory.entity.InventoryCheck;
import com.platform.module.inventory.entity.InventoryCheckItem;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.mapper.InventoryCheckMapper;
import com.platform.module.inventory.mapper.InventoryCheckItemMapper;
import com.platform.module.inventory.mapper.StockMapper;
import com.platform.module.inventory.service.InventoryCheckService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 库存盘点服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryCheckServiceImpl extends ServiceImpl<InventoryCheckMapper, InventoryCheck> 
        implements InventoryCheckService {
    
    private final InventoryCheckItemMapper itemMapper;
    private final StockMapper stockMapper;
    
    @Override
    public Page<InventoryCheck> pageChecks(Page<InventoryCheck> page, InventoryCheck query) {
        LambdaQueryWrapper<InventoryCheck> wrapper = new LambdaQueryWrapper<>();
        
        if (query.getLegalEntityId() != null) {
            wrapper.eq(InventoryCheck::getLegalEntityId, query.getLegalEntityId());
        }
        if (query.getCheckNo() != null && !query.getCheckNo().isEmpty()) {
            wrapper.like(InventoryCheck::getCheckNo, query.getCheckNo());
        }
        if (query.getStatus() != null) {
            wrapper.eq(InventoryCheck::getStatus, query.getStatus());
        }
        if (query.getWarehouseId() != null) {
            wrapper.eq(InventoryCheck::getWarehouseId, query.getWarehouseId());
        }
        if (query.getCheckType() != null && !query.getCheckType().isEmpty()) {
            wrapper.eq(InventoryCheck::getCheckType, query.getCheckType());
        }
        
        wrapper.orderByDesc(InventoryCheck::getCreatedTime);
        
        return this.page(page, wrapper);
    }
    
    @Override
    public Map<String, Object> getCheckDetail(Long id) {
        InventoryCheck check = this.getById(id);
        if (check == null) {
            throw new RuntimeException("盘点单不存在");
        }
        
        // 查询明细
        LambdaQueryWrapper<InventoryCheckItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InventoryCheckItem::getCheckId, id);
        wrapper.orderBy(true, true, InventoryCheckItem::getId);
        List<InventoryCheckItem> items = itemMapper.selectList(wrapper);
        
        Map<String, Object> result = new HashMap<>();
        result.put("check", check);
        result.put("items", items);
        
        return result;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCheck(Map<String, Object> params) {
        // 创建盘点单
        InventoryCheck check = new InventoryCheck();
        check.setLegalEntityId(Long.parseLong(params.get("legalEntityId").toString()));
        check.setCheckNo(generateCheckNo());
        check.setCheckDate(LocalDate.parse(params.get("checkDate").toString()));
        check.setCheckType(params.get("checkType").toString());
        check.setWarehouseId(Long.parseLong(params.get("warehouseId").toString()));
        check.setWarehouseName(params.get("warehouseName").toString());
        
        if (params.containsKey("zoneId")) {
            check.setZoneId(Long.parseLong(params.get("zoneId").toString()));
        }
        if (params.containsKey("zoneName")) {
            check.setZoneName(params.get("zoneName").toString());
        }
        
        // 盘点人信息（可选，在开始盘点时再指定）
        if (params.containsKey("checkerId") && params.get("checkerId") != null) {
            check.setCheckerId(Long.parseLong(params.get("checkerId").toString()));
        }
        if (params.containsKey("checkerName") && params.get("checkerName") != null) {
            check.setCheckerName(params.get("checkerName").toString());
        }
        if (params.containsKey("checkTeam")) {
            check.setCheckTeam(params.get("checkTeam").toString());
        }
        
        // 创建人信息
        if (params.containsKey("creatorId") && params.get("creatorId") != null) {
            check.setCreatedBy(params.get("creatorId").toString());
        }
        if (params.containsKey("checkReason")) {
            check.setRemark(params.get("checkReason").toString());
        }
        if (params.containsKey("remark")) {
            check.setRemark(params.get("remark").toString());
        }
        
        check.setStatus(1); // 待盘点
        check.setAdjusted(false);
        
        this.save(check);
        
        // 根据盘点类型生成盘点明细
        List<InventoryCheckItem> items = generateCheckItems(check);
        if (!items.isEmpty()) {
            items.forEach(itemMapper::insert);
        }
        
        // 更新SKU数量
        check.setTotalSkuCount(items.size());
        this.updateById(check);
        
        log.info("创建盘点单成功，盘点单号：{}，SKU数量：{}", check.getCheckNo(), items.size());
        
        return check.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean startCheck(Long id, Long checkerId, String checkerName) {
        InventoryCheck check = this.getById(id);
        if (check == null) {
            throw new RuntimeException("盘点单不存在");
        }
        if (check.getStatus() != 1) {
            throw new RuntimeException("只有待盘点状态的盘点单才能开始盘点");
        }
        
        check.setStatus(2); // 盘点中
        check.setCheckStartTime(LocalDateTime.now());
        check.setCheckerId(checkerId);
        check.setCheckerName(checkerName);
        
        return this.updateById(check);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean recordCheckResult(List<InventoryCheckItem> items) {
        if (items == null || items.isEmpty()) {
            throw new RuntimeException("盘点明细不能为空");
        }
        
        for (InventoryCheckItem item : items) {
            // 更新实盘数量
            InventoryCheckItem dbItem = itemMapper.selectById(item.getId());
            if (dbItem == null) {
                continue;
            }
            
            dbItem.setActualQuantity(item.getActualQuantity());
            
            // 计算差异
            BigDecimal diffQty = item.getActualQuantity().subtract(dbItem.getBookQuantity());
            dbItem.setDiffQuantity(diffQty);
            
            // 计算金额（简化处理，实际应该查询产品成本价）
            BigDecimal unitPrice = dbItem.getBookAmount().divide(dbItem.getBookQuantity(), 2, RoundingMode.HALF_UP);
            dbItem.setActualAmount(item.getActualQuantity().multiply(unitPrice));
            dbItem.setDiffAmount(diffQty.multiply(unitPrice));
            
            // 判断差异类型
            if (diffQty.compareTo(BigDecimal.ZERO) > 0) {
                dbItem.setDiffType("PROFIT"); // 盘盈
            } else if (diffQty.compareTo(BigDecimal.ZERO) < 0) {
                dbItem.setDiffType("LOSS"); // 盘亏
            } else {
                dbItem.setDiffType("NORMAL"); // 正常
            }
            
            dbItem.setUpdatedTime(LocalDateTime.now());
            itemMapper.updateById(dbItem);
        }
        
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean completeCheck(Long id) {
        InventoryCheck check = this.getById(id);
        if (check == null) {
            throw new RuntimeException("盘点单不存在");
        }
        if (check.getStatus() != 2) {
            throw new RuntimeException("只有盘点中状态的盘点单才能完成");
        }
        
        // 统计差异
        LambdaQueryWrapper<InventoryCheckItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InventoryCheckItem::getCheckId, id);
        List<InventoryCheckItem> items = itemMapper.selectList(wrapper);
        
        int diffSkuCount = 0;
        BigDecimal profitAmount = BigDecimal.ZERO;
        BigDecimal lossAmount = BigDecimal.ZERO;
        
        for (InventoryCheckItem item : items) {
            if (item.getDiffQuantity() != null && item.getDiffQuantity().compareTo(BigDecimal.ZERO) != 0) {
                diffSkuCount++;
                
                if (item.getDiffAmount().compareTo(BigDecimal.ZERO) > 0) {
                    profitAmount = profitAmount.add(item.getDiffAmount());
                } else {
                    lossAmount = lossAmount.add(item.getDiffAmount().abs());
                }
            }
        }
        
        check.setDiffSkuCount(diffSkuCount);
        check.setProfitAmount(profitAmount);
        check.setLossAmount(lossAmount);
        check.setNetDiffAmount(profitAmount.subtract(lossAmount));
        check.setStatus(3); // 已完成
        check.setCheckEndTime(LocalDateTime.now());
        
        return this.updateById(check);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean approveCheck(Long id, String reviewResult, String reviewRemark, 
                               Long reviewerId, String reviewerName) {
        InventoryCheck check = this.getById(id);
        if (check == null) {
            throw new RuntimeException("盘点单不存在");
        }
        if (check.getStatus() != 3) {
            throw new RuntimeException("只有已完成状态的盘点单才能审核");
        }
        
        check.setReviewResult(reviewResult);
        check.setReviewRemark(reviewRemark);
        check.setReviewerId(reviewerId);
        check.setReviewerName(reviewerName);
        check.setReviewTime(LocalDateTime.now());
        
        if ("PASS".equals(reviewResult)) {
            check.setStatus(4); // 已审核
        } else {
            check.setStatus(5); // 审核拒绝
        }
        
        return this.updateById(check);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean adjustInventory(Long id) {
        InventoryCheck check = this.getById(id);
        if (check == null) {
            throw new RuntimeException("盘点单不存在");
        }
        if (check.getStatus() != 4) {
            throw new RuntimeException("只有已审核通过的盘点单才能调整库存");
        }
        if (check.getAdjusted()) {
            throw new RuntimeException("该盘点单已调整过库存");
        }
        
        // 查询盘点明细
        LambdaQueryWrapper<InventoryCheckItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InventoryCheckItem::getCheckId, id);
        List<InventoryCheckItem> items = itemMapper.selectList(wrapper);
        
        // 调整库存
        for (InventoryCheckItem item : items) {
            if (item.getDiffQuantity() == null || item.getDiffQuantity().compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            
            // 查询库存记录
            LambdaQueryWrapper<Stock> stockWrapper = new LambdaQueryWrapper<>();
            stockWrapper.eq(Stock::getProductId, item.getProductId())
                       .eq(Stock::getWarehouseId, item.getWarehouseId());
            if (item.getBatchNo() != null) {
                stockWrapper.eq(Stock::getBatchNo, item.getBatchNo());
            }
            
            Stock stock = stockMapper.selectOne(stockWrapper);
            if (stock != null) {
                // 调整库存数量（将实盘数量转换为Integer）
                int actualQty = item.getActualQuantity().intValue();
                stock.setTotalQuantity(actualQty);
                stock.setAvailableQuantity(actualQty); // 简化处理，实际应该考虑锁定库存
                stock.setUpdateTime(LocalDateTime.now());
                stockMapper.updateById(stock);
                
                log.info("调整库存：产品ID={}, 原库存={}, 新库存={}, 差异={}", 
                        item.getProductId(), item.getBookQuantity(), 
                        item.getActualQuantity(), item.getDiffQuantity());
            }
        }
        
        check.setAdjusted(true);
        check.setAdjustTime(LocalDateTime.now());
        check.setAdjustOperator("系统");
        
        return this.updateById(check);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean cancelCheck(Long id) {
        InventoryCheck check = this.getById(id);
        if (check == null) {
            throw new RuntimeException("盘点单不存在");
        }
        if (check.getStatus() >= 4) {
            throw new RuntimeException("已审核或已取消的盘点单不能取消");
        }
        
        check.setStatus(6); // 已取消
        
        return this.updateById(check);
    }
    
    @Override
    public Map<String, Object> getDiffSummary(Long id) {
        InventoryCheck check = this.getById(id);
        if (check == null) {
            throw new RuntimeException("盘点单不存在");
        }
        
        // 查询差异明细
        LambdaQueryWrapper<InventoryCheckItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InventoryCheckItem::getCheckId, id);
        wrapper.ne(InventoryCheckItem::getDiffQuantity, BigDecimal.ZERO);
        List<InventoryCheckItem> diffItems = itemMapper.selectList(wrapper);
        
        Map<String, Object> result = new HashMap<>();
        result.put("checkNo", check.getCheckNo());
        result.put("totalSkuCount", check.getTotalSkuCount());
        result.put("diffSkuCount", check.getDiffSkuCount());
        result.put("profitAmount", check.getProfitAmount());
        result.put("lossAmount", check.getLossAmount());
        result.put("netDiffAmount", check.getNetDiffAmount());
        result.put("diffItems", diffItems);
        
        return result;
    }
    
    /**
     * 生成盘点单号
     */
    private String generateCheckNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String random = String.format("%04d", new Random().nextInt(10000));
        return "CHK" + date + random;
    }
    
    /**
     * 根据盘点类型生成盘点明细
     */
    private List<InventoryCheckItem> generateCheckItems(InventoryCheck check) {
        List<InventoryCheckItem> items = new ArrayList<>();
        
        // 查询库存数据
        LambdaQueryWrapper<Stock> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Stock::getLegalEntityId, check.getLegalEntityId());
        wrapper.eq(Stock::getWarehouseId, check.getWarehouseId());
        wrapper.gt(Stock::getTotalQuantity, 0); // 只盘点有库存的
        
        List<Stock> stocks = stockMapper.selectList(wrapper);
        
        for (Stock stock : stocks) {
            InventoryCheckItem item = new InventoryCheckItem();
            item.setCheckId(check.getId());
            item.setLegalEntityId(check.getLegalEntityId());
            item.setProductId(stock.getProductId());
            item.setProductCode("P" + stock.getProductId()); // 简化处理
            item.setProductName("产品" + stock.getProductId()); // 简化处理，实际应该查询产品表
            item.setBatchNo(stock.getBatchNo());
            item.setWarehouseId(stock.getWarehouseId());
            item.setWarehouseName(check.getWarehouseName());
            item.setLocationCode("LOC-" + stock.getWarehouseId()); // 简化处理
            item.setBookQuantity(new BigDecimal(stock.getTotalQuantity()));
            item.setBookAmount(new BigDecimal(stock.getTotalQuantity()).multiply(BigDecimal.valueOf(50))); // 简化处理
            item.setActualQuantity(BigDecimal.ZERO); // 待盘点
            item.setDiffQuantity(BigDecimal.ZERO);
            item.setRecheckRequired(false);
            item.setCreatedTime(LocalDateTime.now());
            item.setUpdatedTime(LocalDateTime.now());
            
            items.add(item);
        }
        
        return items;
    }
}
