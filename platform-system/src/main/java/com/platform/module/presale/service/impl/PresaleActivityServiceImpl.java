package com.platform.module.presale.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.presale.entity.PresaleActivity;
import com.platform.module.presale.entity.PresaleOrder;
import com.platform.module.presale.entity.VirtualWarehouseQuota;
import com.platform.module.presale.mapper.PresaleActivityMapper;
import com.platform.module.presale.mapper.PresaleOrderMapper;
import com.platform.module.presale.mapper.VirtualWarehouseQuotaMapper;
import com.platform.module.presale.service.PresaleActivityService;
import com.platform.module.presale.service.VirtualQuotaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service("presaleActivityServiceImpl")
public class PresaleActivityServiceImpl implements PresaleActivityService {

    @Autowired
    private PresaleActivityMapper activityMapper;
    @Autowired
    private PresaleOrderMapper orderMapper;
    @Autowired
    private VirtualQuotaService virtualQuotaService;
    @Autowired
    private VirtualWarehouseQuotaMapper quotaMapper;

    private String generateActivityNo() {
        return "PS" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }

    @Override
    @Transactional
    public PresaleActivity createActivity(PresaleActivity activity) {
        if (activity.getActivityNo() == null || activity.getActivityNo().isBlank()) {
            activity.setActivityNo(generateActivityNo());
        }
        if (activity.getStatus() == null) activity.setStatus("DRAFT");
        if (activity.getCurrentPresaleQty() == null) activity.setCurrentPresaleQty(0);
        activityMapper.insert(activity);
        log.info("创建预售活动: {}", activity.getActivityNo());
        return activity;
    }

    @Override
    @Transactional
    public void updateActivity(PresaleActivity activity) {
        PresaleActivity existing = activityMapper.selectById(activity.getId());
        if (existing == null) throw new RuntimeException("活动不存在");
        if ("CLOSED".equals(existing.getStatus()) || "CANCELLED".equals(existing.getStatus())) {
            throw new RuntimeException("已关闭/取消的活动不能修改");
        }
        activityMapper.updateById(activity);
    }

    @Override
    @Transactional
    public void activateActivity(Long activityId) {
        PresaleActivity activity = activityMapper.selectById(activityId);
        if (activity == null) throw new RuntimeException("活动不存在: " + activityId);
        if (!"DRAFT".equals(activity.getStatus())) {
            throw new RuntimeException("只有草稿状态的活动才能激活");
        }
        activity.setStatus("ACTIVE");
        activityMapper.updateById(activity);
        log.info("激活预售活动: {}", activity.getActivityNo());

        // 激活时自动将DB配额同步到Redis，避免首次下单因Redis缺失而降级
        List<VirtualWarehouseQuota> quotas = quotaMapper.selectList(
                new LambdaQueryWrapper<VirtualWarehouseQuota>()
                        .eq(VirtualWarehouseQuota::getActivityId, activityId)
                        .eq(VirtualWarehouseQuota::getIsDeleted, 0));
        if (quotas.isEmpty()) {
            log.warn("活动 {} 激活时未找到虚拟仓配额记录，Redis配额未初始化，请通过管理后台添加配额", activityId);
        } else {
            for (VirtualWarehouseQuota q : quotas) {
                try {
                    virtualQuotaService.initQuota(q.getWarehouseId(), q.getProductId(),
                            activityId, q.getTotalQuota() != null ? q.getTotalQuota() : 0);
                    log.info("初始化Redis配额成功: warehouseId={}, productId={}, totalQty={}",
                            q.getWarehouseId(), q.getProductId(), q.getTotalQuota());
                } catch (Exception e) {
                    log.error("初始化Redis配额失败: warehouseId={}, productId={}, error={}",
                            q.getWarehouseId(), q.getProductId(), e.getMessage());
                }
            }
            log.info("预售活动 {} 激活完成，共初始化 {} 条Redis配额", activity.getActivityNo(), quotas.size());
        }
    }

    @Override
    @Transactional
    public void closeActivity(Long activityId, String reason) {
        PresaleActivity activity = activityMapper.selectById(activityId);
        if (activity == null) throw new RuntimeException("活动不存在");
        activity.setStatus("CLOSED");
        activityMapper.updateById(activity);
        log.info("关闭预售活动: {}, 原因: {}", activity.getActivityNo(), reason);
    }

