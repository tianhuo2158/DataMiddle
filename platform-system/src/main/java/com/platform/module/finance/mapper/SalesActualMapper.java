package com.platform.module.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.finance.entity.SalesActual;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 实际销售流水 Mapper
 */
@Mapper
public interface SalesActualMapper extends BaseMapper<SalesActual> {

    /**
     * 按时间+渠道+品类汇总实际销售额
     */
    @Select("""
        SELECT
            channel_code AS channelCode,
            budget_group AS budgetGroup,
            SUM(amount) AS actualAmount,
            SUM(quantity) AS actualQty,
            COUNT(DISTINCT bill_no) AS transactionCount
        FROM tb_sales_actual
        WHERE sale_date BETWEEN #{startDate} AND #{endDate}
          AND sale_type NOT IN ('赠送')
          AND (#{channelCode} IS NULL OR #{channelCode} = 'ALL' OR channel_code = #{channelCode})
          AND (#{budgetGroup} IS NULL OR #{budgetGroup} = 'ALL' OR budget_group = #{budgetGroup})
        GROUP BY channel_code, budget_group
    """)
    List<Map<String, Object>> sumByPeriod(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("channelCode") String channelCode,
            @Param("budgetGroup") String budgetGroup
    );

    /**
     * 按日期分组的销售趋势（用于折线图）
     */
    @Select("""
        SELECT
            sale_date AS saleDate,
            COALESCE(channel_code, 'ALL') AS channelCode,
            COALESCE(budget_group, 'ALL') AS budgetGroup,
            SUM(amount) AS actualAmount
        FROM tb_sales_actual
        WHERE sale_date BETWEEN #{startDate} AND #{endDate}
          AND sale_type NOT IN ('赠送')
          AND (#{channelCode} IS NULL OR #{channelCode} = 'ALL' OR channel_code = #{channelCode})
          AND (#{budgetGroup} IS NULL OR #{budgetGroup} = 'ALL' OR budget_group = #{budgetGroup})
        GROUP BY sale_date, channel_code, budget_group
        ORDER BY sale_date
    """)
    List<Map<String, Object>> dailyTrend(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("channelCode") String channelCode,
            @Param("budgetGroup") String budgetGroup
    );

    /**
     * 渠道×品类交叉矩阵实际销售
     */
    @Select("""
        SELECT
            channel_code AS channelCode,
            budget_group AS budgetGroup,
            SUM(amount) AS actualAmount,
            SUM(quantity) AS actualQty
        FROM tb_sales_actual
        WHERE sale_date BETWEEN #{startDate} AND #{endDate}
          AND sale_type NOT IN ('赠送')
          AND channel_code IS NOT NULL
          AND budget_group IS NOT NULL
        GROUP BY channel_code, budget_group
        ORDER BY channel_code, budget_group
    """)
    List<Map<String, Object>> matrixActual(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    /**
     * SKU级别实际销量
     * 注意：sku_code可能有"50054"和"50054.0"两种格式，统一处理
     */
    @Select("""
        SELECT
            IF(sku_code LIKE '%.0', REPLACE(sku_code, '.0', ''), sku_code) AS skuCode,
            budget_group AS budgetGroup,
            SUM(amount) AS actualAmount,
            SUM(quantity) AS actualQty
        FROM tb_sales_actual
        WHERE sale_date BETWEEN #{startDate} AND #{endDate}
          AND sale_type NOT IN ('赠送')
          AND sku_code IS NOT NULL
          AND (#{budgetGroup} IS NULL OR budget_group = #{budgetGroup})
        GROUP BY IF(sku_code LIKE '%.0', REPLACE(sku_code, '.0', ''), sku_code), budget_group
        ORDER BY actualAmount DESC
    """)
    List<Map<String, Object>> skuActual(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("budgetGroup") String budgetGroup
    );

    /**
     * 获取数据最新日期
     */
    @Select("SELECT MAX(sale_date) FROM tb_sales_actual WHERE fiscal_year = #{fiscalYear}")
    LocalDate getLatestDate(@Param("fiscalYear") int fiscalYear);
}
