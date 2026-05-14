package com.platform.module.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.exception.BusinessException;
import com.platform.module.finance.dto.AccountReceivableQueryDTO;
import com.platform.module.finance.dto.CollectionRecordDTO;
import com.platform.module.finance.entity.AccountReceivable;
import com.platform.module.finance.entity.CollectionRecord;
import com.platform.module.finance.mapper.AccountReceivableMapper;
import com.platform.module.finance.mapper.CollectionRecordMapper;
import com.platform.module.finance.service.AccountReceivableService;
import com.platform.module.finance.vo.AccountReceivableDetailVO;
import com.platform.module.finance.vo.CollectionRecordVO;
import com.platform.module.finance.vo.ReceivableAgingVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 应收账款服务实现类
 *
 * @author platform
 * @since 2026-03-27
 */
@Slf4j
@Service
public class AccountReceivableServiceImpl extends ServiceImpl<AccountReceivableMapper, AccountReceivable>
        implements AccountReceivableService {

    @Autowired
    private CollectionRecordMapper collectionRecordMapper;

    // ======================= 台账查询 =======================

    @Override
    public IPage<AccountReceivable> pageList(Page<AccountReceivable> page, AccountReceivableQueryDTO query) {
        return baseMapper.selectReceivablePage(page, query);
    }

    @Override
    public AccountReceivableDetailVO getDetail(Long id) {
        AccountReceivable ar = this.getById(id);
        if (ar == null) {
            throw new BusinessException("应收账款不存在: id=" + id);
        }
        AccountReceivableDetailVO vo = new AccountReceivableDetailVO();
        BeanUtils.copyProperties(ar, vo);

        // 加载收款记录
        List<CollectionRecord> records = collectionRecordMapper.selectByArId(id);
        List<CollectionRecordVO> recordVOs = records.stream().map(r -> {
            CollectionRecordVO rvo = new CollectionRecordVO();
            BeanUtils.copyProperties(r, rvo);
            return rvo;
        }).collect(Collectors.toList());
        vo.setCollectionRecords(recordVOs);
        return vo;
    }

    // ======================= 收款登记 =======================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordCollection(CollectionRecordDTO dto) {
        AccountReceivable ar = this.getById(dto.getArId());
        if (ar == null) {
            throw new BusinessException("应收账款不存在: id=" + dto.getArId());
        }
        if ("PAID".equals(ar.getStatus()) || "WRITTEN_OFF".equals(ar.getStatus()) || "CANCELLED".equals(ar.getStatus())) {
            throw new BusinessException("该应收账款状态为[" + ar.getStatus() + "]，无法再次收款");
        }
        if (dto.getCollectionAmount().compareTo(ar.getOutstanding()) > 0) {
            throw new BusinessException("收款金额(" + dto.getCollectionAmount() +
                    ")不能超过待收余额(" + ar.getOutstanding() + ")");
        }

        // 生成收款流水号
        String collectionNo = "COL" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + String.format("%03d", System.currentTimeMillis() % 1000);

        // 保存收款记录
        CollectionRecord record = new CollectionRecord();
        BeanUtils.copyProperties(dto, record);
        record.setCollectionNo(collectionNo);
        record.setArId(ar.getId());
        record.setArNo(ar.getArNo());
        record.setCustomerId(ar.getCustomerId());
        record.setCustomerName(ar.getCustomerName());
        collectionRecordMapper.insert(record);

        // 更新应收账款金额和状态
        BigDecimal newReceived = ar.getReceivedAmount().add(dto.getCollectionAmount());
        BigDecimal newOutstanding = ar.getInvoiceAmount().subtract(newReceived);
        ar.setReceivedAmount(newReceived);
        ar.setOutstanding(newOutstanding);

        if (newOutstanding.compareTo(BigDecimal.ZERO) <= 0) {
            ar.setStatus("PAID");
        } else {
            ar.setStatus("PARTIAL");
        }
        this.updateById(ar);
        log.info("收款登记成功: arNo={}, collectionNo={}, amount={}", ar.getArNo(), collectionNo, dto.getCollectionAmount());
    }

    // ======================= 逾期刷新 =======================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int refreshOverdueStatus() {
        LocalDate today = LocalDate.now();
        List<AccountReceivable> pendingList = this.list(new LambdaQueryWrapper<AccountReceivable>()
                .in(AccountReceivable::getStatus, "UNPAID", "PARTIAL"));

        AtomicInteger updatedCount = new AtomicInteger(0);
        pendingList.forEach(ar -> {
            boolean overdue = ar.getDueDate() != null && today.isAfter(ar.getDueDate());
            int days = overdue ? (int) (today.toEpochDay() - ar.getDueDate().toEpochDay()) : 0;
            boolean changed = false;

            if (overdue && ar.getIsOverdue() != 1) {
                ar.setIsOverdue(1);
                ar.setStatus("OVERDUE");
                changed = true;
            } else if (!overdue && ar.getIsOverdue() == 1) {
                ar.setIsOverdue(0);
                ar.setStatus("UNPAID".equals(ar.getStatus()) ? "UNPAID" : "PARTIAL");
                changed = true;
            }
            if (ar.getOverdueDays() == null || ar.getOverdueDays() != days) {
                ar.setOverdueDays(days);
                changed = true;
            }
            if (changed) {
                this.updateById(ar);
                updatedCount.incrementAndGet();
            }
        });
        log.info("逾期状态刷新完成，更新 {} 条记录", updatedCount.get());
        return updatedCount.get();
    }

    // ======================= 账龄分析 =======================

    @Override
    public ReceivableAgingVO agingAnalysis(Long legalEntityId) {
        LambdaQueryWrapper<AccountReceivable> wrapper = new LambdaQueryWrapper<AccountReceivable>()
                .in(AccountReceivable::getStatus, "UNPAID", "PARTIAL", "OVERDUE")
                .gt(AccountReceivable::getOutstanding, BigDecimal.ZERO);
        if (legalEntityId != null) {
            wrapper.eq(AccountReceivable::getLegalEntityId, legalEntityId);
        }
        List<AccountReceivable> list = this.list(wrapper);

        ReceivableAgingVO vo = new ReceivableAgingVO();
        LocalDate today = LocalDate.now();

        // 按客户分组统计
        Map<Long, List<AccountReceivable>> byCustomer = list.stream()
                .collect(Collectors.groupingBy(AccountReceivable::getCustomerId));

        List<ReceivableAgingVO.CustomerAgingItem> details = new ArrayList<>();

        for (Map.Entry<Long, List<AccountReceivable>> entry : byCustomer.entrySet()) {
            ReceivableAgingVO.CustomerAgingItem item = new ReceivableAgingVO.CustomerAgingItem();
            item.setCustomerId(entry.getKey());
            item.setCustomerName(entry.getValue().get(0).getCustomerName());

            for (AccountReceivable ar : entry.getValue()) {
                long ageDays = ar.getInvoiceDate() != null
                        ? today.toEpochDay() - ar.getInvoiceDate().toEpochDay() : 0;
                BigDecimal amt = ar.getOutstanding();

                if (ageDays <= 30) {
                    item.setAmount0to30(item.getAmount0to30().add(amt));
                    vo.setAmount0to30(vo.getAmount0to30().add(amt));
                    vo.setCount0to30(vo.getCount0to30() + 1);
                } else if (ageDays <= 60) {
                    item.setAmount31to60(item.getAmount31to60().add(amt));
                    vo.setAmount31to60(vo.getAmount31to60().add(amt));
                    vo.setCount31to60(vo.getCount31to60() + 1);
                } else if (ageDays <= 90) {
                    item.setAmount61to90(item.getAmount61to90().add(amt));
                    vo.setAmount61to90(vo.getAmount61to90().add(amt));
                    vo.setCount61to90(vo.getCount61to90() + 1);
                } else {
                    item.setAmountOver90(item.getAmountOver90().add(amt));
                    vo.setAmountOver90(vo.getAmountOver90().add(amt));
                    vo.setCountOver90(vo.getCountOver90() + 1);
                }
                item.setTotal(item.getTotal().add(amt));
                vo.setTotalOutstanding(vo.getTotalOutstanding().add(amt));
            }
            details.add(item);
        }

        details.sort((a, b) -> b.getTotal().compareTo(a.getTotal()));
        vo.setDetails(details);
        return vo;
    }

    // ======================= 对账 & 核销 =======================

    @Override
    public List<AccountReceivable> customerReconcile(Long customerId, Long legalEntityId) {
        return baseMapper.selectByCustomerId(customerId, legalEntityId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void writeOff(Long id, String remark) {
        AccountReceivable ar = this.getById(id);
        if (ar == null) {
            throw new BusinessException("应收账款不存在: id=" + id);
        }
        if ("WRITTEN_OFF".equals(ar.getStatus())) {
            throw new BusinessException("该应收账款已核销，请勿重复操作");
        }
        ar.setStatus("WRITTEN_OFF");
        if (remark != null) {
            ar.setRemark(remark);
        }
        this.updateById(ar);
        log.info("应收账款已核销: arNo={}", ar.getArNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id, String reason) {
        AccountReceivable ar = this.getById(id);
        if (ar == null) {
            throw new BusinessException("应收账款不存在: id=" + id);
        }
        if ("PAID".equals(ar.getStatus())) {
            throw new BusinessException("已付款的应收账款不能取消");
        }
        ar.setStatus("WRITTEN_OFF");
        ar.setRemark("取消原因: " + (reason != null ? reason : "无"));
        this.updateById(ar);
        log.info("应收账款已取消: arNo={}", ar.getArNo());
    }
}
