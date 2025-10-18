package com.syonai.auth.domain.param.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;



/**
 * 用户登录参数
 *
 * @author syoNai
 * @date 2025-10-16
 */
@Data
@Schema(description = "用户登录参数")
public class UserLoginParam {

    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    @Schema(description = "用户名", example = "test_user")
    private String username;

    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    @Schema(description = "密码", example = "123456")
    private String password;

    /**
     * 验证码
     */
    @Schema(description = "验证码", example = "1234")
    private String captcha;

    /**
     * 验证码key
     */
    @Schema(description = "验证码key", example = "captcha_key")
    private String captchaKey;

    /**
     * 登录IP
     */
    @Schema(description = "登录IP", example = "127.0.0.1")
    private String loginIp;

    /**
     * 登录地点
     */
    @Schema(description = "登录地点", example = "北京市")
    private String loginLocation;
}