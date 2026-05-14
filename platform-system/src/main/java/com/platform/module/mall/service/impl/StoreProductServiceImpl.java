package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.mall.entity.StoreProduct;
import com.platform.module.mall.mapper.StoreProductMapper;
import com.platform.module.mall.service.IStoreProductService;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 门店商品关联 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StoreProductServiceImpl extends ServiceImpl<StoreProductMapper, StoreProduct>
        implements IStoreProductService {

    private final ProductService productService;

    @Override
    public List<Long> getProductIdsByStoreId(Long storeId) {
        if (storeId == null) return Collections.emptyList();
        LambdaQueryWrapper<StoreProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StoreProduct::getStoreId, storeId)
               .eq(StoreProduct::getStatus, 1)
               .select(StoreProduct::getProductId);
        return this.list(wrapper).stream()
                .map(StoreProduct::getProductId)
                .collect(Collectors.toList());
    }

    @Override
    public boolean isProductAvailableInStore(Long storeId, Long productId) {
        if (storeId == null || productId == null) return false;
        LambdaQueryWrapper<StoreProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StoreProduct::getStoreId, storeId)
               .eq(StoreProduct::getProductId, productId)
               .eq(StoreProduct::getStatus, 1);
        return this.count(wrapper) > 0;
    }

    @Override
    public StoreProduct getByStoreAndProduct(Long storeId, Long productId) {
        LambdaQueryWrapper<StoreProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StoreProduct::getStoreId, storeId)
               .eq(StoreProduct::getProductId, productId);
        return this.getOne(wrapper);
    }

    @Override
    public boolean bindProduct(Long storeId, Long productId) {
        // 检查商品是否存在
        Product product = productService.getById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在: productId=" + productId);
        }

        // 幂等：已绑定则直接上架
        StoreProduct existing = getByStoreAndProduct(storeId, productId);
        if (existing != null) {
            existing.setStatus(1);
            return this.updateById(existing);
        }

        StoreProduct sp = new StoreProduct();
        sp.setStoreId(storeId);
        sp.setProductId(productId);
        sp.setProductCode(product.getProductCode());
        sp.setStatus(1);
        sp.setSort(0);
        sp.setIsRecommend(0);
        sp.setIsFeatured(0);
        return this.save(sp);
    }

    @Override
    public boolean unbindProduct(Long storeId, Long productId) {
        LambdaQueryWrapper<StoreProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StoreProduct::getStoreId, storeId)
               .eq(StoreProduct::getProductId, productId);
        StoreProduct sp = this.getOne(wrapper);
        if (sp == null) return true;
        sp.setStatus(0);
        return this.updateById(sp);
    }
}
