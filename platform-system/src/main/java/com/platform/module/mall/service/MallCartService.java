package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.mall.entity.MallCart;
import java.util.List;

/**
 * 购物车Service接口
 */
public interface MallCartService extends IService<MallCart> {
    
    /**
     * 添加商品到购物车
     * 
     * @param cart 购物车信息
     * @return 添加结果
     */
    boolean addToCart(MallCart cart);
    
    /**
     * 更新购物车商品数量
     * 
     * @param id 购物车ID
     * @param quantity 新数量
     * @return 更新结果
     */
    boolean updateQuantity(Long id, Integer quantity);
    
    /**
     * 删除购物车商品
     * 
     * @param id 购物车ID
     * @return 删除结果
     */
    boolean deleteCartItem(Long id);
    
    /**
     * 查询用户购物车
     * 
     * @param userId 用户ID
     * @return 购物车列表
     */
    List<MallCart> listByUserId(Long userId);
    
    /**
     * 获取购物车商品数量
     * 
     * @param userId 用户ID
     * @return 商品数量
     */
    int getCartCount(Long userId);
    
    /**
     * 清空用户购物车
     * 
     * @param userId 用户ID
     * @return 清空结果
     */
    boolean clearCart(Long userId);
    
    /**
     * 勾选/全选商品
     * 
     * @param userId 用户ID
     * @param cartItemIds 购物车商品ID列表（为空则全选）
     * @param selected 是否选中(0-否 1-是)
     * @return 更新结果
     */
    boolean selectItems(Long userId, List<Long> cartItemIds, Integer selected);
    
    /**
     * 根据ID列表删除购物车商品
     * 
     * @param cartItemIds 购物车ID列表
     * @return 删除结果
     */
    boolean deleteByIds(List<Long> cartItemIds);
}
