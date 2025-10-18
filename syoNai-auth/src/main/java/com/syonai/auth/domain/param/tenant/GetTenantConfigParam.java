package com.syonai.auth.domain.param.tenant;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotNull;

/**
 * 获取租户配置详情参数
 *
 * @author syoNai
 * @since 2025-10-17
 */
@Data
@Schema(description = "获取租户配置详情参数")
public class GetTenantConfigParam {

    /**
     * 租户配置ID
     */
    @NotNull(message = "租户配置ID不能为空")
    @Schema(description = "租户配置ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;
}