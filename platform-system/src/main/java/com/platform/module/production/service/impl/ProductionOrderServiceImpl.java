package com.platform.module.production.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.exception.BusinessException;
import com.platform.module.masterdata.entity.Bom;
import com.platform.module.masterdata.entity.BomDetail;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.mapper.BomDetailMapper;
import com.platform.module.masterdata.mapper.BomMapper;
import com.platform.module.masterdata.mapper.ProductMapper;
import com.platform.module.production.dto.ProductionOrderRequest;
import com.platform.module.production.entity.ProductionOrder;
import com.platform.module.production.entity.ProductionOrderItem;
import com.platform.module.production.mapper.ProductionOrderItemMapper;
import com.platform.module.production.mapper.ProductionOrderMapper;
import com.platform.module.production.service.ProductionOrderService;
import com.platform.module.production.vo.ProductionOrderVO;
import com.platform.module.system.entity.Warehouse;
import com.platform.module.system.mapper.WarehouseMapper;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 生产工单服务实现类
 *
 * @author platform
 * @since 2026-01-08
 */
@Slf4j
@Service
public class ProductionOrderServiceImpl implements ProductionOrderService {

    @Autowired
    private ProductionOrderMapper orderMapper;

    @Autowired
    private ProductionOrderItemMapper orderItemMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private BomMapper bomMapper;

    @Autowired
    private BomDetailMapper bomDetailMapper;

    @Autowired
    private WarehouseMapper warehouseMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createOrder(ProductionOrderRequest request) {
        // 1. 参数校验
        if (request.getProductId() == null && request.getProductCode() == null) {
            throw new BusinessException("商品ID和商品编码不能同时为空");
        }

        if (request.getPlanQty() == null || request.getPlanQty().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("计划生产数量必须大于0");
        }

        // 2. 查询商品信息
        Product product = getProduct(request.getProductId(), request.getProductCode());
        if (product == null) {
            throw new BusinessException("商品不存在");
        }

        // 3. 查询BOM信息
        Bom bom = getBom(request.getBomId(), request.getBomCode(), product.getId());
        if (bom == null) {
            throw new BusinessException("BOM不存在");
        }

        if (bom.getStatus() != 1) {
            throw new BusinessException("BOM未启用");
        }

        // 4. 查询仓库信息
        Warehouse warehouse = warehouseMapper.selectById(request.getWarehouseId());
        if (warehouse == null) {
            throw new BusinessException("仓库不存在");
        }

        // 5. 创建生产工单主表
        ProductionOrder order = new ProductionOrder();
        order.setOrderNo(generateOrderNo());
        order.setOrderType(request.getOrderType() != null ? request.getOrderType() : 1);
        order.setProductId(product.getId());
        order.setProductCode(product.getProductCode());
        order.setProductName(product.getProductName());
        order.setBomId(bom.getId());
        order.setBomCode(bom.getBomCode());
        order.setPlanQty(request.getPlanQty());
        order.setActualQty(BigDecimal.ZERO);
        order.setQualifiedQty(BigDecimal.ZERO);
        order.setUnqualifiedQty(BigDecimal.ZERO);
        order.setUnit(request.getUnit() != null ? request.getUnit() : product.getUnit());
        order.setWarehouseId(request.getWarehouseId());
        order.setWarehouseName(warehouse.getWarehouseName());
        order.setLegalEntityId(request.getLegalEntityId());
        order.setPlanStartTime(request.getPlanStartTime());
        order.setPlanEndTime(request.getPlanEndTime());
        order.setStatus(1); // 待审核
        order.setCreatePerson(request.getCreatePerson());
        order.setMaterialCost(BigDecimal.ZERO);
        order.setProcessingCost(BigDecimal.ZERO);
        order.setOtherCost(BigDecimal.ZERO);
        order.setTotalCost(BigDecimal.ZERO);
        order.setRemark(request.getRemark());

        orderMapper.insert(order);

        // 6. BOM展开 - 计算物料需求
        List<ProductionOrderItem> items = expandBom(order, bom, request.getPlanQty());

        // 7. 保存工单明细
        for (ProductionOrderItem item : items) {
            orderItemMapper.insert(item);
        }

        log.info("创建生产工单成功: {}, 商品: {}, 数量: {}, 物料种类: {}",
                order.getOrderNo(), product.getProductName(), request.getPlanQty(), items.size());

        return order.getOrderNo();
    }

