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
 * 组织架构实体类
 *
 * @author lyq
 * @date 2025-10-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("at_organization")
@Schema(description = "组织架构实体")
public class AtOrganization extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 父组织ID
     */
    @Schema(description = "父组织ID")
    private Long parentId;

    /**
     * 组织编码
     */
    @ExcelProperty("组织编码")
    @Schema(description = "组织编码")
    private String orgCode;

    /**
     * 组织名称
     */
    @ExcelProperty("组织名称")
    @Schema(description = "组织名称")
    private String orgName;

    /**
     * 组织类型(1-公司，2-组织，3-部门，4-小组)
     */
    @ExcelProperty("组织类型")
    @Schema(description = "组织类型(1-公司，2-组织，3-部门，4-小组)")
    private Integer orgType;

    /**
     * 组织层级
     */
    @ExcelProperty("组织层级")
    @Schema(description = "组织层级")
    private Integer orgLevel;

    /**
     * 组织路径(如:1/2/3)
     */
    @ExcelProperty("组织路径")
    @Schema(description = "组织路径(如:1/2/3)")
    private String orgPath;

    /**
     * 负责人ID
     */
    @Schema(description = "负责人ID")
    private Long leaderId;

    /**
     * 负责人姓名
     */
    @ExcelProperty("负责人姓名")
    @Schema(description = "负责人姓名")
    private String leaderName;

    /**
     * 联系电话
     */
    @ExcelProperty("联系电话")
    @Schema(description = "联系电话")
    private String phone;

    /**
     * 邮箱
     */
    @ExcelProperty("邮箱")
    @Schema(description = "邮箱")
    private String email;

    /**
     * 地址
     */
    @ExcelProperty("地址")
    @Schema(description = "地址")
    private String address;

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