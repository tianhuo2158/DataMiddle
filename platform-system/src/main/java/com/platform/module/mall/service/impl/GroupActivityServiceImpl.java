package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.mall.entity.GroupActivity;
import com.platform.module.mall.entity.GroupMember;
import com.platform.module.mall.entity.GroupOrder;
import com.platform.module.mall.mapper.GroupActivityMapper;
import com.platform.module.mall.mapper.GroupMemberMapper;
import com.platform.module.mall.mapper.GroupOrderMapper;
import com.platform.module.mall.service.GroupActivityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class GroupActivityServiceImpl extends ServiceImpl<GroupActivityMapper, GroupActivity>
        implements GroupActivityService {

    @Autowired
    private GroupOrderMapper groupOrderMapper;

    @Autowired
    private GroupMemberMapper groupMemberMapper;

    @Override
    public List<GroupActivity> getActiveGroups() {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<GroupActivity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupActivity::getStatus, "ACTIVE")
               .le(GroupActivity::getStartTime, now)
               .ge(GroupActivity::getEndTime, now);
        return list(wrapper);
    }

    @Override
    @Transactional
    public GroupOrder openGroup(Long groupActivityId, Long userId, String orderNo, BigDecimal payAmount) {
        GroupActivity activity = getById(groupActivityId);
        if (activity == null) {
            throw new RuntimeException("拼团活动不存在");
        }
        if (!"ACTIVE".equals(activity.getStatus())) {
            throw new RuntimeException("拼团活动未开启");
        }

        // 创建拼团单
        GroupOrder groupOrder = new GroupOrder();
        groupOrder.setGroupActivityId(groupActivityId);
        groupOrder.setGroupNo("GP" + System.currentTimeMillis());
        groupOrder.setOpenUserId(userId);
        groupOrder.setRequiredSize(activity.getGroupSize());
        groupOrder.setCurrentSize(1);
        groupOrder.setGroupPrice(payAmount);
        groupOrder.setStatus("FORMING");

        int validHours = activity.getValidHours() != null ? activity.getValidHours() : 24;
        groupOrder.setExpireTime(LocalDateTime.now().plusHours(validHours));
        groupOrderMapper.insert(groupOrder);

        // 创建团长记录
        GroupMember leader = new GroupMember();
        leader.setGroupOrderId(groupOrder.getId());
        leader.setGroupNo(groupOrder.getGroupNo());
        leader.setUserId(userId);
        leader.setOrderNo(orderNo);
        leader.setPayAmount(payAmount);
        leader.setIsLeader(1);
        leader.setPayStatus(1);
        leader.setPayTime(LocalDateTime.now());
        groupMemberMapper.insert(leader);

        // 更新活动开团数
        GroupActivity update = new GroupActivity();
        update.setId(groupActivityId);
        update.setGroupCount((activity.getGroupCount() != null ? activity.getGroupCount() : 0) + 1);
        updateById(update);

        return groupOrder;
    }

    @Override
    @Transactional
    public GroupOrder joinGroup(String groupNo, Long userId, String orderNo, BigDecimal payAmount) {
        LambdaQueryWrapper<GroupOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupOrder::getGroupNo, groupNo);
        GroupOrder groupOrder = groupOrderMapper.selectOne(wrapper);

        if (groupOrder == null) {
            throw new RuntimeException("拼团不存在：" + groupNo);
        }
        if (!"FORMING".equals(groupOrder.getStatus())) {
            throw new RuntimeException("该拼团已结束，无法参团");
        }
        if (LocalDateTime.now().isAfter(groupOrder.getExpireTime())) {
            throw new RuntimeException("拼团已过期");
        }

        // 检查是否已参团
        LambdaQueryWrapper<GroupMember> memberWrapper = new LambdaQueryWrapper<>();
        memberWrapper.eq(GroupMember::getGroupNo, groupNo)
                     .eq(GroupMember::getUserId, userId);
        Long count = groupMemberMapper.selectCount(memberWrapper);
        if (count != null && count > 0) {
            throw new RuntimeException("您已参加此拼团");
        }

        // 加入成员
        GroupMember member = new GroupMember();
        member.setGroupOrderId(groupOrder.getId());
        member.setGroupNo(groupNo);
        member.setUserId(userId);
        member.setOrderNo(orderNo);
        member.setPayAmount(payAmount);
        member.setIsLeader(0);
        member.setPayStatus(1);
        member.setPayTime(LocalDateTime.now());
        groupMemberMapper.insert(member);

        // 更新当前人数
        int newSize = groupOrder.getCurrentSize() + 1;
        GroupOrder update = new GroupOrder();
        update.setId(groupOrder.getId());
        update.setCurrentSize(newSize);

        // 判断是否成团
        if (newSize >= groupOrder.getRequiredSize()) {
            update.setStatus("SUCCESS");
            update.setSuccessTime(LocalDateTime.now());
            // 更新活动成团数
            GroupActivity activity = getById(groupOrder.getGroupActivityId());
            if (activity != null) {
                GroupActivity actUpdate = new GroupActivity();
                actUpdate.setId(activity.getId());
                actUpdate.setSuccessCount((activity.getSuccessCount() != null ? activity.getSuccessCount() : 0) + 1);
                updateById(actUpdate);
            }
            log.info("拼团成功：groupNo={}", groupNo);
        }
        groupOrderMapper.updateById(update);

        return groupOrderMapper.selectById(groupOrder.getId());
    }

    @Override
    public Map<String, Object> getGroupDetail(String groupNo) {
        LambdaQueryWrapper<GroupOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupOrder::getGroupNo, groupNo);
        GroupOrder groupOrder = groupOrderMapper.selectOne(wrapper);

        if (groupOrder == null) {
            throw new RuntimeException("拼团不存在");
        }

        LambdaQueryWrapper<GroupMember> memberWrapper = new LambdaQueryWrapper<>();
        memberWrapper.eq(GroupMember::getGroupNo, groupNo)
                     .orderByAsc(GroupMember::getCreateTime);
        List<GroupMember> members = groupMemberMapper.selectList(memberWrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("groupOrder", groupOrder);
        result.put("members", members);
        result.put("remainingSize", Math.max(0, groupOrder.getRequiredSize() - groupOrder.getCurrentSize()));
        return result;
    }

    @Override
    public List<GroupOrder> myGroupOrders(Long userId) {
        // 查询该用户参与的所有拼团
        LambdaQueryWrapper<GroupMember> memberWrapper = new LambdaQueryWrapper<>();
        memberWrapper.eq(GroupMember::getUserId, userId);
        List<GroupMember> myMembers = groupMemberMapper.selectList(memberWrapper);

        if (myMembers.isEmpty()) {
            return java.util.Collections.emptyList();
        }

        List<String> groupNos = myMembers.stream()
            .map(GroupMember::getGroupNo)
            .distinct()
            .collect(java.util.stream.Collectors.toList());

        LambdaQueryWrapper<GroupOrder> goWrapper = new LambdaQueryWrapper<>();
        goWrapper.in(GroupOrder::getGroupNo, groupNos)
                 .orderByDesc(GroupOrder::getCreateTime);
        return groupOrderMapper.selectList(goWrapper);
    }
}
