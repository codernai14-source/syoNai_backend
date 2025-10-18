# Auth模块数据库表结构与实体类

## 概述

本文档描述了Auth模块的数据库表结构和对应的实体类实现。Auth模块负责系统中的认证、授权、租户管理、组织架构管理等功能。

## 数据库表结构

### 表命名规范

- 所有表名以 `at_` 前缀开头，表示属于auth模块
- 表名使用小写字母和下划线分隔
- 表名应能清晰表达表的用途

### 表列表

1. `at_tenant` - 租户管理表
2. `at_organization` - 组织架构表
3. `at_position` - 职位表
4. `at_user` - 用户表
5. `at_role` - 角色表
6. `at_permission` - 权限表
7. `at_user_role` - 用户角色关联表
8. `at_org_role` - 组织角色关联表
9. `at_position_role` - 职位角色关联表
10. `at_role_permission` - 角色权限关联表
11. `at_login_log` - 登录日志表
12. `at_logout_log` - 登出日志表

### 建表语句

建表语句位于 `syoNai-auth/src/main/resources/sql/auth_tables.sql` 文件中。执行此SQL文件将在 `syoNai_admin` 数据库中创建所有必要的表结构。

**注意**：SQL文件假设 `syoNai_admin` 数据库已存在，如果不存在，请先创建该数据库。

## 实体类

### 实体类命名规范

- 实体类名以 `At` 前缀开头，表示属于auth模块
- 实体类名使用驼峰命名法
- 实体类名应与表名相对应（如 `at_user` 表对应 `AtUser` 实体类）

### 实体类列表

1. `AtTenant` - 租户实体类
2. `AtOrganization` - 组织架构实体类
3. `AtPosition` - 职位实体类
4. `AtUser` - 用户实体类
5. `AtRole` - 角色实体类
6. `AtPermission` - 权限实体类
7. `AtUserRole` - 用户角色关联实体类
8. `AtOrgRole` - 组织角色关联实体类
9. `AtPositionRole` - 职位角色关联实体类
10. `AtRolePermission` - 角色权限关联实体类
11. `AtLoginLog` - 登录日志实体类
12. `AtLogoutLog` - 登出日志实体类

### 实体类特性

所有实体类都继承自 `BaseEntity` 基类，包含以下通用字段：

- `id` - 主键ID
- `tenantId` - 租户ID
- `delFlag` - 逻辑删除标志
- `createTime` - 创建时间
- `createBy` - 创建人ID
- `createByName` - 创建人姓名
- `updateTime` - 更新时间
- `updateBy` - 更新人ID
- `updateByName` - 更新人姓名
- `remark` - 备注

实体类使用以下注解：

- `@Data` - Lombok注解，自动生成getter、setter、toString等方法
- `@EqualsAndHashCode(callSuper = true)` - Lombok注解，生成equals和hashCode方法，包含父类字段
- `@TableName` - MyBatis Plus注解，指定对应的数据库表名
- `@TableId(type = IdType.ASSIGN_ID)` - MyBatis Plus注解，指定主键生成策略为雪花算法

## 权限继承机制

系统支持基于组织架构的权限继承机制，包括：

1. **用户角色关联** - 直接为用户分配角色
2. **组织角色关联** - 为组织分配角色，组织下的用户自动继承角色
3. **职位角色关联** - 为职位分配角色，担任该职位的用户自动获得角色

### 继承模式

组织角色关联支持三种继承模式：

1. **仅本级** - 角色仅应用于当前组织
2. **本级及子级** - 角色应用于当前组织及其直接子组织
3. **本级及所有子级** - 角色应用于当前组织及其所有子组织

## 多租户支持

所有表都包含 `tenant_id` 字段，用于实现多租户数据隔离。系统使用MyBatis Plus的租户插件自动在查询条件中添加租户ID过滤，确保数据隔离。

## 使用说明

1. 执行 `auth_tables.sql` 文件创建数据库表结构
2. 根据业务需求使用对应的实体类进行数据操作
3. 使用MyBatis Plus提供的CRUD接口进行数据库操作
4. 注意多租户环境下的数据隔离

## 注意事项

1. 所有表都使用逻辑删除，通过 `del_flag` 字段标记，不进行物理删除
2. 主键使用雪花算法生成，确保分布式环境下的唯一性
3. 时间字段统一使用 `datetime` 类型，Java中使用 `LocalDateTime` 类型
4. 租户ID字段在所有表中都存在，用于多租户数据隔离
5. 组织架构表支持多层级结构，通过 `parent_id` 建立父子关系
6. 用户表支持组织职位关联、直属上级关系和工作状态管理
7. 权限表支持树形结构，通过 `parent_id` 建立父子关系