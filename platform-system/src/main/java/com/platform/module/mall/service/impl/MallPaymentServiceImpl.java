package com.platform.module.mall.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.exception.BusinessException;
import com.platform.module.mall.dto.PaymentCallbackRequest;
import com.platform.module.mall.dto.PaymentCreateRequest;
import com.platform.module.mall.entity.MallPayment;
import com.platform.module.mall.mapper.MallPaymentMapper;
import com.platform.module.mall.service.MallPaymentService;
import com.platform.module.mall.vo.PaymentVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付服务实现类
 *
 * @author platform
 * @since 2026-02-08
 */
@Slf4j
@Service
public class MallPaymentServiceImpl implements MallPaymentService {

    @Autowired
    private MallPaymentMapper paymentMapper;

    // 支付方式映射
    private static final Map<String, String> PAY_TYPE_MAP = new HashMap<>();
    // 支付状态映射
    private static final Map<Integer, String> PAY_STATUS_MAP = new HashMap<>();

    static {
        PAY_TYPE_MAP.put("WX_PAY", "微信支付");
        PAY_TYPE_MAP.put("ALI_PAY", "支付宝支付");

        PAY_STATUS_MAP.put(0, "待支付");
        PAY_STATUS_MAP.put(1, "支付成功");
        PAY_STATUS_MAP.put(2, "支付失败");
        PAY_STATUS_MAP.put(3, "已取消");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPayment(PaymentCreateRequest request) {
        log.info("创建支付记录: orderNo={}, payType={}", request.getOrderNo(), request.getPayType());

        // 检查订单是否已有支付记录
        LambdaQueryWrapper<MallPayment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallPayment::getOrderNo, request.getOrderNo())
                .in(MallPayment::getPayStatus, 0, 1); // 待支付或已支付
        
        MallPayment existingPayment = paymentMapper.selectOne(wrapper);
        if (existingPayment != null) {
            if (existingPayment.getPayStatus() == 1) {
                throw new BusinessException("订单已支付");
            }
            return existingPayment.getId();
        }

        MallPayment payment = new MallPayment();
        payment.setGroupCode("JT001");
        payment.setOrderId(request.getOrderId());
        payment.setOrderNo(request.getOrderNo());
        payment.setPayType(request.getPayType());
        payment.setPayAmount(request.getPayAmount());
        payment.setPayStatus(0); // 待支付
        payment.setCreateTime(LocalDateTime.now());
        payment.setUpdateTime(LocalDateTime.now());

        paymentMapper.insert(payment);
        log.info("创建支付记录成功: paymentId={}", payment.getId());

        return payment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handlePaymentCallback(PaymentCallbackRequest request) {
        log.info("处理支付回调: orderNo={}, transactionId={}", 
                request.getOrderNo(), request.getTransactionId());

        LambdaQueryWrapper<MallPayment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallPayment::getOrderNo, request.getOrderNo());
        
        MallPayment payment = paymentMapper.selectOne(wrapper);
        if (payment == null) {
            throw new BusinessException("支付记录不存在");
        }

        if (payment.getPayStatus() == 1) {
            log.warn("订单已支付，忽略回调: orderNo={}", request.getOrderNo());
            return;
        }

        payment.setPayStatus(request.getPayStatus());
        payment.setTransactionId(request.getTransactionId());
        payment.setCallbackContent(request.getCallbackContent());
        payment.setPayTime(LocalDateTime.now());
        payment.setUpdateTime(LocalDateTime.now());

        paymentMapper.updateById(payment);
        log.info("支付回调处理成功: orderNo={}, payStatus={}", 
                request.getOrderNo(), request.getPayStatus());
    }

    @Override
    public PaymentVO getPaymentDetail(Long paymentId) {
        log.info("查询支付记录详情: paymentId={}", paymentId);

        MallPayment payment = paymentMapper.selectById(paymentId);
        if (payment == null) {
            throw new BusinessException("支付记录不存在");
        }

        return convertToVO(payment);
    }

    @Override
    public PaymentVO getPaymentByOrderNo(String orderNo) {
        log.info("根据订单号查询支付记录: orderNo={}", orderNo);

        LambdaQueryWrapper<MallPayment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallPayment::getOrderNo, orderNo);
        
        MallPayment payment = paymentMapper.selectOne(wrapper);
        if (payment == null) {
            throw new BusinessException("支付记录不存在");
        }

        return convertToVO(payment);
    }

    @Override
    public IPage<PaymentVO> getPaymentPage(Page<PaymentVO> page, String orderNo, 
                                           Integer payStatus, Long userId) {
        log.info("分页查询支付记录: orderNo={}, payStatus={}", orderNo, payStatus);

        LambdaQueryWrapper<MallPayment> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(orderNo), MallPayment::getOrderNo, orderNo)
                .eq(payStatus != null, MallPayment::getPayStatus, payStatus)
                .orderByDesc(MallPayment::getCreateTime);

        Page<MallPayment> paymentPage = paymentMapper.selectPage(
                new Page<>(page.getCurrent(), page.getSize()), wrapper);

        Page<PaymentVO> voPage = new Page<>(page.getCurrent(), page.getSize(), paymentPage.getTotal());
        voPage.setRecords(paymentPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(java.util.stream.Collectors.toList()));

        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelPayment(Long paymentId, Long userId) {
        log.info("取消支付: paymentId={}", paymentId);

        MallPayment payment = paymentMapper.selectById(paymentId);
        if (payment == null) {
            throw new BusinessException("支付记录不存在");
        }

        if (payment.getPayStatus() != 0) {
            throw new BusinessException("只能取消待支付的记录");
        }

        payment.setPayStatus(3); // 已取消
        payment.setUpdateTime(LocalDateTime.now());
        paymentMapper.updateById(payment);

        log.info("取消支付成功: paymentId={}", paymentId);
    }

    /**
     * 转换为VO
     */
    private PaymentVO convertToVO(MallPayment payment) {
        return PaymentVO.builder()
                .paymentId(payment.getId())
                .orderId(payment.getOrderId())
                .orderNo(payment.getOrderNo())
                .payType(payment.getPayType())
                .payTypeName(PAY_TYPE_MAP.getOrDefault(payment.getPayType(), payment.getPayType()))
                .payAmount(payment.getPayAmount())
                .payStatus(payment.getPayStatus())
                .payStatusName(PAY_STATUS_MAP.getOrDefault(payment.getPayStatus(), "未知"))
                .transactionId(payment.getTransactionId())
                .payTime(payment.getPayTime())
                .remark(payment.getRemark())
                .createTime(payment.getCreateTime())
                .build();
    }
}
