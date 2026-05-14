package com.platform.module.inventory.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.dto.StockQueryDTO;
import com.platform.module.inventory.vo.StockAlertVO;

import java.util.List;
import java.util.Map;

/**
 * 库存预警服务接口
 *
 * @author platform
 * @since 2026-01-09
 */
public interface StockAlertService {

    /**
     * 扫描并生成库存预警
     * (定时任务调用)
     */
    void scanAndGenerateAlerts();

    /**
     * 分页查询预警列表
     *
     * @param page  分页对象
     * @param query 查询条件
     * @return 预警列表
     */
    IPage<StockAlertVO> pageList(Page<StockAlertVO> page, StockQueryDTO query);

    /**
     * 获取未处理预警数量
     *
     * @param warehouseId   仓库ID (可选)
     * @param legalEntityId 法人主体ID (可选)
     * @return 未处理预警数量
     */
    Integer getUnhandledCount(Long warehouseId, Long legalEntityId);

    /**
     * 获取预警详情
     *
     * @param alertId 预警ID
     * @return 预警详情
     */
    StockAlertVO getDetail(Long alertId);

    /**
     * 处理预警
     *
     * @param alertId     预警ID
     * @param handler     处理人
     * @param handleRemark 处理备注
     */
    void handleAlert(Long alertId, String handler, String handleRemark);

    /**
     * 批量处理预警
     *
     * @param alertIds    预警ID列表
     * @param handler     处理人
     * @param handleRemark 处理备注
     */
    void batchHandleAlerts(List<Long> alertIds, String handler, String handleRemark);

    /**
     * 忽略预警
     *
     * @param alertId 预警ID
     * @param handler 处理人
     * @param reason  忽略原因
     */
    void ignoreAlert(Long alertId, String handler, String reason);

    /**
     * 发送预警通知
     *
     * @param alertId    预警ID
     * @param notifyType 通知方式: 1-系统通知 2-邮件 3-短信 4-企业微信
     */
    void sendNotification(Long alertId, String notifyType);

    /**
     * 批量发送预警通知
     *
     * @param alertIds   预警ID列表
     * @param notifyType 通知方式
     */
    void batchSendNotifications(List<Long> alertIds, String notifyType);

    /**
     * 获取预警统计
     *
     * @param warehouseId   仓库ID (可选)
     * @param startDate     开始日期 (可选)
     * @param endDate       结束日期 (可选)
     * @return 预警统计
     */
    Map<String, Object> getAlertStatistics(Long warehouseId, String startDate, String endDate);
}
