package com.platform.module.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.finance.dto.TransactionFlowQueryDTO;
import com.platform.module.finance.entity.TransactionFlow;
import com.platform.module.finance.vo.TransactionFlowVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 统一交易流水 Mapper 接口
 *
 * @author platform
 * @since 2026-03-27
 */
@Mapper
public interface TransactionFlowMapper extends BaseMapper<TransactionFlow> {

    /**
     * 分页查询交易流水
     */
    IPage<TransactionFlowVO> selectFlowPage(Page<TransactionFlowVO> page,
                                            @Param("dto") TransactionFlowQueryDTO dto);

    /**
     * 各渠道金额分布
     */
    List<Map<String, Object>> selectChannelDistribution(@Param("startTime") String startTime,
                                                        @Param("endTime") String endTime);

    /**
     * 各来源类型金额分布
     */
    List<Map<String, Object>> selectSourceTypeDistribution(@Param("startTime") String startTime,
                                                           @Param("endTime") String endTime);

    /**
     * 近N天每日交易趋势
     */
    List<Map<String, Object>> selectDailyTrend(@Param("days") int days);

    /**
     * 汇总统计（今日/本月/待支付/已退款）
     */
    Map<String, Object> selectSummaryStats();
}
