package com.syonai.auth.domain.param.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户查询参数
 *
 * @author syoNai
 * @date 2025-10-16
 */
@Data
@Schema(description = "用户查询参数")
public class UserQueryParam {

    /**
     * 用户ID
     */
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
     * 页码
     */
    @Schema(description = "页码", example = "1")
    private Integer pageNum = 1;

    /**
     * 每页大小
     */
    @Schema(description = "每页大小", example = "10")
    private Integer pageSize = 10;

    /**
     * 排序字段
     */
    @Schema(description = "排序字段", example = "createTime")
    private String orderBy;

    /**
     * 排序方式(asc/desc)
     */
    @Schema(description = "排序方式(asc/desc)", example = "desc")
    private String orderDirection = "desc";
}