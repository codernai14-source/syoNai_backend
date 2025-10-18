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

import java.time.LocalDateTime;

/**
 * 登录日志实体类
 *
 * @author lyq
 * @date 2025-10-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("at_login_log")
@Schema(description = "登录日志实体")
public class AtLoginLog extends BaseEntity {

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
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Long userId;

    /**
     * 登录类型(0-账号密码，1-手机验证码，2-第三方)
     */
    @ExcelProperty("登录类型")
    @Schema(description = "登录类型(0-账号密码，1-手机验证码，2-第三方)")
    private Integer loginType;

    /**
     * 登录IP
     */
    @ExcelProperty("登录IP")
    @Schema(description = "登录IP")
    private String loginIp;

    /**
     * 登录地点
     */
    @ExcelProperty("登录地点")
    @Schema(description = "登录地点")
    private String loginLocation;

    /**
     * 浏览器类型
     */
    @ExcelProperty("浏览器类型")
    @Schema(description = "浏览器类型")
    private String browser;

    /**
     * 操作系统
     */
    @ExcelProperty("操作系统")
    @Schema(description = "操作系统")
    private String os;

    /**
     * 设备类型
     */
    @ExcelProperty("设备类型")
    @Schema(description = "设备类型")
    private String device;

    /**
     * 登录状态(0-失败，1-成功)
     */
    @ExcelProperty("登录状态")
    @Schema(description = "登录状态(0-失败，1-成功)")
    private Integer status;

    /**
     * 提示消息
     */
    @ExcelProperty("提示消息")
    @Schema(description = "提示消息")
    private String msg;

    /**
     * 登录时间
     */
    @ExcelProperty("登录时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "登录时间")
    private LocalDateTime loginTime;
}