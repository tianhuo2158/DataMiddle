package com.platform.module.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.common.exception.BusinessException;
import com.platform.module.inventory.entity.BatchInfo;
import com.platform.module.inventory.entity.BatchTrace;
import com.platform.module.inventory.mapper.BatchMapper;
import com.platform.module.inventory.mapper.BatchTraceMapper;
import com.platform.module.inventory.service.BatchTraceService;
import com.platform.module.inventory.vo.BatchFullTraceVO;
import com.platform.module.inventory.vo.BatchTraceVO;
import com.platform.module.masterdata.entity.Customer;
import com.platform.module.masterdata.mapper.CustomerMapper;
import com.platform.module.sales.entity.SalesDelivery;
import com.platform.module.sales.entity.SalesDeliveryItem;
import com.platform.module.sales.entity.SalesOrder;
import com.platform.module.sales.mapper.SalesDeliveryItemMapper;
import com.platform.module.sales.mapper.SalesDeliveryMapper;
import com.platform.module.sales.mapper.SalesOrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 批次追溯服务实现
 *
 * @author platform
 * @since 2026-01-09
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BatchTraceServiceImpl implements BatchTraceService {

    private final BatchMapper batchMapper;
    private final BatchTraceMapper batchTraceMapper;
    private final SalesDeliveryMapper salesDeliveryMapper;
    private final SalesDeliveryItemMapper salesDeliveryItemMapper;
    private final SalesOrderMapper salesOrderMapper;
    private final CustomerMapper customerMapper;

    @Override
    public BatchFullTraceVO getFullTrace(String batchNo) {
        log.info("获取批次全链路追溯: batchNo={}", batchNo);

        // 1. 查询批次基本信息
        BatchInfo batchInfo = batchMapper.selectOne(
            new LambdaQueryWrapper<BatchInfo>()
                .eq(BatchInfo::getBatchNo, batchNo)
        );

        if (batchInfo == null) {
            throw new BusinessException("批次不存在: " + batchNo);
        }

        BatchFullTraceVO fullTrace = new BatchFullTraceVO();
        
        // 2. 设置批次基本信息
        fullTrace.setBatchNo(batchInfo.getBatchNo());
        fullTrace.setProductId(batchInfo.getProductId());
        fullTrace.setProductCode(batchInfo.getProductCode());
        fullTrace.setProductName(batchInfo.getProductName());
        fullTrace.setInboundQty(batchInfo.getInboundQty());
        fullTrace.setAvailableQty(batchInfo.getAvailableQty());
        fullTrace.setOutboundQty(batchInfo.getOutboundQty());
        fullTrace.setInboundDate(batchInfo.getInboundDate());
        fullTrace.setProductionDate(batchInfo.getProductionDate());
        fullTrace.setExpiryDate(batchInfo.getExpiryDate());
        fullTrace.setStatus(batchInfo.getStatus());
        fullTrace.setStatusName(getStatusName(batchInfo.getStatus()));

        // 3. 查询采购信息
        if (batchInfo.getPurchaseOrderNo() != null) {
            fullTrace.setPurchaseInfo(buildPurchaseInfo(batchInfo));
        }

        // 4. 查询生产信息
        fullTrace.setProductionInfo(buildProductionInfo(batchNo));

        // 5. 查询质检信息
        fullTrace.setQualityInfoList(buildQualityInfoList(batchNo));

        // 6. 查询库存流转记录
        fullTrace.setInventoryMovements(buildInventoryMovements(batchNo));

        // 7. 查询销售出库记录
        fullTrace.setSalesDeliveries(buildSalesDeliveries(batchNo));

        // 8. 查询所有追溯记录
        fullTrace.setTraceRecords(getTraceRecords(batchNo));

        log.info("批次全链路追溯查询完成: batchNo={}", batchNo);
        return fullTrace;
    }

    @Override
    public List<BatchTraceVO> getTraceRecords(String batchNo) {
        log.info("查询批次追溯记录: batchNo={}", batchNo);
        
        List<BatchTrace> traces = batchTraceMapper.selectList(
            new LambdaQueryWrapper<BatchTrace>()
                .eq(BatchTrace::getBatchNo, batchNo)
                .orderByAsc(BatchTrace::getOperationTime)
        );

        return traces.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    @Override
    public List<BatchTraceVO> traceSource(String batchNo) {
        log.info("追溯商品来源: batchNo={}", batchNo);
        
        // 查询入库类追溯记录 (类型1-入库)
        List<BatchTrace> traces = batchTraceMapper.selectList(
            new LambdaQueryWrapper<BatchTrace>()
                .eq(BatchTrace::getBatchNo, batchNo)
                .eq(BatchTrace::getTraceType, 1)
                .orderByAsc(BatchTrace::getOperationTime)
        );

        return traces.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    @Override
    public List<BatchTraceVO> traceDestination(String batchNo) {
        log.info("追溯商品去向: batchNo={}", batchNo);
        
        // 查询出库类追溯记录 (类型2-出库)
        List<BatchTrace> traces = batchTraceMapper.selectList(
            new LambdaQueryWrapper<BatchTrace>()
                .eq(BatchTrace::getBatchNo, batchNo)
                .eq(BatchTrace::getTraceType, 2)
                .orderByAsc(BatchTrace::getOperationTime)
        );

        return traces.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addTraceRecord(String batchNo, Integer traceType, String docType, 
                              String docNo, BigDecimal quantity, String operator, String remark) {
        log.info("记录追溯信息: batchNo={}, traceType={}, docNo={}", batchNo, traceType, docNo);

        BatchTrace trace = new BatchTrace();
        trace.setBatchNo(batchNo);
        trace.setTraceType(traceType);
        trace.setRelatedDocType(docType);
        trace.setRelatedDocNo(docNo);
        trace.setQuantity(quantity);
        trace.setOperationTime(LocalDateTime.now());
        trace.setOperator(operator);
        trace.setRemark(remark);
        trace.setCreateTime(LocalDateTime.now());

        batchTraceMapper.insert(trace);
        log.info("追溯记录已保存: id={}", trace.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAddTraceRecords(List<String> batchNos, Integer traceType, String docType, 
                                    String docNo, String operator, String remark) {
        log.info("批量记录追溯信息: batchCount={}, docNo={}", batchNos.size(), docNo);

        LocalDateTime now = LocalDateTime.now();
        for (String batchNo : batchNos) {
            BatchTrace trace = new BatchTrace();
            trace.setBatchNo(batchNo);
            trace.setTraceType(traceType);
            trace.setRelatedDocType(docType);
            trace.setRelatedDocNo(docNo);
            trace.setQuantity(BigDecimal.ZERO); // 批量记录时数量由业务方法设置
            trace.setOperationTime(now);
            trace.setOperator(operator);
            trace.setRemark(remark);
            trace.setCreateTime(now);

            batchTraceMapper.insert(trace);
        }

        log.info("批量追溯记录已保存: count={}", batchNos.size());
    }

    @Override
    public byte[] generateTraceReport(String batchNo) {
        log.info("生成追溯报告: batchNo={}", batchNo);
        
        // TODO: 实现PDF报告生成
        // 1. 查询全链路追溯信息
        BatchFullTraceVO fullTrace = getFullTrace(batchNo);
        
        // 2. 使用PDF库(如iText、Apache PDFBox)生成PDF
        // 3. 返回PDF字节数组
        
        throw new BusinessException("追溯报告生成功能待实现");
    }

    @Override
    public byte[] exportTraceToExcel(String batchNo) {
        log.info("导出追溯记录: batchNo={}", batchNo);
        
        // TODO: 实现Excel导出
        // 1. 查询追溯记录
        List<BatchTraceVO> traces = getTraceRecords(batchNo);
        
        // 2. 使用Excel库(如EasyExcel、Apache POI)生成Excel
        // 3. 返回Excel字节数组
        
        throw new BusinessException("Excel导出功能待实现");
    }

    // ========== 私有辅助方法 ==========

    /**
     * 转换为VO对象
     */
    private BatchTraceVO convertToVO(BatchTrace trace) {
        BatchTraceVO vo = new BatchTraceVO();
        vo.setId(trace.getId());
        vo.setBatchNo(trace.getBatchNo());
        vo.setTraceType(trace.getTraceType());
        vo.setTraceTypeName(getTraceTypeName(trace.getTraceType()));
        vo.setRelatedDocType(trace.getRelatedDocType());
        vo.setRelatedDocNo(trace.getRelatedDocNo());
        vo.setQuantity(trace.getQuantity());
        vo.setOperationTime(trace.getOperationTime());
        vo.setOperator(trace.getOperator());
        vo.setRemark(trace.getRemark());
        return vo;
    }

    /**
     * 构建采购信息
     */
    private BatchFullTraceVO.PurchaseInfo buildPurchaseInfo(BatchInfo batchInfo) {
        // TODO: 从采购订单表查询详细信息
        BatchFullTraceVO.PurchaseInfo info = new BatchFullTraceVO.PurchaseInfo();
        info.setOrderNo(batchInfo.getPurchaseOrderNo());
        info.setSupplierId(batchInfo.getSupplierId());
        info.setQuantity(batchInfo.getInboundQty());
        info.setUnitCost(batchInfo.getUnitCost());
        info.setTotalCost(batchInfo.getInboundQty().multiply(batchInfo.getUnitCost()));
        info.setReceiptDate(batchInfo.getInboundDate());
        return info;
    }

    /**
     * 构建生产信息
     */
    private BatchFullTraceVO.ProductionInfo buildProductionInfo(String batchNo) {
        // TODO: 从生产订单表查询
        return null;
    }

    /**
     * 构建质检信息列表
     */
    private List<BatchFullTraceVO.QualityInfo> buildQualityInfoList(String batchNo) {
        // TODO: 从质检记录表查询
        return new ArrayList<>();
    }

    /**
     * 构建库存流转记录
     */
    private List<BatchFullTraceVO.InventoryMovement> buildInventoryMovements(String batchNo) {
        // TODO: 从调拨、盘点记录表查询
        return new ArrayList<>();
    }

    /**
     * 构建销售出库记录
     */
    private List<BatchFullTraceVO.SalesDelivery> buildSalesDeliveries(String batchNo) {
        // 查询使用该批次的出库单明细
        List<SalesDeliveryItem> deliveryItems = salesDeliveryItemMapper.selectList(
            new LambdaQueryWrapper<SalesDeliveryItem>()
                .eq(SalesDeliveryItem::getBatchNo, batchNo)
        );

        if (deliveryItems.isEmpty()) {
            return new ArrayList<>();
        }

        // 组装追溯信息
        return deliveryItems.stream().map(item -> {
            try {
                // 查询出库单
                SalesDelivery delivery = salesDeliveryMapper.selectById(item.getDeliveryId());
                if (delivery == null) {
                    return null;
                }

                // 查询订单
                SalesOrder order = salesOrderMapper.selectById(delivery.getOrderId());
                if (order == null) {
                    return null;
                }

                // 查询客户
                Customer customer = customerMapper.selectById(order.getCustomerId());

                // 组装VO
                BatchFullTraceVO.SalesDelivery vo = new BatchFullTraceVO.SalesDelivery();
                vo.setDeliveryNo(delivery.getDeliveryNo());
                vo.setSalesOrderNo(order.getOrderNo());
                vo.setCustomerId(order.getCustomerId());
                vo.setCustomerName(customer != null ? customer.getCustomerName() : "未知客户");
                // quantity已经是BigDecimal类型，直接使用
                vo.setQuantity(item.getQuantity() != null ? item.getQuantity() : BigDecimal.ZERO);
                // 使用shipTime（发货时间）而不是deliveryTime
                vo.setDeliveryDate(delivery.getShipTime());
                
                return vo;
            } catch (Exception e) {
                log.error("构建销售出库追溯失败, deliveryItemId={}", item.getId(), e);
                return null;
            }
        })
        .filter(vo -> vo != null)
        .collect(Collectors.toList());
    }

    /**
     * 获取状态名称
     */
    private String getStatusName(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 1: return "正常";
            case 2: return "锁定";
            case 3: return "过期";
            default: return "未知";
        }
    }

    /**
     * 获取追溯类型名称
     */
    private String getTraceTypeName(Integer traceType) {
        if (traceType == null) return "未知";
        switch (traceType) {
            case 1: return "入库";
            case 2: return "出库";
            case 3: return "锁定";
            case 4: return "释放";
            case 5: return "盘点";
            default: return "未知";
        }
    }
}
