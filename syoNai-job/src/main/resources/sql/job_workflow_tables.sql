-- 任务调度模块数据库表结构

-- 任务信息表
CREATE TABLE sys_job (
    job_id BIGINT AUTO_INCREMENT COMMENT '任务ID',
    job_name VARCHAR(64) NOT NULL COMMENT '任务名称',
    job_group VARCHAR(64) NOT NULL COMMENT '任务组',
    cron_expression VARCHAR(255) NOT NULL COMMENT 'cron表达式',
    invoke_target VARCHAR(500) NOT NULL COMMENT '调用目标字符串',
    args VARCHAR(500) DEFAULT NULL COMMENT '位置参数',
    job_order TINYINT DEFAULT 0 COMMENT '执行顺序',
    status CHAR(1) DEFAULT '0' COMMENT '状态（0正常 1暂停）',
    create_by VARCHAR(64) DEFAULT '' COMMENT '创建者',
    create_time DATETIME COMMENT '创建时间',
    update_by VARCHAR(64) DEFAULT '' COMMENT '更新者',
    update_time DATETIME COMMENT '更新时间',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注信息',
    PRIMARY KEY (job_id)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='定时任务调度表';

-- 任务调度日志表
CREATE TABLE sys_job_log (
    job_log_id BIGINT AUTO_INCREMENT COMMENT '任务日志ID',
    job_id BIGINT NOT NULL COMMENT '任务ID',
    job_name VARCHAR(64) NOT NULL COMMENT '任务名称',
    job_group VARCHAR(64) NOT NULL COMMENT '任务组',
    invoke_target VARCHAR(500) NOT NULL COMMENT '调用目标字符串',
    job_message VARCHAR(500) DEFAULT NULL COMMENT '日志信息',
    status CHAR(1) DEFAULT '0' COMMENT '执行状态（0正常 1失败）',
    exception_info VARCHAR(2000) DEFAULT '' COMMENT '异常信息',
    create_time DATETIME COMMENT '创建时间',
    PRIMARY KEY (job_log_id)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='定时任务调度日志表';

-- 工作流模块数据库表结构

-- 工作流定义表
CREATE TABLE workflow_definition (
    id BIGINT AUTO_INCREMENT COMMENT '流程定义ID',
    process_key VARCHAR(64) NOT NULL COMMENT '流程定义Key',
    process_name VARCHAR(255) NOT NULL COMMENT '流程名称',
    version INT NOT NULL DEFAULT 1 COMMENT '版本',
    category VARCHAR(64) DEFAULT NULL COMMENT '流程分类',
    form_key VARCHAR(255) DEFAULT NULL COMMENT '表单Key',
    description TEXT COMMENT '描述',
    is_latest TINYINT DEFAULT 1 COMMENT '是否最新版本',
    is_suspended TINYINT DEFAULT 0 COMMENT '是否挂起',
    tenant_id VARCHAR(64) DEFAULT '' COMMENT '租户ID',
    create_by VARCHAR(64) DEFAULT '' COMMENT '创建者',
    create_time DATETIME COMMENT '创建时间',
    update_by VARCHAR(64) DEFAULT '' COMMENT '更新者',
    update_time DATETIME COMMENT '更新时间',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id),
    UNIQUE KEY uk_process_key_version (process_key, version)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='工作流定义表';

-- 工作流实例表
CREATE TABLE workflow_instance (
    id BIGINT AUTO_INCREMENT COMMENT '流程实例ID',
    definition_id BIGINT NOT NULL COMMENT '流程定义ID',
    process_key VARCHAR(64) NOT NULL COMMENT '流程定义Key',
    process_name VARCHAR(255) NOT NULL COMMENT '流程名称',
    version INT NOT NULL COMMENT '版本',
    business_key VARCHAR(64) DEFAULT NULL COMMENT '业务Key',
    status VARCHAR(20) NOT NULL COMMENT '状态',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME DEFAULT NULL COMMENT '结束时间',
    duration BIGINT DEFAULT NULL COMMENT '持续时间(毫秒)',
    start_user_id VARCHAR(64) DEFAULT NULL COMMENT '发起人ID',
    start_user_name VARCHAR(100) DEFAULT NULL COMMENT '发起人名称',
    tenant_id VARCHAR(64) DEFAULT '' COMMENT '租户ID',
    create_by VARCHAR(64) DEFAULT '' COMMENT '创建者',
    create_time DATETIME COMMENT '创建时间',
    update_by VARCHAR(64) DEFAULT '' COMMENT '更新者',
    update_time DATETIME COMMENT '更新时间',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id),
    KEY idx_definition_id (definition_id),
    KEY idx_business_key (business_key),
    KEY idx_status (status)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='工作流实例表';

-- 工作流任务表
CREATE TABLE workflow_task (
    id BIGINT AUTO_INCREMENT COMMENT '任务ID',
    instance_id BIGINT NOT NULL COMMENT '流程实例ID',
    definition_id BIGINT NOT NULL COMMENT '流程定义ID',
    task_key VARCHAR(64) NOT NULL COMMENT '任务Key',
    task_name VARCHAR(255) NOT NULL COMMENT '任务名称',
    task_type VARCHAR(64) NOT NULL COMMENT '任务类型',
    assignee VARCHAR(64) DEFAULT NULL COMMENT '处理人',
    candidate_users TEXT COMMENT '候选用户',
    candidate_groups TEXT COMMENT '候选组',
    priority INT DEFAULT 50 COMMENT '优先级',
    due_date DATETIME DEFAULT NULL COMMENT '截止时间',
    status VARCHAR(20) NOT NULL COMMENT '状态',
    create_time DATETIME NOT NULL COMMENT '创建时间',
    claim_time DATETIME DEFAULT NULL COMMENT '认领时间',
    start_time DATETIME DEFAULT NULL COMMENT '开始时间',
    end_time DATETIME DEFAULT NULL COMMENT '结束时间',
    duration BIGINT DEFAULT NULL COMMENT '持续时间(毫秒)',
    tenant_id VARCHAR(64) DEFAULT '' COMMENT '租户ID',
    create_by VARCHAR(64) DEFAULT '' COMMENT '创建者',
    update_by VARCHAR(64) DEFAULT '' COMMENT '更新者',
    update_time DATETIME COMMENT '更新时间',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id),
    KEY idx_instance_id (instance_id),
    KEY idx_definition_id (definition_id),
    KEY idx_assignee (assignee),
    KEY idx_status (status)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='工作流任务表';