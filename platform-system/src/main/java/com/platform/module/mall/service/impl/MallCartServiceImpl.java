package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.mall.context.StoreContext;
import com.platform.module.mall.entity.MallCart;
import com.platform.module.mall.mapper.MallCartMapper;
import com.platform.module.mall.service.MallCartService;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 购物车Service实现类
 */
@Slf4j
@Service
public class MallCartServiceImpl extends ServiceImpl<MallCartMapper, MallCart> implements MallCartService {
    
    @Autowired
    private ProductService productService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addToCart(MallCart cart) {
        // 1. 查询商品信息并填充冗余字段
        Product product = productService.getById(cart.getProductId());
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        
        // 填充商品基础信息
        cart.setProductName(product.getProductName());
        // productImage是多张图片逗号分隔，取第一张作为主图
        // 商品图片（暂时置空，Product表中无productImage字段）
        cart.setProductImage("");
        // 商品单价
        cart.setProductPrice(product.getSalePrice() != null ? product.getSalePrice() : java.math.BigDecimal.ZERO);
        // 商品规格
        cart.setSpecification(product.getProductSpec() != null ? product.getProductSpec() : "");
        cart.setStock(999); // 默认库存充足（简化处理）

        
        // 注入当前门店ID
        Long storeId = StoreContext.getStoreId();
        if (storeId != null) {
            cart.setStoreId(storeId);
        }

        // 2. 查询是否已存在相同商品（同一门店+用户+商品）
        LambdaQueryWrapper<MallCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallCart::getUserId, cart.getUserId())
               .eq(MallCart::getProductId, cart.getProductId());
        if (storeId != null) {
            wrapper.eq(MallCart::getStoreId, storeId);
        }
        
        MallCart existingCart = this.getOne(wrapper);
        
        if (existingCart != null) {
            // 已存在则累加数量
            existingCart.setQuantity(existingCart.getQuantity() + cart.getQuantity());
            existingCart.setSelected(1); // 自动选中
            // 更新商品信息（防止价格等变化）
            existingCart.setProductName(cart.getProductName());
            existingCart.setProductImage(cart.getProductImage());
            existingCart.setProductPrice(cart.getProductPrice());
            existingCart.setSpecification(cart.getSpecification());
            existingCart.setStock(cart.getStock());
            return this.updateById(existingCart);
        } else {
            // 不存在则新增
            cart.setSelected(1); // 自动选中
            return this.save(cart);
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateQuantity(Long id, Integer quantity) {
        if (quantity <= 0) {
            // 数量小于等于0则删除
            return this.removeById(id);
        }
        
        LambdaUpdateWrapper<MallCart> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(MallCart::getId, id)
               .set(MallCart::getQuantity, quantity);
        
        return this.update(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCartItem(Long id) {
        return this.removeById(id);
    }
    
    @Override
    public List<MallCart> listByUserId(Long userId) {
        Long storeId = StoreContext.getStoreId();
        LambdaQueryWrapper<MallCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallCart::getUserId, userId);
        if (storeId != null) wrapper.eq(MallCart::getStoreId, storeId);
        wrapper.orderByDesc(MallCart::getCreateTime);
        
        return this.list(wrapper);
    }
    
    @Override
    public int getCartCount(Long userId) {
        Long storeId = StoreContext.getStoreId();
        LambdaQueryWrapper<MallCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallCart::getUserId, userId);
        if (storeId != null) wrapper.eq(MallCart::getStoreId, storeId);
        
        Long count = this.baseMapper.selectCount(wrapper);
        return count != null ? count.intValue() : 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean clearCart(Long userId) {
        Long storeId = StoreContext.getStoreId();
        LambdaQueryWrapper<MallCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallCart::getUserId, userId);
        if (storeId != null) wrapper.eq(MallCart::getStoreId, storeId);
        
        return this.remove(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean selectItems(Long userId, List<Long> cartItemIds, Integer selected) {
        Long storeId = StoreContext.getStoreId();
        LambdaUpdateWrapper<MallCart> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(MallCart::getUserId, userId)
               .set(MallCart::getSelected, selected);
        if (storeId != null) wrapper.eq(MallCart::getStoreId, storeId);
        
        if (cartItemIds != null && !cartItemIds.isEmpty()) {
            wrapper.in(MallCart::getId, cartItemIds);
        }
        
        return this.update(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteByIds(List<Long> cartItemIds) {
        if (cartItemIds == null || cartItemIds.isEmpty()) {
            return true;
        }
        
        return this.removeByIds(cartItemIds);
    }
}
