package com.syonai.auth.domain.param.tenant;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 修改租户配置参数对象
 * 用于接收前端传递的修改租户配置参数
 *
 * @author syoNai
 * @since 2025-10-17
 */
@Data
@Schema(description = "修改租户配置参数对象")
public class UpdateTenantConfigParam implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 租户配置ID
     */
    @NotNull(message = "租户配置ID不能为空")
    @Schema(description = "租户配置ID", example = "1")
    private Long id;

    /**
     * 配置类型（TABLE-表，MAPPER-方法，SERVICE-服务）
     */
    @NotBlank(message = "配置类型不能为空")
    @Schema(description = "配置类型（TABLE-表，MAPPER-方法，SERVICE-服务）", example = "TABLE")
    private String configType;

    /**
     * 配置值（表名、方法全限定名等）
     */
    @NotBlank(message = "配置值不能为空")
    @Schema(description = "配置值（表名、方法全限定名等）", example = "sys_user")
    private String configValue;

    /**
     * 状态（0-禁用，1-启用）
     */
    @NotNull(message = "状态不能为空")
    @Schema(description = "状态（0-禁用，1-启用）", example = "1")
    private Integer status;

    /**
     * 备注
     */
    @Schema(description = "备注", example = "系统用户表跳过租户隔离")
    private String remark;
}