    @Override
    @Transactional
    public void advanceToBalancePhase(Long activityId) {
        PresaleActivity activity = activityMapper.selectById(activityId);
        if (activity == null) throw new RuntimeException("活动不存在");
        if (!"DEPOSIT_END".equals(activity.getStatus()) && !"ACTIVE".equals(activity.getStatus())) {
            throw new RuntimeException("当前状态不能进入尾款期");
        }
        activity.setStatus("BALANCE");
        activityMapper.updateById(activity);
        log.info("预售活动进入尾款期: {}", activity.getActivityNo());
    }

    @Override
    public IPage<PresaleActivity> page(Page<PresaleActivity> page, String status, String festivalTag, String keyword) {
        LambdaQueryWrapper<PresaleActivity> wrapper = new LambdaQueryWrapper<>();
        // Support comma-separated multi-status filter, e.g. "ACTIVE,BALANCE,SHIPPING"
        if (status != null && !status.isBlank()) {
            List<String> statusList = Arrays.asList(status.split(","));
            if (statusList.size() == 1) {
                wrapper.eq(PresaleActivity::getStatus, statusList.get(0).trim());
            } else {
                wrapper.in(PresaleActivity::getStatus, statusList.stream().map(String::trim).toList());
            }
        }
        wrapper.eq(festivalTag != null && !festivalTag.isBlank(), PresaleActivity::getFestivalTag, festivalTag)
               .and(keyword != null && !keyword.isBlank(), w -> w
                       .like(PresaleActivity::getActivityName, keyword)
                       .or().like(PresaleActivity::getActivityNo, keyword))
               .orderByDesc(PresaleActivity::getCreateTime);
        return activityMapper.selectPage(page, wrapper);
    }

    @Override
    public PresaleActivity getDetail(Long activityId) {
        return activityMapper.selectById(activityId);
    }

    @Override
    public List<PresaleActivity> listByFestivalTag(String festivalTag) {
        return activityMapper.selectList(new LambdaQueryWrapper<PresaleActivity>()
                .eq(PresaleActivity::getFestivalTag, festivalTag)
                .in(PresaleActivity::getStatus, "ACTIVE", "BALANCE", "DEPOSIT_END")
                .orderByDesc(PresaleActivity::getCreateTime));
    }

    @Override
    public Map<String, Object> getActivityStats(Long activityId) {
        PresaleActivity activity = activityMapper.selectById(activityId);
        if (activity == null) throw new RuntimeException("活动不存在");

        // 统计订单数据
        LambdaQueryWrapper<PresaleOrder> orderWrapper = new LambdaQueryWrapper<PresaleOrder>()
                .eq(PresaleOrder::getPresaleActivityId, activityId)
                .ne(PresaleOrder::getStatus, "TIMEOUT_CANCELLED")
                .ne(PresaleOrder::getStatus, "USER_CANCELLED");

        Long totalOrders = orderMapper.selectCount(orderWrapper);
        List<PresaleOrder> orders = orderMapper.selectList(orderWrapper);

        BigDecimal totalDeposit = orders.stream()
                .map(o -> o.getDepositAmount() != null ? o.getDepositAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalSales = orders.stream()
                .filter(o -> "BALANCE_PAID".equals(o.getStatus()) || "SHIPPED".equals(o.getStatus()))
                .map(o -> o.getTotalAmount() != null ? o.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int soldQty = orders.stream().mapToInt(o -> o.getQuantity() != null ? o.getQuantity() : 0).sum();
        int remaining = activity.getTotalPresaleQty() - soldQty;
        double sellRate = activity.getTotalPresaleQty() > 0
                ? (double) soldQty / activity.getTotalPresaleQty() * 100 : 0;

        Map<String, Object> stats = new HashMap<>();
        stats.put("activityNo", activity.getActivityNo());
        stats.put("activityName", activity.getActivityName());
        stats.put("status", activity.getStatus());
        stats.put("totalQuota", activity.getTotalPresaleQty());
        stats.put("soldQty", soldQty);
        stats.put("remainingQty", Math.max(0, remaining));
        stats.put("sellRate", Math.round(sellRate * 100.0) / 100.0);
        stats.put("totalOrders", totalOrders != null ? totalOrders.intValue() : 0);
        stats.put("totalDepositAmount", totalDeposit);
        stats.put("totalSalesAmount", totalSales);
        return stats;
    }
}
