package com.platform.module.presale.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.presale.entity.QuotaDeductLog;
import com.platform.module.presale.entity.VirtualWarehouseQuota;

import java.util.List;
import java.util.Map;

public interface VirtualQuotaService {

    /** 初始化配额（活动创建时，同步到Redis） */
    void initQuota(Long warehouseId, Long productId, Long activityId, int totalQty);

    /** 原子扣减（下单时调用，先Redis后DB） */
    boolean deductQuota(Long warehouseId, Long productId, Long activityId, int qty);

    /** 原子释放（取消/超时时调用） */
    void releaseQuota(Long warehouseId, Long productId, Long activityId, int qty);

    /** 确认消费（尾款支付后，reserved → confirmed） */
    void confirmQuota(Long warehouseId, Long productId, Long activityId, int qty);

    /** 追加配额（运营临时加量） */
    void addQuota(Long warehouseId, Long productId, Long activityId, int addQty);

    /** 查询可用配额（优先读Redis） */
    int getAvailableQuota(Long warehouseId, Long productId, Long activityId);

    /** Redis-DB对账 */
    void reconcileQuota();

    /** 分页查询配额列表 */
    IPage<VirtualWarehouseQuota> pageQuota(Page<VirtualWarehouseQuota> page, Long warehouseId, Long activityId);

    /** 查询活动下所有商品配额 */
    List<VirtualWarehouseQuota> listByActivity(Long activityId);

    /** 记录配额操作流水 */
    void logDeductRecord(Long warehouseId, Long productId, Long activityId,
                         String opType, int changeQty, int beforeQty, int afterQty,
                         String bizOrderNo, String operator, String remark);

    /** 分页查询配额扣减流水 */
    IPage<QuotaDeductLog> pageDeductLogs(Page<QuotaDeductLog> page,
                                          Long warehouseId, Long productId,
                                          Long activityId, String opType);

    // ===== 扩展功能 =====

    /**
     * 批量分配配额（活动创建时一次性初始化多个商品配额）
     * @param activityId 活动ID
     * @param warehouseId 虚拟仓ID
     * @param items 商品配额列表，每项包含 productId 和 totalQty
     * @return 成功插入的条数
     */
    int batchAllocateQuota(Long activityId, Long warehouseId, List<Map<String, Object>> items);

    /**
     * 配额转移（从一个活动/商品转移配额到另一个）
     * @param fromActivityId 来源活动ID
     * @param toActivityId   目标活动ID
     * @param productId      商品ID（两边相同）
     * @param warehouseId    虚拟仓ID
     * @param transferQty    转移数量
     * @param operator       操作人
     */
    void transferQuota(Long fromActivityId, Long toActivityId,
                       Long productId, Long warehouseId,
                       int transferQty, String operator);

    /**
     * 预警配额列表（可用配额低于告警阈值的记录）
     * @param thresholdPercent 剩余百分比阈值（如10 = 低于10%触发），0=使用虚拟仓默认阈值
     * @return 预警商品列表（附带活动、仓库信息）
     */
    List<Map<String, Object>> getAlertQuotas(int thresholdPercent);

    /**
     * 防超卖监控大盘（汇总所有活跃活动的配额使用情况）
     */
    Map<String, Object> getOversellMonitorDashboard();

    /**
     * 批量同步所有活跃活动配额到Redis（启动时/手动触发）
     */
    int syncAllToRedis();
}
