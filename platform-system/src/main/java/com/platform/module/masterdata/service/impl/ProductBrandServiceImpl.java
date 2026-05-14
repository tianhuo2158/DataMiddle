package com.platform.module.masterdata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.masterdata.entity.ProductBrand;
import com.platform.module.masterdata.mapper.ProductBrandMapper;
import com.platform.module.masterdata.service.ProductBrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 品牌 Service 实现类
 */
@Service
@RequiredArgsConstructor
public class ProductBrandServiceImpl extends ServiceImpl<ProductBrandMapper, ProductBrand>
        implements ProductBrandService {

    @Override
    public IPage<ProductBrand> pageList(Page<ProductBrand> page, String brandName, Integer status) {
        LambdaQueryWrapper<ProductBrand> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(brandName), ProductBrand::getBrandName, brandName)
               .eq(status != null, ProductBrand::getStatus, status)
               .orderByAsc(ProductBrand::getSortOrder)
               .orderByDesc(ProductBrand::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public List<ProductBrand> listEnabled() {
        return this.list(new LambdaQueryWrapper<ProductBrand>()
                .eq(ProductBrand::getStatus, 1)
                .orderByAsc(ProductBrand::getSortOrder));
    }

    @Override
    public Long createBrand(ProductBrand brand) {
        if (brand.getSortOrder() == null) {
            brand.setSortOrder(0);
        }
        if (brand.getStatus() == null) {
            brand.setStatus(1);
        }
        this.save(brand);
        return brand.getId();
    }

    @Override
    public boolean updateBrand(ProductBrand brand) {
        return this.updateById(brand);
    }

    @Override
    public boolean deleteBrand(Long id) {
        return this.removeById(id);
    }

    @Override
    public boolean batchUpdateStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        List<ProductBrand> list = new ArrayList<>();
        for (Long id : ids) {
            ProductBrand brand = new ProductBrand();
            brand.setId(id);
            brand.setStatus(status);
            list.add(brand);
        }
        return this.updateBatchById(list);
    }
}
