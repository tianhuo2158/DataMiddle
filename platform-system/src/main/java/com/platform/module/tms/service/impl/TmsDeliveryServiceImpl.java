package com.platform.module.tms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.oms.entity.OmsOrder;
import com.platform.module.oms.mapper.OmsOrderMapper;
import com.platform.module.tms.entity.TmsDeliveryOrder;
import com.platform.module.tms.entity.TmsTrace;
import com.platform.module.tms.mapper.TmsDeliveryOrderMapper;
import com.platform.module.tms.mapper.TmsTraceMapper;
import com.platform.module.tms.service.ITmsDeliveryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * TMS配送服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TmsDeliveryServiceImpl implements ITmsDeliveryService {

    private final TmsDeliveryOrderMapper deliveryOrderMapper;
    private final TmsTraceMapper traceMapper;
    private final OmsOrderMapper omsOrderMapper;

    @Override
    public Page<TmsDeliveryOrder> pageQuery(Page<TmsDeliveryOrder> page, String omsOrderNo,
                                            String waybillNo, String carrierCode,
                                            Integer status, String sourcePlatform) {
        LambdaQueryWrapper<TmsDeliveryOrder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(omsOrderNo)) {
            wrapper.like(TmsDeliveryOrder::getOmsOrderNo, omsOrderNo);
        }
        if (StringUtils.hasText(waybillNo)) {
            wrapper.like(TmsDeliveryOrder::getWaybillNo, waybillNo);
        }
        if (StringUtils.hasText(carrierCode)) {
            wrapper.eq(TmsDeliveryOrder::getCarrierCode, carrierCode);
        }
        if (status != null) {
            wrapper.eq(TmsDeliveryOrder::getStatus, status);
        }
        if (StringUtils.hasText(sourcePlatform)) {
            wrapper.eq(TmsDeliveryOrder::getSourcePlatform, sourcePlatform);
        }
        wrapper.orderByDesc(TmsDeliveryOrder::getCreateTime);
        return deliveryOrderMapper.selectPage(page, wrapper);
    }

    @Override
    public TmsDeliveryOrder getById(Long id) {
        return deliveryOrderMapper.selectById(id);
    }

    @Override
    public TmsDeliveryOrder getByDeliveryNo(String deliveryNo) {
        LambdaQueryWrapper<TmsDeliveryOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TmsDeliveryOrder::getDeliveryNo, deliveryNo);
        return deliveryOrderMapper.selectOne(wrapper);
    }

    @Override
    public TmsDeliveryOrder getByWaybillNo(String waybillNo) {
        LambdaQueryWrapper<TmsDeliveryOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TmsDeliveryOrder::getWaybillNo, waybillNo);
        return deliveryOrderMapper.selectOne(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDeliveryOrder(TmsDeliveryOrder order) {
        // 生成配送单号
        if (!StringUtils.hasText(order.getDeliveryNo())) {
            order.setDeliveryNo(generateDeliveryNo());
        }
        // 默认状态
        if (order.getStatus() == null) {
            order.setStatus(0); // 待揽收
        }
        deliveryOrderMapper.insert(order);

        // 自动添加创建轨迹
        TmsTrace trace = new TmsTrace();
        trace.setDeliveryOrderId(order.getId());
        trace.setWaybillNo(order.getWaybillNo());
        trace.setTraceStatus("CREATED");
        trace.setTraceDesc("配送单已创建，等待揽收");
        trace.setTraceTime(LocalDateTime.now());
        traceMapper.insert(trace);

        log.info("TMS delivery order created: {}", order.getDeliveryNo());
        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status, String remark) {
        TmsDeliveryOrder order = deliveryOrderMapper.selectById(id);
        if (order == null) {
            throw new IllegalArgumentException("配送单不存在: " + id);
        }
        order.setStatus(status);
        order.setRemark(remark);

        String[] statusNames = {"待揽收", "已揽收", "运输中", "派送中", "已签收", "异常", "已取消"};
        String statusName = (status >= 0 && status < statusNames.length) ? statusNames[status] : "未知";

        // 更新时间
        if (status == 1) {
            // 已揽收
        } else if (status == 4) {
            order.setActualDeliveryTime(LocalDateTime.now());
        }
        deliveryOrderMapper.updateById(order);

        // 添加状态变更轨迹
        TmsTrace trace = new TmsTrace();
        trace.setDeliveryOrderId(id);
        trace.setWaybillNo(order.getWaybillNo());
        trace.setTraceStatus(getTraceStatus(status));
        trace.setTraceDesc("状态更新为：" + statusName + (StringUtils.hasText(remark) ? "，备注：" + remark : ""));
        trace.setTraceTime(LocalDateTime.now());
        traceMapper.insert(trace);

        log.info("TMS delivery order {} status updated to {}", order.getDeliveryNo(), status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addTrace(TmsTrace trace) {
        if (trace.getTraceTime() == null) {
            trace.setTraceTime(LocalDateTime.now());
        }
        traceMapper.insert(trace);
    }

    @Override
    public List<TmsTrace> getTraces(Long deliveryOrderId) {
        LambdaQueryWrapper<TmsTrace> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TmsTrace::getDeliveryOrderId, deliveryOrderId);
        wrapper.orderByAsc(TmsTrace::getTraceTime);
        return traceMapper.selectList(wrapper);
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new LinkedHashMap<>();

        // 各状态数量
        List<Map<String, Object>> statusCounts = deliveryOrderMapper.countByStatus();
        Map<String, Long> statusMap = new HashMap<>();
        long totalCount = 0;
        for (Map<String, Object> row : statusCounts) {
            String status = String.valueOf(row.get("status"));
            Long cnt = ((Number) row.get("cnt")).longValue();
            statusMap.put(status, cnt);
            totalCount += cnt;
        }

        stats.put("totalCount", totalCount);
        stats.put("pendingCount", statusMap.getOrDefault("0", 0L));
        stats.put("collectedCount", statusMap.getOrDefault("1", 0L));
        stats.put("inTransitCount", statusMap.getOrDefault("2", 0L));
        stats.put("deliveringCount", statusMap.getOrDefault("3", 0L));
        stats.put("deliveredCount", statusMap.getOrDefault("4", 0L));
        stats.put("exceptionCount", statusMap.getOrDefault("5", 0L));

        // 在途数量
        Long inTransit = deliveryOrderMapper.countInTransit();
        stats.put("inTransitTotal", inTransit != null ? inTransit : 0L);

        // Top5物流公司
        stats.put("topCarriers", deliveryOrderMapper.topCarriers());

        // 来源平台分布
        stats.put("platformDistribution", deliveryOrderMapper.countByPlatform());

        // 日订单趋势
        stats.put("dailyTrend", deliveryOrderMapper.dailyOrderTrend());

        return stats;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> syncTrace(Long id) {
        TmsDeliveryOrder order = deliveryOrderMapper.selectById(id);
        if (order == null) {
            throw new IllegalArgumentException("配送单不存在: " + id);
        }
        if (!StringUtils.hasText(order.getWaybillNo())) {
            throw new IllegalArgumentException("运单号为空，无法查询轨迹");
        }

        // TODO: 集成第三方物流查询（如快递100/快递鸟）
        // String apiUrl = "https://poll.kuaidi100.com/poll/query.do";
        // Map<String, String> params = new HashMap<>();
        // params.put("com", order.getCarrierCode().toLowerCase());
        // params.put("num", order.getWaybillNo());
        // String result = httpPost(apiUrl, params);
        // List<TraceInfo> traces = parseTraceResult(result);

        // Mock轨迹同步
        List<TmsTrace> mockTraces = generateMockTraces(order);
        for (TmsTrace trace : mockTraces) {
            // 检查是否已存在
            LambdaQueryWrapper<TmsTrace> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(TmsTrace::getDeliveryOrderId, id);
            wrapper.eq(TmsTrace::getTraceStatus, trace.getTraceStatus());
            wrapper.eq(TmsTrace::getTraceTime, trace.getTraceTime());
            if (traceMapper.selectCount(wrapper) == 0) {
                traceMapper.insert(trace);
            }
        }

        return Map.of(
                "deliveryNo", order.getDeliveryNo(),
                "waybillNo", order.getWaybillNo(),
                "syncCount", mockTraces.size(),
                "syncTime", LocalDateTime.now().toString()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchCreateFromOms(List<String> omsOrderNos) {
        int created = 0;
        for (String omsOrderNo : omsOrderNos) {
            try {
                // 查询OMS订单
                LambdaQueryWrapper<OmsOrder> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(OmsOrder::getOmsOrderNo, omsOrderNo);
                OmsOrder omsOrder = omsOrderMapper.selectOne(wrapper);
                if (omsOrder == null) {
                    log.warn("OMS order not found: {}", omsOrderNo);
                    continue;
                }

                // 检查是否已创建配送单
                LambdaQueryWrapper<TmsDeliveryOrder> dWrapper = new LambdaQueryWrapper<>();
                dWrapper.eq(TmsDeliveryOrder::getOmsOrderNo, omsOrderNo);
                if (deliveryOrderMapper.selectCount(dWrapper) > 0) {
                    log.debug("TMS delivery order already exists for: {}", omsOrderNo);
                    continue;
                }

                // 创建配送单
                TmsDeliveryOrder delivery = new TmsDeliveryOrder();
                delivery.setOmsOrderNo(omsOrderNo);
                delivery.setSourcePlatform(omsOrder.getPlatformType());
                delivery.setCarrierCode("SF"); // 默认顺丰，实际应根据路由规则确定
                delivery.setCarrierName("顺丰速运");
                delivery.setReceiverName(omsOrder.getReceiverName());
                delivery.setReceiverPhone(omsOrder.getReceiverPhone());
                delivery.setReceiverProvince(omsOrder.getReceiverProvince());
                delivery.setReceiverCity(omsOrder.getReceiverCity());
                delivery.setReceiverDistrict(omsOrder.getReceiverDistrict());
                delivery.setReceiverAddress(omsOrder.getReceiverAddress());
                delivery.setGoodsValue(omsOrder.getPayAmount());
                delivery.setFreight(BigDecimal.ZERO);
                delivery.setStatus(0);

                createDeliveryOrder(delivery);
                created++;
            } catch (Exception e) {
                log.error("Failed to create TMS delivery for OMS order: {}", omsOrderNo, e);
            }
        }
        return created;
    }

    // ==================== 私有方法 ====================

    private String generateDeliveryNo() {
        return "TMS" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%03d", (int) (Math.random() * 1000));
    }

    private String getTraceStatus(Integer status) {
        Map<Integer, String> map = Map.of(
                0, "PENDING", 1, "COLLECTED", 2, "IN_TRANSIT",
                3, "OUT_FOR_DELIVERY", 4, "DELIVERED", 5, "EXCEPTION", 6, "CANCELLED"
        );
        return map.getOrDefault(status, "UNKNOWN");
    }

    private List<TmsTrace> generateMockTraces(TmsDeliveryOrder order) {
        List<TmsTrace> traces = new ArrayList<>();
        String[] statuses = {"COLLECTED", "IN_TRANSIT", "ARRIVED", "OUT_FOR_DELIVERY"};
        String[] descs = {
                "快件已由" + order.getSenderCity() + "揽收",
                "快件已离开" + order.getSenderCity() + "，正在运往目的地",
                "快件已到达" + order.getReceiverCity() + "转运中心",
                "快件正在派送中，请保持电话畅通"
        };

        for (int i = 0; i < statuses.length; i++) {
            TmsTrace trace = new TmsTrace();
            trace.setDeliveryOrderId(order.getId());
            trace.setWaybillNo(order.getWaybillNo());
            trace.setTraceStatus(statuses[i]);
            trace.setTraceDesc(descs[i]);
            trace.setTraceLocation(i < 2 ? order.getSenderCity() : order.getReceiverCity());
            trace.setOperator(order.getCarrierName());
            trace.setTraceTime(LocalDateTime.now().minusHours((statuses.length - i) * 6L));
            traces.add(trace);
        }
        return traces;
    }
}
