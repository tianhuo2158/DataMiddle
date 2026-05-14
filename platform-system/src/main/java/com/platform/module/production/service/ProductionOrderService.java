package com.platform.module.production.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.production.dto.ProductionOrderRequest;
import com.platform.module.production.entity.ProductionOrder;
import com.platform.module.production.vo.ProductionOrderVO;

import java.util.List;

/**
 * 生产工单服务接口
 *
 * @author platform
 * @since 2026-01-08
 */
public interface ProductionOrderService {

    /**
     * 创建生产工单(包含BOM展开)
     *
     * @param request 工单请求
     * @return 工单编号
     */
    String createOrder(ProductionOrderRequest request);

    /**
     * 审核生产工单
     *
     * @param orderNo      工单编号
     * @param auditPerson  审核人
     * @param pass         是否通过
     * @param reason       原因
     */
    void auditOrder(String orderNo, String auditPerson, boolean pass, String reason);

    /**
     * 开始生产
     *
     * @param orderNo      工单编号
     * @param startPerson  操作人
     */
    void startProduction(String orderNo, String startPerson);

    /**
     * 完成生产
     *
     * @param orderNo       工单编号
     * @param finishPerson  操作人
     */
    void finishProduction(String orderNo, String finishPerson);

    /**
     * 取消工单
     *
     * @param orderNo  工单编号
     * @param reason   取消原因
     */
    void cancelOrder(String orderNo, String reason);

    /**
     * 根据工单编号查询
     *
     * @param orderNo 工单编号
     * @return 生产工单
     */
    ProductionOrder getByOrderNo(String orderNo);

    /**
     * 查询工单列表
     *
     * @param status      状态
     * @param warehouseId 仓库ID
     * @return 工单列表
     */
    List<ProductionOrder> getOrderList(Integer status, Long warehouseId);

    /**
     * 分页查询工单列表
     *
     * @param page        分页参数
     * @param status      状态（可选）
     * @param warehouseId 仓库ID（可选）
     * @param keyword     关键字（工单号/商品名称/商品编码）
     * @return 分页工单列表
     */
    IPage<ProductionOrderVO> pageOrders(Page<ProductionOrder> page, Integer status, Long warehouseId, String keyword);

    /**
     * 查询工单详情（含物料明细）
     *
     * @param orderNo 工单编号
     * @return 工单详情VO
     */
    ProductionOrderVO getDetailByOrderNo(String orderNo);
}

