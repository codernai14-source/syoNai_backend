package com.syonai.auth.domain.param.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;



/**
 * 用户导出参数
 *
 * @author syoNai
 * @date 2025-10-16
 */
@Data
@Schema(description = "用户导出参数")
public class UserExportParam {

    /**
     * 用户ID列表，为空时导出所有用户
     */
    @Schema(description = "用户ID列表", example = "[1, 2, 3]")
    private Long[] userIds;

    /**
     * 组织ID，按组织导出用户
     */
    @Schema(description = "组织ID", example = "1")
    private Long orgId;

    /**
     * 职位ID，按职位导出用户
     */
    @Schema(description = "职位ID", example = "1")
    private Long positionId;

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
     * 导出字段，为空时导出所有字段
     */
    @Schema(description = "导出字段", example = "[\"username\", \"nickname\", \"realName\"]")
    private String[] fields;

    /**
     * 导出格式(0-Excel，1-CSV)
     */
    @Schema(description = "导出格式(0-Excel，1-CSV)", example = "0")
    private Integer exportFormat;
}