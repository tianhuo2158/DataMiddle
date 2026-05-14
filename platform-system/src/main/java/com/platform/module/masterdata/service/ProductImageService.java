package com.platform.module.masterdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.masterdata.entity.ProductImage;

import java.util.List;

/**
 * 商品图片 Service 接口
 */
public interface ProductImageService extends IService<ProductImage> {

    /**
     * 查询商品所有图片
     */
    List<ProductImage> listByProductId(Long productId);

    /**
     * 新增图片
     */
    Long createImage(ProductImage image);

    /**
     * 批量新增图片
     */
    boolean batchCreateImages(Long productId, List<ProductImage> images);

    /**
     * 删除图片
     */
    boolean deleteImage(Long id);

    /**
     * 设置主图
     */
    boolean setMainImage(Long productId, Long imageId);

    /**
     * 删除商品所有图片
     */
    boolean deleteByProductId(Long productId);
}
