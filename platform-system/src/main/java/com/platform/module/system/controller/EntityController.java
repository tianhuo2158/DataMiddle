package com.platform.module.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.system.dto.EntityDTO;
import com.platform.module.system.service.EntityService;
import com.platform.module.system.vo.EntityVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 法人主体管理控制器
 *
 * @author platform
 * @since 2026-01-02
 */
@Tag(name = "法人主体管理")
@RestController
@RequestMapping("/system/entity")
@RequiredArgsConstructor
public class EntityController {

    private final EntityService entityService;

    @Operation(summary = "分页查询法人主体列表")
    @GetMapping("/page")
    public Result<IPage<EntityVO>> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "法人主体名称") @RequestParam(required = false) String entityName,
            @Parameter(description = "主体类型") @RequestParam(required = false) Integer entityType,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status
    ) {
        Page<com.platform.module.system.entity.Entity> page = new Page<>(current, size);
        IPage<EntityVO> result = entityService.pageList(page, entityName, entityType, status);
        return Result.success("查询成功", result);
    }

    @Operation(summary = "查询所有启用的法人主体")
    @GetMapping("/list")
    public Result<List<EntityVO>> list() {
        List<EntityVO> result = entityService.listEnabled();
        return Result.success("查询成功", result);
    }

    @Operation(summary = "查询法人主体详情")
    @GetMapping("/{id}")
    public Result<EntityVO> getById(@Parameter(description = "法人主体ID") @PathVariable Long id) {
        EntityVO vo = entityService.getDetailById(id);
        return Result.success("查询成功", vo);
    }

    @Operation(summary = "根据法人主体编码查询")
    @GetMapping("/code/{entityCode}")
    public Result<EntityVO> getByCode(@Parameter(description = "法人主体编码") @PathVariable String entityCode) {
        EntityVO vo = entityService.getByEntityCode(entityCode);
        return Result.success("查询成功", vo);
    }

    @Operation(summary = "创建法人主体")
    @PostMapping
    public Result<Long> create(@RequestBody EntityDTO dto) {
        Long id = entityService.createEntity(dto);
        return Result.success("创建成功", id);
    }

    @Operation(summary = "更新法人主体")
    @PutMapping
    public Result<Boolean> update(@RequestBody EntityDTO dto) {
        boolean success = entityService.updateEntity(dto);
        return success ? Result.success("更新成功", true) : Result.fail("更新失败");
    }

    @Operation(summary = "删除法人主体")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@Parameter(description = "法人主体ID") @PathVariable Long id) {
        boolean success = entityService.deleteEntity(id);
        return success ? Result.success("删除成功", true) : Result.fail("删除失败");
    }
}
