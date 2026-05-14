package com.platform.module.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.exception.BusinessException;
import com.platform.module.system.dto.WarehouseDTO;
import com.platform.module.system.entity.Warehouse;
import com.platform.module.system.mapper.WarehouseMapper;
import com.platform.module.system.service.WarehouseService;
import com.platform.module.system.vo.WarehouseVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 仓库信息服务实现类
 *
 * @author platform
 * @since 2026-01-02
 */
@Slf4j
@Service
public class WarehouseServiceImpl extends ServiceImpl<WarehouseMapper, Warehouse> implements WarehouseService {

    // 仓库类型映射
    private static final Map<Integer, String> WAREHOUSE_TYPE_MAP = new HashMap<>();
    // 状态映射
    private static final Map<Integer, String> STATUS_MAP = new HashMap<>();
    // 仓库分类映射
    private static final Map<String, String> WAREHOUSE_CATEGORY_MAP = new HashMap<>();
    // 虚拟仓类型映射
    private static final Map<String, String> VIRTUAL_TYPE_MAP = new HashMap<>();

    static {
        WAREHOUSE_TYPE_MAP.put(1, "成品库");
        WAREHOUSE_TYPE_MAP.put(2, "原料库");
        WAREHOUSE_TYPE_MAP.put(3, "中转库");
        WAREHOUSE_TYPE_MAP.put(4, "前置仓");
        WAREHOUSE_TYPE_MAP.put(5, "虚拟仓");

        STATUS_MAP.put(0, "禁用");
        STATUS_MAP.put(1, "启用");

        WAREHOUSE_CATEGORY_MAP.put("PHYSICAL", "实体仓");
        WAREHOUSE_CATEGORY_MAP.put("FORWARD", "前置仓");
        WAREHOUSE_CATEGORY_MAP.put("VIRTUAL", "虚拟仓");

        VIRTUAL_TYPE_MAP.put("PRESALE", "预售仓");
        VIRTUAL_TYPE_MAP.put("CAMPAIGN", "大促仓");
        VIRTUAL_TYPE_MAP.put("FESTIVAL", "节日仓");
        VIRTUAL_TYPE_MAP.put("CHANNEL", "渠道仓");
    }

    @Override
    public IPage<WarehouseVO> pageList(Page<Warehouse> page, String warehouseName, Integer warehouseType, String entityCode, Integer status) {
        LambdaQueryWrapper<Warehouse> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(warehouseName), Warehouse::getWarehouseName, warehouseName)
                .eq(warehouseType != null, Warehouse::getWarehouseType, warehouseType)
                // entityCode参数保留但不使用，避免改接口
                .eq(status != null, Warehouse::getStatus, status)
                .orderByDesc(Warehouse::getCreateTime);

