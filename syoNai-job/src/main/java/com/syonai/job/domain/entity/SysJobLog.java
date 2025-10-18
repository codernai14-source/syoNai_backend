package com.syonai.job.domain.entity;

import com.syonai.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 定时任务调度日志对象
 *
 * @author syoNai
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysJobLog extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 任务日志ID
     */
    private Long jobLogId;

    /**
     * 任务ID
     */
    private Long jobId;

    /**
     * 任务名称
     */
    private String jobName;

    /**
     * 任务组名
     */
    private String jobGroup;

    /**
     * 调用目标字符串
     */
    private String invokeTarget;

    /**
     * 日志信息
     */
    private String jobMessage;

    /**
     * 执行状态（0正常 1失败）
     */
    private String status;

    /**
     * 异常信息
     */
    private String exceptionInfo;

}