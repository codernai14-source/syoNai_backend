# Auth模块开发文档

## 目录

1. [模块概述](#模块概述)
2. [系统架构](#系统架构)
3. [数据库设计](#数据库设计)
4. [核心功能](#核心功能)
5. [接口设计](#接口设计)
6. [安全设计](#安全设计)
7. [多租户设计](#多租户设计)
8. [权限继承机制](#权限继承机制)
9. [开发指南](#开发指南)
10. [部署指南](#部署指南)
11. [常见问题](#常见问题)

## 模块概述

Auth模块是整个系统的核心认证授权模块，负责用户认证、权限管理、租户管理、组织架构管理等核心功能。该模块采用多租户架构设计，支持SaaS模式下的多租户数据隔离。

### 主要功能

- 用户认证与授权
- 多租户管理
- 组织架构管理
- 角色权限管理
- 登录登出日志
- 权限继承机制

### 技术栈

- Spring Boot
- Spring Security
- MyBatis Plus
- MySQL
- Redis
- JWT

## 系统架构

### 模块依赖关系

```
syoNai-gateway
    ↓
syoNai-auth
    ↓
syoNai-common
```

### 核心组件

1. **认证服务**：处理用户登录、登出、token验证等
2. **权限服务**：处理权限验证、权限分配等
3. **租户服务**：处理租户管理、租户隔离等
4. **组织服务**：处理组织架构管理
5. **用户服务**：处理用户管理
6. **角色服务**：处理角色管理
7. **日志服务**：处理登录登出日志

### 架构图

```
┌─────────────────────────────────────────────────────────────┐
│                        Gateway                              │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │ 租户拦截器    │  │ 认证拦截器    │  │ 权限拦截器    │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
└─────────────────────┬───────────────────────────────────────┘
                      │
                      ↓
┌─────────────────────────────────────────────────────────────┐
│                        Auth模块                              │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │  认证服务     │  │  权限服务     │  │  租户服务     │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │  组织服务     │  │  用户服务     │  │  角色服务     │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
│  ┌──────────────┐                                           │
│  │  日志服务     │                                           │
│  └──────────────┘                                           │
└─────────────────────┬───────────────────────────────────────┘
                      │
                      ↓
┌─────────────────────────────────────────────────────────────┐
│                      数据库层                                │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │   MySQL      │  │    Redis     │  │   其他存储    │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
└─────────────────────────────────────────────────────────────┘
```

## 数据库设计

### 表结构

Auth模块包含以下12张表：

1. **at_tenant** - 租户管理表
2. **at_organization** - 组织架构表
3. **at_position** - 职位表
4. **at_user** - 用户表
5. **at_role** - 角色表
6. **at_permission** - 权限表
7. **at_user_role** - 用户角色关联表
8. **at_org_role** - 组织角色关联表
9. **at_position_role** - 职位角色关联表
10. **at_role_permission** - 角色权限关联表
11. **at_login_log** - 登录日志表
12. **at_logout_log** - 登出日志表

### 多租户设计

所有表都包含 `tenant_id` 字段，用于实现多租户数据隔离。系统使用MyBatis Plus的租户插件自动在查询条件中添加租户ID过滤，确保数据隔离。

### 权限继承机制

系统支持基于组织架构的权限继承机制，包括：

1. **用户角色关联** - 直接为用户分配角色
2. **组织角色关联** - 为组织分配角色，组织下的用户自动继承角色
3. **职位角色关联** - 为职位分配角色，担任该职位的用户自动获得角色

### 建表语句

建表语句位于 `syoNai-auth/src/main/resources/sql/auth_tables.sql` 文件中。

## 核心功能

### 1. 用户认证

#### 登录流程

```
1. 用户提交用户名和密码
2. 系统验证用户名和密码
3. 验证通过后，生成JWT Token
4. 记录登录日志
5. 返回Token给客户端
```

#### 登出流程

```
1. 客户端携带Token请求登出
2. 系统验证Token有效性
3. 将Token加入黑名单
4. 记录登出日志
5. 返回登出成功信息
```

### 2. 权限验证

#### 权限验证流程

```
1. 用户请求访问资源
2. 系统从Token中获取用户信息
3. 查询用户角色和权限
4. 验证用户是否有访问权限
5. 有权限则允许访问，无权限则拒绝
```

### 3. 多租户管理

#### 租户隔离机制

```
1. 用户登录时获取租户ID
2. 将租户ID存储在Token中
3. 后续请求携带租户ID
4. 数据库操作自动添加租户ID过滤条件
```

### 4. 组织架构管理

#### 组织架构层级

```
公司 (org_type=1)
  └── 组织 (org_type=2)
      └── 部门 (org_type=3)
          └── 小组 (org_type=4)
```

#### 组织权限继承

```
1. 为组织分配角色
2. 设置继承模式（仅本级/本级及子级/本级及所有子级）
3. 组织下的用户自动继承角色
4. 用户权限实时更新
```

## 接口设计

### 认证接口

#### 登录接口

```
POST /auth/login
Content-Type: application/json

Request Body:
{
  "username": "admin",
  "password": "123456",
  "tenantCode": "tenant001"
}

Response:
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "expiresIn": 7200,
    "userInfo": {
      "id": 1,
      "username": "admin",
      "nickname": "管理员",
      "avatar": "http://example.com/avatar.jpg",
      "roles": ["admin"],
      "permissions": ["user:add", "user:edit"]
    }
  }
}
```

#### 登出接口

```
POST /auth/logout
Authorization: Bearer {token}

Response:
{
  "code": 200,
  "message": "登出成功"
}
```

#### 刷新Token接口

```
POST /auth/refresh
Content-Type: application/json

Request Body:
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}

Response:
{
  "code": 200,
  "message": "刷新成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "expiresIn": 7200
  }
}
```

### 用户管理接口

#### 获取用户列表

```
GET /auth/users?page=1&size=10&keyword=admin
Authorization: Bearer {token}

Response:
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "total": 100,
    "records": [
      {
        "id": 1,
        "username": "admin",
        "nickname": "管理员",
        "realName": "张三",
        "phone": "13800138000",
        "email": "admin@example.com",
        "orgId": 1,
        "orgName": "总公司",
        "positionId": 1,
        "positionName": "总经理",
        "status": 1,
        "createTime": "2023-12-01 10:00:00"
      }
    ]
  }
}
```

#### 创建用户

```
POST /auth/users
Authorization: Bearer {token}
Content-Type: application/json

Request Body:
{
  "username": "test",
  "password": "123456",
  "nickname": "测试用户",
  "realName": "李四",
  "phone": "13800138001",
  "email": "test@example.com",
  "orgId": 1,
  "positionId": 1,
  "roleIds": [2, 3]
}

Response:
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 2,
    "username": "test",
    "nickname": "测试用户"
  }
}
```

### 角色权限接口

#### 获取角色列表

```
GET /auth/roles?page=1&size=10&keyword=admin
Authorization: Bearer {token}

Response:
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "total": 10,
    "records": [
      {
        "id": 1,
        "roleCode": "admin",
        "roleName": "管理员",
        "roleType": 0,
        "dataScope": 0,
        "status": 1,
        "createTime": "2023-12-01 10:00:00"
      }
    ]
  }
}
```

#### 分配角色权限

```
POST /auth/roles/{roleId}/permissions
Authorization: Bearer {token}
Content-Type: application/json

Request Body:
{
  "permissionIds": [1, 2, 3, 4, 5]
}

Response:
{
  "code": 200,
  "message": "分配成功"
}
```

## 安全设计

### 1. 密码安全

- 密码使用BCrypt加密存储
- 支持密码强度校验
- 支持密码定期更换
- 支持密码历史记录，防止重复使用

### 2. Token安全

- 使用JWT作为身份认证令牌
- Token设置合理的过期时间
- 支持Token刷新机制
- 登出时将Token加入黑名单

### 3. 接口安全

- 所有接口需要认证
- 敏感接口需要权限验证
- 接口参数校验
- 防止SQL注入、XSS攻击

### 4. 数据安全

- 多租户数据隔离
- 敏感数据加密存储
- 数据访问日志记录
- 数据备份与恢复

## 多租户设计

### 1. 租户隔离策略

- 数据库级别隔离：通过tenant_id字段实现数据隔离
- 应用级别隔离：通过租户上下文实现业务隔离
- 接口级别隔离：通过租户拦截器实现请求隔离

### 2. 租户识别

- 通过域名识别租户
- 通过请求头识别租户
- 通过登录时选择租户

### 3. 租户配置

- 租户基本信息管理
- 租户功能开关配置
- 租户资源限制配置
- 租户过期时间管理

## 权限继承机制

### 1. 角色来源

- 直接分配：直接为用户分配角色
- 组织继承：用户从所属组织继承角色
- 职位继承：用户从所担任职位继承角色

### 2. 继承模式

- 仅本级：角色仅应用于当前组织
- 本级及子级：角色应用于当前组织及其直接子组织
- 本级及所有子级：角色应用于当前组织及其所有子组织

### 3. 权限计算

```
用户权限 = 直接分配的权限 ∪ 组织继承的权限 ∪ 职位继承的权限
```

### 4. 权限缓存

- 用户登录时计算并缓存用户权限
- 权限变更时清除相关用户缓存
- 使用Redis存储权限缓存

## 开发指南

### 1. 环境准备

- JDK 1.8+
- MySQL 5.7+
- Redis 3.0+
- Maven 3.6+

### 2. 项目结构

```
syoNai-auth/
├── src/main/java/com/syonai/auth/
│   ├── api/                    # Feign接口定义
│   ├── config/                 # 配置类
│   ├── controller/             # 控制器
│   ├── domain/                 # 领域模型
│   │   ├── dto/               # 数据传输对象
│   │   ├── entity/            # 实体类
│   │   ├── param/             # 请求参数
│   │   ├── result/            # 返回结果
│   │   └── vo/                # 视图对象
│   ├── mapper/                 # 数据访问层
│   ├── service/                # 业务逻辑层
│   │   └── impl/              # 业务逻辑实现
│   ├── utils/                  # 工具类
│   └── SyonaiAuthApplication.java
└── src/main/resources/
    ├── mapper/                 # MyBatis映射文件
    ├── sql/                    # SQL脚本
    └── application.yml         # 配置文件
```

### 3. 开发规范

#### 代码规范

- 使用阿里巴巴Java开发手册
- 统一使用Lombok简化代码
- 统一使用MyBatis Plus作为ORM框架
- 统一使用RESTful风格设计接口

#### 命名规范

- 表名：at_xxx
- 实体类：AtXxx
- 接口：XxxService
- 实现类：XxxServiceImpl
- 控制器：XxxController

#### 注释规范

- 类注释：说明类的功能和用途
- 方法注释：说明方法的功能、参数和返回值
- 字段注释：说明字段的含义和用途

### 4. 开发流程

1. 创建数据库表
2. 生成实体类
3. 编写Mapper接口
4. 编写Service接口和实现
5. 编写Controller
6. 编写单元测试
7. 编写接口文档

### 5. 测试指南

#### 单元测试

- 使用JUnit 5进行单元测试
- 使用Mockito模拟依赖
- 测试覆盖率不低于80%

#### 集成测试

- 使用Spring Boot Test进行集成测试
- 使用TestContainers进行数据库测试
- 测试核心业务流程

#### 接口测试

- 使用Postman进行接口测试
- 使用Swagger生成接口文档
- 测试所有接口的正常和异常情况

## 部署指南

### 1. 环境要求

- JDK 1.8+
- MySQL 5.7+
- Redis 3.0+
- Maven 3.6+

### 2. 配置说明

#### application.yml

```yaml
server:
  port: 8080

spring:
  application:
    name: syonai-auth
  datasource:
    url: jdbc:mysql://localhost:3306/syoNai_admin?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver
  redis:
    host: localhost
    port: 6379
    password:
    database: 0
    timeout: 10000ms
    lettuce:
      pool:
        max-active: 8
        max-wait: -1ms
        max-idle: 8
        min-idle: 0

mybatis-plus:
  mapper-locations: classpath*:mapper/**/*Mapper.xml
  type-aliases-package: com.syonai.auth.domain.entity
  configuration:
    map-underscore-to-camel-case: true
    cache-enabled: false
  global-config:
    db-config:
      id-type: ASSIGN_ID
      logic-delete-field: delFlag
      logic-delete-value: 1
      logic-not-delete-value: 0

jwt:
  secret: syonai-auth-secret
  expiration: 7200
  refresh-expiration: 604800
```

### 3. 部署步骤

1. 创建数据库
2. 执行建表脚本
3. 修改配置文件
4. 打包项目
5. 启动应用

### 4. 监控与运维

#### 日志配置

```xml
<configuration>
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{50} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>logs/syonai-auth.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>logs/syonai-auth.%d{yyyy-MM-dd}.log</fileNamePattern>
            <maxHistory>30</maxHistory>
        </rollingPolicy>
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{50} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <root level="INFO">
        <appender-ref ref="CONSOLE" />
        <appender-ref ref="FILE" />
    </root>
</configuration>
```

#### 健康检查

```java
@RestController
@RequestMapping("/health")
public class HealthController {
    
    @GetMapping
    public Result<String> health() {
        return Result.success("OK");
    }
}
```

## 常见问题

### 1. 多租户相关问题

#### Q: 如何实现租户数据隔离？

A: 系统通过MyBatis Plus的租户插件，在所有SQL查询中自动添加租户ID过滤条件，实现数据隔离。

#### Q: 如何处理跨租户数据访问？

A: 系统提供租户隔离注解，可以在特定方法或类上标注，跳过租户隔离，实现跨租户数据访问。

### 2. 权限相关问题

#### Q: 如何实现动态权限？

A: 系统支持动态权限配置，管理员可以在界面上配置角色和权限，系统实时更新权限缓存。

#### Q: 如何实现权限继承？

A: 系统支持基于组织架构的权限继承，可以为组织分配角色，组织下的用户自动继承角色。

### 3. 性能相关问题

#### Q: 如何优化权限验证性能？

A: 系统使用Redis缓存用户权限，减少数据库查询，提高权限验证性能。

#### Q: 如何处理大量用户登录？

A: 系统支持分布式Session，使用Redis存储Session信息，支持集群部署。

### 4. 安全相关问题

#### Q: 如何防止Token被窃取？

A: 系统使用HTTPS传输Token，Token设置合理过期时间，支持Token刷新机制。

#### Q: 如何防止暴力破解？

A: 系统记录登录失败次数，超过阈值后锁定账户，支持验证码验证。

---

本文档将随着项目开发持续更新，如有问题或建议，请联系开发团队。