package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.mall.context.StoreContext;
import com.platform.module.mall.entity.*;
import com.platform.module.mall.mapper.MallOrderMapper;
import com.platform.module.mall.service.*;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// Seckill imports
import com.platform.module.mall.entity.ActivityProduct;
import com.platform.module.mall.service.ActivityProductService;
import com.platform.module.mall.entity.SeckillActivity;
import com.platform.module.mall.service.SeckillActivityService;

/**
 * 商城订单Service实现类
 */
@Slf4j
@Service
public class MallOrderServiceImpl extends ServiceImpl<MallOrderMapper, MallOrder> implements MallOrderService {
    
    @Autowired
    private IStoreService storeService;

    @Autowired
    private MallCartService mallCartService;
    
    @Autowired
    private MallOrderItemService mallOrderItemService;

    @Autowired
    private ActivityProductService activityProductService;

    @Autowired
    private SeckillActivityService seckillActivityService;
    
    @Autowired
    private MemberLevelService memberLevelService;
    
    @Autowired
    private MemberPointsService memberPointsService;
    
    @Autowired
    private UserCouponService userCouponService;

    @Autowired
    private ProductService productService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public MallOrder createOrder(Long userId, List<Long> cartItemIds, Long productId, Integer quantity,
                                  Long userCouponId, Integer usePoints,
                                  Map<String, String> addressInfo, String remark) {
        // 1. 构建购物车商品列表（支持两种方式）
        List<MallCart> cartItems = new ArrayList<>();
        boolean isBuyNow = (cartItemIds == null || cartItemIds.isEmpty()) && productId != null;

        if (isBuyNow) {
            // 立即购买：根据 productId 构建虚拟购物车项
            Product product = productService.getById(productId);
            if (product == null) throw new RuntimeException("商品不存在");
            MallCart item = new MallCart();
            item.setProductId(productId);
            item.setProductName(product.getProductName());
            item.setProductImage(product.getProductImage() != null ? product.getProductImage() : "");
            item.setProductPrice(product.getSalePrice() != null ? product.getSalePrice() : java.math.BigDecimal.ZERO);
            item.setQuantity(quantity != null && quantity > 0 ? quantity : 1);
            item.setSpecification(product.getProductSpec() != null ? product.getProductSpec() : "");
            cartItems.add(item);
        } else {
            cartItems = mallCartService.listByIds(cartItemIds);
            if (cartItems == null || cartItems.isEmpty()) {
                throw new RuntimeException("购物车商品不存在");
            }
        }
        
        // 2. 查询用户会员等级
        MemberPoints memberPoints = memberPointsService.getByUserId(userId);
        String levelCode = memberPoints != null ? memberPoints.getLevelCode() : "NORMAL";
        MemberLevel memberLevel = memberLevelService.getByLevelCode(levelCode);
        
        BigDecimal discountRate = memberLevel != null ? memberLevel.getDiscountRate() : BigDecimal.ONE;
        BigDecimal pointsRatio = memberLevel != null ? memberLevel.getPointsRatio() : BigDecimal.ONE;
        
        // 3. 计算商品总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (MallCart item : cartItems) {
            BigDecimal price = item.getProductPrice() != null ? item.getProductPrice() : BigDecimal.ZERO;
            BigDecimal itemAmount = price.multiply(new BigDecimal(item.getQuantity()));
            totalAmount = totalAmount.add(itemAmount);
        }

        
        // 4. 计算会员折扣
        BigDecimal memberDiscount = BigDecimal.ZERO;
        if (discountRate.compareTo(BigDecimal.ONE) < 0) {
            memberDiscount = totalAmount.multiply(BigDecimal.ONE.subtract(discountRate))
                    .setScale(2, RoundingMode.HALF_UP);
        }
        
