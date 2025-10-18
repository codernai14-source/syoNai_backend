package com.syonai.auth.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.syonai.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 租户配置对象 at_tenant_config
 * 用于存储租户隔离的配置信息，包括表级别、Mapper级别和Service级别的跳过配置
 *
 * @author lyq
 * @since 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("at_tenant_config")
@Schema(description = "租户配置对象")
public class AtTenantConfig extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 配置类型
     * TABLE-表级别配置，表示整个表跳过租户隔离
     * MAPPER-Mapper级别配置，表示特定的Mapper方法跳过租户隔离
     * SERVICE-Service级别配置，表示特定的Service方法跳过租户隔离
     */
    @Schema(description = "配置类型（TABLE-表，MAPPER-方法，SERVICE-服务）")
    private String configType;

    /**
     * 配置值
     * 当configType为TABLE时，存储表名
     * 当configType为MAPPER时，存储Mapper方法的全限定名（包名+类名+方法名）
     * 当configType为SERVICE时，存储Service方法的全限定名（包名+类名+方法名）
     */
    @Schema(description = "配置值（表名、方法全限定名等）")
    private String configValue;

    /**
     * 状态
     * 0-禁用，表示该配置不生效
     * 1-启用，表示该配置生效，对应的表或方法将跳过租户隔离
     */
    @Schema(description = "状态（0-禁用，1-启用）")
    private Integer status;

    /**
     * 备注
     * 用于记录该配置的用途、原因或其他相关信息
     */
    @Schema(description = "备注")
    private String remark;
}