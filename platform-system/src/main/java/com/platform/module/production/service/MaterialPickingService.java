package com.platform.module.production.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.production.dto.MaterialPickingRequest;
import com.platform.module.production.entity.MaterialPicking;
import com.platform.module.production.vo.MaterialPickingVO;

/**
 * 生产领料服务接口
 *
 * @author platform
 * @since 2026-01-09
 */
public interface MaterialPickingService {

    /**
     * 创建领料单(基于工单BOM自动生成)
     */
    String createPickingByOrder(Long orderId, Long warehouseId, String picker);

    /**
     * 创建领料单(手动指定物料)
     */
    String createPicking(MaterialPickingRequest request);

    /**
     * 审核领料单
     */
    boolean auditPicking(String pickingNo, String auditor);

    /**
     * 执行出库(扣减库存)
     */
    boolean executeOutbound(String pickingNo, String operator);

    /**
     * 取消领料单
     */
    boolean cancelPicking(String pickingNo, String operator);

    /**
     * 查询领料单详情（不含明细）
     */
    MaterialPicking getPickingDetail(String pickingNo);

    /**
     * 查询领料单完整详情（含明细）
     */
    MaterialPickingVO getPickingDetailFull(String pickingNo);

    /**
     * 分页查询领料单列表
     */
    Page<MaterialPickingVO> listPickingVO(Page<MaterialPicking> page, String orderNo, Integer status);
}

