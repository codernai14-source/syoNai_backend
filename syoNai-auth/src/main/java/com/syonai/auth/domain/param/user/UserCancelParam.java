package com.syonai.auth.domain.param.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户注销参数
 *
 * @author lyq
 */
@Data
@Schema(description = "用户注销参数")
public class UserCancelParam {

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;
}