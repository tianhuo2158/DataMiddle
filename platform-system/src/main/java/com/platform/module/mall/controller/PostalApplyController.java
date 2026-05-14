package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 代邮寄申请 Controller
 * 会员将门店寄存物品申请代为邮寄发货
 */
@Slf4j
@RestController
@RequestMapping("/mall/postal-apply")
@Tag(name = "代邮寄申请", description = "会员申请代邮寄、查看申请记录")
public class PostalApplyController {

    // 内存存储（轻量实现，无需数据库表，门店运营低频功能）
    private static final Map<Long, Map<String, Object>> STORE = new ConcurrentHashMap<>();
    private static long idSeq = 1000L;

    /**
     * 查询我的代邮寄申请列表
     */
    @Operation(summary = "查询我的代邮寄申请", description = "分页查询当前用户的代邮寄申请记录")
    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "20") int size) {
        List<Map<String, Object>> all = new ArrayList<>();
        for (Map<String, Object> item : STORE.values()) {
            if (userId.equals(item.get("userId"))) {
                all.add(item);
            }
        }
        // 按创建时间倒序
        all.sort((a, b) -> {
            String ta = (String) a.getOrDefault("createTime", "");
            String tb = (String) b.getOrDefault("createTime", "");
            return tb.compareTo(ta);
        });
        int total = all.size();
        int from = (current - 1) * size;
        int to = Math.min(from + size, total);
        List<Map<String, Object>> records = from < total ? all.subList(from, to) : new ArrayList<>();

        Map<String, Object> page = new HashMap<>();
        page.put("records", records);
        page.put("total", total);
        page.put("current", current);
        page.put("size", size);
        return Result.success("查询成功", page);
    }

    /**
     * 提交代邮寄申请
     */
    @Operation(summary = "提交代邮寄申请", description = "会员提交代邮寄申请，门店处理后安排发货")
    @PostMapping("/create")
    public Result<Map<String, Object>> create(
            @RequestBody Map<String, Object> params,
            @RequestAttribute("userId") Long userId) {
        long id = ++idSeq;
        String applyNo = "PA" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + String.format("%03d", id % 1000);
        Map<String, Object> record = new HashMap<>(params);
        record.put("id", id);
        record.put("userId", userId);
        record.put("applyNo", applyNo);
        record.put("status", "PENDING");
        record.put("createTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        STORE.put(id, record);
        log.info("创建代邮寄申请: userId={}, applyNo={}", userId, applyNo);
        Map<String, Object> result = new HashMap<>();
        result.put("id", id);
        result.put("applyNo", applyNo);
        result.put("status", "PENDING");
        return Result.success("申请已提交，门店将尽快处理", result);
    }

    /**
     * 催发货
     */
    @Operation(summary = "催发货", description = "催促门店尽快处理代邮寄申请")
    @PostMapping("/urge/{id}")
    public Result<Void> urge(
            @PathVariable Long id,
            @RequestAttribute("userId") Long userId) {
        log.info("催发货: userId={}, applyId={}", userId, id);
        Map<String, Object> record = STORE.get(id);
        if (record != null) {
            record.put("urged", true);
            record.put("urgeTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        return Result.success("已提醒门店尽快处理", null);
    }

    /**
     * 确认收货
     */
    @Operation(summary = "确认收货", description = "会员确认已收到代邮寄的物品")
    @PutMapping("/complete/{id}")
    public Result<Void> complete(
            @PathVariable Long id,
            @RequestAttribute("userId") Long userId) {
        log.info("确认收货: userId={}, applyId={}", userId, id);
        Map<String, Object> record = STORE.get(id);
        if (record == null) return Result.fail("申请记录不存在");
        if (!userId.equals(record.get("userId"))) return Result.fail("无操作权限");
        record.put("status", "COMPLETED");
        record.put("completeTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        STORE.put(id, record);
        return Result.success("确认收货成功", null);
    }
}