        // 5. 处理优惠券
        BigDecimal couponDiscount = BigDecimal.ZERO;
        Long couponId = null;
        if (userCouponId != null) {
            UserCoupon userCoupon = userCouponService.getById(userCouponId);
            if (userCoupon == null) {
                throw new RuntimeException("优惠券不存在");
            }
            if (userCoupon.getUseStatus() != 0) { // 修复：使用useStatus字段
                throw new RuntimeException("优惠券已使用或已过期");
            }
            
            // 验证最低消费金额（简化：直接使用优惠券折扣金额）
            // 修复：UserCoupon没有getCouponTemplate方法，直接使用discountAmount
            BigDecimal amountAfterMemberDiscount = totalAmount.subtract(memberDiscount);
            if (userCoupon.getMinAmount() != null && 
                amountAfterMemberDiscount.compareTo(userCoupon.getMinAmount()) < 0) {
                throw new RuntimeException("未达到优惠券最低使用金额");
            }
            
            couponDiscount = userCoupon.getDiscountAmount();
            couponId = userCoupon.getTemplateId(); // 修复：使用templateId字段
        }
        
        // 6. 处理积分抵扣（100积分=1元）
        BigDecimal pointsDiscount = BigDecimal.ZERO;
        if (usePoints != null && usePoints > 0) {
            // 验证用户积分是否充足
            if (memberPoints == null || memberPoints.getAvailablePoints() < usePoints) {
                throw new RuntimeException("积分不足");
            }
            
            pointsDiscount = new BigDecimal(usePoints).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
        }
        
        // 7. 计算应付金额
        BigDecimal payAmount = totalAmount.subtract(memberDiscount)
                .subtract(couponDiscount)
                .subtract(pointsDiscount);
        
        if (payAmount.compareTo(BigDecimal.ZERO) < 0) {
            payAmount = BigDecimal.ZERO;
        }
        
        // 8. 创建订单
        MallOrder order = new MallOrder();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setUserLevelCode(levelCode);

        // 门店信息（多商家）
        Long storeId = StoreContext.getStoreId();
        if (storeId != null) {
            order.setStoreId(storeId);
            Store store = storeService.getById(storeId);
            if (store != null) {
                order.setStoreName(store.getStoreName());
                order.setSubMchId(store.getSubMchId());
            }
        }
        
        // 金额
        order.setTotalAmount(totalAmount);
        order.setMemberDiscount(memberDiscount);
        order.setCouponDiscount(couponDiscount);
        order.setPointsDiscount(pointsDiscount);
        order.setFreightAmount(BigDecimal.ZERO);
        order.setPayAmount(payAmount);
        
        // 优惠信息
        order.setCouponId(couponId);
        order.setUserCouponId(userCouponId);
        order.setUsePoints(usePoints != null ? usePoints : 0);
        
        // 积分奖励信息
        order.setPointsRatio(pointsRatio);
        order.setRewardPoints(0); // 完成订单时计算
        
        // 状态：PENDING = 待支付
        order.setStatus("PENDING");
        order.setPayStatus(0);
        
        // 收货地址（兼容前端 province/city/district/detailAddress 和 receiverXxx 两种命名）
        if (addressInfo != null) {
            order.setReceiverName(getVal(addressInfo, "receiverName", "name"));
            order.setReceiverPhone(getVal(addressInfo, "receiverPhone", "phone"));
            order.setReceiverProvince(getVal(addressInfo, "province", "receiverProvince"));
            order.setReceiverCity(getVal(addressInfo, "city", "receiverCity"));
            order.setReceiverDistrict(getVal(addressInfo, "district", "receiverDistrict"));
            order.setReceiverAddress(getVal(addressInfo, "detailAddress", "receiverAddress", "address"));
        }
        
        order.setRemark(remark);
        
        this.save(order);
        
