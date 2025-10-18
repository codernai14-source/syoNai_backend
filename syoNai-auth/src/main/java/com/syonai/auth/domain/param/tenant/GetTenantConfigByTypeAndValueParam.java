package com.syonai.auth.domain.param.tenant;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 根据类型和值查询租户配置参数
 *
 * @author syoNai
 * @since 2025-10-17
 */
@Data
@Schema(description = "根据类型和值查询租户配置参数")
public class GetTenantConfigByTypeAndValueParam {

    /**
     * 配置类型（TABLE/MAPPER/SERVICE）
     */
    @NotBlank(message = "配置类型不能为空")
    @Schema(description = "配置类型（TABLE/MAPPER/SERVICE）", requiredMode = Schema.RequiredMode.REQUIRED, example = "TABLE")
    private String configType;

    /**
     * 配置值（表名或方法全限定名）
     */
    @NotBlank(message = "配置值不能为空")
    @Schema(description = "配置值（表名或方法全限定名）", requiredMode = Schema.RequiredMode.REQUIRED, example = "sys_user")
    private String configValue;
}