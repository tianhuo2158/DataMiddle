package com.platform.module.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.exception.BusinessException;
import com.platform.module.finance.dto.AccountPayableQueryDTO;
import com.platform.module.finance.dto.PaymentApplicationDTO;
import com.platform.module.finance.dto.PaymentExecuteDTO;
import com.platform.module.finance.entity.AccountPayable;
import com.platform.module.finance.entity.PaymentApplication;
import com.platform.module.finance.entity.PaymentRecord;
import com.platform.module.finance.mapper.AccountPayableMapper;
import com.platform.module.finance.mapper.PaymentApplicationMapper;
import com.platform.module.finance.mapper.PaymentRecordMapper;
import com.platform.module.finance.service.AccountPayableService;
import com.platform.module.finance.vo.AccountPayableDetailVO;
import com.platform.module.finance.vo.PayableAgingVO;
import com.platform.module.finance.vo.PaymentApplicationDetailVO;
import com.platform.module.finance.vo.PaymentRecordVO;
import com.platform.module.purchase.entity.PurchaseOrder;
import com.platform.module.purchase.mapper.PurchaseOrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 应付账款服务实现类
 *
 * @author platform
 * @since 2026-03-23
 */
@Slf4j
@Service
public class AccountPayableServiceImpl extends ServiceImpl<AccountPayableMapper, AccountPayable>
        implements AccountPayableService {

    @Autowired
    private PaymentApplicationMapper paymentApplicationMapper;

    @Autowired
    private PaymentRecordMapper paymentRecordMapper;

    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;

    // ==================== 应付账款台账 ====================

    @Override
    public IPage<AccountPayable> pageList(Page<AccountPayable> page, AccountPayableQueryDTO query) {
        return baseMapper.selectPayablePage(page, query);
    }

    @Override
    public AccountPayableDetailVO getDetail(Long id) {
        AccountPayable ap = this.getById(id);
        if (ap == null) {
            throw new BusinessException("应付账款不存在: id=" + id);
        }

        AccountPayableDetailVO vo = new AccountPayableDetailVO();
        BeanUtils.copyProperties(ap, vo);

        // 加载付款记录
        List<PaymentRecord> records = paymentRecordMapper.selectByApId(id);
        List<PaymentRecordVO> recordVOs = records.stream().map(r -> {
            PaymentRecordVO rvo = new PaymentRecordVO();
            BeanUtils.copyProperties(r, rvo);
            return rvo;
        }).collect(Collectors.toList());
        vo.setPaymentRecords(recordVOs);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AccountPayable generateFromPurchaseOrder(Long purchaseOrderId) {
        PurchaseOrder order = purchaseOrderMapper.selectById(purchaseOrderId);
        if (order == null) {
            throw new BusinessException("采购订单不存在: id=" + purchaseOrderId);
        }

        // 检查是否已生成过应付账款
        LambdaQueryWrapper<AccountPayable> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AccountPayable::getSourceType, "PURCHASE_ORDER")
                .eq(AccountPayable::getSourceId, purchaseOrderId)
                .ne(AccountPayable::getStatus, "CANCELLED");
        AccountPayable existing = this.getOne(wrapper);
        if (existing != null) {
            throw new BusinessException("该采购订单已生成应付账款: " + existing.getApNo());
        }

        AccountPayable ap = new AccountPayable();
        ap.setApNo(generateApNo());
        ap.setLegalEntityId(order.getLegalEntityId());
        ap.setSupplierId(order.getSupplierId());
        ap.setSupplierName(order.getSupplierName());
        ap.setSourceType("PURCHASE_ORDER");
        ap.setSourceId(purchaseOrderId);
        ap.setSourceNo(order.getOrderNo());
        ap.setApType("GOODS");
        ap.setCurrency(StringUtils.hasText(order.getCurrency()) ? order.getCurrency() : "CNY");
        ap.setExchangeRate(order.getExchangeRate() != null ? order.getExchangeRate() : BigDecimal.ONE);
        ap.setOriginalAmount(order.getFinalAmount());
        ap.setTotalAmount(order.getFinalAmount());
        ap.setPaidAmount(BigDecimal.ZERO);
        ap.setUnpaidAmount(order.getFinalAmount());
        ap.setApDate(LocalDate.now());

        // 根据付款条件计算到期日
        int paymentTerm = order.getPaymentTerm() != null ? order.getPaymentTerm() : 30;
        ap.setPaymentTerm(paymentTerm);
        ap.setDueDate(LocalDate.now().plusDays(paymentTerm));
        ap.setStatus("UNPAID");
        ap.setIsOverdue(0);
        ap.setOverdueDays(0);

        this.save(ap);
        log.info("从采购订单生成应付账款: apNo={}, purchaseOrderNo={}", ap.getApNo(), order.getOrderNo());
        return ap;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelPayable(Long id, String reason) {
        AccountPayable ap = this.getById(id);
        if (ap == null) {
            throw new BusinessException("应付账款不存在: id=" + id);
        }
        if ("PAID".equals(ap.getStatus())) {
            throw new BusinessException("已全额付款的账款不能取消");
        }
        if ("PARTIAL".equals(ap.getStatus())) {
            throw new BusinessException("部分付款的账款不能取消，请先处理付款记录");
        }
        ap.setStatus("CANCELLED");
        ap.setRemark(StringUtils.hasText(reason) ? reason : ap.getRemark());
        this.updateById(ap);
        log.info("取消应付账款: apNo={}, reason={}", ap.getApNo(), reason);
    }

    @Override
    public List<PayableAgingVO> agingAnalysis(Long legalEntityId) {
        return baseMapper.selectAgingAnalysis(legalEntityId);
    }

    @Override
    public int refreshOverdueStatus() {
        return baseMapper.updateOverdueStatus();
    }

    @Override
    public List<AccountPayable> getSupplierUnpaidPayables(Long supplierId, Long legalEntityId) {
        LambdaQueryWrapper<AccountPayable> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AccountPayable::getSupplierId, supplierId)
                .in(AccountPayable::getStatus, "UNPAID", "PARTIAL", "OVERDUE");
        if (legalEntityId != null) {
            wrapper.eq(AccountPayable::getLegalEntityId, legalEntityId);
        }
        wrapper.orderByAsc(AccountPayable::getDueDate);
        return this.list(wrapper);
    }

    // ==================== 付款申请 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PaymentApplicationDetailVO createPaymentApplication(PaymentApplicationDTO dto) {
        if (dto.getLegalEntityId() == null) {
            throw new BusinessException("法人主体不能为空");
        }
        if (dto.getSupplierId() == null) {
            throw new BusinessException("供应商不能为空");
        }
        if (dto.getApplyAmount() == null || dto.getApplyAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("申请金额必须大于0");
        }

        PaymentApplication app = new PaymentApplication();
        BeanUtils.copyProperties(dto, app);
        app.setApplicationNo(generateApplicationNo());
        app.setCurrency(StringUtils.hasText(dto.getCurrency()) ? dto.getCurrency() : "CNY");
        app.setApprovalStatus("PENDING");
        app.setPaymentStatus("PENDING");

        paymentApplicationMapper.insert(app);
        log.info("创建付款申请: applicationNo={}, amount={}", app.getApplicationNo(), app.getApplyAmount());

        return getApplicationDetail(app.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveApplication(Long applicationId, Boolean approved, String comment) {
        PaymentApplication app = paymentApplicationMapper.selectById(applicationId);
        if (app == null) {
            throw new BusinessException("付款申请不存在: id=" + applicationId);
        }
        if (!"PENDING".equals(app.getApprovalStatus())) {
            throw new BusinessException("该申请已审批，无需重复操作");
        }

        app.setApprovalStatus(approved ? "APPROVED" : "REJECTED");
        app.setApprovalComment(comment);
        app.setApprovedTime(LocalDateTime.now());
        paymentApplicationMapper.updateById(app);
        log.info("审批付款申请: applicationNo={}, result={}", app.getApplicationNo(), app.getApprovalStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executePayment(PaymentExecuteDTO dto) {
        PaymentApplication app = paymentApplicationMapper.selectById(dto.getApplicationId());
        if (app == null) {
            throw new BusinessException("付款申请不存在: id=" + dto.getApplicationId());
        }
        if (!"APPROVED".equals(app.getApprovalStatus())) {
            throw new BusinessException("付款申请尚未审批通过");
        }

        // 创建付款记录
        PaymentRecord record = new PaymentRecord();
        record.setPaymentNo(generatePaymentNo());
        record.setApplicationId(app.getId());
        record.setApplicationNo(app.getApplicationNo());
        record.setLegalEntityId(app.getLegalEntityId());
        record.setSupplierId(app.getSupplierId());
        record.setSupplierName(app.getSupplierName());
        record.setPaymentAmount(dto.getPaymentAmount());
        record.setCurrency(app.getCurrency());
        record.setPaymentDate(dto.getPaymentDate() != null ? dto.getPaymentDate() : LocalDate.now());
        record.setPaymentMethod(dto.getPaymentMethod());
        record.setPaymentAccount(dto.getPaymentAccount());
        record.setReceivingAccount(dto.getReceivingAccount());
        record.setTransactionRef(dto.getTransactionRef());
        record.setPaymentStatus("SUCCESS");
        record.setAttachmentUrl(dto.getAttachmentUrl());
        record.setRemark(dto.getRemark());
        paymentRecordMapper.insert(record);

        // 更新申请付款状态
        app.setPaymentStatus("PAID");
        paymentApplicationMapper.updateById(app);

        // 更新关联应付账款（按apIds逐个处理）
        if (StringUtils.hasText(app.getApIds())) {
            String[] apIdArr = app.getApIds().split(",");
            BigDecimal remaining = dto.getPaymentAmount();
            for (String apIdStr : apIdArr) {
                if (remaining.compareTo(BigDecimal.ZERO) <= 0) break;
                try {
                    Long apId = Long.parseLong(apIdStr.trim());
                    AccountPayable ap = this.getById(apId);
                    if (ap != null && ap.getUnpaidAmount().compareTo(BigDecimal.ZERO) > 0) {
                        // 更新付款记录的apId（首条）
                        if (record.getApId() == null) {
                            record.setApId(apId);
                            record.setApNo(ap.getApNo());
                            paymentRecordMapper.updateById(record);
                        }
                        BigDecimal pay = remaining.min(ap.getUnpaidAmount());
                        ap.setPaidAmount(ap.getPaidAmount().add(pay));
                        ap.setUnpaidAmount(ap.getUnpaidAmount().subtract(pay));
                        remaining = remaining.subtract(pay);

                        if (ap.getUnpaidAmount().compareTo(BigDecimal.ZERO) == 0) {
                            ap.setStatus("PAID");
                        } else {
                            ap.setStatus("PARTIAL");
                        }
                        this.updateById(ap);
                    }
                } catch (NumberFormatException e) {
                    log.warn("无效的应付账款ID: {}", apIdStr);
                }
            }
        }

        log.info("执行付款完成: paymentNo={}, amount={}", record.getPaymentNo(), dto.getPaymentAmount());
    }

    @Override
    public PaymentApplicationDetailVO getApplicationDetail(Long applicationId) {
        PaymentApplication app = paymentApplicationMapper.selectById(applicationId);
        if (app == null) {
            throw new BusinessException("付款申请不存在: id=" + applicationId);
        }

        PaymentApplicationDetailVO vo = new PaymentApplicationDetailVO();
        BeanUtils.copyProperties(app, vo);

        // 加载关联应付账款
        if (StringUtils.hasText(app.getApIds())) {
            List<AccountPayableDetailVO> apVOs = new ArrayList<>();
            for (String apIdStr : app.getApIds().split(",")) {
                try {
                    Long apId = Long.parseLong(apIdStr.trim());
                    AccountPayable ap = this.getById(apId);
                    if (ap != null) {
                        AccountPayableDetailVO apVO = new AccountPayableDetailVO();
                        BeanUtils.copyProperties(ap, apVO);
                        apVOs.add(apVO);
                    }
                } catch (NumberFormatException e) {
                    log.warn("无效的应付账款ID: {}", apIdStr);
                }
            }
            vo.setRelatedPayables(apVOs);
        }

        // 加载付款记录
        List<PaymentRecord> records = paymentRecordMapper.selectByApplicationId(applicationId);
        List<PaymentRecordVO> recordVOs = records.stream().map(r -> {
            PaymentRecordVO rvo = new PaymentRecordVO();
            BeanUtils.copyProperties(r, rvo);
            return rvo;
        }).collect(Collectors.toList());
        vo.setPaymentRecords(recordVOs);

        return vo;
    }

    @Override
    public IPage<PaymentApplication> pageApplications(Page<PaymentApplication> page,
                                                       Long legalEntityId, Long supplierId, String approvalStatus) {
        LambdaQueryWrapper<PaymentApplication> wrapper = new LambdaQueryWrapper<>();
        if (legalEntityId != null) {
            wrapper.eq(PaymentApplication::getLegalEntityId, legalEntityId);
        }
        if (supplierId != null) {
            wrapper.eq(PaymentApplication::getSupplierId, supplierId);
        }
        if (StringUtils.hasText(approvalStatus)) {
            wrapper.eq(PaymentApplication::getApprovalStatus, approvalStatus);
        }
        wrapper.orderByDesc(PaymentApplication::getCreateTime);
        return paymentApplicationMapper.selectPage(page, wrapper);
    }

    // ==================== 编号生成 ====================

    private String generateApNo() {
        return "AP" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + String.format("%04d", (int) (Math.random() * 9000 + 1000));
    }

    private String generateApplicationNo() {
        return "PAY" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + String.format("%04d", (int) (Math.random() * 9000 + 1000));
    }

    private String generatePaymentNo() {
        return "PMT" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%03d", (int) (Math.random() * 900 + 100));
    }
}
