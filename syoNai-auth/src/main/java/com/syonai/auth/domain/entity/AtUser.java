package com.syonai.auth.domain.entity;

import cn.idev.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.syonai.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户实体类
 *
 * @author lyq
 * @date 2025-10-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("at_user")
@Schema(description = "用户实体")
public class AtUser extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 用户名
     */
    @ExcelProperty("用户名")
    @Schema(description = "用户名")
    private String username;

    /**
     * 密码
     */
    @Schema(description = "密码")
    private String password;

    /**
     * 密码盐
     */
    @Schema(description = "密码盐")
    private String salt;

    /**
     * 昵称
     */
    @ExcelProperty("昵称")
    @Schema(description = "昵称")
    private String nickname;

    /**
     * 真实姓名
     */
    @ExcelProperty("真实姓名")
    @Schema(description = "真实姓名")
    private String realName;

    /**
     * 头像地址
     */
    @ExcelProperty("头像地址")
    @Schema(description = "头像地址")
    private String avatar;

    /**
     * 性别(0-未知，1-男，2-女)
     */
    @ExcelProperty("性别")
    @Schema(description = "性别(0-未知，1-男，2-女)")
    private Integer gender;

    /**
     * 手机号
     */
    @ExcelProperty("手机号")
    @Schema(description = "手机号")
    private String phone;

    /**
     * 邮箱
     */
    @ExcelProperty("邮箱")
    @Schema(description = "邮箱")
    private String email;

    /**
     * 所属组织ID
     */
    @Schema(description = "所属组织ID")
    private Long orgId;

    /**
     * 职位ID
     */
    @Schema(description = "职位ID")
    private Long positionId;

    /**
     * 直属上级ID
     */
    @Schema(description = "直属上级ID")
    private Long superiorId;

    /**
     * 入职日期
     */
    @ExcelProperty("入职日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "入职日期")
    private LocalDate entryDate;

    /**
     * 工作状态(0-离职，1-在职，2-休假)
     */
    @ExcelProperty("工作状态")
    @Schema(description = "工作状态(0-离职，1-在职，2-休假)")
    private Integer workStatus;

    /**
     * 账户状态(0-禁用，1-启用)
     */
    @ExcelProperty("账户状态")
    @Schema(description = "账户状态(0-禁用，1-启用)")
    private Integer status;

    /**
     * 最后登录IP
     */
    @Schema(description = "最后登录IP")
    private String lastLoginIp;

    /**
     * 最后登录时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;

    /**
     * 密码更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "密码更新时间")
    private LocalDateTime pwdUpdateTime;

    /**
     * 密码过期时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "密码过期时间")
    private LocalDateTime pwdExpireTime;

    /**
     * 登录失败次数
     */
    @Schema(description = "登录失败次数")
    private Integer loginFailCount;

    /**
     * 账户锁定时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "账户锁定时间")
    private LocalDateTime accountLockTime;
}