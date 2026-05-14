package com.platform.module.logistics.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.logistics.service.ILogisticsCompanyService;
import com.platform.module.logistics.vo.LogisticsCompanyVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 物流公司管理Controller
 *
 * @author system
 * @since 2026-01-26
 */
@RestController
@RequestMapping("/logistics/company")
@RequiredArgsConstructor
@Tag(name = "物流公司管理")
public class LogisticsCompanyController {

    private final ILogisticsCompanyService logisticsCompanyService;

    @GetMapping("/list")
    @Operation(summary = "查询启用的物流公司列表")
    public Result<List<LogisticsCompanyVO>> getEnabledCompanies() {
        List<LogisticsCompanyVO> list = logisticsCompanyService.getEnabledCompanies();
        return Result.success("查询成功", list);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询物流公司")
    public Result<Page<LogisticsCompanyVO>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String companyName) {
        Page<LogisticsCompanyVO> page = logisticsCompanyService.page(current, size, companyName);
        return Result.success("查询成功", page);
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询物流公司详情")
    public Result<LogisticsCompanyVO> getById(@PathVariable Long id) {
        LogisticsCompanyVO vo = logisticsCompanyService.getDetailById(id);
        return Result.success("查询成功", vo);
    }
}
