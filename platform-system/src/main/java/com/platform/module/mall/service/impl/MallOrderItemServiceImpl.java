package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.mall.entity.MallOrderItem;
import com.platform.module.mall.mapper.MallOrderItemMapper;
import com.platform.module.mall.service.MallOrderItemService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 订单明细Service实现类
 */
@Slf4j
@Service
public class MallOrderItemServiceImpl extends ServiceImpl<MallOrderItemMapper, MallOrderItem> implements MallOrderItemService {
    
    @Override
    public List<MallOrderItem> listByOrderNo(String orderNo) {
        LambdaQueryWrapper<MallOrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallOrderItem::getOrderNo, orderNo)
               .orderByAsc(MallOrderItem::getId);
        
        return this.list(wrapper);
    }
}
