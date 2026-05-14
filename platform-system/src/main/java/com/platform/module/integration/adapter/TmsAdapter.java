package com.platform.module.integration.adapter;

import java.util.List;
import java.util.Map;

/**
 * TMS（运输管理系统）适配器标准接口
 * 对接各类 TMS/快递系统（顺丰、快递鸟聚合、圆通、中通等）
 * 职责：创建运单、查询轨迹、预约取件
 *
 * 已知实现：KuaiDiNiaoTmsAdapter（快递鸟聚合，已有）、GenericTmsAdapter（通用实现）
 */
public interface TmsAdapter {

    /**
     * 适配器标识
     */
    String getProviderCode();

    /**
     * 适配器名称，如"快递鸟"、"顺丰"、"菜鸟物流"
     */
    String getProviderName();

    /**
     * 测试连通性
     */
    boolean testConnection();

    // ==================== 运单管理 ====================

    /**
     * 创建运单（下单寄件）
     * @param waybillRequest 运单请求，必含字段：
     *   - senderName/senderPhone/senderAddress
     *   - receiverName/receiverPhone/receiverAddress
     *   - productName/weight/count
     *   - carrierCode（承运商，如 SF/YTO/ZTO，null则自动选择）
     * @return 运单结果，含 waybillNo/carrierCode/printUrl
     */
    WaybillResult createWaybill(Map<String, Object> waybillRequest);

    /**
     * 批量创建运单
     */
    List<WaybillResult> batchCreateWaybill(List<Map<String, Object>> waybillRequests);

    /**
     * 取消运单
     */
    WmsAdapter.AdapterResult cancelWaybill(String waybillNo, String reason);

    /**
     * 获取面单打印URL
     */
    String getPrintUrl(String waybillNo);

    // ==================== 轨迹查询 ====================

    /**
     * 查询运单轨迹
     * @param waybillNo 运单号
     * @return 轨迹列表，每条含 time/location/status/detail
     */
    List<Map<String, Object>> queryTrace(String waybillNo);

    /**
     * 批量查询运单轨迹
     */
    Map<String, List<Map<String, Object>>> batchQueryTrace(List<String> waybillNos);

    /**
     * 查询运单最新状态
     * @return 状态码：CREATED/PICKED_UP/IN_TRANSIT/DELIVERING/DELIVERED/FAILED
     */
    String queryStatus(String waybillNo);

    // ==================== 承运商 ====================

    /**
     * 获取支持的承运商列表
     */
    List<Map<String, Object>> getSupportedCarriers();

    /**
     * 运费预估
     * @param fromCity    寄出城市
     * @param toCity      目的城市
     * @param weight      重量(kg)
     * @param carrierCode 承运商编码（null则返回所有）
     */
    List<Map<String, Object>> estimateFreight(String fromCity, String toCity,
                                              Double weight, String carrierCode);

    // ==================== 运单结果 ====================

    /**
     * 创建运单结果
     */
    class WaybillResult {
        private boolean success;
        private String waybillNo;
        private String carrierCode;
        private String carrierName;
        private String printUrl;
        private String message;
        private String errorCode;

        public static WaybillResult ok(String waybillNo, String carrierCode, String printUrl) {
            WaybillResult r = new WaybillResult();
            r.success = true;
            r.waybillNo = waybillNo;
            r.carrierCode = carrierCode;
            r.printUrl = printUrl;
            return r;
        }

        public static WaybillResult fail(String errorCode, String message) {
            WaybillResult r = new WaybillResult();
            r.success = false;
            r.errorCode = errorCode;
            r.message = message;
            return r;
        }

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getWaybillNo() { return waybillNo; }
        public void setWaybillNo(String waybillNo) { this.waybillNo = waybillNo; }
        public String getCarrierCode() { return carrierCode; }
        public void setCarrierCode(String carrierCode) { this.carrierCode = carrierCode; }
        public String getCarrierName() { return carrierName; }
        public void setCarrierName(String carrierName) { this.carrierName = carrierName; }
        public String getPrintUrl() { return printUrl; }
        public void setPrintUrl(String printUrl) { this.printUrl = printUrl; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public String getErrorCode() { return errorCode; }
        public void setErrorCode(String errorCode) { this.errorCode = errorCode; }
    }
}
