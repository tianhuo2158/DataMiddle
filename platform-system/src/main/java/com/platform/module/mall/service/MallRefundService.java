package com.platform.module.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.dto.RefundApplyRequest;
import com.platform.module.mall.dto.RefundAuditRequest;
import com.platform.module.mall.vo.RefundVO;

/**
 * 退款服务接口
 *
 * @author platform
 * @since 2026-02-08
 */
public interface MallRefundService {

    /**
     * 申请退款
     */
    Long applyRefund(RefundApplyRequest request, Long userId);

    /**
     * 审核退款
     */
    void auditRefund(RefundAuditRequest request);

    /**
     * 处理退款
     */
    void processRefund(Long refundId);

    /**
     * 查询退款详情
     */
    RefundVO getRefundDetail(Long refundId, Long userId);

    /**
     * 分页查询退款列表
     */
    IPage<RefundVO> getRefundPage(Page<RefundVO> page, Integer refundType, 
                                   Integer refundStatus, Long userId);

    /**
     * 取消退款申请
     */
    void cancelRefund(Long refundId, Long userId);
}
