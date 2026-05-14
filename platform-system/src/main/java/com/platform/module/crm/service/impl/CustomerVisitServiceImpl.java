package com.platform.module.crm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.crm.entity.CustomerVisit;
import com.platform.module.crm.mapper.CustomerVisitMapper;
import com.platform.module.crm.service.CustomerVisitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 客户拜访记录服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerVisitServiceImpl extends ServiceImpl<CustomerVisitMapper, CustomerVisit>
        implements CustomerVisitService {

    @Override
    public IPage<CustomerVisit> pageList(Page<CustomerVisit> page, Long customerId,
                                          Integer visitType, Integer status, String visitor) {
        LambdaQueryWrapper<CustomerVisit> wrapper = new LambdaQueryWrapper<>();
        if (customerId != null) {
            wrapper.eq(CustomerVisit::getCustomerId, customerId);
        }
        if (visitType != null) {
            wrapper.eq(CustomerVisit::getVisitType, visitType);
        }
        if (status != null) {
            wrapper.eq(CustomerVisit::getStatus, status);
        }
        if (StringUtils.hasText(visitor)) {
            wrapper.like(CustomerVisit::getVisitor, visitor);
        }
        wrapper.orderByDesc(CustomerVisit::getVisitTime);
        return page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createVisit(CustomerVisit visit) {
        // 生成拜访单号
        String visitNo = "VIS" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", (long) (Math.random() * 10000));
        visit.setVisitNo(visitNo);
        if (visit.getStatus() == null) {
            visit.setStatus(1); // 计划中
        }
        save(visit);
        return visit.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completeVisit(CustomerVisit visit) {
        CustomerVisit existing = getById(visit.getId());
        if (existing == null) {
            throw new RuntimeException("拜访记录不存在: id=" + visit.getId());
        }
        visit.setStatus(2); // 已完成
        return updateById(visit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelVisit(Long id, String reason) {
        CustomerVisit visit = getById(id);
        if (visit == null) {
            throw new RuntimeException("拜访记录不存在: id=" + id);
        }
        visit.setStatus(3); // 已取消
        visit.setOutcome("Cancelled: " + (reason != null ? reason : ""));
        return updateById(visit);
    }

    @Override
    public long countByCustomerId(Long customerId) {
        return count(new LambdaQueryWrapper<CustomerVisit>()
                .eq(CustomerVisit::getCustomerId, customerId));
    }
}
