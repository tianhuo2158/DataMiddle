package com.platform.module.inventory.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.inventory.entity.StockAlertLog;

import java.util.List;
import java.util.Map;

/**
 * 库存预警日志Service接口
 *
 * @author platform
 * @since 2026-02-12
 */
public interface StockAlertLogService extends IService<StockAlertLog> {

    /**
     * 手动触发预警检查（检查所有启用的规则）
     *
     * @return 触发的预警数量
     */
    int triggerAlertCheck();

    /**
     * 查询预警日志列表（分页）
     *
     * @param page 分页参数
     * @param alertType 预警类型（可选）
     * @param alertLevel 预警级别（可选）
     * @param status 处理状态（可选）
     * @param warehouseId 仓库ID（可选）
     * @param productId 商品ID（可选）
     * @return 预警日志分页列表
     */
    IPage<StockAlertLog> listAlertLogs(Page<StockAlertLog> page, String alertType, String alertLevel,
                                       String status, Long warehouseId, Long productId);

    /**
     * 确认预警
     *
     * @param id 预警日志ID
     * @param confirmedBy 确认人ID
     * @return 确认成功返回true
     */
    boolean confirmAlert(Long id, Long confirmedBy);

    /**
     * 处理预警
     *
     * @param id 预警日志ID
     * @param handledBy 处理人ID
     * @param handleMethod 处理方式
     * @param handleResult 处理结果描述
     * @return 处理成功返回true
     */
    boolean handleAlert(Long id, Long handledBy, String handleMethod, String handleResult);

    /**
     * 关闭预警
     *
     * @param id 预警日志ID
     * @param closedBy 关闭人ID
     * @param closeReason 关闭原因
     * @return 关闭成功返回true
     */
    boolean closeAlert(Long id, Long closedBy, String closeReason);

    /**
     * 批量忽略预警
     *
     * @param ids 预警日志ID列表
     * @param closedBy 关闭人ID
     * @return 关闭成功的数量
     */
    int batchIgnoreAlerts(List<Long> ids, Long closedBy);

    /**
     * 查询预警统计信息
     *
     * @return 统计信息（总数、待处理数、已确认数等）
     */
    Map<String, Object> getAlertStatistics();

    /**
     * 查询商品的预警历史
     *
     * @param productId 商品ID
     * @param limit 查询条数
     * @return 预警历史列表
     */
    List<StockAlertLog> getProductAlertHistory(Long productId, Integer limit);
}
