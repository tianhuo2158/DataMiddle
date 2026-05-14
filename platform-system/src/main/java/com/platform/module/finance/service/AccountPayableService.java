package com.platform.module.finance.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.finance.dto.AccountPayableQueryDTO;
import com.platform.module.finance.dto.PaymentApplicationDTO;
import com.platform.module.finance.dto.PaymentExecuteDTO;
import com.platform.module.finance.entity.AccountPayable;
import com.platform.module.finance.vo.AccountPayableDetailVO;
import com.platform.module.finance.vo.PayableAgingVO;
import com.platform.module.finance.vo.PaymentApplicationDetailVO;

import java.util.List;

/**
 * 应付账款服务接口
 *
 * @author platform
 * @since 2026-03-23
 */
public interface AccountPayableService extends IService<AccountPayable> {

    /**
     * 分页查询应付账款
     */
    IPage<AccountPayable> pageList(Page<AccountPayable> page, AccountPayableQueryDTO query);

    /**
     * 查询应付账款详情（含付款记录）
     */
    AccountPayableDetailVO getDetail(Long id);

    /**
     * 从采购订单生成应付账款
     */
    AccountPayable generateFromPurchaseOrder(Long purchaseOrderId);

    /**
     * 取消应付账款
     */
    void cancelPayable(Long id, String reason);

    /**
     * 账龄分析
     */
    List<PayableAgingVO> agingAnalysis(Long legalEntityId);

    /**
     * 更新逾期状态（定时任务调用）
     */
    int refreshOverdueStatus();

    /**
     * 创建付款申请
     */
    PaymentApplicationDetailVO createPaymentApplication(PaymentApplicationDTO dto);

    /**
     * 审批付款申请
     */
    void approveApplication(Long applicationId, Boolean approved, String comment);

    /**
     * 执行付款
     */
    void executePayment(PaymentExecuteDTO dto);

    /**
     * 查询付款申请详情
     */
    PaymentApplicationDetailVO getApplicationDetail(Long applicationId);

    /**
     * 分页查询付款申请
     */
    IPage<com.platform.module.finance.entity.PaymentApplication> pageApplications(
            Page<com.platform.module.finance.entity.PaymentApplication> page,
            Long legalEntityId, Long supplierId, String approvalStatus);

    /**
     * 供应商对账：查询供应商未付账款
     */
    List<AccountPayable> getSupplierUnpaidPayables(Long supplierId, Long legalEntityId);
}
