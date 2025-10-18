package com.syonai.auth.domain.param.tenant;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 删除租户配置参数
 *
 * @author syoNai
 * @since 2025-10-17
 */
@Data
@Schema(description = "删除租户配置参数")
public class DeleteTenantConfigParam {

    /**
     * 租户配置ID数组
     */
    @NotNull(message = "租户配置ID数组不能为空")
    @NotEmpty(message = "租户配置ID数组不能为空")
    @Schema(description = "租户配置ID数组", requiredMode = Schema.RequiredMode.REQUIRED, example = "[1, 2, 3]")
    private List<Long> ids;
}