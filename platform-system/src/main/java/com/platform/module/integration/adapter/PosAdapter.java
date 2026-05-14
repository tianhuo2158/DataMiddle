package com.platform.module.integration.adapter;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * POS（门店销售系统）适配器标准接口
 * 对接各类门店 POS 系统（有赞、客如云、科脉、美团收银等）
 * 职责：拉取门店订单、同步会员信息、推送商品价格库存
 *
 * 原硬编码：科脉POS（Kema），现替换为此接口
 * 已知实现：KemaPosAdapter（科脉，存档兼容）、GenericPosAdapter（通用HTTP实现）
 */
public interface PosAdapter {

    /**
     * 适配器标识
     */
    String getProviderCode();

    /**
     * 适配器名称，如"有赞POS"、"科脉"、"客如云"
     */
    String getProviderName();

    /**
     * 测试连通性
     */
    boolean testConnection();

    // ==================== 门店订单 ====================

    /**
     * 拉取时间段内的门店订单
     * @param storeCode 门店编码（null 表示所有门店）
     * @param from      开始时间
     * @param to        结束时间
     * @return 标准化订单列表，必含字段：orderNo/storeCode/amount/payType/items/createTime
     */
    List<Map<String, Object>> pullOrders(String storeCode, Date from, Date to);

    /**
     * 查询单个门店订单
     */
    Map<String, Object> getOrderDetail(String posOrderNo);

    /**
     * 拉取退货/退款单
     */
    List<Map<String, Object>> pullReturnOrders(String storeCode, Date from, Date to);

    // ==================== 会员对接 ====================

    /**
     * 按手机号查询POS侧会员信息
     * @param phone 手机号
     * @return 含积分/等级/卡号等信息的 Map
     */
    Map<String, Object> queryMemberByPhone(String phone);

    /**
     * 按会员卡号查询
     */
    Map<String, Object> queryMemberByCardNo(String cardNo);

    /**
     * 推送会员信息到POS（注册新会员或更新信息）
     * @param memberInfo 含 phone/memberCardNo/memberName/level/points 的 Map
     */
    WmsAdapter.AdapterResult pushMember(Map<String, Object> memberInfo);

    /**
     * 推送积分变动到POS（消费/充值/扣减）
     * @param phone       手机号
     * @param deltaPoints 积分变动量（正数增加，负数扣减）
     * @param reason      变动原因
     */
    WmsAdapter.AdapterResult pushPointsChange(String phone, int deltaPoints, String reason);

    /**
     * 同步全量会员数据（首次对接时使用）
     */
    WmsAdapter.AdapterResult batchPushMembers(List<Map<String, Object>> members);

    // ==================== 商品/库存/价格 ====================

    /**
     * 推送商品到POS（新增或更新）
     */
    WmsAdapter.AdapterResult syncProduct(String productCode, String productName,
                                         Double salePrice, Map<String, Object> extraFields);

    /**
     * 推送库存到POS门店
     * @param productCode 商品编码
     * @param storeCode   门店编码
     * @param quantity    库存数量
     */
    WmsAdapter.AdapterResult pushStock(String productCode, String storeCode, Integer quantity);

    /**
     * 推送价格到POS（促销价/会员价等）
     * @param productCode 商品编码
     * @param priceType   价格类型：NORMAL/MEMBER/PROMO
     * @param price       价格
     */
    WmsAdapter.AdapterResult pushPrice(String productCode, String priceType, Double price);

    // ==================== 优惠券/核销 ====================

    /**
     * 推送优惠券到POS（支持门店核销）
     * @param couponInfo 含 couponCode/phone/amount/expireTime 的 Map
     */
    WmsAdapter.AdapterResult pushCoupon(Map<String, Object> couponInfo);

    /**
     * 查询优惠券核销状态
     */
    Map<String, Object> queryCouponStatus(String couponCode);

    // ==================== 门店信息 ====================

    /**
     * 拉取门店列表（初始化门店数据）
     */
    List<Map<String, Object>> pullStoreList();
}
