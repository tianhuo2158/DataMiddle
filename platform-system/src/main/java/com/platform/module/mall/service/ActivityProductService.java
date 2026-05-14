package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.mall.entity.ActivityProduct;

import java.util.List;

public interface ActivityProductService extends IService<ActivityProduct> {

    /** 批量添加活动商品 */
    void batchAddProducts(Long activityId, List<ActivityProduct> products);

    /** 查询活动下的商品列表 */
    List<ActivityProduct> getByActivityId(Long activityId);

    /** 移除活动商品 */
    void removeProduct(Long activityId, Long productId);

    /** 减少活动库存（双层防超卖：Redis Lua + MySQL乐观锁） */
    boolean deductStock(Long activityId, Long productId, Long userId, int quantity);

    /** 回滚活动库存（订单取消/支付超时时调用） */
    void rollbackStock(Long activityId, Long productId, Long userId, int quantity);
}
