package com.platform.module.finance.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.finance.entity.CostVarianceAnalysis;
import com.platform.module.finance.vo.CostVarianceDetailVO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 成本差异分析服务接口
 * 
 * 差异类型：
 * 1. 价格差异：实际采购价格与标准成本的差异
 * 2. 用量差异：实际用量与标准用量的差异
 * 3. 效率差异：实际工时与标准工时的差异
 * 4. 总差异：所有差异的汇总
 * 
 * @author system
 * @date 2026-01-15
 */
public interface CostVarianceService extends IService<CostVarianceAnalysis> {

    /**
     * 计算成本差异
     * 
     * @param productCode 产品编码
     * @param warehouseCode 仓库编码
     * @param legalEntityCode 法人编码
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 差异分析结果
     */
    CostVarianceDetailVO calculateVariance(
        String productCode,
        String warehouseCode,
        String legalEntityCode,
        LocalDateTime startTime,
        LocalDateTime endTime
    );

    /**
     * 批量计算成本差异
     * 
     * @param legalEntityCode 法人编码
     * @param startTime 开始时间
     * @param endTime 结束时间
     */
    void batchCalculateVariance(
        String legalEntityCode,
        LocalDateTime startTime,
        LocalDateTime endTime
    );

    /**
     * 分页查询差异分析
     * 
     * @param page 分页对象
     * @param productCode 产品编码
     * @param varianceType 差异类型
     * @param legalEntityCode 法人编码
     * @return 分页结果
     */
    IPage<CostVarianceAnalysis> pageList(
        Page<CostVarianceAnalysis> page,
        String productCode,
        String varianceType,
        String legalEntityCode
    );

    /**
     * 获取差异详情
     * 
     * @param id 差异ID
     * @return 差异详情
     */
    CostVarianceDetailVO getVarianceDetail(Long id);

    /**
     * 获取差异趋势
     * 
     * @param productCode 产品编码
     * @param legalEntityCode 法人编码
     * @param days 天数
     * @return 差异历史列表
     */
    List<CostVarianceAnalysis> getVarianceTrend(
        String productCode,
        String legalEntityCode,
        Integer days
    );
}
