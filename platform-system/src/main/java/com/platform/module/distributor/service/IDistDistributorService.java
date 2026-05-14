package com.platform.module.distributor.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.module.distributor.entity.DistDistributor;

import java.util.List;

public interface IDistDistributorService {

    IPage<DistDistributor> page(int pageNum, int pageSize,
                                String distributorName, Integer distributorType,
                                String city, Integer status);

    List<DistDistributor> listAll(Integer status);

    DistDistributor getById(Long id);

    DistDistributor getByCode(String distributorCode);

    void create(DistDistributor distributor);

    void update(DistDistributor distributor);

    void updateStatus(Long id, Integer status);

    void resetPassword(Long id, String newPassword);

    /** B端分销商登录 */
    DistDistributor login(String username, String password);
}
