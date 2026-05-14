package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.dto.PointsExchangeRequest;
import com.platform.module.mall.dto.PointsExchangeVO;
import com.platform.module.mall.dto.PointsProductVO;

import java.util.List;

/**
 * 积分兑换服务接口
 *
 * @author Platform
 * @date 2026-02-07
 */
public interface IMallPointsExchangeService {
    
    /**
     * 查询积分兑换商品列表
     *
     * @param userId 用户ID
     * @return 商品列表
     */
    List<PointsProductVO> listExchangeProducts(Long userId);
    
    /**
     * 查询积分兑换商品详情
     *
     * @param productId 商品ID
     * @param userId 用户ID
     * @return 商品详情
     */
    PointsProductVO getExchangeProductDetail(Long productId, Long userId);
    
    /**
     * 积分兑换商品
     *
     * @param request 兑换请求
     * @param userId 用户ID
     * @return 兑换单号
     */
    String exchangeProduct(PointsExchangeRequest request, Long userId);
    
    /**
     * 查询我的兑换记录（分页）
     *
     * @param page 分页对象
     * @param userId 用户ID
     * @param status 状态（可选）
     * @return 兑换记录列表
     */
    Page<PointsExchangeVO> listMyExchanges(Page<PointsExchangeVO> page, Long userId, Integer status);
    
    /**
     * 查询兑换记录详情
     *
     * @param exchangeId 兑换单ID
     * @param userId 用户ID
     * @return 兑换记录详情
     */
    PointsExchangeVO getExchangeDetail(Long exchangeId, Long userId);
    
    /**
     * 取消兑换
     *
     * @param exchangeId 兑换单ID
     * @param userId 用户ID
     * @param reason 取消原因
     */
    void cancelExchange(Long exchangeId, Long userId, String reason);
    
    /**
     * 发货
     *
     * @param exchangeId 兑换单ID
     */
    void deliverExchange(Long exchangeId);
    
    /**
     * 确认收货
     *
     * @param exchangeId 兑换单ID
     * @param userId 用户ID
     */
    void confirmExchange(Long exchangeId, Long userId);
}
