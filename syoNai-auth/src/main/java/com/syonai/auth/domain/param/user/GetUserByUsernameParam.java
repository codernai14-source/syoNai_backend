package com.syonai.auth.domain.param.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;

/**
 * 根据用户名获取用户参数
 *
 * @author lyq
 */
@Data
@Schema(description = "根据用户名获取用户参数")
public class GetUserByUsernameParam {

    @NotBlank(message = "用户名不能为空")
    @Schema(description = "用户名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;
}