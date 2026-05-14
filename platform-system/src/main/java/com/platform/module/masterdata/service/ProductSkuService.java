package com.platform.module.masterdata.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.masterdata.entity.ProductSku;

import java.util.List;

/**
 * 商品SKU Service 接口
 */
public interface ProductSkuService extends IService<ProductSku> {

    /**
     * 分页查询SKU
     */
    IPage<ProductSku> pageList(Page<ProductSku> page, Long productId, String skuName, Integer status);

    /**
     * 根据商品ID查询所有SKU
     */
    List<ProductSku> listByProductId(Long productId);

    /**
     * 创建SKU
     */
    Long createSku(ProductSku sku);

    /**
     * 更新SKU
     */
    boolean updateSku(ProductSku sku);

    /**
     * 删除SKU
     */
    boolean deleteSku(Long id);

    /**
     * 批量创建SKU（笛卡尔积生成）
     */
    boolean batchCreateSkus(Long productId, List<ProductSku> skus);
}
