package com.platform.module.purchase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.purchase.entity.PurchaseReceipt;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 采购收货单Mapper接口
 */
@Mapper
public interface PurchaseReceiptMapper extends BaseMapper<PurchaseReceipt> {

    /**
     * 根据订单ID查询收货单列表
     */
    List<PurchaseReceipt> selectByOrderId(@Param("orderId") Long orderId);

    /**
     * 根据供应商ID查询收货单列表
     */
    List<PurchaseReceipt> selectBySupplierId(@Param("supplierId") Long supplierId);

    /**
     * 根据仓库ID查询收货单列表
     */
    List<PurchaseReceipt> selectByWarehouseId(@Param("warehouseId") Long warehouseId);

    /**
     * 统计指定状态的收货单数量
     */
    Integer countByStatus(@Param("status") Integer status);
}
