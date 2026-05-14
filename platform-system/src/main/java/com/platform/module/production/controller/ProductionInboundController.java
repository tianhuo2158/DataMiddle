package com.platform.module.production.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.production.dto.ProductionInboundRequest;
import com.platform.module.production.entity.ProductionInbound;
import com.platform.module.production.service.ProductionInboundService;
import com.platform.module.production.vo.ProductionInboundVO;
import cn.hutool.core.bean.BeanUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 生产入库管理Controller
 *
 * @author platform
 * @since 2026-01-10
 */
@Slf4j
@Tag(name = "生产入库管理", description = "生产入库单创建、审核、查询等功能")
@RestController
@RequestMapping("/production/inbound")
public class ProductionInboundController {

    @Autowired
    private ProductionInboundService inboundService;

    @Operation(summary = "创建生产入库单")
    @PostMapping("/create")
    public Result<Long> createInbound(@Valid @RequestBody ProductionInboundRequest request) {
        try {
            Long id = inboundService.createInbound(request);
            return Result.success(id);
        } catch (Exception e) {
            log.error("创建生产入库单失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "审核入库单并入库", description = "审核通过后自动生成批次并增加库存")
    @PostMapping("/audit/{id}")
    public Result<Void> auditAndInbound(
            @Parameter(description = "入库单ID") @PathVariable Long id,
            @Parameter(description = "审核人") @RequestParam String auditor) {
        try {
            inboundService.auditAndInbound(id, auditor);
            return Result.success();
        } catch (Exception e) {
            log.error("审核入库单失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "取消入库单")
    @PostMapping("/cancel/{id}")
    public Result<Void> cancelInbound(@Parameter(description = "入库单ID") @PathVariable Long id) {
        try {
            inboundService.cancelInbound(id);
            return Result.success();
        } catch (Exception e) {
            log.error("取消入库单失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "查询入库单详情")
    @GetMapping("/{id}")
    public Result<ProductionInboundVO> getInboundById(@Parameter(description = "入库单ID") @PathVariable Long id) {
        try {
            ProductionInbound inbound = inboundService.getInboundById(id);
            ProductionInboundVO vo = BeanUtil.copyProperties(inbound, ProductionInboundVO.class);
            return Result.success(vo);
        } catch (Exception e) {
            log.error("查询入库单详情失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "分页查询入库单列表")
    @GetMapping("/page")
    public Result<?> listInbounds(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer status) {
        try {
            IPage<ProductionInbound> page = inboundService.listInbounds(current, size, orderNo);
            // 转换为VO
            IPage<ProductionInboundVO> voPage = page.convert(
                    inbound -> BeanUtil.copyProperties(inbound, ProductionInboundVO.class));
            return Result.success(voPage);
        } catch (Exception e) {
            log.error("查询入库单列表失败", e);
            return Result.fail(e.getMessage());
        }
    }
}
