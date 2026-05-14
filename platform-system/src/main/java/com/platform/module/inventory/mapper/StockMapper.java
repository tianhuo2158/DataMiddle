package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.dto.StockQueryDTO;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.vo.StockStatisticsVO;
import com.platform.module.inventory.vo.StockVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 库存Mapper
 *
 * @author platform
 * @since 2026-01-03
 */
@Mapper
public interface StockMapper extends BaseMapper<Stock> {

    /**
     * 更新库存（入库）
     * 使用乐观锁防止并发问题
     *
     * @param warehouseId 仓库ID
     * @param productId 商品ID
     * @param legalEntityId 法人主体ID
     * @param quantity 入库数量
     * @param version 版本号
     * @return 更新行数
     */
    int increaseStock(@Param("warehouseId") Long warehouseId,
                      @Param("productId") Long productId,
                      @Param("legalEntityId") Long legalEntityId,
                      @Param("quantity") Integer quantity,
                      @Param("version") Integer version);

    /**
     * 更新库存（出库）
     *
     * @param warehouseId 仓库ID
     * @param productId 商品ID
     * @param legalEntityId 法人主体ID
     * @param quantity 出库数量
     * @param version 版本号
     * @return 更新行数
     */
    int decreaseStock(@Param("warehouseId") Long warehouseId,
                      @Param("productId") Long productId,
                      @Param("legalEntityId") Long legalEntityId,
                      @Param("quantity") Integer quantity,
                      @Param("version") Integer version);

    /**
     * 分页查询库存列表
     *
     * @param page 分页对象
     * @param query 查询条件
     * @return 库存列表
     */
    IPage<StockVO> selectStockPage(Page<?> page, @Param("query") StockQueryDTO query);

    /**
     * 查询库存统计
     *
     * @param query 查询条件
     * @return 统计信息
     */
    StockStatisticsVO selectStockStatistics(@Param("query") StockQueryDTO query);

    /**
     * 查询预警库存列表
     *
     * @param query 查询条件
     * @return 预警库存列表
     */
    List<StockVO> selectAlertStocks(@Param("query") StockQueryDTO query);
}
