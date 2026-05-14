package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.Store;
import com.platform.module.mall.service.IStoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 门店管理Controller
 * 提供给管理后台（供应链数据中心 - 商城管理 - 门店管理）使用
 */
@Slf4j
@RestController
@RequestMapping("/mall/store")
@RequiredArgsConstructor
@Tag(name = "门店管理", description = "多商家入驻 - 门店信息CRUD、AppID配置、状态管理")
public class StoreController {

    private final IStoreService storeService;

    // ==================== 查询接口 ====================

    @Operation(summary = "分页查询门店列表")
    @GetMapping("/page")
    public Result<IPage<Store>> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") int pageSize,
            @Parameter(description = "门店名称(模糊)") @RequestParam(required = false) String storeName,
            @Parameter(description = "门店类型:SELF/FRANCHISE") @RequestParam(required = false) String storeType,
            @Parameter(description = "状态:1-正常 0-停用") @RequestParam(required = false) Integer status) {
        return Result.success("查询成功", storeService.pageStore(pageNum, pageSize, storeName, storeType, status));
    }

    @Operation(summary = "查询所有启用门店（下拉选项）")
    @GetMapping("/list")
    public Result<List<Store>> listEnabled() {
        return Result.success("查询成功", storeService.listEnabled());
    }

    @Operation(summary = "查询门店详情")
    @GetMapping("/{id}")
    public Result<Store> getById(@PathVariable Long id) {
        Store store = storeService.getById(id);
        if (store == null) {
            return Result.fail("门店不存在");
        }
        return Result.success("查询成功", store);
    }

    @Operation(summary = "根据AppID查询门店（小程序登录时使用）")
    @GetMapping("/by-appid")
    public Result<Store> getByAppId(
            @Parameter(description = "微信小程序AppID") @RequestParam String appId) {
        Store store = storeService.getByAppId(appId);
        if (store == null) {
            return Result.fail("门店不存在");
        }
        return Result.success("查询成功", store);
    }

    // ==================== 管理接口 ====================

    @Operation(summary = "创建门店")
    @PostMapping
    public Result<Store> create(@RequestBody Store store) {
        try {
            Store created = storeService.createStore(store);
            return Result.success("创建成功", created);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "创建门店（别名接口，兼容管理后台前端）")
    @PostMapping("/create")
    public Result<Store> createAlias(@RequestBody Store store) {
        return create(store);
    }

    @Operation(summary = "更新门店信息")
    @PutMapping("/{id}")
    public Result<Store> update(@PathVariable Long id, @RequestBody Store store) {
        try {
            store.setId(id);
            Store updated = storeService.updateStore(store);
            return Result.success("更新成功", updated);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "启用/停用门店")
    @PutMapping("/{id}/status")
    public Result<Void> toggleStatus(
            @PathVariable Long id,
            @Parameter(description = "状态:1-启用 0-停用") @RequestParam Integer status) {
        try {
            storeService.toggleStatus(id, status);
            String msg = status == 1 ? "门店已启用" : "门店已停用";
            Result<Void> result = Result.success();
            result.setMessage(msg);
            return result;
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "删除门店")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        storeService.removeById(id);
        Result<Void> result = Result.success();
        result.setMessage("删除成功");
        return result;
    }
}
