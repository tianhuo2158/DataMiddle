package com.platform.module.presale.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.presale.entity.VirtualWarehouseQuota;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
@Mapper
public interface VirtualWarehouseQuotaMapper extends BaseMapper<VirtualWarehouseQuota> {

    @Update("UPDATE virtual_warehouse_quota SET reserved_qty = reserved_qty + #{qty}, version = version + 1 " +
            "WHERE warehouse_id=#{warehouseId} AND product_id=#{productId} AND activity_id=#{activityId} " +
            "AND (total_quota - reserved_qty - confirmed_qty) >= #{qty} AND is_deleted=0")
    int reserveQuota(@Param("warehouseId") Long warehouseId,
                     @Param("productId") Long productId,
                     @Param("activityId") Long activityId,
                     @Param("qty") int qty);

    @Update("UPDATE virtual_warehouse_quota SET reserved_qty = GREATEST(0, reserved_qty - #{qty}), version = version + 1 " +
            "WHERE warehouse_id=#{warehouseId} AND product_id=#{productId} AND activity_id=#{activityId} AND is_deleted=0")
    int releaseReserved(@Param("warehouseId") Long warehouseId,
                        @Param("productId") Long productId,
                        @Param("activityId") Long activityId,
                        @Param("qty") int qty);

    @Update("UPDATE virtual_warehouse_quota SET reserved_qty = GREATEST(0, reserved_qty - #{qty}), " +
            "confirmed_qty = confirmed_qty + #{qty}, version = version + 1 " +
            "WHERE warehouse_id=#{warehouseId} AND product_id=#{productId} AND activity_id=#{activityId} AND is_deleted=0")
    int confirmQuota(@Param("warehouseId") Long warehouseId,
                     @Param("productId") Long productId,
                     @Param("activityId") Long activityId,
                     @Param("qty") int qty);
}
