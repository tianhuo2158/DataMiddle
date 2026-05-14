package com.platform.module.masterdata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.masterdata.entity.ProductImage;
import com.platform.module.masterdata.mapper.ProductImageMapper;
import com.platform.module.masterdata.service.ProductImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 商品图片 Service 实现类
 */
@Service
@RequiredArgsConstructor
public class ProductImageServiceImpl extends ServiceImpl<ProductImageMapper, ProductImage>
        implements ProductImageService {

    @Override
    public List<ProductImage> listByProductId(Long productId) {
        return this.list(new LambdaQueryWrapper<ProductImage>()
                .eq(ProductImage::getProductId, productId)
                .orderByAsc(ProductImage::getSortOrder));
    }

    @Override
    public Long createImage(ProductImage image) {
        if (image.getSortOrder() == null) {
            image.setSortOrder(0);
        }
        if (image.getIsMain() == null) {
            image.setIsMain(0);
        }
        this.save(image);
        return image.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchCreateImages(Long productId, List<ProductImage> images) {
        if (images == null || images.isEmpty()) {
            return false;
        }
        for (int i = 0; i < images.size(); i++) {
            ProductImage img = images.get(i);
            img.setProductId(productId);
            img.setSortOrder(i);
            if (img.getIsMain() == null) {
                img.setIsMain(0);
            }
        }
        // 第一张设为主图
        if (images.get(0).getIsMain() == 0) {
            images.get(0).setIsMain(1);
        }
        return this.saveBatch(images);
    }

    @Override
    public boolean deleteImage(Long id) {
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setMainImage(Long productId, Long imageId) {
        // 先将该商品所有图片设为非主图
        ProductImage clearMain = new ProductImage();
        clearMain.setIsMain(0);
        this.update(clearMain, new LambdaQueryWrapper<ProductImage>()
                .eq(ProductImage::getProductId, productId));
        // 再设置指定图片为主图
        ProductImage main = new ProductImage();
        main.setId(imageId);
        main.setIsMain(1);
        return this.updateById(main);
    }

    @Override
    public boolean deleteByProductId(Long productId) {
        return this.remove(new LambdaQueryWrapper<ProductImage>()
                .eq(ProductImage::getProductId, productId));
    }
}
