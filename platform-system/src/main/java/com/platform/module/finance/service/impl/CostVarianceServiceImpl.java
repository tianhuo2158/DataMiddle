package com.platform.module.finance.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.exception.BusinessException;
import com.platform.module.finance.dto.WeightedAverageCostDTO;
import com.platform.module.finance.entity.CostVarianceAnalysis;
import com.platform.module.finance.mapper.CostVarianceAnalysisMapper;
import com.platform.module.finance.service.CostCalculationService;
import com.platform.module.finance.service.CostVarianceService;
import com.platform.module.finance.vo.CostVarianceDetailVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 成本差异分析服务实现类
 * 
 * @author system
 * @date 2026-01-15
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CostVarianceServiceImpl extends ServiceImpl<CostVarianceAnalysisMapper, CostVarianceAnalysis> implements CostVarianceService {

    private final CostCalculationService costCalculationService;

    /**
     * 异常阈值（差异率超过此值视为异常）
     */
    private static final BigDecimal ABNORMAL_THRESHOLD = BigDecimal.valueOf(10);

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CostVarianceDetailVO calculateVariance(
            String productCode,
            String warehouseCode,
            String legalEntityCode,
            LocalDateTime startTime,
            LocalDateTime endTime) {
        
        log.info("计算成本差异, 产品: {}, 仓库: {}, 时间段: {} ~ {}", 
            productCode, warehouseCode, startTime, endTime);
        
        CostVarianceDetailVO detail = new CostVarianceDetailVO();
        detail.setProductCode(productCode);
        detail.setWarehouseCode(warehouseCode);
        detail.setPeriodStart(startTime);
        detail.setPeriodEnd(endTime);
        detail.setCalcTime(LocalDateTime.now());
        
        // 获取标准成本（标准成本模块已移除，使用加权平均成本作为基准）
        WeightedAverageCostDTO stdCostDTO = costCalculationService.calculateWeightedAverageCost(
            productCode, warehouseCode, legalEntityCode
        );
        BigDecimal stdTotalCost = stdCostDTO.getWeightedAverageCost() != null
                ? stdCostDTO.getWeightedAverageCost() : BigDecimal.ZERO;

        detail.setStandardCost(stdTotalCost);
        
        // 获取实际成本（加权平均）
        WeightedAverageCostDTO actualCost = costCalculationService.calculateWeightedAverageCost(
            productCode, warehouseCode, legalEntityCode
        );
        
        detail.setActualCost(actualCost.getWeightedAverageCost());
        detail.setQuantity(actualCost.getCurrentQuantity());
        
        // 计算差异
        BigDecimal totalVariance = actualCost.getWeightedAverageCost().subtract(stdTotalCost);
        detail.setTotalVariance(totalVariance);
        
        // 计算差异率
        BigDecimal varianceRate = BigDecimal.ZERO;
        if (stdTotalCost.compareTo(BigDecimal.ZERO) > 0) {
            varianceRate = totalVariance.divide(stdTotalCost, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
        }
        detail.setVarianceRate(varianceRate);
        
        // 判断是否异常
        boolean isAbnormal = varianceRate.abs().compareTo(ABNORMAL_THRESHOLD) > 0;
        detail.setIsAbnormal(isAbnormal);
        detail.setAbnormalThreshold(ABNORMAL_THRESHOLD);
        
        // 分解差异（简化版，实际可以更复杂）
        // 假设差异主要来自材料价格差异
        detail.setPriceVariance(totalVariance.multiply(BigDecimal.valueOf(0.6)));
        detail.setQuantityVariance(totalVariance.multiply(BigDecimal.valueOf(0.3)));
        detail.setEfficiencyVariance(totalVariance.multiply(BigDecimal.valueOf(0.1)));
        detail.setOtherVariance(BigDecimal.ZERO);
        
        // 生成差异说明
        String explanation = generateVarianceExplanation(detail);
        detail.setVarianceExplanation(explanation);
        
        // 生成改进建议
        String suggestion = generateImprovementSuggestion(detail);
        detail.setImprovementSuggestion(suggestion);
        
        // 保存分析结果
        saveVarianceAnalysis(detail, legalEntityCode);
        
        log.info("成本差异计算完成, 差异: {}, 差异率: {}%", totalVariance, varianceRate);
        
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchCalculateVariance(
            String legalEntityCode,
            LocalDateTime startTime,
            LocalDateTime endTime) {
        
        log.info("批量计算成本差异, 法人: {}, 时间段: {} ~ {}", legalEntityCode, startTime, endTime);

        // 查询有差异分析历史的产品编码列表
        LambdaQueryWrapper<CostVarianceAnalysis> productQuery = new LambdaQueryWrapper<>();
        productQuery.eq(StrUtil.isNotBlank(legalEntityCode), CostVarianceAnalysis::getLegalEntityCode, legalEntityCode)
                    .select(CostVarianceAnalysis::getProductCode)
                    .groupBy(CostVarianceAnalysis::getProductCode);
        List<CostVarianceAnalysis> existing = this.list(productQuery);

        if (existing.isEmpty()) {
            log.warn("未找到可批量计算的产品");
            return;
        }

        int successCount = 0;
        int failCount = 0;

        for (CostVarianceAnalysis item : existing) {
            try {
                calculateVariance(item.getProductCode(), item.getWarehouseCode(), legalEntityCode, startTime, endTime);
                successCount++;
            } catch (Exception e) {
                log.error("计算差异失败, 产品: {}, 错误: {}", item.getProductCode(), e.getMessage());
                failCount++;
            }
        }

        log.info("批量计算完成, 成功: {}, 失败: {}", successCount, failCount);
    }

    @Override
    public IPage<CostVarianceAnalysis> pageList(
            Page<CostVarianceAnalysis> page,
            String productCode,
            String varianceType,
            String legalEntityCode) {
        
        LambdaQueryWrapper<CostVarianceAnalysis> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(productCode), CostVarianceAnalysis::getProductCode, productCode)
               .eq(StrUtil.isNotBlank(varianceType), CostVarianceAnalysis::getVarianceType, varianceType)
               .eq(StrUtil.isNotBlank(legalEntityCode), CostVarianceAnalysis::getLegalEntityCode, legalEntityCode)
               .orderByDesc(CostVarianceAnalysis::getAnalysisTime);
        
        return this.page(page, wrapper);
    }

    @Override
    public CostVarianceDetailVO getVarianceDetail(Long id) {
        CostVarianceAnalysis analysis = this.getById(id);
        if (analysis == null) {
            throw new BusinessException("差异分析记录不存在");
        }
        
        return convertToDetailVO(analysis);
    }

    @Override
    public List<CostVarianceAnalysis> getVarianceTrend(
            String productCode,
            String legalEntityCode,
            Integer days) {
        
        LocalDateTime startTime = LocalDateTime.now().minus(days != null ? days : 30, ChronoUnit.DAYS);
        
        LambdaQueryWrapper<CostVarianceAnalysis> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CostVarianceAnalysis::getProductCode, productCode)
               .eq(StrUtil.isNotBlank(legalEntityCode), CostVarianceAnalysis::getLegalEntityCode, legalEntityCode)
               .ge(CostVarianceAnalysis::getAnalysisTime, startTime)
               .orderByAsc(CostVarianceAnalysis::getAnalysisTime);
        
        return this.list(wrapper);
    }

    /**
     * 生成差异说明
     */
    private String generateVarianceExplanation(CostVarianceDetailVO detail) {
        StringBuilder sb = new StringBuilder();
        
        BigDecimal variance = detail.getTotalVariance();
        BigDecimal rate = detail.getVarianceRate();
        
        if (variance.compareTo(BigDecimal.ZERO) > 0) {
            sb.append("实际成本高于标准成本 ");
            sb.append(variance.abs().setScale(2, RoundingMode.HALF_UP));
            sb.append("元，差异率 ").append(rate.setScale(2, RoundingMode.HALF_UP)).append("%。");
        } else if (variance.compareTo(BigDecimal.ZERO) < 0) {
            sb.append("实际成本低于标准成本 ");
            sb.append(variance.abs().setScale(2, RoundingMode.HALF_UP));
            sb.append("元，差异率 ").append(rate.abs().setScale(2, RoundingMode.HALF_UP)).append("%。");
        } else {
            sb.append("实际成本与标准成本一致。");
        }
        
        // 分析主要差异来源
        BigDecimal maxVariance = BigDecimal.ZERO;
        String mainSource = "";
        
        if (detail.getPriceVariance().abs().compareTo(maxVariance) > 0) {
            maxVariance = detail.getPriceVariance().abs();
            mainSource = "价格差异";
        }
        if (detail.getQuantityVariance().abs().compareTo(maxVariance) > 0) {
            maxVariance = detail.getQuantityVariance().abs();
            mainSource = "用量差异";
        }
        if (detail.getEfficiencyVariance().abs().compareTo(maxVariance) > 0) {
            mainSource = "效率差异";
        }
        
        if (StrUtil.isNotBlank(mainSource)) {
            sb.append(" 主要来源于").append(mainSource).append("。");
        }
        
        return sb.toString();
    }

    /**
     * 生成改进建议
     */
    private String generateImprovementSuggestion(CostVarianceDetailVO detail) {
        if (!detail.getIsAbnormal()) {
            return "成本差异在合理范围内，继续保持。";
        }
        
        StringBuilder sb = new StringBuilder();
        
        if (detail.getTotalVariance().compareTo(BigDecimal.ZERO) > 0) {
            sb.append("成本超标，建议：");
            
            if (detail.getPriceVariance().compareTo(BigDecimal.ZERO) > 0) {
                sb.append("1) 优化供应商管理，寻找更优价格；");
            }
            
            if (detail.getQuantityVariance().compareTo(BigDecimal.ZERO) > 0) {
                sb.append("2) 加强物料管理，减少损耗；");
            }
            
            if (detail.getEfficiencyVariance().compareTo(BigDecimal.ZERO) > 0) {
                sb.append("3) 提高生产效率，降低人工成本。");
            }
            
        } else {
            sb.append("成本低于预期，建议核查：");
            sb.append("1) 确认物料质量是否符合标准；");
            sb.append("2) 检查成本核算是否准确；");
            sb.append("3) 评估是否可以更新标准成本。");
        }
        
        return sb.toString();
    }

    /**
     * 保存差异分析结果
     */
    private void saveVarianceAnalysis(CostVarianceDetailVO detail, String legalEntityCode) {
        CostVarianceAnalysis analysis = new CostVarianceAnalysis();
        analysis.setProductCode(detail.getProductCode());
        analysis.setWarehouseCode(detail.getWarehouseCode());
        analysis.setLegalEntityCode(legalEntityCode);
        analysis.setVarianceType("TOTAL");
        analysis.setStandardCost(detail.getStandardCost());
        analysis.setActualCost(detail.getActualCost());
        analysis.setVarianceAmount(detail.getTotalVariance());
        analysis.setVarianceRate(detail.getVarianceRate());
        analysis.setPriceVariance(detail.getPriceVariance());
        analysis.setQuantityVariance(detail.getQuantityVariance());
        analysis.setEfficiencyVariance(detail.getEfficiencyVariance());
        analysis.setOtherVariance(detail.getOtherVariance());
        analysis.setQuantity(detail.getQuantity());
        analysis.setPeriodStart(detail.getPeriodStart());
        analysis.setPeriodEnd(detail.getPeriodEnd());
        analysis.setAnalysisTime(LocalDateTime.now());
        analysis.setVarianceExplanation(detail.getVarianceExplanation());
        analysis.setImprovementSuggestion(detail.getImprovementSuggestion());
        analysis.setIsAbnormal(detail.getIsAbnormal() ? 1 : 0);
        
        this.save(analysis);
    }

    /**
     * 转换为DetailVO
     */
    private CostVarianceDetailVO convertToDetailVO(CostVarianceAnalysis analysis) {
        CostVarianceDetailVO vo = new CostVarianceDetailVO();
        vo.setProductCode(analysis.getProductCode());
        vo.setWarehouseCode(analysis.getWarehouseCode());
        vo.setStandardCost(analysis.getStandardCost());
        vo.setActualCost(analysis.getActualCost());
        vo.setTotalVariance(analysis.getVarianceAmount());
        vo.setVarianceRate(analysis.getVarianceRate());
        vo.setPriceVariance(analysis.getPriceVariance());
        vo.setQuantityVariance(analysis.getQuantityVariance());
        vo.setEfficiencyVariance(analysis.getEfficiencyVariance());
        vo.setOtherVariance(analysis.getOtherVariance());
        vo.setQuantity(analysis.getQuantity());
        vo.setPeriodStart(analysis.getPeriodStart());
        vo.setPeriodEnd(analysis.getPeriodEnd());
        vo.setCalcTime(analysis.getAnalysisTime());
        vo.setVarianceExplanation(analysis.getVarianceExplanation());
        vo.setImprovementSuggestion(analysis.getImprovementSuggestion());
        vo.setIsAbnormal(analysis.getIsAbnormal() == 1);
        return vo;
    }
}
