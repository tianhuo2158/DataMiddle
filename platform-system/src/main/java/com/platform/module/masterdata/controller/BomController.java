package com.platform.module.masterdata.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.masterdata.dto.BomDTO;
import com.platform.module.masterdata.entity.Bom;
import com.platform.module.masterdata.service.BomService;
import com.platform.module.masterdata.vo.BomVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * BOM物料清单管理控制器
 *
 * @author platform
 * @since 2026-01-02
 */
@Tag(name = "BOM物料清单管理")
@RestController
@RequestMapping("/masterdata/bom")
@RequiredArgsConstructor
public class BomController {

    private final BomService bomService;

    @Operation(summary = "分页查询BOM列表")
    @GetMapping("/page")
    public Result<IPage<BomVO>> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "成品名称") @RequestParam(required = false) String productName,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status
    ) {
        Page<Bom> page = new Page<>(current, size);
        IPage<BomVO> result = bomService.pageList(page, productName, status);
        return Result.success("查询成功", result);
    }

    @Operation(summary = "查询BOM详情(包含明细)")
    @GetMapping("/{id}")
    public Result<BomVO> getById(@Parameter(description = "BOM ID") @PathVariable Long id) {
        BomVO vo = bomService.getDetailById(id);
        return Result.success("查询成功", vo);
    }

    @Operation(summary = "根据BOM编码查询")
    @GetMapping("/code/{bomCode}")
    public Result<BomVO> getByCode(@Parameter(description = "BOM编码") @PathVariable String bomCode) {
        BomVO vo = bomService.getByBomCode(bomCode);
        return Result.success("查询成功", vo);
    }

    @Operation(summary = "根据成品ID查询BOM")
    @GetMapping("/product/{productId}")
    public Result<BomVO> getByProductId(@Parameter(description = "成品ID") @PathVariable Long productId) {
        BomVO vo = bomService.getByProductId(productId);
        return Result.success("查询成功", vo);
    }

    @Operation(summary = "创建BOM(包含明细)")
    @PostMapping
    public Result<Long> create(@RequestBody BomDTO dto) {
        Long id = bomService.createBom(dto);
        return Result.success("创建成功", id);
    }

    @Operation(summary = "更新BOM(包含明细)")
    @PutMapping
    public Result<Boolean> update(@RequestBody BomDTO dto) {
        boolean success = bomService.updateBom(dto);
        return success ? Result.success("更新成功", true) : Result.fail("更新失败");
    }

    @Operation(summary = "删除BOM(包含明细)")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@Parameter(description = "BOM ID") @PathVariable Long id) {
        boolean success = bomService.deleteBom(id);
        return success ? Result.success("删除成功", true) : Result.fail("删除失败");
    }
}
