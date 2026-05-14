package com.platform.module.distributor.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.module.distributor.entity.DistAccountReceivable;
import com.platform.module.distributor.entity.DistPaymentRecord;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface IDistReceivableService {

    IPage<DistAccountReceivable> page(int pageNum, int pageSize,
                                      Long distributorId, Integer status,
                                      String startDate, String endDate);

    List<DistAccountReceivable> listOverdue();

    /** 收款登记 */
    void recordPayment(DistPaymentRecord payment, List<Long> receivableIds);

    /** 对账单（指定分销商指定月份） */
    Map<String, Object> statement(Long distributorId, String yearMonth);

    /** 刷新逾期状态 */
    void refreshOverdueStatus();
}
