package com.platform.module.production.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.production.entity.ProductBase;

import java.util.List;

/**
 * 生产环境商品基础服务接口
 * 
 * @author platform
 * @since 2026-01-05
 */
public interface ProductBaseService {

    /**
     * 分页查询商品列表
     * 
     * @param page 分页参数
     * @param keyword 搜索关键词（商品名称、编码、助记码）
     * @return 分页结果
     */
    IPage<ProductBase> getProductPage(Page<ProductBase> page, String keyword);
    
    /**
     * 根据商品编码查询
     * 
     * @param productCode 商品编码
     * @return 商品信息
     */
    ProductBase getByProductCode(String productCode);
    
    /**
     * 根据条码查询商品
     * 
     * @param barcode 条码
     * @return 商品信息
     */
    ProductBase getByBarcode(String barcode);
    
    /**
     * 查询所有启用的商品
     * 
     * @return 商品列表
     */
    List<ProductBase> getEnabledProducts();
    
    /**
     * 根据分类查询商品
     * 
     * @param category 商品类别
     * @return 商品列表
     */
    List<ProductBase> getByCategory(String category);
    
    /**
     * 根据品牌查询商品
     * 
     * @param brand 品牌
     * @return 商品列表
     */
    List<ProductBase> getByBrand(String brand);
    
    /**
     * 搜索商品（模糊匹配）
     * 
     * @param keyword 搜索关键词
     * @param limit 返回数量限制
     * @return 商品列表
     */
    List<ProductBase> searchProducts(String keyword, Integer limit);
    
    /**
     * 获取商品详情
     * 
     * @param productCode 商品编码
     * @return 商品详细信息
     */
    ProductBase getProductDetail(String productCode);
}
