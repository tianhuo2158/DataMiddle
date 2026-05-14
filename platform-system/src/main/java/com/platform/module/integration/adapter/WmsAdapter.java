package com.platform.module.integration.adapter;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * WMS（仓储管理系统）适配器标准接口
 * 任何 WMS 供应商只要实现此接口即可接入，不依赖具体供应商
 *
 * 已知实现：GenericHttpWmsAdapter（通用HTTP实现）
 * 扩展示例：YiweiWmsAdapter（易微）、QinsiwmsAdapter（秦丝）
 */
public interface WmsAdapter {

    /**
     * 适配器标识，对应 tb_integration_config.provider_code
     */
    String getProviderCode();

    /**
     * 适配器名称，如"易微WMS"、"秦丝WMS"
     */
    String getProviderName();

    /**
     * 测试连通性
     */
    boolean testConnection();

    // ==================== 商品主数据同步 ====================

    /**
     * 推送单个商品到WMS
     * @param productCode 商品编码
     * @param productName 商品名称
     * @param unit        单位
     * @param extraFields 扩展字段（各WMS自定义字段）
     */
    AdapterResult syncProduct(String productCode, String productName, String unit,
                              Map<String, Object> extraFields);

    /**
     * 批量推送商品
     */
    AdapterResult batchSyncProducts(List<Map<String, Object>> products);

    // ==================== 入库单 ====================

    /**
     * 推送入库单到WMS（采购收货后触发）
     * @param inboundOrder 入库单数据（单据号/商品列表/仓库等）
     */
    AdapterResult pushInboundOrder(Map<String, Object> inboundOrder);

    /**
     * 拉取WMS入库回调结果（主动轮询模式）
     * @param inboundNo 入库单号
     */
    Map<String, Object> pullInboundResult(String inboundNo);

    /**
     * 拉取时间段内的入库记录（增量同步模式）
     */
    List<Map<String, Object>> pullInboundList(Date from, Date to);

    // ==================== 出库单 ====================

    /**
     * 推送出库单到WMS（销售发货后触发）
     * @param outboundOrder 出库单数据
     */
    AdapterResult pushOutboundOrder(Map<String, Object> outboundOrder);

    /**
     * 拉取出库回调结果
     */
    Map<String, Object> pullOutboundResult(String outboundNo);

    /**
     * 拉取时间段内的出库记录
     */
    List<Map<String, Object>> pullOutboundList(Date from, Date to);

    // ==================== 库存查询 ====================

    /**
     * 查询单个SKU在指定仓库的库存
     * @param productCode 商品编码
     * @param warehouseCode 仓库编码（null表示全部仓库）
     */
    Integer queryStock(String productCode, String warehouseCode);

    /**
     * 批量查询库存快照
     */
    List<Map<String, Object>> batchQueryStock(List<String> productCodes, String warehouseCode);

    // ==================== 通用响应 ====================

    /**
     * 适配器操作结果
     */
    class AdapterResult {
        private boolean success;
        private String code;
        private String message;
        private Object data;

        public static AdapterResult ok() {
            AdapterResult r = new AdapterResult();
            r.success = true;
            r.code = "0";
            r.message = "success";
            return r;
        }

        public static AdapterResult ok(Object data) {
            AdapterResult r = ok();
            r.data = data;
            return r;
        }

        public static AdapterResult fail(String message) {
            AdapterResult r = new AdapterResult();
            r.success = false;
            r.code = "-1";
            r.message = message;
            return r;
        }

        public static AdapterResult fail(String code, String message) {
            AdapterResult r = new AdapterResult();
            r.success = false;
            r.code = code;
            r.message = message;
            return r;
        }

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public Object getData() { return data; }
        public void setData(Object data) { this.data = data; }
    }
}
