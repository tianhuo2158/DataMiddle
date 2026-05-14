package com.platform.module.distributor.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.module.distributor.entity.DistOrder;
import com.platform.module.distributor.entity.DistOrderDetail;

import java.util.List;
import java.util.Map;

public interface IDistOrderService {

    IPage<DistOrder> page(int pageNum, int pageSize,
                          Long distributorId, Integer orderStatus,
                          Integer paymentStatus, String startDate, String endDate);

    DistOrder getById(Long id);

    DistOrder getByOrderNo(String orderNo);

    List<DistOrderDetail> getDetails(Long orderId);

    void submit(DistOrder order, List<DistOrderDetail> details);

    void audit(Long id, Integer auditStatus, String auditReason, String auditBy);

    void cancel(Long id, String reason);

    Map<String, Object> statistics(Long distributorId);
}
