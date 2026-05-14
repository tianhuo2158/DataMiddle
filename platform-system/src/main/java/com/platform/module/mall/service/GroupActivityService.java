package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.mall.entity.GroupActivity;
import com.platform.module.mall.entity.GroupOrder;

import java.util.List;
import java.util.Map;

public interface GroupActivityService extends IService<GroupActivity> {

    /** 查询进行中的拼团活动 */
    List<GroupActivity> getActiveGroups();

    /** 开团（创建一个拼团单） */
    GroupOrder openGroup(Long groupActivityId, Long userId, String orderNo, java.math.BigDecimal payAmount);

    /** 参团 */
    GroupOrder joinGroup(String groupNo, Long userId, String orderNo, java.math.BigDecimal payAmount);

    /** 查询拼团详情（含成员列表） */
    Map<String, Object> getGroupDetail(String groupNo);

    /** 查询我的拼团 */
    List<GroupOrder> myGroupOrders(Long userId);
}
