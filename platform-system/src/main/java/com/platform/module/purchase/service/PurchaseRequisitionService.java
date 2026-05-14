package com.platform.module.purchase.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.purchase.dto.RequisitionApprovalDTO;
import com.platform.module.purchase.dto.RequisitionCreateDTO;
import com.platform.module.purchase.entity.PurchaseRequisition;

/**
 * 采购申请Service接口
 *
 * @author Platform
 * @date 2026-02-05
 */
public interface PurchaseRequisitionService extends IService<PurchaseRequisition> {

    /**
     * 创建采购申请
     *
     * @param createDTO 创建DTO
     * @return 申请单ID
     */
    Long createRequisition(RequisitionCreateDTO createDTO);

    /**
     * 提交审批
     *
     * @param requisitionId 申请单ID
     * @return 是否成功
     */
    boolean submitForApproval(Long requisitionId);

    /**
     * 审批采购申请
     *
     * @param approvalDTO 审批DTO
     * @return 是否成功
     */
    boolean approveRequisition(RequisitionApprovalDTO approvalDTO);

    /**
     * 拒绝采购申请
     *
     * @param approvalDTO 审批DTO
     * @return 是否成功
     */
    boolean rejectRequisition(RequisitionApprovalDTO approvalDTO);

    /**
     * 取消采购申请
     *
     * @param requisitionId 申请单ID
     * @return 是否成功
     */
    boolean cancelRequisition(Long requisitionId);

    /**
     * 分页查询采购申请
     *
     * @param page 分页对象
     * @param status 状态（可选）
     * @param applicant 申请人（可选）
     * @return 分页结果
     */
    Page<PurchaseRequisition> pageRequisitions(Page<PurchaseRequisition> page, Integer status, String applicant);

    /**
     * 获取申请单详情（包含明细）
     *
     * @param requisitionId 申请单ID
     * @return 申请单详情
     */
    PurchaseRequisition getRequisitionWithItems(Long requisitionId);
}
