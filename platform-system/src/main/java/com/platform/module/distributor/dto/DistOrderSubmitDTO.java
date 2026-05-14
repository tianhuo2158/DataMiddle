package com.platform.module.distributor.dto;

import com.platform.module.distributor.entity.DistOrder;
import com.platform.module.distributor.entity.DistOrderDetail;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "分销订单提交DTO")
public class DistOrderSubmitDTO {

    @Schema(description = "订单主体信息")
    private DistOrder order;

    @Schema(description = "订单明细列表")
    private List<DistOrderDetail> details;
}
