-- 任务调度模块数据库表结构
-- 数据库名称: syonai_job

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
    PRIMARY KEY (job_id),
    KEY idx_job_group (job_group),
    KEY idx_status (status)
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
    PRIMARY KEY (job_log_id),
    KEY idx_job_id (job_id),
    KEY idx_create_time (create_time),
    KEY idx_status (status)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='定时任务调度日志表';

-- 初始化数据
INSERT INTO sys_job VALUES(1, '系统默认（无参）', 'DEFAULT', '0/10 * * * * ?', 'ryTask.ryNoParams', NULL, 1, '0', 'admin', NOW(), '', NULL, '');
INSERT INTO sys_job VALUES(2, '系统默认（有参）', 'DEFAULT', '0/15 * * * * ?', 'ryTask.ryParams(\'ry\')', NULL, 1, '0', 'admin', NOW(), '', NULL, '');
INSERT INTO sys_job VALUES(3, '系统默认（多参）', 'DEFAULT', '0/20 * * * * ?', 'ryTask.ryMultipleParams(\'ry\', true, 2000L, 316.50D)', NULL, 1, '1', 'admin', NOW(), '', NULL, '');