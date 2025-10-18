package com.syonai.auth.domain.param.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotNull;

/**
 * 用户修改参数
 *
 * @author syoNai
 * @date 2025-10-16
 */
@Data
@Schema(description = "用户修改参数")
public class UserUpdateParam {

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID", example = "1")
    private Long id;

    /**
     * 用户名
     */
    @Schema(description = "用户名", example = "test_user")
    private String username;

    /**
     * 昵称
     */
    @Schema(description = "昵称", example = "测试用户")
    private String nickname;

    /**
     * 真实姓名
     */
    @Schema(description = "真实姓名", example = "张三")
    private String realName;

    /**
     * 头像地址
     */
    @Schema(description = "头像地址", example = "http://example.com/avatar.jpg")
    private String avatar;

    /**
     * 性别(0-未知，1-男，2-女)
     */
    @Schema(description = "性别(0-未知，1-男，2-女)", example = "1")
    private Integer gender;

    /**
     * 手机号
     */
    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    /**
     * 邮箱
     */
    @Schema(description = "邮箱", example = "test@example.com")
    private String email;

    /**
     * 所属组织ID
     */
    @Schema(description = "所属组织ID", example = "1")
    private Long orgId;

    /**
     * 职位ID
     */
    @Schema(description = "职位ID", example = "1")
    private Long positionId;

    /**
     * 直属上级ID
     */
    @Schema(description = "直属上级ID", example = "1")
    private Long superiorId;

    /**
     * 入职日期
     */
    @Schema(description = "入职日期", example = "2024-01-01")
    private String entryDate;

    /**
     * 工作状态(0-离职，1-在职，2-休假)
     */
    @Schema(description = "工作状态(0-离职，1-在职，2-休假)", example = "1")
    private Integer workStatus;

    /**
     * 账户状态(0-禁用，1-启用)
     */
    @Schema(description = "账户状态(0-禁用，1-启用)", example = "1")
    private Integer status;

    /**
     * 身份证号
     */
    @Schema(description = "身份证号", example = "110101199001011234")
    private String idCard;
}