package com.platform.module.tms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.tms.entity.TmsCarrier;
import com.platform.module.tms.mapper.TmsCarrierMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * TMS物流公司Controller
 */
@Slf4j
@RestController
@RequestMapping("/tms/carrier")
@RequiredArgsConstructor
@Tag(name = "TMS物流公司管理", description = "物流公司配置管理")
public class TmsCarrierController {

    private final TmsCarrierMapper carrierMapper;

    /** 查询启用的物流公司列表 */
    @GetMapping("/list")
    @Operation(summary = "查询启用的物流公司列表")
    public Result<List<TmsCarrier>> list() {
        LambdaQueryWrapper<TmsCarrier> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TmsCarrier::getStatus, 1);
        wrapper.orderByAsc(TmsCarrier::getCarrierCode);
        return Result.success(carrierMapper.selectList(wrapper));
    }

    /** 分页查询物流公司 */
    @GetMapping("/page")
    @Operation(summary = "分页查询物流公司")
    public Result<Page<TmsCarrier>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        Page<TmsCarrier> page = new Page<>(pageNum, pageSize);
        Page<TmsCarrier> result = carrierMapper.selectPage(page, new LambdaQueryWrapper<TmsCarrier>()
                .orderByAsc(TmsCarrier::getCarrierCode));
        return Result.success(result);
    }

    /** 新增物流公司 */
    @PostMapping
    @Operation(summary = "新增物流公司")
    public Result<Long> create(@RequestBody TmsCarrier carrier) {
        try {
            carrierMapper.insert(carrier);
            return Result.success("新增成功", carrier.getId());
        } catch (Exception e) {
            log.error("Create carrier failed", e);
            return Result.fail("新增失败：" + e.getMessage());
        }
    }

    /** 更新物流公司 */
    @PutMapping("/{id}")
    @Operation(summary = "更新物流公司")
    public Result<Void> update(@PathVariable Long id, @RequestBody TmsCarrier carrier) {
        try {
            carrier.setId(id);
            carrierMapper.updateById(carrier);
            Result<Void> result = Result.success();
            result.setMessage("更新成功");
            return result;
        } catch (Exception e) {
            log.error("Update carrier failed", e);
            return Result.fail("更新失败：" + e.getMessage());
        }
    }

    /** 删除物流公司 */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除物流公司")
    public Result<Void> delete(@PathVariable Long id) {
        carrierMapper.deleteById(id);
        Result<Void> result = Result.success();
        result.setMessage("删除成功");
        return result;
    }
}
