-- =============================================
-- Auth模块数据库表结构
-- =============================================

-- 使用已存在的数据库
USE `syoNai_admin`;

-- =============================================
-- 租户管理表 (at_tenant)
-- =============================================
CREATE TABLE `at_tenant` (
  `id` bigint NOT NULL COMMENT '主键ID',
  `tenant_code` varchar(32) NOT NULL COMMENT '租户编码',
  `tenant_name` varchar(128) NOT NULL COMMENT '租户名称',
  `contact_name` varchar(64) DEFAULT NULL COMMENT '联系人姓名',
  `contact_phone` varchar(32) DEFAULT NULL COMMENT '联系电话',
  `contact_email` varchar(128) DEFAULT NULL COMMENT '联系邮箱',
  `domain` varchar(128) DEFAULT NULL COMMENT '域名',
  `status` tinyint DEFAULT 1 COMMENT '状态(0-禁用，1-启用)',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  `max_users` int DEFAULT 0 COMMENT '最大用户数',
  `max_storage` bigint DEFAULT 0 COMMENT '最大存储空间(字节)',
  `used_storage` bigint DEFAULT 0 COMMENT '已使用存储空间(字节)',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `del_flag` tinyint DEFAULT 0 COMMENT '逻辑删除标志(0-正常，1-删除)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `create_by_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `update_by_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_code` (`tenant_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='租户表';

-- =============================================
-- 组织架构表 (at_organization)
-- =============================================
CREATE TABLE `at_organization` (
  `id` bigint NOT NULL COMMENT '主键ID',
  `parent_id` bigint DEFAULT 0 COMMENT '父组织ID',
  `org_code` varchar(64) NOT NULL COMMENT '组织编码',
  `org_name` varchar(128) NOT NULL COMMENT '组织名称',
  `org_type` tinyint NOT NULL COMMENT '组织类型(1-公司，2-组织，3-部门，4-小组)',
  `org_level` int DEFAULT 1 COMMENT '组织层级',
  `org_path` varchar(1024) DEFAULT NULL COMMENT '组织路径(如:1/2/3)',
  `leader_id` bigint DEFAULT NULL COMMENT '负责人ID',
  `leader_name` varchar(64) DEFAULT NULL COMMENT '负责人姓名',
  `phone` varchar(32) DEFAULT NULL COMMENT '联系电话',
  `email` varchar(128) DEFAULT NULL COMMENT '邮箱',
  `address` varchar(256) DEFAULT NULL COMMENT '地址',
  `sort` int DEFAULT 0 COMMENT '显示顺序',
  `status` tinyint DEFAULT 1 COMMENT '状态(0-禁用，1-启用)',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `del_flag` tinyint DEFAULT 0 COMMENT '逻辑删除标志(0-正常，1-删除)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `create_by_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `update_by_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_org_code` (`org_code`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='组织架构表';

-- =============================================
-- 职位表 (at_position)
-- =============================================
CREATE TABLE `at_position` (
  `id` bigint NOT NULL COMMENT '主键ID',
  `position_code` varchar(64) NOT NULL COMMENT '职位编码',
  `position_name` varchar(128) NOT NULL COMMENT '职位名称',
  `position_level` int DEFAULT 1 COMMENT '职位级别',
  `org_id` bigint DEFAULT NULL COMMENT '所属组织ID',
  `position_sequence` int DEFAULT 0 COMMENT '职位序列',
  `job_description` text COMMENT '职位描述',
  `requirements` text COMMENT '任职要求',
  `sort` int DEFAULT 0 COMMENT '显示顺序',
  `status` tinyint DEFAULT 1 COMMENT '状态(0-禁用，1-启用)',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `del_flag` tinyint DEFAULT 0 COMMENT '逻辑删除标志(0-正常，1-删除)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `create_by_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `update_by_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_position_code` (`position_code`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='职位表';

-- =============================================
-- 用户表 (at_user)
-- =============================================
CREATE TABLE `at_user` (
  `id` bigint NOT NULL COMMENT '主键ID',
  `username` varchar(64) NOT NULL COMMENT '用户名',
  `password` varchar(128) NOT NULL COMMENT '密码',
  `salt` varchar(32) DEFAULT NULL COMMENT '密码盐',
  `nickname` varchar(64) DEFAULT NULL COMMENT '昵称',
  `real_name` varchar(64) DEFAULT NULL COMMENT '真实姓名',
  `avatar` varchar(512) DEFAULT NULL COMMENT '头像地址',
  `gender` tinyint DEFAULT 0 COMMENT '性别(0-未知，1-男，2-女)',
  `phone` varchar(32) DEFAULT NULL COMMENT '手机号',
  `email` varchar(128) DEFAULT NULL COMMENT '邮箱',
  `org_id` bigint DEFAULT NULL COMMENT '所属组织ID',
  `position_id` bigint DEFAULT NULL COMMENT '职位ID',
  `superior_id` bigint DEFAULT NULL COMMENT '直属上级ID',
  `entry_date` date DEFAULT NULL COMMENT '入职日期',
  `work_status` tinyint DEFAULT 1 COMMENT '工作状态(0-离职，1-在职，2-休假)',
  `status` tinyint DEFAULT 1 COMMENT '账户状态(0-禁用，1-启用)',
  `last_login_ip` varchar(128) DEFAULT NULL COMMENT '最后登录IP',
  `last_login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
  `pwd_update_time` datetime DEFAULT NULL COMMENT '密码更新时间',
  `pwd_expire_time` datetime DEFAULT NULL COMMENT '密码过期时间',
  `login_fail_count` int DEFAULT 0 COMMENT '登录失败次数',
  `account_lock_time` datetime DEFAULT NULL COMMENT '账户锁定时间',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `del_flag` tinyint DEFAULT 0 COMMENT '逻辑删除标志(0-正常，1-删除)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `create_by_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `update_by_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =============================================
-- 角色表 (at_role)
-- =============================================
CREATE TABLE `at_role` (
  `id` bigint NOT NULL COMMENT '主键ID',
  `role_code` varchar(64) NOT NULL COMMENT '角色编码',
  `role_name` varchar(128) NOT NULL COMMENT '角色名称',
  `role_type` tinyint DEFAULT 1 COMMENT '角色类型(0-系统角色，1-业务角色)',
  `data_scope` tinyint DEFAULT 0 COMMENT '数据权限(0-全部，1-自定义，2-本部门，3-本部门及以下，4-仅本人)',
  `sort` int DEFAULT 0 COMMENT '显示顺序',
  `status` tinyint DEFAULT 1 COMMENT '状态(0-禁用，1-启用)',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `del_flag` tinyint DEFAULT 0 COMMENT '逻辑删除标志(0-正常，1-删除)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `create_by_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `update_by_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- =============================================
-- 权限表 (at_permission)
-- =============================================
CREATE TABLE `at_permission` (
  `id` bigint NOT NULL COMMENT '主键ID',
  `parent_id` bigint DEFAULT 0 COMMENT '父权限ID',
  `permission_code` varchar(128) NOT NULL COMMENT '权限编码',
  `permission_name` varchar(128) NOT NULL COMMENT '权限名称',
  `permission_type` tinyint NOT NULL COMMENT '权限类型(0-目录，1-菜单，2-按钮)',
  `path` varchar(256) DEFAULT NULL COMMENT '路由地址',
  `component` varchar(256) DEFAULT NULL COMMENT '组件路径',
  `perms` varchar(256) DEFAULT NULL COMMENT '权限标识',
  `icon` varchar(128) DEFAULT NULL COMMENT '菜单图标',
  `sort` int DEFAULT 0 COMMENT '显示顺序',
  `visible` tinyint DEFAULT 1 COMMENT '是否显示(0-隐藏，1-显示)',
  `status` tinyint DEFAULT 1 COMMENT '状态(0-禁用，1-启用)',
  `is_frame` tinyint DEFAULT 0 COMMENT '是否外链(0-否，1-是)',
  `is_cache` tinyint DEFAULT 0 COMMENT '是否缓存(0-否，1-是)',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `del_flag` tinyint DEFAULT 0 COMMENT '逻辑删除标志(0-正常，1-删除)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `create_by_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `update_by_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_permission_code` (`permission_code`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';

-- =============================================
-- 用户角色关联表 (at_user_role)
-- =============================================
CREATE TABLE `at_user_role` (
  `id` bigint NOT NULL COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `role_source` tinyint DEFAULT 1 COMMENT '角色来源(1-直接分配，2-组织继承，3-职位继承)',
  `source_id` bigint DEFAULT NULL COMMENT '来源ID(组织ID或职位ID)',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `del_flag` tinyint DEFAULT 0 COMMENT '逻辑删除标志(0-正常，1-删除)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `create_by_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `update_by_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- =============================================
-- 组织角色关联表 (at_org_role)
-- =============================================
CREATE TABLE `at_org_role` (
  `id` bigint NOT NULL COMMENT '主键ID',
  `org_id` bigint NOT NULL COMMENT '组织ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `inherit_mode` tinyint DEFAULT 1 COMMENT '继承模式(1-仅本级，2-本级及子级，3-本级及所有子级)',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `del_flag` tinyint DEFAULT 0 COMMENT '逻辑删除标志(0-正常，1-删除)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `create_by_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `update_by_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_org_role` (`org_id`, `role_id`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='组织角色关联表';

-- =============================================
-- 职位角色关联表 (at_position_role)
-- =============================================
CREATE TABLE `at_position_role` (
  `id` bigint NOT NULL COMMENT '主键ID',
  `position_id` bigint NOT NULL COMMENT '职位ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `del_flag` tinyint DEFAULT 0 COMMENT '逻辑删除标志(0-正常，1-删除)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `create_by_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `update_by_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_position_role` (`position_id`, `role_id`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='职位角色关联表';

-- =============================================
-- 角色权限关联表 (at_role_permission)
-- =============================================
CREATE TABLE `at_role_permission` (
  `id` bigint NOT NULL COMMENT '主键ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_id` bigint NOT NULL COMMENT '权限ID',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `del_flag` tinyint DEFAULT 0 COMMENT '逻辑删除标志(0-正常，1-删除)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `create_by_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `update_by_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';

-- =============================================
-- 登录日志表 (at_login_log)
-- =============================================
CREATE TABLE `at_login_log` (
  `id` bigint NOT NULL COMMENT '主键ID',
  `username` varchar(64) NOT NULL COMMENT '用户名',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID',
  `login_type` tinyint DEFAULT 0 COMMENT '登录类型(0-账号密码，1-手机验证码，2-第三方)',
  `login_ip` varchar(128) DEFAULT NULL COMMENT '登录IP',
  `login_location` varchar(255) DEFAULT NULL COMMENT '登录地点',
  `browser` varchar(64) DEFAULT NULL COMMENT '浏览器类型',
  `os` varchar(64) DEFAULT NULL COMMENT '操作系统',
  `device` varchar(64) DEFAULT NULL COMMENT '设备类型',
  `status` tinyint DEFAULT 1 COMMENT '登录状态(0-失败，1-成功)',
  `msg` varchar(255) DEFAULT NULL COMMENT '提示消息',
  `login_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `del_flag` tinyint DEFAULT 0 COMMENT '逻辑删除标志(0-正常，1-删除)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `create_by_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `update_by_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='登录日志表';

-- =============================================
-- 登出日志表 (at_logout_log)
-- =============================================
CREATE TABLE `at_logout_log` (
  `id` bigint NOT NULL COMMENT '主键ID',
  `username` varchar(64) NOT NULL COMMENT '用户名',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID',
  `login_id` varchar(128) DEFAULT NULL COMMENT '登录会话ID',
  `logout_type` tinyint DEFAULT 0 COMMENT '登出类型(0-主动登出，1-超时登出，2-强制登出)',
  `logout_ip` varchar(128) DEFAULT NULL COMMENT '登出IP',
  `logout_location` varchar(255) DEFAULT NULL COMMENT '登出地点',
  `browser` varchar(64) DEFAULT NULL COMMENT '浏览器类型',
  `os` varchar(64) DEFAULT NULL COMMENT '操作系统',
  `device` varchar(64) DEFAULT NULL COMMENT '设备类型',
  `login_time` datetime DEFAULT NULL COMMENT '登录时间',
  `logout_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '登出时间',
  `online_duration` bigint DEFAULT NULL COMMENT '在线时长(秒)',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `del_flag` tinyint DEFAULT 0 COMMENT '逻辑删除标志(0-正常，1-删除)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `create_by_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `update_by_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='登出日志表';