package com.platform.module.integration.dto.wms;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * WMS回调DTO
 */
@Data
@Schema(description = "WMS回调DTO")
public class WmsCallbackDTO {

    @Schema(description = "中台单号")
    private String platformOrderNo;

    @Schema(description = "WMS单号")
    private String wmsOrderNo;

    @Schema(description = "执行状态(1-已接收 2-执行中 3-执行完成 4-执行失败)")
    private Integer status;

    @Schema(description = "实际完成时间")
    private LocalDateTime actualCompleteTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "错误信息")
    private String errorMessage;
}
