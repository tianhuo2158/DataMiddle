package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.mall.entity.MallBalanceLog;

import java.math.BigDecimal;

/**
 * 会员余额服务接口
 */
public interface IMallBalanceService extends IService<MallBalanceLog> {

    /**
     * 查询余额流水（分页）
     *
     * @param userId   会员ID
     * @param type     流水类型（RECHARGE/CONSUME，null=全部）
     * @param current  页码
     * @param size     每页数量
     * @return 流水分页
     */
    Page<MallBalanceLog> getBalanceLogs(Long userId, String type, int current, int size);

    /**
     * 发起充值（直接充值，无需微信支付时使用）
     * 实际接入微信支付后由回调触发 confirmRecharge
     *
     * @param userId 会员ID
     * @param amount 充值金额（>0）
     * @param remark 充值备注
     * @return 生成的流水记录
     */
    MallBalanceLog recharge(Long userId, BigDecimal amount, String remark);

    /**
     * 消费扣减余额（事务方法，订单支付时调用）
     *
     * @param userId  会员ID
     * @param amount  扣减金额（>0）
     * @param orderNo 订单号
     * @return 流水记录
     */
    MallBalanceLog consume(Long userId, BigDecimal amount, String orderNo);

    /**
     * 余额退款（订单退款时调用）
     *
     * @param userId  会员ID
     * @param amount  退款金额（>0）
     * @param orderNo 订单号
     * @return 流水记录
     */
    MallBalanceLog refund(Long userId, BigDecimal amount, String orderNo);

    /**
     * 管理员手动调整余额
     *
     * @param userId    会员ID
     * @param amount    调整金额（正数充值，负数扣款）
     * @param remark    调整说明
     * @return 流水记录
     */
    MallBalanceLog adminAdjust(Long userId, BigDecimal amount, String remark);
}
