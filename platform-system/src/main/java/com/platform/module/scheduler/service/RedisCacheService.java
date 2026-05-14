package com.platform.module.scheduler.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * Redis缓存服务
 * 
 * @author platform
 * @since 2026-01-11
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RedisCacheService {
    
    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 缓存键前缀
     */
    private static final String PREFIX_STOCK = "stock:";           // 库存数据
    private static final String PREFIX_MEMBER_RFM = "member:rfm:"; // 会员RFM数据
    private static final String PREFIX_PRODUCT = "product:";       // 商品信息
    
    /**
     * 设置缓存
     */
    public void set(String key, Object value) {
        set(key, value, null, null);
    }
    
    /**
     * 设置缓存（带过期时间）
     */
    public void set(String key, Object value, Long timeout, TimeUnit unit) {
        if (redisTemplate == null) {
            log.warn("Redis未配置,跳过缓存");
            return;
        }
        
        try {
            if (timeout != null && unit != null) {
                redisTemplate.opsForValue().set(key, value, timeout, unit);
            } else {
                redisTemplate.opsForValue().set(key, value);
            }
            log.debug("设置缓存成功: key={}", key);
        } catch (Exception e) {
            log.error("设置缓存失败: key={}", key, e);
        }
    }
    
    /**
     * 获取缓存
     */
    public Object get(String key) {
        if (redisTemplate == null) {
            return null;
        }
        
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error("获取缓存失败: key={}", key, e);
            return null;
        }
    }
    
    /**
     * 删除缓存
     */
    public void delete(String key) {
        if (redisTemplate == null) {
            return;
        }
        
        try {
            redisTemplate.delete(key);
            log.debug("删除缓存成功: key={}", key);
        } catch (Exception e) {
            log.error("删除缓存失败: key={}", key, e);
        }
    }
    
    /**
     * 检查缓存是否存在
     */
    public boolean exists(String key) {
        if (redisTemplate == null) {
            return false;
        }
        
        try {
            Boolean result = redisTemplate.hasKey(key);
            return result != null && result;
        } catch (Exception e) {
            log.error("检查缓存失败: key={}", key, e);
            return false;
        }
    }
    
    // ==================== 业务缓存方法 ====================
    
    /**
     * 缓存库存数据
     * key: stock:{productCode}:{warehouseCode}
     */
    public void cacheStock(String productCode, String warehouseCode, Object stockData) {
        String key = PREFIX_STOCK + productCode + ":" + warehouseCode;
        set(key, stockData, 30L, TimeUnit.MINUTES);
    }
    
    /**
     * 获取库存缓存
     */
    public Object getStockCache(String productCode, String warehouseCode) {
        String key = PREFIX_STOCK + productCode + ":" + warehouseCode;
        return get(key);
    }
    
    /**
     * 删除库存缓存
     */
    public void deleteStockCache(String productCode, String warehouseCode) {
        String key = PREFIX_STOCK + productCode + ":" + warehouseCode;
        delete(key);
    }
    
    /**
     * 缓存会员RFM数据
     * key: member:rfm:{customerId}
     */
    public void cacheMemberRfm(Long customerId, Object rfmData) {
        String key = PREFIX_MEMBER_RFM + customerId;
        set(key, rfmData, 1L, TimeUnit.HOURS);
    }
    
    /**
     * 获取会员RFM缓存
     */
    public Object getMemberRfmCache(Long customerId) {
        String key = PREFIX_MEMBER_RFM + customerId;
        return get(key);
    }
    
    /**
     * 删除会员RFM缓存
     */
    public void deleteMemberRfmCache(Long customerId) {
        String key = PREFIX_MEMBER_RFM + customerId;
        delete(key);
    }
    
    /**
     * 缓存商品信息
     * key: product:{productCode}
     */
    public void cacheProduct(String productCode, Object productData) {
        String key = PREFIX_PRODUCT + productCode;
        set(key, productData, 1L, TimeUnit.HOURS);
    }
    
    /**
     * 获取商品缓存
     */
    public Object getProductCache(String productCode) {
        String key = PREFIX_PRODUCT + productCode;
        return get(key);
    }
    
    /**
     * 删除商品缓存
     */
    public void deleteProductCache(String productCode) {
        String key = PREFIX_PRODUCT + productCode;
        delete(key);
    }
}
