package com.platform.module.mall.controller;

import com.platform.common.result.Result;
import com.platform.module.mall.entity.MemberTag;
import com.platform.module.mall.entity.MemberTagRelation;
import com.platform.module.mall.service.IMemberTagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 会员标签管理 Controller
 */
@Slf4j
@RestController
@RequestMapping("/mall/member-tag")
@RequiredArgsConstructor
@Tag(name = "会员标签管理", description = "标签定义、会员打标、自动打标任务")
public class MemberTagController {

    private final IMemberTagService tagService;

    // ===== 标签定义 =====

    @Operation(summary = "获取所有标签")
    @GetMapping("/list")
    public Result<List<MemberTag>> list() {
        return Result.success(tagService.getAllTags());
    }

    @Operation(summary = "按层级获取标签", description = "level: L1/L2/L3")
    @GetMapping("/by-level")
    public Result<List<MemberTag>> byLevel(@RequestParam String level) {
        return Result.success(tagService.getTagsByLevel(level));
    }

    @Operation(summary = "创建标签")
    @PostMapping("/create")
    public Result<Void> create(@RequestBody MemberTag tag) {
        tagService.createTag(tag);
        return Result.success();
    }

    @Operation(summary = "更新标签")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody MemberTag tag) {
        tagService.updateTag(tag);
        return Result.success();
    }

    @Operation(summary = "删除标签")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        tagService.deleteTag(id);
        return Result.success();
    }

    // ===== 会员打标 =====

    @Operation(summary = "给会员手动打标签")
    @PostMapping("/add")
    public Result<Void> addTag(@RequestBody Map<String, String> req) {
        Long memberId = Long.parseLong(req.get("memberId"));
        String tagCode = req.get("tagCode");
        String tagValue = req.getOrDefault("tagValue", "");
        String operator = req.getOrDefault("operator", "admin");
        tagService.addTag(memberId, tagCode, tagValue, "MANUAL", operator);
        return Result.success();
    }

    @Operation(summary = "移除会员标签")
    @DeleteMapping("/remove")
    public Result<Void> removeTag(@RequestParam Long memberId, @RequestParam String tagCode) {
        tagService.removeTag(memberId, tagCode);
        return Result.success();
    }

    @Operation(summary = "查询会员所有标签")
    @GetMapping("/member/{memberId}")
    public Result<List<MemberTagRelation>> getMemberTags(@PathVariable Long memberId) {
        return Result.success(tagService.getMemberTags(memberId));
    }

    @Operation(summary = "查询某标签下的会员ID列表")
    @GetMapping("/members-by-tag")
    public Result<List<Long>> getMembersByTag(@RequestParam String tagCode) {
        return Result.success(tagService.getMemberIdsByTag(tagCode));
    }

    // ===== 统计 =====

    @Operation(summary = "标签使用统计（各标签下会员数）")
    @GetMapping("/statistics")
    public Result<List<Map<String, Object>>> statistics() {
        return Result.success(tagService.getTagStatistics());
    }

    // ===== 手动触发自动打标（开发测试用）=====

    @Operation(summary = "手动触发自动打标任务")
    @PostMapping("/trigger-auto-tagging")
    public Result<Void> triggerAutoTagging() {
        log.info("手动触发自动打标任务");
        tagService.autoTagging();
        return Result.success();
    }
}
