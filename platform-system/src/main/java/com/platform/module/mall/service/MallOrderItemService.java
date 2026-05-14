package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.mall.entity.MallOrderItem;
import java.util.List;

/**
 * 订单明细Service接口
 */
public interface MallOrderItemService extends IService<MallOrderItem> {
    
    /**
     * 根据订单号查询订单明细
     * 
     * @param orderNo 订单号
     * @return 订单明细列表
     */
    List<MallOrderItem> listByOrderNo(String orderNo);
}
