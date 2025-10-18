package com.syonai.auth.domain.param.tenant;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 修改租户信息参数对象
 * 用于接收前端传递的修改租户信息参数
 *
 * @author syoNai
 * @since 2025-10-17
 */
@Data
@Schema(description = "修改租户信息参数对象")
public class UpdateTenantParam implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @NotNull(message = "ID不能为空")
    @Schema(description = "主键ID", example = "1")
    private Long id;

    /**
     * 租户编码
     */
    @NotBlank(message = "租户编码不能为空")
    @Schema(description = "租户编码", example = "demo_company")
    private String tenantCode;

    /**
     * 租户名称
     */
    @NotBlank(message = "租户名称不能为空")
    @Schema(description = "租户名称", example = "示例企业")
    private String tenantName;

    /**
     * 联系人姓名
     */
    @Schema(description = "联系人姓名", example = "张三")
    private String contactName;

    /**
     * 联系电话
     */
    @Schema(description = "联系电话", example = "13800138000")
    private String contactPhone;

    /**
     * 联系邮箱
     */
    @Schema(description = "联系邮箱", example = "contact@example.com")
    private String contactEmail;

    /**
     * 域名
     */
    @Schema(description = "域名", example = "demo.example.com")
    private String domain;

    /**
     * 状态(0-禁用，1-启用)
     */
    @NotNull(message = "状态不能为空")
    @Schema(description = "状态(0-禁用，1-启用)", example = "1")
    private Integer status;

    /**
     * 过期时间
     */
    @Schema(description = "过期时间", example = "2025-12-31 23:59:59")
    private String expireTime;

    /**
     * 最大用户数
     */
    @Schema(description = "最大用户数", example = "100")
    private Integer maxUsers;

    /**
     * 最大存储空间(字节)
     */
    @Schema(description = "最大存储空间(字节)", example = "1073741824")
    private Long maxStorage;

    /**
     * 已使用存储空间(字节)
     */
    @Schema(description = "已使用存储空间(字节)", example = "536870912")
    private Long usedStorage;

    /**
     * 备注
     */
    @Schema(description = "备注", example = "示例企业租户")
    private String remark;
}