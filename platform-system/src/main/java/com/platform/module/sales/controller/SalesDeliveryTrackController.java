package com.platform.module.sales.controller;

import com.platform.common.result.Result;
import com.platform.module.sales.entity.SalesDeliveryTrack;
import com.platform.module.sales.service.SalesDeliveryTrackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 销售发货物流跟踪控制器
 */
@Slf4j
@RestController
@RequestMapping("/sales/logistics/track")
@Tag(name = "Phase3-Day3-物流跟踪管理")
public class SalesDeliveryTrackController {
    
    @Resource
    private SalesDeliveryTrackService trackService;
    
    @GetMapping("/list/{deliveryId}")
    @Operation(summary = "查询物流轨迹列表")
    public Result<List<SalesDeliveryTrack>> listByDeliveryId(@PathVariable Long deliveryId) {
        List<SalesDeliveryTrack> tracks = trackService.listByDeliveryId(deliveryId);
        return Result.success("Query successful", tracks);
    }
    
    @PostMapping("/sync/{deliveryId}")
    @Operation(summary = "同步物流状态")
    public Result<Void> syncLogisticsStatus(@PathVariable Long deliveryId) {
        boolean success = trackService.syncLogisticsStatus(deliveryId);
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Logistics status synced successfully");
            return result;
        }
        return Result.fail("Failed to sync logistics status");
    }
    
    @GetMapping("/latest/{deliveryId}")
    @Operation(summary = "查询最新物流轨迹")
    public Result<SalesDeliveryTrack> getLatestTrack(@PathVariable Long deliveryId) {
        SalesDeliveryTrack track = trackService.getLatestTrack(deliveryId);
        return Result.success("Query successful", track);
    }
}
