package com.platform.module.distributor.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.common.result.Result;
import com.platform.module.distributor.entity.DistDistributor;
import com.platform.module.distributor.service.IDistDistributorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 分销商管理Controller（管理后台 + B端分销商登录）
 */
@Slf4j
@RestController
@RequestMapping("/distributor")
@RequiredArgsConstructor
@Tag(name = "B端分销系统-分销商管理", description = "分销商CRUD、账期管理、B端登录")
public class DistDistributorController {

    private final IDistDistributorService distributorService;

    // ==================== 管理后台接口 ====================

    @Operation(summary = "分页查询分销商列表")
    @GetMapping("/page")
    public Result<IPage<DistDistributor>> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") int pageSize,
            @Parameter(description = "分销商名称(模糊)") @RequestParam(required = false) String distributorName,
            @Parameter(description = "类型:1-一级代理 2-二级代理 3-零售商") @RequestParam(required = false) Integer distributorType,
            @Parameter(description = "城市") @RequestParam(required = false) String city,
            @Parameter(description = "状态:1-正常 0-停用") @RequestParam(required = false) Integer status) {
        return Result.success("查询成功",
                distributorService.page(pageNum, pageSize, distributorName, distributorType, city, status));
    }

    @Operation(summary = "查询所有分销商（下拉选项）")
    @GetMapping("/list")
    public Result<List<DistDistributor>> list(
            @Parameter(description = "状态过滤") @RequestParam(required = false) Integer status) {
        return Result.success("查询成功", distributorService.listAll(status));
    }

    @Operation(summary = "查询分销商详情")
    @GetMapping("/{id}")
    public Result<DistDistributor> getById(@PathVariable Long id) {
        return Result.success("查询成功", distributorService.getById(id));
    }

    @Operation(summary = "新增分销商")
    @PostMapping
    public Result<Void> create(@RequestBody DistDistributor distributor) {
        try {
            distributorService.create(distributor);
            Result<Void> r = Result.success(); r.setMessage("新增成功"); return r;
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "更新分销商信息")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody DistDistributor distributor) {
        try {
            distributor.setId(id);
            distributorService.update(distributor);
            Result<Void> r = Result.success(); r.setMessage("更新成功"); return r;
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "启用/停用分销商")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id,
                                     @RequestParam Integer status) {
        distributorService.updateStatus(id, status);
        String msg = status == 1 ? "已启用" : "已停用";
        Result<Void> r = Result.success(); r.setMessage(msg); return r;
    }

    @Operation(summary = "重置分销商密码")
    @PutMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id,
                                      @RequestBody Map<String, String> body) {
        String newPassword = body.get("newPassword");
        if (newPassword == null || newPassword.length() < 6) {
            return Result.fail("密码长度不能少于6位");
        }
        distributorService.resetPassword(id, newPassword);
        Result<Void> r = Result.success(); r.setMessage("密码重置成功"); return r;
    }

    // ==================== B端分销商登录接口 ====================

    @Operation(summary = "B端分销商登录")
    @PostMapping("/auth/login")
    public Result<DistDistributor> login(@RequestBody Map<String, String> body) {
        try {
            String username = body.get("username");
            String password = body.get("password");
            if (username == null || password == null) {
                return Result.fail("账号和密码不能为空");
            }
            DistDistributor distributor = distributorService.login(username, password);
            return Result.success("登录成功", distributor);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
}
