package com.platform.module.logistics.controller;

import com.platform.common.result.Result;
import com.platform.module.logistics.dto.LogisticsTrackQueryDTO;
import com.platform.module.logistics.service.ILogisticsTrackService;
import com.platform.module.logistics.service.IKdniaoApiService;
import com.platform.module.logistics.vo.LogisticsTrackVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 物流跟踪控制器
 *
 * @author system
 * @since 2026-01-26
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/logistics/track")
@Tag(name = "物流跟踪管理", description = "物流轨迹查询、刷新、订阅等功能 - Phase3 Day4")
public class LogisticsTrackController {

    @Autowired
    private ILogisticsTrackService logisticsTrackService;

    @Autowired
    private IKdniaoApiService kdniaoApiService;

    /**
     * 查询物流轨迹（实时查询）
     *
     * @param queryDTO 查询条件
     * @return 物流轨迹VO
     */
    @PostMapping("/query")
    @Operation(summary = "查询物流轨迹（实时）", description = "从快递鸟API实时查询物流轨迹")
    public Result<LogisticsTrackVO> queryTrack(@RequestBody @Valid LogisticsTrackQueryDTO queryDTO) {
        log.info("查询物流轨迹: 单号={}, 公司={}", queryDTO.getTrackingNo(), queryDTO.getCompanyCode());

        LogisticsTrackVO trackVO = logisticsTrackService.queryTrack(queryDTO);

        return Result.success(trackVO);
    }

    /**
     * 根据物流单号查询轨迹（从缓存）
     *
     * @param trackingNo 物流单号
     * @return 物流轨迹VO
     */
    @GetMapping("/{trackingNo}")
    @Operation(summary = "查询物流轨迹（缓存）", description = "从数据库缓存中查询物流轨迹")
    public Result<LogisticsTrackVO> getByTrackingNo(@PathVariable String trackingNo) {
        log.info("查询物流轨迹（缓存）: {}", trackingNo);

        LogisticsTrackVO trackVO = logisticsTrackService.getByTrackingNo(trackingNo);

        return Result.success(trackVO);
    }

    /**
     * 根据出库单ID查询物流轨迹
     *
     * @param deliveryId 出库单ID
     * @return 物流轨迹VO
     */
    @GetMapping("/delivery/{deliveryId}")
    @Operation(summary = "根据出库单查询物流", description = "根据出库单ID查询关联的物流轨迹")
    public Result<LogisticsTrackVO> getByDeliveryId(@PathVariable Long deliveryId) {
        log.info("根据出库单查询物流: {}", deliveryId);

        LogisticsTrackVO trackVO = logisticsTrackService.getByDeliveryId(deliveryId);

        return Result.success(trackVO);
    }

    /**
     * 刷新物流轨迹
     *
     * @param trackingNo 物流单号
     * @return 是否成功
     */
    @PostMapping("/refresh/{trackingNo}")
    @Operation(summary = "刷新物流轨迹", description = "从快递鸟API刷新最新物流轨迹到数据库")
    public Result<String> refreshTrack(@PathVariable String trackingNo) {
        log.info("刷新物流轨迹: {}", trackingNo);

        boolean success = logisticsTrackService.refreshTrack(trackingNo);

        if (success) {
            return Result.success("刷新成功");
        } else {
            return Result.fail("刷新失败");
        }
    }

    /**
     * 批量刷新物流轨迹（定时任务）
     *
     * @return 刷新的数量
     */
    @PostMapping("/batch-refresh")
    @Operation(summary = "批量刷新物流", description = "批量刷新所有未签收的物流轨迹（定时任务使用）")
    public Result<Integer> batchRefreshTracks() {
        log.info("开始批量刷新物流...");

        int count = logisticsTrackService.batchRefreshTracks();

        return Result.success(count);
    }

    /**
     * 订阅物流推送
     *
     * @param queryDTO 查询条件
     * @return 是否成功
     */
    @PostMapping("/subscribe")
    @Operation(summary = "订阅物流推送", description = "注册到快递鸟，接收物流推送通知")
    public Result<String> subscribeTrack(@RequestBody @Valid LogisticsTrackQueryDTO queryDTO) {
        log.info("订阅物流推送: 单号={}, 公司={}", queryDTO.getTrackingNo(), queryDTO.getCompanyCode());

        boolean success = logisticsTrackService.subscribeTrack(
                queryDTO.getTrackingNo(),
                queryDTO.getCompanyCode()
        );

        if (success) {
            return Result.success("订阅成功");
        } else {
            return Result.fail("订阅失败");
        }
    }

    /**
     * 快递鸟推送回调接口
     *
     * @param requestData 推送数据
     * @return 响应结果
     */
    @PostMapping("/callback")
    @Operation(summary = "快递鸟推送回调", description = "接收快递鸟的物流推送通知")
    public String handleCallback(@RequestBody String requestData) {
        log.info("收到快递鸟推送: {}", requestData);

        return kdniaoApiService.handleCallback(requestData);
    }

    /**
     * 快速测试接口（模拟数据）
     *
     * @param trackingNo 物流单号
     * @return 物流轨迹VO
     */
    @GetMapping("/test/{trackingNo}")
    @Operation(summary = "测试接口（模拟数据）", description = "返回模拟物流数据，用于前端测试")
    public Result<LogisticsTrackVO> testTrack(@PathVariable String trackingNo) {
        log.info("测试查询物流: {}", trackingNo);

        // 直接调用快递鸟API（会返回模拟数据）
        LogisticsTrackVO trackVO = kdniaoApiService.queryTrack(trackingNo, "SF");

        return Result.success(trackVO);
    }
}
