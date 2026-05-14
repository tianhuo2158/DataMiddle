package com.platform.module.masterdata.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.masterdata.entity.ProductBrand;

import java.util.List;

/**
 * 品牌 Service 接口
 */
public interface ProductBrandService extends IService<ProductBrand> {

    /**
     * 分页查询
     */
    IPage<ProductBrand> pageList(Page<ProductBrand> page, String brandName, Integer status);

    /**
     * 查询全部启用品牌（下拉框用）
     */
    List<ProductBrand> listEnabled();

    /**
     * 创建品牌
     */
    Long createBrand(ProductBrand brand);

    /**
     * 更新品牌
     */
    boolean updateBrand(ProductBrand brand);

    /**
     * 删除品牌
     */
    boolean deleteBrand(Long id);

    /**
     * 批量启用/禁用
     */
    boolean batchUpdateStatus(List<Long> ids, Integer status);
}
