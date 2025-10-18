package com.syonai.auth.domain.param.tenant;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 获取租户信息参数对象
 * 用于接收前端传递的获取租户信息参数
 *
 * @author syoNai
 * @since 2025-10-17
 */
@Data
@Schema(description = "获取租户信息参数对象")
public class GetTenantParam implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @NotNull(message = "ID不能为空")
    @Schema(description = "主键ID", example = "1")
    private Long id;
}