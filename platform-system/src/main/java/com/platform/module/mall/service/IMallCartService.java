package com.platform.module.mall.service;

import com.platform.module.mall.dto.CartAddRequest;
import com.platform.module.mall.dto.CartItemVO;
import com.platform.module.mall.dto.CartUpdateRequest;

import java.util.List;

/**
 * 购物车服务接口
 *
 * @author platform
 * @since 2026-01-18
 */
public interface IMallCartService {
    
    /**
     * 添加商品到购物车
     * 
     * @param request 添加购物车请求
     * @param userId 用户ID
     * @return 购物车ID
     */
    Long addToCart(CartAddRequest request, Long userId);
    
    /**
     * 查询用户购物车列表
     * 
     * @param userId 用户ID
     * @return 购物车列表
     */
    List<CartItemVO> getCartList(Long userId);
    
    /**
     * 更新购物车商品
     * 
     * @param request 更新请求
     * @param userId 用户ID
     */
    void updateCart(CartUpdateRequest request, Long userId);
    
    /**
     * 删除购物车商品
     * 
     * @param cartId 购物车ID
     * @param userId 用户ID
     */
    void deleteCartItem(Long cartId, Long userId);
    
    /**
     * 批量删除购物车商品
     * 
     * @param cartIds 购物车ID列表
     * @param userId 用户ID
     */
    void batchDelete(List<Long> cartIds, Long userId);
    
    /**
     * 清空购物车
     * 
     * @param userId 用户ID
     */
    void clearCart(Long userId);
    
    /**
     * 选中/取消选中购物车商品
     * 
     * @param cartId 购物车ID
     * @param selected 是否选中
     * @param userId 用户ID
     */
    void selectItem(Long cartId, Boolean selected, Long userId);
    
    /**
     * 选中/取消选中购物车商品（别名方法）
     * 
     * @param cartId 购物车ID
     * @param selected 是否选中
     * @param userId 用户ID
     */
    void toggleSelect(Long cartId, Boolean selected, Long userId);
    
    /**
     * 全选/全不选
     * 
     * @param selected 是否选中
     * @param userId 用户ID
     */
    void selectAll(Boolean selected, Long userId);
    
    /**
     * 获取购物车商品数量
     * 
     * @param userId 用户ID
     * @return 商品数量
     */
    Integer getCartCount(Long userId);
}
