package com.platform.module.finance.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.exception.BusinessException;
import com.platform.module.finance.entity.CostRollupResult;
import com.platform.module.finance.mapper.CostRollupResultMapper;
import com.platform.module.finance.service.CostRollupService;
import com.platform.module.finance.vo.CostRollupDetailVO;
import com.platform.module.masterdata.entity.Bom;
import com.platform.module.masterdata.entity.BomDetail;
import com.platform.module.masterdata.mapper.BomDetailMapper;
import com.platform.module.masterdata.mapper.BomMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 成本卷积服务实现类
 * 
 * 核心算法：多层BOM递归展开，自底向上计算成本
 * 
 * @author system
 * @date 2026-01-15
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CostRollupServiceImpl extends ServiceImpl<CostRollupResultMapper, CostRollupResult> implements CostRollupService {

    private final BomMapper bomMapper;
    private final BomDetailMapper bomDetailMapper;

    /**
     * 递归深度限制（防止循环BOM）
     */
    private static final int MAX_RECURSION_DEPTH = 20;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CostRollupResult calculateProductCost(Long productId, Long legalEntityId, java.time.LocalDate calculationDate) {
        log.info("计算商品成本卷积, 商品ID: {}, 法人主体ID: {}, 计算日期: {}", productId, legalEntityId, calculationDate);
        
        // 查询商品编码（这里简化处理，实际需要从商品表查询）
        String productCode = "P" + String.format("%06d", productId);
        String legalEntityCode = "LE" + String.format("%03d", legalEntityId);
        
        LocalDateTime calcTime = calculationDate.atStartOfDay();
        Set<String> visitedProducts = new HashSet<>();
        
        // 递归计算成本
        CostRollupDetailVO detail = recursiveCalculate(
            productCode, 
            legalEntityCode, 
            BigDecimal.ONE, 
            0, 
            visitedProducts,
            calcTime
        );
        
        // 保存计算结果
        CostRollupResult savedResult = saveCostRollupResult(detail, legalEntityCode, calcTime);
        
        log.info("成本卷积计算完成, 产品: {}, 总成本: {}", productCode, detail.getTotalCost());
        return savedResult;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CostRollupDetailVO getCostRollupDetail(Long productId, Long legalEntityId) {
        log.info("查询成本卷积详情, 商品ID: {}, 法人主体ID: {}", productId, legalEntityId);
        
        String productCode = "P" + String.format("%06d", productId);
        String legalEntityCode = "LE" + String.format("%03d", legalEntityId);
        
        return getRollupDetail(productCode, legalEntityCode);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CostRollupService.BatchCalculationResult batchCalculate(Long legalEntityId, List<Long> productIdList) {
        log.info("批量计算成本卷积, 法人主体ID: {}, 商品数量: {}", 
            legalEntityId, productIdList != null ? productIdList.size() : "全部");
        
        String legalEntityCode = legalEntityId != null ? "LE" + String.format("%03d", legalEntityId) : null;
        
        CostRollupService.BatchCalculationResult result = new CostRollupService.BatchCalculationResult();
        List<String> errorMessages = new ArrayList<>();
        
        LocalDateTime calcTime = LocalDateTime.now();
        int successCount = 0;
        int failCount = 0;
        
        // 如果没有指定商品列表，查询所有BOM
        List<Long> targetProductIds = productIdList;
        if (targetProductIds == null || targetProductIds.isEmpty()) {
            // 查询所有启用的BOM
            LambdaQueryWrapper<Bom> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Bom::getStatus, 1)
                   .eq(StrUtil.isNotBlank(legalEntityCode), Bom::getLegalEntityCode, legalEntityCode);
            
            List<Bom> bomList = bomMapper.selectList(wrapper);
            targetProductIds = bomList.stream()
                .map(Bom::getProductId)
                .distinct()
                .collect(Collectors.toList());
        }
        
        result.setTotalCount(targetProductIds.size());
        
        for (Long productId : targetProductIds) {
            try {
                String productCode = "P" + String.format("%06d", productId);
                Set<String> visitedProducts = new HashSet<>();
                
                CostRollupDetailVO detail = recursiveCalculate(
                    productCode, 
                    legalEntityCode, 
                    BigDecimal.ONE, 
                    0, 
                    visitedProducts,
                    calcTime
                );
                
                saveCostRollupResult(detail, legalEntityCode, calcTime);
                successCount++;
                
            } catch (Exception e) {
                log.error("计算成本失败, 商品ID: {}, 错误: {}", productId, e.getMessage(), e);
                errorMessages.add("商品ID " + productId + ": " + e.getMessage());
                failCount++;
            }
        }
        
        result.setSuccessCount(successCount);
        result.setFailCount(failCount);
        result.setErrorMessages(errorMessages);
        
        log.info("批量计算完成, 成功: {}, 失败: {}", successCount, failCount);
        return result;
    }
    
    /**
     * 计算成本卷积（内部方法，使用String参数）
     */
    @Transactional(rollbackFor = Exception.class)
    public CostRollupDetailVO calculateRollupCost(String productCode, String legalEntityCode) {
        log.info("开始计算成本卷积, 产品编码: {}, 法人: {}", productCode, legalEntityCode);
        
        LocalDateTime calcTime = LocalDateTime.now();
        Set<String> visitedProducts = new HashSet<>();
        
        // 递归计算成本
        CostRollupDetailVO detail = recursiveCalculate(
            productCode, 
            legalEntityCode, 
            BigDecimal.ONE, 
            0, 
            visitedProducts,
            calcTime
        );
        
        // 保存计算结果
        saveCostRollupResult(detail, legalEntityCode, calcTime);
        
        log.info("成本卷积计算完成, 产品: {}, 总成本: {}", productCode, detail.getTotalCost());
        return detail;
    }

    /**
     * 批量计算成本卷积（内部方法，使用String参数）
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchCalculateRollup(String legalEntityCode) {
        log.info("开始批量计算成本卷积, 法人: {}", legalEntityCode);
        
        // 查询所有启用的BOM
        LambdaQueryWrapper<Bom> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Bom::getStatus, 1)
               .eq(StrUtil.isNotBlank(legalEntityCode), Bom::getLegalEntityCode, legalEntityCode);
        
        List<Bom> bomList = bomMapper.selectList(wrapper);
        
        if (bomList.isEmpty()) {
            log.warn("未找到可计算的BOM数据");
            return;
        }
        
        LocalDateTime calcTime = LocalDateTime.now();
        int successCount = 0;
        int failCount = 0;
        
        for (Bom bom : bomList) {
            try {
                Set<String> visitedProducts = new HashSet<>();
                CostRollupDetailVO result = recursiveCalculate(
                    bom.getProductCode(), 
                    legalEntityCode, 
                    BigDecimal.ONE, 
                    0, 
                    visitedProducts,
                    calcTime
                );
                
                saveCostRollupResult(result, legalEntityCode, calcTime);
                successCount++;
                
            } catch (Exception e) {
                log.error("计算BOM成本失败, 产品编码: {}, 错误: {}", bom.getProductCode(), e.getMessage(), e);
                failCount++;
            }
        }
        
        log.info("批量计算完成, 成功: {}, 失败: {}", successCount, failCount);
    }

    /**
     * 获取成本卷积详情（内部方法，使用String参数）
     */
    public CostRollupDetailVO getRollupDetail(String productCode, String legalEntityCode) {
        // 查询最新的计算结果
        LambdaQueryWrapper<CostRollupResult> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CostRollupResult::getProductCode, productCode)
               .eq(StrUtil.isNotBlank(legalEntityCode), CostRollupResult::getLegalEntityCode, legalEntityCode)
               .orderByDesc(CostRollupResult::getCalcTime)
               .last("LIMIT 1");
        
        CostRollupResult result = this.getOne(wrapper);
        
        if (result == null) {
            throw new BusinessException("未找到成本卷积结果，请先计算");
        }
        
        return convertToDetailVO(result);
    }

    /**
     * 获取历史记录（内部方法，使用String参数）
     */
    public List<CostRollupResult> getHistory(String productCode, String legalEntityCode, Integer limit) {
        LambdaQueryWrapper<CostRollupResult> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CostRollupResult::getProductCode, productCode)
               .eq(StrUtil.isNotBlank(legalEntityCode), CostRollupResult::getLegalEntityCode, legalEntityCode)
               .orderByDesc(CostRollupResult::getCalcTime);
        
        if (limit != null && limit > 0) {
            wrapper.last("LIMIT " + limit);
        }
        
        return this.list(wrapper);
    }

    /**
     * 递归计算成本（核心算法）
     * 
     * @param productCode 产品编码
     * @param legalEntityCode 法人编码
     * @param quantity 数量
     * @param depth 递归深度
     * @param visitedProducts 已访问的产品集合（防止循环BOM）
     * @param calcTime 计算时间
     * @return 成本明细
     */
    private CostRollupDetailVO recursiveCalculate(
            String productCode,
            String legalEntityCode,
            BigDecimal quantity,
            int depth,
            Set<String> visitedProducts,
            LocalDateTime calcTime) {
        
        // 防止无限递归
        if (depth > MAX_RECURSION_DEPTH) {
            throw new BusinessException("BOM层级超过最大深度限制: " + MAX_RECURSION_DEPTH);
        }
        
        // 防止循环BOM
        if (visitedProducts.contains(productCode)) {
            throw new BusinessException("检测到循环BOM: " + productCode);
        }
        
        visitedProducts.add(productCode);
        
        CostRollupDetailVO detail = new CostRollupDetailVO();
        detail.setProductCode(productCode);
        detail.setQuantity(quantity);
        detail.setLevel(depth);
        
        // 查询成本（标准成本模块已移除，默认为0，由加权平均成本模块负责）
        detail.setMaterialCost(BigDecimal.ZERO);
        detail.setLaborCost(BigDecimal.ZERO);
        detail.setOverheadCost(BigDecimal.ZERO);
        
        // 查询BOM
        Bom bom = getBom(productCode, legalEntityCode);
        
        if (bom == null) {
            // 原料（没有BOM）
            detail.setIsLeaf(true);
            detail.setChildren(Collections.emptyList());
            
        } else {
            // 半成品/成品（有BOM）
            detail.setIsLeaf(false);
            detail.setBomCode(bom.getBomCode());
            
            // 查询BOM明细
            LambdaQueryWrapper<BomDetail> detailWrapper = new LambdaQueryWrapper<>();
            detailWrapper.eq(BomDetail::getBomId, bom.getId())
                        .eq(BomDetail::getStatus, 1)
                        .orderByAsc(BomDetail::getSequence);
            
            List<BomDetail> bomDetails = bomDetailMapper.selectList(detailWrapper);
            
            if (!bomDetails.isEmpty()) {
                // 递归计算子件成本
                List<CostRollupDetailVO> children = new ArrayList<>();
                BigDecimal totalChildMaterialCost = BigDecimal.ZERO;
                
                for (BomDetail bomDetail : bomDetails) {
                    // 计算子件用量（考虑损耗率）
                    BigDecimal childQty = bomDetail.getQuantity()
                        .multiply(BigDecimal.ONE.add(bomDetail.getLossRate().divide(BigDecimal.valueOf(100))))
                        .multiply(quantity);
                    
                    // 递归计算子件成本
                    CostRollupDetailVO childDetail = recursiveCalculate(
                        bomDetail.getMaterialCode(),
                        legalEntityCode,
                        childQty,
                        depth + 1,
                        new HashSet<>(visitedProducts), // 创建新集合副本
                        calcTime
                    );
                    
                    children.add(childDetail);
                    
                    // 累加子件物料成本
                    totalChildMaterialCost = totalChildMaterialCost.add(childDetail.getTotalCost());
                }
                
                detail.setChildren(children);
                
                // 卷积计算：子件成本 + 自身加工成本
                detail.setMaterialCost(totalChildMaterialCost);
            }
        }
        
        // 计算总成本
        BigDecimal totalCost = detail.getMaterialCost()
            .add(detail.getLaborCost())
            .add(detail.getOverheadCost());
        
        detail.setTotalCost(totalCost.setScale(4, RoundingMode.HALF_UP));
        
        visitedProducts.remove(productCode);
        
        return detail;
    }

    /**
     * 获取BOM
     */
    private Bom getBom(String productCode, String legalEntityCode) {
        LambdaQueryWrapper<Bom> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Bom::getProductCode, productCode)
               .eq(StrUtil.isNotBlank(legalEntityCode), Bom::getLegalEntityCode, legalEntityCode)
               .eq(Bom::getStatus, 1)
               .orderByDesc(Bom::getBomVersion)
               .last("LIMIT 1");
        
        return bomMapper.selectOne(wrapper);
    }

    /**
     * 保存计算结果
     */
    private CostRollupResult saveCostRollupResult(CostRollupDetailVO detail, String legalEntityCode, LocalDateTime calcTime) {
        CostRollupResult result = new CostRollupResult();
        result.setProductCode(detail.getProductCode());
        result.setLegalEntityCode(legalEntityCode);
        result.setBomCode(detail.getBomCode());
        result.setTotalMaterialCost(detail.getMaterialCost());
        result.setTotalLaborCost(detail.getLaborCost());
        result.setTotalOverheadCost(detail.getOverheadCost());
        result.setTotalCost(detail.getTotalCost());
        result.setCalcTime(calcTime);
        result.setCalcDetail(convertToJson(detail));
        
        this.save(result);
        return result;
    }

    /**
     * 转换为JSON（简化版）
     */
    private String convertToJson(CostRollupDetailVO detail) {
        // 这里可以使用Jackson或其他JSON工具
        // 简化处理，只保存关键信息
        return String.format("{\"productCode\":\"%s\",\"totalCost\":%s,\"children\":%d}",
            detail.getProductCode(),
            detail.getTotalCost(),
            detail.getChildren() != null ? detail.getChildren().size() : 0
        );
    }

    /**
     * 转换为DetailVO
     */
    private CostRollupDetailVO convertToDetailVO(CostRollupResult result) {
        CostRollupDetailVO vo = new CostRollupDetailVO();
        vo.setProductCode(result.getProductCode());
        vo.setBomCode(result.getBomCode());
        vo.setTotalCost(result.getTotalCost());
        vo.setQuantity(BigDecimal.ONE);
        vo.setLevel(0);
        vo.setIsLeaf(false);
        vo.setChildren(Collections.emptyList());
        return vo;
    }
}
