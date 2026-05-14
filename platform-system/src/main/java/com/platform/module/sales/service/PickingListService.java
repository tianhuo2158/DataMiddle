package com.platform.module.sales.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.sales.dto.PickingListDTO;
import com.platform.module.sales.vo.PickingListVO;

/**
 * 拣货单Service接口
 *
 * @author platform
 * @since 2026-01-21
 */
public interface PickingListService {

    /**
     * 根据销售订单生成拣货单
     * 
     * @param orderId 销售订单ID
     * @return 拣货单ID
     */
    Long generateFromOrder(Long orderId);

    /**
     * 批量生成拣货单
     * 
     * @param orderIds 销售订单ID列表
     * @return 生成的拣货单数量
     */
    Integer batchGenerate(Long[] orderIds);

    /**
     * 开始拣货
     * 
     * @param pickingId 拣货单ID
     */
    void startPicking(Long pickingId);

    /**
     * 完成拣货
     * 
     * @param pickingId 拣货单ID
     */
    void completePicking(Long pickingId);

    /**
     * 取消拣货
     * 
     * @param pickingId 拣货单ID
     * @param reason 取消原因
     */
    void cancelPicking(Long pickingId, String reason);

    /**
     * 查询拣货单详情
     * 
     * @param id 拣货单ID
     * @return 拣货单VO
     */
    PickingListVO getById(Long id);

    /**
     * 分页查询拣货单
     * 
     * @param current 当前页
     * @param size 每页大小
     * @param status 状态（0-待拣货 1-拣货中 2-已完成 9-已取消）
     * @param pickingNo 拣货单号
     * @param orderId 销售订单ID
     * @return 分页数据
     */
    Page<PickingListVO> page(Integer current, Integer size, Integer status, String pickingNo, Long orderId);
}
