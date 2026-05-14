package com.platform.module.purchase.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.quality.entity.QualityInspection;

import java.util.Map;

/**
 * 质检管理Service接口
 *
 * @author CodeBuddy
 * @date 2026-02-11
 */
public interface QualityInspectionService extends IService<QualityInspection> {

    /**
     * 创建质检单（基于收货单）
     *
     * @param receiptId 收货单ID
     * @return 质检单ID
     */
    Long createInspection(Long receiptId);

    /**
     * 分页查询质检单列表
     *
     * @param page 分页参数
     * @param status 质检状态（可选）
     * @return 质检单列表
     */
    IPage<QualityInspection> queryInspections(Page<QualityInspection> page, Integer status);

    /**
     * 查询质检单详情
     *
     * @param id 质检单ID
     * @return 质检单详情
     */
    QualityInspection getInspectionDetail(Long id);

    /**
     * 质检通过
     *
     * @param id 质检单ID
     * @param remarks 备注
     */
    void passInspection(Long id, String remarks);

    /**
     * 质检拒绝
     *
     * @param id 质检单ID
     * @param reason 拒绝原因
     */
    void rejectInspection(Long id, String reason);

    /**
     * 不合格品处理
     *
     * @param id 质检单ID
     * @param handleType 处理类型（1-退货 2-降价 3-报废）
     * @param remarks 处理说明
     */
    void handleDefective(Long id, Integer handleType, String remarks);

    /**
     * 查询质检统计
     *
     * @param supplierId 供应商ID（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 统计数据
     */
    Map<String, Object> getInspectionStatistics(Long supplierId, String startDate, String endDate);
}
