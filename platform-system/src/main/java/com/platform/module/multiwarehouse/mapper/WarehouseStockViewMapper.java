package com.platform.module.multiwarehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.multiwarehouse.entity.WarehouseStockView;
import com.platform.module.multiwarehouse.vo.WarehouseStockSummaryVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface WarehouseStockViewMapper extends BaseMapper<WarehouseStockView> {

    @Select("<script>" +
        "SELECT w.id, w.sCKMC AS warehouseName, w.warehouse_category AS warehouseCategory, " +
        "       w.sCKBM AS warehouseCode, w.sCity AS city, w.iYXJ AS priority, " +
        "       COALESCE(SUM(s.total_qty),0) AS totalQty, " +
        "       COALESCE(SUM(s.available_qty),0) AS availableQty, " +
        "       COALESCE(SUM(s.locked_qty),0) AS lockedQty, " +
        "       COALESCE(SUM(s.in_transit_qty),0) AS inTransitQty, " +
        "       COALESCE(SUM(s.presale_qty),0) AS presaleQty, " +
        "       COALESCE(SUM(s.transferable_qty),0) AS transferableQty, " +
        "       COUNT(DISTINCT s.product_id) AS skuCount " +
        "FROM tb_warehouse w " +
        "LEFT JOIN tb_warehouse_stock_view s ON s.warehouse_id = w.id " +
        "<where>" +
        "  <if test='category != null and category != \"\"'> AND w.warehouse_category = #{category} </if>" +
        "  <if test='city != null and city != \"\"'> AND w.sCity LIKE CONCAT('%',#{city},'%') </if>" +
        "  <if test='parentId != null'> AND w.parent_warehouse_id = #{parentId} </if>" +
        "  AND w.iXTSY = 1" +
        "</where>" +
        "GROUP BY w.id, w.sCKMC, w.warehouse_category, w.sCKBM, w.sCity, w.iYXJ " +
        "ORDER BY w.warehouse_category, w.iYXJ" +
        "</script>")
    List<WarehouseStockSummaryVO> queryWarehouseStockSummary(
        @Param("category") String category,
        @Param("city") String city,
        @Param("parentId") Long parentId
    );

    @Select("<script>" +
        "SELECT v.*, w.sCKMC AS warehouseName2, w.warehouse_category, w.virtual_type, " +
        "       w.latitude, w.longitude, w.service_radius, w.parent_warehouse_id " +
        "FROM tb_warehouse_stock_view v " +
        "JOIN tb_warehouse w ON w.id = v.warehouse_id " +
        "<where>" +
        "  <if test='warehouseId != null'> AND v.warehouse_id = #{warehouseId} </if>" +
        "  <if test='category != null and category != \"\"'> AND v.warehouse_category = #{category} </if>" +
        "  <if test='productCode != null and productCode != \"\"'> AND v.product_code LIKE CONCAT('%',#{productCode},'%') </if>" +
        "  <if test='productName != null and productName != \"\"'> AND v.product_name LIKE CONCAT('%',#{productName},'%') </if>" +
        "  <if test='lowStock == true'> AND v.available_qty &lt;= v.replenish_threshold </if>" +
        "</where>" +
        "ORDER BY v.warehouse_id, v.product_code" +
        "</script>")
    IPage<WarehouseStockView> pageWarehouseStock(
        Page<WarehouseStockView> page,
        @Param("warehouseId") Long warehouseId,
        @Param("category") String category,
        @Param("productCode") String productCode,
        @Param("productName") String productName,
        @Param("lowStock") Boolean lowStock
    );
}
