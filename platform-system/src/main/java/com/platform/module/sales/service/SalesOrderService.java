package com.platform.module.sales.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.sales.dto.SalesOrderDTO;
import com.platform.module.sales.vo.SalesOrderVO;

/**
 * 销售订单Service接口
 *
 * @author platform
 * @since 2026-01-04
 */
public interface SalesOrderService {

    /**
     * 创建销售订单
     */
    Long create(SalesOrderDTO dto);

    /**
     * 更新销售订单
     */
    void update(SalesOrderDTO dto);

    /**
     * 删除销售订单（逻辑删除）
     */
    void delete(Long id);

    /**
     * 查询销售订单详情
     */
    SalesOrderVO getById(Long id);

    /**
     * 分页查询销售订单
     */
    Page<SalesOrderVO> page(Integer current, Integer size, Integer status, String orderNo, Long customerId);

    /**
     * 提交审核
     */
    void submit(Long id);

    /**
     * 审核通过
     */
    void approve(Long id);

    /**
     * 审核驳回
     */
    void reject(Long id, String reason);

    /**
     * 审核订单（通过/拒绝）
     */
    void auditOrder(Long orderId, Integer auditStatus, String auditRemark);

    /**
     * 批量审核订单
     */
    int batchAuditOrders(java.util.List<Long> orderIds, Integer auditStatus, String auditRemark);

    /**
     * 取消订单
     */
    void cancel(Long id, String reason);

    /**
     * 推送到旺店通
     */
    void pushToWdt(Long id);
}
