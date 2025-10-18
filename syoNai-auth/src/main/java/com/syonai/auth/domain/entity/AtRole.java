package com.syonai.auth.domain.entity;

import cn.idev.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.syonai.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色实体类
 *
 * @author lyq
 * @date 2025-10-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("at_role")
@Schema(description = "角色实体")
public class AtRole extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 角色编码
     */
    @ExcelProperty("角色编码")
    @Schema(description = "角色编码")
    private String roleCode;

    /**
     * 角色名称
     */
    @ExcelProperty("角色名称")
    @Schema(description = "角色名称")
    private String roleName;

    /**
     * 角色类型(0-系统角色，1-业务角色)
     */
    @ExcelProperty("角色类型")
    @Schema(description = "角色类型(0-系统角色，1-业务角色)")
    private Integer roleType;

    /**
     * 数据权限(0-全部，1-自定义，2-本部门，3-本部门及以下，4-仅本人)
     */
    @ExcelProperty("数据权限")
    @Schema(description = "数据权限(0-全部，1-自定义，2-本部门，3-本部门及以下，4-仅本人)")
    private Integer dataScope;

    /**
     * 显示顺序
     */
    @ExcelProperty("显示顺序")
    @Schema(description = "显示顺序")
    private Integer sort;

    /**
     * 状态(0-禁用，1-启用)
     */
    @ExcelProperty("状态")
    @Schema(description = "状态(0-禁用，1-启用)")
    private Integer status;
}