        // 9. 创建订单明细
        List<MallOrderItem> orderItems = new ArrayList<>();
        int lineNo = 1;
        for (MallCart cartItem : cartItems) {
            MallOrderItem item = new MallOrderItem();
            item.setOrderId(order.getId());
            item.setOrderNo(order.getOrderNo());
            item.setStoreId(order.getStoreId());           // 继承订单 storeId
            item.setProductId(cartItem.getProductId());
            item.setProductName(cartItem.getProductName());
            item.setProductImage(cartItem.getProductImage());
            item.setSpecification(cartItem.getSpecification());
            BigDecimal price = cartItem.getProductPrice() != null ? cartItem.getProductPrice() : BigDecimal.ZERO;
            item.setProductPrice(price);
            item.setQuantity(cartItem.getQuantity());
            item.setTotalAmount(price.multiply(new BigDecimal(cartItem.getQuantity())));
            orderItems.add(item);
            lineNo++;
        }
        mallOrderItemService.saveBatch(orderItems);
        
        // 10. 扣减资源
        if (usePoints != null && usePoints > 0) {
            memberPointsService.deductPoints(userId, usePoints, "订单抵扣:" + order.getOrderNo());
        }
        
        if (userCouponId != null) {
            userCouponService.useCoupon(userCouponId, order.getOrderNo());
        }
        
        // 11. 清空已下单的购物车商品
        mallCartService.deleteByIds(cartItemIds);
        
