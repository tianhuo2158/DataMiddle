package com.platform.module.purchase.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.purchase.entity.PurchaseReceipt;
import com.platform.module.quality.entity.QualityInspection;
import com.platform.module.quality.mapper.QualityInspectionMapper;
import com.platform.module.purchase.mapper.PurchaseReceiptMapper;
import com.platform.module.purchase.service.QualityInspectionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 质检单Service实现
 *
 * @author CodeBuddy
 * @date 2026-02-11
 */
@Slf4j
@Service("purchaseQualityInspectionService")
public class QualityInspectionServiceImpl extends ServiceImpl<QualityInspectionMapper, QualityInspection> 
        implements QualityInspectionService {

    @Resource
    private QualityInspectionMapper inspectionMapper;

    @Resource
    private PurchaseReceiptMapper receiptMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createInspection(Long receiptId) {
        // 查询收货单
        PurchaseReceipt receipt = receiptMapper.selectById(receiptId);
        if (receipt == null) {
            throw new RuntimeException("收货单不存在");
        }

        // 检查是否已创建质检单（通过批次号关联）
        LambdaQueryWrapper<QualityInspection> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(QualityInspection::getBatchNo, receipt.getReceiptNo())
                    .eq(QualityInspection::getInspectionType, 1); // 采购入库质检
        QualityInspection exists = inspectionMapper.selectOne(queryWrapper);
        if (exists != null) {
            throw new RuntimeException("该收货单已创建质检单");
        }

        // 创建质检单
        QualityInspection inspection = new QualityInspection();
        inspection.setInspectionNo(generateInspectionNo());
        inspection.setBatchNo(receipt.getReceiptNo()); // 使用收货单号作为批次号
        inspection.setInspectionType(1); // 采购入库
        inspection.setProductId(1L); // 示例商品ID
        inspection.setWarehouseId(receipt.getWarehouseId());
        inspection.setInspectionQty(receipt.getReceivedQuantity() != null ? receipt.getReceivedQuantity() : BigDecimal.ZERO);
        inspection.setQualifiedQty(BigDecimal.ZERO);
        inspection.setUnqualifiedQty(BigDecimal.ZERO);
        inspection.setInspectionStatus(1); // 待质检
        inspection.setCreateBy("admin");

        boolean saved = this.save(inspection);
        if (saved) {
            log.info("创建质检单成功，质检单号: {}, 收货单ID: {}", inspection.getInspectionNo(), receiptId);
            return inspection.getInspectionId(); // 使用正确的主键字段
        }
        throw new RuntimeException("创建质检单失败");
    }

    @Override
    public IPage<QualityInspection> queryInspections(Page<QualityInspection> page, Integer status) {
        LambdaQueryWrapper<QualityInspection> queryWrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            queryWrapper.eq(QualityInspection::getInspectionStatus, status);
        }

        queryWrapper.orderByDesc(QualityInspection::getCreateTime);
        return this.page(page, queryWrapper);
    }

    @Override
    public QualityInspection getInspectionDetail(Long id) {
        QualityInspection inspection = this.getById(id);
        if (inspection == null) {
            throw new RuntimeException("质检单不存在");
        }
        return inspection;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void passInspection(Long id, String remarks) {
        QualityInspection inspection = this.getById(id);
        if (inspection == null) {
            throw new RuntimeException("质检单不存在");
        }

        if (inspection.getInspectionStatus() != 1 && inspection.getInspectionStatus() != 2) {
            throw new RuntimeException("只有待质检或质检中的单据才能通过质检");
        }

        // 更新质检单状态
        inspection.setInspectionStatus(3); // 已完成
        inspection.setAuditResult(1); // 通过
        inspection.setQualifiedQty(inspection.getInspectionQty());
        inspection.setUnqualifiedQty(BigDecimal.ZERO);
        inspection.setAuditRemark(remarks);
        inspection.setInspectionTime(LocalDateTime.now());
        inspection.setUpdateBy("admin");

        boolean updated = this.updateById(inspection);
        if (updated) {
            log.info("质检通过成功，质检单ID: {}", id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectInspection(Long id, String reason) {
        QualityInspection inspection = this.getById(id);
        if (inspection == null) {
            throw new RuntimeException("质检单不存在");
        }

        if (inspection.getInspectionStatus() != 1 && inspection.getInspectionStatus() != 2) {
            throw new RuntimeException("只有待质检或质检中的单据才能拒绝质检");
        }

        // 更新质检单状态
        inspection.setInspectionStatus(3); // 已完成
        inspection.setAuditResult(2); // 不通过
        inspection.setUnqualifiedQty(inspection.getInspectionQty());
        inspection.setQualifiedQty(BigDecimal.ZERO);
        inspection.setAuditRemark(reason);
        inspection.setInspectionTime(LocalDateTime.now());
        inspection.setUpdateBy("admin");

        boolean updated = this.updateById(inspection);
        if (updated) {
            log.info("质检拒绝成功，质检单ID: {}", id);
            
            // 通过批次号查找收货单并更新状态（如果需要）
            String batchNo = inspection.getBatchNo();
            if (batchNo != null && inspection.getInspectionType() == 1) {
                LambdaQueryWrapper<PurchaseReceipt> receiptQuery = new LambdaQueryWrapper<>();
                receiptQuery.eq(PurchaseReceipt::getReceiptNo, batchNo);
                PurchaseReceipt receipt = receiptMapper.selectOne(receiptQuery);
                if (receipt != null) {
                    receipt.setQualityCheckStatus("REJECTED");
                    receiptMapper.updateById(receipt);
                    log.info("更新收货单质检状态为拒绝，收货单号: {}", batchNo);
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleDefective(Long id, Integer handleType, String remarks) {
        QualityInspection inspection = this.getById(id);
        if (inspection == null) {
            throw new RuntimeException("质检单不存在");
        }

        // 验证处理类型
        if (handleType == null || handleType < 1 || handleType > 3) {
            throw new RuntimeException("无效的处理类型");
        }

        // 处理不合格品
        switch (handleType) {
            case 1: // 退货
                log.info("创建退货单，质检单ID: {}", id);
                inspection.setInspectionStatus(4); // 待退货
                break;
            case 2: // 降价
                log.info("调整采购价格，质检单ID: {}", id);
                inspection.setInspectionStatus(3); // 已完成
                break;
            case 3: // 报废
                log.info("创建报废单，质检单ID: {}", id);
                inspection.setInspectionStatus(5); // 已报废
                break;
        }

        inspection.setAuditRemark(remarks);
        inspection.setUpdateBy("admin");

        boolean updated = this.updateById(inspection);
        if (updated) {
            log.info("处理不合格品成功，质检单ID: {}, 处理方式: {}", id, handleType);
        }
    }

    @Override
    public Map<String, Object> getInspectionStatistics(Long supplierId, String startDate, String endDate) {
        Map<String, Object> result = new HashMap<>();

        // 构建查询条件
        LambdaQueryWrapper<QualityInspection> queryWrapper = new LambdaQueryWrapper<>();
        
        // 按供应商筛选（通过关联收货单）
        if (supplierId != null) {
            // TODO: 需要联表查询或增加供应商字段
            log.warn("供应商筛选功能待实现");
        }
        
        // 按日期范围筛选
        if (startDate != null && endDate != null) {
            queryWrapper.between(QualityInspection::getCreateTime, 
                                LocalDateTime.parse(startDate + " 00:00:00", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                                LocalDateTime.parse(endDate + " 23:59:59", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }

        List<QualityInspection> inspections = this.list(queryWrapper);

        // 统计数据
        long totalCount = inspections.size();
        long pendingCount = inspections.stream()
                .filter(i -> i.getInspectionStatus() == 1)
                .count();
        long processingCount = inspections.stream()
                .filter(i -> i.getInspectionStatus() == 2)
                .count();
        long completedCount = inspections.stream()
                .filter(i -> i.getInspectionStatus() == 3)
                .count();
        long qualifiedCount = inspections.stream()
                .filter(i -> i.getInspectionStatus() == 3 && i.getAuditResult() != null && i.getAuditResult() == 1)
                .count();

        // 计算合格率
        double qualificationRate = completedCount > 0 ? (double) qualifiedCount / completedCount * 100 : 0;

        result.put("totalCount", totalCount);
        result.put("pendingCount", pendingCount);
        result.put("processingCount", processingCount);
        result.put("completedCount", completedCount);
        result.put("qualifiedCount", qualifiedCount);
        result.put("qualificationRate", String.format("%.2f", qualificationRate) + "%");

        return result;
    }

    /**
     * 生成质检单号
     */
    private String generateInspectionNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = this.count();
        return "QI" + date + String.format("%04d", count + 1);
    }
}
