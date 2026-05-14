package com.platform.module.inventory.service;

import com.platform.module.inventory.vo.BatchFullTraceVO;
import com.platform.module.inventory.vo.BatchTraceVO;

import java.util.List;

/**
 * 批次追溯服务接口
 *
 * @author platform
 * @since 2026-01-09
 */
public interface BatchTraceService {

    /**
     * 获取批次全链路追溯信息
     *
     * @param batchNo 批次号
     * @return 全链路追溯信息
     */
    BatchFullTraceVO getFullTrace(String batchNo);

    /**
     * 获取批次追溯记录
     *
     * @param batchNo 批次号
     * @return 追溯记录列表
     */
    List<BatchTraceVO> getTraceRecords(String batchNo);

    /**
     * 追溯商品来源 (向上追溯)
     *
     * @param batchNo 批次号
     * @return 来源链路
     */
    List<BatchTraceVO> traceSource(String batchNo);

    /**
     * 追溯商品去向 (向下追溯)
     *
     * @param batchNo 批次号
     * @return 去向链路
     */
    List<BatchTraceVO> traceDestination(String batchNo);

    /**
     * 记录追溯信息
     *
     * @param batchNo       批次号
     * @param traceType     追溯类型
     * @param docType       单据类型
     * @param docNo         单据号
     * @param quantity      数量
     * @param operator      操作人
     * @param remark        备注
     */
    void addTraceRecord(String batchNo, Integer traceType, String docType, 
                       String docNo, java.math.BigDecimal quantity, 
                       String operator, String remark);

    /**
     * 批量添加追溯记录
     *
     * @param batchNos      批次号列表
     * @param traceType     追溯类型
     * @param docType       单据类型
     * @param docNo         单据号
     * @param operator      操作人
     * @param remark        备注
     */
    void batchAddTraceRecords(List<String> batchNos, Integer traceType, String docType, 
                             String docNo, String operator, String remark);

    /**
     * 生成追溯报告
     *
     * @param batchNo 批次号
     * @return 追溯报告PDF字节数组
     */
    byte[] generateTraceReport(String batchNo);

    /**
     * 导出追溯记录为Excel
     *
     * @param batchNo 批次号
     * @return Excel字节数组
     */
    byte[] exportTraceToExcel(String batchNo);
}
