package com.platform.module.presale.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.presale.entity.ProductPresaleConfig;

import java.util.List;

public interface ProductPresaleConfigService {

    /** 创建预售商品配置（自动填充balanceAmount） */
    ProductPresaleConfig createConfig(ProductPresaleConfig config);

    /** 更新配置 */
    void updateConfig(ProductPresaleConfig config);

    /** 停用配置 */
    void deactivateConfig(Long id);

    /** 分页查询（按活动ID过滤） */
    IPage<ProductPresaleConfig> page(Page<ProductPresaleConfig> page, Long activityId, String keyword);

    /** 查询某活动下所有有效商品配置 */
    List<ProductPresaleConfig> listByActivity(Long activityId);

    /** 查询某活动+商品的配置 */
    ProductPresaleConfig getByActivityAndProduct(Long activityId, Long productId);

    /** 增加已售数量（下单时调用） */
    boolean incrementSoldQty(Long configId, int qty);

    /** 减少已售数量（退款/取消时调用） */
    boolean decrementSoldQty(Long configId, int qty);
}
