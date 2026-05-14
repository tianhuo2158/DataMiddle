package com.platform.module.mall.controller;

import com.platform.common.result.Result;
import com.platform.module.mall.entity.MallCart;
import com.platform.module.mall.service.MallCartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 购物车Controller
 */
@Slf4j
@RestController
@RequestMapping("/mall/cart")
@Tag(name = "购物车管理", description = "购物车增删改查")
public class MallCartController {
    
    @Autowired
    private MallCartService mallCartService;
    
    /**
     * 添加商品到购物车
     */
    @PostMapping("/add")
    @Operation(summary = "添加商品到购物车")
    public Result<Void> addToCart(@RequestBody MallCart cart,
                                  @RequestAttribute("userId") Long userId,
                                  @RequestAttribute(value = "openid", required = false) String openid) {
        cart.setUserId(userId);
        if (openid != null) cart.setOpenid(openid);
        boolean success = mallCartService.addToCart(cart);
        if (success) {
            return Result.success("添加成功", null);
        }
        return Result.fail("添加失败");
    }
    
    /**
     * 更新购物车商品数量
     */
    @PutMapping("/update-quantity/{id}")
    @Operation(summary = "更新商品数量")
    public Result<Void> updateQuantity(@PathVariable Long id, @RequestParam Integer quantity) {
        boolean success = mallCartService.updateQuantity(id, quantity);
        if (success) {
            return Result.success("更新成功", null);
        }
        return Result.fail("更新失败");
    }
    
    /**
     * 删除购物车商品
     */
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除购物车商品")
    public Result<Void> deleteCartItem(@PathVariable Long id) {
        boolean success = mallCartService.deleteCartItem(id);
        if (success) {
            return Result.success("删除成功", null);
        }
        return Result.fail("删除失败");
    }
    
    /**
     * 查询用户购物车
     */
    @GetMapping("/list")
    @Operation(summary = "查询用户购物车")
    public Result<List<MallCart>> listByUserId(@RequestAttribute("userId") Long userId) {
        List<MallCart> list = mallCartService.listByUserId(userId);
        return Result.success("查询成功", list);
    }
    
    /**
     * 获取购物车商品数量
     */
    @GetMapping("/count")
    @Operation(summary = "获取购物车商品数量")
    public Result<Integer> getCartCount(@RequestAttribute("userId") Long userId) {
        int count = mallCartService.getCartCount(userId);
        return Result.success("查询成功", count);
    }
    
    /**
     * 清空用户购物车
     */
    @DeleteMapping("/clear")
    @Operation(summary = "清空购物车")
    public Result<Void> clearCart(@RequestAttribute("userId") Long userId) {
        boolean success = mallCartService.clearCart(userId);
        if (success) {
            return Result.success("清空成功", null);
        }
        return Result.fail("清空失败");
    }
    
    /**
     * 勾选/全选商品
     */
    @PutMapping("/select")
    @Operation(summary = "勾选或全选商品")
    public Result<Void> selectItems(@RequestAttribute("userId") Long userId,
                                     @RequestParam(required = false) List<Long> cartItemIds,
                                     @RequestParam Integer selected) {
        boolean success = mallCartService.selectItems(userId, cartItemIds, selected);
        if (success) {
            return Result.success("操作成功", null);
        }
        return Result.fail("操作失败");
    }
}
