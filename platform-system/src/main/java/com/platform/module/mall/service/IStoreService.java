package com.platform.module.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.mall.entity.Store;

import java.util.List;

/**
 * 门店Service接口
 */
public interface IStoreService extends IService<Store> {

    /**
     * 分页查询门店列表
     */
    IPage<Store> pageStore(int pageNum, int pageSize, String storeName, String storeType, Integer status);

    /**
     * 根据AppID查询门店
     */
    Store getByAppId(String appId);

    /**
     * 根据门店编码查询门店
     */
    Store getByStoreCode(String storeCode);

    /**
     * 查询所有启用门店（下拉选项用）
     */
    List<Store> listEnabled();

    /**
     * 创建门店
     */
    Store createStore(Store store);

    /**
     * 更新门店
     */
    Store updateStore(Store store);

    /**
     * 启用/停用门店
     */
    void toggleStatus(Long id, Integer status);
}
