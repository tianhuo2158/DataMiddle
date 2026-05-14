package com.platform.module.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.mall.entity.MallOrder;
import java.util.List;
import java.util.Map;

/**
 * 商城订单Service接口
 */
public interface MallOrderService extends IService<MallOrder> {
    
    /**
     * 创建普通订单（支持购物车下单 和 立即购买两种方式）
     */
    MallOrder createOrder(Long userId, List<Long> cartItemIds, Long productId, Integer quantity,
                          Long userCouponId, Integer usePoints,
                          Map<String, String> addressInfo, String remark);

    /**
     * 创建秒杀订单（先扣减 Redis+DB 秒杀库存，再创建订单）
     * 防超卖核心入口：必须通过此方法下单，禁止直接调用 createOrder。
     *
     * @param userId       用户ID（由拦截器注入，不可由前端传入）
     * @param activityId   秒杀活动ID
     * @param productId    秒杀商品ID
     * @param quantity     购买数量
     * @param addressInfo  收货地址
     * @param remark       备注
     * @return 订单信息
     */
    MallOrder createSeckillOrder(Long userId, Long activityId, Long productId,
                                  Integer quantity, Map<String, String> addressInfo, String remark);
    
    /**
     * 查询用户所有订单（不分页）
     * 
     * @param userId 用户ID
     * @param status 订单状态（可选）
     * @return 订单列表
     */
    List<MallOrder> listOrders(Long userId, String status);
    
    /**
     * 分页查询订单
     * 
     * @param current 当前页
     * @param size 每页大小
     * @param userId 用户ID（可选）
     * @param status 订单状态（可选）
     * @return 订单分页数据
     */
    IPage<MallOrder> pageQuery(Long current, Long size, Long userId, String status);
    
    /**
     * 查询订单详情
     * 
     * @param orderNo 订单号
     * @return 订单详情（包含明细）
     */
    Map<String, Object> getOrderDetail(String orderNo);
    
    /**
     * 取消订单
     * 
     * @param orderNo 订单号
     * @param cancelReason 取消原因
     * @return 取消结果
     */
    boolean cancelOrder(String orderNo, String cancelReason);
    
    /**
     * 确认支付（模拟）
     * 
     * @param orderNo 订单号
     * @return 支付结果
     */
    boolean confirmPay(String orderNo);
    
    /**
     * 订单发货（PAID → SHIPPED）
     */
    boolean shipOrder(String orderNo, String logisticsCompany, String logisticsNo);

    /**
     * 完成订单（触发积分奖励）
     * 
     * @param orderNo 订单号
     * @return 完成结果
     */
    boolean completeOrder(String orderNo);
    
    /**
     * 生成订单号
     * 
     * @return 订单号
     */
    String generateOrderNo();

    /**
     * 确认收货（SHIPPED → COMPLETED）
     * 同时触发积分奖励，并标记可分账
     *
     * @param orderNo 订单号
     * @param userId  当前用户ID（校验归属）
     * @return 操作结果
     */
    boolean receiveOrder(String orderNo, Long userId);

    /**
     * 催发货（仅对 PAID 状态有效，记录催促次数/时间）
     *
     * @param orderNo 订单号
     * @param userId  当前用户ID（校验归属）
     * @return 操作结果
     */
    boolean urgeOrder(String orderNo, Long userId);

    /**
     * 管理后台：不过滤userId的全量订单分页查询
     *
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @param orderNo  订单号（模糊，可选）
     * @param status   状态（可选）
     * @param storeId  门店ID（可选）
     * @return 订单分页数据
     */
    IPage<MallOrder> adminPageQuery(Long pageNum, Long pageSize, String orderNo, String status, Long storeId);

    /**
     * 代客下单：导购员分享商品给顾客，顾客填写地址后下单
     *
     * @param userId      顾客用户ID
     * @param productId   商品ID
     * @param quantity    数量
     * @param specification 规格
     * @param addressInfo 收货地址
     * @param remark      备注
     * @param proxyStaffId 导购员ID（可选）
     * @return 订单信息
     */
    MallOrder createProxyOrder(Long userId, Long productId, Integer quantity, String specification,
                                Map<String, String> addressInfo, String remark, Long proxyStaffId);
}
