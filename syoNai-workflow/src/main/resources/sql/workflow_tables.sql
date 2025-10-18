-- 工作流模块数据库表结构
-- 数据库名称: syonai_workflow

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
    UNIQUE KEY uk_process_key_version (process_key, version),
    KEY idx_process_key (process_key),
    KEY idx_category (category),
    KEY idx_is_latest (is_latest)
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
    KEY idx_status (status),
    KEY idx_start_time (start_time),
    KEY idx_start_user_id (start_user_id)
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
    KEY idx_status (status),
    KEY idx_create_time (create_time),
    KEY idx_task_key (task_key)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='工作流任务表';

-- 工作流节点表
CREATE TABLE workflow_node (
    id BIGINT AUTO_INCREMENT COMMENT '节点ID',
    definition_id BIGINT NOT NULL COMMENT '流程定义ID',
    node_key VARCHAR(64) NOT NULL COMMENT '节点Key',
    node_name VARCHAR(255) NOT NULL COMMENT '节点名称',
    node_type VARCHAR(64) NOT NULL COMMENT '节点类型',
    position_x INT DEFAULT 0 COMMENT 'X坐标',
    position_y INT DEFAULT 0 COMMENT 'Y坐标',
    properties TEXT COMMENT '节点属性',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_definition_id (definition_id),
    KEY idx_node_key (node_key)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='工作流节点表';

-- 工作流连线表
CREATE TABLE workflow_edge (
    id BIGINT AUTO_INCREMENT COMMENT '连线ID',
    definition_id BIGINT NOT NULL COMMENT '流程定义ID',
    source_node_key VARCHAR(64) NOT NULL COMMENT '源节点Key',
    target_node_key VARCHAR(64) NOT NULL COMMENT '目标节点Key',
    condition_expression TEXT COMMENT '条件表达式',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_definition_id (definition_id),
    KEY idx_source_node (source_node_key),
    KEY idx_target_node (target_node_key)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='工作流连线表';

-- 工作流历史表
CREATE TABLE workflow_history (
    id BIGINT AUTO_INCREMENT COMMENT '历史ID',
    instance_id BIGINT NOT NULL COMMENT '流程实例ID',
    task_id BIGINT DEFAULT NULL COMMENT '任务ID',
    node_key VARCHAR(64) DEFAULT NULL COMMENT '节点Key',
    node_name VARCHAR(255) DEFAULT NULL COMMENT '节点名称',
    action VARCHAR(64) NOT NULL COMMENT '操作类型',
    action_user_id VARCHAR(64) DEFAULT NULL COMMENT '操作人ID',
    action_user_name VARCHAR(100) DEFAULT NULL COMMENT '操作人名称',
    action_time DATETIME NOT NULL COMMENT '操作时间',
    comment TEXT COMMENT '意见',
    create_time DATETIME COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_instance_id (instance_id),
    KEY idx_task_id (task_id),
    KEY idx_action_time (action_time)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='工作流历史表';

-- 初始化数据
INSERT INTO workflow_definition VALUES(1, 'leave_process', '请假流程', 1, 'OA', 'leave_form', '员工请假审批流程', 1, 0, '', 'admin', NOW(), '', NULL, '');
INSERT INTO workflow_definition VALUES(2, 'expense_process', '报销流程', 1, 'OA', 'expense_form', '费用报销审批流程', 1, 0, '', 'admin', NOW(), '', NULL, '');