        IPage<Warehouse> warehousePage = this.page(page, wrapper);
        return warehousePage.convert(this::convertToVO);
    }

    @Override
    public List<WarehouseVO> listEnabled() {
        LambdaQueryWrapper<Warehouse> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Warehouse::getStatus, 1)
                .orderByAsc(Warehouse::getWarehouseCode);

        List<Warehouse> warehouses = this.list(wrapper);
        return warehouses.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public List<WarehouseVO> listByEntity(String entityCode) {
        // entityCode参数已不适用，直接返回所有启用的仓库
        LambdaQueryWrapper<Warehouse> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Warehouse::getStatus, 1)
                .orderByAsc(Warehouse::getWarehouseCode);

        List<Warehouse> warehouses = this.list(wrapper);
        return warehouses.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public WarehouseVO getDetailById(Long id) {
        Warehouse warehouse = this.getById(id);
        if (warehouse == null) {
            throw new BusinessException("仓库不存在");
        }
        return convertToVO(warehouse);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createWarehouse(WarehouseDTO dto) {
        // 校验仓库编码是否已存在
        LambdaQueryWrapper<Warehouse> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Warehouse::getWarehouseCode, dto.getWarehouseCode());
        if (this.count(wrapper) > 0) {
            throw new BusinessException("仓库编码已存在");
        }

        // 转换并保存
        Warehouse warehouse = BeanUtil.copyProperties(dto, Warehouse.class);
        warehouse.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        warehouse.setCreateTime(LocalDateTime.now());
        warehouse.setUpdateTime(LocalDateTime.now());
        // 补全可能NOT NULL的字段默认值
        if (warehouse.getGroupCode() == null) warehouse.setGroupCode("");
        if (warehouse.getLegalEntityName() == null) warehouse.setLegalEntityName("");
        if (warehouse.getManager() == null) warehouse.setManager("");
        if (warehouse.getContactPhone() == null) warehouse.setContactPhone("");
        if (warehouse.getAddress() == null) warehouse.setAddress("");
        if (warehouse.getProvince() == null) warehouse.setProvince("");
        if (warehouse.getCity() == null) warehouse.setCity("");
        if (warehouse.getDistrict() == null) warehouse.setDistrict("");
        if (warehouse.getRemark() == null) warehouse.setRemark("");

        boolean success = this.save(warehouse);
        if (!success) {
            throw new BusinessException("创建仓库失败");
        }

        log.info("创建仓库成功, 仓库ID: {}, 仓库编码: {}", warehouse.getId(), warehouse.getWarehouseCode());
        return warehouse.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateWarehouse(WarehouseDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("仓库ID不能为空");
        }

        // 校验仓库是否存在
        Warehouse existWarehouse = this.getById(dto.getId());
        if (existWarehouse == null) {
            throw new BusinessException("仓库不存在");
        }

        // 如果修改了仓库编码,校验新编码是否已存在
        if (!existWarehouse.getWarehouseCode().equals(dto.getWarehouseCode())) {
            LambdaQueryWrapper<Warehouse> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Warehouse::getWarehouseCode, dto.getWarehouseCode())
                    .ne(Warehouse::getId, dto.getId());
            if (this.count(wrapper) > 0) {
                throw new BusinessException("仓库编码已存在");
            }
        }

        // 更新
        Warehouse warehouse = BeanUtil.copyProperties(dto, Warehouse.class);
        warehouse.setUpdateTime(LocalDateTime.now());

        boolean success = this.updateById(warehouse);
        if (success) {
            log.info("更新仓库成功, 仓库ID: {}, 仓库编码: {}", warehouse.getId(), warehouse.getWarehouseCode());
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteWarehouse(Long id) {
        Warehouse warehouse = this.getById(id);
        if (warehouse == null) {
            throw new BusinessException("仓库不存在");
        }

        // 这里可以添加业务校验,如:是否有库存、订单等

        boolean success = this.removeById(id);
        if (success) {
            log.info("删除仓库成功, 仓库ID: {}, 仓库编码: {}", id, warehouse.getWarehouseCode());
        }
        return success;
    }

    @Override
    public WarehouseVO getByWarehouseCode(String warehouseCode) {
        LambdaQueryWrapper<Warehouse> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Warehouse::getWarehouseCode, warehouseCode);
        Warehouse warehouse = this.getOne(wrapper);
        if (warehouse == null) {
            throw new BusinessException("仓库不存在");
        }
        return convertToVO(warehouse);
    }

    @Override
    public List<Warehouse> listForwardWarehouses() {
        LambdaQueryWrapper<Warehouse> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Warehouse::getWarehouseCategory, "FORWARD")
                .eq(Warehouse::getStatus, 1)
                .isNotNull(Warehouse::getLatitude)
                .isNotNull(Warehouse::getLongitude)
                .orderByAsc(Warehouse::getWarehouseCode);
        return this.list(wrapper);
    }

    @Override
    public List<WarehouseVO> listVirtualWarehouses(String virtualType) {
        LambdaQueryWrapper<Warehouse> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Warehouse::getWarehouseCategory, "VIRTUAL")
                .eq(Warehouse::getStatus, 1)
                .eq(StrUtil.isNotBlank(virtualType), Warehouse::getVirtualType, virtualType)
                .orderByAsc(Warehouse::getWarehouseCode);
        return this.list(wrapper).stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public List<WarehouseVO> listByCategory(String category) {
        LambdaQueryWrapper<Warehouse> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StrUtil.isNotBlank(category), Warehouse::getWarehouseCategory, category)
                .eq(Warehouse::getStatus, 1)
                .orderByAsc(Warehouse::getWarehouseCode);
        return this.list(wrapper).stream().map(this::convertToVO).collect(Collectors.toList());
    }

    /**
     * 转换为VO
     */
    private WarehouseVO convertToVO(Warehouse warehouse) {
        WarehouseVO vo = BeanUtil.copyProperties(warehouse, WarehouseVO.class);
        vo.setWarehouseTypeName(WAREHOUSE_TYPE_MAP.get(warehouse.getWarehouseType()));
        vo.setStatusName(STATUS_MAP.get(warehouse.getStatus()));
        vo.setWarehouseCategoryName(WAREHOUSE_CATEGORY_MAP.get(warehouse.getWarehouseCategory()));
        vo.setVirtualTypeName(VIRTUAL_TYPE_MAP.get(warehouse.getVirtualType()));
        return vo;
    }
}
