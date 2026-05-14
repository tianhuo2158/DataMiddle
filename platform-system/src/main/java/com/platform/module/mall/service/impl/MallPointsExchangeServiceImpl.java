package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.result.Result;
import com.platform.module.mall.dto.PointsExchangeRequest;
import com.platform.module.mall.dto.PointsExchangeVO;
import com.platform.module.mall.dto.PointsProductVO;
import com.platform.module.mall.entity.*;
import com.platform.module.mall.mapper.*;
import com.platform.module.mall.service.IMallMemberService;
import com.platform.module.mall.service.IMallPointsExchangeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 积分兑换服务实现
 *
 * @author Platform
 * @date 2026-02-07
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallPointsExchangeServiceImpl extends ServiceImpl<MallPointsExchangeMapper, MallPointsExchange> 
        implements IMallPointsExchangeService {
    
    private final MallPointsExchangeMapper exchangeMapper;
    private final MallPointsProductMapper productMapper;
    private final MallMemberMapper memberMapper;
    private final MallMemberPointsMapper pointsMapper;
    private final IMallMemberService memberService;
    
    @Override
    public List<PointsProductVO> listExchangeProducts(Long userId) {
        log.info("查询积分兑换商品列表: userId={}", userId);
        
        // 查询会员信息
        MallMember member = memberMapper.selectById(userId);
        if (member == null) {
            throw new RuntimeException("Member does not exist");
        }
        
        Integer availablePoints = member.getAvailablePoints();
        log.info("用户可用积分: {}", availablePoints);
        
        // 查询上架商品
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<MallPointsProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallPointsProduct::getStatus, 1) // 上架状态
                .le(MallPointsProduct::getStartTime, now) // 活动已开始
                .ge(MallPointsProduct::getEndTime, now) // 活动未结束
                .gt(MallPointsProduct::getStockQuantity, 0) // 有库存
                .orderByAsc(MallPointsProduct::getSortOrder);
        
        List<MallPointsProduct> products = productMapper.selectList(wrapper);
        log.info("查询到 {} 个商品", products.size());
        
        // 转换VO
        List<PointsProductVO> result = new ArrayList<>();
        for (MallPointsProduct product : products) {
            PointsProductVO vo = new PointsProductVO();
            BeanUtils.copyProperties(product, vo);
            vo.setUserAvailablePoints(availablePoints);
            
            // 查询今日已兑换次数
            Integer todayCount = getTodayExchangeCount(userId, product.getId());
            vo.setTodayExchangeCount(todayCount);
            
            // 判断是否可兑换
            checkCanExchange(vo, product, availablePoints, todayCount);
            
            result.add(vo);
        }
        
        return result;
    }
    
    @Override
    public PointsProductVO getExchangeProductDetail(Long productId, Long userId) {
        log.info("查询积分兑换商品详情: productId={}, userId={}", productId, userId);
        
        MallPointsProduct product = productMapper.selectById(productId);
        if (product == null) {
            throw new RuntimeException("Product does not exist");
        }
        
        // 查询会员信息
        MallMember member = memberMapper.selectById(userId);
        if (member == null) {
            throw new RuntimeException("Member does not exist");
        }
        
        Integer availablePoints = member.getAvailablePoints();
        
        // 转换VO
        PointsProductVO vo = new PointsProductVO();
        BeanUtils.copyProperties(product, vo);
        vo.setUserAvailablePoints(availablePoints);
        
        // 查询今日已兑换次数
        Integer todayCount = getTodayExchangeCount(userId, productId);
        vo.setTodayExchangeCount(todayCount);
        
        // 判断是否可兑换
        checkCanExchange(vo, product, availablePoints, todayCount);
        
        return vo;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String exchangeProduct(PointsExchangeRequest request, Long userId) {
        log.info("积分兑换商品: request={}, userId={}", request, userId);
        
        // 1. 查询商品信息
        MallPointsProduct product = productMapper.selectById(request.getProductId());
        if (product == null) {
            throw new RuntimeException("Product does not exist");
        }
        
        // 2. 验证商品状态
        if (product.getStatus() != 1) {
            throw new RuntimeException("Product is not available");
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(product.getStartTime()) || now.isAfter(product.getEndTime())) {
            throw new RuntimeException("Exchange activity is not in progress");
        }
        
        // 3. 验证库存
        if (product.getStockQuantity() <= 0) {
            throw new RuntimeException("Product is out of stock");
        }
        
        // 4. 查询会员信息
        MallMember member = memberMapper.selectById(userId);
        if (member == null) {
            throw new RuntimeException("Member does not exist");
        }
        
        // 5. 验证积分余额
        if (member.getAvailablePoints() < product.getRequiredPoints()) {
            throw new RuntimeException("Insufficient points");
        }
        
        // 6. 验证今日兑换次数
        if (product.getDailyLimit() > 0) {
            Integer todayCount = getTodayExchangeCount(userId, product.getId());
            if (todayCount >= product.getDailyLimit()) {
                throw new RuntimeException("Daily exchange limit exceeded");
            }
        }
        
        // 7. 扣减积分
        memberService.deductPoints(userId, product.getRequiredPoints(), "Exchange product: " + product.getProductName(), 
                "EXCHANGE", product.getId());
        
        // 8. 创建兑换记录
        MallPointsExchange exchange = new MallPointsExchange();
        exchange.setExchangeNo(generateExchangeNo());
        exchange.setUserId(userId);
        exchange.setOpenid(member.getOpenid());
        exchange.setProductId(product.getId());
        exchange.setProductCode(product.getProductCode());
        exchange.setProductName(product.getProductName());
        exchange.setPointsConsumed(product.getRequiredPoints());
        exchange.setProductCost(product.getProductCost());
        exchange.setStatus(1); // 待发货
        exchange.setExchangeTime(now);
        exchange.setReceiverName(request.getReceiverName());
        exchange.setReceiverPhone(request.getReceiverPhone());
        exchange.setReceiverAddress(request.getReceiverAddress());
        exchange.setRemark(request.getRemark());
        
        exchangeMapper.insert(exchange);
        
        // 9. 扣减商品库存
        product.setStockQuantity(product.getStockQuantity() - 1);
        productMapper.updateById(product);
        
        log.info("兑换成功: exchangeNo={}", exchange.getExchangeNo());
        
        return exchange.getExchangeNo();
    }
    
    @Override
    public Page<PointsExchangeVO> listMyExchanges(Page<PointsExchangeVO> page, Long userId, Integer status) {
        log.info("查询我的兑换记录: userId={}, status={}, page={}", userId, status, page.getCurrent());
        
        LambdaQueryWrapper<MallPointsExchange> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallPointsExchange::getUserId, userId);
        if (status != null) {
            wrapper.eq(MallPointsExchange::getStatus, status);
        }
        wrapper.orderByDesc(MallPointsExchange::getCreateTime);
        
        Page<MallPointsExchange> exchangePage = exchangeMapper.selectPage(
                new Page<>(page.getCurrent(), page.getSize()), wrapper);
        
        // 转换VO
        Page<PointsExchangeVO> result = new Page<>(page.getCurrent(), page.getSize(), exchangePage.getTotal());
        List<PointsExchangeVO> voList = new ArrayList<>();
        
        for (MallPointsExchange exchange : exchangePage.getRecords()) {
            PointsExchangeVO vo = convertToVO(exchange);
            
            // 查询商品图片
            MallPointsProduct product = productMapper.selectById(exchange.getProductId());
            if (product != null) {
                vo.setProductImage(product.getProductImage());
            }
            
            voList.add(vo);
        }
        
        result.setRecords(voList);
        
        return result;
    }
    
    @Override
    public PointsExchangeVO getExchangeDetail(Long exchangeId, Long userId) {
        log.info("查询兑换记录详情: exchangeId={}, userId={}", exchangeId, userId);
        
        MallPointsExchange exchange = exchangeMapper.selectById(exchangeId);
        if (exchange == null) {
            throw new RuntimeException("Exchange record does not exist");
        }
        
        if (!exchange.getUserId().equals(userId)) {
            throw new RuntimeException("No permission to view this record");
        }
        
        PointsExchangeVO vo = convertToVO(exchange);
        
        // 查询商品图片
        MallPointsProduct product = productMapper.selectById(exchange.getProductId());
        if (product != null) {
            vo.setProductImage(product.getProductImage());
        }
        
        return vo;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelExchange(Long exchangeId, Long userId, String reason) {
        log.info("取消兑换: exchangeId={}, userId={}, reason={}", exchangeId, userId, reason);
        
        MallPointsExchange exchange = exchangeMapper.selectById(exchangeId);
        if (exchange == null) {
            throw new RuntimeException("Exchange record does not exist");
        }
        
        if (!exchange.getUserId().equals(userId)) {
            throw new RuntimeException("No permission to cancel this record");
        }
        
        if (exchange.getStatus() != 1) {
            throw new RuntimeException("Only pending shipment can be cancelled");
        }
        
        // 更新兑换状态
        exchange.setStatus(4); // 已取消
        exchange.setCancelTime(LocalDateTime.now());
        exchange.setCancelReason(reason);
        exchangeMapper.updateById(exchange);
        
        // 退回积分
        memberService.addPoints(userId, exchange.getPointsConsumed(), 
                "Refund for cancelled exchange: " + exchange.getProductName(), 
                "EXCHANGE_REFUND", exchange.getId());
        
        // 恢复商品库存
        MallPointsProduct product = productMapper.selectById(exchange.getProductId());
        if (product != null) {
            product.setStockQuantity(product.getStockQuantity() + 1);
            productMapper.updateById(product);
        }
        
        log.info("取消成功");
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deliverExchange(Long exchangeId) {
        log.info("发货: exchangeId={}", exchangeId);
        
        MallPointsExchange exchange = exchangeMapper.selectById(exchangeId);
        if (exchange == null) {
            throw new RuntimeException("Exchange record does not exist");
        }
        
        if (exchange.getStatus() != 1) {
            throw new RuntimeException("Only pending shipment can be delivered");
        }
        
        exchange.setStatus(2); // 已发货
        exchange.setDeliveryTime(LocalDateTime.now());
        exchangeMapper.updateById(exchange);
        
        log.info("发货成功");
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmExchange(Long exchangeId, Long userId) {
        log.info("确认收货: exchangeId={}, userId={}", exchangeId, userId);
        
        MallPointsExchange exchange = exchangeMapper.selectById(exchangeId);
        if (exchange == null) {
            throw new RuntimeException("Exchange record does not exist");
        }
        
        if (!exchange.getUserId().equals(userId)) {
            throw new RuntimeException("No permission to confirm this record");
        }
        
        if (exchange.getStatus() != 2) {
            throw new RuntimeException("Only shipped can be confirmed");
        }
        
        exchange.setStatus(3); // 已完成
        exchange.setCompleteTime(LocalDateTime.now());
        exchangeMapper.updateById(exchange);
        
        log.info("确认收货成功");
    }
    
    /**
     * 查询今日兑换次数
     */
    private Integer getTodayExchangeCount(Long userId, Long productId) {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        
        LambdaQueryWrapper<MallPointsExchange> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallPointsExchange::getUserId, userId)
                .eq(MallPointsExchange::getProductId, productId)
                .in(MallPointsExchange::getStatus, 1, 2, 3) // 待发货、已发货、已完成
                .ge(MallPointsExchange::getExchangeTime, startOfDay)
                .lt(MallPointsExchange::getExchangeTime, endOfDay);
        
        return exchangeMapper.selectCount(wrapper).intValue();
    }
    
    /**
     * 检查是否可兑换
     */
    private void checkCanExchange(PointsProductVO vo, MallPointsProduct product, 
                                  Integer availablePoints, Integer todayCount) {
        LocalDateTime now = LocalDateTime.now();
        
        if (product.getStatus() != 1) {
            vo.setCanExchange(false);
            vo.setCannotExchangeReason("Product is not available");
        } else if (now.isBefore(product.getStartTime())) {
            vo.setCanExchange(false);
            vo.setCannotExchangeReason("Activity has not started yet");
        } else if (now.isAfter(product.getEndTime())) {
            vo.setCanExchange(false);
            vo.setCannotExchangeReason("Activity has ended");
        } else if (product.getStockQuantity() <= 0) {
            vo.setCanExchange(false);
            vo.setCannotExchangeReason("Out of stock");
        } else if (availablePoints < product.getRequiredPoints()) {
            vo.setCanExchange(false);
            vo.setCannotExchangeReason("Insufficient points");
        } else if (product.getDailyLimit() > 0 && todayCount >= product.getDailyLimit()) {
            vo.setCanExchange(false);
            vo.setCannotExchangeReason("Daily exchange limit exceeded");
        } else {
            vo.setCanExchange(true);
            vo.setCannotExchangeReason(null);
        }
    }
    
    /**
     * 生成兑换单号
     */
    private String generateExchangeNo() {
        return "EX" + System.currentTimeMillis();
    }
    
    /**
     * 转换为VO
     */
    private PointsExchangeVO convertToVO(MallPointsExchange exchange) {
        PointsExchangeVO vo = new PointsExchangeVO();
        BeanUtils.copyProperties(exchange, vo);
        
        // 状态文本
        String statusText;
        switch (exchange.getStatus()) {
            case 1:
                statusText = "Pending Shipment";
                break;
            case 2:
                statusText = "Shipped";
                break;
            case 3:
                statusText = "Completed";
                break;
            case 4:
                statusText = "Cancelled";
                break;
            default:
                statusText = "Unknown";
        }
        vo.setStatusText(statusText);
        
        return vo;
    }
}
