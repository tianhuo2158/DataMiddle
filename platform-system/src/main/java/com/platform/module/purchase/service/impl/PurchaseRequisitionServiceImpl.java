package com.platform.module.purchase.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.exception.BusinessException;
import com.platform.module.purchase.dto.RequisitionApprovalDTO;
import com.platform.module.purchase.dto.RequisitionCreateDTO;
import com.platform.module.purchase.dto.RequisitionItemDTO;
import com.platform.module.purchase.entity.PurchaseApproval;
import com.platform.module.purchase.entity.PurchaseRequisition;
import com.platform.module.purchase.entity.PurchaseRequisitionItem;
import com.platform.module.purchase.mapper.PurchaseApprovalMapper;
import com.platform.module.purchase.mapper.PurchaseRequisitionItemMapper;
import com.platform.module.purchase.mapper.PurchaseRequisitionMapper;
import com.platform.module.purchase.service.PurchaseRequisitionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 采购申请Service实现类
 *
 * @author Platform
 * @date 2026-02-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PurchaseRequisitionServiceImpl extends ServiceImpl<PurchaseRequisitionMapper, PurchaseRequisition>
        implements PurchaseRequisitionService {

    private final PurchaseRequisitionItemMapper itemMapper;
    private final PurchaseApprovalMapper approvalMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createRequisition(RequisitionCreateDTO createDTO) {
        // 1. 生成申请单号
        String requisitionNo = generateRequisitionNo();

        // 2. 计算总金额
        BigDecimal totalAmount = calculateTotalAmount(createDTO.getItems());

        // 3. 创建申请单主表
        PurchaseRequisition requisition = new PurchaseRequisition();
        requisition.setRequisitionNo(requisitionNo);
        requisition.setRequisitionDate(LocalDate.now());
        requisition.setApplicant(createDTO.getApplicant());
        requisition.setDepartment(createDTO.getDepartment());
        requisition.setRequisitionType(createDTO.getRequisitionType());
        requisition.setPriority(createDTO.getPriority());
        requisition.setRequiredDate(createDTO.getRequiredDate());
        requisition.setTotalAmount(totalAmount);
        requisition.setStatus(1); // 草稿状态
        requisition.setApprovalStatus("PENDING");
        requisition.setReason(createDTO.getReason());
        requisition.setRemark(createDTO.getRemark());
        requisition.setLegalEntityId(createDTO.getLegalEntityId());

        this.save(requisition);

        // 4. 创建申请明细
        for (RequisitionItemDTO itemDTO : createDTO.getItems()) {
            PurchaseRequisitionItem item = new PurchaseRequisitionItem();
            item.setRequisitionId(requisition.getId());
            item.setProductId(itemDTO.getProductId());
            item.setProductName(itemDTO.getProductName());
            item.setProductCode(itemDTO.getProductCode());
            item.setSpecification(itemDTO.getSpecification());
            item.setUnit(itemDTO.getUnit());
            item.setQuantity(itemDTO.getQuantity());
            item.setEstimatedPrice(itemDTO.getEstimatedPrice());
            item.setEstimatedAmount(
                    itemDTO.getEstimatedPrice() != null 
                            ? itemDTO.getEstimatedPrice().multiply(new BigDecimal(itemDTO.getQuantity()))
                            : BigDecimal.ZERO
            );
            item.setRequiredDate(itemDTO.getRequiredDate());
            item.setPurpose(itemDTO.getPurpose());
            item.setRemark(itemDTO.getRemark());

            itemMapper.insert(item);
        }

        log.info("创建采购申请成功，申请单号: {}, ID: {}", requisitionNo, requisition.getId());
        return requisition.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitForApproval(Long requisitionId) {
        PurchaseRequisition requisition = this.getById(requisitionId);
        if (requisition == null) {
            throw new BusinessException("采购申请不存在");
        }

        if (requisition.getStatus() != 1) {
            throw new BusinessException("只有草稿状态的申请单才能提交审批");
        }

        // 更新状态为待审批
        requisition.setStatus(2);
        requisition.setApprovalStatus("PENDING");
        this.updateById(requisition);

        // 创建一级审批记录
        PurchaseApproval approval = new PurchaseApproval();
        approval.setRequisitionId(requisitionId);
        approval.setRequisitionNo(requisition.getRequisitionNo());
        approval.setApprovalLevel(1);
        approval.setApprover("manager1"); // 实际应从配置或规则引擎获取
        approval.setApprovalStatus("PENDING");
        approvalMapper.insert(approval);

        log.info("提交采购申请审批成功，申请单ID: {}", requisitionId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approveRequisition(RequisitionApprovalDTO approvalDTO) {
        PurchaseRequisition requisition = this.getById(approvalDTO.getRequisitionId());
        if (requisition == null) {
            throw new BusinessException("采购申请不存在");
        }

        if (requisition.getStatus() != 2 && requisition.getStatus() != 3) {
            throw new BusinessException("只有待审批或审批中的申请单才能审批");
        }

        // 查询当前待审批记录
        LambdaQueryWrapper<PurchaseApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PurchaseApproval::getRequisitionId, approvalDTO.getRequisitionId())
                .eq(PurchaseApproval::getApprovalStatus, "PENDING")
                .orderByAsc(PurchaseApproval::getApprovalLevel);
        PurchaseApproval approval = approvalMapper.selectOne(queryWrapper);

        if (approval == null) {
            throw new BusinessException("未找到待审批记录");
        }

        // 更新审批记录
        approval.setApprovalStatus("APPROVED");
        approval.setApprovalTime(LocalDateTime.now());
        approval.setApprovalComment(approvalDTO.getApprovalComment());
        approvalMapper.updateById(approval);

        // 检查是否还有下一级审批
        boolean hasNextLevel = approval.getApprovalLevel() < 2; // 假设最多2级审批

        if (hasNextLevel) {
            // 创建下一级审批记录
            PurchaseApproval nextApproval = new PurchaseApproval();
            nextApproval.setRequisitionId(requisition.getId());
            nextApproval.setRequisitionNo(requisition.getRequisitionNo());
            nextApproval.setApprovalLevel(approval.getApprovalLevel() + 1);
            nextApproval.setApprover("director1"); // 实际应从配置获取
            nextApproval.setApprovalStatus("PENDING");
            approvalMapper.insert(nextApproval);

            // 更新申请单状态为审批中
            requisition.setStatus(3);
        } else {
            // 全部审批通过，更新申请单状态为已批准
            requisition.setStatus(4);
            requisition.setApprovalStatus("APPROVED");
        }

        this.updateById(requisition);

        log.info("审批采购申请成功，申请单ID: {}, 审批级别: {}", approvalDTO.getRequisitionId(), approval.getApprovalLevel());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean rejectRequisition(RequisitionApprovalDTO approvalDTO) {
        PurchaseRequisition requisition = this.getById(approvalDTO.getRequisitionId());
        if (requisition == null) {
            throw new BusinessException("采购申请不存在");
        }

        // 放宽状态校验：草稿、待审批、审批中都可以拒绝
        if (requisition.getStatus() != 1 && requisition.getStatus() != 2 && requisition.getStatus() != 3) {
            throw new BusinessException("只有草稿、待审批或审批中的申请单才能拒绝");
        }

        // 查询当前待审批记录（如果有的话）
        LambdaQueryWrapper<PurchaseApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PurchaseApproval::getRequisitionId, approvalDTO.getRequisitionId())
                .eq(PurchaseApproval::getApprovalStatus, "PENDING")
                .orderByAsc(PurchaseApproval::getApprovalLevel);
        PurchaseApproval approval = approvalMapper.selectOne(queryWrapper);

        if (approval != null) {
            // 如果有待审批记录，更新为拒绝
            approval.setApprovalStatus("REJECTED");
            approval.setApprovalTime(LocalDateTime.now());
            approval.setApprovalComment(approvalDTO.getApprovalComment());
            approvalMapper.updateById(approval);
        } else {
            // 如果没有待审批记录，创建一条拒绝记录
            PurchaseApproval newApproval = new PurchaseApproval();
            newApproval.setRequisitionId(requisition.getId());
            newApproval.setRequisitionNo(requisition.getRequisitionNo());
            newApproval.setApprovalLevel(1);
            newApproval.setApprover("admin"); // 默认审批人
            newApproval.setApprovalStatus("REJECTED");
            newApproval.setApprovalTime(LocalDateTime.now());
            newApproval.setApprovalComment(approvalDTO.getApprovalComment());
            approvalMapper.insert(newApproval);
        }

        // 更新申请单状态为已拒绝
        requisition.setStatus(5);
        requisition.setApprovalStatus("REJECTED");
        this.updateById(requisition);

        log.info("拒绝采购申请成功，申请单ID: {}", approvalDTO.getRequisitionId());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelRequisition(Long requisitionId) {
        PurchaseRequisition requisition = this.getById(requisitionId);
        if (requisition == null) {
            throw new BusinessException("采购申请不存在");
        }

        if (requisition.getStatus() >= 7) {
            throw new BusinessException("已转订单的申请单不能取消");
        }

        requisition.setStatus(6);
        this.updateById(requisition);

        log.info("取消采购申请成功，申请单ID: {}", requisitionId);
        return true;
    }

    @Override
    public Page<PurchaseRequisition> pageRequisitions(Page<PurchaseRequisition> page, Integer status, String applicant) {
        LambdaQueryWrapper<PurchaseRequisition> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(status != null, PurchaseRequisition::getStatus, status)
                .eq(applicant != null, PurchaseRequisition::getApplicant, applicant)
                .orderByDesc(PurchaseRequisition::getCreateTime);

        return this.page(page, queryWrapper);
    }

    @Override
    public PurchaseRequisition getRequisitionWithItems(Long requisitionId) {
        PurchaseRequisition requisition = this.getById(requisitionId);
        if (requisition == null) {
            return null;
        }

        // 查询明细
        LambdaQueryWrapper<PurchaseRequisitionItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PurchaseRequisitionItem::getRequisitionId, requisitionId);
        List<PurchaseRequisitionItem> items = itemMapper.selectList(queryWrapper);

        // 这里可以将items设置到requisition对象中，需要在PurchaseRequisition中添加transient字段
        log.info("查询采购申请详情成功，申请单ID: {}, 明细数: {}", requisitionId, items.size());

        return requisition;
    }

    /**
     * 生成申请单号
     * 格式: PR+年月日+流水号
     */
    private String generateRequisitionNo() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = this.count() + 1;
        return String.format("PR%s%05d", dateStr, count);
    }

    /**
     * 计算总金额
     */
    private BigDecimal calculateTotalAmount(List<RequisitionItemDTO> items) {
        return items.stream()
                .filter(item -> item.getEstimatedPrice() != null)
                .map(item -> item.getEstimatedPrice().multiply(new BigDecimal(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
