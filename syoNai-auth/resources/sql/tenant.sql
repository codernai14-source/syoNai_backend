-- ----------------------------
-- 租户信息表
-- ----------------------------
DROP TABLE IF EXISTS `at_tenant`;
CREATE TABLE `at_tenant` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `tenant_code` varchar(50) NOT NULL COMMENT '租户编码，唯一标识',
  `tenant_name` varchar(100) NOT NULL COMMENT '租户名称',
  `contact_name` varchar(50) DEFAULT NULL COMMENT '联系人姓名',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系人电话',
  `contact_email` varchar(100) DEFAULT NULL COMMENT '联系人邮箱',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态（0-禁用，1-启用）',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间，为空表示永不过期',
  `del_flag` tinyint NOT NULL DEFAULT '0' COMMENT '删除标志（0-正常，1-删除）',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_code` (`tenant_code`),
  KEY `idx_tenant_name` (`tenant_name`),
  KEY `idx_status` (`status`),
  KEY `idx_del_flag` (`del_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='租户信息表';

-- ----------------------------
-- 租户信息表初始化数据
-- ----------------------------
INSERT INTO `at_tenant` (`tenant_code`, `tenant_name`, `contact_name`, `contact_phone`, `contact_email`, `status`, `expire_time`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
('default', '默认租户', '系统管理员', '13800138000', 'admin@example.com', 1, NULL, '系统默认租户，所有未指定租户的数据都属于此租户', 'admin', NOW(), 'admin', NOW()),
('test', '测试租户', '测试管理员', '13800138001', 'test@example.com', 1, '2025-12-31 23:59:59', '用于测试的租户', 'admin', NOW(), 'admin', NOW()),
('demo', '演示租户', '演示管理员', '13800138002', 'demo@example.com', 1, NULL, '用于演示的租户', 'admin', NOW(), 'admin', NOW());