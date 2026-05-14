package com.platform.module.inventory.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.inventory.entity.StockAlertNotification;

import java.util.List;
import java.util.Map;

/**
 * 库存预警通知Service接口
 *
 * @author platform
 * @since 2026-02-12
 */
public interface StockAlertNotificationService extends IService<StockAlertNotification> {

    /**
     * 发送预警通知
     *
     * @param alertLogId 预警日志ID
     * @param notifyChannels 通知渠道（多个用逗号分隔）
     * @param receiverIds 接收人ID列表
     * @return 发送成功的数量
     */
    int sendNotification(Long alertLogId, String notifyChannels, List<Long> receiverIds);

    /**
     * 重发失败的通知
     *
     * @param id 通知ID
     * @return 重发成功返回true
     */
    boolean resendNotification(Long id);

    /**
     * 查询我的通知列表（分页）
     *
     * @param page 分页参数
     * @param receiverId 接收人ID
     * @param readStatus 读取状态（可选）
     * @param priority 优先级（可选）
     * @return 通知分页列表
     */
    IPage<StockAlertNotification> listMyNotifications(Page<StockAlertNotification> page, Long receiverId,
                                                       Integer readStatus, String priority);

    /**
     * 标记通知为已读
     *
     * @param id 通知ID
     * @return 标记成功返回true
     */
    boolean markAsRead(Long id);

    /**
     * 批量标记通知为已读
     *
     * @param ids 通知ID列表
     * @return 标记成功的数量
     */
    int batchMarkAsRead(List<Long> ids);

    /**
     * 查询通知统计信息
     *
     * @param receiverId 接收人ID
     * @return 统计信息（总数、未读数、今日新增等）
     */
    Map<String, Object> getNotificationStatistics(Long receiverId);

    /**
     * 归档过期通知
     *
     * @return 归档的数量
     */
    int archiveExpiredNotifications();

    /**
     * 查询发送失败的通知
     *
     * @param limit 查询条数
     * @return 失败通知列表
     */
    List<StockAlertNotification> listFailedNotifications(Integer limit);
}
