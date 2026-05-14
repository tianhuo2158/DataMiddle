package com.platform.module.presale.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.presale.entity.VirtualWarehouse;
import com.platform.module.presale.entity.VirtualWarehouseQuota;
import com.platform.module.presale.mapper.VirtualWarehouseMapper;
import com.platform.module.presale.mapper.VirtualWarehouseQuotaMapper;
import com.platform.module.presale.service.VirtualWarehouseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class VirtualWarehouseServiceImpl implements VirtualWarehouseService {

    @Autowired
    private VirtualWarehouseMapper warehouseMapper;

    @Autowired
    private VirtualWarehouseQuotaMapper quotaMapper;

    @Override
    public VirtualWarehouse createWarehouse(VirtualWarehouse warehouse) {
        // 检查编码唯一性
        Long exists = warehouseMapper.selectCount(
                new LambdaQueryWrapper<VirtualWarehouse>()
                        .eq(VirtualWarehouse::getWarehouseCode, warehouse.getWarehouseCode())
                        .eq(VirtualWarehouse::getIsDeleted, 0));
        if (exists != null && exists > 0) {
            throw new RuntimeException("虚拟仓编码已存在: " + warehouse.getWarehouseCode());
        }
        if (warehouse.getStatus() == null) warehouse.setStatus("ACTIVE");
        if (warehouse.getWarehouseType() == null) warehouse.setWarehouseType("PRESALE");
        warehouseMapper.insert(warehouse);
        log.info("创建虚拟仓: {}", warehouse.getWarehouseCode());
        return warehouse;
    }

    @Override
    public void updateWarehouse(VirtualWarehouse warehouse) {
        if (warehouse.getId() == null) throw new RuntimeException("虚拟仓ID不能为空");
        warehouseMapper.updateById(warehouse);
    }

    @Override
    public void changeStatus(Long id, String status) {
        VirtualWarehouse warehouse = warehouseMapper.selectById(id);
        if (warehouse == null) throw new RuntimeException("虚拟仓不存在: " + id);
        warehouse.setStatus(status);
        warehouseMapper.updateById(warehouse);
        log.info("修改虚拟仓状态: id={}, status={}", id, status);
    }

    @Override
    public IPage<VirtualWarehouse> pageWarehouses(Page<VirtualWarehouse> page, String status, String warehouseType) {
        LambdaQueryWrapper<VirtualWarehouse> wrapper = new LambdaQueryWrapper<VirtualWarehouse>()
                .eq(VirtualWarehouse::getIsDeleted, 0)
                .eq(status != null && !status.isBlank(), VirtualWarehouse::getStatus, status)
                .eq(warehouseType != null && !warehouseType.isBlank(), VirtualWarehouse::getWarehouseType, warehouseType)
                .orderByDesc(VirtualWarehouse::getCreateTime);
        return warehouseMapper.selectPage(page, wrapper);
    }

    @Override
    public List<Map<String, Object>> listActiveWithStats() {
        return warehouseMapper.selectWithQuotaStats();
    }

    @Override
    public VirtualWarehouse getDetail(Long id) {
        return warehouseMapper.selectById(id);
    }

    @Override
    public List<Map<String, Object>> healthCheck() {
        // 查询所有启用的虚拟仓
        List<VirtualWarehouse> warehouses = warehouseMapper.selectList(
                new LambdaQueryWrapper<VirtualWarehouse>()
                        .eq(VirtualWarehouse::getStatus, "ACTIVE")
                        .eq(VirtualWarehouse::getIsDeleted, 0));

        List<Map<String, Object>> result = new ArrayList<>();
        for (VirtualWarehouse vw : warehouses) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("warehouseId", vw.getId());
            item.put("warehouseCode", vw.getWarehouseCode());
            item.put("warehouseName", vw.getWarehouseName());

            // 统计该仓下所有配额
            List<VirtualWarehouseQuota> quotas = quotaMapper.selectList(
                    new LambdaQueryWrapper<VirtualWarehouseQuota>()
                            .eq(VirtualWarehouseQuota::getWarehouseId, vw.getId())
                            .eq(VirtualWarehouseQuota::getIsDeleted, 0));

            int totalQuota = 0, usedQuota = 0, availableQuota = 0;
            int alertCount = 0;
            for (VirtualWarehouseQuota q : quotas) {
                int t = q.getTotalQuota() != null ? q.getTotalQuota() : 0;
                int r = q.getReservedQty() != null ? q.getReservedQty() : 0;
                int c = q.getConfirmedQty() != null ? q.getConfirmedQty() : 0;
                int avail = Math.max(0, t - r - c);
                totalQuota += t;
                usedQuota += (r + c);
                availableQuota += avail;

                // 告警阈值检查（使用虚拟仓配置的alertThreshold）
                if (vw.getAlertThreshold() != null && vw.getAlertThreshold() > 0) {
                    if (avail <= vw.getAlertThreshold()) alertCount++;
                }
            }

            double usageRate = totalQuota > 0 ? (double) usedQuota / totalQuota * 100 : 0;
            item.put("activeQuotaCount", quotas.size());
            item.put("totalQuota", totalQuota);
            item.put("usedQuota", usedQuota);
            item.put("availableQuota", availableQuota);
            item.put("usageRate", String.format("%.1f%%", usageRate));
            item.put("alertCount", alertCount);
            // 健康状态：HEALTHY/WARN/CRITICAL
            String health;
            if (alertCount == 0 && usageRate < 80) {
                health = "HEALTHY";
            } else if (alertCount > 0 || usageRate >= 90) {
                health = "CRITICAL";
            } else {
                health = "WARN";
            }
            item.put("healthStatus", health);

            result.add(item);
        }
        return result;
    }
}
