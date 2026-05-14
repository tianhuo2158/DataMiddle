package com.platform.module.integration.service;

import com.platform.module.integration.dto.yunmuliian.YmlApiResponse;

import java.util.Map;

/**
 * 云牧联ERP接口服务
 * <p>
 * 接口地址：http://192.168.3.128:8021/apiintf
 * 所有接口统一 POST 请求，通过 busicode 区分业务
 */
public interface YmlIntegrationService {

    // =================== 认证 ===================

    /**
     * 登录获取 linceseid（交易 0001_2）
     *
     * @param yhbh 用户编号（ERP账号）
     * @param mm   密码
     * @return linceseid（当天有效）
     */
    String login(String yhbh, String mm);

    // =================== 数据字典 SJWH ===================

    /**
     * 获取机构数据信息（交易 1000）
     */
    YmlApiResponse getOrgInfo();

    /**
     * 获取仓库信息（交易 1005）
     */
    YmlApiResponse getWarehouseList();

    /**
     * 获取产品基础资料（交易 1007）
     *
     * @param params 可选参数：searchcode(模糊查询)、jgbm(机构编码)、YHID(用户ID)
     */
    YmlApiResponse getProductList(Map<String, Object> params);

    /**
     * 获取供应商/客户资料（交易 1020）
     *
     * @param params 可选参数：searchcode、jgbm、YHID
     */
    YmlApiResponse getCustomerSupplierList(Map<String, Object> params);

    /**
     * 获取产品类别（交易 1010）
     */
    YmlApiResponse getProductCategory();

    /**
     * 获取计量单位（交易 1013）
     */
    YmlApiResponse getUnitList();

    // =================== 采购管理 CGGL ===================

    /**
     * 获取采购入库单列表（交易 D012_0）
     *
     * @param params 可选参数：startdate、enddate、status 等
     */
    YmlApiResponse getPurchaseInboundList(Map<String, Object> params);

    /**
     * 获取采购入库单明细（交易 D012_1）
     *
     * @param djbh 单据编号
     */
    YmlApiResponse getPurchaseInboundDetail(String djbh);

    /**
     * 获取采购订货单列表（交易 D011_0）
     */
    YmlApiResponse getPurchaseOrderList(Map<String, Object> params);

    // =================== 销售管理 XSGL ===================

    /**
     * 获取销售订货单列表（交易 F002_0）
     */
    YmlApiResponse getSalesOrderList(Map<String, Object> params);

    /**
     * 获取销售订货单明细（交易 F002_1）
     *
     * @param djbh 单据编号
     */
    YmlApiResponse getSalesOrderDetail(String djbh);

    /**
     * 获取销售发货单列表（交易 G013_0）
     */
    YmlApiResponse getSalesDeliveryList(Map<String, Object> params);

    /**
     * 保存销售发货单（交易 G013_4）
     *
     * @param orderData 发货单数据
     */
    YmlApiResponse saveSalesDelivery(Map<String, Object> orderData);

    // =================== 通用调用 ===================

    /**
     * 通用接口调用
     *
     * @param syscode   子系统编号（SJWH/CGGL/XSGL/CCGL 等）
     * @param busicode  交易接口编号
     * @param datainput 交易输入数据
     */
    YmlApiResponse call(String syscode, String busicode, Object datainput);
}
