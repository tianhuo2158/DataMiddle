package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.mall.entity.ProductVideo;
import com.platform.module.mall.mapper.ProductVideoMapper;
import com.platform.module.mall.service.ProductVideoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ProductVideoServiceImpl extends ServiceImpl<ProductVideoMapper, ProductVideo>
        implements ProductVideoService {

    @Override
    public IPage<ProductVideo> pageVideos(String category, int pageNum, int pageSize) {
        LambdaQueryWrapper<ProductVideo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductVideo::getStatus, 1);
        if (category != null && !category.isEmpty()) {
            wrapper.eq(ProductVideo::getCategory, category);
        }
        wrapper.orderByAsc(ProductVideo::getSortOrder)
               .orderByDesc(ProductVideo::getCreateTime);
        return this.page(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public void incrPlayCount(Long id) {
        this.update(new LambdaUpdateWrapper<ProductVideo>()
            .eq(ProductVideo::getId, id)
            .setSql("play_count = COALESCE(play_count, 0) + 1"));
    }
}
