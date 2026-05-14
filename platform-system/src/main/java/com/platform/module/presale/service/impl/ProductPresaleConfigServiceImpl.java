package com.platform.module.presale.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.mapper.ProductMapper;
import com.platform.module.presale.entity.PresaleActivity;
import com.platform.module.presale.entity.ProductPresaleConfig;
import com.platform.module.presale.mapper.PresaleActivityMapper;
import com.platform.module.presale.mapper.ProductPresaleConfigMapper;
import com.platform.module.presale.service.ProductPresaleConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class ProductPresaleConfigServiceImpl implements ProductPresaleConfigService {

    @Autowired
    private ProductPresaleConfigMapper configMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private PresaleActivityMapper activityMapper;

    @Override
    @Transactional
    public ProductPresaleConfig createConfig(ProductPresaleConfig config) {
        // 校验活动存在
        PresaleActivity activity = activityMapper.selectById(config.getActivityId());
        if (activity == null) {
            throw new RuntimeException("预售活动不存在: " + config.getActivityId());
        }
        if ("CLOSED".equals(activity.getStatus()) || "CANCELLED".equals(activity.getStatus())) {
            throw new RuntimeException("活动已关闭，无法添加商品配置");
        }

        // 校验同一活动下商品不重复
        ProductPresaleConfig existing = configMapper.selectByActivityAndProduct(
                config.getActivityId(), config.getProductId());
        if (existing != null) {
            throw new RuntimeException("该商品在本活动中已有配置，请勿重复添加");
        }

        // 填充商品信息
        if (config.getProductId() != null) {
            Product product = productMapper.selectById(config.getProductId());
            if (product == null) {
                throw new RuntimeException("商品不存在: " + config.getProductId());
            }
            config.setProductName(product.getProductName());
            config.setProductCode(product.getProductCode());
            if (!StringUtils.hasText(config.getProductImage())) {
                config.setProductImage(product.getProductImage());
            }
            // 若未指定预售价，默认使用销售价
            if (config.getPresalePrice() == null && product.getSalePrice() != null) {
                config.setPresalePrice(product.getSalePrice());
            }
        }

        // 自动计算尾款金额
        calculateBalanceAmount(config);

        // 默认值
        if (config.getSoldQty() == null) config.setSoldQty(0);
        if (config.getUseVirtualQuota() == null) config.setUseVirtualQuota(1);
        if (config.getLimitPerUser() == null) config.setLimitPerUser(0);
        if (!StringUtils.hasText(config.getStatus())) config.setStatus("ACTIVE");

        configMapper.insert(config);
        log.info("创建预售商品配置: activityId={}, productId={}, presalePrice={}",
                config.getActivityId(), config.getProductId(), config.getPresalePrice());
        return config;
    }

    @Override
    @Transactional
    public void updateConfig(ProductPresaleConfig config) {
        ProductPresaleConfig existing = configMapper.selectById(config.getId());
        if (existing == null) {
            throw new RuntimeException("配置不存在: " + config.getId());
        }
        // 重新计算尾款
        calculateBalanceAmount(config);
        configMapper.updateById(config);
        log.info("更新预售商品配置: id={}", config.getId());
    }

    @Override
    @Transactional
    public void deactivateConfig(Long id) {
        ProductPresaleConfig config = configMapper.selectById(id);
        if (config == null) throw new RuntimeException("配置不存在: " + id);
        config.setStatus("INACTIVE");
        configMapper.updateById(config);
        log.info("停用预售商品配置: id={}", id);
    }

    @Override
    public IPage<ProductPresaleConfig> page(Page<ProductPresaleConfig> page, Long activityId, String keyword) {
        LambdaQueryWrapper<ProductPresaleConfig> wrapper = new LambdaQueryWrapper<>();
        if (activityId != null) {
            wrapper.eq(ProductPresaleConfig::getActivityId, activityId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(ProductPresaleConfig::getProductName, keyword)
                    .or().like(ProductPresaleConfig::getProductCode, keyword));
        }
        wrapper.eq(ProductPresaleConfig::getIsDeleted, 0)
               .orderByDesc(ProductPresaleConfig::getCreateTime);
        return configMapper.selectPage(page, wrapper);
    }

    @Override
    public List<ProductPresaleConfig> listByActivity(Long activityId) {
        return configMapper.selectByActivityId(activityId);
    }

    @Override
    public ProductPresaleConfig getByActivityAndProduct(Long activityId, Long productId) {
        return configMapper.selectByActivityAndProduct(activityId, productId);
    }

    @Override
    @Transactional
    public boolean incrementSoldQty(Long configId, int qty) {
        int rows = configMapper.update(null,
                new LambdaUpdateWrapper<ProductPresaleConfig>()
                        .setSql("sold_qty = sold_qty + " + qty)
                        .eq(ProductPresaleConfig::getId, configId)
                        .eq(ProductPresaleConfig::getIsDeleted, 0)
                        // 防止超过数量上限
                        .apply("(presale_qty_limit = 0 OR sold_qty + " + qty + " <= presale_qty_limit)")
        );
        if (rows == 0) {
            log.warn("incrementSoldQty失败（超限或不存在）: configId={}, qty={}", configId, qty);
        }
        return rows > 0;
    }

    @Override
    @Transactional
    public boolean decrementSoldQty(Long configId, int qty) {
        int rows = configMapper.update(null,
                new LambdaUpdateWrapper<ProductPresaleConfig>()
                        .setSql("sold_qty = GREATEST(0, sold_qty - " + qty + ")")
                        .eq(ProductPresaleConfig::getId, configId)
                        .eq(ProductPresaleConfig::getIsDeleted, 0)
        );
        return rows > 0;
    }

    // -------------------- 私有工具 --------------------

    private void calculateBalanceAmount(ProductPresaleConfig config) {
        if (config.getPresalePrice() == null) return;

        BigDecimal deposit = null;
        if (config.getDepositAmount() != null) {
            // 固定金额模式
            deposit = config.getDepositAmount();
        } else if (config.getDepositRatio() != null) {
            // 比例模式：定金 = 预售价 × 定金比例，保留2位小数
            deposit = config.getPresalePrice()
                    .multiply(config.getDepositRatio())
                    .setScale(2, java.math.RoundingMode.HALF_UP);
            config.setDepositAmount(deposit);
        }

        if (deposit != null) {
            BigDecimal balance = config.getPresalePrice().subtract(deposit);
            config.setBalanceAmount(balance.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : balance);
        }
    }
}
