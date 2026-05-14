package com.platform.module.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.mall.entity.ProductVideo;

public interface ProductVideoService extends IService<ProductVideo> {

    /** 分页查询视频列表（按分类） */
    IPage<ProductVideo> pageVideos(String category, int pageNum, int pageSize);

    /** 播放次数+1 */
    void incrPlayCount(Long id);
}
