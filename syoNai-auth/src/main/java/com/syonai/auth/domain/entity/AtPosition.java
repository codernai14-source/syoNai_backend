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
 * 职位实体类
 *
 * @author lyq
 * @date 2025-10-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("at_position")
@Schema(description = "职位实体")
public class AtPosition extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 职位编码
     */
    @ExcelProperty("职位编码")
    @Schema(description = "职位编码")
    private String positionCode;

    /**
     * 职位名称
     */
    @ExcelProperty("职位名称")
    @Schema(description = "职位名称")
    private String positionName;

    /**
     * 职位级别
     */
    @ExcelProperty("职位级别")
    @Schema(description = "职位级别")
    private Integer positionLevel;

    /**
     * 所属组织ID
     */
    @Schema(description = "所属组织ID")
    private Long orgId;

    /**
     * 职位序列
     */
    @ExcelProperty("职位序列")
    @Schema(description = "职位序列")
    private Integer positionSequence;

    /**
     * 职位描述
     */
    @ExcelProperty("职位描述")
    @Schema(description = "职位描述")
    private String jobDescription;

    /**
     * 任职要求
     */
    @ExcelProperty("任职要求")
    @Schema(description = "任职要求")
    private String requirements;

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