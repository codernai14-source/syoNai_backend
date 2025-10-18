package com.syonai.auth.domain.param.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 检查手机号是否存在参数
 *
 * @author lyq
 */
@Data
@Schema(description = "检查手机号是否存在参数")
public class CheckPhoneExistsParam {

    @NotBlank(message = "手机号不能为空")
    @Schema(description = "手机号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String phone;
}