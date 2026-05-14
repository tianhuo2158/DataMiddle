package com.platform.module.tms.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.tms.entity.TmsDeliveryOrder;
import com.platform.module.tms.entity.TmsTrace;

import java.util.List;
import java.util.Map;

/**
 * TMS配送服务接口
 */
public interface ITmsDeliveryService {

    /** 分页查询配送订单 */
    Page<TmsDeliveryOrder> pageQuery(Page<TmsDeliveryOrder> page, String omsOrderNo,
                                     String waybillNo, String carrierCode,
                                     Integer status, String sourcePlatform);

    /** 根据ID查询配送订单 */
    TmsDeliveryOrder getById(Long id);

    /** 根据配送单号查询 */
    TmsDeliveryOrder getByDeliveryNo(String deliveryNo);

    /** 根据运单号查询 */
    TmsDeliveryOrder getByWaybillNo(String waybillNo);

    /** 创建配送订单 */
    Long createDeliveryOrder(TmsDeliveryOrder order);

    /** 更新配送状态 */
    void updateStatus(Long id, Integer status, String remark);

    /** 添加轨迹 */
    void addTrace(TmsTrace trace);

    /** 查询运单轨迹 */
    List<TmsTrace> getTraces(Long deliveryOrderId);

    /** 查询统计数据 */
    Map<String, Object> getStatistics();

    /** 同步物流轨迹（对接第三方API） */
    Map<String, Object> syncTrace(Long id);

    /** 批量创建配送单（从OMS订单自动创建） */
    int batchCreateFromOms(List<String> omsOrderNos);
}
