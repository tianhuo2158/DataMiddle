package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.mall.dto.MemberInfoVO;
import com.platform.module.mall.dto.MemberUpdateRequest;
import com.platform.module.mall.entity.MallBalanceLog;
import com.platform.module.mall.entity.MallMember;
import com.platform.module.mall.entity.MallMemberAddress;
import com.platform.module.mall.entity.MallMemberPoints;
import com.platform.module.mall.service.IMallBalanceService;
import com.platform.module.mall.service.IMallMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 小程序商城 - 会员中心Controller
 * 
 * @author platform
 * @since 2026-01-18
 */
@Slf4j
@RestController
@RequestMapping("/mall/member")
@RequiredArgsConstructor
@Tag(name = "小程序商城 - 会员中心", description = "会员信息、积分、收货地址等接口")
public class MallMemberController {

    /** 异步导入任务进度缓存（taskId -> 进度信息），内存级别，重启丢失 */
    private static final ConcurrentHashMap<String, Map<String, Object>> IMPORT_TASKS = new ConcurrentHashMap<>();

    private final IMallMemberService memberService;
    private final IMallBalanceService balanceService;
    
    /**
     * 管理端 - 会员分页查询
     */
    @Operation(summary = "管理端-会员分页查询", description = "支持按关键词、等级、状态筛选")
    @GetMapping("/admin/page")
    public Result<Page<MallMember>> adminPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer memberLevel,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<MallMember> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w
                .like(MallMember::getNickname, keyword)
                .or().like(MallMember::getPhone, keyword)
                .or().like(MallMember::getId, keyword)
            );
        }
        if (memberLevel != null) wrapper.eq(MallMember::getMemberLevel, memberLevel);
        if (status != null) wrapper.eq(MallMember::getStatus, status);
        wrapper.orderByDesc(MallMember::getCreateTime);
        Page<MallMember> page = memberService.page(new Page<>(pageNum, pageSize), wrapper);
        return Result.success(page);
    }

    /**
     * 管理端 - 查询单个会员
     */
    @Operation(summary = "管理端-查询单个会员")
    @GetMapping("/admin/{id}")
    public Result<MallMember> adminGetById(@PathVariable Long id) {
        MallMember member = memberService.getById(id);
        if (member == null) return Result.fail(404, "会员不存在");
        return Result.success(member);
    }

    /**
     * 管理端 - 更新会员信息
     */
    @Operation(summary = "管理端-更新会员信息")
    @PutMapping("/admin/update")
    public Result<Void> adminUpdate(@RequestBody MallMember member) {
        memberService.updateById(member);
        return Result.success();
    }

    /**
     * 管理端 - 批量导入会员
     * 前端解析 Excel 后，将每行数据以 Map 列表形式提交
     * 以手机号为唯一键：存在则更新，不存在则新增
     * 采用批量查询 + 批量写入，避免逐条操作超时
     */
    @Operation(summary = "管理端-批量导入会员", description = "按手机号去重：有则更新，无则新增。返回成功/跳过/失败统计")
    @PostMapping("/admin/batch-import")
    public Result<Map<String, Object>> adminBatchImport(@RequestBody List<Map<String, Object>> rows) {
        int skip = 0, fail = 0;
        List<String> failReasons = new ArrayList<>();

        // 1. 收集有效手机号及对应行
        Map<String, Map<String, Object>> phoneRowMap = new java.util.LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            String phone = toString(row.get("phone"));
            if (phone == null || phone.isBlank()) { skip++; continue; }
            phoneRowMap.put(phone, row);
        }
        List<String> phones = new ArrayList<>(phoneRowMap.keySet());

        // 2. 批量查询已存在的会员（一次SQL）
        Map<String, MallMember> existingMap = new HashMap<>();
        if (!phones.isEmpty()) {
            List<MallMember> existingList = memberService.list(
                new LambdaQueryWrapper<MallMember>().in(MallMember::getPhone, phones));
            for (MallMember m : existingList) {
                existingMap.put(m.getPhone(), m);
            }
        }

        // 3. 分两批：需要新增 / 需要更新
        List<MallMember> toInsert = new ArrayList<>();
        List<MallMember> toUpdate = new ArrayList<>();
        for (String phone : phones) {
            try {
                Map<String, Object> row = phoneRowMap.get(phone);
                MallMember existing = existingMap.get(phone);
                MallMember m = existing != null ? existing : new MallMember();
                if (existing == null) m.setPhone(phone);
                setIfPresent(m, row);
                if (existing != null) {
                    toUpdate.add(m);
                } else {
                    if (m.getNickname() == null || m.getNickname().isBlank()) {
                        m.setNickname(m.getRealName() != null ? m.getRealName() : phone);
                    }
                    // openid为空时设为null，避免唯一索引冲突（NULL不参与唯一约束）
                    if (m.getOpenid() == null || m.getOpenid().isBlank()) {
                        m.setOpenid(null);
                    }
                    m.setStatus(1);
                    m.setMemberLevel(1);
                    toInsert.add(m);
                }
            } catch (Exception e) {
                fail++;
                failReasons.add(phone + ": " + e.getMessage());
                log.warn("批量导入会员行构建失败 phone={}: {}", phone, e.getMessage());
            }
        }

        // 4. 批量写入（每批500条）
        int success = 0;
        int batchSize = 500;
        try {
            for (int i = 0; i < toInsert.size(); i += batchSize) {
                List<MallMember> batch = toInsert.subList(i, Math.min(i + batchSize, toInsert.size()));
                memberService.saveBatch(batch);
                success += batch.size();
            }
        } catch (Exception e) {
            fail += toInsert.size() - success;
            failReasons.add("批量新增失败: " + e.getMessage());
            log.error("批量新增会员失败", e);
        }
        try {
            for (int i = 0; i < toUpdate.size(); i += batchSize) {
                List<MallMember> batch = toUpdate.subList(i, Math.min(i + batchSize, toUpdate.size()));
                memberService.updateBatchById(batch);
                success += batch.size();
            }
        } catch (Exception e) {
            fail += toUpdate.size() - success + toInsert.size() > success ? 0 : toUpdate.size();
            failReasons.add("批量更新失败: " + e.getMessage());
            log.error("批量更新会员失败", e);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("total", rows.size());
        result.put("success", success);
        result.put("skip", skip);
        result.put("fail", fail);
        result.put("insert", toInsert.size());
        result.put("update", toUpdate.size());
        if (!failReasons.isEmpty()) result.put("failReasons", failReasons.subList(0, Math.min(5, failReasons.size())));
        return Result.success("导入完成", result);
    }

    /**
     * 管理端 - 异步批量导入会员（大数据量专用）
     * 立即返回 taskId，前端轮询 /admin/import-progress/{taskId} 获取进度
     */
    @Operation(summary = "管理端-异步批量导入会员（大数据量）",
            description = "立即返回taskId，通过/admin/import-progress/{taskId}查询进度。适合数百条以上数据量。")
    @PostMapping("/admin/async-import")
    public Result<Map<String, Object>> adminAsyncImport(@RequestBody List<Map<String, Object>> rows) {
        String taskId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        // 初始化任务状态
        Map<String, Object> taskState = new HashMap<>();
        taskState.put("taskId", taskId);
        taskState.put("status", "PROCESSING");
        taskState.put("total", rows.size());
        taskState.put("processed", 0);
        taskState.put("success", 0);
        taskState.put("skip", 0);
        taskState.put("fail", 0);
        taskState.put("insert", 0);
        taskState.put("update", 0);
        taskState.put("failReasons", new ArrayList<String>());
        taskState.put("startTime", System.currentTimeMillis());
        IMPORT_TASKS.put(taskId, taskState);

        // 异步执行（在新线程中处理，不阻塞HTTP）
        Thread t = new Thread(() -> doAsyncImport(taskId, rows), "member-import-" + taskId);
        t.setDaemon(true);
        t.start();

        Map<String, Object> resp = new HashMap<>();
        resp.put("taskId", taskId);
        resp.put("total", rows.size());
        resp.put("message", "导入任务已启动，请通过taskId查询进度");
        return Result.success("导入任务已提交", resp);
    }

    /**
     * 管理端 - 查询异步导入进度
     */
    @Operation(summary = "管理端-查询导入进度", description = "通过taskId查询异步导入任务的实时进度")
    @GetMapping("/admin/import-progress/{taskId}")
    public Result<Map<String, Object>> adminImportProgress(@PathVariable String taskId) {
        Map<String, Object> state = IMPORT_TASKS.get(taskId);
        if (state == null) return Result.fail(404, "任务不存在或已过期，taskId=" + taskId);
        return Result.success(state);
    }

    /** 异步导入核心逻辑（在虚拟线程中执行） */
    private void doAsyncImport(String taskId, List<Map<String, Object>> rows) {
        Map<String, Object> state = IMPORT_TASKS.get(taskId);
        @SuppressWarnings("unchecked")
        List<String> failReasons = (List<String>) state.get("failReasons");
        int skip = 0, fail = 0;
        try {
            // 1. 收集有效手机号
            Map<String, Map<String, Object>> phoneRowMap = new java.util.LinkedHashMap<>();
            for (Map<String, Object> row : rows) {
                String phone = toString(row.get("phone"));
                if (phone == null || phone.isBlank()) { skip++; continue; }
                phoneRowMap.put(phone, row);
            }
            List<String> phones = new ArrayList<>(phoneRowMap.keySet());

            // 2. 分页批量查询已存在的会员（每次500条IN查询）
            Map<String, MallMember> existingMap = new HashMap<>();
            int queryBatch = 500;
            for (int i = 0; i < phones.size(); i += queryBatch) {
                List<String> sub = phones.subList(i, Math.min(i + queryBatch, phones.size()));
                List<MallMember> existList = memberService.list(
                        new LambdaQueryWrapper<MallMember>().in(MallMember::getPhone, sub));
                for (MallMember m : existList) existingMap.put(m.getPhone(), m);
            }

            // 3. 构建 insert/update 列表
            List<MallMember> toInsert = new ArrayList<>();
            List<MallMember> toUpdate = new ArrayList<>();
            for (String phone : phones) {
                try {
                    Map<String, Object> row = phoneRowMap.get(phone);
                    MallMember existing = existingMap.get(phone);
                    MallMember m = existing != null ? existing : new MallMember();
                    if (existing == null) m.setPhone(phone);
                    setIfPresent(m, row);
                    if (existing != null) {
                        toUpdate.add(m);
                    } else {
                        if (m.getNickname() == null || m.getNickname().isBlank())
                            m.setNickname(m.getRealName() != null ? m.getRealName() : phone);
                        if (m.getOpenid() == null || m.getOpenid().isBlank()) m.setOpenid(null);
                        m.setStatus(1);
                        m.setMemberLevel(1);
                        toInsert.add(m);
                    }
                } catch (Exception e) {
                    fail++;
                    failReasons.add(phone + ": " + e.getMessage());
                }
            }
            state.put("insert", toInsert.size());
            state.put("update", toUpdate.size());

            // 4. 批量写入（每批100条，定期更新进度）
            int success = 0;
            int batchSize = 100;
            for (int i = 0; i < toInsert.size(); i += batchSize) {
                List<MallMember> batch = toInsert.subList(i, Math.min(i + batchSize, toInsert.size()));
                try {
                    memberService.saveBatch(batch);
                    success += batch.size();
                } catch (Exception e) {
                    fail += batch.size();
                    failReasons.add("批量新增失败(行" + i + "): " + e.getMessage());
                    log.error("异步导入批量新增失败 taskId={} batch={}", taskId, i, e);
                }
                // 实时更新进度
                state.put("processed", i + batch.size() + toUpdate.size() > phones.size() ? phones.size() : i + batch.size());
                state.put("success", success);
                state.put("fail", fail);
                state.put("skip", skip);
            }
            for (int i = 0; i < toUpdate.size(); i += batchSize) {
                List<MallMember> batch = toUpdate.subList(i, Math.min(i + batchSize, toUpdate.size()));
                try {
                    memberService.updateBatchById(batch);
                    success += batch.size();
                } catch (Exception e) {
                    fail += batch.size();
                    failReasons.add("批量更新失败(行" + i + "): " + e.getMessage());
                    log.error("异步导入批量更新失败 taskId={} batch={}", taskId, i, e);
                }
                state.put("processed", toInsert.size() + i + batch.size());
                state.put("success", success);
                state.put("fail", fail);
            }

            // 5. 完成
            state.put("status", "DONE");
            state.put("processed", phones.size());
            state.put("success", success);
            state.put("skip", skip);
            state.put("fail", fail);
            if (!failReasons.isEmpty()) state.put("failReasons", failReasons.subList(0, Math.min(10, failReasons.size())));
            state.put("endTime", System.currentTimeMillis());
            log.info("异步导入完成 taskId={} total={} success={} fail={} skip={}", taskId, rows.size(), success, fail, skip);
        } catch (Exception e) {
            state.put("status", "ERROR");
            state.put("errorMsg", e.getMessage());
            log.error("异步导入异常 taskId={}", taskId, e);
        }
    }

    private void setIfPresent(MallMember m, Map<String, Object> row) {
        if (row.containsKey("realName"))      m.setRealName(toString(row.get("realName")));
        if (row.containsKey("nickname"))      m.setNickname(toString(row.get("nickname")));
        if (row.containsKey("cardNo"))        m.setCardNo(toString(row.get("cardNo")));
        if (row.containsKey("area"))          m.setArea(toString(row.get("area")));
        if (row.containsKey("companyName"))   m.setCompanyName(toString(row.get("companyName")));
        if (row.containsKey("memberType"))    m.setMemberType(toString(row.get("memberType")));
        if (row.containsKey("gender")) {
            Object g = row.get("gender");
            if (g != null) {
                String gs = g.toString().trim();
                m.setGender("男".equals(gs) || "1".equals(gs) ? 1 : 0);
            }
        }
        if (row.containsKey("birthday")) {
            String bd = toString(row.get("birthday"));
            if (bd != null && !bd.isBlank()) {
                try { m.setBirthday(java.time.LocalDate.parse(bd.replace("/", "-"))); } catch (Exception ignored) {}
            }
        }
        if (row.containsKey("wechatContact")) m.setWechatContact(toString(row.get("wechatContact")));
        if (row.containsKey("cardIssuer"))    m.setCardIssuer(toString(row.get("cardIssuer")));
        if (row.containsKey("email"))         m.setEmail(toString(row.get("email")));
        if (row.containsKey("latestConsumeOrg")) m.setLatestConsumeOrg(toString(row.get("latestConsumeOrg")));
        if (row.containsKey("deliveryAddress"))  m.setDeliveryAddress(toString(row.get("deliveryAddress")));
        if (row.containsKey("otherInfo"))     m.setOtherInfo(toString(row.get("otherInfo")));
        if (row.containsKey("totalRecharge")) m.setTotalRecharge(toBigDecimal(row.get("totalRecharge")));
        if (row.containsKey("currentBalance")) m.setCurrentBalance(toBigDecimal(row.get("currentBalance")));
        if (row.containsKey("totalPoints"))   m.setTotalPoints(toInt(row.get("totalPoints")));
        if (row.containsKey("availablePoints")) m.setAvailablePoints(toInt(row.get("availablePoints")));
        if (row.containsKey("totalOrders"))   m.setTotalOrders(toInt(row.get("totalOrders")));
        if (row.containsKey("totalAmount"))   m.setTotalAmount(toBigDecimal(row.get("totalAmount")));
        if (row.containsKey("invoiceInfo1"))  m.setInvoiceInfo1(toString(row.get("invoiceInfo1")));
        if (row.containsKey("invoiceInfo2"))  m.setInvoiceInfo2(toString(row.get("invoiceInfo2")));
        if (row.containsKey("invoiceInfo3"))  m.setInvoiceInfo3(toString(row.get("invoiceInfo3")));
        if (row.containsKey("invoiceInfo4"))  m.setInvoiceInfo4(toString(row.get("invoiceInfo4")));
        if (row.containsKey("extAddress1"))   m.setExtAddress1(toString(row.get("extAddress1")));
        if (row.containsKey("extAddress2"))   m.setExtAddress2(toString(row.get("extAddress2")));
        if (row.containsKey("extAddress3"))   m.setExtAddress3(toString(row.get("extAddress3")));
        if (row.containsKey("extAddress4"))   m.setExtAddress4(toString(row.get("extAddress4")));
    }

    private String toString(Object v) { return v == null ? null : v.toString().trim(); }
    private BigDecimal toBigDecimal(Object v) {
        if (v == null) return null;
        try { return new BigDecimal(v.toString().replaceAll("[^0-9.]", "")); } catch (Exception e) { return null; }
    }
    private Integer toInt(Object v) {
        if (v == null) return null;
        try { return Integer.parseInt(v.toString().replaceAll("[^0-9]", "")); } catch (Exception e) { return null; }
    }

    /**
     * 管理端 - 冻结/解冻会员
     */
    @Operation(summary = "管理端-冻结解冻会员")
    @PutMapping("/admin/{id}/status")
    public Result<Void> adminUpdateStatus(@PathVariable Long id, @RequestBody java.util.Map<String, Integer> body) {
        Integer newStatus = body.get("status");
        if (newStatus == null) return Result.fail("status不能为空");
        MallMember member = new MallMember();
        member.setId(id);
        member.setStatus(newStatus);
        memberService.updateById(member);
        return Result.success();
    }

    /**
     * 获取会员信息
     */
    @Operation(summary = "获取会员信息", description = "查询当前登录会员的详细信息")
    @GetMapping("/info")
    public Result<MemberInfoVO> info(
            @Parameter(description = "用户ID", required = true)
            @RequestAttribute Long userId) {
        
        log.info("查询会员信息: userId={}", userId);
        
        MemberInfoVO vo = memberService.getMemberInfo(userId);
        
        return Result.success(vo);
    }
    
    /**
     * 更新会员信息
     */
    @Operation(summary = "更新会员信息", description = "更新会员的昵称、头像、手机号等信息")
    @PutMapping("/update")
    public Result<Void> update(
            @Parameter(description = "更新请求", required = true)
            @Valid @RequestBody MemberUpdateRequest request,
            @Parameter(description = "用户ID", required = true)
            @RequestAttribute Long userId) {
        
        log.info("更新会员信息: userId={}", userId);
        
        memberService.updateMemberInfo(request, userId);
        
        return Result.success();
    }
    
    /**
     * 积分明细（分页）
     */
    @Operation(summary = "积分明细", description = "查询会员的积分明细记录")
    @GetMapping("/points/history")
    public Result<Page<MallMemberPoints>> pointsHistory(
            @Parameter(description = "用户ID", required = true)
            @RequestAttribute Long userId,
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页数量", example = "10")
            @RequestParam(defaultValue = "10") Integer size) {
        
        log.info("查询积分明细: userId={}, current={}, size={}", userId, current, size);
        
        Page<MallMemberPoints> page = new Page<>(current, size);
        Page<MallMemberPoints> result = memberService.getPointsHistory(page, userId);
        
        return Result.success(result);
    }
    
    /**
     * 获取收货地址列表
     */
    @Operation(summary = "获取收货地址列表", description = "查询会员的所有收货地址")
    @GetMapping("/address/list")
    public Result<List<MallMemberAddress>> addressList(
            @Parameter(description = "用户ID", required = true)
            @RequestAttribute Long userId) {
        
        log.info("查询收货地址列表: userId={}", userId);
        
        List<MallMemberAddress> addresses = memberService.getAddressList(userId);
        
        return Result.success(addresses);
    }
    
    /**
     * 获取默认收货地址
     */
    @Operation(summary = "获取默认收货地址", description = "查询会员的默认收货地址")
    @GetMapping("/address/default")
    public Result<MallMemberAddress> defaultAddress(
            @Parameter(description = "用户ID", required = true)
            @RequestAttribute Long userId) {
        
        log.info("查询默认收货地址: userId={}", userId);
        
        MallMemberAddress address = memberService.getDefaultAddress(userId);
        
        return Result.success(address);
    }
    
    /**
     * 添加收货地址
     */
    @Operation(summary = "添加收货地址", description = "新增一个收货地址")
    @PostMapping("/address/add")
    public Result<Long> addAddress(
            @Parameter(description = "地址信息", required = true)
            @Valid @RequestBody MallMemberAddress address,
            @Parameter(description = "用户ID", required = true)
            @RequestAttribute Long userId) {
        
        log.info("添加收货地址: userId={}", userId);
        
        Long addressId = memberService.addAddress(address, userId);
        
        return Result.success(addressId);
    }
    
    /**
     * 更新收货地址
     */
    @Operation(summary = "更新收货地址", description = "修改收货地址信息")
    @PutMapping("/address/update")
    public Result<Void> updateAddress(
            @Parameter(description = "地址信息", required = true)
            @Valid @RequestBody MallMemberAddress address,
            @Parameter(description = "用户ID", required = true)
            @RequestAttribute Long userId) {
        
        log.info("更新收货地址: userId={}, addressId={}", userId, address.getId());
        
        memberService.updateAddress(address, userId);
        
        return Result.success();
    }
    
    /**
     * 删除收货地址
     */
    @Operation(summary = "删除收货地址", description = "删除指定的收货地址")
    @DeleteMapping("/address/{addressId}")
    public Result<Void> deleteAddress(
            @Parameter(description = "地址ID", required = true)
            @PathVariable Long addressId,
            @Parameter(description = "用户ID", required = true)
            @RequestAttribute Long userId) {
        
        log.info("删除收货地址: userId={}, addressId={}", userId, addressId);
        
        memberService.deleteAddress(addressId, userId);
        
        return Result.success();
    }
    
    /**
     * 设置默认地址
     */
    @Operation(summary = "设置默认地址", description = "将指定地址设为默认收货地址")
    @PutMapping("/address/{addressId}/set-default")
    public Result<Void> setDefaultAddress(
            @Parameter(description = "地址ID", required = true)
            @PathVariable Long addressId,
            @Parameter(description = "用户ID", required = true)
            @RequestAttribute Long userId) {
        
        log.info("设置默认地址: userId={}, addressId={}", userId, addressId);
        
        memberService.setDefaultAddress(addressId, userId);
        
        return Result.success();
    }

    // ===== 积分转让 =====

    /** 积分转让记录存储（内存级，userId -> List<record>） */
    private static final java.util.concurrent.ConcurrentHashMap<Long, java.util.List<Map<String, Object>>>
            TRANSFER_RECORDS = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * 积分转让
     */
    @Operation(summary = "积分转让", description = "将积分转让给指定手机号的会员")
    @PostMapping("/points/transfer")
    public Result<Void> transferPoints(
            @RequestBody Map<String, Object> params,
            @RequestAttribute Long userId) {
        String targetPhone = params.containsKey("targetPhone") ? params.get("targetPhone").toString() : "";
        int amount = params.containsKey("amount") ? Integer.parseInt(params.get("amount").toString()) : 0;
        if (targetPhone.isBlank()) return Result.fail("请填写对方手机号");
        if (amount < 10) return Result.fail("最少转让10积分");
        // 查询转出用户
        MallMember sender = memberService.getOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<MallMember>()
                .eq(MallMember::getId, userId));
        if (sender == null) return Result.fail("用户不存在");
        if (sender.getAvailablePoints() == null || sender.getAvailablePoints() < amount)
            return Result.fail("积分不足");
        // 查询收款用户
        MallMember receiver = memberService.getOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<MallMember>()
                .eq(MallMember::getPhone, targetPhone));
        if (receiver == null) return Result.fail("对方手机号不存在");
        if (receiver.getId() != null && receiver.getId().equals(userId)) return Result.fail("不能转让给自己");
        // 扣减转出积分
        memberService.deductPoints(userId, amount, "转让积分给 " + targetPhone, "TRANSFER_OUT", null);
        // 增加收入积分
        memberService.addPoints(receiver.getId(), amount, "收到积分转让", "TRANSFER_IN", null);
        // 记录
        Map<String, Object> record = new HashMap<>();
        record.put("id", System.currentTimeMillis());
        record.put("targetPhone", targetPhone.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2"));
        record.put("amount", amount);
        record.put("status", "SUCCESS");
        record.put("createTime", java.time.LocalDateTime.now().toString().replace("T", " ").substring(0, 19));
        TRANSFER_RECORDS.computeIfAbsent(userId, k -> new java.util.ArrayList<>()).add(0, record);
        log.info("积分转让: from={}, to={}, amount={}", userId, targetPhone, amount);
        return Result.success("转让成功", null);
    }

    /**
     * 积分转让记录
     */
    @Operation(summary = "积分转让记录", description = "查询当前用户的积分转让历史记录")
    @GetMapping("/points/transfer-records")
    public Result<java.util.List<Map<String, Object>>> transferRecords(@RequestAttribute Long userId) {
        java.util.List<Map<String, Object>> records = TRANSFER_RECORDS.getOrDefault(userId, new java.util.ArrayList<>());
        return Result.success("查询成功", records);
    }

    // ==================== 余额相关接口 ====================

    /**
     * 查询余额流水（分页）
     * 前端参数: current, size, type (RECHARGE/CONSUME, 不传=全部)
     */
    @Operation(summary = "余额流水查询", description = "分页查询当前会员余额变动记录，type=RECHARGE充值/CONSUME消费/不传全部")
    @GetMapping("/balance/records")
    public Result<Page<MallBalanceLog>> balanceRecords(
            @RequestAttribute Long userId,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "15") int size,
            @RequestParam(required = false) String type) {
        Page<MallBalanceLog> page = balanceService.getBalanceLogs(userId, type, current, size);
        return Result.success(page);
    }

    /**
     * 发起余额充值
     * 前端 body: { amount: 100 }
     * 未接入微信支付时直接充值；接入后此处创建充值单，由回调完成实际充值
     */
    @Operation(summary = "余额充值", description = "传入 amount 充值金额（元），直接更新余额并生成流水记录")
    @PostMapping("/balance/recharge")
    public Result<Map<String, Object>> balanceRecharge(
            @RequestAttribute Long userId,
            @RequestBody Map<String, Object> body) {
        Object amtObj = body.get("amount");
        if (amtObj == null) return Result.fail("amount不能为空");
        java.math.BigDecimal amount;
        try {
            amount = new java.math.BigDecimal(amtObj.toString());
        } catch (Exception e) {
            return Result.fail("金额格式错误");
        }
        if (amount.compareTo(java.math.BigDecimal.ONE) < 0) return Result.fail("最低充值1元");
        String remark = body.containsKey("remark") ? body.get("remark").toString() : "在线充值";
        try {
            MallBalanceLog log = balanceService.recharge(userId, amount, remark);
            Map<String, Object> result = new HashMap<>();
            result.put("id", log.getId());
            result.put("refNo", log.getRefNo());
            result.put("amount", log.getAmount());
            result.put("afterBalance", log.getAfterBalance());
            result.put("status", log.getStatus());
            return Result.success("充值成功", result);
        } catch (Exception e) {
            log.error("余额充值失败 userId={} amount={}", userId, amount, e);
            return Result.fail("充值失败：" + e.getMessage());
        }
    }

    /**
     * 管理端-手动调整会员余额
     */
    @Operation(summary = "管理端-手动调整余额", description = "amount正数充值，负数扣款")
    @PostMapping("/admin/{memberId}/balance/adjust")
    public Result<Map<String, Object>> adminBalanceAdjust(
            @PathVariable Long memberId,
            @RequestBody Map<String, Object> body) {
        Object amtObj = body.get("amount");
        if (amtObj == null) return Result.fail("amount不能为空");
        java.math.BigDecimal amount;
        try {
            amount = new java.math.BigDecimal(amtObj.toString());
        } catch (Exception e) {
            return Result.fail("金额格式错误");
        }
        String remark = body.containsKey("remark") ? body.get("remark").toString() : "管理员调整";
        try {
            MallBalanceLog record = balanceService.adminAdjust(memberId, amount, remark);
            Map<String, Object> result = new HashMap<>();
            result.put("id", record.getId());
            result.put("refNo", record.getRefNo());
            result.put("afterBalance", record.getAfterBalance());
            return Result.success("调整成功", result);
        } catch (Exception e) {
            log.error("管理员调整余额失败 memberId={} amount={}", memberId, amount, e);
            return Result.fail("调整失败：" + e.getMessage());
        }
    }
}
