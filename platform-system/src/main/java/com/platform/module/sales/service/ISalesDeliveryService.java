package com.platform.module.sales.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.sales.dto.SalesDeliveryDTO;
import com.platform.module.sales.vo.SalesDeliveryVO;

/**
 * 销售出库服务接口
 * Phase3: 销售出库发货管理核心功能
 *
 * @author system
 * @since 2026-01-26
 */
public interface ISalesDeliveryService {

    /**
     * 根据订单ID生成出库单
     * 业务流程:
     * 1. 校验订单状态(必须是status=3待出库)
     * 2. 校验库存锁定情况
     * 3. 生成出库单号(格式: DL-yyyyMMdd-xxxx)
     * 4. 创建出库单和明细
     * 5. 更新订单状态为"出库中"
     *
     * @param orderId 销售订单ID
     * @return 出库单ID
     * @throws IllegalStateException 订单状态不正确
     * @throws IllegalArgumentException 库存未锁定
     */
    Long createDelivery(Long orderId);

    /**
     * 根据DTO创建出库单(支持部分出库)
     * 
     * @param dto 出库单DTO
     * @return 出库单ID
     */
    Long createDelivery(SalesDeliveryDTO dto);

    /**
     * 确认出库(执行库存扣减)
     * 业务流程:
     * 1. 校验出库单状态
     * 2. 扣减库存(locked_quantity → 0, total_quantity减少)
     * 3. 更新出库单状态为"已出库"
     * 4. 更新订单状态(部分出库/全部出库)
     * 5. 创建库存交易记录
     * 6. 释放库存锁定
     *
     * @param deliveryId 出库单ID
     * @throws IllegalStateException 出库单状态不正确
     */
    void confirmDelivery(Long deliveryId);

    /**
     * 取消出库单
     * 业务流程:
     * 1. 校验出库单状态(只能取消待出库的单据)
     * 2. 释放库存锁定(locked_quantity → available_quantity)
     * 3. 更新出库单状态为"已取消"
     * 4. 恢复订单状态
     *
     * @param deliveryId 出库单ID
     * @throws IllegalStateException 出库单已出库,无法取消
     */
    void cancelDelivery(Long deliveryId);

    /**
     * 更新物流信息
     * 
     * @param deliveryId 出库单ID
     * @param logisticsCompany 物流公司
     * @param logisticsNo 物流单号
     */
    void updateLogistics(Long deliveryId, String logisticsCompany, String logisticsNo);

    /**
     * 查询出库单详情
     * 
     * @param deliveryId 出库单ID
     * @return 出库单详情(包含明细)
     */
    SalesDeliveryVO getDeliveryDetail(Long deliveryId);

    /**
     * 根据订单ID查询出库单列表
     * 
     * @param orderId 订单ID
     * @return 出库单列表
     */
    java.util.List<SalesDeliveryVO> listByOrderId(Long orderId);

    /**
     * 分页查询出库单
     * 
     * @param current 当前页
     * @param size 每页大小
     * @param status 出库单状态
     * @param deliveryNo 出库单号(模糊查询)
     * @param orderNo 订单号(模糊查询)
     * @return 出库单分页数据
     */
    Page<SalesDeliveryVO> page(Integer current, Integer size, Integer status, 
                                String deliveryNo, String orderNo);

    /**
     * 批量确认出库
     * 
     * @param deliveryIds 出库单ID列表
     * @return 成功确认的数量
     */
    int batchConfirm(java.util.List<Long> deliveryIds);

    /**
     * 同步到WMS系统
     * 
     * @param deliveryId 出库单ID
     */
    void syncToWms(Long deliveryId);

    /**
     * 同步到TMS系统
     * 
     * @param deliveryId 出库单ID
     */
    void syncToTms(Long deliveryId);

    /**
     * 检查库存是否充足
     * 
     * @param orderId 订单ID
     * @return 库存检查结果
     */
    java.util.Map<String, Object> checkStock(Long orderId);

    /**
     * 批量确认发货(Day3新增)
     * 业务流程:
     * 1. 批量更新物流信息
     * 2. 修改出库单状态为"已发货"
     * 3. 更新订单状态
     * 
     * @param items 发货确认列表
     */
    void batchConfirmDelivery(java.util.List<com.platform.module.logistics.dto.DeliveryConfirmDTO> items);
}
