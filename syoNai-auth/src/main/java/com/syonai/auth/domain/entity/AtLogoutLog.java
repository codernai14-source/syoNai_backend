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
 * 登出日志实体类
 *
 * @author lyq
 * @date 2025-10-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("at_logout_log")
@Schema(description = "登出日志实体")
public class AtLogoutLog extends BaseEntity {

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
     * 登录会话ID
     */
    @Schema(description = "登录会话ID")
    private String loginId;

    /**
     * 登出类型(0-主动登出，1-超时登出，2-强制登出)
     */
    @ExcelProperty("登出类型")
    @Schema(description = "登出类型(0-主动登出，1-超时登出，2-强制登出)")
    private Integer logoutType;

    /**
     * 登出IP
     */
    @ExcelProperty("登出IP")
    @Schema(description = "登出IP")
    private String logoutIp;

    /**
     * 登出地点
     */
    @ExcelProperty("登出地点")
    @Schema(description = "登出地点")
    private String logoutLocation;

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
     * 登录时间
     */
    @ExcelProperty("登录时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "登录时间")
    private LocalDateTime loginTime;

    /**
     * 登出时间
     */
    @ExcelProperty("登出时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "登出时间")
    private LocalDateTime logoutTime;

    /**
     * 在线时长(秒)
     */
    @ExcelProperty("在线时长(秒)")
    @Schema(description = "在线时长(秒)")
    private Long onlineDuration;
}