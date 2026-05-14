package com.platform.module.presale.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.presale.entity.VirtualWarehouse;

import java.util.List;
import java.util.Map;

public interface VirtualWarehouseService {

    /** 创建虚拟仓 */
    VirtualWarehouse createWarehouse(VirtualWarehouse warehouse);

    /** 更新虚拟仓 */
    void updateWarehouse(VirtualWarehouse warehouse);

    /** 停用/启用虚拟仓 */
    void changeStatus(Long id, String status);

    /** 分页查询虚拟仓列表 */
    IPage<VirtualWarehouse> pageWarehouses(Page<VirtualWarehouse> page, String status, String warehouseType);

    /** 查询所有启用的虚拟仓（带配额统计） */
    List<Map<String, Object>> listActiveWithStats();

    /** 查询虚拟仓详情 */
    VirtualWarehouse getDetail(Long id);

    /** 虚拟仓健康检查（返回每个仓的配额使用率、告警情况） */
    List<Map<String, Object>> healthCheck();
}
