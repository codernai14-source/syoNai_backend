package com.syonai.auth.domain.param.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户注册参数
 *
 * @author syoNai
 * @date 2025-10-16
 */
@Data
@Schema(description = "用户注册参数")
public class UserRegisterParam {

    /**
     * 租户ID（必填）
     */
    @NotNull(message = "租户ID不能为空")
    @Schema(description = "租户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long tenantId;

    /**
     * 用户账号（必填，用于登录）
     */
    @NotBlank(message = "用户账号不能为空")
    @Size(min = 4, max = 20, message = "用户账号长度必须在4-20个字符之间")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户账号只能包含字母、数字和下划线")
    @Schema(description = "用户账号，用于登录", requiredMode = Schema.RequiredMode.REQUIRED, example = "test_user")
    private String username;

    /**
     * 用户名（必填，允许重复）
     */
    @NotBlank(message = "用户名不能为空")
    @Size(max = 50, message = "用户名长度不能超过50个字符")
    @Schema(description = "用户名，允许重复", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    private String realName;

    /**
     * 昵称（非必填）
     */
    @Size(max = 50, message = "昵称长度不能超过50个字符")
    @Schema(description = "昵称", example = "测试用户")
    private String nickname;

    /**
     * 性别(0-未知，1-男，2-女)（非必填）
     */
    @Schema(description = "性别(0-未知，1-男，2-女)", example = "1")
    private Integer gender;

    /**
     * 手机号（非必填）
     */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    /**
     * 邮箱（非必填）
     */
    @Email(message = "邮箱格式不正确")
    @Schema(description = "邮箱", example = "test@example.com")
    private String email;

    /**
     * 所属组织ID（非必填）
     */
    @Schema(description = "所属组织ID", example = "1")
    private Long orgId;

    /**
     * 职位ID（非必填）
     */
    @Schema(description = "职位ID", example = "1")
    private Long positionId;

    /**
     * 直属上级ID（非必填）
     */
    @Schema(description = "直属上级ID", example = "1")
    private Long superiorId;

    /**
     * 入职日期（非必填）
     */
    @Schema(description = "入职日期", example = "2024-01-01")
    private String entryDate;

    /**
     * 身份证号（非必填）
     */
    @Pattern(regexp = "^[1-9]\\d{5}(18|19|20)\\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$", message = "身份证号格式不正确")
    @Schema(description = "身份证号", example = "110101199001011234")
    private String idCard;

    /**
     * 工作状态（非必填）
     */
    @Schema(description = "工作状态", example = "1")
    private Integer workStatus;
}