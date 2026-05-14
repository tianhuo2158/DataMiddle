package com.platform.module.sales.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.sales.entity.SalesDeliveryException;
import com.platform.module.sales.mapper.SalesDeliveryExceptionMapper;
import com.platform.module.sales.service.SalesDeliveryExceptionService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售发货异常Service实现类
 *
 * @author platform
 * @since 2026-02-10
 */
@Service
public class SalesDeliveryExceptionServiceImpl extends ServiceImpl<SalesDeliveryExceptionMapper, SalesDeliveryException> implements SalesDeliveryExceptionService {

    @Override
    public List<SalesDeliveryException> listByDeliveryId(Long deliveryId) {
        LambdaQueryWrapper<SalesDeliveryException> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SalesDeliveryException::getDeliveryId, deliveryId);
        wrapper.orderByDesc(SalesDeliveryException::getExceptionTime);
        return list(wrapper);
    }

    @Override
    public boolean handleException(Long exceptionId, String handleUser, String handleResult) {
        SalesDeliveryException exception = getById(exceptionId);
        if (exception == null) {
            return false;
        }

        exception.setHandleStatus("HANDLED");
        exception.setHandleUser(handleUser);
        exception.setHandleTime(LocalDateTime.now());
        exception.setHandleResult(handleResult);

        return updateById(exception);
    }

    @Override
    public List<SalesDeliveryException> listPendingExceptions() {
        LambdaQueryWrapper<SalesDeliveryException> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SalesDeliveryException::getHandleStatus, "PENDING");
        wrapper.orderByAsc(SalesDeliveryException::getExceptionTime);
        return list(wrapper);
    }
}
