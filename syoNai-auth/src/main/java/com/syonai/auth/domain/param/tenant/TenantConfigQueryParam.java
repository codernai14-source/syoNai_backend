package com.syonai.auth.domain.param.tenant;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 租户配置查询参数
 *
 * @author syoNai
 * @since 2025-10-17
 */
@Data
@Schema(description = "租户配置查询参数")
public class TenantConfigQueryParam {

    /**
     * 配置类型（TABLE-表，MAPPER-方法，SERVICE-服务）
     */
    @Schema(description = "配置类型（TABLE-表，MAPPER-方法，SERVICE-服务）", example = "TABLE")
    private String configType;

    /**
     * 配置值（表名、方法全限定名等）
     */
    @Schema(description = "配置值（表名、方法全限定名等）", example = "sys_user")
    private String configValue;

    /**
     * 状态（0-禁用，1-启用）
     */
    @Schema(description = "状态（0-禁用，1-启用）", example = "1")
    private Integer status;
}