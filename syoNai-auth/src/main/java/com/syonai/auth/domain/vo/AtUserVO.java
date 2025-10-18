package com.syonai.auth.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户视图对象
 *
 * @author syoNai
 * @date 2025-10-16
 */
@Data
@Accessors(chain = true)
@Schema(description = "用户视图对象")
public class AtUserVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "性别(0-未知，1-男，2-女)")
    private Integer gender;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "组织ID")
    private Long orgId;

    @Schema(description = "组织名称")
    private String orgName;

    @Schema(description = "职位ID")
    private Long positionId;

    @Schema(description = "职位名称")
    private String positionName;

    @Schema(description = "工作状态(0-离职，1-在职)")
    private Integer workStatus;

    @Schema(description = "入职日期")
    private LocalDate entryDate;

    @Schema(description = "状态(0-禁用，1-启用)")
    private Integer status;

    @Schema(description = "最后登录IP")
    private String lastLoginIp;

    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;

    @Schema(description = "密码更新时间")
    private LocalDateTime pwdUpdateTime;

    @Schema(description = "密码过期时间")
    private LocalDateTime pwdExpireTime;

    @Schema(description = "账户锁定时间")
    private LocalDateTime accountLockTime;

    @Schema(description = "登录失败次数")
    private Integer loginFailCount;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}