package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.mall.entity.Store;
import com.platform.module.mall.mapper.StoreMapper;
import com.platform.module.mall.service.IStoreService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 门店ServiceImpl
 */
@Slf4j
@Service
public class StoreServiceImpl extends ServiceImpl<StoreMapper, Store> implements IStoreService {

    @Override
    public IPage<Store> pageStore(int pageNum, int pageSize, String storeName, String storeType, Integer status) {
        LambdaQueryWrapper<Store> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(storeName)) {
            wrapper.like(Store::getStoreName, storeName);
        }
        if (StringUtils.hasText(storeType)) {
            wrapper.eq(Store::getStoreType, storeType);
        }
        if (status != null) {
            wrapper.eq(Store::getStatus, status);
        }
        wrapper.orderByAsc(Store::getSort).orderByDesc(Store::getCreateTime);
        return page(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public Store getByAppId(String appId) {
        if (!StringUtils.hasText(appId)) {
            return null;
        }
        return getOne(new LambdaQueryWrapper<Store>().eq(Store::getAppId, appId));
    }

    @Override
    public Store getByStoreCode(String storeCode) {
        if (!StringUtils.hasText(storeCode)) {
            return null;
        }
        return getOne(new LambdaQueryWrapper<Store>().eq(Store::getStoreCode, storeCode));
    }

    @Override
    public List<Store> listEnabled() {
        return list(new LambdaQueryWrapper<Store>()
                .eq(Store::getStatus, 1)
                .orderByAsc(Store::getSort));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Store createStore(Store store) {
        // 检查门店编码唯一性
        Store existing = getByStoreCode(store.getStoreCode());
        if (existing != null) {
            throw new RuntimeException("门店编码已存在: " + store.getStoreCode());
        }
        // 检查AppID唯一性
        if (StringUtils.hasText(store.getAppId())) {
            Store byAppId = getByAppId(store.getAppId());
            if (byAppId != null) {
                throw new RuntimeException("AppID已被其他门店使用: " + store.getAppId());
            }
        }
        if (store.getStatus() == null) {
            store.setStatus(1);
        }
        if (store.getSort() == null) {
            store.setSort(0);
        }
        save(store);
        log.info("创建门店成功: storeCode={}, storeName={}", store.getStoreCode(), store.getStoreName());
        return store;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Store updateStore(Store store) {
        if (store.getId() == null) {
            throw new RuntimeException("门店ID不能为空");
        }
        // 如果修改了AppID，检查唯一性
        if (StringUtils.hasText(store.getAppId())) {
            Store byAppId = getByAppId(store.getAppId());
            if (byAppId != null && !byAppId.getId().equals(store.getId())) {
                throw new RuntimeException("AppID已被其他门店使用: " + store.getAppId());
            }
        }
        updateById(store);
        log.info("更新门店成功: id={}", store.getId());
        return getById(store.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long id, Integer status) {
        Store store = new Store();
        store.setId(id);
        store.setStatus(status);
        updateById(store);
        log.info("门店状态变更: id={}, status={}", id, status);
    }
}
