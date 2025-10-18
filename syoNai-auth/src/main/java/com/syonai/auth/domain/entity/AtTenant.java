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
 * 租户实体类
 *
 * @author lyq
 * @date 2025-10-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("at_tenant")
@Schema(description = "租户实体")
public class AtTenant extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 租户编码
     */
    @ExcelProperty("租户编码")
    @Schema(description = "租户编码")
    private String tenantCode;

    /**
     * 租户名称
     */
    @ExcelProperty("租户名称")
    @Schema(description = "租户名称")
    private String tenantName;

    /**
     * 联系人姓名
     */
    @ExcelProperty("联系人姓名")
    @Schema(description = "联系人姓名")
    private String contactName;

    /**
     * 联系电话
     */
    @ExcelProperty("联系电话")
    @Schema(description = "联系电话")
    private String contactPhone;

    /**
     * 联系邮箱
     */
    @ExcelProperty("联系邮箱")
    @Schema(description = "联系邮箱")
    private String contactEmail;

    /**
     * 域名
     */
    @ExcelProperty("域名")
    @Schema(description = "域名")
    private String domain;

    /**
     * 状态(0-禁用，1-启用)
     */
    @ExcelProperty("状态")
    @Schema(description = "状态(0-禁用，1-启用)")
    private Integer status;

    /**
     * 过期时间
     */
    @ExcelProperty("过期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "过期时间")
    private LocalDateTime expireTime;

    /**
     * 最大用户数
     */
    @ExcelProperty("最大用户数")
    @Schema(description = "最大用户数")
    private Integer maxUsers;

    /**
     * 最大存储空间(字节)
     */
    @ExcelProperty("最大存储空间")
    @Schema(description = "最大存储空间(字节)")
    private Long maxStorage;

    /**
     * 已使用存储空间(字节)
     */
    @ExcelProperty("已使用存储空间")
    @Schema(description = "已使用存储空间(字节)")
    private Long usedStorage;
}