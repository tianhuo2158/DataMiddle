package com.platform.module.sales.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.sales.entity.SalesDeliveryException;

import java.util.List;

/**
 * 销售发货异常Service接口
 *
 * @author platform
 * @since 2026-02-10
 */
public interface SalesDeliveryExceptionService extends IService<SalesDeliveryException> {

    /**
     * 查询发货单的异常列表
     *
     * @param deliveryId 发货单ID
     * @return 异常列表
     */
    List<SalesDeliveryException> listByDeliveryId(Long deliveryId);

    /**
     * 处理异常
     *
     * @param exceptionId 异常ID
     * @param handleUser 处理人
     * @param handleResult 处理结果
     * @return 是否成功
     */
    boolean handleException(Long exceptionId, String handleUser, String handleResult);

    /**
     * 查询待处理异常列表
     *
     * @return 待处理异常列表
     */
    List<SalesDeliveryException> listPendingExceptions();
}
