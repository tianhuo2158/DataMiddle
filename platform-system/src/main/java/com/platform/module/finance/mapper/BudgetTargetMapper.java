package com.platform.module.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.finance.entity.BudgetTarget;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 预算目标 Mapper
 */
@Mapper
public interface BudgetTargetMapper extends BaseMapper<BudgetTarget> {

    /**
     * 查询某时间范围内的预算目标汇总
     */
    @Select("""
        SELECT
            COALESCE(channel_code, 'ALL') AS channelCode,
            COALESCE(budget_group, 'ALL') AS budgetGroup,
            SUM(target_amount) AS targetAmount
        FROM tb_budget_target
        WHERE fiscal_year = #{fiscalYear}
          AND time_level = #{timeLevel}
          AND period_start >= #{startDate}
          AND period_end <= #{endDate}
          AND (#{channelCode} IS NULL OR #{channelCode} = 'ALL' OR channel_code = #{channelCode} OR (#{channelCode} = 'ALL' AND channel_code IS NULL))
          AND (#{budgetGroup} IS NULL OR #{budgetGroup} = 'ALL' OR budget_group = #{budgetGroup})
        GROUP BY channel_code, budget_group
    """)
    List<Map<String, Object>> sumTargets(
            @Param("fiscalYear") int fiscalYear,
            @Param("timeLevel") int timeLevel,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("channelCode") String channelCode,
            @Param("budgetGroup") String budgetGroup
    );

    /**
     * 查询天级目标列表（用于趋势图）
     */
    @Select("""
        SELECT period_code AS timeKey, period_start AS periodStart,
               budget_group AS budgetGroup, channel_code AS channelCode,
               target_amount AS targetAmount, day_type AS dayType, festival_name AS festivalName
        FROM tb_budget_target
        WHERE fiscal_year = #{fiscalYear}
          AND time_level = 5
          AND period_start BETWEEN #{startDate} AND #{endDate}
          AND (#{channelCode} IS NULL OR channel_code = #{channelCode} OR channel_code IS NULL)
          AND (#{budgetGroup} IS NULL OR budget_group = #{budgetGroup})
        ORDER BY period_start
    """)
    List<Map<String, Object>> getDailyTargets(
            @Param("fiscalYear") int fiscalYear,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("channelCode") String channelCode,
            @Param("budgetGroup") String budgetGroup
    );

    /**
     * 多维交叉矩阵：渠道×品类 完成率矩阵
     */
    @Select("""
        SELECT channel_code AS channelCode, budget_group AS budgetGroup,
               SUM(target_amount) AS targetAmount
        FROM tb_budget_target
        WHERE fiscal_year = #{fiscalYear}
          AND time_level = #{timeLevel}
          AND period_start >= #{startDate}
          AND period_end <= #{endDate}
          AND channel_code != 'ALL'
          AND budget_group != 'ALL'
          AND sku_code IS NULL
        GROUP BY channel_code, budget_group
        ORDER BY channel_code, budget_group
    """)
    List<Map<String, Object>> getMatrixTargets(
            @Param("fiscalYear") int fiscalYear,
            @Param("timeLevel") int timeLevel,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    /**
     * SKU级别目标查询
     */
    @Select("""
        SELECT sku_code AS skuCode, budget_group AS budgetGroup,
               target_amount AS targetAmount, target_qty AS targetQty
        FROM tb_budget_target
        WHERE fiscal_year = #{fiscalYear}
          AND time_level = 1
          AND sku_code IS NOT NULL
          AND (#{budgetGroup} IS NULL OR budget_group = #{budgetGroup})
        ORDER BY budget_group, target_amount DESC
    """)
    List<Map<String, Object>> getSkuTargets(
            @Param("fiscalYear") int fiscalYear,
            @Param("budgetGroup") String budgetGroup
    );

    /**
     * 预警查询：完成率低于阈值的渠道×品类组合
     */
    @Select("""
        SELECT channel_code AS channelCode, budget_group AS budgetGroup,
               SUM(target_amount) AS targetAmount
        FROM tb_budget_target
        WHERE fiscal_year = #{fiscalYear}
          AND time_level = 3
          AND period_start >= #{startDate}
          AND period_end <= #{endDate}
          AND channel_code != 'ALL'
          AND budget_group != 'ALL'
          AND sku_code IS NULL
        GROUP BY channel_code, budget_group
    """)
    List<Map<String, Object>> getAlertTargets(
            @Param("fiscalYear") int fiscalYear,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
