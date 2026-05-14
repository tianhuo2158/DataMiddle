package com.platform.module.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.finance.dto.TransactionFlowQueryDTO;
import com.platform.module.finance.entity.TransactionFlow;
import com.platform.module.finance.mapper.TransactionFlowMapper;
import com.platform.module.finance.service.TransactionFlowService;
import com.platform.module.finance.vo.TransactionFlowVO;
import com.platform.module.finance.vo.TransactionSummaryVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 统一交易流水服务实现类
 *
 * @author platform
 * @since 2026-03-27
 */
@Slf4j
@Service
public class TransactionFlowServiceImpl extends ServiceImpl<TransactionFlowMapper, TransactionFlow>
        implements TransactionFlowService {

    @Autowired
    private TransactionFlowMapper transactionFlowMapper;

    @Override
    public IPage<TransactionFlowVO> pageQuery(TransactionFlowQueryDTO dto) {
        Page<TransactionFlowVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        return transactionFlowMapper.selectFlowPage(page, dto);
    }

    @Override
    public TransactionSummaryVO getSummaryStats() {
        TransactionSummaryVO vo = new TransactionSummaryVO();
        try {
            Map<String, Object> stats = transactionFlowMapper.selectSummaryStats();
            if (stats != null) {
                vo.setTodayAmount(toBigDecimal(stats.get("today_amount")));
                vo.setTodayCount(toInt(stats.get("today_count")));
                vo.setMonthAmount(toBigDecimal(stats.get("month_amount")));
                vo.setMonthCount(toInt(stats.get("month_count")));
                vo.setPendingAmount(toBigDecimal(stats.get("pending_amount")));
                vo.setPendingCount(toInt(stats.get("pending_count")));
                vo.setRefundedAmount(toBigDecimal(stats.get("refunded_amount")));
                vo.setRefundedCount(toInt(stats.get("refunded_count")));
            }
            // 渠道分布（当月）
            String monthStart = java.time.LocalDate.now().withDayOfMonth(1) + " 00:00:00";
            String monthEnd = java.time.LocalDate.now().plusDays(1) + " 00:00:00";
            vo.setChannelDistribution(transactionFlowMapper.selectChannelDistribution(monthStart, monthEnd));
            vo.setSourceTypeDistribution(transactionFlowMapper.selectSourceTypeDistribution(monthStart, monthEnd));
            vo.setDailyTrend(transactionFlowMapper.selectDailyTrend(7));
        } catch (Exception e) {
            log.error("获取交易流水汇总统计失败", e);
            // 返回空数据，不抛异常
            vo.setTodayAmount(BigDecimal.ZERO);
            vo.setTodayCount(0);
            vo.setMonthAmount(BigDecimal.ZERO);
            vo.setMonthCount(0);
            vo.setPendingAmount(BigDecimal.ZERO);
            vo.setPendingCount(0);
            vo.setRefundedAmount(BigDecimal.ZERO);
            vo.setRefundedCount(0);
            vo.setChannelDistribution(new ArrayList<>());
            vo.setSourceTypeDistribution(new ArrayList<>());
            vo.setDailyTrend(new ArrayList<>());
        }
        return vo;
    }

    @Override
    public List<Map<String, Object>> getChannelDistribution(String startTime, String endTime) {
        return transactionFlowMapper.selectChannelDistribution(startTime, endTime);
    }

    @Override
    public List<Map<String, Object>> getSourceTypeDistribution(String startTime, String endTime) {
        return transactionFlowMapper.selectSourceTypeDistribution(startTime, endTime);
    }

    @Override
    public List<Map<String, Object>> getDailyTrend(int days) {
        return transactionFlowMapper.selectDailyTrend(days);
    }

    @Override
    public TransactionFlow getFlowDetail(Long id) {
        LambdaQueryWrapper<TransactionFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TransactionFlow::getId, id)
               .eq(TransactionFlow::getIsDeleted, 0);
        return transactionFlowMapper.selectOne(wrapper);
    }

    // ==================== 工具方法 ====================

    private BigDecimal toBigDecimal(Object val) {
        if (val == null) return BigDecimal.ZERO;
        if (val instanceof BigDecimal) return (BigDecimal) val;
        try {
            return new BigDecimal(val.toString());
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private int toInt(Object val) {
        if (val == null) return 0;
        if (val instanceof Long) return ((Long) val).intValue();
        if (val instanceof Integer) return (Integer) val;
        try {
            return Integer.parseInt(val.toString());
        } catch (Exception e) {
            return 0;
        }
    }
}
