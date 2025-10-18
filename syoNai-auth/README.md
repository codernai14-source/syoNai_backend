# syoNai-auth 认证授权模块

## 模块简介

syoNai-auth是syoNai项目的认证授权核心模块，基于Sa-Token技术栈实现，提供完整的认证、授权、多租户、权限继承等功能。

## 技术栈

- **认证授权框架**：Sa-Token（全局统一使用）
- **API文档**：Knife4j（集成OpenAPI 3规范）
- **Excel导入导出**：FastExcel
- **数据库**：MySQL 8.0
- **ORM框架**：MyBatis Plus
- **缓存**：Redis
- **注册中心/配置中心**：Nacos

## 功能特性

### 1. 用户管理
- 用户基本信息管理
- 用户状态管理（启用/禁用/锁定）
- 密码策略管理
- 用户角色分配

### 2. 角色管理
- 角色基本信息管理
- 角色权限分配
- 数据权限控制
- 角色继承机制

### 3. 权限管理
- 菜单权限管理
- 按钮权限管理
- 接口权限管理
- 权限继承机制

### 4. 组织管理
- 组织架构管理
- 组织层级管理
- 组织角色分配
- 权限继承机制

### 5. 职位管理
- 职位基本信息管理
- 职位角色分配
- 权限继承机制

### 6. 多租户支持
- 租户隔离
- 租户数据管理
- 租户配置管理

### 7. 日志管理
- 登录日志
- 登出日志
- 操作日志

## API文档

启动服务后，可通过以下地址访问API文档：
- Knife4j UI: http://localhost:9001/doc.html
- Swagger UI: http://localhost:9001/swagger-ui.html
- OpenAPI JSON: http://localhost:9001/v3/api-docs

## 开发规范

### 1. 实体类注解规范
- 使用`@Schema`注解描述实体类和字段，用于API文档生成
- 使用`@ExcelProperty`注解标识需要导出的字段
- 使用`@JsonFormat`注解格式化日期类型字段
- 统一作者为`lyq`，日期为`2024-07-15`

### 2. Sa-Token使用规范
- 全局统一使用Sa-Token作为认证授权技术栈
- 使用`@SaCheckPermission`注解进行权限校验
- 使用`@SaCheckRole`注解进行角色校验
- 使用`StpUtil`工具类进行登录、登出等操作

### 3. 多租户开发规范
- 所有实体类继承`BaseEntity`，自动包含租户ID字段
- 使用`@TenantLine`注解实现租户隔离
- 租户ID通过`TenantContextHolder`获取

## 数据库设计

### 核心表结构
- at_user：用户表
- at_role：角色表
- at_permission：权限表
- at_organization：组织架构表
- at_position：职位表
- at_tenant：租户表
- at_user_role：用户角色关联表
- at_role_permission：角色权限关联表
- at_org_role：组织角色关联表
- at_position_role：职位角色关联表
- at_login_log：登录日志表
- at_logout_log：登出日志表
- at_operate_log：操作日志表

## 权限继承机制

系统支持三种权限继承方式：
1. **直接分配**：用户直接分配角色
2. **组织继承**：用户通过所属组织继承角色
3. **职位继承**：用户通过职位继承角色

## 数据权限

系统支持多种数据权限范围：
- 0：全部数据
- 1：自定义数据
- 2：本部门数据
- 3：本部门及以下数据
- 4：仅本人数据

## 安全设计

1. **密码安全**：使用BCrypt算法加密存储
2. **会话管理**：基于Sa-Token的会话管理
3. **权限控制**：基于RBAC模型的权限控制
4. **多租户隔离**：基于租户ID的数据隔离
5. **操作审计**：记录关键操作日志

## 部署说明

1. 配置数据库连接信息
2. 配置Redis连接信息
3. 配置Nacos注册中心地址
4. 配置Sa-Token相关参数
5. 启动应用，默认端口为9001

## 联系方式

- 作者：lyq
- 邮箱：lyq@syonai.com