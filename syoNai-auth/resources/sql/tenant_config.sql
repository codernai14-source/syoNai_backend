-- ----------------------------
-- 租户配置表
-- ----------------------------
DROP TABLE IF EXISTS `at_tenant_config`;
CREATE TABLE `at_tenant_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `config_type` varchar(20) NOT NULL COMMENT '配置类型（TABLE-表，MAPPER-方法，SERVICE-服务）',
  `config_value` varchar(500) NOT NULL COMMENT '配置值（表名、方法全限定名等）',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态（0-禁用，1-启用）',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_config` (`config_type`,`config_value`),
  KEY `idx_config_type` (`config_type`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='租户配置表';

-- ----------------------------
-- 租户配置表初始化数据
-- ----------------------------
INSERT INTO `at_tenant_config` (`config_type`, `config_value`, `status`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
('TABLE', 'at_tenant_config', 1, '租户配置表本身不需要租户隔离', 'admin', NOW(), 'admin', NOW()),
('TABLE', 'sys_user', 1, '系统用户表不需要租户隔离', 'admin', NOW(), 'admin', NOW()),
('TABLE', 'sys_role', 1, '系统角色表不需要租户隔离', 'admin', NOW(), 'admin', NOW()),
('TABLE', 'sys_menu', 1, '系统菜单表不需要租户隔离', 'admin', NOW(), 'admin', NOW()),
('TABLE', 'sys_dept', 1, '系统部门表不需要租户隔离', 'admin', NOW(), 'admin', NOW()),
('TABLE', 'sys_dict_type', 1, '系统字典类型表不需要租户隔离', 'admin', NOW(), 'admin', NOW()),
('TABLE', 'sys_dict_data', 1, '系统字典数据表不需要租户隔离', 'admin', NOW(), 'admin', NOW()),
('TABLE', 'sys_config', 1, '系统参数配置表不需要租户隔离', 'admin', NOW(), 'admin', NOW()),
('TABLE', 'sys_job', 1, '定时任务调度表不需要租户隔离', 'admin', NOW(), 'admin', NOW()),
('TABLE', 'sys_job_log', 1, '定时任务调度日志表不需要租户隔离', 'admin', NOW(), 'admin', NOW()),
('TABLE', 'sys_oper_log', 1, '操作日志记录不需要租户隔离', 'admin', NOW(), 'admin', NOW()),
('TABLE', 'sys_logininfor', 1, '系统访问记录不需要租户隔离', 'admin', NOW(), 'admin', NOW()),
('TABLE', 'sys_online_user', 1, '在线用户记录不需要租户隔离', 'admin', NOW(), 'admin', NOW()),
('MAPPER', 'com.syonai.auth.mapper.AtUserMapper.checkUserNameUnique', 1, '用户名校验方法不需要租户隔离', 'admin', NOW(), 'admin', NOW()),
('MAPPER', 'com.syonai.auth.mapper.AtUserMapper.checkEmailUnique', 1, '邮箱校验方法不需要租户隔离', 'admin', NOW(), 'admin', NOW()),
('MAPPER', 'com.syonai.auth.mapper.AtUserMapper.checkPhoneUnique', 1, '手机号校验方法不需要租户隔离', 'admin', NOW(), 'admin', NOW()),
('SERVICE', 'com.syonai.auth.service.IAtUserService.checkUserNameUnique', 1, '用户名校验服务不需要租户隔离', 'admin', NOW(), 'admin', NOW'),
('SERVICE', 'com.syonai.auth.service.IAtUserService.checkEmailUnique', 1, '邮箱校验服务不需要租户隔离', 'admin', NOW(), 'admin', NOW'),
('SERVICE', 'com.syonai.auth.service.IAtUserService.checkPhoneUnique', 1, '手机号校验服务不需要租户隔离', 'admin', NOW(), 'admin', NOW');