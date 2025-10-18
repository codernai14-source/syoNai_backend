package com.syonai.auth.domain.param.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotNull;

/**
 * 根据ID获取用户参数
 *
 * @author lyq
 */
@Data
@Schema(description = "根据ID获取用户参数")
public class GetUserByIdParam {

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;
}