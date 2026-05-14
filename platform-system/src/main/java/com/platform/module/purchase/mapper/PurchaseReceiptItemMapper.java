package com.platform.module.purchase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.purchase.entity.PurchaseReceiptItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 采购收货明细Mapper接口
 */
@Mapper
public interface PurchaseReceiptItemMapper extends BaseMapper<PurchaseReceiptItem> {

    /**
     * 根据收货单ID查询明细列表
     */
    List<PurchaseReceiptItem> selectByReceiptId(@Param("receiptId") Long receiptId);

    /**
     * 根据订单明细ID查询收货明细列表
     */
    List<PurchaseReceiptItem> selectByOrderItemId(@Param("orderItemId") Long orderItemId);

    /**
     * 根据商品ID查询收货明细列表
     */
    List<PurchaseReceiptItem> selectByProductId(@Param("productId") Long productId);
}
