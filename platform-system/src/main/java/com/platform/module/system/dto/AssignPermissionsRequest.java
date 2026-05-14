package com.platform.module.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 分配权限请求DTO
 */
@Data
@Schema(description = "分配权限请求")
public class AssignPermissionsRequest {

    @Schema(description = "角色ID", required = true)
    private Long roleId;

    @Schema(description = "权限ID列表", required = true)
    private List<Long> permissionIds;
}
