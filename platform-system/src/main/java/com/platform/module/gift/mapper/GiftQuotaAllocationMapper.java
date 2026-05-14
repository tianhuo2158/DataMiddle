package com.platform.module.gift.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.gift.entity.GiftQuotaAllocation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface GiftQuotaAllocationMapper extends BaseMapper<GiftQuotaAllocation> {

    /**
     * 分页查询赠品配额（带可用配额）
     */
    @Select("<script>" +
            "SELECT id, alloc_code, warehouse_id, warehouse_name, warehouse_category," +
            " product_id, product_code, product_name, activity_id, activity_type, channel_tag," +
            " total_quota, used_qty, reserved_qty, available_qty," +
            " physical_warehouse_id, physical_locked_qty," +
            " cost_center, cost_per_unit, quota_start_time, quota_end_time, status, remark," +
            " create_by, create_time, update_time" +
            " FROM tb_gift_quota_allocation" +
            " WHERE is_deleted = 0" +
            "<if test='warehouseId != null'> AND warehouse_id = #{warehouseId}</if>" +
            "<if test='productId != null'> AND product_id = #{productId}</if>" +
            "<if test='activityType != null and activityType != \"\"'> AND activity_type = #{activityType}</if>" +
            "<if test='channelTag != null and channelTag != \"\"'> AND channel_tag = #{channelTag}</if>" +
            "<if test='status != null'> AND status = #{status}</if>" +
            " ORDER BY create_time DESC" +
            "</script>")
    IPage<GiftQuotaAllocation> selectPage(Page<GiftQuotaAllocation> page,
                                          @Param("warehouseId") Long warehouseId,
                                          @Param("productId") Long productId,
                                          @Param("activityType") String activityType,
                                          @Param("channelTag") String channelTag,
                                          @Param("status") Integer status);

    /**
     * 查询某商品在某渠道的可用配额（乐观锁更新前先读）
     */
    @Select("SELECT * FROM tb_gift_quota_allocation " +
            "WHERE product_id = #{productId} AND channel_tag = #{channelTag} " +
            "AND status = 1 AND is_deleted = 0 " +
            "AND (quota_end_time IS NULL OR quota_end_time > NOW()) " +
            "ORDER BY available_qty DESC LIMIT 1")
    GiftQuotaAllocation findAvailableByProductAndChannel(@Param("productId") Long productId,
                                                          @Param("channelTag") String channelTag);

    /**
     * 原子扣减配额（使用数据库行级锁）
     */
    @Update("UPDATE tb_gift_quota_allocation " +
            "SET used_qty = used_qty + #{qty}, update_time = NOW() " +
            "WHERE id = #{allocId} AND available_qty >= #{qty} AND is_deleted = 0")
    int deductQuota(@Param("allocId") Long allocId, @Param("qty") int qty);

    /**
     * 原子预占配额
     */
    @Update("UPDATE tb_gift_quota_allocation " +
            "SET reserved_qty = reserved_qty + #{qty}, update_time = NOW() " +
            "WHERE id = #{allocId} AND available_qty >= #{qty} AND is_deleted = 0")
    int reserveQuota(@Param("allocId") Long allocId, @Param("qty") int qty);

    /**
     * 释放预占配额（取消订单时）
     */
    @Update("UPDATE tb_gift_quota_allocation " +
            "SET reserved_qty = GREATEST(0, reserved_qty - #{qty}), update_time = NOW() " +
            "WHERE id = #{allocId} AND is_deleted = 0")
    int releaseReservedQuota(@Param("allocId") Long allocId, @Param("qty") int qty);

    /**
     * 查询某礼盒BOM中所有赠品组件的配额状态
     */
    @Select("SELECT qa.* FROM tb_gift_quota_allocation qa " +
            "INNER JOIN tb_bom_detail bd ON bd.material_id = qa.product_id " +
            "INNER JOIN tb_bom b ON b.id = bd.bom_id " +
            "WHERE b.product_id = #{bundleProductId} " +
            "AND bd.is_gift_item = 1 AND bd.status = 1 " +
            "AND qa.channel_tag = #{channelTag} AND qa.status = 1 AND qa.is_deleted = 0")
    List<GiftQuotaAllocation> findBundleGiftQuotas(@Param("bundleProductId") Long bundleProductId,
                                                    @Param("channelTag") String channelTag);

    /**
     * 统计各渠道赠品配额使用率
     */
    @Select("SELECT channel_tag, activity_type," +
            " SUM(total_quota) AS totalQuota," +
            " SUM(used_qty) AS usedQty," +
            " SUM(reserved_qty) AS reservedQty," +
            " SUM(available_qty) AS availableQty," +
            " ROUND(SUM(used_qty) * 100.0 / NULLIF(SUM(total_quota), 0), 2) AS usageRate" +
            " FROM tb_gift_quota_allocation" +
            " WHERE is_deleted = 0 AND status IN (1,2)" +
            " GROUP BY channel_tag, activity_type" +
            " ORDER BY usageRate DESC")
    List<java.util.Map<String, Object>> statsByChannel();
}
