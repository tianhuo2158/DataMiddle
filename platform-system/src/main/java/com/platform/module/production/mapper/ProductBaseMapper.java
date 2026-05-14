package com.platform.module.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.production.entity.ProductBase;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 生产环境商品基础Mapper
 * 
 * @author platform
 * @since 2026-01-05
 */
@Mapper
public interface ProductBaseMapper extends BaseMapper<ProductBase> {

    /**
     * 分页查询商品列表
     */
    IPage<ProductBase> selectProductPage(Page<ProductBase> page, @Param("keyword") String keyword);
    
    /**
     * 根据条码查询商品
     */
    ProductBase selectByBarcode(@Param("barcode") String barcode);
    
    /**
     * 根据商品编码查询
     */
    ProductBase selectByProductCode(@Param("productCode") String productCode);
    
    /**
     * 查询启用的商品列表
     */
    List<ProductBase> selectEnabledProducts();
    
    /**
     * 根据分类查询商品
     */
    List<ProductBase> selectByCategory(@Param("category") String category);
    
    /**
     * 根据品牌查询商品
     */
    List<ProductBase> selectByBrand(@Param("brand") String brand);
    
    /**
     * 模糊搜索商品（按名称、编码、助记码）
     */
    List<ProductBase> searchProducts(@Param("keyword") String keyword, @Param("limit") Integer limit);
}
