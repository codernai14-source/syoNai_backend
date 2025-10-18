package com.syonai.auth.domain.dto.tenant;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 租户配置DTO
 * 用于内部服务间传递租户配置数据
 *
 * @author syoNai
 * @since 2025-10-17
 */
@Data
@Schema(description = "租户配置DTO")
public class TenantConfigDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 租户配置ID
     */
    @Schema(description = "租户配置ID", example = "1")
    private Long id;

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

    /**
     * 备注
     */
    @Schema(description = "备注", example = "系统用户表跳过租户隔离")
    private String remark;

    /**
     * 创建人ID
     */
    @Schema(description = "创建人ID", example = "1")
    private Long createBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间", example = "2025-10-17 10:00:00")
    private LocalDateTime createTime;

    /**
     * 更新人ID
     */
    @Schema(description = "更新人ID", example = "1")
    private Long updateBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间", example = "2025-10-17 10:00:00")
    private LocalDateTime updateTime;
}