package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.GiftOrder;
import com.platform.module.mall.entity.MallOrder;
import com.platform.module.mall.mapper.GiftOrderMapper;
import com.platform.module.mall.service.MallOrderService;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.mapper.ProductMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 送礼订单 Controller
 * <p>
 * 流程：
 * 1. A 用户选择商品 → /mall/gift-order/create → 生成 giftToken，创建礼物订单
 * 2. A 用户支付后，礼物状态变为 PENDING_ADDRESS
 * 3. A 分享链接（含 giftToken）给 B
 * 4. B 通过 /mall/gift-order/info?token=xxx 查看礼物信息
 * 5. B 通过 /mall/gift-order/receive 提交收货地址
 * 6. 系统自动安排发货
 */
@Slf4j
@RestController
@RequestMapping("/mall/gift-order")
@RequiredArgsConstructor
@Tag(name = "送礼订单", description = "礼物订单创建、查看、填写地址")
public class GiftOrderController {

    private final GiftOrderMapper giftOrderMapper;
    private final MallOrderService mallOrderService;
    private final ProductMapper productMapper;

    /**
     * 创建送礼订单
     * A 用户选择商品后调用，生成礼物令牌和订单
     */
    @Operation(summary = "创建送礼订单", description = "A用户购买礼物，生成唯一分享令牌")
    @PostMapping("/create")
    @Transactional
    public Result<Map<String, Object>> create(
            @RequestBody Map<String, Object> params,
            @RequestAttribute("userId") Long userId) {
        try {
            Long productId = Long.valueOf(params.get("productId").toString());
            Integer quantity = params.containsKey("quantity")
                    ? Integer.valueOf(params.get("quantity").toString()) : 1;
            String message = params.containsKey("message") ? params.get("message").toString() : "";

            // 查询商品信息
            Product product = productMapper.selectById(productId);
            if (product == null) return Result.fail("商品不存在");

            // 生成礼物令牌（唯一）
            String giftToken = "GIFT" + System.currentTimeMillis() + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();

            // 生成礼物订单号
            String giftOrderNo = "GO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                    + userId.toString().substring(Math.max(0, userId.toString().length() - 4));

            BigDecimal unitPrice = product.getSalePrice() != null ? product.getSalePrice() : BigDecimal.ZERO;
            BigDecimal totalAmount = unitPrice.multiply(BigDecimal.valueOf(quantity));

            // 创建礼物订单记录
            GiftOrder giftOrder = new GiftOrder();
            giftOrder.setGiftOrderNo(giftOrderNo);
            giftOrder.setSenderId(userId);
            giftOrder.setProductId(productId);
            giftOrder.setProductName(product.getProductName());
            giftOrder.setProductImage(product.getProductImage());
            giftOrder.setQuantity(quantity);
            giftOrder.setUnitPrice(unitPrice);
            giftOrder.setTotalAmount(totalAmount);
            giftOrder.setGiftMessage(message);
            giftOrder.setGiftToken(giftToken);
            giftOrder.setStatus("PENDING_ADDRESS");
            giftOrder.setTokenExpireTime(LocalDateTime.now().plusDays(7));
            giftOrderMapper.insert(giftOrder);

            // 同时创建商城订单（礼物模式，无需地址）
            try {
                Map<String, String> addressInfo = new HashMap<>();
                addressInfo.put("receiverName", "礼物收件人待填写");
                addressInfo.put("receiverPhone", "");
                addressInfo.put("province", "");
                addressInfo.put("city", "");
                addressInfo.put("district", "");
                addressInfo.put("detailAddress", "");
                MallOrder order = mallOrderService.createOrder(
                        userId, null, productId, quantity,
                        null, null, addressInfo, "送礼订单-" + giftToken);
                giftOrder.setOrderNo(order.getOrderNo());
                giftOrder.setStatus("PENDING_ADDRESS");
                giftOrderMapper.updateById(giftOrder);
            } catch (Exception e) {
                log.warn("创建礼物关联订单失败，继续: {}", e.getMessage());
            }

            Map<String, Object> result = new HashMap<>();
            result.put("giftOrderNo", giftOrderNo);
            result.put("orderNo", giftOrder.getOrderNo() != null ? giftOrder.getOrderNo() : giftOrderNo);
            result.put("token", giftToken);
            result.put("productName", product.getProductName());
            result.put("totalAmount", totalAmount);
            result.put("expireTime", giftOrder.getTokenExpireTime());
            log.info("创建送礼订单成功: userId={}, giftOrderNo={}, token={}", userId, giftOrderNo, giftToken);
            return Result.success("礼物已准备好！", result);
        } catch (Exception e) {
            log.error("创建送礼订单失败: userId={}", userId, e);
            return Result.fail("创建失败：" + e.getMessage());
        }
    }

