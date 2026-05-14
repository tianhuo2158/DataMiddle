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
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 站内消息 Controller
 * 支持消息列表、未读数量、标记已读、全部已读
 */
@Slf4j
@RestController
@RequestMapping("/mall/message")
@Tag(name = "站内消息", description = "消息列表、未读数量、标记已读")
public class MallMessageController {

    // 内存存储：userId -> List<message>
    private static final Map<Long, List<Map<String, Object>>> MSG_STORE = new ConcurrentHashMap<>();
    private static final AtomicLong ID_GEN = new AtomicLong(10000L);
    private static final String FMT = "yyyy-MM-dd HH:mm:ss";

    /**
     * 查询消息列表（分页）
     */
    @Operation(summary = "查询消息列表", description = "分页查询站内消息，支持按类型筛选")
    @GetMapping("/page")
    public Result<Map<String, Object>> page(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String type) {
        List<Map<String, Object>> all = getOrInitMessages(userId);
        List<Map<String, Object>> filtered = type != null && !type.isBlank()
                ? all.stream().filter(m -> type.equals(m.get("msgType"))).collect(Collectors.toList())
                : new ArrayList<>(all);
        int total = filtered.size();
        int from = (current - 1) * size;
        int to = Math.min(from + size, total);
        List<Map<String, Object>> records = from < total ? filtered.subList(from, to) : new ArrayList<>();
        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("records", records);
        pageResult.put("total", total);
        pageResult.put("current", current);
        pageResult.put("size", size);
        return Result.success("查询成功", pageResult);
    }

    /**
     * 查询未读消息数量
     */
    @Operation(summary = "查询未读消息数量", description = "返回当前用户的未读消息总数")
    @GetMapping("/unread-count")
    public Result<Integer> unreadCount(@RequestAttribute("userId") Long userId) {
        List<Map<String, Object>> messages = getOrInitMessages(userId);
        long count = messages.stream()
                .filter(m -> Boolean.FALSE.equals(m.get("isRead")) || m.get("isRead") == null)
                .count();
        return Result.success("查询成功", (int) count);
    }

    /**
     * 标记单条消息已读
     */
    @Operation(summary = "标记消息已读", description = "将指定消息标记为已读状态")
    @PutMapping("/read/{id}")
    public Result<Void> readOne(
            @PathVariable Long id,
            @RequestAttribute("userId") Long userId) {
        List<Map<String, Object>> messages = MSG_STORE.getOrDefault(userId, new ArrayList<>());
        for (Map<String, Object> m : messages) {
            if (id.equals(m.get("id"))) {
                m.put("isRead", true);
                break;
            }
        }
        return Result.success("已标记已读", null);
    }

    /**
     * 全部标记已读
     */
    @Operation(summary = "全部消息标记已读", description = "将所有消息标记为已读状态")
    @PutMapping("/read-all")
    public Result<Void> readAll(@RequestAttribute("userId") Long userId) {
        List<Map<String, Object>> messages = MSG_STORE.getOrDefault(userId, new ArrayList<>());
        messages.forEach(m -> m.put("isRead", true));
        log.info("全部消息标记已读: userId={}", userId);
        return Result.success("全部已读", null);
    }

    /**
     * 发送系统消息（管理端调用）
     */
    @Operation(summary = "发送系统消息", description = "向指定用户发送系统通知消息")
    @PostMapping("/send")
    public Result<Void> send(@RequestBody Map<String, Object> params) {
        Object toUserId = params.get("userId");
        if (toUserId == null) return Result.fail("userId不能为空");
        Long uid = Long.valueOf(toUserId.toString());
        Map<String, Object> msg = new HashMap<>();
        msg.put("id", ID_GEN.incrementAndGet());
        msg.put("userId", uid);
        msg.put("msgType", params.getOrDefault("msgType", "SYSTEM").toString());
        msg.put("title", params.getOrDefault("title", "系统通知").toString());
        msg.put("content", params.getOrDefault("content", "").toString());
        msg.put("isRead", false);
        msg.put("createTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern(FMT)));
        MSG_STORE.computeIfAbsent(uid, k -> new ArrayList<>()).add(0, msg);
        log.info("发送系统消息: toUserId={}, title={}", uid, msg.get("title"));
        return Result.success("消息发送成功", null);
    }

    /**
     * 初始化用户的默认消息（首次访问时生成示例消息）
     */
    private List<Map<String, Object>> getOrInitMessages(Long userId) {
        return MSG_STORE.computeIfAbsent(userId, k -> {
            List<Map<String, Object>> init = new ArrayList<>();
            String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern(FMT));
            Map<String, Object> m1 = new HashMap<>();
            m1.put("id", ID_GEN.incrementAndGet());
            m1.put("msgType", "SYSTEM");
            m1.put("title", "欢迎使用会员中心");
            m1.put("content", "感谢您注册成为我们的会员！您可以在这里查看订单、积分、优惠券等信息。");
            m1.put("isRead", false);
            m1.put("createTime", now);
            init.add(m1);
            return init;
        });
    }
}
