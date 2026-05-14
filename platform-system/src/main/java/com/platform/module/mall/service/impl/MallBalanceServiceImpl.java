package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.mall.entity.MallBalanceLog;
import com.platform.module.mall.entity.MallMember;
import com.platform.module.mall.mapper.MallBalanceLogMapper;
import com.platform.module.mall.mapper.MallMemberMapper;
import com.platform.module.mall.service.IMallBalanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 会员余额服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallBalanceServiceImpl extends ServiceImpl<MallBalanceLogMapper, MallBalanceLog>
        implements IMallBalanceService {

    private final MallMemberMapper memberMapper;
    private final MallBalanceLogMapper balanceLogMapper;

    private static final AtomicLong SEQ = new AtomicLong(0);

    @Override
    public Page<MallBalanceLog> getBalanceLogs(Long userId, String type, int current, int size) {
        LambdaQueryWrapper<MallBalanceLog> wrapper = new LambdaQueryWrapper<MallBalanceLog>()
                .eq(MallBalanceLog::getUserId, userId)
                .eq(type != null && !type.isBlank(), MallBalanceLog::getType, type)
                .orderByDesc(MallBalanceLog::getCreateTime);
        return balanceLogMapper.selectPage(new Page<>(current, size), wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MallBalanceLog recharge(Long userId, BigDecimal amount, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("充值金额必须大于0");
        }
        MallMember member = getMemberLocked(userId);
        BigDecimal before = member.getCurrentBalance() != null ? member.getCurrentBalance() : BigDecimal.ZERO;
        BigDecimal after = before.add(amount);

        // 更新会员余额
        member.setCurrentBalance(after);
        BigDecimal totalRecharge = member.getTotalRecharge() != null ? member.getTotalRecharge() : BigDecimal.ZERO;
        member.setTotalRecharge(totalRecharge.add(amount));
        memberMapper.updateById(member);

        // 写流水
        return saveLog(userId, "RECHARGE", amount, before, after,
                buildRefNo("RC"), remark != null ? remark : "在线充值", "SUCCESS");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MallBalanceLog consume(Long userId, BigDecimal amount, String orderNo) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("消费金额必须大于0");
        }
        MallMember member = getMemberLocked(userId);
        BigDecimal before = member.getCurrentBalance() != null ? member.getCurrentBalance() : BigDecimal.ZERO;
        if (before.compareTo(amount) < 0) {
            throw new RuntimeException("余额不足，当前余额：" + before);
        }
        BigDecimal after = before.subtract(amount);
        member.setCurrentBalance(after);
        memberMapper.updateById(member);

        return saveLog(userId, "CONSUME", amount.negate(), before, after,
                orderNo, "订单支付 " + (orderNo != null ? "#" + orderNo : ""), "SUCCESS");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MallBalanceLog refund(Long userId, BigDecimal amount, String orderNo) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("退款金额必须大于0");
        }
        MallMember member = getMemberLocked(userId);
        BigDecimal before = member.getCurrentBalance() != null ? member.getCurrentBalance() : BigDecimal.ZERO;
        BigDecimal after = before.add(amount);
        member.setCurrentBalance(after);
        memberMapper.updateById(member);

        return saveLog(userId, "REFUND", amount, before, after,
                orderNo, "订单退款 " + (orderNo != null ? "#" + orderNo : ""), "SUCCESS");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MallBalanceLog adminAdjust(Long userId, BigDecimal amount, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("调整金额不能为0");
        }
        MallMember member = getMemberLocked(userId);
        BigDecimal before = member.getCurrentBalance() != null ? member.getCurrentBalance() : BigDecimal.ZERO;
        BigDecimal after = before.add(amount);
        if (after.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("余额不足，当前余额：" + before);
        }
        // 充值时同步更新totalRecharge
        if (amount.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal tr = member.getTotalRecharge() != null ? member.getTotalRecharge() : BigDecimal.ZERO;
            member.setTotalRecharge(tr.add(amount));
        }
        member.setCurrentBalance(after);
        memberMapper.updateById(member);

        String type = amount.compareTo(BigDecimal.ZERO) > 0 ? "ADMIN_ADD" : "ADMIN_DEDUCT";
        return saveLog(userId, type, amount, before, after,
                buildRefNo("ADJ"), remark != null ? remark : "管理员调整", "SUCCESS");
    }

    // ===== private =====

    private MallMember getMemberLocked(Long userId) {
        MallMember member = memberMapper.selectById(userId);
        if (member == null) {
            throw new RuntimeException("会员不存在，userId=" + userId);
        }
        return member;
    }

    private MallBalanceLog saveLog(Long userId, String type, BigDecimal amount,
                                    BigDecimal before, BigDecimal after,
                                    String refNo, String remark, String status) {
        MallBalanceLog log = new MallBalanceLog();
        log.setUserId(userId);
        log.setType(type);
        log.setAmount(amount);
        log.setBeforeBalance(before);
        log.setAfterBalance(after);
        log.setRefNo(refNo);
        log.setRemark(remark);
        log.setStatus(status);
        balanceLogMapper.insert(log);
        return log;
    }

    private String buildRefNo(String prefix) {
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        long seq = SEQ.incrementAndGet() % 1000;
        return prefix + ts + String.format("%03d", seq);
    }
}
