package com.platform.module.mall.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.CouponTemplate;
import com.platform.module.mall.entity.PosOrder;
import com.platform.module.mall.entity.UserCoupon;
import com.platform.module.mall.mapper.CouponTemplateMapper;
import com.platform.module.mall.mapper.PosOrderMapper;
import com.platform.module.mall.mapper.UserCouponMapper;
import com.platform.module.mall.service.IMemberIdentityService;
import com.platform.module.mall.service.IPosOrderService;
import com.platform.module.mall.service.MemberPointsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PosOrderServiceImpl implements IPosOrderService {

    private final PosOrderMapper posOrderMapper;
    private final UserCouponMapper userCouponMapper;
    private final CouponTemplateMapper couponTemplateMapper;
    private final IMemberIdentityService identityService;
    private final MemberPointsService memberPointsService;

    /**
     * 积分比率：消费1元=10积分
     */
    private static final int POINTS_PER_YUAN = 10;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> pushPosOrder(Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();

        // 1. 防重复：检查posOrderNo是否已处理
        String posOrderNo = (String) request.get("posOrderNo");
        if (posOrderNo != null) {
            PosOrder existing = posOrderMapper.selectByPosOrderNo(posOrderNo);
            if (existing != null) {
                result.put("success", true);
                result.put("message", "订单已处理（重复推送）");
                result.put("orderId", existing.getId());
                return result;
            }
        }

        // 2. 身份识别：phone/cardNo → memberId
        String phone = (String) request.get("phone");
        String cardNo = (String) request.get("cardNo");
        Long memberId = identityService.identify(phone, null, null, cardNo, null);

        // 3. 核销码处理
        String couponCode = (String) request.get("couponCode");
        BigDecimal couponDiscount = BigDecimal.ZERO;
        if (couponCode != null && !couponCode.isEmpty()) {
            couponDiscount = redeemCoupon(couponCode, memberId);
        }

        // 4. 构建POS订单
        PosOrder posOrder = new PosOrder();
        posOrder.setPosOrderNo(posOrderNo);
        posOrder.setPlatformOrderNo("POS" + System.currentTimeMillis());
        posOrder.setMemberId(memberId);
        posOrder.setStoreId(getLongValue(request, "storeId"));
        posOrder.setStoreName((String) request.getOrDefault("storeName", ""));
        posOrder.setCashierId((String) request.getOrDefault("cashierId", ""));

        BigDecimal originalAmount = getBigDecimalValue(request, "originalAmount");
        BigDecimal payAmount = getBigDecimalValue(request, "payAmount");
        if (payAmount == null) {
            payAmount = originalAmount != null ? originalAmount.subtract(couponDiscount) : BigDecimal.ZERO;
        }

        posOrder.setOriginalAmount(originalAmount != null ? originalAmount : BigDecimal.ZERO);
        posOrder.setDiscountAmount(couponDiscount);
        posOrder.setPayAmount(payAmount);
        posOrder.setPayMethod((String) request.getOrDefault("payMethod", "WECHAT"));
        posOrder.setCouponCode(couponCode);
        posOrder.setStatus("PAID");
        posOrder.setConsumeTime(LocalDateTime.now());
        posOrder.setItemsJson(JSON.toJSONString(request.get("items")));
        posOrder.setRawRequest(JSON.toJSONString(request));
        posOrder.setPointsSettled(0);

        // 5. 积分计算（实付金额 × POINTS_PER_YUAN）
        int earnedPoints = 0;
        if (memberId != null && payAmount.compareTo(BigDecimal.ZERO) > 0) {
            earnedPoints = payAmount.setScale(0, RoundingMode.FLOOR).intValue() * POINTS_PER_YUAN;
            posOrder.setEarnedPoints(earnedPoints);
        }
        posOrderMapper.insert(posOrder);

        // 6. 积分结算（异步最好，这里同步处理）
        if (memberId != null && earnedPoints > 0) {
            try {
                memberPointsService.addPoints(memberId, earnedPoints, "POS消费积分: " + posOrder.getPlatformOrderNo());
                // 更新积分结算状态
                posOrderMapper.update(null, new LambdaUpdateWrapper<PosOrder>()
                        .eq(PosOrder::getId, posOrder.getId())
                        .set(PosOrder::getPointsSettled, 1));
            } catch (Exception e) {
                log.error("POS积分结算失败: posOrderId={}", posOrder.getId(), e);
            }
        }

        // 7. 组装返回
        result.put("success", true);
        result.put("orderId", posOrder.getId());
        result.put("platformOrderNo", posOrder.getPlatformOrderNo());
        result.put("memberId", memberId);
        result.put("earnedPoints", earnedPoints);

        if (memberId != null) {
            try {
                var points = memberPointsService.getByUserId(memberId);
                result.put("availablePoints", points != null ? points.getAvailablePoints() : 0);
            } catch (Exception e) {
                result.put("availablePoints", 0);
            }
        }

        log.info("POS订单处理完成: posOrderNo={}, memberId={}, earnedPoints={}", posOrderNo, memberId, earnedPoints);
        return result;
    }

    @Override
    public Map<String, Object> verifyCouponCode(String couponCode, Long storeId) {
        Map<String, Object> result = new HashMap<>();
        try {

        // 1. First try user_coupon (personal coupon assigned to a member)
        UserCoupon userCoupon = userCouponMapper.selectOne(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getCouponCode, couponCode)
                .last("LIMIT 1"));

        if (userCoupon != null) {
            if (userCoupon.getUseStatus() != null && userCoupon.getUseStatus() != 0) {
                result.put("valid", false);
                result.put("message", "优惠券已使用或已过期");
                return result;
            }
            if (userCoupon.getEndTime() != null && userCoupon.getEndTime().isBefore(LocalDateTime.now())) {
                result.put("valid", false);
                result.put("message", "优惠券已过期");
                return result;
            }
            result.put("valid", true);
            result.put("source", "user_coupon");
            result.put("couponName", userCoupon.getCouponName());
            result.put("couponType", userCoupon.getCouponType());
            result.put("discountAmount", userCoupon.getDiscountAmount());
            result.put("discountRate", userCoupon.getDiscountRate());
            result.put("minAmount", userCoupon.getMinAmount());
            result.put("memberId", userCoupon.getUserId());
            result.put("endTime", userCoupon.getEndTime());
            return result;
        }

        // 2. Fallback: try coupon_template (store-level coupon code)
        CouponTemplate template = couponTemplateMapper.selectOne(new LambdaQueryWrapper<CouponTemplate>()
                .eq(CouponTemplate::getCouponCode, couponCode)
                .eq(CouponTemplate::getStatus, 1));

        if (template == null) {
            result.put("valid", false);
            result.put("message", "优惠券不存在或已下架");
            return result;
        }
        if (template.getEndTime() != null && template.getEndTime().isBefore(LocalDateTime.now())) {
            result.put("valid", false);
            result.put("message", "优惠券活动已过期");
            return result;
        }

        result.put("valid", true);
        result.put("source", "coupon_template");
        result.put("couponName", template.getCouponName());
        result.put("couponType", template.getCouponType());
        result.put("discountAmount", template.getDiscountAmount());
        result.put("discountRate", template.getDiscountRate());
        result.put("minAmount", template.getMinAmount());
        result.put("endTime", template.getEndTime());
        return result;

        } catch (Exception e) {
            log.error("verifyCouponCode error: couponCode={}, error={}", couponCode, e.getMessage(), e);
            result.put("valid", false);
            result.put("message", "验券失败: " + e.getMessage());
            return result;
        }
    }

    @Override
    public Page<PosOrder> pageByStore(int current, int size, Long storeId, String status) {
        LambdaQueryWrapper<PosOrder> wrapper = new LambdaQueryWrapper<>();
        if (storeId != null) wrapper.eq(PosOrder::getStoreId, storeId);
        if (status != null && !status.isEmpty()) wrapper.eq(PosOrder::getStatus, status);
        wrapper.eq(PosOrder::getIsDeleted, 0);
        wrapper.orderByDesc(PosOrder::getConsumeTime);
        return posOrderMapper.selectPage(new Page<>(current, size), wrapper);
    }

    @Override
    public List<PosOrder> getMemberPosOrders(Long memberId) {
        return posOrderMapper.selectByMemberId(memberId);
    }

    @Override
    @Transactional
    public void refundPosOrder(String posOrderNo, String reason) {
        PosOrder posOrder = posOrderMapper.selectByPosOrderNo(posOrderNo);
        if (posOrder == null) {
            throw new RuntimeException("POS订单不存在: " + posOrderNo);
        }
        if ("REFUNDED".equals(posOrder.getStatus())) {
            throw new RuntimeException("订单已退款，请勿重复操作");
        }
        posOrderMapper.update(null, new LambdaUpdateWrapper<PosOrder>()
                .eq(PosOrder::getId, posOrder.getId())
                .set(PosOrder::getStatus, "REFUNDED"));

        // 扣回积分
        if (posOrder.getMemberId() != null && posOrder.getEarnedPoints() != null
                && posOrder.getEarnedPoints() > 0 && posOrder.getPointsSettled() == 1) {
            try {
                memberPointsService.deductPoints(posOrder.getMemberId(), posOrder.getEarnedPoints(),
                        "POS退款扣回积分: " + posOrderNo);
            } catch (Exception e) {
                log.warn("POS退款积分扣回失败: posOrderNo={}", posOrderNo, e);
            }
        }
        log.info("POS订单退款: posOrderNo={}, reason={}", posOrderNo, reason);
    }

    @Override
    public Map<String, Object> getStoreSummary(Long storeId, String startDate, String endDate) {
        LocalDateTime start = LocalDateTime.parse(startDate + "T00:00:00");
        LocalDateTime end = LocalDateTime.parse(endDate + "T23:59:59");
        List<PosOrder> orders = posOrderMapper.selectByStoreAndTime(storeId, start, end);

        long totalOrders = orders.size();
        BigDecimal totalAmount = orders.stream()
                .filter(o -> !"REFUNDED".equals(o.getStatus()) && !"CANCELLED".equals(o.getStatus()))
                .map(PosOrder::getPayAmount).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long memberOrders = orders.stream().filter(o -> o.getMemberId() != null).count();
        int totalPoints = orders.stream()
                .filter(o -> o.getEarnedPoints() != null)
                .mapToInt(PosOrder::getEarnedPoints).sum();

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalOrders", totalOrders);
        summary.put("totalAmount", totalAmount);
        summary.put("memberOrders", memberOrders);
        summary.put("memberRate", totalOrders > 0 ? String.format("%.1f%%", memberOrders * 100.0 / totalOrders) : "0%");
        summary.put("totalPointsIssued", totalPoints);
        return summary;
    }

    /**
     * 在POS订单中核销优惠券，返回优惠金额
     */
    private BigDecimal redeemCoupon(String couponCode, Long memberId) {
        UserCoupon coupon = userCouponMapper.selectOne(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getCouponCode, couponCode));
        if (coupon == null || (coupon.getUseStatus() != null && coupon.getUseStatus() != 0)) {
            return BigDecimal.ZERO;
        }
        // 核销
        userCouponMapper.update(null, new LambdaUpdateWrapper<UserCoupon>()
                .eq(UserCoupon::getId, coupon.getId())
                .set(UserCoupon::getUseStatus, 1)
                .set(UserCoupon::getUseTime, LocalDateTime.now()));
        return coupon.getDiscountAmount() != null ? coupon.getDiscountAmount() : BigDecimal.ZERO;
    }

    private Long getLongValue(Map<String, Object> map, String key) {
        Object val = map.get(key);
        if (val == null) return null;
        return Long.parseLong(val.toString());
    }

    private BigDecimal getBigDecimalValue(Map<String, Object> map, String key) {
        Object val = map.get(key);
        if (val == null) return null;
        return new BigDecimal(val.toString());
    }
}
