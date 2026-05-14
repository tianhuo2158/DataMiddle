package com.platform.module.inventory.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.entity.StockTurnoverAnalysis;
import java.util.List;
import java.util.Map;

/**
 * 库存周转分析服务接口
 */
public interface StockTurnoverAnalysisService {
    
    /**
     * 执行周转分析
     * @param params 参数(warehouseId, startDate, endDate, legalEntityId等)
     * @return 分析结果数量
     */
    Integer executeAnalysis(Map<String, Object> params);
    
    /**
     * 分页查询周转分析列表
     * @param page 页码
     * @param size 每页大小
     * @param params 查询参数
     * @return 分页结果
     */
    Page<StockTurnoverAnalysis> getAnalysisPage(Integer page, Integer size, Map<String, Object> params);
    
    /**
     * 获取周转分析详情
     * @param id 分析ID
     * @return 分析详情
     */
    StockTurnoverAnalysis getAnalysisById(Long id);
    
    /**
     * 处理呆滞库存
     * @param id 分析ID
     * @param params 处理参数(processorId, processorName, processResult)
     * @return 是否成功
     */
    Boolean processStagnant(Long id, Map<String, Object> params);
    
    /**
     * 查询呆滞库存列表
     * @param params 查询参数
     * @return 呆滞库存列表
     */
    List<StockTurnoverAnalysis> getStagnantStockList(Map<String, Object> params);
    
    /**
     * 获取周转分析报告
     * @param params 查询参数
     * @return 报告数据
     */
    Map<String, Object> getTurnoverReport(Map<String, Object> params);
    
    /**
     * 删除周转分析记录
     * @param id 分析ID
     * @return 是否成功
     */
    Boolean deleteAnalysis(Long id);
}
