package com.platform.module.finance.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.finance.dto.TransactionFlowQueryDTO;
import com.platform.module.finance.entity.TransactionFlow;
import com.platform.module.finance.vo.TransactionFlowVO;
import com.platform.module.finance.vo.TransactionSummaryVO;

import java.util.List;
import java.util.Map;

/**
 * 统一交易流水服务接口
 *
 * @author platform
 * @since 2026-03-27
 */
public interface TransactionFlowService extends IService<TransactionFlow> {

    /**
     * 分页查询交易流水
     */
    IPage<TransactionFlowVO> pageQuery(TransactionFlowQueryDTO dto);

    /**
     * 查询汇总统计（顶部4卡片数据）
     */
    TransactionSummaryVO getSummaryStats();

    /**
     * 渠道分布分析
     */
    List<Map<String, Object>> getChannelDistribution(String startTime, String endTime);

    /**
     * 来源类型分布分析
     */
    List<Map<String, Object>> getSourceTypeDistribution(String startTime, String endTime);

    /**
     * 近N天每日趋势
     */
    List<Map<String, Object>> getDailyTrend(int days);

    /**
     * 获取流水详情
     */
    TransactionFlow getFlowDetail(Long id);
}
