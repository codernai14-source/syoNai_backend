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
 * 权限实体类
 *
 * @author lyq
 * @date 2025-10-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("at_permission")
@Schema(description = "权限实体")
public class AtPermission extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 父权限ID
     */
    @Schema(description = "父权限ID")
    private Long parentId;

    /**
     * 权限编码
     */
    @ExcelProperty("权限编码")
    @Schema(description = "权限编码")
    private String permissionCode;

    /**
     * 权限名称
     */
    @ExcelProperty("权限名称")
    @Schema(description = "权限名称")
    private String permissionName;

    /**
     * 权限类型(0-目录，1-菜单，2-按钮)
     */
    @ExcelProperty("权限类型")
    @Schema(description = "权限类型(0-目录，1-菜单，2-按钮)")
    private Integer permissionType;

    /**
     * 路由地址
     */
    @ExcelProperty("路由地址")
    @Schema(description = "路由地址")
    private String path;

    /**
     * 组件路径
     */
    @ExcelProperty("组件路径")
    @Schema(description = "组件路径")
    private String component;

    /**
     * 权限标识
     */
    @ExcelProperty("权限标识")
    @Schema(description = "权限标识")
    private String perms;

    /**
     * 菜单图标
     */
    @ExcelProperty("菜单图标")
    @Schema(description = "菜单图标")
    private String icon;

    /**
     * 显示顺序
     */
    @ExcelProperty("显示顺序")
    @Schema(description = "显示顺序")
    private Integer sort;

    /**
     * 是否显示(0-隐藏，1-显示)
     */
    @ExcelProperty("是否显示")
    @Schema(description = "是否显示(0-隐藏，1-显示)")
    private Integer visible;

    /**
     * 状态(0-禁用，1-启用)
     */
    @ExcelProperty("状态")
    @Schema(description = "状态(0-禁用，1-启用)")
    private Integer status;

    /**
     * 是否外链(0-否，1-是)
     */
    @ExcelProperty("是否外链")
    @Schema(description = "是否外链(0-否，1-是)")
    private Integer isFrame;

    /**
     * 是否缓存(0-否，1-是)
     */
    @ExcelProperty("是否缓存")
    @Schema(description = "是否缓存(0-否，1-是)")
    private Integer isCache;
}