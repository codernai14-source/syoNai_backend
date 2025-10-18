package com.syonai.auth.domain.param.tenant;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 租户信息查询参数对象
 * 用于接收前端传递的租户信息查询参数
 *
 * @author syoNai
 * @since 2025-10-17
 */
@Data
@Schema(description = "租户信息查询参数对象")
public class TenantQueryParam implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 租户编码
     */
    @Schema(description = "租户编码", example = "demo_company")
    private String tenantCode;

    /**
     * 租户名称
     */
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
    @Schema(description = "状态(0-禁用，1-启用)", example = "1")
    private Integer status;

    /**
     * 开始时间
     */
    @Schema(description = "开始时间", example = "2025-01-01 00:00:00")
    private String beginTime;

    /**
     * 结束时间
     */
    @Schema(description = "结束时间", example = "2025-12-31 23:59:59")
    private String endTime;
}