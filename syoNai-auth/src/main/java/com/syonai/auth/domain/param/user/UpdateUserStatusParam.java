package com.syonai.auth.domain.param.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 更新用户状态参数
 *
 * @author lyq
 */
@Data
@Schema(description = "更新用户状态参数")
public class UpdateUserStatusParam {

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "状态(0-禁用，1-启用)", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer status;
}