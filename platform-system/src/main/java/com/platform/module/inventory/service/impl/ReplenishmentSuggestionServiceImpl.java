package com.platform.module.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.module.inventory.entity.ReplenishmentSuggestion;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.mapper.ReplenishmentSuggestionMapper;
import com.platform.module.inventory.mapper.StockMapper;
import com.platform.module.inventory.service.ReplenishmentSuggestionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 补货建议ServiceImpl
 *
 * @author platform
 * @since 2026-02-12
 */
@Slf4j
@Service
public class ReplenishmentSuggestionServiceImpl implements ReplenishmentSuggestionService {

    @Resource
    private ReplenishmentSuggestionMapper replenishmentSuggestionMapper;

    @Resource
    private StockMapper stockMapper;

    private final Random random = new Random();

    @Override
    public void generateSuggestions() {
        log.info("Starting replenishment suggestion generation");

        // 查询所有库存
        List<Stock> stocks = stockMapper.selectList(null);

        for (Stock stock : stocks) {
            // 模拟计算补货参数
            int currentStock = stock.getAvailableQuantity();
            int safetyStock = 100; // 假设安全库存100
            int reorderPoint = 150; // 补货点150

            // 如果当前库存低于补货点，生成补货建议
            if (currentStock <= reorderPoint) {
                ReplenishmentSuggestion suggestion = new ReplenishmentSuggestion();
                suggestion.setProductId(stock.getProductId());
                suggestion.setProductName("Product " + stock.getProductId());
                suggestion.setWarehouseId(stock.getWarehouseId());
                suggestion.setWarehouseName("Warehouse " + stock.getWarehouseId());
                suggestion.setCurrentStock(currentStock);
                suggestion.setSafetyStock(safetyStock);
                suggestion.setReorderPoint(reorderPoint);

                // 模拟日均销量
                BigDecimal dailySalesAvg = BigDecimal.valueOf(10 + random.nextInt(20))
                        .setScale(2, RoundingMode.HALF_UP);
                suggestion.setDailySalesAvg(dailySalesAvg);

                // 随机销售趋势
                String[] trends = {"RISING", "STABLE", "FALLING"};
                suggestion.setSalesTrend(trends[random.nextInt(trends.length)]);

                // 近30天销量
                suggestion.setLast30DaysSales(300 + random.nextInt(200));

                // 计算建议补货量
                int maxStock = 500;
                int suggestedQty = maxStock - currentStock;
                suggestion.setSuggestedQty(suggestedQty);
                suggestion.setMaxStock(maxStock);

                // 计算预计缺货天数
                int shortageDays = (int) (currentStock / dailySalesAvg.doubleValue());
                suggestion.setShortageDays(shortageDays);

                // 确定优先级
                String priority;
                if (currentStock < safetyStock) {
                    priority = "URGENT";
                } else if (currentStock < reorderPoint - 20) {
                    priority = "HIGH";
                } else {
                    priority = "NORMAL";
                }
                suggestion.setPriority(priority);

                suggestion.setStatus("PENDING");
                suggestion.setSuggestionReason(String.format(
                        "Current stock (%d) is below reorder point (%d), suggest replenishment of %d units",
                        currentStock, reorderPoint, suggestedQty));

                replenishmentSuggestionMapper.insert(suggestion);
                log.info("Generated replenishment suggestion for product {}", stock.getProductId());
            }
        }

        log.info("Replenishment suggestion generation completed");
    }

    @Override
    public List<ReplenishmentSuggestion> getByPriority(String priority) {
        return replenishmentSuggestionMapper.selectList(
                new LambdaQueryWrapper<ReplenishmentSuggestion>()
                        .eq(ReplenishmentSuggestion::getPriority, priority)
                        .eq(ReplenishmentSuggestion::getStatus, "PENDING")
                        .orderByDesc(ReplenishmentSuggestion::getCreateTime)
        );
    }

    @Override
    public ReplenishmentSuggestion getByProductId(Long productId) {
        return replenishmentSuggestionMapper.selectOne(
                new LambdaQueryWrapper<ReplenishmentSuggestion>()
                        .eq(ReplenishmentSuggestion::getProductId, productId)
                        .orderByDesc(ReplenishmentSuggestion::getCreateTime)
                        .last("LIMIT 1")
        );
    }

    @Override
    public void approveSuggestion(Long id, Long userId) {
        ReplenishmentSuggestion suggestion = replenishmentSuggestionMapper.selectById(id);
        if (suggestion != null) {
            suggestion.setStatus("APPROVED");
            suggestion.setApprovedBy(userId);
            suggestion.setApprovedTime(LocalDateTime.now());
            replenishmentSuggestionMapper.updateById(suggestion);
            log.info("Replenishment suggestion {} approved by user {}", id, userId);
        }
    }

    @Override
    public Object getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // 统计各优先级数量
        long urgentCount = replenishmentSuggestionMapper.selectCount(
                new LambdaQueryWrapper<ReplenishmentSuggestion>()
                        .eq(ReplenishmentSuggestion::getPriority, "URGENT")
                        .eq(ReplenishmentSuggestion::getStatus, "PENDING")
        );

        long highCount = replenishmentSuggestionMapper.selectCount(
                new LambdaQueryWrapper<ReplenishmentSuggestion>()
                        .eq(ReplenishmentSuggestion::getPriority, "HIGH")
                        .eq(ReplenishmentSuggestion::getStatus, "PENDING")
        );

        long normalCount = replenishmentSuggestionMapper.selectCount(
                new LambdaQueryWrapper<ReplenishmentSuggestion>()
                        .eq(ReplenishmentSuggestion::getPriority, "NORMAL")
                        .eq(ReplenishmentSuggestion::getStatus, "PENDING")
        );

        stats.put("urgentCount", urgentCount);
        stats.put("highCount", highCount);
        stats.put("normalCount", normalCount);
        stats.put("totalPending", urgentCount + highCount + normalCount);

        return stats;
    }
}
