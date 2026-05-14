package com.platform.module.crm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.crm.entity.B2bContract;
import com.platform.module.crm.mapper.B2bContractMapper;
import com.platform.module.crm.service.B2bContractService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * B2B合同服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class B2bContractServiceImpl extends ServiceImpl<B2bContractMapper, B2bContract>
        implements B2bContractService {

    @Override
    public IPage<B2bContract> pageList(Page<B2bContract> page, Long customerId,
                                        Integer status, Integer contractType, String keyword) {
        LambdaQueryWrapper<B2bContract> wrapper = new LambdaQueryWrapper<>();
        if (customerId != null) {
            wrapper.eq(B2bContract::getCustomerId, customerId);
        }
        if (status != null) {
            wrapper.eq(B2bContract::getStatus, status);
        }
        if (contractType != null) {
            wrapper.eq(B2bContract::getContractType, contractType);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(B2bContract::getContractNo, keyword)
                    .or().like(B2bContract::getContractName, keyword)
                    .or().like(B2bContract::getCustomerName, keyword));
        }
        wrapper.orderByDesc(B2bContract::getSignDate);
        return page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createContract(B2bContract contract) {
        // 生成合同编号
        String contractNo = "CON" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + String.format("%06d", (long) (Math.random() * 1000000));
        contract.setContractNo(contractNo);
        if (contract.getStatus() == null) {
            contract.setStatus(1); // 草稿
        }
        if (contract.getFulfilledAmount() == null) {
            contract.setFulfilledAmount(BigDecimal.ZERO);
        }
        if (contract.getFulfillRate() == null) {
            contract.setFulfillRate(BigDecimal.ZERO);
        }
        if (contract.getRenewCount() == null) {
            contract.setRenewCount(0);
        }
        save(contract);
        return contract.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateContract(B2bContract contract) {
        B2bContract existing = getById(contract.getId());
        if (existing == null) {
            throw new RuntimeException("合同不存在: id=" + contract.getId());
        }
        return updateById(contract);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean terminateContract(Long id, String reason) {
        B2bContract contract = getById(id);
        if (contract == null) {
            throw new RuntimeException("合同不存在: id=" + id);
        }
        contract.setStatus(5); // 已终止
        if (StringUtils.hasText(reason)) {
            contract.setRemark((contract.getRemark() != null ? contract.getRemark() + " | " : "")
                    + "Terminated: " + reason);
        }
        return updateById(contract);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long renewContract(Long id) {
        B2bContract original = getById(id);
        if (original == null) {
            throw new RuntimeException("合同不存在: id=" + id);
        }
        // 生成续签合同
        B2bContract renewal = new B2bContract();
        renewal.setCustomerId(original.getCustomerId());
        renewal.setCustomerCode(original.getCustomerCode());
        renewal.setCustomerName(original.getCustomerName());
        renewal.setContractName(original.getContractName() + " (Renewal)");
        renewal.setContractType(original.getContractType());
        renewal.setSignDate(LocalDate.now());
        // 新合同从原合同到期日开始
        renewal.setStartDate(original.getEndDate());
        renewal.setEndDate(original.getEndDate().plusYears(1));
        renewal.setContractAmount(original.getContractAmount());
        renewal.setFulfilledAmount(BigDecimal.ZERO);
        renewal.setFulfillRate(BigDecimal.ZERO);
        renewal.setPaymentTerms(original.getPaymentTerms());
        renewal.setDeliveryTerms(original.getDeliveryTerms());
        renewal.setStatus(1); // 草稿
        renewal.setOurSigner(original.getOurSigner());
        renewal.setTheirSigner(original.getTheirSigner());
        renewal.setAutoRenew(original.getAutoRenew());
        renewal.setRenewCount(original.getRenewCount() + 1);
        renewal.setParentContractNo(original.getContractNo());

        createContract(renewal);

        // 原合同标记为已完成
        original.setStatus(3);
        updateById(original);

        log.info("[CRM] Contract renewed: {} -> {}", original.getContractNo(), renewal.getContractNo());
        return renewal.getId();
    }

    @Override
    public List<B2bContract> queryExpiringContracts(int days) {
        LocalDate deadline = LocalDate.now().plusDays(days);
        return list(new LambdaQueryWrapper<B2bContract>()
                .eq(B2bContract::getStatus, 2) // 执行中
                .le(B2bContract::getEndDate, deadline)
                .ge(B2bContract::getEndDate, LocalDate.now())
                .orderByAsc(B2bContract::getEndDate));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateFulfillment(Long id, BigDecimal amount) {
        B2bContract contract = getById(id);
        if (contract == null) {
            throw new RuntimeException("合同不存在: id=" + id);
        }
        BigDecimal newFulfilled = contract.getFulfilledAmount().add(amount);
        contract.setFulfilledAmount(newFulfilled);
        if (contract.getContractAmount().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal rate = newFulfilled.multiply(new BigDecimal("100"))
                    .divide(contract.getContractAmount(), 2, RoundingMode.HALF_UP);
            contract.setFulfillRate(rate);
            // 自动更新状态
            if (rate.compareTo(new BigDecimal("100")) >= 0) {
                contract.setStatus(3); // 已完成
            }
        }
        return updateById(contract);
    }
}
