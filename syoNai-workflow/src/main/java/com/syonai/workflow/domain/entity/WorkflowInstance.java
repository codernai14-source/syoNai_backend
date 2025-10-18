package com.syonai.workflow.domain.entity;

import com.syonai.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

/**
 * 工作流实例对象
 *
 * @author syoNai
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WorkflowInstance extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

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
     * 流程定义版本
     */
    private Integer definitionVersion;

    /**
     * 流程发起人
     */
    private String startUserId;

    /**
     * 流程发起人姓名
     */
    private String startUserName;

    /**
     * 流程开始时间
     */
    private Date startTime;

    /**
     * 流程结束时间
     */
    private Date endTime;

    /**
     * 流程持续时间（毫秒）
     */
    private Long durationInMillis;

    /**
     * 流程状态（running:运行中,completed:已完成,suspended:已挂起）
     */
    private String status;

    /**
     * 业务ID
     */
    private String businessKey;

    /**
     * 流程变量
     */
    private Map<String, Object> variables;

    /**
     * 删除原因
     */
    private String deleteReason;
}