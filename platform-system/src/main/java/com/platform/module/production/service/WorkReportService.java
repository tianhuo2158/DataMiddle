package com.platform.module.production.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.module.production.dto.WorkReportRequest;
import com.platform.module.production.entity.WorkReport;

import java.util.List;

/**
 * 工序报工服务接口
 *
 * @author platform
 * @since 2026-01-10
 */
public interface WorkReportService {

    /**
     * 创建工序报工
     *
     * @param request 报工请求
     * @return 报工单ID
     */
    Long createReport(WorkReportRequest request);

    /**
     * 查询报工单详情
     *
     * @param id 报工单ID
     * @return 报工单详情
     */
    WorkReport getReportById(Long id);

    /**
     * 分页查询报工单列表
     *
     * @param current 当前页
     * @param size 每页大小
     * @param orderNo 工单编号（可选）
     * @return 报工单分页列表
     */
    IPage<WorkReport> listReports(int current, int size, String orderNo);

    /**
     * 查询工单的所有报工记录
     *
     * @param orderId 工单ID
     * @return 报工记录列表
     */
    List<WorkReport> listByOrderId(Long orderId);
}
