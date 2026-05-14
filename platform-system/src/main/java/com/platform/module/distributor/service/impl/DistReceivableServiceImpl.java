package com.platform.module.distributor.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.distributor.entity.DistAccountReceivable;
import com.platform.module.distributor.entity.DistPaymentRecord;
import com.platform.module.distributor.mapper.DistAccountReceivableMapper;
import com.platform.module.distributor.mapper.DistPaymentRecordMapper;
import com.platform.module.distributor.service.IDistReceivableService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DistReceivableServiceImpl implements IDistReceivableService {

    private final DistAccountReceivableMapper receivableMapper;
    private final DistPaymentRecordMapper paymentRecordMapper;

    @Override
    public IPage<DistAccountReceivable> page(int pageNum, int pageSize,
                                             Long distributorId, Integer status,
                                             String startDate, String endDate) {
        LambdaQueryWrapper<DistAccountReceivable> wrapper = new LambdaQueryWrapper<DistAccountReceivable>()
                .eq(distributorId != null, DistAccountReceivable::getDistributorId, distributorId)
                .eq(status != null, DistAccountReceivable::getStatus, status)
                .ge(StringUtils.hasText(startDate), DistAccountReceivable::getDueDate, startDate)
                .le(StringUtils.hasText(endDate), DistAccountReceivable::getDueDate, endDate)
                .orderByAsc(DistAccountReceivable::getDueDate);
        return receivableMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public List<DistAccountReceivable> listOverdue() {
        return receivableMapper.selectList(
                new LambdaQueryWrapper<DistAccountReceivable>()
                        .eq(DistAccountReceivable::getStatus, 4)
                        .orderByAsc(DistAccountReceivable::getDueDate));
    }

    @Override
    @Transactional
    public void recordPayment(DistPaymentRecord payment, List<Long> receivableIds) {
        // 生成收款单号
        String paymentNo = "PAY" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%03d", (int) (Math.random() * 1000));
        payment.setPaymentNo(paymentNo);
        if (payment.getPaymentDate() == null) {
            payment.setPaymentDate(LocalDate.now());
        }
        // 保存应收ID字符串
        if (receivableIds != null && !receivableIds.isEmpty()) {
            payment.setReceivableIds(receivableIds.stream()
                    .map(String::valueOf).collect(Collectors.joining(",")));
        }
        paymentRecordMapper.insert(payment);

        // 核销应收账款
        if (receivableIds != null && !receivableIds.isEmpty()) {
            BigDecimal remaining = payment.getPaymentAmount();
            for (Long receivableId : receivableIds) {
                if (remaining.compareTo(BigDecimal.ZERO) <= 0) break;
                DistAccountReceivable ar = receivableMapper.selectById(receivableId);
                if (ar == null || ar.getStatus() == 3) continue;

                BigDecimal toApply = remaining.min(ar.getRemainAmount());
                BigDecimal newReceived = ar.getReceivedAmount().add(toApply);
                BigDecimal newRemain = ar.getReceivableAmount().subtract(newReceived);

                DistAccountReceivable update = new DistAccountReceivable();
                update.setId(receivableId);
                update.setReceivedAmount(newReceived);
                update.setRemainAmount(newRemain.max(BigDecimal.ZERO));
                if (newRemain.compareTo(BigDecimal.ZERO) <= 0) {
                    update.setStatus(3); // 已收款
                } else {
                    update.setStatus(2); // 部分收款
                }
                receivableMapper.updateById(update);
                remaining = remaining.subtract(toApply);
            }
        }
    }

    @Override
    public Map<String, Object> statement(Long distributorId, String yearMonth) {
        // yearMonth 格式: 2026-04
        String startDate = yearMonth + "-01";
        String endDate;
        try {
            LocalDate start = LocalDate.parse(startDate);
            endDate = start.withDayOfMonth(start.lengthOfMonth()).toString();
        } catch (Exception e) {
            endDate = yearMonth + "-31";
        }

        List<DistAccountReceivable> list = receivableMapper.selectList(
                new LambdaQueryWrapper<DistAccountReceivable>()
                        .eq(DistAccountReceivable::getDistributorId, distributorId)
                        .ge(DistAccountReceivable::getReceivableDate, startDate)
                        .le(DistAccountReceivable::getReceivableDate, endDate)
                        .orderByAsc(DistAccountReceivable::getReceivableDate));

        BigDecimal totalReceivable = list.stream()
                .map(DistAccountReceivable::getReceivableAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalReceived = list.stream()
                .map(DistAccountReceivable::getReceivedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalRemain = totalReceivable.subtract(totalReceived);

        Map<String, Object> result = new HashMap<>();
        result.put("distributorId", distributorId);
        result.put("yearMonth", yearMonth);
        result.put("totalReceivable", totalReceivable);
        result.put("totalReceived", totalReceived);
        result.put("totalRemain", totalRemain);
        result.put("recordCount", list.size());
        result.put("records", list);
        return result;
    }

    @Override
    @Transactional
    public void refreshOverdueStatus() {
        // 将已到期但未全款的应收账款标记为逾期
        List<DistAccountReceivable> list = receivableMapper.selectList(
                new LambdaQueryWrapper<DistAccountReceivable>()
                        .in(DistAccountReceivable::getStatus, 1, 2)
                        .lt(DistAccountReceivable::getDueDate, LocalDate.now()));
        for (DistAccountReceivable ar : list) {
            DistAccountReceivable update = new DistAccountReceivable();
            update.setId(ar.getId());
            update.setStatus(4);
            receivableMapper.updateById(update);
        }
        log.info("Refreshed overdue status: {} records updated", list.size());
    }
}