    /**
     * 查看礼物信息（B 端收礼）
     * 通过 token 查询礼物详情，不显示价格
     */
    @Operation(summary = "通过令牌查看礼物信息", description = "B用户点击链接后查看礼物内容（不含价格）")
    @GetMapping("/info")
    public Result<Map<String, Object>> info(@RequestParam String token) {
        try {
            LambdaQueryWrapper<GiftOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(GiftOrder::getGiftToken, token);
            wrapper.eq(GiftOrder::getIsDeleted, 0);
            GiftOrder giftOrder = giftOrderMapper.selectOne(wrapper);
            if (giftOrder == null) {
                return Result.fail("礼物不存在或已过期");
            }
            if (giftOrder.getTokenExpireTime() != null
                    && giftOrder.getTokenExpireTime().isBefore(LocalDateTime.now())) {
                return Result.fail("礼物链接已过期");
            }

            // 查询发件人昵称（简单处理）
            Map<String, Object> info = new HashMap<>();
            info.put("productName", giftOrder.getProductName());
            info.put("productImage", giftOrder.getProductImage());
            info.put("quantity", giftOrder.getQuantity());
            info.put("message", giftOrder.getGiftMessage());
            info.put("token", token);
            info.put("status", giftOrder.getStatus());
            info.put("senderNickname", "好友");
            info.put("expireTime", giftOrder.getTokenExpireTime());
            // 如果已填写地址，则告知已填写
            info.put("addressSubmitted", giftOrder.getReceiverName() != null && !giftOrder.getReceiverName().isBlank());
            return Result.success("查询成功", info);
        } catch (Exception e) {
            log.error("查询礼物信息失败 token={}", token, e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }

    /**
     * B 端提交收货地址
     */
    @Operation(summary = "收礼人提交收货地址", description = "B用户填写并提交收货地址后，触发发货流程")
    @PostMapping("/receive")
    @Transactional
    public Result<Map<String, Object>> receive(@RequestBody Map<String, Object> params) {
        try {
            String token = params.get("token").toString();
            String receiverName = params.containsKey("receiverName") ? params.get("receiverName").toString() : "";
            String receiverPhone = params.containsKey("receiverPhone") ? params.get("receiverPhone").toString() : "";
            String province = params.containsKey("province") ? params.get("province").toString() : "";
            String city = params.containsKey("city") ? params.get("city").toString() : "";
            String district = params.containsKey("district") ? params.get("district").toString() : "";
            String address = params.containsKey("address") ? params.get("address").toString() : "";

            if (receiverName.isBlank() || receiverPhone.isBlank()) {
                return Result.fail("请填写收件人姓名和手机号");
            }

            LambdaQueryWrapper<GiftOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(GiftOrder::getGiftToken, token);
            GiftOrder giftOrder = giftOrderMapper.selectOne(wrapper);
            if (giftOrder == null) return Result.fail("礼物不存在");
            if ("COMPLETED".equals(giftOrder.getStatus()) || "SHIPPED".equals(giftOrder.getStatus())) {
                return Result.fail("礼物已发货，不可重复填写地址");
            }

            // 更新收货地址
            giftOrder.setReceiverName(receiverName);
            giftOrder.setReceiverPhone(receiverPhone);
            giftOrder.setProvince(province);
            giftOrder.setCity(city);
            giftOrder.setDistrict(district);
            giftOrder.setAddress(address);
            giftOrder.setStatus("PROCESSING");
            giftOrder.setAddressSubmitTime(LocalDateTime.now());
            giftOrderMapper.updateById(giftOrder);

            log.info("礼物收货地址已提交: token={}, receiver={}", token, receiverName);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "地址已提交，礼物将尽快发出！");
            return Result.success("地址提交成功", result);
        } catch (Exception e) {
            log.error("提交礼物收货地址失败", e);
            return Result.fail("提交失败：" + e.getMessage());
        }
    }

    /**
     * 查询送礼人的礼物列表（我送出的礼物）
     */
    @Operation(summary = "我送出的礼物列表", description = "查询当前用户送出的所有礼物订单")
    @GetMapping("/sent")
    public Result<List<GiftOrder>> sentGifts(@RequestAttribute("userId") Long userId) {
        try {
            LambdaQueryWrapper<GiftOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(GiftOrder::getSenderId, userId);
            wrapper.orderByDesc(GiftOrder::getCreateTime);
            List<GiftOrder> list = giftOrderMapper.selectList(wrapper);
            return Result.success("查询成功", list);
        } catch (Exception e) {
            log.error("查询送出礼物失败: userId={}", userId, e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }
}