        log.info("订单创建成功，订单号：{}", order.getOrderNo());
        return order;
    }
    
    @Override
    public List<MallOrder> listOrders(Long userId, String status) {
        Long storeId = StoreContext.getStoreId();
        LambdaQueryWrapper<MallOrder> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) wrapper.eq(MallOrder::getUserId, userId);
        if (StringUtils.hasText(status)) wrapper.eq(MallOrder::getStatus, status);
        if (storeId != null) wrapper.eq(MallOrder::getStoreId, storeId);
        wrapper.orderByDesc(MallOrder::getCreateTime);

        List<MallOrder> orders = this.list(wrapper);
        for (MallOrder order : orders) {
            List<MallOrderItem> items = mallOrderItemService.listByOrderNo(order.getOrderNo());
            order.setOrderItems(items);
        }
        return orders;
    }
    
    @Override
    public IPage<MallOrder> pageQuery(Long current, Long size, Long userId, String status) {
        Long storeId = StoreContext.getStoreId();
        Page<MallOrder> page = new Page<>(current, size);
        LambdaQueryWrapper<MallOrder> wrapper = new LambdaQueryWrapper<>();
        
        if (userId != null) wrapper.eq(MallOrder::getUserId, userId);
        if (StringUtils.hasText(status)) wrapper.eq(MallOrder::getStatus, status);
        if (storeId != null) wrapper.eq(MallOrder::getStoreId, storeId);
        wrapper.orderByDesc(MallOrder::getCreateTime);
        
        return this.page(page, wrapper);
    }
    
    @Override
    public Map<String, Object> getOrderDetail(String orderNo) {
        // 查询订单主表
        LambdaQueryWrapper<MallOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallOrder::getOrderNo, orderNo);
        MallOrder order = this.getOne(wrapper);
        
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        // 查询订单明细
        List<MallOrderItem> items = mallOrderItemService.listByOrderNo(orderNo);
        
        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        result.put("items", items);
        
        return result;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(String orderNo, String cancelReason) {
        MallOrder order = this.getByOrderNo(orderNo);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不允许取消");
        }
        
        // 更新订单状态
        order.setStatus("CANCELLED");
        order.setCancelReason(cancelReason);
        this.updateById(order);
        
        // 退回积分
        if (order.getUsePoints() != null && order.getUsePoints() > 0) {
            memberPointsService.addPoints(order.getUserId(), order.getUsePoints(), 
                    "取消订单退回:" + orderNo);
        }
        
        // 退回优惠券
        if (order.getUserCouponId() != null) {
            userCouponService.refundCoupon(order.getUserCouponId());
        }

        // 回滚秒杀库存（仅秒杀订单）
        if (order.getSeckillActivityId() != null && order.getSeckillProductId() != null) {
            List<MallOrderItem> items = mallOrderItemService.listByOrderNo(orderNo);
            int totalQty = items.stream().mapToInt(MallOrderItem::getQuantity).sum();
            try {
                activityProductService.rollbackStock(
                        order.getSeckillActivityId(), order.getSeckillProductId(),
                        order.getUserId(), totalQty);
                log.info("秒杀库存已回滚，订单号：{}, activityId={}, qty={}",
                        orderNo, order.getSeckillActivityId(), totalQty);
            } catch (Exception e) {
                log.warn("秒杀库存回滚失败（非致命），订单号：{}, error={}", orderNo, e.getMessage());
            }
        }
        
        log.info("订单取消成功，订单号：{}", orderNo);
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmPay(String orderNo) {
        MallOrder order = this.getByOrderNo(orderNo);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确");
        }
        
        order.setStatus("PAID");
        order.setPayStatus(1);
        order.setPayTime(LocalDateTime.now());
        
        this.updateById(order);
        
        log.info("订单支付成功，订单号：{}", orderNo);
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean shipOrder(String orderNo, String logisticsCompany, String logisticsNo) {
        MallOrder order = this.getByOrderNo(orderNo);
        if (order == null) throw new RuntimeException("订单不存在");
        if (!"PAID".equals(order.getStatus())) throw new RuntimeException("订单未支付，无法发货");

        order.setStatus("SHIPPED");
        if (logisticsCompany != null) order.setLogisticsCompany(logisticsCompany);
        if (logisticsNo != null) order.setLogisticsNo(logisticsNo);
        this.updateById(order);
        log.info("订单发货成功，订单号：{}", orderNo);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completeOrder(String orderNo) {
        MallOrder order = this.getByOrderNo(orderNo);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        // 支持 SHIPPED（确认收货）或 PAID（兼容直接完成）
        if (!"SHIPPED".equals(order.getStatus()) && !"PAID".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确，无法完成");
        }
        
        // 计算奖励积分：支付金额 × 积分倍率
        Integer rewardPoints = order.getPayAmount()
                .multiply(order.getPointsRatio())
                .setScale(0, RoundingMode.HALF_UP)
                .intValue();
        
        // 增加积分
        memberPointsService.addPoints(order.getUserId(), rewardPoints, 
                "完成订单奖励:" + orderNo);
        
        // 更新订单
        order.setStatus("COMPLETED");
        order.setRewardPoints(rewardPoints);
        this.updateById(order);
        
        log.info("订单完成，订单号：{}，奖励积分：{}", orderNo, rewardPoints);
        return true;
    }
    
    @Override
    public String generateOrderNo() {
        String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", new Random().nextInt(10000));
        return "ORDER" + dateTime + random;
    }

    // =========================================================================
    // 秒杀下单（防超卖核心入口）
    // =========================================================================

    /**
     * 创建秒杀订单。
     *
     * 流程：
     * 1. 校验活动状态（必须 ACTIVE，且在活动时间窗口内）
     * 2. 查询活动商品，获取秒杀价格
     * 3. 调用 deductStock()（Redis Lua + MySQL 乐观锁双层防超卖）
     * 4. 创建主订单 + 订单明细（标记 seckillActivityId/seckillProductId）
     *
     * 注意：createOrder() 是普通订单入口，禁止用于秒杀商品下单。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public MallOrder createSeckillOrder(Long userId, Long activityId, Long productId,
                                         Integer quantity, Map<String, String> addressInfo, String remark) {
        // 1. 校验秒杀活动
        SeckillActivity activity = seckillActivityService.getById(activityId);
        if (activity == null) {
            throw new RuntimeException("秒杀活动不存在");
        }
        if (!"ACTIVE".equals(activity.getStatus())) {
            throw new RuntimeException("秒杀活动未开始或已结束");
        }
        LocalDateTime now = LocalDateTime.now();
        if (activity.getSeckillStartTime() != null && now.isBefore(activity.getSeckillStartTime())) {
            throw new RuntimeException("秒杀活动尚未开始");
        }
        if (activity.getSeckillEndTime() != null && now.isAfter(activity.getSeckillEndTime())) {
            throw new RuntimeException("秒杀活动已结束");
        }

        // 2. 查询活动商品（获取秒杀价格、limitPerUser）—— LIMIT 1 防多条记录报错
        LambdaQueryWrapper<ActivityProduct> apWrapper = new LambdaQueryWrapper<>();
        apWrapper.eq(ActivityProduct::getActivityId, activityId)
                 .eq(ActivityProduct::getProductId, productId)
                 .orderByAsc(ActivityProduct::getId)
                 .last("LIMIT 1");
        ActivityProduct ap = activityProductService.getOne(apWrapper);
        if (ap == null) {
            throw new RuntimeException("秒杀商品不存在");
        }

        // 购买数量校验
        if (quantity == null || quantity <= 0) quantity = 1;
        if (ap.getLimitPerUser() != null && ap.getLimitPerUser() > 0 && quantity > ap.getLimitPerUser()) {
            throw new RuntimeException("超出限购数量：每人最多购买 " + ap.getLimitPerUser() + " 件");
        }

        // 3. ★ 防超卖核心：Redis Lua + MySQL 乐观锁扣减库存 ★
        activityProductService.deductStock(activityId, productId, userId, quantity);

        // 4. 秒杀价格（使用 activityPrice，若为空则用商品原价）
        BigDecimal seckillPrice = ap.getActivityPrice();
        if (seckillPrice == null) {
            Product product = productService.getById(productId);
            seckillPrice = (product != null && product.getSalePrice() != null)
                    ? product.getSalePrice() : BigDecimal.ZERO;
        }

        // 5. 查询商品信息（冗余字段）
        Product product = productService.getById(productId);
        String productName = (product != null) ? product.getProductName() : "秒杀商品";
        String productImage = (product != null && product.getProductImage() != null)
                ? product.getProductImage() : "";
        String specification = (product != null && product.getProductSpec() != null)
                ? product.getProductSpec() : "";

        // 6. 会员等级（秒杀不叠加会员折扣，仍赠积分）
        MemberPoints memberPoints = memberPointsService.getByUserId(userId);
        String levelCode = memberPoints != null ? memberPoints.getLevelCode() : "NORMAL";
        MemberLevel memberLevel = memberLevelService.getByLevelCode(levelCode);
        BigDecimal pointsRatio = memberLevel != null ? memberLevel.getPointsRatio() : BigDecimal.ONE;

        // 7. 计算金额
        BigDecimal totalAmount = seckillPrice.multiply(new BigDecimal(quantity));

        // 8. 创建订单主表
        MallOrder order = new MallOrder();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setUserLevelCode(levelCode);
        // 门店信息（多商家）
        Long storeIdForSeckill = StoreContext.getStoreId();
        if (storeIdForSeckill != null) {
            order.setStoreId(storeIdForSeckill);
            Store seckillStore = storeService.getById(storeIdForSeckill);
            if (seckillStore != null) {
                order.setStoreName(seckillStore.getStoreName());
                order.setSubMchId(seckillStore.getSubMchId());
            }
        }
        order.setTotalAmount(totalAmount);
        order.setMemberDiscount(BigDecimal.ZERO); // 秒杀不叠加会员折扣
        order.setCouponDiscount(BigDecimal.ZERO);
        order.setPointsDiscount(BigDecimal.ZERO);
        order.setFreightAmount(BigDecimal.ZERO);
        order.setPayAmount(totalAmount);
        order.setUsePoints(0);
        order.setPointsRatio(pointsRatio);
        order.setRewardPoints(0);
        order.setStatus("PENDING");
        order.setPayStatus(0);
        order.setRemark(remark);
        // 标记秒杀来源（取消订单时用于回滚库存）
        order.setSeckillActivityId(activityId);
        order.setSeckillProductId(productId);

        if (addressInfo != null) {
            order.setReceiverName(getVal(addressInfo, "receiverName", "name"));
            order.setReceiverPhone(getVal(addressInfo, "receiverPhone", "phone"));
            order.setReceiverProvince(getVal(addressInfo, "province", "receiverProvince"));
            order.setReceiverCity(getVal(addressInfo, "city", "receiverCity"));
            order.setReceiverDistrict(getVal(addressInfo, "district", "receiverDistrict"));
            order.setReceiverAddress(getVal(addressInfo, "detailAddress", "receiverAddress", "address"));
        }

        this.save(order);

        // 9. 创建订单明细
        MallOrderItem item = new MallOrderItem();
        item.setOrderId(order.getId());
        item.setOrderNo(order.getOrderNo());
        item.setStoreId(order.getStoreId());               // 继承订单 storeId
        item.setProductId(productId);
        item.setProductName(productName);
        item.setProductImage(productImage);
        item.setSpecification(specification);
        item.setProductPrice(seckillPrice);
        item.setQuantity(quantity);
        item.setTotalAmount(totalAmount);
        mallOrderItemService.save(item);

        log.info("[Seckill] Order created: orderNo={}, userId={}, activityId={}, productId={}, qty={}, price={}",
                order.getOrderNo(), userId, activityId, productId, quantity, seckillPrice);
        return order;
    }
    
    /**
     * 根据订单号查询订单
     */
    private MallOrder getByOrderNo(String orderNo) {
        LambdaQueryWrapper<MallOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallOrder::getOrderNo, orderNo);
        return this.getOne(wrapper);
    }

    /**
     * 从 Map 中按多个候选 key 取值（取第一个非空的）
     */
    private String getVal(Map<String, String> map, String... keys) {
        for (String k : keys) {
            String v = map.get(k);
            if (v != null && !v.isEmpty()) return v;
        }
        return null;
    }

    // =========================================================================
    // 确认收货 / 催发货
    // =========================================================================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean receiveOrder(String orderNo, Long userId) {
        MallOrder order = getByOrderNo(orderNo);
        if (order == null) throw new RuntimeException("订单不存在");
        if (!order.getUserId().equals(userId)) throw new RuntimeException("无权操作他人订单");
        if (!"SHIPPED".equals(order.getStatus())) throw new RuntimeException("订单尚未发货，无法确认收货");

        // 计算奖励积分：支付金额 × 积分倍率
        BigDecimal ratio = order.getPointsRatio() != null ? order.getPointsRatio() : BigDecimal.ONE;
        Integer rewardPoints = order.getPayAmount()
                .multiply(ratio)
                .setScale(0, RoundingMode.HALF_UP)
                .intValue();
        memberPointsService.addPoints(order.getUserId(), rewardPoints,
                "完成订单奖励:" + orderNo);

        order.setStatus("COMPLETED");
        order.setRewardPoints(rewardPoints);
        // 标记可分账（split_status 已在数据库默认 PENDING，此处仅记录收货时间）
        this.updateById(order);

        log.info("确认收货成功，订单号：{}，奖励积分：{}", orderNo, rewardPoints);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean urgeOrder(String orderNo, Long userId) {
        MallOrder order = getByOrderNo(orderNo);
        if (order == null) throw new RuntimeException("订单不存在");
        if (!order.getUserId().equals(userId)) throw new RuntimeException("无权操作他人订单");
        if (!"PAID".equals(order.getStatus())) throw new RuntimeException("只有已支付状态的订单才能催发货");

        // 简单记录催促日志，后续可扩展为发通知到商家
        log.info("用户{}催发货，订单号：{}", userId, orderNo);
        return true;
    }

    @Override
    public IPage<MallOrder> adminPageQuery(Long pageNum, Long pageSize, String orderNo, String status, Long storeId) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<MallOrder> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize);
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<MallOrder> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        if (orderNo != null && !orderNo.isEmpty()) {
            wrapper.like(MallOrder::getOrderNo, orderNo);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(MallOrder::getStatus, status);
        }
        if (storeId != null) {
            wrapper.eq(MallOrder::getStoreId, storeId);
        }
        wrapper.orderByDesc(MallOrder::getCreateTime);
        return this.page(page, wrapper);
    }

    // =========================================================================
    // 代客下单
    // =========================================================================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MallOrder createProxyOrder(Long userId, Long productId, Integer quantity, String specification,
                                       Map<String, String> addressInfo, String remark, Long proxyStaffId) {
        // 1. 查询商品
        Product product = productService.getById(productId);
        if (product == null) throw new RuntimeException("商品不存在");
        if (quantity == null || quantity <= 0) quantity = 1;

        BigDecimal price = product.getSalePrice() != null ? product.getSalePrice() : BigDecimal.ZERO;
        BigDecimal totalAmount = price.multiply(new BigDecimal(quantity));

        // 2. 会员等级
        MemberPoints memberPoints = memberPointsService.getByUserId(userId);
        String levelCode = memberPoints != null ? memberPoints.getLevelCode() : "NORMAL";
        MemberLevel memberLevel = memberLevelService.getByLevelCode(levelCode);
        BigDecimal pointsRatio = memberLevel != null ? memberLevel.getPointsRatio() : BigDecimal.ONE;

        // 3. 创建订单主表
        MallOrder order = new MallOrder();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setUserLevelCode(levelCode);
        Long storeId = StoreContext.getStoreId();
        if (storeId != null) {
            order.setStoreId(storeId);
            com.platform.module.mall.entity.Store store = storeService.getById(storeId);
            if (store != null) {
                order.setStoreName(store.getStoreName());
                order.setSubMchId(store.getSubMchId());
            }
        }
        order.setTotalAmount(totalAmount);
        order.setMemberDiscount(BigDecimal.ZERO);
        order.setCouponDiscount(BigDecimal.ZERO);
        order.setPointsDiscount(BigDecimal.ZERO);
        order.setFreightAmount(BigDecimal.ZERO);
        order.setPayAmount(totalAmount);
        order.setUsePoints(0);
        order.setPointsRatio(pointsRatio);
        order.setRewardPoints(0);
        order.setStatus("PENDING");
        order.setPayStatus(0);
        order.setRemark(remark);

        if (addressInfo != null) {
            order.setReceiverName(getVal(addressInfo, "receiverName", "name"));
            order.setReceiverPhone(getVal(addressInfo, "receiverPhone", "phone"));
            order.setReceiverProvince(getVal(addressInfo, "province", "receiverProvince"));
            order.setReceiverCity(getVal(addressInfo, "city", "receiverCity"));
            order.setReceiverDistrict(getVal(addressInfo, "district", "receiverDistrict"));
            order.setReceiverAddress(getVal(addressInfo, "detailAddress", "receiverAddress", "address"));
        }
        this.save(order);

        // 4. 创建订单明细
        MallOrderItem item = new MallOrderItem();
        item.setOrderId(order.getId());
        item.setOrderNo(order.getOrderNo());
        item.setStoreId(order.getStoreId());
        item.setProductId(productId);
        item.setProductName(product.getProductName());
        item.setProductImage(product.getProductImage() != null ? product.getProductImage() : "");
        item.setSpecification(specification != null ? specification :
                (product.getProductSpec() != null ? product.getProductSpec() : ""));
        item.setProductPrice(price);
        item.setQuantity(quantity);
        item.setTotalAmount(totalAmount);
        mallOrderItemService.save(item);

        log.info("[ProxyOrder] created: orderNo={}, userId={}, productId={}, staffId={}",
                order.getOrderNo(), userId, productId, proxyStaffId);
        return order;
    }
}
