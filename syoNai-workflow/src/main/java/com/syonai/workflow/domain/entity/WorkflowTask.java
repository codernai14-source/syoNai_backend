package com.syonai.workflow.domain.entity;

import com.syonai.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

/**
 * 工作流任务对象
 *
 * @author syoNai
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WorkflowTask extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 任务ID
     */
    private String taskId;

    /**
     * 流程实例ID
     */
    private String instanceId;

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
     * 任务名称
     */
    private String taskName;

    /**
     * 任务Key
     */
    private String taskKey;

    /**
     * 任务处理人
     */
    private String assignee;

    /**
     * 任务处理人姓名
     */
    private String assigneeName;

    /**
     * 候选人
     */
    private String[] candidateUsers;

    /**
     * 候选组
     */
    private String[] candidateGroups;

    /**
     * 任务到期时间
     */
    private Date dueDate;

    /**
     * 任务完成时间
     */
    private Date completionTime;

    /**
     * 任务持续时间（毫秒）
     */
    private Long durationInMillis;

    /**
     * 任务状态（active:活动,completed:已完成,suspended:已挂起）
     */
    private String status;

    /**
     * 任务优先级
     */
    private Integer priority;

    /**
     * 任务描述
     */
    private String description;

    /**
     * 任务变量
     */
    private Map<String, Object> variables;

    /**
     * 业务ID
     */
    private String businessKey;

    /**
     * 表单Key
     */
    private String formKey;

    /**
     * 任务类型（userTask:用户任务,serviceTask:服务任务）
     */
    private String taskType;
}