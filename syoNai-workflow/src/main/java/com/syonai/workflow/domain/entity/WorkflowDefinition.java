package com.syonai.workflow.domain.entity;

import com.syonai.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 工作流定义对象
 *
 * @author syoNai
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WorkflowDefinition extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 流程定义ID
     */
    private String definitionId;

    /**
     * 流程定义Key
     */
    private String definitionKey;

    /**
     * 流程定义名称
     */
    private String definitionName;

    /**
     * 流程定义版本
     */
    private Integer version;

    /**
     * 流程部署ID
     */
    private String deploymentId;

    /**
     * 流程资源名称
     */
    private String resourceName;

    /**
     * 流程图资源名称
     */
    private String diagramResourceName;

    /**
     * 流程描述
     */
    private String description;

    /**
     * 流程分类
     */
    private String category;

    /**
     * 是否最新版本
     */
    private Boolean latestVersion;

    /**
     * 是否挂起
     */
    private Boolean suspended;

    /**
     * 部署时间
     */
    private Date deploymentTime;

    /**
     * 发起人
     */
    private String startUserId;

    /**
     * 流程历史版本列表
     */
    private List<WorkflowDefinition> historyVersions;

    /**
     * 流程XML内容
     */
    private String xmlContent;

    /**
     * 流程图内容（Base64编码）
     */
    private String diagramContent;
}