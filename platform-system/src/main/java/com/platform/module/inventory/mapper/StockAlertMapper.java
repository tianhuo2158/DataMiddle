package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.entity.StockAlert;
import com.platform.module.inventory.vo.StockAlertVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 库存预警Mapper接口
 *
 * @author platform
 * @since 2026-01-09
 */
@Mapper
public interface StockAlertMapper extends BaseMapper<StockAlert> {

    /**
     * 分页查询预警记录
     */
    IPage<StockAlertVO> queryAlertPage(Page<?> page, @Param("warehouseCode") String warehouseCode,
                                       @Param("productCode") String productCode,
                                       @Param("alertType") String alertType,
                                       @Param("status") Integer status);

    /**
     * 查询待处理预警统计
     */
    List<StockAlertVO> queryPendingAlertStats(@Param("warehouseCode") String warehouseCode);

    /**
     * 扫描低于安全库存的商品
     */
    List<StockAlertVO> scanLowStock(@Param("warehouseCode") String warehouseCode);

    /**
     * 扫描零库存商品
     */
    List<StockAlertVO> scanZeroStock(@Param("warehouseCode") String warehouseCode);

    /**
     * 扫描即将过期的批次
     */
    List<StockAlertVO> scanExpiringBatch(@Param("days") Integer days);

    /**
     * 扫描库龄超长的库存
     */
    List<StockAlertVO> scanOveragedStock(@Param("days") Integer days);
}
