package com.platform.module.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 分配角色请求DTO
 */
@Data
@Schema(description = "分配角色请求")
public class AssignRolesRequest {

    @Schema(description = "用户ID", required = true)
    private Long userId;

    @Schema(description = "角色ID列表", required = true)
    private List<Long> roleIds;
}
