package com.platform.module.production.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.production.entity.ProductBase;
import com.platform.module.production.mapper.ProductBaseMapper;
import com.platform.module.production.service.ProductBaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 生产环境商品基础服务实现
 * 
 * @author platform
 * @since 2026-01-05
 */
@Slf4j
@Service
public class ProductBaseServiceImpl implements ProductBaseService {

    @Autowired
    private ProductBaseMapper productBaseMapper;

    @Override
    public IPage<ProductBase> getProductPage(Page<ProductBase> page, String keyword) {
        log.info("查询商品列表, 页码: {}, 每页: {}, 关键词: {}", 
                page.getCurrent(), page.getSize(), keyword);
        
        LambdaQueryWrapper<ProductBase> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询启用的商品
        wrapper.eq(ProductBase::getEnableFlag, 1);
        
        // 关键词搜索
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                .like(ProductBase::getProductName, keyword)
                .or().like(ProductBase::getProductCode, keyword)
                .or().like(ProductBase::getProductId, keyword)
                .or().like(ProductBase::getPinyinMnemonic, keyword)
                .or().like(ProductBase::getBarcode, keyword)
            );
        }
        
        // 按创建时间倒序
        wrapper.orderByDesc(ProductBase::getCreateTime);
        
        return productBaseMapper.selectPage(page, wrapper);
    }

    @Override
    public ProductBase getByProductCode(String productCode) {
        log.info("根据商品编码查询: {}", productCode);
        
        LambdaQueryWrapper<ProductBase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductBase::getProductCode, productCode);
        
        return productBaseMapper.selectOne(wrapper);
    }

    @Override
    public ProductBase getByBarcode(String barcode) {
        log.info("根据条码查询商品: {}", barcode);
        
        LambdaQueryWrapper<ProductBase> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w
            .eq(ProductBase::getBarcode, barcode)
            .or().eq(ProductBase::getProductBarcode, barcode)
            .or().eq(ProductBase::getSalesBarcode, barcode)
        );
        wrapper.eq(ProductBase::getEnableFlag, 1);
        
        return productBaseMapper.selectOne(wrapper);
    }

    @Override
    public List<ProductBase> getEnabledProducts() {
        log.info("查询所有启用的商品");
        
        LambdaQueryWrapper<ProductBase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductBase::getEnableFlag, 1);
        wrapper.orderByAsc(ProductBase::getProductCode);
        
        return productBaseMapper.selectList(wrapper);
    }

    @Override
    public List<ProductBase> getByCategory(String category) {
        log.info("根据分类查询商品: {}", category);
        
        LambdaQueryWrapper<ProductBase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductBase::getCategory, category);
        wrapper.eq(ProductBase::getEnableFlag, 1);
        wrapper.orderByAsc(ProductBase::getProductCode);
        
        return productBaseMapper.selectList(wrapper);
    }

    @Override
    public List<ProductBase> getByBrand(String brand) {
        log.info("根据品牌查询商品: {}", brand);
        
        LambdaQueryWrapper<ProductBase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductBase::getBrand, brand);
        wrapper.eq(ProductBase::getEnableFlag, 1);
        wrapper.orderByAsc(ProductBase::getProductCode);
        
        return productBaseMapper.selectList(wrapper);
    }

    @Override
    public List<ProductBase> searchProducts(String keyword, Integer limit) {
        log.info("搜索商品, 关键词: {}, 限制: {}", keyword, limit);
        
        if (!StringUtils.hasText(keyword)) {
            return List.of();
        }
        
        LambdaQueryWrapper<ProductBase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductBase::getEnableFlag, 1);
        wrapper.and(w -> w
            .like(ProductBase::getProductName, keyword)
            .or().like(ProductBase::getProductCode, keyword)
            .or().like(ProductBase::getShortName, keyword)
            .or().like(ProductBase::getPinyinMnemonic, keyword)
            .or().like(ProductBase::getCodeMnemonic, keyword)
        );
        
        if (limit != null && limit > 0) {
            wrapper.last("LIMIT " + limit);
        }
        
        return productBaseMapper.selectList(wrapper);
    }

    @Override
    public ProductBase getProductDetail(String productCode) {
        log.info("获取商品详情: {}", productCode);
        return getByProductCode(productCode);
    }
}
