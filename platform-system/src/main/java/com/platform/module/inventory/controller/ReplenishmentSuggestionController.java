package com.platform.module.inventory.controller;

import com.platform.common.result.Result;
import com.platform.module.inventory.entity.ReplenishmentSuggestion;
import com.platform.module.inventory.service.ReplenishmentSuggestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 补货建议Controller
 *
 * @author platform
 * @since 2026-02-12
 */
@Slf4j
@RestController
@RequestMapping("/inventory/replenishment")
@Tag(name = "Replenishment Suggestion", description = "补货建议管理")
public class ReplenishmentSuggestionController {

    @Resource
    private ReplenishmentSuggestionService replenishmentSuggestionService;

    @PostMapping("/generate")
    @Operation(summary = "生成补货建议")
    public Result<Void> generate() {
        log.info("Generating replenishment suggestions");
        replenishmentSuggestionService.generateSuggestions();
        Result<Void> result = Result.success();
        result.setMessage("Replenishment suggestions generated successfully");
        return result;
    }

    @GetMapping("/list")
    @Operation(summary = "查询补货建议列表")
    public Result<List<ReplenishmentSuggestion>> list(@RequestParam(required = false) String priority) {
        log.info("Querying replenishment suggestions with priority: {}", priority);
        List<ReplenishmentSuggestion> suggestions = replenishmentSuggestionService.getByPriority(priority);
        return Result.success("Query successful", suggestions);
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "根据商品ID查询补货建议")
    public Result<ReplenishmentSuggestion> getByProduct(@PathVariable Long productId) {
        log.info("Querying replenishment suggestion for product: {}", productId);
        ReplenishmentSuggestion suggestion = replenishmentSuggestionService.getByProductId(productId);
        return Result.success("Query successful", suggestion);
    }

    @PutMapping("/{id}/approve")
    @Operation(summary = "审核补货建议")
    public Result<Void> approve(@PathVariable Long id) {
        log.info("Approving replenishment suggestion: {}", id);
        replenishmentSuggestionService.approveSuggestion(id, 1L);
        Result<Void> result = Result.success();
        result.setMessage("Replenishment suggestion approved");
        return result;
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取补货统计")
    public Result<Object> getStatistics() {
        log.info("Querying replenishment statistics");
        Object stats = replenishmentSuggestionService.getStatistics();
        return Result.success("Query successful", stats);
    }
}
