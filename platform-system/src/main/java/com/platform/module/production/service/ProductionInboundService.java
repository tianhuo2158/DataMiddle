package com.platform.module.production.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.module.production.dto.ProductionInboundRequest;
import com.platform.module.production.entity.ProductionInbound;

/**
 * 生产入库服务接口
 *
 * @author platform
 * @since 2026-01-10
 */
public interface ProductionInboundService {

    /**
     * 创建生产入库单
     *
     * @param request 入库请求
     * @return 入库单ID
     */
    Long createInbound(ProductionInboundRequest request);

    /**
     * 审核入库单并入库
     *
     * @param id 入库单ID
     * @param auditor 审核人
     */
    void auditAndInbound(Long id, String auditor);

    /**
     * 取消入库单
     *
     * @param id 入库单ID
     */
    void cancelInbound(Long id);

    /**
     * 查询入库单详情
     *
     * @param id 入库单ID
     * @return 入库单详情
     */
    ProductionInbound getInboundById(Long id);

    /**
     * 分页查询入库单列表
     *
     * @param current 当前页
     * @param size 每页大小
     * @param orderNo 工单编号（可选）
     * @return 入库单分页列表
     */
    IPage<ProductionInbound> listInbounds(int current, int size, String orderNo);
}
