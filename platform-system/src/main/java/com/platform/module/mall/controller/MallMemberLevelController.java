package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.MallMemberLevel;
import com.platform.module.mall.service.IMallMemberLevelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Member Level Management Controller
 */
@Slf4j
@RestController
@RequestMapping("/mall/member-level")
@RequiredArgsConstructor
@Tag(name = "Member Level Management", description = "Member level query and management")
public class MallMemberLevelController {

    private final IMallMemberLevelService memberLevelService;

    /**
     * Get all levels
     */
    @Operation(summary = "Get all levels", description = "Query all member levels (ordered by level)")
    @GetMapping("/list")
    public Result<List<MallMemberLevel>> list() {
        log.info("Query all member levels");
        List<MallMemberLevel> levels = memberLevelService.getAllLevels();
        return Result.success("Query successful", levels);
    }

    /**
     * Get level by ID
     */
    @Operation(summary = "Get level by ID", description = "Query member level details")
    @GetMapping("/{id}")
    public Result<MallMemberLevel> getById(
            @Parameter(description = "Level ID", required = true)
            @PathVariable Long id) {
        
        log.info("Query member level: id={}", id);
        MallMemberLevel level = memberLevelService.getById(id);
        
        if (level == null) {
            return Result.error("Level not found");
        }
        
        return Result.success("Query successful", level);
    }

    /**
     * Get level by points (auto upgrade check)
     */
    @Operation(summary = "Get level by points", description = "Get corresponding level based on points")
    @GetMapping("/by-points/{points}")
    public Result<MallMemberLevel> getByPoints(
            @Parameter(description = "Points", required = true)
            @PathVariable Integer points) {
        
        log.info("Query level by points: points={}", points);
        MallMemberLevel level = memberLevelService.getLevelByPoints(points);
        
        if (level == null) {
            return Result.error("Level not found");
        }
        
        return Result.success("Query successful", level);
    }

    /**
     * Paginated query
     */
    @Operation(summary = "Paginated query", description = "Paginated query of member levels")
    @GetMapping("/page")
    public Result<Page<MallMemberLevel>> page(
            @Parameter(description = "Page number") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "Level name") @RequestParam(required = false) String levelName) {
        
        log.info("Paginated query member levels: pageNum={}, pageSize={}, levelName={}", pageNum, pageSize, levelName);
        Page<MallMemberLevel> page = memberLevelService.page(pageNum, pageSize, levelName);
        return Result.success("Query successful", page);
    }

    /**
     * Create level (Admin)
     */
    @Operation(summary = "Create level", description = "Create a new member level")
    @PostMapping("/create")
    public Result<Void> create(@RequestBody MallMemberLevel level) {
        log.info("Create member level: {}", level.getLevelName());
        
        boolean success = memberLevelService.create(level);
        
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Created successfully");
            return result;
        } else {
            return Result.fail("Creation failed");
        }
    }

    /**
     * Update level (Admin)
     */
    @Operation(summary = "Update level", description = "Update member level information")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody MallMemberLevel level) {
        log.info("Update member level: id={}", level.getId());
        
        boolean success = memberLevelService.update(level);
        
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Updated successfully");
            return result;
        } else {
            return Result.fail("Update failed");
        }
    }

    /**
     * Delete level (Admin)
     */
    @Operation(summary = "Delete level", description = "Delete a member level")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "Level ID", required = true)
            @PathVariable Long id) {
        
        log.info("Delete member level: id={}", id);
        
        boolean success = memberLevelService.deleteById(id);
        
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Deleted successfully");
            return result;
        } else {
            return Result.fail("Deletion failed");
        }
    }
}
