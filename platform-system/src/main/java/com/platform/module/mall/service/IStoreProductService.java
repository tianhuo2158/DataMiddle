package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.mall.entity.StoreProduct;

import java.util.List;

/**
 * 门店商品关联 Service 接口
 */
public interface IStoreProductService extends IService<StoreProduct> {

    /**
     * 获取门店绑定的商品ID列表（status=1 上架状态）
     *
     * @param storeId 门店ID
     * @return 商品ID列表
     */
    List<Long> getProductIdsByStoreId(Long storeId);

    /**
     * 判断某商品是否在某门店上架
     */
    boolean isProductAvailableInStore(Long storeId, Long productId);

    /**
     * 获取门店商品配置（含专属价格）
     */
    StoreProduct getByStoreAndProduct(Long storeId, Long productId);

    /**
     * 门店绑定商品
     */
    boolean bindProduct(Long storeId, Long productId);

    /**
     * 门店解绑商品（下架）
     */
    boolean unbindProduct(Long storeId, Long productId);
}
