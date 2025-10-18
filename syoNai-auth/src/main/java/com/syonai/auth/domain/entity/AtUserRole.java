package com.syonai.auth.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.syonai.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户角色关联实体类
 *
 * @author lyq
 * @date 2025-10-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("at_user_role")
@Schema(description = "用户角色关联实体")
public class AtUserRole extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Long userId;

    /**
     * 角色ID
     */
    @Schema(description = "角色ID")
    private Long roleId;

    /**
     * 角色来源(1-直接分配，2-组织继承，3-职位继承)
     */
    @Schema(description = "角色来源(1-直接分配，2-组织继承，3-职位继承)")
    private Integer roleSource;

    /**
     * 来源ID(组织ID或职位ID)
     */
    @Schema(description = "来源ID(组织ID或职位ID)")
    private Long sourceId;
}