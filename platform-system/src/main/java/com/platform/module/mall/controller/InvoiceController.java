package com.platform.module.mall.controller;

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
 * 发票管理 Controller
 * 支持发票抬头管理和开票记录查询
 */
@Slf4j
@RestController
@RequestMapping("/mall/invoice")
@Tag(name = "发票管理", description = "发票抬头管理、开票记录查询、换开申请")
public class InvoiceController {

    // 内存存储：抬头列表 userId -> List<title>
    private static final Map<Long, List<Map<String, Object>>> TITLES = new ConcurrentHashMap<>();
    // 内存存储：开票记录 userId -> List<record>
    private static final Map<Long, List<Map<String, Object>>> RECORDS = new ConcurrentHashMap<>();
    private static long titleSeq = 100L;

    /**
     * 查询我的发票抬头列表
     */
    @Operation(summary = "查询发票抬头列表", description = "查询当前用户保存的发票抬头")
    @GetMapping("/titles")
    public Result<List<Map<String, Object>>> getTitles(@RequestAttribute("userId") Long userId) {
        List<Map<String, Object>> titles = TITLES.getOrDefault(userId, new ArrayList<>());
        return Result.success("查询成功", titles);
    }

    /**
     * 新增发票抬头
     */
    @Operation(summary = "新增发票抬头", description = "保存新的发票抬头信息")
    @PostMapping("/title")
    public Result<Map<String, Object>> addTitle(
            @RequestBody Map<String, Object> params,
            @RequestAttribute("userId") Long userId) {
        long id = ++titleSeq;
        Map<String, Object> title = new HashMap<>(params);
        title.put("id", id);
        title.put("userId", userId);
        title.put("createTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        List<Map<String, Object>> list = TITLES.computeIfAbsent(userId, k -> new ArrayList<>());
        // 如果设为默认，取消其他默认
        if (Boolean.TRUE.equals(params.get("isDefault"))) {
            list.forEach(t -> t.put("isDefault", false));
        }
        list.add(title);
        log.info("新增发票抬头: userId={}, titleName={}", userId, params.get("titleName"));
        return Result.success("保存成功", title);
    }

    /**
     * 修改发票抬头
     */
    @Operation(summary = "修改发票抬头", description = "更新已有的发票抬头信息")
    @PutMapping("/title/{id}")
    public Result<Void> updateTitle(
            @PathVariable Long id,
            @RequestBody Map<String, Object> params,
            @RequestAttribute("userId") Long userId) {
        List<Map<String, Object>> list = TITLES.getOrDefault(userId, new ArrayList<>());
        for (Map<String, Object> t : list) {
            if (id.equals(t.get("id"))) {
                if (Boolean.TRUE.equals(params.get("isDefault"))) {
                    list.forEach(item -> item.put("isDefault", false));
                }
                t.putAll(params);
                t.put("id", id);
                log.info("修改发票抬头: userId={}, id={}", userId, id);
                return Result.success("修改成功", null);
            }
        }
        return Result.fail("抬头不存在");
    }

    /**
     * 删除发票抬头
     */
    @Operation(summary = "删除发票抬头", description = "删除指定的发票抬头")
    @DeleteMapping("/title/{id}")
    public Result<Void> deleteTitle(
            @PathVariable Long id,
            @RequestAttribute("userId") Long userId) {
        List<Map<String, Object>> list = TITLES.getOrDefault(userId, new ArrayList<>());
        boolean removed = list.removeIf(t -> id.equals(t.get("id")));
        if (!removed) return Result.fail("抬头不存在");
        log.info("删除发票抬头: userId={}, id={}", userId, id);
        return Result.success("删除成功", null);
    }

    /**
     * 查询开票记录
     */
    @Operation(summary = "查询开票记录", description = "分页查询当前用户的开票历史记录")
    @GetMapping("/records")
    public Result<Map<String, Object>> getRecords(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "15") int size) {
        List<Map<String, Object>> all = RECORDS.getOrDefault(userId, new ArrayList<>());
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
     * 查询开票记录详情
     */
    @Operation(summary = "查询开票记录详情", description = "根据ID查询开票记录详情")
    @GetMapping("/record/{id}")
    public Result<Map<String, Object>> getRecord(@PathVariable Long id) {
        for (List<Map<String, Object>> list : RECORDS.values()) {
            for (Map<String, Object> r : list) {
                if (id.equals(r.get("id"))) return Result.success("查询成功", r);
            }
        }
        return Result.fail("记录不存在");
    }

    /**
     * 申请开票
     */
    @Operation(summary = "申请开票", description = "根据订单申请开具发票")
    @PostMapping("/apply")
    public Result<Map<String, Object>> apply(
            @RequestBody Map<String, Object> params,
            @RequestAttribute("userId") Long userId) {
        long id = System.currentTimeMillis();
        String invoiceNo = "FP" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        Map<String, Object> record = new HashMap<>(params);
        record.put("id", id);
        record.put("userId", userId);
        record.put("invoiceNo", invoiceNo);
        record.put("status", "PENDING");
        record.put("createTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        RECORDS.computeIfAbsent(userId, k -> new ArrayList<>()).add(0, record);
        log.info("申请开票: userId={}, invoiceNo={}", userId, invoiceNo);
        Map<String, Object> result = new HashMap<>();
        result.put("invoiceNo", invoiceNo);
        result.put("status", "PENDING");
        result.put("message", "开票申请已提交，预计1-3个工作日内处理");
        return Result.success("开票申请成功", result);
    }

    /**
     * 换开/人工处理申请
     */
    @Operation(summary = "申请换开发票", description = "申请重新开具发票或人工处理")
    @PostMapping("/change-request")
    public Result<Void> changeRequest(
            @RequestBody Map<String, Object> params,
            @RequestAttribute("userId") Long userId) {
        log.info("申请换开发票: userId={}, invoiceId={}, type={}", userId,
                params.get("invoiceId"), params.get("type"));
        return Result.success("申请已提交，客服将尽快处理", null);
    }
}
