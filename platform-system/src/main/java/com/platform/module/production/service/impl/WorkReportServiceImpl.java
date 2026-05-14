package com.platform.module.production.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.exception.BusinessException;
import com.platform.module.production.dto.WorkReportRequest;
import com.platform.module.production.entity.ProductionOrder;
import com.platform.module.production.entity.WorkReport;
import com.platform.module.production.mapper.ProductionOrderMapper;
import com.platform.module.production.mapper.WorkReportMapper;
import com.platform.module.production.service.WorkReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 工序报工服务实现类
 *
 * @author platform
 * @since 2026-01-10
 */
@Slf4j
@Service
public class WorkReportServiceImpl implements WorkReportService {

    @Autowired
    private WorkReportMapper reportMapper;

    @Autowired
    private ProductionOrderMapper orderMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createReport(WorkReportRequest request) {
        log.info("创建工序报工，工单ID: {}, 工序: {}", request.getOrderId(), request.getProcessName());

        // 1. 查询生产工单
        ProductionOrder order = orderMapper.selectById(request.getOrderId());
        if (order == null) {
            throw new BusinessException("生产工单不存在");
        }

        // 2. 校验工单状态
        if (order.getStatus() != 3) {
            throw new BusinessException("工单必须处于生产中状态才能报工");
        }

        // 3. 校验数量
        if (request.getUnqualifiedQty() == null) {
            request.setUnqualifiedQty(BigDecimal.ZERO);
        }
        BigDecimal totalQty = request.getQualifiedQty().add(request.getUnqualifiedQty());
        if (totalQty.compareTo(request.getReportQty()) != 0) {
            throw new BusinessException("合格数量+不合格数量必须等于报工数量");
        }

        // 4. 创建报工单
        WorkReport report = new WorkReport();
        BeanUtils.copyProperties(request, report);

        // 生成报工单号: WR + yyyyMMdd + 6位序号
        String reportNo = generateReportNo();
        report.setReportNo(reportNo);
        report.setOrderNo(order.getOrderNo());
        report.setUnit(order.getUnit());
        report.setReportTime(LocalDateTime.now());

        reportMapper.insert(report);
        log.info("工序报工创建成功，报工单号: {}", reportNo);

        return report.getId();
    }

    @Override
    public WorkReport getReportById(Long id) {
        WorkReport report = reportMapper.selectById(id);
        if (report == null) {
            throw new BusinessException("报工单不存在");
        }
        return report;
    }

    @Override
    public IPage<WorkReport> listReports(int current, int size, String orderNo) {
        Page<WorkReport> page = new Page<>(current, size);
        LambdaQueryWrapper<WorkReport> wrapper = new LambdaQueryWrapper<>();

        if (orderNo != null && !orderNo.trim().isEmpty()) {
            wrapper.like(WorkReport::getOrderNo, orderNo);
        }

        wrapper.orderByDesc(WorkReport::getReportTime);
        return reportMapper.selectPage(page, wrapper);
    }

    @Override
    public List<WorkReport> listByOrderId(Long orderId) {
        // 先查询工单获取工单编号
        ProductionOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("生产工单不存在");
        }

        LambdaQueryWrapper<WorkReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkReport::getOrderId, orderId)
                .orderByAsc(WorkReport::getProcessSeq)
                .orderByAsc(WorkReport::getReportTime);

        return reportMapper.selectList(wrapper);
    }

    /**
     * 生成报工单号
     */
    private String generateReportNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = reportMapper.selectCount(new LambdaQueryWrapper<WorkReport>()
                .likeRight(WorkReport::getReportNo, "WR" + dateStr));
        return String.format("WR%s%06d", dateStr, count + 1);
    }
}
