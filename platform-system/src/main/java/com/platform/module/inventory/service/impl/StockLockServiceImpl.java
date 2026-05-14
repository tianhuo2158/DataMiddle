package com.platform.module.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.common.exception.BusinessException;
import com.platform.module.inventory.dto.StockLockRequest;
import com.platform.module.inventory.dto.StockUnlockRequest;
import com.platform.module.inventory.entity.BatchInfo;
import com.platform.module.inventory.entity.StockLock;
import com.platform.module.inventory.mapper.BatchMapper;
import com.platform.module.inventory.mapper.StockLockMapper;
import com.platform.module.inventory.service.StockLockService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 库存锁定服务实现
 */
@Slf4j
@Service
public class StockLockServiceImpl implements StockLockService {
    
    @Autowired
    private StockLockMapper stockLockMapper;
    
    @Autowired
    private BatchMapper batchMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String lockStock(StockLockRequest request) {
        // 1. 参数校验
        if (request.getLockQty().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("锁定数量必须大于0");
        }
        
        // 2. 查询可用库存(按FIFO排序)
        List<BatchInfo> batches = batchMapper.selectAvailableBatches(
            request.getProductId(),
            request.getWarehouseId(),
            request.getLegalEntityId()
        );
        
        // 3. 计算可锁定数量
        BigDecimal availableQty = batches.stream()
            .map(BatchInfo::getAvailableQty)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        if (availableQty.compareTo(request.getLockQty()) < 0) {
            throw new BusinessException(String.format(
                "库存不足，可用数量: %s，需要锁定: %s",
                availableQty, request.getLockQty()
            ));
        }
        
        // 4. 按FIFO锁定批次
        BigDecimal remainingQty = request.getLockQty();
        for (BatchInfo batch : batches) {
            if (remainingQty.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            
            BigDecimal lockQty = remainingQty.min(batch.getAvailableQty());
            
            // 更新批次锁定数量
            batch.setAvailableQty(batch.getAvailableQty().subtract(lockQty));
            batch.setLockedQty(batch.getLockedQty().add(lockQty));
            batchMapper.updateById(batch);
            
            // 创建锁定记录
            StockLock lock = new StockLock();
            lock.setLockNo(generateLockNo());
            lock.setProductId(request.getProductId());
            lock.setWarehouseId(request.getWarehouseId());
            lock.setLegalEntityId(request.getLegalEntityId());
            lock.setBatchNo(batch.getBatchNo());
            lock.setLockQty(lockQty);
            lock.setUnlockedQty(BigDecimal.ZERO);
            lock.setDocType(request.getDocType());
            lock.setDocNo(request.getDocNo());
            lock.setLockTime(LocalDateTime.now());
            lock.setStatus(1); // 锁定中
            
            // 设置失效时间(默认24小时)
            int lockHours = request.getLockHours() != null ? request.getLockHours() : 24;
            lock.setExpireTime(LocalDateTime.now().plusHours(lockHours));
            lock.setRemark(request.getRemark());
            
            stockLockMapper.insert(lock);
            
            remainingQty = remainingQty.subtract(lockQty);
        }
        
        log.info("库存锁定成功: 商品ID={}, 数量={}, 单据={}/{}",
            request.getProductId(), request.getLockQty(), 
            request.getDocType(), request.getDocNo());
        
        return "SUCCESS";
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlockStock(StockUnlockRequest request) {
        // 1. 查询锁定记录（支持lockNo或orderNo，过滤已解锁记录）
        LambdaQueryWrapper<StockLock> wrapper = new LambdaQueryWrapper<>();
        if (request.getLockNo() != null && !request.getLockNo().isEmpty()) {
            wrapper.eq(StockLock::getLockNo, request.getLockNo());
        } else if (request.getOrderNo() != null && !request.getOrderNo().isEmpty()) {
            wrapper.eq(StockLock::getDocNo, request.getOrderNo());
        } else {
            throw new BusinessException("请提供lockNo或orderNo");
        }
        
        // 只查询状态为1（锁定中）的记录，避免TooManyResultsException
        wrapper.eq(StockLock::getStatus, 1).last("LIMIT 1");
        
        StockLock lock = stockLockMapper.selectOne(wrapper);
        
        if (lock == null) {
            throw new BusinessException("锁定记录不存在或已解锁: " + 
                (request.getLockNo() != null ? request.getLockNo() : request.getOrderNo()));
        }
        
        // 2. 计算释放数量
        BigDecimal remainingQty = lock.getLockQty().subtract(lock.getUnlockedQty());
        BigDecimal unlockQty = request.getUnlockQty() != null ? 
            request.getUnlockQty() : remainingQty;
        
        if (unlockQty.compareTo(remainingQty) > 0) {
            throw new BusinessException("释放数量超过剩余锁定数量");
        }
        
        // 3. 更新批次锁定数量
        BatchInfo batch = batchMapper.selectOne(
            new LambdaQueryWrapper<BatchInfo>()
                .eq(BatchInfo::getBatchNo, lock.getBatchNo())
        );
        
        if (batch != null) {
            batch.setLockedQty(batch.getLockedQty().subtract(unlockQty));
            batch.setAvailableQty(batch.getAvailableQty().add(unlockQty));
            batchMapper.updateById(batch);
        }
        
        // 4. 更新锁定记录
        lock.setUnlockedQty(lock.getUnlockedQty().add(unlockQty));
        if (lock.getUnlockedQty().compareTo(lock.getLockQty()) >= 0) {
            lock.setStatus(2); // 已释放
            lock.setUnlockTime(LocalDateTime.now());
        }
        stockLockMapper.updateById(lock);
        
        log.info("库存释放成功: 锁定单号={}, 释放数量={}", request.getLockNo(), unlockQty);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int autoUnlockExpired() {
        // 查询已过期的锁定记录
        List<StockLock> expiredLocks = stockLockMapper.selectList(
            new LambdaQueryWrapper<StockLock>()
                .eq(StockLock::getStatus, 1)
                .le(StockLock::getExpireTime, LocalDateTime.now())
        );
        
        int count = 0;
        for (StockLock lock : expiredLocks) {
            try {
                StockUnlockRequest request = new StockUnlockRequest();
                request.setLockNo(lock.getLockNo());
                request.setRemark("自动释放过期锁定");
                unlockStock(request);
                count++;
            } catch (Exception e) {
                log.error("自动释放失败: {}", lock.getLockNo(), e);
            }
        }
        
        log.info("自动释放过期锁定完成: 共{}条", count);
        return count;
    }
    
    @Override
    public BigDecimal getLockedQty(Long productId, Long warehouseId, Long legalEntityId) {
        // Mapper方法只需要 warehouseId 和 productId（参数顺序：warehouseId, productId）
        return stockLockMapper.getLockedQuantity(warehouseId, productId);
    }
    
    @Override
    public List<StockLock> getByDocNo(String docType, String docNo) {
        return stockLockMapper.selectList(
            new LambdaQueryWrapper<StockLock>()
                .eq(StockLock::getDocType, docType)
                .eq(StockLock::getDocNo, docNo)
        );
    }
    
    @Override
    public List<StockLock> getExpiringSoon(Integer hours) {
        LocalDateTime expireTime = LocalDateTime.now().plusHours(hours);
        return stockLockMapper.selectList(
            new LambdaQueryWrapper<StockLock>()
                .eq(StockLock::getStatus, 1)  // 锁定中
                .le(StockLock::getExpireTime, expireTime)
                .isNotNull(StockLock::getExpireTime)
        );
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void consumeStock(StockUnlockRequest request) {
        // 按订单号查询锁定记录
        List<StockLock> locks = stockLockMapper.selectList(
            new LambdaQueryWrapper<StockLock>()
                .eq(StockLock::getDocNo, request.getOrderNo())
                .eq(StockLock::getStatus, 1) // 只处理锁定中的记录
        );
        
        if (locks.isEmpty()) {
            throw new BusinessException("未找到订单号为" + request.getOrderNo() + "的锁定记录");
        }
        
        // 消耗所有该订单的锁定记录
        for (StockLock lock : locks) {
            // 更新锁定记录状态为已消耗
            lock.setStatus(3); // 3-已消耗
            lock.setUnlockTime(LocalDateTime.now());
            lock.setUnlockedQty(lock.getLockQty());
            stockLockMapper.updateById(lock);
            
            // 更新批次可用数量（不需要恢复，因为库存已真实消耗）
            // 锁定数量减少即可
            BatchInfo batch = batchMapper.selectOne(
                new LambdaQueryWrapper<BatchInfo>()
                    .eq(BatchInfo::getBatchNo, lock.getBatchNo())
            );
            
            if (batch != null) {
                batch.setLockedQty(batch.getLockedQty().subtract(lock.getLockQty()));
                // 注意：不增加可用数量，因为库存已被消耗
                batchMapper.updateById(batch);
            }
        }
        
        log.info("库存消耗成功: 订单号={}, 记录数={}", request.getOrderNo(), locks.size());
    }
    
    @Override
    public List<StockLock> listStockLocks(Long warehouseId, Long productId, Long legalEntityId) {
        return stockLockMapper.selectList(
            new LambdaQueryWrapper<StockLock>()
                .eq(StockLock::getWarehouseId, warehouseId)
                .eq(StockLock::getProductId, productId)
                .eq(StockLock::getLegalEntityId, legalEntityId)
                .orderByDesc(StockLock::getLockTime)
        );
    }
    
    @Override
    public StockLock getByOrderNo(String orderNo) {
        List<StockLock> locks = stockLockMapper.selectList(
            new LambdaQueryWrapper<StockLock>()
                .eq(StockLock::getDocNo, orderNo)
                .orderByDesc(StockLock::getLockTime)
        );
        
        return locks.isEmpty() ? null : locks.get(0);
    }
    
    /**
     * 生成锁定单号: SD + 年月日 + 4位流水号
     */
    private String generateLockNo() {
        String dateStr = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyyMMdd"));
        long timestamp = System.currentTimeMillis() % 10000;
        return String.format("SD%s%04d", dateStr, timestamp);
    }
}
