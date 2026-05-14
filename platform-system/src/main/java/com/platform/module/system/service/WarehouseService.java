package com.platform.module.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.system.dto.WarehouseDTO;
import com.platform.module.system.entity.Warehouse;
import com.platform.module.system.vo.WarehouseVO;

import java.util.List;

/**
 * 仓库信息服务接口
 *
 * @author platform
 * @since 2026-01-02
 */
public interface WarehouseService extends IService<Warehouse> {

    /**
     * 分页查询仓库列表
     */
    IPage<WarehouseVO> pageList(Page<Warehouse> page, String warehouseName, Integer warehouseType, String entityCode, Integer status);

    /**
     * 查询所有启用的仓库
     */
    List<WarehouseVO> listEnabled();

    /**
     * 根据法人主体查询仓库列表
     */
    List<WarehouseVO> listByEntity(String entityCode);

    /**
     * 根据ID查询仓库详情
     */
    WarehouseVO getDetailById(Long id);

    /**
     * 创建仓库
     */
    Long createWarehouse(WarehouseDTO dto);

    /**
     * 更新仓库
     */
    boolean updateWarehouse(WarehouseDTO dto);

    /**
     * 删除仓库
     */
    boolean deleteWarehouse(Long id);

    /**
     * 根据仓库编码查询
     */
    WarehouseVO getByWarehouseCode(String warehouseCode);

    /**
     * 查询所有前置仓（FORWARD，含经纬度/服务半径）
     * 供路由引擎使用
     */
    List<Warehouse> listForwardWarehouses();

    /**
     * 查询所有虚拟仓
     * @param virtualType 虚拟仓类型：PRESALE/CAMPAIGN/FESTIVAL/CHANNEL，为null时查全部
     */
    List<WarehouseVO> listVirtualWarehouses(String virtualType);

    /**
     * 按仓库分类查询
     * @param category PHYSICAL/VIRTUAL/FORWARD/TRANSIT
     */
    List<WarehouseVO> listByCategory(String category);
}
