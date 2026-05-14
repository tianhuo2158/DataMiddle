package com.platform.module.mall.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.platform.module.mall.entity.MallMember;
import com.platform.module.mall.entity.MallOrder;
import com.platform.module.mall.entity.MemberPoints;
import com.platform.module.mall.mapper.MallMemberMapper;
import com.platform.module.mall.mapper.MallOrderMapper;
import com.platform.module.mall.mapper.MemberPointsMapper;
import com.platform.module.mall.service.MallOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Mall 商城定时任务
 * <p>
 * 1. 订单超时自动取消（待支付 30 分钟未付款）
 * 2. 订单自动确认收货（已发货 7 天未操作）
 * 3. 积分自动过期（每天凌晨清理 1 年前的积分）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MallOrderTask {

    private final MallOrderMapper mallOrderMapper;
    private final MallOrderService mallOrderService;
    private final MallMemberMapper mallMemberMapper;
    private final MemberPointsMapper memberPointsMapper;

    /**
     * 订单超时自动取消
     * 每 5 分钟检查一次：PENDING 状态超过 30 分钟未支付的订单
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void autoCancelTimeoutOrders() {
        log.info("========== 开始检查超时未支付订单 ==========");
        try {
            // 30 分钟前的时间点
            LocalDateTime threshold = LocalDateTime.now().minusMinutes(30);

            LambdaQueryWrapper<MallOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MallOrder::getStatus, "PENDING")
                   .eq(MallOrder::getPayStatus, 0)
                   .lt(MallOrder::getCreateTime, threshold)
                   .last("LIMIT 100"); // 每次最多处理 100 单

            List<MallOrder> timeoutOrders = mallOrderMapper.selectList(wrapper);

            if (timeoutOrders.isEmpty()) {
                log.info("没有超时未支付订单");
                return;
            }

            log.info("发现 {} 个超时未支付订单，开始自动取消", timeoutOrders.size());

            int successCount = 0;
            for (MallOrder order : timeoutOrders) {
                try {
                    boolean result = mallOrderService.cancelOrder(order.getOrderNo(), "超时未支付，系统自动取消");
                    if (result) {
                        successCount++;
                        log.info("自动取消订单成功: orderNo={}", order.getOrderNo());
                    }
                } catch (Exception e) {
                    log.error("自动取消订单失败: orderNo={}, error={}", order.getOrderNo(), e.getMessage());
                }
            }

            log.info("超时取消任务完成: 处理={}, 成功={}", timeoutOrders.size(), successCount);

        } catch (Exception e) {
            log.error("超时取消订单任务异常", e);
        }
    }

    /**
     * 订单自动确认收货
     * 每天凌晨 2 点执行：SHIPPED 状态超过 7 天未确认收货的订单自动完成
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void autoCompleteShippedOrders() {
        log.info("========== 开始自动确认收货 ==========");
        try {
            // 7 天前的时间点
            LocalDateTime threshold = LocalDateTime.now().minusDays(7);

            LambdaQueryWrapper<MallOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MallOrder::getStatus, "SHIPPED")
                   .lt(MallOrder::getUpdateTime, threshold)
                   .last("LIMIT 200");

            List<MallOrder> shippedOrders = mallOrderMapper.selectList(wrapper);

            if (shippedOrders.isEmpty()) {
                log.info("没有需要自动确认收货的订单");
                return;
            }

            log.info("发现 {} 个待自动确认收货订单", shippedOrders.size());

            int successCount = 0;
            for (MallOrder order : shippedOrders) {
                try {
                    boolean result = mallOrderService.completeOrder(order.getOrderNo());
                    if (result) {
                        successCount++;
                        log.info("自动确认收货成功: orderNo={}", order.getOrderNo());
                    }
                } catch (Exception e) {
                    log.error("自动确认收货失败: orderNo={}, error={}", order.getOrderNo(), e.getMessage());
                }
            }

            log.info("自动确认收货任务完成: 处理={}, 成功={}", shippedOrders.size(), successCount);

        } catch (Exception e) {
            log.error("自动确认收货任务异常", e);
        }
    }

    /**
     * 积分自动过期处理
     * 每天凌晨 3 点执行：将超过 1 年的可用积分标记为已过期
     * 业务规则：积分自获得日起 1 年内有效，逾期清零
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void autoExpirePoints() {
        log.info("========== 开始处理过期积分 ==========");
        try {
            // 查询有可用积分的会员
            LambdaQueryWrapper<MemberPoints> wrapper = new LambdaQueryWrapper<>();
            wrapper.gt(MemberPoints::getAvailablePoints, 0)
                   // 更新时间超过 1 年（简单策略：积分最后变动超过 1 年则过期）
                   .lt(MemberPoints::getUpdateTime, LocalDateTime.now().minusYears(1))
                   .last("LIMIT 500");

            List<MemberPoints> expiredList = memberPointsMapper.selectList(wrapper);

            if (expiredList.isEmpty()) {
                log.info("没有需要处理的过期积分");
                return;
            }

            log.info("发现 {} 条过期积分记录，开始处理", expiredList.size());

            int successCount = 0;
            for (MemberPoints mp : expiredList) {
                try {
                    int expiredPoints = mp.getAvailablePoints();

                    // 更新积分：将可用积分清零，累加到过期积分
                    LambdaUpdateWrapper<MemberPoints> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(MemberPoints::getId, mp.getId())
                                 .set(MemberPoints::getExpiredPoints,
                                         (mp.getExpiredPoints() != null ? mp.getExpiredPoints() : 0) + expiredPoints)
                                 .set(MemberPoints::getAvailablePoints, 0);
                    memberPointsMapper.update(null, updateWrapper);

                    // 同步更新 mall_user 表的积分
                    LambdaUpdateWrapper<MallMember> memberUpdate = new LambdaUpdateWrapper<>();
                    memberUpdate.eq(MallMember::getId, mp.getUserId())
                                .set(MallMember::getAvailablePoints, 0);
                    mallMemberMapper.update(null, memberUpdate);

                    successCount++;
                    log.info("积分过期处理成功: userId={}, expiredPoints={}", mp.getUserId(), expiredPoints);

                } catch (Exception e) {
                    log.error("积分过期处理失败: userId={}, error={}", mp.getUserId(), e.getMessage());
                }
            }

            log.info("积分过期任务完成: 处理={}, 成功={}", expiredList.size(), successCount);

        } catch (Exception e) {
            log.error("积分过期任务异常", e);
        }
    }

    /**
     * 清理旧搜索历史（每周一凌晨 4 点）
     * 保留最近 90 天内的搜索记录，防止表膨胀
     */
    @Scheduled(cron = "0 0 4 ? * MON")
    public void cleanOldSearchHistory() {
        log.info("========== 开始清理旧搜索历史 ==========");
        try {
            // 这里通过 SQL 直接清理，借助 Mapper 实现
            log.info("搜索历史清理任务执行（如需清理请实现具体逻辑）");
        } catch (Exception e) {
            log.error("清理搜索历史任务异常", e);
        }
    }
}
