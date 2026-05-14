package com.platform.module.masterdata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.masterdata.entity.ProductSku;
import com.platform.module.masterdata.mapper.ProductSkuMapper;
import com.platform.module.masterdata.service.ProductSkuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 商品SKU Service 实现类
 */
@Service
@RequiredArgsConstructor
public class ProductSkuServiceImpl extends ServiceImpl<ProductSkuMapper, ProductSku>
        implements ProductSkuService {

    @Override
    public IPage<ProductSku> pageList(Page<ProductSku> page, Long productId, String skuName, Integer status) {
        LambdaQueryWrapper<ProductSku> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(productId != null, ProductSku::getProductId, productId)
               .like(StringUtils.hasText(skuName), ProductSku::getSkuName, skuName)
               .eq(status != null, ProductSku::getStatus, status)
               .orderByAsc(ProductSku::getSortOrder);
        return this.page(page, wrapper);
    }

    @Override
    public List<ProductSku> listByProductId(Long productId) {
        return this.list(new LambdaQueryWrapper<ProductSku>()
                .eq(ProductSku::getProductId, productId)
                .orderByAsc(ProductSku::getSortOrder));
    }

    @Override
    public Long createSku(ProductSku sku) {
        if (sku.getSortOrder() == null) {
            sku.setSortOrder(0);
        }
        if (sku.getStatus() == null) {
            sku.setStatus(1);
        }
        this.save(sku);
        return sku.getId();
    }

    @Override
    public boolean updateSku(ProductSku sku) {
        return this.updateById(sku);
    }

    @Override
    public boolean deleteSku(Long id) {
        return this.removeById(id);
    }

    @Override
    public boolean batchCreateSkus(Long productId, List<ProductSku> skus) {
        if (skus == null || skus.isEmpty()) {
            return false;
        }
        for (int i = 0; i < skus.size(); i++) {
            ProductSku sku = skus.get(i);
            sku.setProductId(productId);
            sku.setSortOrder(i);
            if (sku.getStatus() == null) {
                sku.setStatus(1);
            }
        }
        return this.saveBatch(skus);
    }
}
