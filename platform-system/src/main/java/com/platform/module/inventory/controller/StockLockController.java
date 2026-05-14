package com.platform.module.inventory.controller;

import com.platform.common.result.Result;
import com.platform.module.inventory.dto.StockLockRequest;
import com.platform.module.inventory.dto.StockUnlockRequest;
import com.platform.module.inventory.entity.StockLock;
import com.platform.module.inventory.service.StockLockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 库存锁定控制器
 */
@Slf4j
@RestController
@RequestMapping("/inventory/stock-lock")
@Tag(name = "库存锁定管理")
public class StockLockController {
    
    @Autowired
    private StockLockService stockLockService;
    
    @PostMapping("/lock")
    @Operation(summary = "锁定库存")
    public Result<String> lockStock(@RequestBody StockLockRequest request) {
        try {
            String result = stockLockService.lockStock(request);
            return Result.success(result);
        } catch (Exception e) {
            log.error("锁定库存失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @PostMapping("/unlock")
    @Operation(summary = "释放库存")
    public Result<Void> unlockStock(@RequestBody StockUnlockRequest request) {
        try {
            stockLockService.unlockStock(request);
            Result<Void> result = Result.success();
            result.setMessage("解锁成功");
            return result;
        } catch (Exception e) {
            log.error("释放库存失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @PostMapping("/consume")
    @Operation(summary = "消耗锁定库存")
    public Result<Void> consumeStock(@RequestBody StockUnlockRequest request) {
        try {
            stockLockService.consumeStock(request);
            Result<Void> result = Result.success();
            result.setMessage("消耗成功");
            return result;
        } catch (Exception e) {
            log.error("消耗锁定库存失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @GetMapping("/list")
    @Operation(summary = "查询库存锁定列表")
    public Result<List<StockLock>> listStockLocks(@RequestParam Long warehouseId,
                                                    @RequestParam Long productId,
                                                    @RequestParam Long legalEntityId) {
        try {
            List<StockLock> locks = stockLockService.listStockLocks(warehouseId, productId, legalEntityId);
            return Result.success(locks);
        } catch (Exception e) {
            log.error("查询库存锁定列表失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @GetMapping("/order/{orderNo}")
    @Operation(summary = "按订单号查询锁定记录")
    public Result<StockLock> getByOrderNo(@PathVariable String orderNo) {
        try {
            StockLock lock = stockLockService.getByOrderNo(orderNo);
            return Result.success(lock);
        } catch (Exception e) {
            log.error("按订单号查询锁定记录失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @GetMapping("/locked-qty")
    @Operation(summary = "查询锁定数量")
    public Result<?> getLockedQty(@RequestParam Long productId,
                             @RequestParam Long warehouseId,
                             @RequestParam Long legalEntityId) {
        try {
            return Result.success(stockLockService.getLockedQty(productId, warehouseId, legalEntityId));
        } catch (Exception e) {
            log.error("查询锁定数量失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @GetMapping("/by-doc")
    @Operation(summary = "按单据查询锁定记录")
    public Result<?> getByDocNo(@RequestParam String docType,
                           @RequestParam String docNo) {
        try {
            return Result.success(stockLockService.getByDocNo(docType, docNo));
        } catch (Exception e) {
            log.error("查询锁定记录失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @GetMapping("/expiring-soon")
    @Operation(summary = "查询即将失效的锁定")
    public Result<?> getExpiringSoon(@RequestParam(defaultValue = "2") Integer hours) {
        try {
            return Result.success(stockLockService.getExpiringSoon(hours));
        } catch (Exception e) {
            log.error("查询即将失效的锁定失败", e);
            return Result.fail(e.getMessage());
        }
    }
}
