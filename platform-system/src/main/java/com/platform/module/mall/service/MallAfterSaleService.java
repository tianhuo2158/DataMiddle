package com.platform.module.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.dto.AfterSaleApplyRequest;
import com.platform.module.mall.dto.AfterSaleAuditRequest;
import com.platform.module.mall.vo.AfterSaleVO;

/**
 * 售后服务接口
 *
 * @author platform
 * @since 2026-02-08
 */
public interface MallAfterSaleService {

    /**
     * 申请售后
     */
    Long applyAfterSale(AfterSaleApplyRequest request, Long userId);

    /**
     * 审核售后
     */
    void auditAfterSale(AfterSaleAuditRequest request);

    /**
     * 处理售后
     */
    void processAfterSale(Long afterSaleId);

    /**
     * 完成售后
     */
    void completeAfterSale(Long afterSaleId);

    /**
     * 查询售后详情
     */
    AfterSaleVO getAfterSaleDetail(Long afterSaleId, Long userId);

    /**
     * 分页查询售后列表
     */
    IPage<AfterSaleVO> getAfterSalePage(Page<AfterSaleVO> page, Integer serviceType, 
                                         Integer serviceStatus, Long userId);

    /**
     * 取消售后申请
     */
    void cancelAfterSale(Long afterSaleId, Long userId);
}
