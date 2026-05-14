package com.platform.module.logistics.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.logistics.entity.LogisticsCompany;
import com.platform.module.logistics.vo.LogisticsCompanyVO;

import java.util.List;

/**
 * 物流公司服务接口
 *
 * @author system
 * @since 2026-01-26
 */
public interface ILogisticsCompanyService extends IService<LogisticsCompany> {

    /**
     * 获取启用的物流公司列表
     */
    List<LogisticsCompanyVO> getEnabledCompanies();

    /**
     * 分页查询物流公司
     */
    Page<LogisticsCompanyVO> page(Integer current, Integer size, String companyName);

    /**
     * 根据ID查询详情
     */
    LogisticsCompanyVO getDetailById(Long id);

    /**
     * 根据编码查询
     */
    LogisticsCompany getByCode(String companyCode);
}