    /**
     * BOM展开算法 - 计算物料需求
     *
     * @param order   生产工单
     * @param bom     BOM信息
     * @param planQty 计划生产数量
     * @return 物料需求列表
     */
    private List<ProductionOrderItem> expandBom(ProductionOrder order, Bom bom, BigDecimal planQty) {
        List<ProductionOrderItem> result = new ArrayList<>();

        // 1. 查询BOM明细
        List<BomDetail> bomDetails = bomDetailMapper.selectList(
                new LambdaQueryWrapper<BomDetail>()
                        .eq(BomDetail::getBomId, bom.getId())
                        .orderByAsc(BomDetail::getId)
        );

        if (bomDetails.isEmpty()) {
            throw new BusinessException("BOM明细为空，无法创建生产工单");
        }

        // 2. 遍历BOM明细，计算物料需求
        for (BomDetail detail : bomDetails) {
            // 查询物料信息
            Product material = productMapper.selectById(detail.getMaterialId());
            if (material == null) {
                log.warn("物料不存在: {}", detail.getMaterialId());
                continue;
            }

            // 计算需求数量 = 单位用量 * 计划生产数量 * (1 + 损耗率)
            BigDecimal baseQty = detail.getQuantity().multiply(planQty);
            BigDecimal lossRate = detail.getLossRate() != null ? detail.getLossRate() : BigDecimal.ZERO;
            BigDecimal requiredQty = baseQty.multiply(
                    BigDecimal.ONE.add(lossRate.divide(new BigDecimal("100"), 4, BigDecimal.ROUND_HALF_UP))
            );

            // 创建工单明细
            ProductionOrderItem item = new ProductionOrderItem();
            item.setOrderId(order.getId());
            item.setOrderNo(order.getOrderNo());
            item.setMaterialId(material.getId());
            item.setMaterialCode(material.getProductCode());
            item.setMaterialName(material.getProductName());
            item.setMaterialType(detail.getMaterialType());
            item.setRequiredQty(requiredQty);
            item.setPickedQty(BigDecimal.ZERO);
            item.setLossRate(lossRate);
            item.setUnit(detail.getUnit());
            item.setPickStatus(0); // 未领料
            item.setRemark(detail.getRemark());

            result.add(item);

            log.debug("BOM展开 - 物料: {}, 单位用量: {}, 计划数量: {}, 损耗率: {}%, 需求数量: {}",
                    material.getProductName(), detail.getQuantity(), planQty, lossRate, requiredQty);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditOrder(String orderNo, String auditPerson, boolean pass, String reason) {
        ProductionOrder order = getByOrderNo(orderNo);

        if (order.getStatus() != 1) {
            throw new BusinessException("工单状态异常，无法审核");
        }

        if (pass) {
            order.setStatus(2); // 待生产
        } else {
            order.setStatus(5); // 已取消
            order.setRemark(order.getRemark() + " [审核不通过: " + reason + "]");
        }

        order.setAuditPerson(auditPerson);
        order.setAuditTime(LocalDateTime.now());
        orderMapper.updateById(order);

        log.info("生产工单审核完成: {}, 审核结果: {}", orderNo, pass ? "通过" : "不通过");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startProduction(String orderNo, String startPerson) {
        ProductionOrder order = getByOrderNo(orderNo);

        if (order.getStatus() != 2) {
            throw new BusinessException("工单状态异常，无法开始生产");
        }

        order.setStatus(3); // 生产中
        order.setStartPerson(startPerson);
        order.setActualStartTime(LocalDateTime.now());
        orderMapper.updateById(order);

        log.info("生产工单开始生产: {}", orderNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finishProduction(String orderNo, String finishPerson) {
        ProductionOrder order = getByOrderNo(orderNo);

        if (order.getStatus() != 3) {
            throw new BusinessException("工单状态异常，无法完成生产");
        }

        order.setStatus(4); // 已完成
        order.setFinishPerson(finishPerson);
        order.setActualEndTime(LocalDateTime.now());
        orderMapper.updateById(order);

        log.info("生产工单完成: {}", orderNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(String orderNo, String reason) {
        ProductionOrder order = getByOrderNo(orderNo);

        if (order.getStatus() >= 4) {
            throw new BusinessException("工单已完成，无法取消");
        }

        order.setStatus(5); // 已取消
        order.setRemark(order.getRemark() + " [取消原因: " + reason + "]");
        orderMapper.updateById(order);

        log.info("生产工单已取消: {}", orderNo);
    }

    @Override
    public ProductionOrder getByOrderNo(String orderNo) {
        ProductionOrder order = orderMapper.selectOne(
                new LambdaQueryWrapper<ProductionOrder>()
                        .eq(ProductionOrder::getOrderNo, orderNo)
        );

        if (order == null) {
            throw new BusinessException("生产工单不存在: " + orderNo);
        }

        return order;
    }

    @Override
    public List<ProductionOrder> getOrderList(Integer status, Long warehouseId) {
        LambdaQueryWrapper<ProductionOrder> wrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            wrapper.eq(ProductionOrder::getStatus, status);
        }

        if (warehouseId != null) {
            wrapper.eq(ProductionOrder::getWarehouseId, warehouseId);
        }

        wrapper.orderByDesc(ProductionOrder::getCreateTime);

        return orderMapper.selectList(wrapper);
    }

    @Override
    public IPage<ProductionOrderVO> pageOrders(Page<ProductionOrder> page, Integer status, Long warehouseId, String keyword) {
        LambdaQueryWrapper<ProductionOrder> wrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            wrapper.eq(ProductionOrder::getStatus, status);
        }
        if (warehouseId != null) {
            wrapper.eq(ProductionOrder::getWarehouseId, warehouseId);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(ProductionOrder::getOrderNo, keyword)
                    .or().like(ProductionOrder::getProductName, keyword)
                    .or().like(ProductionOrder::getProductCode, keyword));
        }
        wrapper.orderByDesc(ProductionOrder::getCreateTime);

        IPage<ProductionOrder> orderPage = orderMapper.selectPage(page, wrapper);

        // 转换为VO
        IPage<ProductionOrderVO> voPage = orderPage.convert(order -> {
            ProductionOrderVO vo = BeanUtil.copyProperties(order, ProductionOrderVO.class);
            return vo;
        });
        return voPage;
    }

    @Override
    public ProductionOrderVO getDetailByOrderNo(String orderNo) {
        ProductionOrder order = getByOrderNo(orderNo);
        ProductionOrderVO vo = BeanUtil.copyProperties(order, ProductionOrderVO.class);

        // 查询工单物料明细
        List<ProductionOrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<ProductionOrderItem>()
                        .eq(ProductionOrderItem::getOrderId, order.getId())
                        .orderByAsc(ProductionOrderItem::getId)
        );
        vo.setItems(items);
        return vo;
    }

    /**
     * 查询商品
     */
    private Product getProduct(Long productId, String productCode) {
        if (productId != null) {
            return productMapper.selectById(productId);
        }

        if (productCode != null) {
            return productMapper.selectOne(
                    new LambdaQueryWrapper<Product>()
                            .eq(Product::getProductCode, productCode)
            );
        }

        return null;
    }

    /**
     * 查询BOM
     */
    private Bom getBom(Long bomId, String bomCode, Long productId) {
        if (bomId != null) {
            return bomMapper.selectById(bomId);
        }

        if (bomCode != null) {
            return bomMapper.selectOne(
                    new LambdaQueryWrapper<Bom>()
                            .eq(Bom::getBomCode, bomCode)
            );
        }

        // 根据商品ID查询BOM
        if (productId != null) {
            return bomMapper.selectOne(
                    new LambdaQueryWrapper<Bom>()
                            .eq(Bom::getProductId, productId)
                            .eq(Bom::getStatus, 1)
                            .orderByDesc(Bom::getCreateTime)
                            .last("LIMIT 1")
            );
        }

        return null;
    }

    /**
     * 生成工单编号: PRD + 年月日 + 4位流水号
     */
    private String generateOrderNo() {
        String dateStr = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd"));
        long timestamp = System.currentTimeMillis() % 10000;
        return String.format("PRD%s%04d", dateStr, timestamp);
    }
}
