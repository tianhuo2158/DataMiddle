package com.platform.module.sales.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.sales.dto.SalesReturnDTO;
import com.platform.module.sales.vo.SalesReturnVO;

import java.math.BigDecimal;

/**
 * 销售退货服务接口
 *
 * @author system
 * @since 2026-01-17
 */
public interface SalesReturnService {

    /**
     * 创建退货单
     *
     * @param dto 退货信息
     * @return 退货单ID
     */
    Long create(SalesReturnDTO dto);

    /**
     * 审核退货单（通过）
     *
     * @param id 退货单ID
     * @param approver 审核人
     * @param approveRemark 审核意见
     */
    void approve(Long id, String approver, String approveRemark);

    /**
     * 驳回退货单
     *
     * @param id 退货单ID
     * @param rejectReason 驳回原因
     */
    void reject(Long id, String rejectReason);

    /**
     * 退货入库
     *
     * @param id 退货单ID
     */
    void processInbound(Long id);

    /**
     * 退款处理
     *
     * @param id 退货单ID
     * @param refundAmount 退款金额
     */
    void processRefund(Long id, BigDecimal refundAmount);

    /**
     * 取消退货单
     *
     * @param id 退货单ID
     */
    void cancel(Long id);

    /**
     * 分页查询退货单
     *
     * @param page 分页对象
     * @param returnNo 退货单号（可选）
     * @param orderNo 订单号（可选）
     * @param customerId 客户ID（可选）
     * @param status 状态（可选）
     * @return 退货单列表
     */
    Page<SalesReturnVO> page(Page<SalesReturnVO> page, String returnNo, String orderNo, Long customerId, Integer status);

    /**
     * 查询退货单详情
     *
     * @param id 退货单ID
     * @return 退货单详情
     */
    SalesReturnVO getById(Long id);

    /**
     * 质检完成
     *
     * @param id 退货单ID
     * @param qualityCheckResult 质检结果: 1-合格 2-不合格
     * @param qualityCheckBy 质检人
     */
    void qualityCheckComplete(Long id, Integer qualityCheckResult, String qualityCheckBy);
}
